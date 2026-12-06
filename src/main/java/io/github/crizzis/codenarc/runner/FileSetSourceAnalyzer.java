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

import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import org.apache.maven.model.FileSet;
import org.codenarc.analyzer.AbstractSourceAnalyzer;
import org.codenarc.analyzer.FilesystemSourceAnalyzer;
import org.codenarc.results.DirectoryResults;
import org.codenarc.results.Results;
import org.codenarc.ruleset.RuleSet;

/**
 * A composite-style analyzer that supports multiple {@link FileSet}s by using multiple
 * {@link FilesystemSourceAnalyzer}s
 */
@RequiredArgsConstructor
class FileSetSourceAnalyzer extends AbstractSourceAnalyzer {

    /** The file sets. */
    @NonNull
    private final List<FileSet> fileSets;

    @Override
    @SuppressWarnings("unchecked")
    public Results analyze(RuleSet ruleSet) {
        return fileSets.stream().map(fileSet -> analyze(fileSet, ruleSet))
                .collect(Collector.of(DirectoryResults::new, DirectoryResults::addChild, (left, right) -> {
                    right.getChildren().forEach(left::addChild);
                    return left;
                }));
    }

    /**
     * Analyze.
     *
     * @param fileSet
     *            the file set
     * @param ruleSet
     *            the rule set
     *
     * @return the results
     */
    private Results analyze(FileSet fileSet, RuleSet ruleSet) {
        FilesystemSourceAnalyzer analyzer = new FilesystemSourceAnalyzer();
        analyzer.setBaseDirectory(fileSet.getDirectory());
        analyzer.setIncludes(String.join(",", fileSet.getIncludes()));
        analyzer.setExcludes(String.join(",", fileSet.getExcludes()));
        return (Results) analyzer.analyze(ruleSet).getChildren().get(0);
    }

    @Override
    public List<String> getSourceDirectories() {
        return fileSets.stream().map(FileSet::getDirectory).collect(Collectors.toList());
    }
}
