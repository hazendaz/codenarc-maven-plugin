/*
 *    Copyright 2020-2027 the original author or authors.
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;

import io.github.crizzis.codenarc.util.MavenProjectTest;
import io.github.crizzis.codenarc.util.MinimalDocumentBuilderFactory;
import io.github.crizzis.codenarc.util.Phrasify;
import io.github.crizzis.codenarc.util.ProjectRoot;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.maven.executor.ExecutorHelper;
import org.apache.maven.executor.ExecutorRequest;
import org.apache.maven.executor.ExecutorResult;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.util.DefaultLocale;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;
import org.xmlunit.xpath.JAXPXPathEngine;

/**
 * The Class CodeNarcGoalIT.
 */
@DefaultLocale("en-US")
@DisplayNameGeneration(Phrasify.class)
public class CodeNarcGoalIT {

    /** The xml factory. */
    private final JAXPXPathEngine xpath = new JAXPXPathEngine();
    /** The xml factory. */
    private static final DocumentBuilderFactory XML_FACTORY = MinimalDocumentBuilderFactory.newMinimalInstance();

    /** The xml builder. */
    private DocumentBuilder xmlBuilder = XML_FACTORY.newDocumentBuilder();

    /**
     * Instantiates a new code narc goal it.
     *
     * @throws ParserConfigurationException
     *             the parser configuration exception
     */
    public CodeNarcGoalIT() throws ParserConfigurationException {
    }

