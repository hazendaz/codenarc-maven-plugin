# CodeNarc Maven Plugin

[![Java CI](https://github.com/hazendaz/codenarc-maven-plugin/workflows/Java%20CI/badge.svg)](https://github.com/hazendaz/codenarc-maven-plugin/actions?query=workflow%3A%22Java+CI%22)
[![Coverage Status](https://coveralls.io/repos/github/hazendaz/codenarc-maven-plugin/badge.svg?branch=master)](https://coveralls.io/github/hazendaz/codenarc-maven-plugin?branch=master)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.hazendaz.maven/codenarc-maven-plugin.svg)](https://central.sonatype.com/artifact/com.github.hazendaz.maven/codenarc-maven-plugin)
[![Apache 2](http://img.shields.io/badge/license-Apache%202-blue.svg)](http://www.apache.org/licenses/LICENSE-2.0)

![hazendaz](src/site/resources/images/hazendaz-banner.jpg)

A reporting plugin for CodeNarc that doesn't suck. 

### Basic Usage

As a Maven report:

```xml
<reporting>
    <plugins>
        ...
        <plugin>
            <groupId>com.github.hazendaz.maven</groupId>
            <artifactId>codenarc-maven-plugin</artifactId>
            <version>1.0.0</version>
        </plugin>
    </plugins>
</reporting>
```

As part of the `install` lifecycle: 

```xml
<build>
    <plugins>
        ...
        <plugin>
            <groupId>com.github.hazendaz.maven</groupId>
            <artifactId>codenarc-maven-plugin</artifactId>
            <version>1.0.0</version>
            <executions>
                <execution>
                    <goals>
                        <goal>verify</goal>
                    </goals>
                </execution>
            </executions>
            <configuration>
                <maxPriority1Violations>2</maxPriority1Violations>
                <maxPriority2Violations>3</maxPriority2Violations>
                <maxPriority3Violations>1</maxPriority3Violations>
            </configuration>
        </plugin>
    </plugins>
</build>
```

See the [docs](https://hazendaz.github.io/codenarc-maven-plugin/) for more info. 