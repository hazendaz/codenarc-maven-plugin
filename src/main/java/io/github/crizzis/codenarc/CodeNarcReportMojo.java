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

import static org.apache.maven.plugins.annotations.LifecyclePhase.SITE;

import io.github.crizzis.codenarc.parser.CodeNarcAnalysis;
import io.github.crizzis.codenarc.parser.CodeNarcXmlParser;
import io.github.crizzis.codenarc.report.CodeNarcReportGenerator;

import java.io.File;
import java.nio.file.Path;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.inject.Inject;

import lombok.Getter;
import lombok.Setter;

import org.apache.maven.plugins.annotations.Execute;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.reporting.AbstractMavenReport;
import org.apache.maven.reporting.MavenReportException;

/**
 * Create a CodeNarc report (implies the execution of the {@code verify} goal)
 */
@Getter
@Setter
@Mojo(name = "codenarc", defaultPhase = SITE)
@Execute(goal = "verify")
public class CodeNarcReportMojo extends AbstractMavenReport {

    /** The xml parser. */
    private final CodeNarcXmlParser xmlParser;
    /** The report generator. */
    private final CodeNarcReportGenerator reportGenerator;

    /**
     * Instantiates a new code narc report mojo.
     *
     * @param xmlParser
     *            the xml parser
     * @param reportGenerator
     *            the report generator
     */
    @Inject
    public CodeNarcReportMojo(CodeNarcXmlParser xmlParser, CodeNarcReportGenerator reportGenerator) {
        this.xmlParser = xmlParser;
        this.reportGenerator = reportGenerator;
    }

    /**
     * Location where the generated XML report will be created
     */
    @Parameter(property = "codenarc.xmlOutputDirectory", defaultValue = "${project.build.directory}")
    private File xmlOutputDirectory;

    /**
     * Set this to "true" to bypass CodeNarc report generation entirely
     */
    @Parameter(property = "codenarc.skip", defaultValue = "false")
    private boolean skip;

    @Override
    public boolean canGenerateReport() {
        File xmlOutputFile = getXmlOutputFile();
        if (isSkip()) {
            getLog().info("Plugin execution skipped");
            return false;
        }
        if (!xmlOutputFile.exists() || !xmlOutputFile.canRead()) {
            getLog().info("CodeNarc report %s not found - skipping HTML report generation"
                    .formatted(xmlOutputFile.getPath()));
            return false;
        }
        return true;
    }

    @Override
    protected void executeReport(Locale locale) throws MavenReportException {
        CodeNarcAnalysis analysis = parseAnalysis();
        generateReport(analysis, locale);
    }

    /**
     * Generate report.
     *
     * @param analysis
     *            the analysis
     * @param locale
     *            the locale
     */
    private void generateReport(CodeNarcAnalysis analysis, Locale locale) {
        getLog().info("Report locale set to " + locale);
        reportGenerator.generate(analysis, getSink(), locale);
    }

    @Override
    public String getOutputPath() {
        return "codenarc";
    }

    /**
     * @deprecated Use {@link #getOutputPath()} instead.
     */
    @Deprecated
    @Override
    @SuppressWarnings("InlineMeSuggester") // MavenReport still requires this method and it must remain overridable.
    public String getOutputName() {
        return getOutputPath();
    }

    @Override
    public String getName(Locale locale) {
        return getCodeNarcMessages(locale).getString("report.codenarc.name");
    }

    @Override
    public String getDescription(Locale locale) {
        return getCodeNarcMessages(locale).getString("report.codenarc.description");
    }

    /**
     * Get code narc messages.
     *
     * @param locale
     *            the locale
     *
     * @return the resource bundle
     */
    private ResourceBundle getCodeNarcMessages(Locale locale) {
        return ResourceBundle.getBundle("codenarc-messages", locale);
    }

    /**
     * Parse analysis.
     *
     * @return the code narc analysis
     *
     * @throws MavenReportException
     *             the maven report exception
     */
    private CodeNarcAnalysis parseAnalysis() throws MavenReportException {
        File outputFile = getXmlOutputFile();
        try {
            getLog().info("CodeNarc report XML found, parsing");
            CodeNarcAnalysis analysis = xmlParser.parse(outputFile);
            getLog().info("Parsing completed");
            return analysis;
        } catch (CodeNarcXmlParser.XmlParserException e) {
            throw new MavenReportException("Could not parse: %s".formatted(outputFile.getAbsolutePath()), e);
        }
    }

    /**
     * Gets the xml output file.
     *
     * @return the xml output file
     */
    private File getXmlOutputFile() {
        File outputDirectory = getXmlOutputDirectory();
        return (outputDirectory == null ? Path.of("") : outputDirectory.toPath()).resolve("CodeNarc.xml").toFile();
    }
}