    /**
     * Codenarc minimal config should succeed.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/codenarc-minimal-config")
    void codenarcMinimalConfig_shouldSucceed(@ProjectRoot File projectRoot) throws Exception {
        // when
        executeMaven(projectRoot, "site");

        // then
        verifyFilePresent(projectRoot, "target/CodeNarc.xml");
        verifyFilePresent(projectRoot, "target/site/codenarc.html");
        Document codenarcHtml = parseXml(projectRoot, "target/site/codenarc.html");
        assertThat(xpath.evaluate("//main[@id='bodyColumn']/section[1]/h1/text()", codenarcHtml))
                .isEqualTo("CodeNarc Report");
        assertThat(xpath.evaluate("//main[@id='bodyColumn']/section[2]/h1/text()", codenarcHtml)).isEqualTo("Summary");
        assertThat(xpath.evaluate("//main[@id='bodyColumn']/section[3]/h1/text()", codenarcHtml))
                .isEqualTo("Package Summary");
        assertThat(xpath.evaluate("//main[@id='bodyColumn']/section[4]/h1/text()", codenarcHtml)).isEqualTo("Files");
        assertThat(xpath.selectNodes(
                fileViolationPath("com/example/TestClassWithSomeViolations.groovy", "BrokenNullCheck"), codenarcHtml))
                        .isNotEmpty();
        assertThat(xpath.selectNodes(
                fileViolationPath("com/example/TestClassWithSomeViolations.groovy", "DuplicateMapKey"), codenarcHtml))
                        .isNotEmpty();
        assertThat(xpath.selectNodes(
                fileViolationPath("com/example/nestedpackage/TestClassWithSomeMoreViolations.groovy", "DeadCode"),
                codenarcHtml)).isNotEmpty();
        assertThat(
                xpath.selectNodes(fileViolationPath("com/example/nestedpackage/TestClassWithSomeMoreViolations.groovy",
                        "EmptyIfStatement"), codenarcHtml)).isNotEmpty();
    }

    /**
     * Codenarc custom config should succeed.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/codenarc-custom-config")
    void codenarcCustomConfig_shouldSucceed(@ProjectRoot File projectRoot) throws Exception {
        // when
        executeMaven(projectRoot, "codenarc:codenarc");

        // then
        verifyFilePresent(projectRoot, "target/reports/CodeNarc.xml");
        verifyFilePresent(projectRoot, "target/reports/codenarc.html");
        Document codenarcHtml = parseXml(projectRoot, "target/reports/codenarc.html");
        assertThat(xpath.selectNodes(sourceDirectoryPath("src/main/additional"), codenarcHtml)).isNotEmpty();
        assertThat(xpath.selectNodes(
                fileViolationPath("com/example/TestClassIncluded.groovy", "ClassEndsWithBlankLine"), codenarcHtml))
                        .isNotEmpty();
        assertThat(xpath.selectNodes(
                fileViolationPath("com/example/TestClassWithSomeViolationsIncluded.groovy", "SpaceAroundMapEntryColon"),
                codenarcHtml)).isNotEmpty();
        assertThat(xpath.selectNodes(fileViolationPath(
                "com/example/nestedpackage/TestClassWithSomeMoreViolationsExcluded.groovy", "DeadCode"), codenarcHtml))
                        .isEmpty();
    }

    /**
     * Codenarc should skip report generation when configured to skip.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/codenarc-custom-config")
    void codenarcCustomConfig_shouldSkipExecution_whenSkipEnabled(@ProjectRoot File projectRoot) throws Exception {
        // when
        ExecutorResult result = executeMaven(projectRoot, "-Dcodenarc.skip=true", "site");

        // then
        assertThat(result.stdOutString().orElse("") + result.stdErrString().orElse(""))
                .contains("Plugin execution skipped");
        assertFalse(Files.exists(projectRoot.toPath().resolve("target/reports/CodeNarc.xml")));
        assertFalse(Files.exists(projectRoot.toPath().resolve("target/site/codenarc.html")));
    }

    /**
     * Codenarc should skip HTML report generation when XML output is disabled.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/codenarc-custom-config")
    void codenarcCustomConfig_shouldSkipHtmlReport_whenXmlOutputDisabled(@ProjectRoot File projectRoot)
            throws Exception {
        // when
        ExecutorResult result = executeMaven(projectRoot, "-Dcodenarc.xmlOutput=false", "codenarc:codenarc");

        // then
        assertThat(result.stdOutString().orElse("") + result.stdErrString().orElse(""))
                .contains("not found - skipping HTML report generation");
        assertFalse(Files.exists(projectRoot.toPath().resolve("target/reports/CodeNarc.xml")));
        assertFalse(Files.exists(projectRoot.toPath().resolve("target/reports/codenarc.html")));
    }

    /**
     * Help should list goals without parameter details by default.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-minimal-config-no-violations")
    void help_shouldListGoalsWithoutParameterDetails_byDefault(@ProjectRoot File projectRoot) throws Exception {
        String output = outputOf(executeMaven(projectRoot, "codenarc:help"));

        assertThat(output).contains(System.getProperty("codenarc.plugin.banner"));
        assertThat(output).contains("This plugin has 3 goals:");
        assertThat(output).contains("\ncodenarc:codenarc\n");
        assertThat(output).contains("\ncodenarc:help\n");
        assertThat(output).contains("\ncodenarc:verify\n");
        assertThat(output).doesNotContain("Available parameters:");
        assertFalse(Files.exists(projectRoot.toPath().resolve("target/CodeNarc.xml")));
    }

    /**
     * Help should show parameter details for selected goal.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-minimal-config-no-violations")
    void help_shouldShowParameterDetailsForSelectedGoal(@ProjectRoot File projectRoot) throws Exception {
        String output = outputOf(executeMaven(projectRoot, "codenarc:help", "-Dgoal=verify", "-Ddetail=true"));

        assertThat(output).contains("\ncodenarc:verify\n");
        assertThat(output).doesNotContain("\ncodenarc:codenarc\n");
        assertThat(output).doesNotContain("\ncodenarc:help\n");
        assertThat(output).doesNotContain("This plugin has 3 goals:");
        assertThat(output).contains("Available parameters:");
        assertThat(output).contains("includeTests (Default: false)");
        assertThat(output).contains("maxPriority2Violations (Default: -1)");
        assertThat(output).contains("User property: codenarc.maxPriority2Violations");
        assertThat(output).contains("xmlOutput (Default: true)");
        assertThat(output).contains("Required: Yes");
        assertThat(output).contains("User property: codenarc.xmlOutput");
    }

    /**
     * Help should not list goals when selected goal does not exist.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-minimal-config-no-violations")
    void help_shouldNotListGoals_whenSelectedGoalDoesNotExist(@ProjectRoot File projectRoot) throws Exception {
        String output = outputOf(executeMaven(projectRoot, "codenarc:help", "-Dgoal=missing", "-Ddetail=true"));

        assertThat(output).contains(System.getProperty("codenarc.plugin.banner"));
        assertThat(output).doesNotContain("\ncodenarc:codenarc\n");
        assertThat(output).doesNotContain("\ncodenarc:help\n");
        assertThat(output).doesNotContain("\ncodenarc:verify\n");
        assertThat(output).doesNotContain("Available parameters:");
    }

    /**
     * Help should respect formatting and fall back for invalid values.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-minimal-config-no-violations")
    void help_shouldRespectFormattingAndFallBackForInvalidValues(@ProjectRoot File projectRoot) throws Exception {
        String defaultOutput = outputOf(executeMaven(projectRoot, "codenarc:help", "-Dgoal=help", "-Ddetail=true"));
        String invalidOutput = outputOf(executeMaven(projectRoot, "codenarc:help", "-Dgoal=help", "-Ddetail=true",
                "-DlineLength=0", "-DindentSize=-1"));
        String customOutput = outputOf(executeMaven(projectRoot, "codenarc:help", "-Dgoal=help", "-Ddetail=true",
                "-DlineLength=48", "-DindentSize=4"));

        assertThat(invalidOutput).contains("The parameter 'lineLength' should be positive, using '80' as default.");
        assertThat(invalidOutput).contains("The parameter 'indentSize' should be positive, using '2' as default.");
        assertThat(helpText(invalidOutput)).isEqualTo(helpText(defaultOutput));
        assertThat(customOutput).contains("\n        detail (Default: false)\n");
        assertThat(customOutput).contains("""

                            If true, display all settable
                            properties for each goal.
                """);
        assertThat(customOutput).contains("lineLength (Default: 80)");
        assertThat(customOutput).contains("indentSize (Default: 2)");
    }

    /**
     * Output of.
     *
     * @param result
     *            the result
     *
     * @return the string
     */
    private String outputOf(ExecutorResult result) {
        return result.stdOutString().orElse("") + result.stdErrString().orElse("");
    }

