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
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

/**
 * The Class VerifyGoalIT.
 */
@DisplayNameGeneration(Phrasify.class)
class VerifyGoalIT {

    /** The xml factory. */
    private static final DocumentBuilderFactory XML_FACTORY = MinimalDocumentBuilderFactory.newMinimalInstance();

    /** The xml builder. */
    private final DocumentBuilder xmlBuilder = XML_FACTORY.newDocumentBuilder();

    /**
     * Instantiates a new verify goal it.
     *
     * @throws ParserConfigurationException
     *             the parser configuration exception
     */
    VerifyGoalIT() throws ParserConfigurationException {
    }

    /**
     * Verify minimal config should succeed.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-minimal-config-no-violations")
    void verifyMinimalConfig_shouldSucceed(@ProjectRoot File projectRoot) throws Exception {
        // when
        ExecutorResult result = executeMaven(projectRoot, "verify");

        // then
        assertTrue(result.success(), getOutput(result));
        assertTrue(Files.isRegularFile(projectRoot.toPath().resolve("target/CodeNarc.xml")));
        Document codeNarcReport = parseXml(projectRoot, "target/CodeNarc.xml");
        assertThat(codeNarcReport, hasProjectName("verify-minimal-config-no-violations"));
        assertOutputContains(result, "CodeNarc completed: (p1=0; p2=0; p3=0)");
        assertNoErrors(result);
    }

    /**
     * Verify should analyze test sources without main sources when configured.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-minimal-config-no-violations")
    void verifyMinimalConfig_shouldAnalyzeTestSourcesOnly_whenConfigured(@ProjectRoot File projectRoot)
            throws Exception {
        // when
        ExecutorResult result = executeMaven(projectRoot, "-Dcodenarc.includeMain=false",
                "-Dcodenarc.includeTests=true", "verify");

        // then
        assertTrue(result.success(), getOutput(result));
        Document codeNarcReport = parseXml(projectRoot, "target/CodeNarc.xml");
        assertThat(codeNarcReport, includesSourceDirectory(1, "src/test/groovy"));
        assertThat(codeNarcReport, includesFile("TestClassWithTestSourceViolations.groovy"));
        assertThat(codeNarcReport, not(includesFile("TestClassWithoutViolations.groovy")));
    }

    /**
     * Verify should continue analysis without writing XML when output is disabled.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-minimal-config-violations-above-threshold")
    void verifyMinimalConfig_shouldEnforceThreshold_whenXmlOutputDisabled(@ProjectRoot File projectRoot)
            throws Exception {
        // when
        ExecutorResult result = executeMaven(projectRoot, "-Dcodenarc.xmlOutput=false", "verify");

        // then
        assertFalse(result.success());
        assertOutputContains(result, "totalPriority2Violations exceeded threshold of 3 errors with 5");
        assertFalse(Files.exists(projectRoot.toPath().resolve("target/CodeNarc.xml")));
    }

    /**
     * Verify minimal config should fail when violations above threshold.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-minimal-config-violations-above-threshold")
    void verifyMinimalConfig_shouldFail_whenViolationsAboveThreshold(@ProjectRoot File projectRoot) throws Exception {
        // when
        ExecutorResult result = executeMaven(projectRoot, "verify");

        // then
        assertFalse(result.success());
        assertThat(getOutput(result), containsString("totalPriority2Violations exceeded threshold of 3 errors with 5"));
        assertOutputContains(result, "CodeNarc completed: (p1=0; p2=5; p3=0)");

        assertTrue(Files.isRegularFile(projectRoot.toPath().resolve("target/CodeNarc.xml")));
        Document codeNarcReport = parseXml(projectRoot, "target/CodeNarc.xml");
        assertThat(codeNarcReport, includesSourceDirectory(1, "src/main/groovy"));
    }

    /**
     * Verify custom config should respect custom settings.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-custom-config")
    void verifyCustomConfig_shouldRespectCustomSettings(@ProjectRoot File projectRoot) throws Exception {
        // when
        ExecutorResult result = executeMaven(projectRoot, "codenarc:verify");

        // then
        assertTrue(result.success(), getOutput(result));
        assertOutputContains(result, "Using rule sets: rulesets/formatting.xml");
        assertOutputContains(result, "custom.xml");
        assertOutputContains(result, "CodeNarc completed: (p1=0; p2=6; p3=10)");

        assertTrue(Files.isRegularFile(projectRoot.toPath().resolve("target/reports/CodeNarc.xml")));
        Document codeNarcReport = parseXml(projectRoot, "target/reports/CodeNarc.xml");
        assertThat(codeNarcReport, includesSourceDirectory(1, "src/main/groovy"));
        assertThat(codeNarcReport, includesSourceDirectory(2, "src/main/additional"));
        assertThat(codeNarcReport, includesSourceDirectory(3, "src/test/groovy"));
        assertThat(codeNarcReport, includesFile("TestClassIncluded.groovy"));
        assertThat(codeNarcReport, not(includesFile("TestClassWithSomeMoreViolationsExcluded.groovy")));
    }

    /**
     * Verify should report an analysis error when a custom ruleset cannot be loaded.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-custom-config")
    void verifyCustomConfig_shouldFailClearly_whenRulesetIsMalformed(@ProjectRoot File projectRoot) throws Exception {
        // given
        Files.writeString(projectRoot.toPath().resolve("custom.xml"), "<ruleset>");

        // when
        ExecutorResult result = executeMaven(projectRoot, "codenarc:verify");

        // then
        assertFalse(result.success());
        assertOutputContains(result, "Failed to execute CodeNarc analysis");
    }

    /**
     * Verify custom config should not run when execution skipped.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-custom-config")
    void verifyCustomConfig_shouldNotRun_whenExecutionSkipped(@ProjectRoot File projectRoot) throws Exception {
        // when
        ExecutorResult result = executeMaven(projectRoot, "-P", "profile-with-codenarc-verify-disabled", "verify");

        // then
        assertTrue(result.success(), getOutput(result));
        assertNoErrors(result);
        assertOutputContains(result, "Plugin execution skipped");
        assertFalse(Files.exists(projectRoot.toPath().resolve("target/reports/CodeNarc.xml")));
    }

    /**
     * Verify preexisting report should consume preexisting report correctly.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-preexisting-report")
    void verifyPreexistingReport_shouldConsumePreexistingReportCorrectly(@ProjectRoot File projectRoot)
            throws Exception {
        // when
        ExecutorResult generateResult = executeMaven(projectRoot, "codenarc:verify@generate-report");

        // then
        assertTrue(generateResult.success(), getOutput(generateResult));
        assertOutputContains(generateResult, "CodeNarc completed: (p1=0; p2=5; p3=0)");
        assertTrue(Files.isRegularFile(projectRoot.toPath().resolve("target/CodeNarc.xml")));

        // when
        ExecutorResult consumeResult = executeMaven(projectRoot, "codenarc:verify@consume-report");

        // then
        assertFalse(consumeResult.success());
        assertOutputContains(consumeResult, "Parsing completed: (p1=0; p2=5; p3=0)");
        assertOutputContains(consumeResult, "totalPriority2Violations exceeded threshold of 3 errors with 5");
    }

    /**
     * Verify should report a useful error when an existing report is malformed.
     *
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-preexisting-report")
    void verifyPreexistingReport_shouldFailClearly_whenMalformed(@ProjectRoot File projectRoot) throws Exception {
        // given
        Path report = projectRoot.toPath().resolve("target/CodeNarc.xml");
        Files.createDirectories(report.getParent());
        Files.writeString(report, "<CodeNarc version=\"test\"><Unexpected /></CodeNarc>");

        // when
        ExecutorResult result = executeMaven(projectRoot, "codenarc:verify@consume-report");

        // then
        assertFalse(result.success());
        assertOutputContains(result, "Could not parse:");
    }

    /**
     * Execute Maven.
     *
     * @param projectRoot
     *            the project root
     * @param arguments
     *            the Maven arguments
     *
     * @return the execution result
     *
     * @throws Exception
     *             the exception
     */
    private ExecutorResult executeMaven(File projectRoot, String... arguments) throws Exception {
        try (ExecutorHelper executor = ExecutorHelper
                .forMavenInstallation(ExecutorRequest.discoverInstallationDirectory(), ExecutorHelper.Mode.FORKED)) {
            ExecutorRequest.Builder requestBuilder = ExecutorRequest.mavenBuilder().cwd(projectRoot.toPath())
                    .arguments(arguments).grabOutputAsString(true);

            String jacocoAgent = System.getProperty("jacoco.agent");

            if (jacocoAgent != null && !jacocoAgent.isBlank()) {
                requestBuilder.jvmArgument(jacocoAgent);
            }

            return executor.execute(requestBuilder.build());
        }
    }

