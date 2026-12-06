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

import org.apache.maven.doxia.sink.Sink;
import org.codenarc.results.DirectoryResults;

/**
 * The Class SummaryTableRenderer.
 */
class SummaryTableRenderer implements TableRenderer<DirectoryResults>, Localizable {

    /** The priority one. */
    private static final int PRIORITY_ONE = 1;
    /** The priority two. */
    private static final int PRIORITY_TWO = 2;
    /** The priority three. */
    private static final int PRIORITY_THREE = 3;

    /** The headers. */
    @Getter
    private final List<String> headers;

    /**
     * Instantiates a new summary table renderer.
     *
     * @param locale
     *            the locale
     */
    SummaryTableRenderer(Locale locale) {
        ResourceBundle messages = getCodeNarcMessages(locale);
        this.headers = List.of(messages.getString("report.codenarc.total_files"),
                messages.getString("report.codenarc.files_with_violations"),
                messages.getString("report.codenarc.total_violations"),
                messages.getString("report.codenarc.priority_one_violations"),
                messages.getString("report.codenarc.priority_two_violations"),
                messages.getString("report.codenarc.priority_three_violations"));
    }

    @Override
    public void renderCell(Sink sink, DirectoryResults element, int index) {
        sink.text(String.valueOf(getValue(element, index)));
    }

    /**
     * Get value.
     *
     * @param element
     *            the element
     * @param index
     *            the index
     *
     * @return the int
     */
    public int getValue(DirectoryResults element, int index) {
        switch (index) {
            case 0:
                return element.getTotalNumberOfFiles();
            case 1:
                return element.getNumberOfFilesWithViolations(PRIORITY_THREE);
            case 2:
                return (element.getNumberOfViolationsWithPriority(PRIORITY_ONE)
                        + element.getNumberOfViolationsWithPriority(PRIORITY_TWO)
                        + element.getNumberOfViolationsWithPriority(PRIORITY_THREE));
            case 3:
                return element.getNumberOfViolationsWithPriority(PRIORITY_ONE);
            case 4:
                return element.getNumberOfViolationsWithPriority(PRIORITY_TWO);
            case 5:
                return element.getNumberOfViolationsWithPriority(PRIORITY_THREE);
            default:
                throw new IllegalArgumentException("Invalid table cell index");
        }
    }
}
