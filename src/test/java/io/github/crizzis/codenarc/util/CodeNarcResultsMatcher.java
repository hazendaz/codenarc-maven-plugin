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
package io.github.crizzis.codenarc.util;

import static lombok.AccessLevel.PRIVATE;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiPredicate;

import lombok.RequiredArgsConstructor;

import org.codenarc.results.Results;
import org.codenarc.rule.Rule;
import org.codenarc.rule.Violation;
import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;

/**
 * The Class CodeNarcResultsMatcher.
 */
@SuppressWarnings("unchecked")
@RequiredArgsConstructor(access = PRIVATE)
public class CodeNarcResultsMatcher extends BaseMatcher<Results> {

    /** The expected. */
    private final Results expected;
    /** The deep mismatch expected. */
    private Results deepMismatchExpected;
    /** The deep mismatch actual. */
    private Results deepMismatchActual;

    /**
     * Equal to results.
     *
     * @param expected
     *            the expected
     *
     * @return the code narc results matcher
     */
    public static CodeNarcResultsMatcher equalToResults(Results expected) {
        return new CodeNarcResultsMatcher(expected);
    }

    @Override
    public boolean matches(Object actual) {
        return areEqual((Results) actual, expected);
    }

    /**
     * Are equal.
     *
     * @param actual
     *            the actual
     * @param expected
     *            the expected
     *
     * @return true, if successful
     */
    private boolean areEqual(Results actual, Results expected) {
        boolean actualIsFile = actual.isFile();
        boolean expectedIsFile = expected.isFile();
        if (actualIsFile != expectedIsFile) {
            recordMismatch(actual, expected);
            return false;
        }
        if (actualIsFile) {
            return areFilesEqual(actual, expected);
        }
        if (actual.getTotalNumberOfFiles(false) != expected.getTotalNumberOfFiles(false)
                || !areListsEqual(actual.getChildren(), expected.getChildren(), this::areEqual)) {
            recordMismatch(actual, expected); // only needed when children lists differ in size
            return false;
        }
        return true;
    }

    /**
     * Are files equal.
     *
     * @param actual
     *            the actual
     * @param expected
     *            the expected
     *
     * @return true, if successful
     */
    private boolean areFilesEqual(Results actual, Results expected) {
        if (!actual.getPath().equals(expected.getPath())) {
            recordMismatch(actual, expected);
            return false;
        }
        if (!areListsEqual(actual.getViolations(), expected.getViolations(), violationComparator())) {
            recordMismatch(actual, expected);
            return false;
        }
        return true;
    }

    /**
     * Violation comparator.
     *
     * @return the comparator
     */
    private Comparator<Violation> violationComparator() {
        return Comparator.comparing(Violation::getLineNumber).thenComparing(Violation::getMessage)
                .thenComparing(Violation::getSourceLine).thenComparing(Violation::getRule, ruleComparator());
    }

    /**
     * Rule comparator.
     *
     * @return the comparator
     */
    private Comparator<Rule> ruleComparator() {
        return Comparator.comparing(Rule::getName).thenComparingInt(Rule::getPriority)
                .thenComparingInt(Rule::getCompilerPhase);
    }

    /**
     * Are lists equal.
     *
     * @param <T>
     *            the t
     * @param actual
     *            the actual
     * @param expected
     *            the expected
     * @param comparator
     *            the comparator
     *
     * @return true, if successful
     */
    private <T> boolean areListsEqual(List<T> actual, List<T> expected, Comparator<T> comparator) {
        return areListsEqual(actual, expected, (BiPredicate<T, T>) (actualElement,
                expectedElement) -> comparator.compare(actualElement, expectedElement) == 0);
    }

    /**
     * Are lists equal.
     *
     * @param <T>
     *            the t
     * @param actual
     *            the actual
     * @param expected
     *            the expected
     * @param comparisonPredicate
     *            the comparison predicate
     *
     * @return true, if successful
     */
    private <T> boolean areListsEqual(List<T> actual, List<T> expected, BiPredicate<T, T> comparisonPredicate) {
        Iterator<T> actualIterator = actual.iterator();
        Iterator<T> expectedIterator = expected.iterator();
        while (actualIterator.hasNext() && expectedIterator.hasNext()) {
            if (!comparisonPredicate.test(actualIterator.next(), expectedIterator.next())) {
                return false;
            }
        }
        return !actualIterator.hasNext() && !expectedIterator.hasNext();
    }

    /**
     * Record mismatch.
     *
     * @param actual
     *            the actual
     * @param expected
     *            the expected
     */
    private void recordMismatch(Results actual, Results expected) {
        if (Objects.isNull(deepMismatchExpected) || Objects.isNull(deepMismatchActual)) {
            this.deepMismatchExpected = expected;
            this.deepMismatchActual = actual;
        }
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("Results equal to ").appendValue(expected);
    }

    @Override
    public void describeMismatch(Object item, Description description) {
        description.appendValue(deepMismatchActual).appendText(" does not match ").appendValue(deepMismatchExpected);
    }
}