    /**
     * Assert output contains text.
     *
     * @param result
     *            the execution result
     * @param expected
     *            the expected text
     */
    private void assertOutputContains(ExecutorResult result, String expected) {
        assertThat(getOutput(result), containsString(expected));
    }

    /**
     * Assert output contains no Maven errors.
     *
     * @param result
     *            the execution result
     */
    private void assertNoErrors(ExecutorResult result) {
        assertThat(getOutput(result), not(containsString("[ERROR]")));
    }

    /**
     * Includes source directory.
     *
     * @param index
     *            the index
     * @param sourceDirectory
     *            the source directory
     *
     * @return the matcher
     */
    private Matcher<Node> includesSourceDirectory(int index, String sourceDirectory) {
        return hasXPath("/CodeNarc/Project/SourceDirectory[" + index + "]", equalTo(sourceDirectory));
    }

    /**
     * Has project name.
     *
     * @param projectName
     *            the project name
     *
     * @return the matcher
     */
    private Matcher<Node> hasProjectName(String projectName) {
        return hasXPath("/CodeNarc/Project/@title", equalTo(projectName));
    }

    /**
     * Includes file.
     *
     * @param filename
     *            the filename
     *
     * @return the matcher
     */
    private Matcher<Node> includesFile(String filename) {
        return hasXPath("/CodeNarc/Package/File[@name='" + filename + "']");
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

    /**
     * Get output.
     *
     * @param result
     *            the result
     *
     * @return the string
     */
    private String getOutput(ExecutorResult result) {
        return result.stdOutString().orElse("") + result.stdErrString().orElse("");
    }

}
