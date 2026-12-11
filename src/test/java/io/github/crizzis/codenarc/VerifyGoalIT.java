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
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasXPath;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.crizzis.codenarc.util.MavenProjectTest;
import io.github.crizzis.codenarc.util.MinimalDocumentBuilderFactory;
import io.github.crizzis.codenarc.util.Phrasify;
import io.github.crizzis.codenarc.util.ProjectRoot;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.maven.shared.verifier.VerificationException;
import org.apache.maven.shared.verifier.Verifier;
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
    private static final DocumentBuilderFactory XML_FACTORY = MinimalDocumentBuilderFactory.newMinimalInstance();;

    /** The xml builder. */
    private DocumentBuilder xmlBuilder = XML_FACTORY.newDocumentBuilder();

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
     * @param verifier
     *            the verifier
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-minimal-config-no-violations")
    void verifyMinimalConfig_shouldSucceed(Verifier verifier, @ProjectRoot File projectRoot) throws Exception {
        // when
        verifier.executeGoal("verify");

        // then
        verifier.verifyFilePresent("target/CodeNarc.xml");
        Document codeNarcReport = parseXml(projectRoot, "target/CodeNarc.xml");
        assertThat(codeNarcReport, hasProjectName("verify-minimal-config-no-violations"));
        verifier.verifyTextInLog("CodeNarc completed: (p1=0; p2=0; p3=0)");
        verifier.verifyErrorFreeLog();
    }

    /**
     * Verify minimal config should fail when violations above threshold.
     *
     * @param verifier
     *            the verifier
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-minimal-config-violations-above-threshold")
    void verifyMinimalConfig_shouldFail_whenViolationsAboveThreshold(Verifier verifier, @ProjectRoot File projectRoot)
            throws Exception {
        // when, then
        VerificationException exception = assertThrows(VerificationException.class,
                () -> verifier.executeGoal("verify"));
        assertThat(exception.getMessage(), startsWith("Exit code was non-zero"));
        verifier.verifyTextInLog("CodeNarc completed: (p1=0; p2=5; p3=0)");
        verifier.verifyTextInLog("totalPriority2Violations exceeded threshold of 3 errors with 5");

        verifier.verifyFilePresent("target/CodeNarc.xml");
        Document codeNarcReport = parseXml(projectRoot, "target/CodeNarc.xml");
        assertThat(codeNarcReport, includesSourceDirectory(1, "src/main/groovy"));
    }

    /**
     * Verify custom config should respect custom settings.
     *
     * @param verifier
     *            the verifier
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-custom-config")
    void verifyCustomConfig_shouldRespectCustomSettings(Verifier verifier, @ProjectRoot File projectRoot)
            throws Exception {
        // when
        verifier.executeGoal("codenarc:verify");

        // then
        verifier.verifyTextInLog("Using rule sets: rulesets/formatting.xml");
        verifier.verifyTextInLog("custom.xml");
        verifier.verifyTextInLog("CodeNarc completed: (p1=0; p2=6; p3=10)");

        verifier.verifyFilePresent("target/reports/CodeNarc.xml");
        Document codeNarcReport = parseXml(projectRoot, "target/reports/CodeNarc.xml");
        assertThat(codeNarcReport, includesSourceDirectory(1, "src/main/groovy"));
        assertThat(codeNarcReport, includesSourceDirectory(2, "src/main/additional"));
        assertThat(codeNarcReport, includesSourceDirectory(3, "src/test/groovy"));
        assertThat(codeNarcReport, includesFile("TestClassIncluded.groovy"));
        assertThat(codeNarcReport, not(includesFile("TestClassWithSomeMoreViolationsExcluded.groovy")));
    }

    /**
     * Verify custom config should not run when execution skipped.
     *
     * @param verifier
     *            the verifier
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-custom-config")
    void verifyCustomConfig_shouldNotRun_whenExecutionSkipped(Verifier verifier) throws Exception {
        // given
        verifier.addCliOption("-P profile-with-codenarc-verify-disabled");

        // when
        verifier.executeGoal("verify");

        // then
        verifier.verifyErrorFreeLog();
        verifier.verifyTextInLog("Plugin execution skipped");
        verifier.verifyFileNotPresent("target/reports/CodeNarc.xml");
    }

    /**
     * Verify preexisting report should consume preexisting report correctly.
     *
     * @param verifier
     *            the verifier
     * @param projectRoot
     *            the project root
     *
     * @throws Exception
     *             the exception
     */
    @MavenProjectTest("/projects/verify-preexisting-report")
    void verifyPreexistingReport_shouldConsumePreexistingReportCorrectly(Verifier verifier,
            @ProjectRoot File projectRoot) throws Exception {
        // when
        verifier.executeGoal("codenarc:verify@generate-report");

        // then
        verifier.verifyTextInLog("CodeNarc completed: (p1=0; p2=5; p3=0)");
        verifier.verifyFilePresent("target/CodeNarc.xml");

        // when, then
        verifier.resetStreams();
        verifier.setAutoclean(false);
        assertThrows(VerificationException.class, () -> verifier.executeGoal("codenarc:verify@consume-report"));
        verifier.verifyTextInLog("Parsing completed: (p1=0; p2=5; p3=0)");
        verifier.verifyTextInLog("totalPriority2Violations exceeded threshold of 3 errors with 5");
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

}
