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

import static org.apache.commons.lang3.ArrayUtils.isEmpty;

import io.github.crizzis.codenarc.integration.GroovyCompilerPluginIntegration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import lombok.Builder;
import lombok.RequiredArgsConstructor;

import org.apache.maven.execution.MavenSession;
import org.apache.maven.model.FileSet;
import org.apache.maven.project.MavenProject;

/**
 * Resolves file sets used for CodeNarc analysis based on the plugin's configuration
 */
@RequiredArgsConstructor
@Builder
class FileSetResolver {

    /** The default test file set. */
    private static final String DEFAULT_TEST_FILE_SET = "src/test/groovy";
    /** The default main file set. */
    private static final String DEFAULT_MAIN_FILE_SET = "src/main/groovy";

    /** The scope config. */
    private final AnalysisScopeConfig scopeConfig;
    /** The plugin integrations. */
    private final Collection<GroovyCompilerPluginIntegration> pluginIntegrations;
    /** The project. */
    private final MavenProject project;
    /** The session. */
    private final MavenSession session;

    /**
     * Resolve file sets.
     *
     * @return the list
     */
    List<FileSet> resolveFileSets() {
        return Stream.concat(
                scopeConfig.isIncludeMain() ? filterFileSets(obtainEffectiveMainSources()).stream()
                        : List.<FileSet> of().stream(),
                scopeConfig.isIncludeTests() ? filterFileSets(obtainEffectiveTestSources()).stream()
                        : List.<FileSet> of().stream())
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Obtain effective test sources.
     *
     * @return the file set[]
     */
    private FileSet[] obtainEffectiveTestSources() {
        return obtainEffectiveSourcesFromIntegration(
                integration -> integration.getTestSources(project.getBuild(), session)).orElseGet(
                        () -> obtainEffectiveSourcesFromConfig(scopeConfig.getTestSources(), DEFAULT_TEST_FILE_SET));
    }

    /**
     * Obtain effective sources from integration.
     *
     * @param getter
     *            the getter
     *
     * @return the optional
     */
    private Optional<FileSet[]> obtainEffectiveSourcesFromIntegration(
            Function<GroovyCompilerPluginIntegration, Optional<FileSet[]>> getter) {
        return pluginIntegrations.stream().map(getter).flatMap(Optional::stream).findAny();
    }

    /**
     * Obtain effective main sources.
     *
     * @return the file set[]
     */
    private FileSet[] obtainEffectiveMainSources() {
        return obtainEffectiveSourcesFromIntegration(integration -> integration.getSources(project.getBuild(), session))
                .orElseGet(() -> obtainEffectiveSourcesFromConfig(scopeConfig.getSources(), DEFAULT_MAIN_FILE_SET));
    }

    /**
     * Obtain effective sources from config.
     *
     * @param declaredSources
     *            the declared sources
     * @param defaultDirectory
     *            the default directory
     *
     * @return the file set[]
     */
    private FileSet[] obtainEffectiveSourcesFromConfig(FileSet[] declaredSources, String defaultDirectory) {
        if (!isEmpty(declaredSources)) {
            return declaredSources;
        }
        return getFileSet(defaultDirectory);
    }

    /**
     * Get file set.
     *
     * @param directory
     *            the directory
     *
     * @return the file set[]
     */
    private FileSet[] getFileSet(String directory) {
        FileSet defaultFileSet = new FileSet();
        defaultFileSet.setDirectory(directory);
        return new FileSet[] { defaultFileSet };
    }

    /**
     * Filter file sets.
     *
     * @param fileSets
     *            the file sets
     *
     * @return the list
     */
    private List<FileSet> filterFileSets(FileSet[] fileSets) {
        return Arrays.stream(fileSets).map(this::getFilteredFileSetCopy).collect(Collectors.toList());
    }

    /**
     * Get filtered file set copy.
     *
     * @param source
     *            the source
     *
     * @return the file set
     */
    private FileSet getFilteredFileSetCopy(FileSet source) {
        FileSet copy = source.clone();
        copy.setIncludes(concatDistinct(copy.getIncludes(), scopeConfig.getIncludes()));
        copy.setExcludes(concatDistinct(copy.getExcludes(), scopeConfig.getExcludes()));
        return copy;
    }

    /**
     * Concat distinct.
     *
     * @param left
     *            the left
     * @param right
     *            the right
     *
     * @return the list
     */
    private List<String> concatDistinct(List<String> left, List<String> right) {
        return Stream.of(left, right).filter(Objects::nonNull).filter(Predicate.not(Collection::isEmpty))
                .flatMap(Collection::stream).distinct().collect(Collectors.toList());
    }

    /**
     * The Class FileSetResolverBuilder.
     */
    @SuppressWarnings("unused")
    static class FileSetResolverBuilder {

        /**
         * Instantiates a new file set resolver builder.
         */
        FileSetResolverBuilder() {
        }

        /**
         * Resolve file sets.
         *
         * @return the list
         */
        public List<FileSet> resolveFileSets() {
            return build().resolveFileSets();
        }
    }
}
