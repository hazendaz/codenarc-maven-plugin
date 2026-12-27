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
package io.github.crizzis.codenarc.parser;

import static java.util.Map.entry;
import static javax.xml.stream.XMLStreamConstants.COMMENT;
import static javax.xml.stream.XMLStreamConstants.END_DOCUMENT;
import static javax.xml.stream.XMLStreamConstants.ENTITY_DECLARATION;
import static javax.xml.stream.XMLStreamConstants.ENTITY_REFERENCE;
import static javax.xml.stream.XMLStreamConstants.NAMESPACE;
import static javax.xml.stream.XMLStreamConstants.NOTATION_DECLARATION;
import static javax.xml.stream.XMLStreamConstants.PROCESSING_INSTRUCTION;
import static javax.xml.stream.XMLStreamConstants.SPACE;
import static javax.xml.stream.XMLStreamConstants.START_DOCUMENT;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Consumer;

import javax.inject.Named;
import javax.inject.Singleton;
import javax.xml.stream.EventFilter;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.Characters;
import javax.xml.stream.events.EndElement;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * CodeNarc XML report parser. This class converts XML CodeNarc output files into instances of
 * {@link org.codenarc.results.Results}
 */
@Named
@Singleton
public class CodeNarcXmlParser {

    /** The factory. */
    private static final XMLInputFactory FACTORY = XMLInputFactory.newInstance();

    /**
     * Instantiates a new code narc xml parser.
     */
    public CodeNarcXmlParser() {
    }

    /**
     * Parse.
     *
     * @param xmlReport
     *            the xml report
     *
     * @return the code narc analysis
     *
     * @throws XmlParserException
     *             the xml parser exception
     */
    public CodeNarcAnalysis parse(File xmlReport) throws XmlParserException {
        try (InputStream xmlInput = Files.newInputStream(xmlReport.toPath())) {
            XMLEventReader xmlEventReader = FACTORY.createFilteredReader(FACTORY.createXMLEventReader(xmlInput),
                    NodesAttributesAndCharactersOnly.filter());
            CodeNarcXmlEventProcessor processor = new CodeNarcXmlEventProcessor(xmlEventReader);
            processor.process();
            return processor.getAnalysis();
        } catch (IOException | XMLStreamException | ClassCastException | IllegalArgumentException
                | IllegalStateException | NoSuchElementException e) {
            throw new XmlParserException(e);
        }
    }

    /**
     * The Class CodeNarcXmlEventProcessor.
     */
    @RequiredArgsConstructor
    @Getter
    private static class CodeNarcXmlEventProcessor {

        /** The event reader. */
        private final XMLEventReader eventReader;

        /** The consumer. */
        private final CodeNarcXmlEventConsumer consumer = new CodeNarcXmlEventConsumer();

        /** The end element consumer methods. */
        private final Map<String, Consumer<EndElement>> END_ELEMENT_CONSUMER_METHODS = Map.ofEntries(
                entry("CodeNarc", consumer::consumeEndCodeNarc), entry("Report", consumer::consumeEndReport),
                entry("Project", consumer::consumeEndProject),
                entry("SourceDirectory", consumer::consumeEndSourceDirectory),
                entry("PackageSummary", consumer::consumeEndPackageSummary),
                entry("Package", consumer::consumeEndPackage), entry("File", consumer::consumeEndFile),
                entry("Violation", consumer::consumeEndViolation), entry("SourceLine", consumer::consumeEndSourceLine),
                entry("Message", consumer::consumeEndMessage));

        /** The start element consumer methods. */
        private final Map<String, Consumer<StartElement>> START_ELEMENT_CONSUMER_METHODS = Map.ofEntries(
                entry("CodeNarc", consumer::consumeStartCodeNarc), entry("Report", consumer::consumeStartReport),
                entry("Project", consumer::consumeStartProject),
                entry("SourceDirectory", consumer::consumeStartSourceDirectory),
                entry("PackageSummary", consumer::consumeStartPackageSummary),
                entry("Package", consumer::consumeStartPackage), entry("File", consumer::consumeStartFile),
                entry("Violation", consumer::consumeStartViolation),
                entry("SourceLine", consumer::consumeStartSourceLine), entry("Message", consumer::consumeStartMessage));

