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

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import org.codenarc.results.Results;

@Getter
@Setter
@ToString
public class CodeNarcAnalysis {

    private String codeNarcVersion;
    private String projectTitle;
    private String reportTimestamp; // no reliable way of Locale-sensitive parsing
    private Results results;
    private List<String> sourceDirectories = new ArrayList<>();

    public void addSourceDirectory(String sourceDirectory) {
        sourceDirectories.add(sourceDirectory);
    }
}
