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

import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import lombok.Getter;

import org.apache.commons.lang3.StringUtils;
import org.apache.maven.doxia.sink.Sink;
import org.codenarc.results.Results;

/**
 * The Class PackageSummaryTableRenderer.
 */
class PackageSummaryTableRenderer implements TableRenderer<Results>, Localizable {

    /** The priority one. */
    private static final int PRIORITY_ONE = 1;
    /** The priority two. */
    private static final int PRIORITY_TWO = 2;
    /** The priority three. */
    private static final int PRIORITY_THREE = 3;

    /** The default package name. */
    private final String defaultPackageName;

    /** The headers. */
    @Getter
    private final List<String> headers;

    /**
     * Instantiates a new package summary table renderer.
     *
     * @param locale
     *            the locale
     */
    PackageSummaryTableRenderer(Locale locale) {
        ResourceBundle messages = getCodeNarcMessages(locale);
        this.defaultPackageName = messages.getString("report.codenarc.default_package");
        this.headers = List.of(messages.getString("report.codenarc.package"),
                messages.getString("report.codenarc.files_with_violations"),
                messages.getString("report.codenarc.total_violations"),
                messages.getString("report.codenarc.priority_one_violations"),
                messages.getString("report.codenarc.priority_two_violations"),
                messages.getString("report.codenarc.priority_three_violations"));
    }

    @Override
    public void renderCell(Sink sink, Results element, int index) {
        switch (index) {
            case 0:
                sink.text(getPackageName(element));
                break;
            case 1:
                sink.text(String.valueOf(element.getNumberOfFilesWithViolations(PRIORITY_THREE, false)));
                break;
            case 2:
                sink.text(String.valueOf(element.getNumberOfViolationsWithPriority(PRIORITY_ONE, false)
                        + element.getNumberOfViolationsWithPriority(PRIORITY_TWO, false)
                        + element.getNumberOfViolationsWithPriority(PRIORITY_THREE, false)));
                break;
            case 3:
                sink.text(String.valueOf(element.getNumberOfViolationsWithPriority(PRIORITY_ONE, false)));
                break;
            case 4:
                sink.text(String.valueOf(element.getNumberOfViolationsWithPriority(PRIORITY_TWO, false)));
                break;
            case 5:
                sink.text(String.valueOf(element.getNumberOfViolationsWithPriority(PRIORITY_THREE, false)));
                break;
        }
    }

    /**
     * Get package name.
     *
     * @param element
     *            the element
     *
     * @return the string
     */
    private String getPackageName(Results element) {
        return StringUtils.isBlank(element.getPath()) ? defaultPackageName : element.getPath().replace("/", ".");
    }
}
