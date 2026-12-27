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
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.emptyIterable;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasProperty;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.crizzis.codenarc.integration.GroovyCompilerPluginIntegration;
import io.github.crizzis.codenarc.parser.CodeNarcAnalysis;
import io.github.crizzis.codenarc.parser.CodeNarcXmlParser;
import io.github.crizzis.codenarc.runner.CodeNarcConfig;
import io.github.crizzis.codenarc.runner.CodeNarcRunnerFactory;
import io.github.crizzis.codenarc.util.Phrasify;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.maven.model.FileSet;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.project.MavenProject;
import org.codenarc.CodeNarcRunner;
import org.codenarc.results.Results;
import org.hamcrest.Matcher;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayNameGeneration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

/**
 * The Class CodeNarcVerifyMojoTest.
 */
@DisplayNameGeneration(Phrasify.class)
class CodeNarcVerifyMojoTest {

    /** The project name. */
    private static final String PROJECT_NAME = "example_project";

    /** The code narc runner factory. */
    private CodeNarcRunnerFactory codeNarcRunnerFactory = mock(CodeNarcRunnerFactory.class);
    /** The code narc runner. */
    private CodeNarcRunner codeNarcRunner = mock(CodeNarcRunner.class);
    /** The code narc xml parser. */
    private CodeNarcXmlParser codeNarcXmlParser = mock(CodeNarcXmlParser.class);
    /** The compiler plugin integration. */
    private GroovyCompilerPluginIntegration compilerPluginIntegration = mock(GroovyCompilerPluginIntegration.class);
    /** The mojo. */
    private CodeNarcVerifyMojo mojo = initializeMojo();

    /** The config. */
    private ArgumentCaptor<CodeNarcConfig> config = ArgumentCaptor.forClass(CodeNarcConfig.class);

    /**
     * Instantiates a new code narc verify mojo test.
     */
    CodeNarcVerifyMojoTest() {
    }

    /**
     * Setup.
     */
    @BeforeEach
    void setup() {
        when(codeNarcRunnerFactory.newCodeNarcRunner(config.capture())).thenReturn(codeNarcRunner);
        when(compilerPluginIntegration.getSources(any(), any())).thenReturn(Optional.empty());
        when(compilerPluginIntegration.getTestSources(any(), any())).thenReturn(Optional.empty());
        mockViolations(0, 0, 0);
    }

    /**
     * Execute should not run when skip is true.
     *
     * @throws MojoFailureException
     *             the mojo failure exception
     * @throws MojoExecutionException
     *             the mojo execution exception
     */
    @Test
    void execute_shouldNotRun_whenSkipIsTrue() throws MojoFailureException, MojoExecutionException {
        // given
        mojo.setSkip(true);

        // when
        mojo.execute();

        // then
        verify(codeNarcRunner, never()).execute();
    }

    /**
     * Execute should rely on pre existing analysis when ignore existing report is false.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void execute_shouldRelyOnPreExistingAnalysis_whenIgnoreExistingReportIsFalse() throws Exception {
        // given
        File xmlOutput = Path.of(resource("sample/CodeNarc.xml").toURI()).toFile();
        CodeNarcAnalysis analysis = analysisWithViolationCounts(3, 0, 0);
        doReturn(analysis).when(codeNarcXmlParser).parse(xmlOutput);
        mojo.setIgnoreExistingReport(false);
        mojo.setXmlOutputDirectory(xmlOutput.getParentFile());
        mojo.setMaxPriority1Violations(2);

        // when, then
        assertThrows(MojoFailureException.class, () -> mojo.execute());
    }

    /**
     * Execute should perform analysis when ignore existing report is true.
     *
     * @throws Exception
     *             the exception
     */
    @Test
    void execute_shouldPerformAnalysis_whenIgnoreExistingReportIsTrue() throws Exception {
        // given
        mockViolations(3, 0, 0);
        File xmlOutput = Path.of(resource("sample/CodeNarc.xml").toURI()).toFile();
        mojo.setXmlOutputDirectory(xmlOutput.getParentFile());
        mojo.setIgnoreExistingReport(true);

        // when, then
        assertThrows(MojoFailureException.class, () -> mojo.execute());
    }

    /**
     * Execute should perform analysis when ignore existing report is false but file not exists.
     */
    @Test
    void execute_shouldPerformAnalysis_whenIgnoreExistingReportIsFalseButFileNotExists() {
        // given
        mockViolations(3, 0, 0);
        mojo.setXmlOutputDirectory(Path.of("nonexistent").toFile());
        mojo.setIgnoreExistingReport(false);

        // when, then
        assertThrows(MojoFailureException.class, () -> mojo.execute());
    }

