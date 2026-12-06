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

import lombok.RequiredArgsConstructor;

/**
 * The Enum ReportElements.
 */
@RequiredArgsConstructor
public enum ReportElements {
    TITLE("//head/title"), GENERAL_INFO_SECTION_TITLE("//body/section1[1]/sectionTitle1/text()"),
    DESCRIPTION("//body/section1[1]/paragraph[1]/text()"), VERSION_CAPTION("//body/section1[1]/paragraph[2]/text()"),
    GENERATION_TIME("//body/section1[1]/paragraph[3]/text()"),

    SUMMARY_SECTION_TITLE("//body/section1[2]/sectionTitle1/text()"),
    SUMMARY_TOTAL_FILES_HEADER("//body/section1[2]/table//tableHeaderCell[1]"),
    SUMMARY_FILES_WITH_VIOLATIONS_HEADER("//body/section1[2]/table//tableHeaderCell[2]"),
    SUMMARY_TOTAL_VIOLATIONS_HEADER("//body/section1[2]/table//tableHeaderCell[3]"),
    SUMMARY_PRIORITY_ONE_VIOLATIONS_HEADER("//body/section1[2]/table//tableHeaderCell[4]"),
    SUMMARY_PRIORITY_TWO_VIOLATIONS_HEADER("//body/section1[2]/table//tableHeaderCell[5]"),
    SUMMARY_PRIORITY_THREE_VIOLATIONS_HEADER("//body/section1[2]/table//tableHeaderCell[6]"),
    PACKAGE_SUMMARY_TITLE("//body/section1[3]/sectionTitle1/text()"),
    PACKAGE_SUMMARY_SOURCE_DIRECTORY_CAPTION("//body/section1[3]/sectionTitle2/text()"),
    PACKAGE_SUMMARY_PACKAGE_HEADER("//body/section1[3]/table//tableHeaderCell[1]/text()"),
    PACKAGE_SUMMARY_FILES_WITH_VIOLATIONS_HEADER("//body/section1[3]/table//tableHeaderCell[2]/text()"),
    PACKAGE_SUMMARY_TOTAL_VIOLATION_HEADER("//body/section1[3]/table//tableHeaderCell[3]/text()"),
    PACKAGE_SUMMARY_PRIORITY_ONE_VIOLATIONS_HEADER("//body/section1[3]/table//tableHeaderCell[4]/text()"),
    PACKAGE_SUMMARY_PRIORITY_TWO_VIOLATIONS_HEADER("//body/section1[3]/table//tableHeaderCell[5]/text()"),
    PACKAGE_SUMMARY_PRIORITY_THREE_VIOLATIONS_HEADER("//body/section1[3]/table//tableHeaderCell[6]/text()"),
    FILES_TITLE("//body/section1[4]/sectionTitle1/text()"),
    FILES_SOURCE_DIRECTORY_CAPTION("//body/section1[4]/sectionTitle2/text()"),
    FILES_RULE_NAME_HEADER("//body/section1[4]/table//tableHeaderCell[1]/text()"),
    FILES_PRIORITY_HEADER("//body/section1[4]/table//tableHeaderCell[2]/text()"),
    FILES_LINE_HEADER("//body/section1[4]/table//tableHeaderCell[3]/text()"),
    FILES_SOURCE_LINE_MESSAGE_HEADER("//body/section1[4]/table//tableHeaderCell[4]/text()");

    /** The xpath. */
    private final String xpath;

    /**
     * Path.
     *
     * @return the string
     */
    public String path() {
        return xpath;
    }
}
