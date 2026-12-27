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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.describedAs;
import static org.hamcrest.Matchers.equalToCompressingWhiteSpace;
import static org.hamcrest.Matchers.hasXPath;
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
import org.codenarc.results.Results;
import org.hamcrest.Matcher;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.xmlunit.builder.DiffBuilder;
import org.xmlunit.builder.Input;
import org.xmlunit.diff.Diff;

/**
 * The Class CodeNarcReportGeneratorTest.
 */
@DisplayNameGeneration(Phrasify.class)
class CodeNarcReportGeneratorTest {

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
        assertThat(reportDiff.toString(), !reportDiff.hasDifferences());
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
        assertThat(actual, hasTitleCorrectlyLocalized());
        assertThat(actual, hasGeneralInfoSectionCorrectlyLocalized());
        assertThat(actual, hasSummarySectionCorrectlyLocalized());
        assertThat(actual, hasPackageSummarySectionCorrectlyLocalized());
        assertThat(actual, hasFilesSectionCorrectlyLocalized());
    }

    /**
     * Has files section correctly localized.
     *
     * @return the matcher
     */
    private Matcher<Document> hasFilesSectionCorrectlyLocalized() {
        return describedAs("Report with correctly localized Files section", allOf(
                hasPath(FILES_TITLE, containsString("DE Files")),
                hasPath(FILES_SOURCE_DIRECTORY_CAPTION, containsString("DE Source Directory")),
                hasPath(FILES_RULE_NAME_HEADER, equalToCompressingWhiteSpace("DE Rule Name")),
                hasPath(FILES_PRIORITY_HEADER, equalToCompressingWhiteSpace("DE Priority")),
                hasPath(FILES_LINE_HEADER, equalToCompressingWhiteSpace("DE Line")),
                hasPath(FILES_SOURCE_LINE_MESSAGE_HEADER, equalToCompressingWhiteSpace("DE Source Line / Message"))));
    }

    /**
     * Has package summary section correctly localized.
     *
     * @return the matcher
     */
    private Matcher<Document> hasPackageSummarySectionCorrectlyLocalized() {
        return describedAs("Report with correctly localized Package Summary section", allOf(
                hasPath(PACKAGE_SUMMARY_TITLE, equalToCompressingWhiteSpace("DE Package Summary")),
                hasPath(PACKAGE_SUMMARY_SOURCE_DIRECTORY_CAPTION, containsString("DE Source Directory")),
                hasPath(PACKAGE_SUMMARY_PACKAGE_HEADER, equalToCompressingWhiteSpace("DE Package")),
                hasPath(PACKAGE_SUMMARY_FILES_WITH_VIOLATIONS_HEADER,
                        equalToCompressingWhiteSpace("DE Files with Violations")),
                hasPath(PACKAGE_SUMMARY_TOTAL_VIOLATION_HEADER, equalToCompressingWhiteSpace("DE Total Violations")),
                hasPath(PACKAGE_SUMMARY_PRIORITY_ONE_VIOLATIONS_HEADER,
                        equalToCompressingWhiteSpace("DE Priority 1 Violations")),
                hasPath(PACKAGE_SUMMARY_PRIORITY_TWO_VIOLATIONS_HEADER,
                        equalToCompressingWhiteSpace("DE Priority 2 Violations")),
                hasPath(PACKAGE_SUMMARY_PRIORITY_THREE_VIOLATIONS_HEADER,
                        equalToCompressingWhiteSpace("DE Priority 3 Violations"))));
    }

    /**
     * Has summary section correctly localized.
     *
     * @return the matcher
     */
    private Matcher<Document> hasSummarySectionCorrectlyLocalized() {
        return describedAs("Report with correctly localized Summary section",
                allOf(hasPath(SUMMARY_SECTION_TITLE, equalToCompressingWhiteSpace("DE Summary")),
                        hasPath(SUMMARY_TOTAL_FILES_HEADER, equalToCompressingWhiteSpace("DE Total Files")),
                        hasPath(SUMMARY_FILES_WITH_VIOLATIONS_HEADER,
                                equalToCompressingWhiteSpace("DE Files with Violations")),
                        hasPath(SUMMARY_TOTAL_VIOLATIONS_HEADER, equalToCompressingWhiteSpace("DE Total Violations")),
                        hasPath(SUMMARY_PRIORITY_ONE_VIOLATIONS_HEADER,
                                equalToCompressingWhiteSpace("DE Priority 1 Violations")),
                        hasPath(SUMMARY_PRIORITY_TWO_VIOLATIONS_HEADER,
                                equalToCompressingWhiteSpace("DE Priority 2 Violations")),
                        hasPath(SUMMARY_PRIORITY_THREE_VIOLATIONS_HEADER,
                                equalToCompressingWhiteSpace("DE Priority 3 Violations"))));
    }

    /**
     * Has general info section correctly localized.
     *
     * @return the matcher
     */
    private Matcher<Document> hasGeneralInfoSectionCorrectlyLocalized() {
        return describedAs("Report with correctly localized General Info section",
                allOf(hasPath(GENERAL_INFO_SECTION_TITLE, equalToCompressingWhiteSpace("DE CodeNarc Report")),
                        hasPath(DESCRIPTION,
                                equalToCompressingWhiteSpace(
                                        "DE The following document contains the results of CodeNarc analysis")),
                        hasPath(VERSION_CAPTION, containsString("DE CodeNarc Version")),
                        hasPath(VERSION_CAPTION, containsString("DE CodeNarc Version")),
                        hasPath(GENERATION_TIME, containsString("DE Report Time"))));
    }

    /**
     * Has title correctly localized.
     *
     * @return the matcher
     */
    private Matcher<Node> hasTitleCorrectlyLocalized() {
        return describedAs("Report with correctly localized title",
                hasPath(TITLE, equalToCompressingWhiteSpace("DE CodeNarc Report")));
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

    /**
     * Has path.
     *
     * @param reportElement
     *            the report element
     * @param elementMatcher
     *            the element matcher
     *
     * @return the matcher
     */
    private Matcher<Node> hasPath(ReportElements reportElement, Matcher<String> elementMatcher) {
        return hasXPath(reportElement.path(), elementMatcher);
    }
}