    /**
     * Execute should not fail execution when priority violations ignored.
     */
    @Test
    void execute_shouldNotFailExecution_whenPriorityViolationsIgnored() {
        // given
        mockViolations(1, 1, 1);
        mojo.setMaxPriority1Violations(-1);
        mojo.setMaxPriority2Violations(-1);
        mojo.setMaxPriority3Violations(-1);

        // when, then
        assertDoesNotThrow(() -> mojo.execute());
    }

    /**
     * Execute should not fail execution when number of violations below threshold.
     *
     * @param maxPriority1Violations
     *            the max priority1 violations
     * @param maxPriority2Violations
     *            the max priority2 violations
     * @param maxPriority3Violations
     *            the max priority3 violations
     * @param actualPriority1Violations
     *            the actual priority1 violations
     * @param actualPriority2Violations
     *            the actual priority2 violations
     * @param actualPriority3Violations
     *            the actual priority3 violations
     */
    @ParameterizedTest
    @MethodSource
    void execute_shouldNotFailExecution_whenNumberOfViolationsBelowThreshold(int maxPriority1Violations,
            int maxPriority2Violations, int maxPriority3Violations, int actualPriority1Violations,
            int actualPriority2Violations, int actualPriority3Violations) {
        // given
        mockViolations(actualPriority1Violations, actualPriority2Violations, actualPriority3Violations);
        mojo.setMaxPriority1Violations(maxPriority1Violations);
        mojo.setMaxPriority2Violations(maxPriority2Violations);
        mojo.setMaxPriority3Violations(maxPriority3Violations);

        // when, then
        assertDoesNotThrow(() -> mojo.execute());
    }

    /**
     * Execute should not fail execution when number of violations below threshold.
     *
     * @return the stream
     */
    static Stream<Arguments> execute_shouldNotFailExecution_whenNumberOfViolationsBelowThreshold() {
        return Stream.of(arguments(0, 0, 0, 0, 0, 0), arguments(0, -1, -1, 0, 0, 0), arguments(3, -1, -1, 2, 4, 4),
                arguments(-1, 3, -1, 4, 2, 4), arguments(-1, -1, 3, 4, 4, 2), arguments(2, 4, 3, 0, 0, 0),
                arguments(2, 4, 3, 1, 3, 2), arguments(2, 4, 3, 2, 4, 3));
    }

    /**
     * Execute should fail execution when number of violations above threshold.
     *
     * @param maxPriority1Violations
     *            the max priority1 violations
     * @param maxPriority2Violations
     *            the max priority2 violations
     * @param maxPriority3Violations
     *            the max priority3 violations
     * @param actualPriority1Violations
     *            the actual priority1 violations
     * @param actualPriority2Violations
     *            the actual priority2 violations
     * @param actualPriority3Violations
     *            the actual priority3 violations
     */
    @ParameterizedTest
    @MethodSource
    void execute_shouldFailExecution_whenNumberOfViolationsAboveThreshold(int maxPriority1Violations,
            int maxPriority2Violations, int maxPriority3Violations, int actualPriority1Violations,
            int actualPriority2Violations, int actualPriority3Violations) {
        // given
        mockViolations(actualPriority1Violations, actualPriority2Violations, actualPriority3Violations);
        mojo.setMaxPriority1Violations(maxPriority1Violations);
        mojo.setMaxPriority2Violations(maxPriority2Violations);
        mojo.setMaxPriority3Violations(maxPriority3Violations);

        // when, then
        assertThrows(MojoFailureException.class, () -> mojo.execute());
    }

    /**
     * Execute should fail execution when number of violations above threshold.
     *
     * @return the stream
     */
    static Stream<Arguments> execute_shouldFailExecution_whenNumberOfViolationsAboveThreshold() {
        return Stream.of(arguments(0, -1, -1, 1, 0, 0), arguments(3, -1, -1, 5, 4, 4), arguments(-1, 3, -1, 4, 5, 4),
                arguments(-1, -1, 3, 4, 4, 4), arguments(2, 4, 3, 3, 5, 4));
    }

    /**
     * Execute should forward all errors from code narc runner.
     */
    @Test
    void execute_shouldForwardAllErrorsFromCodeNarcRunner() {
        // given
        RuntimeException codeNarcException = new RuntimeException();
        when(codeNarcRunner.execute()).thenThrow(codeNarcException);

        // when, then
        MojoExecutionException executionException = assertThrows(MojoExecutionException.class, () -> mojo.execute());
        assertEquals(executionException.getCause(), codeNarcException);
    }

