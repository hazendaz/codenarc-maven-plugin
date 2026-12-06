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
import org.codenarc.rule.Violation;

/**
 * The Class ViolationTableRenderer.
 */
class ViolationTableRenderer implements TableRenderer<Violation>, Localizable {

    /** The headers. */
    @Getter
    private final List<String> headers;

    /**
     * Instantiates a new violation table renderer.
     *
     * @param locale
     *            the locale
     */
    ViolationTableRenderer(Locale locale) {
        ResourceBundle messages = getCodeNarcMessages(locale);
        this.headers = List.of(messages.getString("report.codenarc.rule_name"),
                messages.getString("report.codenarc.priority"), messages.getString("report.codenarc.line"),
                messages.getString("report.codenarc.source_line_message"));
    }

    @Override
    public void renderCell(Sink sink, Violation element, int index) {
        switch (index) {
            case 0:
                sink.text(element.getRule().getName());
                break;
            case 1:
                sink.text(String.valueOf(element.getRule().getPriority()));
                break;
            case 2:
                sink.text(String.valueOf(element.getLineNumber()));
                break;
            case 3:
                sink.paragraph();
                sink.italic();
                sink.text(element.getSourceLine());
                sink.italic_();
                sink.paragraph_();
                sink.paragraph();
                sink.text(element.getMessage());
                sink.paragraph_();
                break;
        }
    }
}
