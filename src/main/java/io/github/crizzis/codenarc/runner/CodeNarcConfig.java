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
package io.github.crizzis.codenarc.runner;

import java.io.File;
import java.util.List;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import org.apache.maven.model.FileSet;

/**
 * The Class CodeNarcConfig.
 */
@Getter
@Setter
@RequiredArgsConstructor
@Builder
public class CodeNarcConfig {

    /** The project name. */
    private final String projectName;
    /** The file sets. */
    private final List<FileSet> fileSets;
    /** The output file. */
    private final File outputFile;
    /** The generate xml report. */
    private final boolean generateXmlReport;
    /** The rule sets. */
    private final List<String> ruleSets;

    /**
     * Instantiates a new code narc config.
     */
    public CodeNarcConfig() {
    }
}