    /**
     * Execute should configure project title correctly.
     *
     * @throws MojoFailureException
     *             the mojo failure exception
     * @throws MojoExecutionException
     *             the mojo execution exception
     */
    @Test
    void execute_shouldConfigureProjectTitleCorrectly() throws MojoFailureException, MojoExecutionException {
        // when
        mojo.execute();

        // then
        assertEquals(config.getValue().getProjectName(), PROJECT_NAME);
    }

    /**
     * Execute should configure output directory correctly.
     *
     * @throws MojoFailureException
     *             the mojo failure exception
     * @throws MojoExecutionException
     *             the mojo execution exception
     */
    @Test
    void execute_shouldConfigureOutputDirectoryCorrectly() throws MojoFailureException, MojoExecutionException {
        // given
        mojo.setXmlOutputDirectory(Path.of("output").toFile());

        // when
        mojo.execute();

        // then
        assertEquals(Path.of("output/CodeNarc.xml").toFile(), config.getValue().getOutputFile());
    }

    /**
     * Execute should configure sources correctly when sources provided.
     *
     * @param sources
     *            the sources
     * @param excludes
     *            the excludes
     * @param expected
     *            the expected
     *
     * @throws MojoFailureException
     *             the mojo failure exception
     * @throws MojoExecutionException
     *             the mojo execution exception
     */
    @ParameterizedTest
    @MethodSource("sourceConfigurationTestCases")
    void execute_shouldConfigureSourcesCorrectly_whenSourcesProvided(List<FileSet> sources, List<String> excludes,
            List<FileSet> expected) throws MojoFailureException, MojoExecutionException {
        // given
        mojo.setIncludeMain(true);
        mojo.setSources(sources.toArray(new FileSet[0]));
        mojo.setExcludes(excludes);

        // when
        mojo.execute();
        List<FileSet> actual = config.getValue().getFileSets();

        // then
        assertThat(actual, equalToFileSets(expected));
    }

    /**
     * Execute should configure test sources correctly when test sources provided.
     *
     * @param sources
     *            the sources
     * @param excludes
     *            the excludes
     * @param expected
     *            the expected
     *
     * @throws MojoFailureException
     *             the mojo failure exception
     * @throws MojoExecutionException
     *             the mojo execution exception
     */
    @ParameterizedTest
    @MethodSource("sourceConfigurationTestCases")
    void execute_shouldConfigureTestSourcesCorrectly_whenTestSourcesProvided(List<FileSet> sources,
            List<String> excludes, List<FileSet> expected) throws MojoFailureException, MojoExecutionException {
        // given
        mojo.setIncludeTests(true);
        mojo.setTestSources(sources.toArray(new FileSet[0]));
        mojo.setExcludes(excludes);

        // when
        mojo.execute();
        List<FileSet> actual = config.getValue().getFileSets();

        // then
        assertThat(actual, equalToFileSets(expected));
    }

    /**
     * Source configuration test cases.
     *
     * @return the stream
     */
    static Stream<Arguments> sourceConfigurationTestCases() {
        return Stream.of(
                arguments(List.of(fileSet("src/main/groovy-sources", List.of(), List.of())), List.of(),
                        List.of(fileSet("src/main/groovy-sources", List.of("**/*.groovy"), List.of()))),
                arguments(List.of(fileSet("src/main/groovy-sources", List.of(), List.of())), List.of("**/*IT.groovy"),
                        List.of(fileSet("src/main/groovy-sources", List.of("**/*.groovy"), List.of("**/*IT.groovy")))),
                arguments(
                        List.of(fileSet("src/main/groovy-sources", List.of(), List.of()),
                                fileSet("src/main/groovy-sources-2", List.of("**/*.groovy-source"),
                                        List.of("**/*IT.groovy"))),
                        List.of("**/*IT.groovy"),
                        List.of(fileSet("src/main/groovy-sources", List.of("**/*.groovy"), List.of("**/*IT.groovy")),
                                fileSet("src/main/groovy-sources-2", List.of("**/*.groovy-source", "**/*.groovy"),
                                        List.of("**/*IT.groovy")))),
                arguments(
                        List.of(fileSet("src/main/groovy-sources", List.of("**/*.groovy-source"),
                                List.of("**/*IT.groovy"))),
                        List.of("**/*IT2.groovy"),
                        List.of(fileSet("src/main/groovy-sources", List.of("**/*.groovy-source", "**/*.groovy"),
                                List.of("**/*IT.groovy", "**/*IT2.groovy")))));
    }

