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
package io.github.crizzis.codenarc.report;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Locale.ENGLISH;
import static java.util.Locale.GERMAN;

import static io.github.crizzis.codenarc.ResultsSamples.emptyResults;
import static io.github.crizzis.codenarc.ResultsSamples.multiplePackagesResults;
import static io.github.crizzis.codenarc.ResultsSamples.multipleSourcesResults;
import static io.github.crizzis.codenarc.report.ReportElements.DESCRIPTION;
import static io.github.crizzis.codenarc.report.ReportElements.FILES_LINE_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.FILES_PRIORITY_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.FILES_RULE_NAME_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.FILES_SOURCE_DIRECTORY_CAPTION;
import static io.github.crizzis.codenarc.report.ReportElements.FILES_SOURCE_LINE_MESSAGE_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.FILES_TITLE;
import static io.github.crizzis.codenarc.report.ReportElements.GENERAL_INFO_SECTION_TITLE;
import static io.github.crizzis.codenarc.report.ReportElements.GENERATION_TIME;
import static io.github.crizzis.codenarc.report.ReportElements.PACKAGE_SUMMARY_FILES_WITH_VIOLATIONS_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.PACKAGE_SUMMARY_PACKAGE_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.PACKAGE_SUMMARY_PRIORITY_ONE_VIOLATIONS_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.PACKAGE_SUMMARY_PRIORITY_THREE_VIOLATIONS_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.PACKAGE_SUMMARY_PRIORITY_TWO_VIOLATIONS_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.PACKAGE_SUMMARY_SOURCE_DIRECTORY_CAPTION;
import static io.github.crizzis.codenarc.report.ReportElements.PACKAGE_SUMMARY_TITLE;
import static io.github.crizzis.codenarc.report.ReportElements.PACKAGE_SUMMARY_TOTAL_VIOLATION_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.SUMMARY_FILES_WITH_VIOLATIONS_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.SUMMARY_PRIORITY_ONE_VIOLATIONS_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.SUMMARY_PRIORITY_THREE_VIOLATIONS_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.SUMMARY_PRIORITY_TWO_VIOLATIONS_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.SUMMARY_SECTION_TITLE;
import static io.github.crizzis.codenarc.report.ReportElements.SUMMARY_TOTAL_FILES_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.SUMMARY_TOTAL_VIOLATIONS_HEADER;
import static io.github.crizzis.codenarc.report.ReportElements.TITLE;
import static io.github.crizzis.codenarc.report.ReportElements.VERSION_CAPTION;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import io.github.crizzis.codenarc.CodeNarcVerifyMojo;
import io.github.crizzis.codenarc.parser.CodeNarcAnalysis;
import io.github.crizzis.codenarc.util.MinimalDocumentBuilderFactory;
import io.github.crizzis.codenarc.util.Phrasify;
import io.github.crizzis.codenarc.util.SinkMock;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.io.IOUtils;
import org.assertj.core.api.AbstractStringAssert;
import org.codenarc.results.Results;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Document;
import org.xmlunit.builder.DiffBuilder;
import org.xmlunit.builder.Input;
import org.xmlunit.diff.Diff;
import org.xmlunit.xpath.JAXPXPathEngine;

/**
 * The Class CodeNarcReportGeneratorTest.
 */
@DisplayNameGeneration(Phrasify.class)
class CodeNarcReportGeneratorTest {

    /** The xml factory. */
    private final JAXPXPathEngine xpath = new JAXPXPathEngine();
    /** The xml factory. */
    private static final DocumentBuilderFactory XML_FACTORY = MinimalDocumentBuilderFactory.newMinimalInstance();;

    /** The xml builder. */
    private DocumentBuilder xmlBuilder = XML_FACTORY.newDocumentBuilder();
    /** The generator. */
    private CodeNarcReportGenerator generator = new CodeNarcReportGenerator();
    /** The sink mock. */
    private SinkMock sinkMock = new SinkMock();

    /**
     * Instantiates a new code narc report generator test.
     *
     * @throws ParserConfigurationException
     *             the parser configuration exception
     */
    CodeNarcReportGeneratorTest() throws ParserConfigurationException {
    }

