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
        verifyFilePresent(projectRoot, "target/codenarc.xml");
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
        verifyFilePresent(projectRoot, "target/reports/codenarc.xml");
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
     * Execute Maven.
     *
     * @param projectRoot
     *            the project root
     * @param goals
     *            the Maven goals
     *
     * @throws Exception
     *             the exception
     */
    private void executeMaven(File projectRoot, String... goals) throws Exception {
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
