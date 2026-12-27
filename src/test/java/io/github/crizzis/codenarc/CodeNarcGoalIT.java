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

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasXPath;
import static org.hamcrest.Matchers.not;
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
import org.hamcrest.Matcher;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.util.DefaultLocale;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/**
 * The Class CodeNarcGoalIT.
 */
@DefaultLocale("en-US")
@DisplayNameGeneration(Phrasify.class)
public class CodeNarcGoalIT {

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
        assertThat(codenarcHtml, hasSection(1, "CodeNarc Report"));
        assertThat(codenarcHtml, hasSection(2, "Summary"));
        assertThat(codenarcHtml, hasSection(3, "Package Summary"));
        assertThat(codenarcHtml, hasSection(4, "Files"));
        assertThat(codenarcHtml, hasFileViolation("com/example/TestClassWithSomeViolations.groovy", "BrokenNullCheck"));
        assertThat(codenarcHtml, hasFileViolation("com/example/TestClassWithSomeViolations.groovy", "DuplicateMapKey"));
        assertThat(codenarcHtml,
                hasFileViolation("com/example/nestedpackage/TestClassWithSomeMoreViolations.groovy", "DeadCode"));
        assertThat(codenarcHtml, hasFileViolation("com/example/nestedpackage/TestClassWithSomeMoreViolations.groovy",
                "EmptyIfStatement"));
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
        assertThat(codenarcHtml, hasSourceDirectory("src/main/additional"));
        assertThat(codenarcHtml, hasFileViolation("com/example/TestClassIncluded.groovy", "ClassEndsWithBlankLine"));
        assertThat(codenarcHtml,
                hasFileViolation("com/example/TestClassWithSomeViolationsIncluded.groovy", "SpaceAroundMapEntryColon"));
        assertThat(codenarcHtml,
                not(hasFileViolation("com/example/nestedpackage/TestClassWithSomeMoreViolationsExcluded.groovy",
                        "DeadCode")));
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
        assertThat(result.stdOutString().orElse("") + result.stdErrString().orElse(""),
                containsString("Plugin execution skipped"));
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
        assertThat(result.stdOutString().orElse("") + result.stdErrString().orElse(""),
                containsString("not found - skipping HTML report generation"));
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

        assertThat(output, containsString("CodeNarc Maven Plugin 1.0.0-SNAPSHOT"));
        assertThat(output, containsString("This plugin has 3 goals:"));
        assertThat(output, containsString("\ncodenarc:codenarc\n"));
        assertThat(output, containsString("\ncodenarc:help\n"));
        assertThat(output, containsString("\ncodenarc:verify\n"));
        assertThat(output, not(containsString("Available parameters:")));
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

        assertThat(output, containsString("\ncodenarc:verify\n"));
        assertThat(output, not(containsString("\ncodenarc:codenarc\n")));
        assertThat(output, not(containsString("\ncodenarc:help\n")));
        assertThat(output, not(containsString("This plugin has 3 goals:")));
        assertThat(output, containsString("Available parameters:"));
        assertThat(output, containsString("includeTests (Default: false)"));
        assertThat(output, containsString("maxPriority2Violations (Default: -1)"));
        assertThat(output, containsString("User property: codenarc.maxPriority2Violations"));
        assertThat(output, containsString("xmlOutput (Default: true)"));
        assertThat(output, containsString("Required: Yes"));
        assertThat(output, containsString("User property: codenarc.xmlOutput"));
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

        assertThat(output, containsString("CodeNarc Maven Plugin 1.0.0-SNAPSHOT"));
        assertThat(output, not(containsString("\ncodenarc:codenarc\n")));
        assertThat(output, not(containsString("\ncodenarc:help\n")));
        assertThat(output, not(containsString("\ncodenarc:verify\n")));
        assertThat(output, not(containsString("Available parameters:")));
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

        assertThat(invalidOutput,
                containsString("The parameter 'lineLength' should be positive, using '80' as default."));
        assertThat(invalidOutput,
                containsString("The parameter 'indentSize' should be positive, using '2' as default."));
        assertThat(helpText(invalidOutput), equalTo(helpText(defaultOutput)));
        assertThat(customOutput, containsString("\n        detail (Default: false)\n"));
        assertThat(customOutput, containsString("""

                            If true, display all settable
                            properties for each goal.
                """));
        assertThat(customOutput, containsString("lineLength (Default: 80)"));
        assertThat(customOutput, containsString("indentSize (Default: 2)"));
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
        int start = output.indexOf("[INFO] CodeNarc Maven Plugin ");
        int end = output.indexOf("[INFO] ------------------------------------------------------------------------",
                start);
        assertThat("Help output is missing", start >= 0 && end > start, equalTo(true));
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

            assertThat("Maven execution failed:\n" + output, result.success(), equalTo(true));
            assertThat("Maven reported errors:\n" + output, output, not(containsString("[ERROR]")));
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
        assertThat(Files.isRegularFile(projectRoot.toPath().resolve(path)), equalTo(true));
    }

    /**
     * Has source directory.
     *
     * @param sourceDirectoryPath
     *            the source directory path
     *
     * @return the matcher
     */
    private Matcher<Node> hasSourceDirectory(String sourceDirectoryPath) {
        return hasXPath("//h2[text() = 'Source Directory: ']/i[text() = '" + sourceDirectoryPath + "']");
    }

    /**
     * Has section.
     *
     * @param sectionIndex
     *            the section index
     * @param caption
     *            the caption
     *
     * @return the matcher
     */
    private Matcher<Node> hasSection(int sectionIndex, String caption) {
        return hasXPath("//main[@id='bodyColumn']/section[" + sectionIndex + "]/h1/text()", equalTo(caption));
    }

    /**
     * Has file violation.
     *
     * @param fileName
     *            the file name
     * @param violation
     *            the violation
     *
     * @return the matcher
     */
    private Matcher<Node> hasFileViolation(final String fileName, final String violation) {
        return hasXPath(
                "//h3[text() = '" + fileName + "']/following-sibling::table[1]/tr/td[text() = '" + violation + "']");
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
