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

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import lombok.Getter;

import org.apache.commons.lang3.StringUtils;
import org.apache.maven.doxia.sink.Sink;

/**
 * The Class SinkMock.
 */
public class SinkMock implements InvocationHandler {

    /** The indent string. */
    private static final String INDENT_STRING = "    ";
    /** The end tag suffix. */
    private static final String END_TAG_SUFFIX = "_";

    /** The result. */
    private StringBuilder result;

    /** The flushed. */
    @Getter
    private boolean flushed;

    /** The closed. */
    @Getter
    private boolean closed;

    /** The indent. */
    private int indent;

    /**
     * Instantiates a new sink mock.
     */
    public SinkMock() {
    }

    /**
     * Initialize.
     *
     * @return the sink
     */
    public Sink initialize() {
        result = new StringBuilder();
        appendStartTag("report");
        return (Sink) Proxy.newProxyInstance(SinkMock.class.getClassLoader(), new Class[] { Sink.class }, this);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) {
        if (isFlush(method)) {
            flushed = true;
        } else if (isClose(method)) {
            closed = true;
        }
        if (isText(method)) {
            appendElement(currentIndent(), args[0]);
        } else if (isEndTag(method)) {
            appendEndTag(method.getName());
        } else {
            appendStartTag(method.getName());
        }
        return null;
    }

    /**
     * Append start tag.
     *
     * @param methodName
     *            the method name
     */
    private void appendStartTag(String methodName) {
        appendTag(methodName, increasedIndent(), false);
    }

    /**
     * Append end tag.
     *
     * @param methodName
     *            the method name
     */
    private void appendEndTag(String methodName) {
        appendTag(methodName, decreasedIndent(), true);
    }

    /**
     * Is close.
     *
     * @param method
     *            the method
     *
     * @return true, if successful
     */
    private boolean isClose(Method method) {
        return method.getName().equals("close");
    }

    /**
     * Is flush.
     *
     * @param method
     *            the method
     *
     * @return true, if successful
     */
    private boolean isFlush(Method method) {
        return method.getName().equals("flush");
    }

    /**
     * Is text.
     *
     * @param method
     *            the method
     *
     * @return true, if successful
     */
    private boolean isText(Method method) {
        return method.getName().equals("text");
    }

    /**
     * Append tag.
     *
     * @param methodName
     *            the method name
     * @param indent
     *            the indent
     * @param end
     *            the end
     */
    private void appendTag(String methodName, String indent, boolean end) {
        appendElement(indent, getTag(methodName, end));
    }

    /**
     * Append element.
     *
     * @param prefix
     *            the prefix
     * @param element
     *            the element
     */
    private void appendElement(String prefix, Object element) {
        result.append(prefix).append(element).append("\n");
    }

    /**
     * Get tag.
     *
     * @param methodName
     *            the method name
     * @param end
     *            the end
     *
     * @return the string
     */
    private String getTag(String methodName, boolean end) {
        return "<" + (end ? "/" : "") + StringUtils.stripEnd(methodName, END_TAG_SUFFIX) + ">";
    }

    /**
     * Decreased indent.
     *
     * @return the string
     */
    private String decreasedIndent() {
        return INDENT_STRING.repeat(Math.max(0, --indent));
    }

    /**
     * Current indent.
     *
     * @return the string
     */
    private String currentIndent() {
        return INDENT_STRING.repeat(Math.max(0, indent));
    }

    /**
     * Increased indent.
     *
     * @return the string
     */
    private String increasedIndent() {
        return INDENT_STRING.repeat(Math.max(0, indent++));
    }

    /**
     * Is end tag.
     *
     * @param method
     *            the method
     *
     * @return true, if successful
     */
    private boolean isEndTag(Method method) {
        return method.getName().endsWith(END_TAG_SUFFIX);
    }

    /**
     * Terminate.
     *
     * @return the string
     */
    public String terminate() {
        appendEndTag("report_");
        String report = result.toString();
        result = new StringBuilder();
        return report;
    }
}