    /**
     * Should generate correct report when valid analysis.
     *
     * @param input
     *            the input
     * @param expected
     *            the expected
     * @param description
     *            the description
     */
    @ParameterizedTest(name = "should generate correct report for {2}")
    @MethodSource
    void shouldGenerateCorrectReport_whenValidAnalysis(CodeNarcAnalysis input, String expected, String description) {
        // when
        generator.generate(input, sinkMock.initialize(), ENGLISH);
        String actual = sinkMock.terminate();

        // then
        Diff reportDiff = DiffBuilder.compare(expected).withTest(Input.fromString(actual)).ignoreWhitespace()
                .checkForSimilar().build();
        assertThat(reportDiff.hasDifferences()).as("%s", reportDiff).isFalse();
    }

    /**
     * Should generate correct report when valid analysis.
     *
     * @return the stream
     *
     * @throws IOException
     *             the io exception
     * @throws URISyntaxException
     *             the uri syntax exception
     */
    static Stream<Arguments> shouldGenerateCorrectReport_whenValidAnalysis() throws IOException, URISyntaxException {
        return Stream.of(
                arguments(defaultAnalysis(emptyResults()), textFile("sample/report-empty.xml"), "empty results"),
                arguments(defaultAnalysis(multiplePackagesResults()), textFile("sample/report-multiple-packages.xml"),
                        "results with multiple packages"),
                arguments(defaultAnalysis(List.of("src/main/groovy", "src/test/groovy"), multipleSourcesResults()),
                        textFile("sample/report-multiple-sources.xml"), "results with multiple source directories"));
    }

    /**
     * Should produce correct localized captions when non default locale specified.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void shouldProduceCorrectLocalizedCaptions_whenNonDefaultLocaleSpecified() throws Exception {
        // when
        generator.generate(defaultAnalysis(List.of("src/main/groovy", "src/test/groovy"), multipleSourcesResults()),
                sinkMock.initialize(), GERMAN);
        Document actual = xmlBuilder.parse(IOUtils.toInputStream(sinkMock.terminate(), UTF_8));

        // then
        assertTitleCorrectlyLocalized(actual);
        assertGeneralInfoSectionCorrectlyLocalized(actual);
        assertSummarySectionCorrectlyLocalized(actual);
        assertPackageSummarySectionCorrectlyLocalized(actual);
        assertFilesSectionCorrectlyLocalized(actual);
    }

    /**
     * Assert text.
     *
     * @param document
     *            the document
     * @param element
     *            the element
     *
     * @return the abstract string assert
     */
    private AbstractStringAssert<?> assertText(Document document, ReportElements element) {
        return assertThat(xpath.evaluate(element.path(), document)).as(element.path());
    }

    /**
     * Assert files section correctly localized.
     *
     * @param actual
     *            the actual
     */
    private void assertFilesSectionCorrectlyLocalized(Document actual) {
        assertText(actual, FILES_TITLE).contains("DE Files");
        assertText(actual, FILES_SOURCE_DIRECTORY_CAPTION).contains("DE Source Directory");
        assertText(actual, FILES_RULE_NAME_HEADER).isEqualToNormalizingWhitespace("DE Rule Name");
        assertText(actual, FILES_PRIORITY_HEADER).isEqualToNormalizingWhitespace("DE Priority");
        assertText(actual, FILES_LINE_HEADER).isEqualToNormalizingWhitespace("DE Line");
        assertText(actual, FILES_SOURCE_LINE_MESSAGE_HEADER).isEqualToNormalizingWhitespace("DE Source Line / Message");
    }

    /**
     * Assert package summary section correctly localized.
     *
     * @param actual
     *            the actual
     */
    private void assertPackageSummarySectionCorrectlyLocalized(Document actual) {
        assertText(actual, PACKAGE_SUMMARY_TITLE).isEqualToNormalizingWhitespace("DE Package Summary");
        assertText(actual, PACKAGE_SUMMARY_SOURCE_DIRECTORY_CAPTION).contains("DE Source Directory");
        assertText(actual, PACKAGE_SUMMARY_PACKAGE_HEADER).isEqualToNormalizingWhitespace("DE Package");
        assertText(actual, PACKAGE_SUMMARY_FILES_WITH_VIOLATIONS_HEADER)
                .isEqualToNormalizingWhitespace("DE Files with Violations");
        assertText(actual, PACKAGE_SUMMARY_TOTAL_VIOLATION_HEADER)
                .isEqualToNormalizingWhitespace("DE Total Violations");
        assertText(actual, PACKAGE_SUMMARY_PRIORITY_ONE_VIOLATIONS_HEADER)
                .isEqualToNormalizingWhitespace("DE Priority 1 Violations");
        assertText(actual, PACKAGE_SUMMARY_PRIORITY_TWO_VIOLATIONS_HEADER)
                .isEqualToNormalizingWhitespace("DE Priority 2 Violations");
        assertText(actual, PACKAGE_SUMMARY_PRIORITY_THREE_VIOLATIONS_HEADER)
                .isEqualToNormalizingWhitespace("DE Priority 3 Violations");
    }

