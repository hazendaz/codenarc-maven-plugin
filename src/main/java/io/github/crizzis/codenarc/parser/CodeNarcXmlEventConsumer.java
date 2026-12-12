/*
 *    Copyright 2020-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package io.github.crizzis.codenarc.parser;

import com.google.common.collect.MoreCollectors;

import java.util.*;

import javax.xml.namespace.QName;
import javax.xml.stream.events.Characters;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.codenarc.results.DirectoryResults;
import org.codenarc.results.FileResults;
import org.codenarc.results.Results;
import org.codenarc.rule.StubRule;
import org.codenarc.rule.Violation;

/**
 * The Class CodeNarcXmlEventConsumer.
 */
@SuppressWarnings("unchecked")
class CodeNarcXmlEventConsumer {

    /** The path separator. */
    public static final String PATH_SEPARATOR = "/";
    /** The current context. */
    private final Deque<Object> currentContext = new ArrayDeque<>();

    /**
     * Instantiates a new code narc xml event consumer.
     */
    CodeNarcXmlEventConsumer() {
    }

    /**
     * Gets the ignored tags.
     *
     * @return the ignored tags
     */
    Set<String> getIgnoredTags() {
        return Set.of("Rules", "Rule", "Description");
    }

    /**
     * Gets the skipped tags.
     *
     * @return the skipped tags
     */
    Set<String> getSkippedTags() {
        return Set.of("Rules");
    }

    /**
     * Consume characters.
     *
     * @param characters
     *            the characters
     */
    void consumeCharacters(Characters characters) {
        peekAs(TextHolder.class).setValue(characters.getData());
    }

    /**
     * Consume start code narc.
     *
     * @param codeNarc
     *            the code narc
     */
    void consumeStartCodeNarc(StartElement codeNarc) {
        CodeNarcAnalysis analysis = new CodeNarcAnalysis();
        analysis.setCodeNarcVersion(getVersion(codeNarc));
        currentContext.push(analysis);
    }

    /**
     * Consume start report.
     *
     * @param startElement
     *            the start element
     */
    void consumeStartReport(StartElement startElement) {
        peekAs(CodeNarcAnalysis.class).setReportTimestamp(getTimestamp(startElement));
    }

    /**
     * Consume start project.
     *
     * @param startElement
     *            the start element
     */
    void consumeStartProject(StartElement startElement) {
        peekAs(CodeNarcAnalysis.class).setProjectTitle(getTitle(startElement));
    }

    /**
     * Consume start source directory.
     *
     * @param startElement
     *            the start element
     */
    void consumeStartSourceDirectory(StartElement startElement) {
        currentContext.push(new SourceDirectoryHolder());
    }

    /**
     * Consume start package summary.
     *
     * @param packageSummary
     *            the package summary
     */
    void consumeStartPackageSummary(StartElement packageSummary) {
        currentContext.push(new DirectoryResults(null));
    }

    /**
     * Consume start package.
     *
     * @param packageElement
     *            the package element
     */
    void consumeStartPackage(StartElement packageElement) {
        currentContext.push(new DirectoryResults(getPath(packageElement)));
    }

    /**
     * Consume start file.
     *
     * @param file
     *            the file
     */
    void consumeStartFile(StartElement file) {
        currentContext.push(new FileResultsHolder(getName(file), new ArrayList<Violation>()));
    }

    /**
     * Consume start violation.
     *
     * @param violationElement
     *            the violation element
     */
    void consumeStartViolation(StartElement violationElement) {
        Violation violation = new Violation();
        violation.setLineNumber(getLineNumber(violationElement));
        StubRule rule = new StubRule(getPriority(violationElement));
        rule.setName(getRuleName(violationElement));
        violation.setRule(rule);
        currentContext.push(violation);
    }

    /**
     * Consume start source line.
     *
     * @param sourceLine
     *            the source line
     */
    void consumeStartSourceLine(StartElement sourceLine) {
        currentContext.push(new SourceLineHolder());
    }

    /**
     * Consume start message.
     *
     * @param message
     *            the message
     */
    void consumeStartMessage(StartElement message) {
        currentContext.push(new MessageHolder());
    }

