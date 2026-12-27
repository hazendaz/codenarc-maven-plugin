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
package io.github.crizzis.codenarc.parser;

import static io.github.crizzis.codenarc.ResultsSamples.defaultPackageMultipleFilesResults;
import static io.github.crizzis.codenarc.ResultsSamples.defaultPackageSingleFileResults;
import static io.github.crizzis.codenarc.ResultsSamples.emptyResults;
import static io.github.crizzis.codenarc.ResultsSamples.multiplePackagesResults;
import static io.github.crizzis.codenarc.ResultsSamples.multipleSourcesResults;
import static io.github.crizzis.codenarc.ResultsSamples.regularPackageMultipleFilesResults;
import static io.github.crizzis.codenarc.util.CodeNarcResultsMatcher.equalToResults;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import io.github.crizzis.codenarc.util.Phrasify;

import java.net.URL;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.codenarc.results.Results;
import org.hamcrest.MatcherAssert;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.util.DefaultLocale;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The Class CodeNarcXmlParserTest.
 */
@DefaultLocale("en-US")
@DisplayNameGeneration(Phrasify.class)
class CodeNarcXmlParserTest {

    /** The parser. */
    private CodeNarcXmlParser parser = new CodeNarcXmlParser();

    /**
     * Instantiates a new code narc xml parser test.
     */
    CodeNarcXmlParserTest() {
    }

    /**
     * Should build correct results when valid xml input.
     *
     * @param fileName
     *            the file name
     * @param expected
     *            the expected
     *
     * @throws Exception
     *             the exception
     */
    @ParameterizedTest(name = "should build correct results for {0}")
    @MethodSource
    void shouldBuildCorrectResults_whenValidXmlInput(String fileName, Results expected) throws Exception {
        // when
        Results results = parser.parse(Path.of(resource(fileName).toURI()).toFile()).getResults();

        // then
        MatcherAssert.assertThat(results, equalToResults(expected));
    }

    /**
     * Should build correct results when valid xml input.
     *
     * @return the stream
     */
    static Stream<Arguments> shouldBuildCorrectResults_whenValidXmlInput() {
        return Stream.of(arguments("sample/codenarc-empty.xml", emptyResults()),
                arguments("sample/codenarc-default-package-single-file.xml", defaultPackageSingleFileResults()),
                arguments("sample/codenarc-default-package-multiple-files.xml", defaultPackageMultipleFilesResults()),
                arguments("sample/codenarc-regular-package-multiple-files.xml", regularPackageMultipleFilesResults()),
                arguments("sample/codenarc-multiple-packages.xml", multiplePackagesResults()),
                arguments("sample/codenarc-multiple-sources.xml", multipleSourcesResults()));
    }

    /**
     * Should read correct timestamp sources project title and code narc version when valid xml input.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void shouldReadCorrectTimestampSourcesProjectTitleAndCodeNarcVersion_whenValidXmlInput() throws Exception {
        // when
        CodeNarcAnalysis analysis = parser
                .parse(Path.of(resource("sample/codenarc-multiple-sources.xml").toURI()).toFile());

        // then
        assertThat(analysis.getReportTimestamp(), equalTo("Jan 03, 2020, 10:28:35 AM"));
        assertThat(analysis.getCodeNarcVersion(), equalTo("0.27.0"));
        assertThat(analysis.getProjectTitle(), equalTo("sample-mail-receiver"));
        assertThat(analysis.getSourceDirectories(), contains("src/main/groovy", "src/test/groovy"));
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
        return CodeNarcXmlParserTest.class.getClassLoader().getResource(name);
    }
}
