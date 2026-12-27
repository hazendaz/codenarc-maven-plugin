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

import static org.junit.jupiter.api.DisplayNameGenerator.parameterTypesAsString;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.DisplayNameGenerator;

/**
 * The Class Phrasify.
 */
public class Phrasify implements DisplayNameGenerator {

    /** The wrapped. */
    private final Standard wrapped = new Standard();

    /**
     * Instantiates a new phrasify.
     */
    public Phrasify() {
    }

    @Override
    public String generateDisplayNameForClass(Class<?> testClass) {
        return wrapped.generateDisplayNameForClass(testClass);
    }

    @Override
    public String generateDisplayNameForNestedClass(List<Class<?>> enclosingInstanceTypes, Class<?> nestedClass) {
        return phrasify(wrapped.generateDisplayNameForNestedClass(enclosingInstanceTypes, nestedClass));
    }

    @Override
    public String generateDisplayNameForMethod(List<Class<?>> enclosingInstanceTypes, Class<?> testClass,
            Method testMethod) {
        String displayName = phrasify(testMethod.getName());
        if (hasParameters(testMethod)) {
            displayName += ' ' + parameterTypesAsString(testMethod);
        }
        return displayName;
    }

    /**
     * Has parameters.
     *
     * @param testMethod
     *            the test method
     *
     * @return true, if successful
     */
    private boolean hasParameters(Method testMethod) {
        return testMethod.getParameterCount() > 0;
    }

    /**
     * Phrasify.
     *
     * @param input
     *            the input
     *
     * @return the string
     */
    private String phrasify(String input) {
        return input.replaceAll("([A-Z]+)([A-Z][a-z])", "$1 $2").replaceAll("([a-z])([A-Z])", "$1 $2")
                .replaceAll("_", " ").toLowerCase(Locale.ROOT);
    }
}
