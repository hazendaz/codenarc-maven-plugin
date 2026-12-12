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

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

import org.codenarc.results.Results;

/**
 * Performs a DFS traversal of CodeNarc results
 */
@SuppressWarnings("unchecked")
class ResultWalker {

    /** The files. */
    static final Predicate<Results> FILES = Results::isFile;
    /** The directories. */
    static final Predicate<Results> DIRECTORIES = Predicate.not(FILES);
    /** The source roots. */
    static final Predicate<Results> SOURCE_ROOTS = DIRECTORIES
            .and(results -> Objects.nonNull(results.getPath()) && results.getPath().isBlank());
    /** The directories with files. */
    static final Predicate<Results> DIRECTORIES_WITH_FILES = results -> results.getChildren().stream().anyMatch(FILES);

    /** The to visit. */
    private final Deque<Results> toVisit = new ArrayDeque<>();

    /**
     * Instantiates a new result walker.
     */
    ResultWalker() {
    }

    /**
     * Walk.
     *
     * @param results
     *            the results
     * @param filter
     *            the filter
     * @param action
     *            the action
     */
    void walk(Results results, Predicate<Results> filter, Consumer<Results> action) {
        if (filter.test(results)) {
            action.accept(results);
        }
        results.getChildren().stream().sorted(Comparator.comparing(Results::isFile).reversed())
                .forEachOrdered(child -> walk((Results) child, filter, action));
    }
}
