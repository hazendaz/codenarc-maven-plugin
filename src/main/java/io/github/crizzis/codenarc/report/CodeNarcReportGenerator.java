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
package io.github.crizzis.codenarc.report;

import static io.github.crizzis.codenarc.report.ResultWalker.DIRECTORIES_WITH_FILES;
import static io.github.crizzis.codenarc.report.ResultWalker.FILES;
import static io.github.crizzis.codenarc.report.ResultWalker.SOURCE_ROOTS;

import io.github.crizzis.codenarc.parser.CodeNarcAnalysis;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

import javax.inject.Named;
import javax.inject.Singleton;

import lombok.Getter;
import lombok.Setter;

import org.apache.commons.lang3.StringUtils;
import org.apache.maven.doxia.sink.Sink;
import org.codenarc.results.DirectoryResults;
import org.codenarc.results.Results;

/**
 * CodeNarc report generator. Takes an instance of {@link CodeNarcAnalysis} as input
 */
@Named
@Singleton
public class CodeNarcReportGenerator implements Localizable {

    /** The max priority. */
    private static final int MAX_PRIORITY = 3;
    /** The key value separator. */
    private static final String KEY_VALUE_SEPARATOR = ": ";

    /** The result walker. */
    private final ResultWalker resultWalker = new ResultWalker();

    /**
     * Instantiates a new code narc report generator.
     */
    public CodeNarcReportGenerator() {
    }

    /**
     * Generate.
     *
     * @param input
     *            the input
     * @param sink
     *            the sink
     * @param locale
     *            the locale
     */
    public void generate(CodeNarcAnalysis input, Sink sink, Locale locale) {
        sink.head();
        generateHead(input, sink, locale);
        sink.head_();
        sink.body();
        generateBody(input, sink, locale);
        sink.body_();
    }

    /**
     * Generate head.
     *
     * @param input
     *            the input
     * @param sink
     *            the sink
     * @param locale
     *            the locale
     */
    private void generateHead(CodeNarcAnalysis input, Sink sink, Locale locale) {
        sink.title();
        sink.text(getCodeNarcMessages(locale).getString("report.codenarc.name"));
        sink.title_();
    }

    /**
     * Generate body.
     *
     * @param input
     *            the input
     * @param sink
     *            the sink
     * @param locale
     *            the locale
     */
    private void generateBody(CodeNarcAnalysis input, Sink sink, Locale locale) {
        generateHeading(input, sink, locale);
        generateSummary(input, sink, locale);
        if (hasViolations(input)) {
            generatePackageSummary(input, sink, locale);
            generateFileViolations(input, sink, locale);
        }
    }

    /**
     * Generate heading.
     *
     * @param input
     *            the input
     * @param sink
     *            the sink
     * @param locale
     *            the locale
     */
    private void generateHeading(CodeNarcAnalysis input, Sink sink, Locale locale) {
        sink.section1();
        printSectionTitle(sink, getCodeNarcMessages(locale).getString("report.codenarc.name"));
        printParagraph(sink, getCodeNarcMessages(locale).getString("report.codenarc.content_description"));
        printKeyValue(sink, getCodeNarcMessages(locale).getString("report.codenarc.version_caption"),
                input.getCodeNarcVersion());
        printKeyValue(sink, getCodeNarcMessages(locale).getString("report.codenarc.generation_time_caption"),
                input.getReportTimestamp());
        sink.section1_();
    }

    /**
     * Generate summary.
     *
     * @param input
     *            the input
     * @param sink
     *            the sink
     * @param locale
     *            the locale
     */
    private void generateSummary(CodeNarcAnalysis input, Sink sink, Locale locale) {
        sink.section1();
        printSectionTitle(sink, getCodeNarcMessages(locale).getString("report.codenarc.summary"));
        printTable(sink, new SummaryTableRenderer(locale), List.of((DirectoryResults) input.getResults()));
        sink.section1_();
    }

    /**
     * Generate package summary.
     *
     * @param input
     *            the input
     * @param sink
     *            the sink
     * @param locale
     *            the locale
     */
    private void generatePackageSummary(CodeNarcAnalysis input, Sink sink, Locale locale) {
        sink.section1();
        printSectionTitle(sink, getCodeNarcMessages(locale).getString("report.codenarc.package_summary"));
        Iterator<String> sourceRootDirectories = input.getSourceDirectories().iterator();
        input.getResults().getChildren().forEach(sourceRoot -> {
            if (sourceRootDirectories.hasNext()) {
                printSourceDirectoryTitle(sink, sourceRootDirectories.next(), locale);
            }
            printResultTable(sink, new PackageSummaryTableRenderer(locale), (Results) sourceRoot,
                    DIRECTORIES_WITH_FILES);
        });
        sink.section1_();
    }

