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
package io.github.crizzis.codenarc;

import java.util.ArrayList;
import java.util.List;

import lombok.experimental.UtilityClass;

import org.codenarc.results.DirectoryResults;
import org.codenarc.results.FileResults;
import org.codenarc.results.Results;
import org.codenarc.rule.Rule;
import org.codenarc.rule.StubRule;
import org.codenarc.rule.Violation;

/**
 * The Class ResultsSamples.
 */
@UtilityClass
public final class ResultsSamples {

    /**
     * Instantiates a new results samples.
     */
    public ResultsSamples() {
    }

    /**
     * Empty results.
     *
     * @return the results
     */
    public static Results emptyResults() {
        return root(0, List.of());
    }

    /**
     * Default package single file results.
     *
     * @return the results
     */
    public static Results defaultPackageSingleFileResults() {
        return root(1, List.of(directory("", 1, List.of(sampleApplicationFile()))));
    }

    /**
     * Default package multiple files results.
     *
     * @return the results
     */
    public static Results defaultPackageMultipleFilesResults() {
        return root(2, List.of(directory("", 2, List.of(sampleMessageITFile(), outgoingMessageITFile()))));
    }

    /**
     * Regular package multiple files results.
     *
     * @return the results
     */
    public static Results regularPackageMultipleFilesResults() {
        return root(2,
                List.of(nestedDirectory(
                        List.of("", "com", "com/example", "com/example/nestedone", "com/example/nestedone/nestedtwo",
                                "com/example/nestedone/nestedtwo/nestedthree",
                                "com/example/nestedone/nestedtwo/nestedthree/nestedfour",
                                "com/example/nestedone/nestedtwo/nestedthree/nestedfour/nestedfive",
                                "com/example/nestedone/nestedtwo/nestedthree/nestedfour/nestedfive/packageone"),
                        2, List.of(sampleMessageITFile(), outgoingMessageITFile()))));
    }

    /**
     * Multiple packages results.
     *
     * @return the results
     */
    public static Results multiplePackagesResults() {
        return root(4, List.of(nestedDirectory(List.of("", "com", "com/example"), 4,
                List.of(sampleApplicationFile(),
                        directory("com/example/packageone", 2, List.of(sampleMessageITFile(), outgoingMessageITFile())),
                        directory("com/example/packageonetwo", 1, List.of(messageStoreTestFile()))))));
    }

    /**
     * Multiple sources results.
     *
     * @return the results
     */
    public static Results multipleSourcesResults() {
        return root(
                2, List
                        .of(nestedDirectory(List.of("", "com", "com/example"), 1, List.of(sampleApplicationFile())),
                                nestedDirectory(
                                        List.of("", "com", "com/example", "com/example/packageone",
                                                "com/example/packageone/packagetwo"),
                                        1, List.of(outgoingMessageITFile()))));
    }

    /**
     * Sample application file.
     *
     * @return the results
     */
    private static Results sampleApplicationFile() {
        return file("SampleApplication.groovy",
                List.of(violation(18, "private TestConsumer testConsumer",
                        "The field testConsumer is not used within the class SampleApplication",
                        rule("UnusedPrivateField", 2))));
    }

    /**
     * Sample message it file.
     *
     * @return the results
     */
    private static Results sampleMessageITFile() {
        return file("SampleMessageIT.groovy", List.of(
                violation(15, "import static javax.mail.Flags.Flag.SEEN",
                        "Static imports should appear before normal imports", rule("MisorderedStaticImports", 3)),
                violation(16, "import static javax.mail.Message.RecipientType.TO",
                        "Static imports should appear before normal imports", rule("MisorderedStaticImports", 3)),
                violation(17, "import static com.example.Definition.SAMPLE_DEFINITION",
                        "Static imports should appear before normal imports", rule("MisorderedStaticImports", 3)),
                violation(22, "private TestProcessor processor",
                        "The field processor is not used within the class SampleMessageIT",
                        rule("UnusedPrivateField", 2))));
    }

    /**
     * Outgoing message it file.
     *
     * @return the results
     */
    private static Results outgoingMessageITFile() {
        return file("OutgoingMessageIT.groovy", List.of(
                violation(6, "import static com.example.Samples.SAMPLE_CODE",
                        "Static imports should appear before normal imports", rule("MisorderedStaticImports", 3)),
                violation(13, "import com.example.MessageStatus",
                        "The [com.example.MessageStatus] import is never referenced", rule("UnusedImport", 3)),
                violation(16, "import static com.example.MessageStatus.SENT",
                        "Static imports should appear before normal imports", rule("MisorderedStaticImports", 3))));
    }

    /**
     * Message store test file.
     *
     * @return the results
     */
    private static Results messageStoreTestFile() {
        return file("MessageStoreTest.groovy", List.of(violation(6, "import static com.example.Direction.INCOMING",
                "Static imports should appear before normal imports", rule("MisorderedStaticImports", 3))));
    }

    /**
     * Root.
     *
     * @param numberOfFiles
     *            the number of files
     * @param children
     *            the children
     *
     * @return the results
     */
    private static Results root(int numberOfFiles, List<Results> children) {
        return directory(null, numberOfFiles, children);
    }

    /**
     * Directory.
     *
     * @param path
     *            the path
     * @param numberOfFiles
     *            the number of files
     * @param children
     *            the children
     *
     * @return the directory results
     */
    private static DirectoryResults directory(String path, int numberOfFiles, List<Results> children) {
        DirectoryResults result = new DirectoryResults(path);
        children.forEach(result::addChild);
        return result;
    }

    /**
     * Nested directory.
     *
     * @param paths
     *            the paths
     * @param numberOfFiles
     *            the number of files
     * @param children
     *            the children
     *
     * @return the results
     */
    private static Results nestedDirectory(List<String> paths, int numberOfFiles, List<Results> children) {
        DirectoryResults rootDirectory = directory(paths.get(0), numberOfFiles, new ArrayList<>());
        DirectoryResults leafDirectory = rootDirectory;
        for (var path : paths.subList(1, paths.size())) {
            DirectoryResults next = directory(path, numberOfFiles, new ArrayList<>());
            leafDirectory.addChild(next);
            leafDirectory = next;
        }
        children.forEach(leafDirectory::addChild);
        return rootDirectory;
    }

    /**
     * File.
     *
     * @param name
     *            the name
     * @param violations
     *            the violations
     *
     * @return the results
     */
    private static Results file(String name, List<Violation> violations) {
        return new FileResults(name, violations);
    }

    /**
     * Violation.
     *
     * @param lineNumber
     *            the line number
     * @param sourceLine
     *            the source line
     * @param message
     *            the message
     * @param rule
     *            the rule
     *
     * @return the violation
     */
    private static Violation violation(int lineNumber, String sourceLine, String message, Rule rule) {
        Violation result = new Violation();
        result.setLineNumber(lineNumber);
        result.setMessage(message);
        result.setSourceLine(sourceLine);
        result.setRule(rule);
        return result;
    }

    /**
     * Rule.
     *
     * @param name
     *            the name
     * @param priority
     *            the priority
     *
     * @return the rule
     */
    private static Rule rule(String name, int priority) {
        StubRule stubRule = new StubRule(priority);
        stubRule.setName(name);
        return stubRule;
    }

}
