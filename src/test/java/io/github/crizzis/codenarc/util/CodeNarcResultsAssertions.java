/*
 *    Copyright 2020-2027 the original author or authors.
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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.codenarc.results.Results;
import org.codenarc.rule.Violation;

/**
 * The Class CodeNarcResultsAssertions.
 */
public final class CodeNarcResultsAssertions {
    /**
     * Instantiates a new code narc results assertions.
     */
    private CodeNarcResultsAssertions() {
    }

    /**
     * Assert results.
     *
     * @param actual
     *            the actual
     * @param expected
     *            the expected
     */
    @SuppressWarnings("unchecked")
    public static void assertResults(Results actual, Results expected) {
        assertThat(actual.isFile()).isEqualTo(expected.isFile());
        if (expected.isFile()) {
            assertThat(actual.getPath()).isEqualTo(expected.getPath());
            List<Violation> violations = actual.getViolations();
            assertThat(violations).as("Violations in %s", expected.getPath()).zipSatisfy(expected.getViolations(),
                    CodeNarcResultsAssertions::assertViolation);
        } else {
            assertThat(actual.getTotalNumberOfFiles(false)).isEqualTo(expected.getTotalNumberOfFiles(false));
            List<Results> children = actual.getChildren();
            assertThat(children).zipSatisfy(expected.getChildren(), CodeNarcResultsAssertions::assertResults);
        }
    }

    /**
     * Assert violation.
     *
     * @param actual
     *            the actual
     * @param expected
     *            the expected
     */
    private static void assertViolation(Violation actual, Violation expected) {
        assertThat(actual.getLineNumber()).isEqualTo(expected.getLineNumber());
        assertThat(actual.getMessage()).isEqualTo(expected.getMessage());
        assertThat(actual.getSourceLine()).isEqualTo(expected.getSourceLine());
        assertThat(actual.getRule().getName()).isEqualTo(expected.getRule().getName());
        assertThat(actual.getRule().getPriority()).isEqualTo(expected.getRule().getPriority());
        assertThat(actual.getRule().getCompilerPhase()).isEqualTo(expected.getRule().getCompilerPhase());
    }
}