    /**
     * Execute should configure sources correctly when sources resolved from groovy compiler plugin.
     *
     * @throws IOException
     *             the io exception
     * @throws MojoFailureException
     *             the mojo failure exception
     * @throws MojoExecutionException
     *             the mojo execution exception
     */
    @Test
    void execute_shouldConfigureSourcesCorrectly_whenSourcesResolvedFromGroovyCompilerPlugin()
            throws IOException, MojoFailureException, MojoExecutionException {
        // given
        reset(compilerPluginIntegration);
        when(compilerPluginIntegration.getSources(any(), any()))
                .thenReturn(Optional.of(new FileSet[] { fileSet("src/groovy", List.of(), List.of("**/*IT.groovy")) }));
        when(compilerPluginIntegration.getTestSources(any(), any())).thenReturn(
                Optional.of(new FileSet[] { fileSet("src/groovy-test", List.of(), List.of("**/*IT.groovy")) }));
        mojo.setIncludeTests(true);
        mojo.setIncludeMain(true);

        // when
        mojo.execute();

        // then
        assertThat(config.getValue().getFileSets(),
                equalToFileSets(List.of(fileSet("src/groovy", List.of("**/*.groovy"), List.of("**/*IT.groovy")),
                        fileSet("src/groovy-test", List.of("**/*.groovy"), List.of("**/*IT.groovy")))));
    }

    /**
     * Execute should configure sources correctly when source defaults and include flag configs.
     *
     * @param includeMain
     *            the include main
     * @param includeTests
     *            the include tests
     * @param expected
     *            the expected
     *
     * @throws MojoFailureException
     *             the mojo failure exception
     * @throws MojoExecutionException
     *             the mojo execution exception
     */
    @ParameterizedTest
    @MethodSource
    void execute_shouldConfigureSourcesCorrectly_whenSourceDefaultsAndIncludeFlagConfigs(boolean includeMain,
            boolean includeTests, List<FileSet> expected) throws MojoFailureException, MojoExecutionException {
        // given
        mojo.setIncludeMain(includeMain);
        mojo.setIncludeTests(includeTests);

        // when
        mojo.execute();
        List<FileSet> actual = config.getValue().getFileSets();

        // then
        assertThat(actual, equalToFileSets(expected));
    }

    /**
     * Execute should configure sources correctly when source defaults and include flag configs.
     *
     * @return the stream
     */
    static Stream<Arguments> execute_shouldConfigureSourcesCorrectly_whenSourceDefaultsAndIncludeFlagConfigs() {
        return Stream.of(arguments(false, false, List.of()),
                arguments(true, false, List.of(fileSet("src/main/groovy", List.of("**/*.groovy"), List.of()))),
                arguments(false, true, List.of(fileSet("src/test/groovy", List.of("**/*.groovy"), List.of()))),
                arguments(true, true, List.of(fileSet("src/main/groovy", List.of("**/*.groovy"), List.of()),
                        fileSet("src/test/groovy", List.of("**/*.groovy"), List.of()))));
    }

    /**
     * Execute should use defult rule sets when no customization.
     *
     * @throws MojoFailureException
     *             the mojo failure exception
     * @throws MojoExecutionException
     *             the mojo execution exception
     */
    @Test
    void execute_shouldUseDefultRuleSets_whenNoCustomization() throws MojoFailureException, MojoExecutionException {
        // when
        mojo.execute();
        List<String> ruleSets = config.getValue().getRuleSets();

        // then
        assertThat(ruleSets,
                containsInAnyOrder("rulesets/basic.xml", "rulesets/exceptions.xml", "rulesets/imports.xml"));
    }

    /**
     * Execute should configure rule sets correctly when rule set settings customized.
     *
     * @throws MojoFailureException
     *             the mojo failure exception
     * @throws MojoExecutionException
     *             the mojo execution exception
     */
    @Test
    void execute_shouldConfigureRuleSetsCorrectly_whenRuleSetSettingsCustomized()
            throws MojoFailureException, MojoExecutionException {
        // given
        File firstCustomFile = Path.of("custom/ruleset1.xml").toFile();
        File secondCustomFile = Path.of("custom/ruleset2.xml").toFile();
        mojo.setDefaultRuleSets(List.of("rulesets/exceptions.xml"));
        mojo.setAdditionalRuleSets(new File[] { firstCustomFile, secondCustomFile });

        // when
        mojo.execute();
        List<String> ruleSets = config.getValue().getRuleSets();

        // then
        assertThat(ruleSets,
                containsInAnyOrder("rulesets/exceptions.xml", Path.of("").toFile().toURI() + "custom/ruleset1.xml",
                        Path.of("").toFile().toURI() + "custom/ruleset2.xml"));

    }