    /**
     * Help text.
     *
     * @param output
     *            the output
     *
     * @return the string
     */
    private String helpText(String output) {
        int start = output.indexOf("[INFO] " + System.getProperty("codenarc.plugin.banner"));
        int end = output.indexOf("[INFO] ------------------------------------------------------------------------",
                start);
        assertThat(start >= 0 && end > start).as("Help output is missing").isTrue();
        return output.substring(start, end);
    }

    /**
     * Execute Maven.
     *
     * @param projectRoot
     *            the project root
     * @param goals
     *            the Maven goals
     *
     * @return the executor result
     *
     * @throws Exception
     *             the exception
     */
    private ExecutorResult executeMaven(File projectRoot, String... goals) throws Exception {
        try (ExecutorHelper executor = ExecutorHelper
                .forMavenInstallation(ExecutorRequest.discoverInstallationDirectory(), ExecutorHelper.Mode.FORKED)) {
            ExecutorRequest.Builder requestBuilder = ExecutorRequest.mavenBuilder().cwd(projectRoot.toPath())
                    .arguments(goals).grabOutputAsString(true);

            String jacocoAgent = System.getProperty("jacoco.agent");

            if (jacocoAgent != null && !jacocoAgent.isBlank()) {
                requestBuilder.jvmArgument(jacocoAgent);
            }

            ExecutorRequest request = requestBuilder.build();
            ExecutorResult result = executor.execute(request);
            String output = result.stdOutString().orElse("") + result.stdErrString().orElse("");

            assertThat(result.success()).as("Maven execution failed:\n%s", output).isTrue();
            assertThat(output).as("Maven reported errors:\n%s", output).doesNotContain("[ERROR]");
            return result;
        }
    }

    /**
     * Verify file present.
     *
     * @param projectRoot
     *            the project root
     * @param path
     *            the relative file path
     */
    private void verifyFilePresent(File projectRoot, String path) {
        assertThat(Files.isRegularFile(projectRoot.toPath().resolve(path))).isTrue();
    }

    /**
     * Source directory path.
     *
     * @param sourceDirectoryPath
     *            the source directory path
     *
     * @return the string
     */
    private String sourceDirectoryPath(String sourceDirectoryPath) {
        return "//h2[text() = 'Source Directory: ']/i[text() = '" + sourceDirectoryPath + "']";
    }

    /**
     * File violation path.
     *
     * @param fileName
     *            the file name
     * @param violation
     *            the violation
     *
     * @return the string
     */
    private String fileViolationPath(final String fileName, final String violation) {
        return "//h3[text() = '" + fileName + "']/following-sibling::table[1]/tr/td[text() = '" + violation + "']";
    }

    /**
     * Parse xml.
     *
     * @param parent
     *            the parent
     * @param path
     *            the path
     *
     * @return the document
     *
     * @throws SAXException
     *             the sax exception
     * @throws IOException
     *             the io exception
     */
    private Document parseXml(File parent, String path) throws SAXException, IOException {
        return xmlBuilder.parse((parent == null ? Path.of("") : parent.toPath()).resolve(path).toFile());
    }

}
