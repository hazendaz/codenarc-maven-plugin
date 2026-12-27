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
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.crizzis.codenarc.parser.CodeNarcAnalysis;
import io.github.crizzis.codenarc.parser.CodeNarcXmlParser;
import io.github.crizzis.codenarc.report.CodeNarcReportGenerator;
import io.github.crizzis.codenarc.util.Phrasify;

import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.util.Locale;
import java.util.stream.Stream;

import org.apache.maven.reporting.MavenReportException;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The Class CodeNarcReportMojoTest.
 */
@DisplayNameGeneration(Phrasify.class)
class CodeNarcReportMojoTest {

    /** The generator. */
    private CodeNarcReportGenerator generator = mock(CodeNarcReportGenerator.class);
    /** The xml parser. */
    private CodeNarcXmlParser xmlParser = mock(CodeNarcXmlParser.class);
    /** The mojo. */
    private CodeNarcReportMojo mojo = initializeMojo();

    /**
     * Instantiates a new code narc report mojo test.
     */
    CodeNarcReportMojoTest() {
    }

    /**
     * Initialize mojo.
     *
     * @return the code narc report mojo
     */
    private CodeNarcReportMojo initializeMojo() {
        return new CodeNarcReportMojo(xmlParser, generator);
    }

    /**
     * Get description should load description from bundle.
     *
     * @param locale
     *            the locale
     * @param expected
     *            the expected
     */
    @ParameterizedTest
    @MethodSource
    void getDescription_shouldLoadDescriptionFromBundle(Locale locale, String expected) {
        // when, then
        assertEquals(mojo.getDescription(locale), expected);
    }

    /**
     * Gets the description should load description from bundle.
     *
     * @return the description should load description from bundle
     */
    static Stream<Arguments> getDescription_shouldLoadDescriptionFromBundle() {
        return Stream.of(arguments(new Locale("en"), "Generates a source code report with the CodeNarc Library"),
                arguments(new Locale("de"), "DE Generates a source code report with the CodeNarc Library"));
    }

    /**
     * Get name should load name from bundle.
     *
     * @param locale
     *            the locale
     * @param expected
     *            the expected
     */
    @ParameterizedTest
    @MethodSource
    void getName_shouldLoadNameFromBundle(Locale locale, String expected) {
        // when, then
        assertEquals(mojo.getName(locale), expected);
    }

    /**
     * Gets the name should load name from bundle.
     *
     * @return the name should load name from bundle
     */
    static Stream<Arguments> getName_shouldLoadNameFromBundle() {
        return Stream.of(arguments(new Locale("en"), "CodeNarc Report"),
                arguments(new Locale("de"), "DE CodeNarc Report"));
    }

    /**
     * Checks the report path without the file extension.
     */
    @Test
    void getOutputPath_shouldReturnPluginName() {
        // when, then
        assertEquals("codenarc", mojo.getOutputPath());
    }

    /**
     * Checks compatibility with callers using the legacy Maven reporting API.
     */
    @Test
    @SuppressWarnings("deprecation")
    void getOutputName_shouldReturnPluginName() {
        assertEquals("codenarc", mojo.getOutputName());
    }

    /**
     * Can generate report should return false when skip is true.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void canGenerateReport_shouldReturnFalse_whenSkipIsTrue() throws Exception {
        // given
        File xmlOutput = Path.of(resource("sample/CodeNarc.xml").toURI()).toFile();
        mojo.setXmlOutputDirectory(xmlOutput.getParentFile());
        mojo.setSkip(true);

        // when, then
        assertFalse(mojo.canGenerateReport());
    }

    /**
     * Can generate report should return true when skip is false and file exists.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void canGenerateReport_shouldReturnTrue_whenSkipIsFalseAndFileExists() throws Exception {
        // given
        File xmlOutput = Path.of(resource("sample/CodeNarc.xml").toURI()).toFile();
        mojo.setXmlOutputDirectory(xmlOutput.getParentFile());
        mojo.setSkip(false);

        // when, then
        assertTrue(mojo.canGenerateReport());
    }

    /**
     * Can generate report should return false when code narc report file not exists.
     */
    @Test
    void canGenerateReport_shouldReturnFalse_whenCodeNarcReportFileNotExists() {
        // given
        mojo.setXmlOutputDirectory(Path.of("nonexistent.xml").toFile());

        // when, then
        assertFalse(mojo.canGenerateReport());
    }

    /**
     * Execute report should generate report when configured correctly.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void executeReport_shouldGenerateReport_whenConfiguredCorrectly() throws Exception {
        // given
        CodeNarcAnalysis analysis = new CodeNarcAnalysis();
        Locale locale = new Locale("en-US");
        mojo.setXmlOutputDirectory(Path.of("output").toFile());
        when(xmlParser.parse(Path.of("output/CodeNarc.xml").toFile())).thenReturn(analysis);

        // when
        mojo.executeReport(locale);

        // then
        verify(generator).generate(eq(analysis), any(), eq(locale));
    }

    /**
     * Execute report should report error when xml report parsing error.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void executeReport_shouldReportError_whenXmlReportParsingError() throws Exception {
        // given
        mojo.setXmlOutputDirectory(Path.of("output").toFile());
        when(xmlParser.parse(Path.of("output/CodeNarc.xml").toFile()))
                .thenThrow(CodeNarcXmlParser.XmlParserException.class);

        // when, then
        MavenReportException thrown = assertThrows(MavenReportException.class,
                () -> mojo.executeReport(new Locale("en-US")));
        assertThat(thrown.getMessage(), startsWith("Could not parse: "));
        assertThat(thrown.getCause(), instanceOf(CodeNarcXmlParser.XmlParserException.class));
    }

    /**
     * Resource.
     *
     * @param name
     *            the name
     *
     * @return the url
     */
    private static URL resource(String name) {
        return CodeNarcVerifyMojo.class.getClassLoader().getResource(name);
    }
}