    /**
     * Generate file violations.
     *
     * @param input
     *            the input
     * @param sink
     *            the sink
     * @param locale
     *            the locale
     */
    private void generateFileViolations(CodeNarcAnalysis input, Sink sink, Locale locale) {
        sink.section1();
        printSectionTitle(sink, getCodeNarcMessages(locale).getString("report.codenarc.files"));
        final Iterator<String> sourceRootDirectories = input.getSourceDirectories().iterator();
        final CurrentPackageContext context = new CurrentPackageContext();
        resultWalker.walk(input.getResults(), DIRECTORIES_WITH_FILES.or(FILES).or(SOURCE_ROOTS), results -> {
            if (results.isFile()) {
                printSubSubSectionTitle(sink, toFilePath(context.getCurrentPackage(), results));
                printTable(sink, new ViolationTableRenderer(locale), results.getViolations());
            } else {
                if (isSourceRoot(results) && sourceRootDirectories.hasNext()) {
                    printSourceDirectoryTitle(sink, sourceRootDirectories.next(), locale);
                }
                context.setCurrentPackage(results);
            }
        });
        sink.section1_();
    }

    /**
     * Print section title.
     *
     * @param sink
     *            the sink
     * @param title
     *            the title
     */
    private void printSectionTitle(Sink sink, String title) {
        sink.sectionTitle1();
        sink.text(title);
        sink.sectionTitle1_();
    }

    /**
     * Print source directory title.
     *
     * @param sink
     *            the sink
     * @param sourceDirectory
     *            the source directory
     * @param locale
     *            the locale
     */
    private void printSourceDirectoryTitle(Sink sink, String sourceDirectory, Locale locale) {
        sink.sectionTitle2();
        sink.text(getCodeNarcMessages(locale).getString("report.codenarc.source_directory") + KEY_VALUE_SEPARATOR);
        sink.italic();
        sink.text(sourceDirectory);
        sink.italic_();
        sink.sectionTitle2_();
    }

    /**
     * Print sub sub section title.
     *
     * @param sink
     *            the sink
     * @param title
     *            the title
     */
    private void printSubSubSectionTitle(Sink sink, String title) {
        sink.sectionTitle3();
        sink.text(title);
        sink.sectionTitle3_();
    }

    /**
     * Print key value.
     *
     * @param sink
     *            the sink
     * @param key
     *            the key
     * @param value
     *            the value
     */
    private void printKeyValue(Sink sink, String key, String value) {
        sink.paragraph();
        sink.text(key + KEY_VALUE_SEPARATOR);
        sink.italic();
        sink.text(value);
        sink.italic_();
        sink.paragraph_();
    }

    /**
     * Print paragraph.
     *
     * @param sink
     *            the sink
     * @param paragraphText
     *            the paragraph text
     */
    private void printParagraph(Sink sink, String paragraphText) {
        sink.paragraph();
        sink.text(paragraphText);
        sink.paragraph_();
    }

    /**
     * Print table.
     *
     * @param <T>
     *            the t
     * @param sink
     *            the sink
     * @param renderer
     *            the renderer
     * @param elements
     *            the elements
     */
    private <T> void printTable(Sink sink, TableRenderer<T> renderer, List<T> elements) {
        renderer.renderTable(sink, elements);
    }

    /**
     * Print result table.
     *
     * @param sink
     *            the sink
     * @param renderer
     *            the renderer
     * @param root
     *            the root
     * @param include
     *            the include
     */
    private void printResultTable(Sink sink, TableRenderer<Results> renderer, Results root,
            Predicate<Results> include) {
        renderer.renderTable(sink, renderingCallback -> resultWalker.walk(root, include, renderingCallback));
    }

    /**
     * Has violations.
     *
     * @param input
     *            the input
     *
     * @return true, if successful
     */
    private boolean hasViolations(CodeNarcAnalysis input) {
        return input.getResults().getNumberOfFilesWithViolations(MAX_PRIORITY, true) > 0;
    }

    /**
     * To file path.
     *
     * @param directory
     *            the directory
     * @param file
     *            the file
     *
     * @return the string
     */
    private String toFilePath(Results directory, Results file) {
        return (StringUtils.isBlank(directory.getPath()) ? "" : directory.getPath() + "/") + file.getPath();
    }

    /**
     * Is source root.
     *
     * @param results
     *            the results
     *
     * @return true, if successful
     */
    private boolean isSourceRoot(Results results) {
        return results.getPath().isBlank();
    }

    /**
     * The Class CurrentPackageContext.
     */
    @Getter
    @Setter
    private static class CurrentPackageContext {

        /** The current package. */
        private Results currentPackage;

        /**
         * Instantiates a new current package context.
         */
        private CurrentPackageContext() {
        }
    }
}