        /**
         * Process.
         *
         * @throws XMLStreamException
         *             the xml stream exception
         */
        void process() throws XMLStreamException {
            while (eventReader.hasNext()) {
                XMLEvent xmlEvent = eventReader.nextEvent();
                if (xmlEvent.isStartElement()) {
                    handleStartElement(eventReader, xmlEvent.asStartElement());
                } else if (xmlEvent.isEndElement()) {
                    handleEndElement(xmlEvent.asEndElement());
                } else if (xmlEvent.isCharacters()) {
                    handleCharacters(xmlEvent.asCharacters());
                }
            }
        }

        /**
         * Handle characters.
         *
         * @param characters
         *            the characters
         */
        private void handleCharacters(Characters characters) {
            consumer.consumeCharacters(characters);
        }

        /**
         * Handle end element.
         *
         * @param endElement
         *            the end element
         */
        private void handleEndElement(EndElement endElement) {
            String name = endElement.getName().getLocalPart();
            END_ELEMENT_CONSUMER_METHODS.getOrDefault(name, element -> verifyIgnoredTag(name)).accept(endElement);
        }

        /**
         * Handle start element.
         *
         * @param eventReader
         *            the event reader
         * @param startElement
         *            the start element
         *
         * @throws XMLStreamException
         *             the xml stream exception
         */
        private void handleStartElement(XMLEventReader eventReader, StartElement startElement)
                throws XMLStreamException {
            String name = startElement.getName().getLocalPart();
            if (consumer.getSkippedTags().contains(name)) {
                skipUntilEnd(eventReader, name);
            }
            START_ELEMENT_CONSUMER_METHODS.getOrDefault(name, element -> verifyIgnoredTag(name)).accept(startElement);
        }

        /**
         * Skip until end.
         *
         * @param eventReader
         *            the event reader
         * @param name
         *            the name
         *
         * @throws XMLStreamException
         *             the xml stream exception
         */
        private void skipUntilEnd(XMLEventReader eventReader, String name) throws XMLStreamException {
            XMLEvent xmlEvent;
            do {
                xmlEvent = eventReader.nextEvent();
            } while (!xmlEvent.isEndElement() || !xmlEvent.asEndElement().getName().getLocalPart().equals(name));
        }

        /**
         * Verify ignored tag.
         *
         * @param name
         *            the name
         */
        private void verifyIgnoredTag(String name) {
            if (!consumer.getIgnoredTags().contains(name)) {
                throw new IllegalArgumentException("Unrecognized tag " + name);
            }
        }

        /**
         * Gets the analysis.
         *
         * @return the analysis
         */
        private CodeNarcAnalysis getAnalysis() {
            return consumer.getAnalysis();
        }
    }

    /**
     * The Class NodesAttributesAndCharactersOnly.
     */
    private static class NodesAttributesAndCharactersOnly implements EventFilter {

        /** The ignored events. */
        private static final List<Integer> IGNORED_EVENTS = List.of(START_DOCUMENT, END_DOCUMENT, ENTITY_DECLARATION,
                ENTITY_REFERENCE, COMMENT, PROCESSING_INSTRUCTION, NAMESPACE, SPACE, NOTATION_DECLARATION);

        /**
         * Instantiates a new nodes attributes and characters only.
         */
        private NodesAttributesAndCharactersOnly() {
        }

        /**
         * Filter.
         *
         * @return the event filter
         */
        private static EventFilter filter() {
            return new NodesAttributesAndCharactersOnly();
        }

        @Override
        public boolean accept(XMLEvent event) {
            if (event.isCharacters()) {
                return !event.asCharacters().isWhiteSpace();
            }
            return !IGNORED_EVENTS.contains(event.getEventType());
        }
    }

    /**
     * The Class XmlParserException.
     */
    public static class XmlParserException extends Exception {

        /** The serial version uid. */
        private static final long serialVersionUID = 1L;

        /**
         * Instantiates a new xml parser exception.
         *
         * @param cause
         *            the cause
         */
        public XmlParserException(Throwable cause) {
            super(cause);
        }
    }
}