    /**
     * Assert summary section correctly localized.
     *
     * @param actual
     *            the actual
     */
    private void assertSummarySectionCorrectlyLocalized(Document actual) {
        assertText(actual, SUMMARY_SECTION_TITLE).isEqualToNormalizingWhitespace("DE Summary");
        assertText(actual, SUMMARY_TOTAL_FILES_HEADER).isEqualToNormalizingWhitespace("DE Total Files");
        assertText(actual, SUMMARY_FILES_WITH_VIOLATIONS_HEADER)
                .isEqualToNormalizingWhitespace("DE Files with Violations");
        assertText(actual, SUMMARY_TOTAL_VIOLATIONS_HEADER).isEqualToNormalizingWhitespace("DE Total Violations");
        assertText(actual, SUMMARY_PRIORITY_ONE_VIOLATIONS_HEADER)
                .isEqualToNormalizingWhitespace("DE Priority 1 Violations");
        assertText(actual, SUMMARY_PRIORITY_TWO_VIOLATIONS_HEADER)
                .isEqualToNormalizingWhitespace("DE Priority 2 Violations");
        assertText(actual, SUMMARY_PRIORITY_THREE_VIOLATIONS_HEADER)
                .isEqualToNormalizingWhitespace("DE Priority 3 Violations");
    }

    /**
     * Assert general info section correctly localized.
     *
     * @param actual
     *            the actual
     */
    private void assertGeneralInfoSectionCorrectlyLocalized(Document actual) {
        assertText(actual, GENERAL_INFO_SECTION_TITLE).isEqualToNormalizingWhitespace("DE CodeNarc Report");
        assertText(actual, DESCRIPTION)
                .isEqualToNormalizingWhitespace("DE The following document contains the results of CodeNarc analysis");
        assertText(actual, VERSION_CAPTION).contains("DE CodeNarc Version");
        assertText(actual, GENERATION_TIME).contains("DE Report Time");
    }

    /**
     * Assert title correctly localized.
     *
     * @param actual
     *            the actual
     */
    private void assertTitleCorrectlyLocalized(Document actual) {
        assertText(actual, TITLE).isEqualToNormalizingWhitespace("DE CodeNarc Report");
    }

    /**
     * Default analysis.
     *
     * @param results
     *            the results
     *
     * @return the code narc analysis
     */
    private static CodeNarcAnalysis defaultAnalysis(Results results) {
        return defaultAnalysis(List.of(), results);
    }

    /**
     * Default analysis.
     *
     * @param sourceDirectories
     *            the source directories
     * @param results
     *            the results
     *
     * @return the code narc analysis
     */
    private static CodeNarcAnalysis defaultAnalysis(List<String> sourceDirectories, Results results) {
        return analysis("sample-mail-receiver", "0.27.0", "Jan 03, 2020, 10:28:35 AM", sourceDirectories, results);
    }

    /**
     * Analysis.
     *
     * @param title
     *            the title
     * @param version
     *            the version
     * @param timestamp
     *            the timestamp
     * @param sourceDirectories
     *            the source directories
     * @param results
     *            the results
     *
     * @return the code narc analysis
     */
    private static CodeNarcAnalysis analysis(String title, String version, String timestamp,
            List<String> sourceDirectories, Results results) {
        CodeNarcAnalysis analysis = new CodeNarcAnalysis();
        analysis.setProjectTitle(title);
        analysis.setCodeNarcVersion(version);
        analysis.setReportTimestamp(timestamp);
        analysis.setSourceDirectories(sourceDirectories);
        analysis.setResults(results);
        return analysis;
    }

    /**
     * Text file.
     *
     * @param resourceName
     *            the resource name
     *
     * @return the string
     *
     * @throws URISyntaxException
     *             the uri syntax exception
     * @throws IOException
     *             the io exception
     */
    private static String textFile(String resourceName) throws URISyntaxException, IOException {
        return Files.readString(Path.of(resource(resourceName).toURI()));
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
