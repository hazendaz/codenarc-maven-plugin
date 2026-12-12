# CodeNarc Maven Plugin

[![Java CI](https://github.com/hazendaz/codenarc-maven-plugin/workflows/Java%20CI/badge.svg)](https://github.com/hazendaz/codenarc-maven-plugin/actions?query=workflow%3A%22Java+CI%22)
[![Coverage Status](https://coveralls.io/repos/github/hazendaz/codenarc-maven-plugin/badge.svg?branch=master)](https://coveralls.io/github/hazendaz/codenarc-maven-plugin?branch=master)
[![Docs](https://img.shields.io/badge/docs-GitHub%20Pages-blue?logo=github)](https://hazendaz.github.io/codenarc-maven-plugin/)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.hazendaz.maven/codenarc-maven-plugin.svg)](https://central.sonatype.com/artifact/com.github.hazendaz.maven/codenarc-maven-plugin)
[![Apache 2](https://img.shields.io/badge/license-Apache%202-blue.svg)](https://www.apache.org/licenses/LICENSE-2.0)

![hazendaz](src/site/resources/images/hazendaz-banner.jpg)

The CodeNarc Maven Plugin runs [CodeNarc](https://codenarc.github.io/CodeNarc/), a static analysis tool for Groovy, against the Groovy sources in a Maven project. Use it to generate an XML analysis report, optionally fail a build when violation counts exceed configured limits, and render an HTML report for Maven Site.

## Requirements and versions

- Java 17 or newer. The plugin descriptor requires Java 17.
- Maven 3.9.0 or newer. This is the minimum declared by the plugin descriptor.
- The plugin supplies CodeNarc 4.0.0 and Groovy 6.0.1 as plugin dependencies. A separate Groovy dependency is not needed just to run analysis. Use a project Groovy compiler that is compatible with the Groovy sources you analyze.

These are the versions in this project’s POM; they are not a claim that every possible Groovy compiler configuration is supported. The repository CI additionally exercises Java 25 with Maven 3.9.16 and Maven 4.0.0-rc-7.

## Install and configure

The published artifact is `com.github.hazendaz.maven:codenarc-maven-plugin`. Declare its released version explicitly in your project (the version shown below is an example):

```xml
<build>
  <plugins>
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
        <maxPriority1Violations>0</maxPriority1Violations>
        <maxPriority2Violations>5</maxPriority2Violations>
        <maxPriority3Violations>-1</maxPriority3Violations>
      </configuration>
    </plugin>
  </plugins>
</build>
```

`verify` is bound to Maven’s `verify` phase by default. This setup analyzes sources during `mvn verify` and later lifecycle commands such as `mvn install`; the build fails only when one of the configured priority limits is exceeded. With all limits left at their default of `-1`, findings do not fail the build.

For a quick one-off run without adding an execution, invoke the goal directly:

```sh
mvn codenarc:verify
```

Use the Maven wrapper (`./mvnw` or `mvnw.cmd`) for a consistent Maven installation where available.

## Goals

| Goal | Default phase / behavior |
| --- | --- |
| `codenarc:verify` | Bound to `verify`. Runs CodeNarc, writes `CodeNarc.xml` by default, then checks the priority 1, 2, and 3 violation limits. A limit is enforced only when it is zero or greater; the build fails if the count is greater than the limit. |
| `codenarc:codenarc` | Bound to `site`; runs `verify` first, then reads the XML report and generates the CodeNarc HTML report. Under `mvn site`, the HTML output is in the site output directory (normally `target/site/codenarc.html`). For direct invocation, Maven’s report output directory is normally `target/reports`, producing `target/reports/codenarc.html`. If the XML is missing or unreadable, HTML generation is skipped. |
| `codenarc:help` | Displays plugin goals; use `-Ddetail=true -Dgoal=verify` to display parameters and defaults for a goal. |

The XML report defaults to `${project.build.directory}/CodeNarc.xml` (normally `target/CodeNarc.xml`). Set `xmlOutputDirectory` to change the directory; the filename remains `CodeNarc.xml`.

## Configuration

The following are the plugin-defined parameters; Maven’s report goal also has standard report parameters inherited from Maven’s reporting API. All parameters below apply to `verify` unless noted. Maven user properties can be used on the command line in place of XML configuration.

| Parameter | User property | Default | Description |
| --- | --- | --- | --- |
| `skip` | `codenarc.skip` | `false` | Skips CodeNarc execution and the report when `true`. |
| `xmlOutputDirectory` | `codenarc.xmlOutputDirectory` | `${project.build.directory}` | Directory in which `CodeNarc.xml` is written and read. |
| `xmlOutput` | `codenarc.xmlOutput` | `true` | Disables XML output when `false`; HTML report generation then has no input and is skipped. Analysis and configured violation limits still run. |
| `includes` | `codenarc.includes` | `**/*.groovy` | Ant-style include patterns, applied to each analyzed file set. |
| `excludes` | `codenarc.excludes` | none | Ant-style exclude patterns. Excludes take precedence over includes. |
| `includeMain` | `codenarc.includeMain` | `true` | Whether to analyze main sources. |
| `includeTests` | `codenarc.includeTests` | `false` | Whether to analyze test sources. |
| `sources` | `codenarc.sources` | `src/main/groovy` | Custom main-source Maven `FileSet` entries. |
| `testSources` | `codenarc.testSources` | `src/test/groovy` | Custom test-source Maven `FileSet` entries. |
| `defaultRuleSets` | `codenarc.defaultRuleSets` | `rulesets/basic.xml`, `rulesets/exceptions.xml`, `rulesets/imports.xml` | CodeNarc ruleset names/paths. Configuring this replaces the defaults. |
| `additionalRuleSets` | `codenarc.additionalRulesets` | none | Additional custom ruleset files, appended to `defaultRuleSets`. |
| `maxPriority1Violations` | `codenarc.maxPriority1Violations` | `-1` | Maximum allowed priority 1 findings; negative disables the limit. |
| `maxPriority2Violations` | `codenarc.maxPriority2Violations` | `-1` | Maximum allowed priority 2 findings; negative disables the limit. |
| `maxPriority3Violations` | `codenarc.maxPriority3Violations` | `-1` | Maximum allowed priority 3 findings; negative disables the limit. |
| `ignoreExistingReport` | `codenarc.ignoreExistingReport` | `true` | When `false` and the configured XML report already exists, read its results instead of rerunning CodeNarc. If no report exists, analysis runs normally. |

`codenarc:codenarc` exposes `skip` and `xmlOutputDirectory`, using the same user properties and defaults as above. Standard reporting parameters such as report output directory, locale, and input/output encoding are provided by Maven’s reporting API; when invoked through `mvn site`, site output settings are controlled by Maven Site.

The generated `codenarc:help` goal accepts:

| Parameter | Default | Description |
| --- | --- | --- |
| `detail` | `false` | Show settable parameters for goals. |
| `goal` | none | Limit help output to the named goal. |
| `indentSize` | `2` | Indentation size for help output; must be positive. |
| `lineLength` | `80` | Maximum help line length; must be positive. |

### Source roots and file selection

Without custom roots, main Groovy files are found below `src/main/groovy` and test Groovy files below `src/test/groovy`. Main sources are analyzed by default; tests are not. Groovy compiler source roots can be read from plugin integrations when available; otherwise these defaults or explicitly configured file sets are used.

Configure custom roots using Maven `FileSet` elements. The plugin uses each file set’s directory, includes, and excludes; the global `includes` and `excludes` are added to each configured file set:

```xml
<configuration>
  <sources>
    <fileSet>
      <directory>src/main/groovy</directory>
    </fileSet>
    <fileSet>
      <directory>src/main/additional</directory>
      <excludes>
        <exclude>generated/**</exclude>
      </excludes>
    </fileSet>
  </sources>
  <testSources>
    <fileSet>
      <directory>src/test/groovy</directory>
    </fileSet>
  </testSources>
  <includeTests>true</includeTests>
  <includes>
    <include>**/*.groovy</include>
  </includes>
</configuration>
```

Global excludes take precedence over includes. Test-source roots have no effect unless `includeTests` is enabled; main roots are omitted when `includeMain` is false.

### CodeNarc rulesets and configuration files

By default the plugin uses CodeNarc’s Basic, Exceptions, and Imports rulesets. To select a different set, configure `defaultRuleSets`. Add project-local ruleset files with `additionalRuleSets`; these are files, not classpath rule-set names.

```xml
<configuration>
  <defaultRuleSets>
    <defaultRuleSet>rulesets/formatting.xml</defaultRuleSet>
    <defaultRuleSet>rulesets/comments.xml</defaultRuleSet>
  </defaultRuleSets>
  <additionalRuleSets>
    <additionalRuleSet>${project.basedir}/config/custom-rules.xml</additionalRuleSet>
  </additionalRuleSets>
</configuration>
```

This replaces the three default rulesets with Formatting and Comments, then adds `config/custom-rules.xml`. Create valid rulesets using the [CodeNarc ruleset documentation](https://codenarc.github.io/CodeNarc/codenarc-creating-ruleset.html); see the [ruleset index](https://codenarc.github.io/CodeNarc/codenarc-rule-index.html) for built-in choices.

CodeNarc’s `codenarc.properties` can also be placed in the project resource root, as noted in the project FAQ. It is not a Maven-plugin parameter; consult [CodeNarc configuration documentation](https://codenarc.github.io/CodeNarc/) for its supported properties.

### Skip and separate analysis from enforcement

Skip either goal using its shared property:

```sh
mvn -Dcodenarc.skip=true verify
```

To run analysis without writing an XML report (and therefore without an HTML report), but still apply violation thresholds:

```sh
mvn -Dcodenarc.xmlOutput=false codenarc:verify
```

For the advanced case where analysis and threshold enforcement must be separate executions, set `ignoreExistingReport` to `false` on the later execution. That execution reuses the existing XML if present. Run `clean` as appropriate to prevent consuming stale results.

## Reporting and Maven Site

To include the report in a Maven-generated site, add the plugin to `<reporting>`:

```xml
<reporting>
  <plugins>
    <plugin>
      <groupId>com.github.hazendaz.maven</groupId>
      <artifactId>codenarc-maven-plugin</artifactId>
      <version>1.0.0</version>
    </plugin>
  </plugins>
</reporting>
```

Run `mvn site`; the report appears as **CodeNarc Report** in Project Reports. The report goal runs `verify` first; a threshold failure prevents normal completion of report generation. The report reads the XML from `xmlOutputDirectory`; disabling XML output or skipping CodeNarc means there is no HTML report to render. Set verification parameters on the plugin’s build configuration when analysis needs custom roots, rulesets, or thresholds.

To invoke report generation directly, use:

```sh
mvn codenarc:codenarc
```

## Troubleshooting

- **Maven or Java version rejected:** use Java 17+ and Maven 3.9.0+.
- **No Groovy sources analyzed:** check the expected `src/main/groovy` / `src/test/groovy` roots, `includeMain` / `includeTests`, custom `FileSet` paths, and include/exclude patterns.
- **Build fails on violations:** inspect the violation counts and set the matching `maxPriority*Violations` threshold. A negative value disables that priority’s build gate.
- **Ruleset load or analysis error:** confirm each built-in ruleset name is valid and each `additionalRuleSets` path exists and contains valid CodeNarc ruleset XML.
- **No HTML report:** check that `codenarc.skip` is not true, `xmlOutput` is enabled, and readable `CodeNarc.xml` exists in the configured XML output directory.
- **Unexpected results from an earlier run:** when using `ignoreExistingReport=false`, clean the project before analysis when stale XML must not be reused.

## Further reading

- [Project site](https://hazendaz.github.io/codenarc-maven-plugin/)
- [CodeNarc documentation](https://codenarc.github.io/CodeNarc/)
- [CodeNarc ruleset index](https://codenarc.github.io/CodeNarc/codenarc-rule-index.html)
- [CodeNarc ruleset creation](https://codenarc.github.io/CodeNarc/codenarc-creating-ruleset.html)
- [Maven build lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)
- [Maven plugin configuration](https://maven.apache.org/guides/mini/guide-configuring-plugins.html)
- [Maven Site Plugin](https://maven.apache.org/plugins/maven-site-plugin/)
- [Maven file sets](https://maven.apache.org/shared/file-management/fileset.html)