    /**
     * Execute should only generate xml report when requested.
     *
     * @param shouldGenerateXmlReport
     *            the should generate xml report
     *
     * @throws MojoFailureException
     *             the mojo failure exception
     * @throws MojoExecutionException
     *             the mojo execution exception
     */
    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void execute_shouldOnlyGenerateXmlReportWhenRequested(boolean shouldGenerateXmlReport)
            throws MojoFailureException, MojoExecutionException {
        // given
        mojo.setXmlOutput(shouldGenerateXmlReport);

        // when
        mojo.execute();

        // then
        assertEquals(config.getValue().isGenerateXmlReport(), shouldGenerateXmlReport);
    }

    /**
     * Initialize mojo.
     *
     * @return the code narc verify mojo
     */
    private CodeNarcVerifyMojo initializeMojo() {
        CodeNarcVerifyMojo mojo = new CodeNarcVerifyMojo(codeNarcRunnerFactory, codeNarcXmlParser,
                List.of(compilerPluginIntegration));
        mojo.setIgnoreExistingReport(true);
        mojo.setXmlOutput(true);
        MavenProject project = new MavenProject();
        project.setName(PROJECT_NAME);
        mojo.setProject(project);
        return mojo;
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
     * File set.
     *
     * @param directory
     *            the directory
     * @param includes
     *            the includes
     * @param excludes
     *            the excludes
     *
     * @return the file set
     */
    private static FileSet fileSet(String directory, List<String> includes, List<String> excludes) {
        FileSet fileSet = new FileSet();
        fileSet.setDirectory(directory);
        fileSet.setIncludes(includes);
        fileSet.setExcludes(excludes);
        return fileSet;
    }

    /**
     * Mock violations.
     *
     * @param priorityOne
     *            the priority one
     * @param priorityTwo
     *            the priority two
     * @param priorityThree
     *            the priority three
     */
    private void mockViolations(int priorityOne, int priorityTwo, int priorityThree) {
        reset(codeNarcRunner);
        Results results = resultsWithViolationCounts(priorityOne, priorityTwo, priorityThree);
        when(codeNarcRunner.execute()).thenReturn(results);
    }

    /**
     * Results with violation counts.
     *
     * @param priorityOne
     *            the priority one
     * @param priorityTwo
     *            the priority two
     * @param priorityThree
     *            the priority three
     *
     * @return the results
     */
    private Results resultsWithViolationCounts(int priorityOne, int priorityTwo, int priorityThree) {
        Results results = mock(Results.class);
        when(results.getNumberOfViolationsWithPriority(1, true)).thenReturn(priorityOne);
        when(results.getNumberOfViolationsWithPriority(2, true)).thenReturn(priorityTwo);
        when(results.getNumberOfViolationsWithPriority(3, true)).thenReturn(priorityThree);
        return results;
    }

    /**
     * Equal to file sets.
     *
     * @param expected
     *            the expected
     *
     * @return the matcher
     */
    private Matcher<Iterable<? extends FileSet>> equalToFileSets(List<FileSet> expected) {
        return expected.isEmpty() ? emptyIterable()
                : contains(expected.stream().map(this::equalToFileSet).collect(Collectors.toList()));
    }

    /**
     * Equal to file set.
     *
     * @param expected
     *            the expected
     *
     * @return the matcher
     */
    private Matcher<FileSet> equalToFileSet(FileSet expected) {
        return Matchers.allOf(hasProperty("directory", equalTo(expected.getDirectory())),
                hasProperty("includes", equalTo(expected.getIncludes())),
                hasProperty("excludes", equalTo(expected.getExcludes())));
    }

    /**
     * Analysis with violation counts.
     *
     * @param priorityOne
     *            the priority one
     * @param priorityTwo
     *            the priority two
     * @param priorityThree
     *            the priority three
     *
     * @return the code narc analysis
     */
    private CodeNarcAnalysis analysisWithViolationCounts(int priorityOne, int priorityTwo, int priorityThree) {
        CodeNarcAnalysis analysis = new CodeNarcAnalysis();
        analysis.setResults(resultsWithViolationCounts(priorityOne, priorityTwo, priorityThree));
        return analysis;
    }
}
