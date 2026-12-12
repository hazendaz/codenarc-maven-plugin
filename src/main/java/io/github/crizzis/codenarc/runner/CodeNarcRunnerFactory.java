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

import javax.inject.Named;
import javax.inject.Singleton;

import org.codenarc.CodeNarcRunner;
import org.codenarc.report.XmlReportWriter;

/**
 * Configures a {@link org.codenarc.CodeNarcRunner} used for running the {@code verify} goal
 */
@Named
@Singleton
public class CodeNarcRunnerFactory {

    /**
     * Instantiates a new code narc runner factory.
     */
    public CodeNarcRunnerFactory() {
    }

    /**
     * New code narc runner.
     *
     * @param config
     *            the config
     *
     * @return the code narc runner
     */
    public CodeNarcRunner newCodeNarcRunner(CodeNarcConfig config) {
        CodeNarcRunner runner = new CodeNarcRunner();
        runner.setRuleSetFiles(joinedRuleSets(config));
        if (config.isGenerateXmlReport()) {
            configureXmlOutput(config, runner);
        }
        runner.setSourceAnalyzer(new FileSetSourceAnalyzer(config.getFileSets()));
        return runner;
    }

    /**
     * Configure xml output.
     *
     * @param config
     *            the config
     * @param runner
     *            the runner
     */
    private void configureXmlOutput(CodeNarcConfig config, CodeNarcRunner runner) {
        XmlReportWriter xmlReportWriter = new XmlReportWriter();
        xmlReportWriter.setTitle(config.getProjectName());
        xmlReportWriter.setOutputFile(config.getOutputFile().getAbsolutePath());
        runner.setReportWriters(List.of(xmlReportWriter));
    }

    /**
     * Joined rule sets.
     *
     * @param config
     *            the config
     *
     * @return the string
     */
    private String joinedRuleSets(CodeNarcConfig config) {
        return String.join(",", config.getRuleSets());
    }

}
