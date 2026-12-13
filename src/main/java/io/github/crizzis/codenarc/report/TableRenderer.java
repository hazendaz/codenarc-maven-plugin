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
import java.util.function.Consumer;

import org.apache.maven.doxia.sink.Sink;

/**
 * The Interface TableRenderer.
 *
 * @param <T>
 *            the t
 */
public interface TableRenderer<T> {

    /**
     * Render table.
     *
     * @param sink
     *            the sink
     * @param callback
     *            the callback
     */
    default void renderTable(Sink sink, Consumer<Consumer<T>> callback) {
        sink.table();
        sink.tableRows(null, false);
        renderHeader(sink);
        callback.accept(element -> renderRow(sink, element));
        sink.tableRows_();
        sink.table_();
    }

    /**
     * Render table.
     *
     * @param sink
     *            the sink
     * @param elements
     *            the elements
     */
    default void renderTable(Sink sink, Iterable<T> elements) {
        renderTable(sink, elements::forEach);
    }

    /**
     * Render header.
     *
     * @param sink
     *            the sink
     */
    default void renderHeader(Sink sink) {
        sink.tableRow();
        getHeaders().forEach(header -> {
            sink.tableHeaderCell();
            sink.text(header);
            sink.tableHeaderCell_();
        });
        sink.tableRow_();
    }

    /**
     * Gets the headers.
     *
     * @return the headers
     */
    List<String> getHeaders();

    /**
     * Render row.
     *
     * @param sink
     *            the sink
     * @param element
     *            the element
     */
    default void renderRow(Sink sink, T element) {
        sink.tableRow();
        for (int i = 0; i < getColumnCount(); ++i) {
            sink.tableCell();
            renderCell(sink, element, i);
            sink.tableCell_();
        }
        sink.tableRow_();
    }

    /**
     * Render cell.
     *
     * @param sink
     *            the sink
     * @param element
     *            the element
     * @param index
     *            the index
     */
    void renderCell(Sink sink, T element, int index);

    /**
     * Gets the column count.
     *
     * @return the column count
     */
    default int getColumnCount() {
        return getHeaders().size();
    }
}
