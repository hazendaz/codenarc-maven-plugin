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
package io.github.crizzis.codenarc.integration;

import java.util.Optional;

import org.apache.maven.execution.MavenSession;
import org.apache.maven.model.Build;
import org.apache.maven.model.FileSet;

/**
 * Defines an entry point for integration with Groovy compiler plugins. Implementations of this interface should scan
 * the project build configuration in search of a specific Groovy compiler plugin and, if found, extract compile sources
 * configuration from the configuration of that plugin. The obtained compile sources configuration, if found, will then
 * be used if no custom {@code sources}/{@code testSources} configuration has been specified for the {@code verify} goal
 */
public interface GroovyCompilerPluginIntegration {

    /**
     * Get sources.
     *
     * @param build
     *            the build
     * @param mavenSession
     *            the maven session
     *
     * @return the optional
     */
    Optional<FileSet[]> getSources(Build build, MavenSession mavenSession);

    /**
     * Get test sources.
     *
     * @param build
     *            the build
     * @param mavenSession
     *            the maven session
     *
     * @return the optional
     */
    Optional<FileSet[]> getTestSources(Build build, MavenSession mavenSession);
}