    /**
     * Consume end code narc.
     *
     * @param endElement
     *            the end element
     */
    void consumeEndCodeNarc(EndElement endElement) {
        Results packageSummary = popAs(Results.class);
        peekAs(CodeNarcAnalysis.class).setResults(packageSummary);
    }

    /**
     * Consume end report.
     *
     * @param endElement
     *            the end element
     */
    void consumeEndReport(EndElement endElement) {
    }

    /**
     * Consume end project.
     *
     * @param endElement
     *            the end element
     */
    void consumeEndProject(EndElement endElement) {
    }

    /**
     * Consume end source directory.
     *
     * @param endElement
     *            the end element
     */
    void consumeEndSourceDirectory(EndElement endElement) {
        SourceDirectoryHolder sourceDirectory = popAs(SourceDirectoryHolder.class);
        peekAs(CodeNarcAnalysis.class).addSourceDirectory(sourceDirectory.getValue());
    }

    /**
     * Consume end package summary.
     *
     * @param endElement
     *            the end element
     */
    void consumeEndPackageSummary(EndElement endElement) {
    }

    /**
     * Consume end package.
     *
     * @param endElement
     *            the end element
     */
    void consumeEndPackage(EndElement endElement) {
        DirectoryResults child = popAs(DirectoryResults.class);
        DirectoryResults parent = peekAs(DirectoryResults.class);
        embedChildInParent(child, parent);
    }

    /**
     * Embed child in parent.
     *
     * @param child
     *            the child
     * @param parent
     *            the parent
     */
    private void embedChildInParent(DirectoryResults child, DirectoryResults parent) {
        if (child.getPath().isEmpty()) {
            parent.addChild(child);
            return;
        }
        DirectoryResults previous = null;
        while (parent != null) {
            previous = parent;
            parent = findAntecedentForPath(parent, child.getPath());
        }
        if (previous != null) {
            previous.addChild(child);
        }
    }

    /**
     * Find antecedent for path.
     *
     * @param parent
     *            the parent
     * @param path
     *            the path
     *
     * @return the directory results
     */
    private DirectoryResults findAntecedentForPath(DirectoryResults parent, String path) {
        ListIterator<Results> childIterator = parent.getChildren().listIterator(parent.getChildren().size());
        while (childIterator.hasPrevious()) {
            Results previous = childIterator.previous();
            if (!previous.isFile() && isAntecedentForPath(previous, path)) {
                return (DirectoryResults) previous;
            }
        }
        return null;
    }

    /**
     * Is antecedent for path.
     *
     * @param directory
     *            the directory
     * @param path
     *            the path
     *
     * @return true, if successful
     */
    private boolean isAntecedentForPath(Results directory, String path) {
        return directory.getPath().isEmpty() || path.startsWith(directory.getPath() + PATH_SEPARATOR);
    }

    /**
     * Consume end file.
     *
     * @param endElement
     *            the end element
     */
    void consumeEndFile(EndElement endElement) {
        FileResultsHolder child = popAs(FileResultsHolder.class);
        peekAs(DirectoryResults.class).addChild(child.toFileResults());
    }

    /**
     * Consume end violation.
     *
     * @param endElement
     *            the end element
     */
    void consumeEndViolation(EndElement endElement) {
        Violation child = popAs(Violation.class);
        peekAs(FileResultsHolder.class).getViolations().add(child);
    }

    /**
     * Consume end source line.
     *
     * @param endElement
     *            the end element
     */
    void consumeEndSourceLine(EndElement endElement) {
        SourceLineHolder child = popAs(SourceLineHolder.class);
        peekAs(Violation.class).setSourceLine(child.getValue());
    }

    /**
     * Consume end message.
     *
     * @param endElement
     *            the end element
     */
    void consumeEndMessage(EndElement endElement) {
        MessageHolder child = popAs(MessageHolder.class);
        peekAs(Violation.class).setMessage(child.getValue());
    }

    /**
     * Get version.
     *
     * @param startElement
     *            the start element
     *
     * @return the string
     */
    private String getVersion(StartElement startElement) {
        return getAttributeValue(startElement, "version");
    }

    /**
     * Get timestamp.
     *
     * @param startElement
     *            the start element
     *
     * @return the string
     */
    private String getTimestamp(StartElement startElement) {
        return getAttributeValue(startElement, "timestamp");
    }

