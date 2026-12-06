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

public interface TableRenderer<T> {

    default void renderTable(Sink sink, Consumer<Consumer<T>> callback) {
        sink.table();
        renderHeader(sink);
        callback.accept(element -> renderRow(sink, element));
        sink.table_();
    }

    default void renderTable(Sink sink, Iterable<T> elements) {
        renderTable(sink, elements::forEach);
    }

    default void renderHeader(Sink sink) {
        sink.tableRow();
        getHeaders().forEach(header -> {
            sink.tableHeaderCell();
            sink.text(header);
            sink.tableHeaderCell_();
        });
        sink.tableRow_();
    }

    List<String> getHeaders();

    default void renderRow(Sink sink, T element) {
        sink.tableRow();
        for (int i = 0; i < getColumnCount(); ++i) {
            sink.tableCell();
            renderCell(sink, element, i);
            sink.tableCell_();
        }
        sink.tableRow_();
    }

    void renderCell(Sink sink, T element, int index);

    default int getColumnCount() {
        return getHeaders().size();
    }
}
