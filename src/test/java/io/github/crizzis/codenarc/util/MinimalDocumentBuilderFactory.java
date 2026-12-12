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

import javax.xml.parsers.DocumentBuilderFactory;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

/**
 * The Class MinimalDocumentBuilderFactory.
 */
@UtilityClass
public class MinimalDocumentBuilderFactory {

    /**
     * Instantiates a new minimal document builder factory.
     */
    public MinimalDocumentBuilderFactory() {
    }

    /**
     * New minimal instance.
     *
     * @return the document builder factory
     */
    @SneakyThrows
    public static DocumentBuilderFactory newMinimalInstance() {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        factory.setValidating(false);
        factory.setFeature("http://xml.org/sax/features/namespaces", false);
        factory.setFeature("http://xml.org/sax/features/validation", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-dtd-grammar", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        return factory;
    }
}