    /**
     * Get title.
     *
     * @param startElement
     *            the start element
     *
     * @return the string
     */
    private String getTitle(StartElement startElement) {
        return getAttributeValue(startElement, "title");
    }

    /**
     * Get total files.
     *
     * @param startElement
     *            the start element
     *
     * @return the integer
     */
    private Integer getTotalFiles(StartElement startElement) {
        return Integer.valueOf(getAttributeValue(startElement, "totalFiles"));
    }

    /**
     * Get path.
     *
     * @param startElement
     *            the start element
     *
     * @return the string
     */
    private String getPath(StartElement startElement) {
        return getAttributeValue(startElement, "path");
    }

    /**
     * Get name.
     *
     * @param startElement
     *            the start element
     *
     * @return the string
     */
    private String getName(StartElement startElement) {
        return getAttributeValue(startElement, "name");
    }

    /**
     * Get rule name.
     *
     * @param startElement
     *            the start element
     *
     * @return the string
     */
    private String getRuleName(StartElement startElement) {
        return getAttributeValue(startElement, "ruleName");
    }

    /**
     * Get priority.
     *
     * @param startElement
     *            the start element
     *
     * @return the integer
     */
    private Integer getPriority(StartElement startElement) {
        return Integer.valueOf(getAttributeValue(startElement, "priority"));
    }

    /**
     * Get line number.
     *
     * @param startElement
     *            the start element
     *
     * @return the integer
     */
    private Integer getLineNumber(StartElement startElement) {
        return Integer.valueOf(getAttributeValue(startElement, "lineNumber"));
    }

    /**
     * Get attribute value.
     *
     * @param startElement
     *            the start element
     * @param name
     *            the name
     *
     * @return the string
     */
    private String getAttributeValue(StartElement startElement, String name) {
        return startElement.getAttributeByName(new QName(name)).getValue();
    }

    /**
     * Pop as.
     *
     * @param expectedClass
     *            the expected class
     *
     * @return the t
     */
    private <T> T popAs(Class<T> expectedClass) {
        return (T) currentContext.pop();
    }

    /**
     * Peek as.
     *
     * @param expectedClass
     *            the expected class
     *
     * @return the t
     */
    private <T> T peekAs(Class<T> expectedClass) {
        return (T) currentContext.peek();
    }

    /**
     * Gets the analysis.
     *
     * @return the analysis
     */
    public CodeNarcAnalysis getAnalysis() {
        if (currentContext.size() > 1) {
            throw new IllegalStateException("Malformed XML report input, " + currentContext + " left to parse");
        }
        return (CodeNarcAnalysis) currentContext.stream().collect(MoreCollectors.onlyElement());
    }

    /**
     * The Interface TextHolder.
     */
    private interface TextHolder {
        /**
         * Sets the value.
         *
         * @param value
         *            the value
         */
        void setValue(String value);
    }

    /**
     * The Class SourceDirectoryHolder.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    private static class SourceDirectoryHolder implements TextHolder {
        /** The value. */
        private String value;

        /**
         * Instantiates a new source directory holder.
         */
        private SourceDirectoryHolder() {
        }
    }

    /**
     * The Class SourceLineHolder.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    private static class SourceLineHolder implements TextHolder {
        /** The value. */
        private String value;

        /**
         * Instantiates a new source line holder.
         */
        private SourceLineHolder() {
        }
    }

    /**
     * The Class MessageHolder.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    private static class MessageHolder implements TextHolder {
        /** The value. */
        private String value;

        /**
         * Instantiates a new message holder.
         */
        private MessageHolder() {
        }
    }

    /**
     * The Class FileResultsHolder.
     */
    @Getter
    @Setter
    @AllArgsConstructor
    private static class FileResultsHolder { // needed because FileResults does not allow for appending new violations
        /** The name. */
        private String name;
        /** The violations. */
        private List<Violation> violations = new ArrayList<>();

        /**
         * Instantiates a new file results holder.
         */
        private FileResultsHolder() {
        }

        /**
         * To file results.
         *
         * @return the results
         */
        public Results toFileResults() {
            return new FileResults(name, violations);
        }
    }
}
