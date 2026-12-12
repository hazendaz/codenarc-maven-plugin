## Usage

The plugin runs CodeNarc against Groovy sources and can be used as a build quality gate, a Maven report, or a
standalone HTML report goal. It requires Java 17 or newer and Maven 3.9.0 or newer. The plugin supplies CodeNarc 4.0.0
and Groovy 6.0.1.

### Goals

* `codenarc:verify` runs analysis and checks thresholds. Its default phase is `verify`.
* `codenarc:codenarc` runs `verify` first and renders the XML report as HTML. Its default phase is `site`.
* `codenarc:help` shows goal help; use `-Ddetail=true -Dgoal=verify` for parameter details.

### Install and configure

Declare the released plugin artifact and its version explicitly:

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

`verify` is bound to Maven's `verify` phase by default and requires test dependency resolution. A priority limit is
enforced only when it is zero or greater. The build fails if the actual violation count exceeds the limit. With the
default value `-1`, no violation limit is enforced for that priority.

For a one-off invocation, run `mvn codenarc:verify`.

### Default source, ruleset, and report settings

By default, the plugin:

* analyzes `src/main/groovy`;
* includes files matching `**/*.groovy`;
* does not analyze `src/test/groovy`;
* uses `rulesets/basic.xml`, `rulesets/exceptions.xml`, and `rulesets/imports.xml`;
* writes XML to `${project.build.directory}/CodeNarc.xml`, normally `target/CodeNarc.xml`;
* reruns analysis instead of reusing an existing XML report;
* does not fail for priority violations because all three thresholds default to `-1`.

The effective main and test source roots can come from the configured Maven `FileSet`s or from available Groovy compiler
plugin integrations. An integration that supplies roots takes precedence over configured roots; otherwise, custom roots
or the defaults above are used. A separate Groovy dependency is not needed to run analysis; use a project compiler
compatible with the Groovy sources being analyzed.

### Parameters

| XML parameter | Maven user property | Default | Behavior |
| --- | --- | --- | --- |
| `skip` | `codenarc.skip` | `false` | Skips verification or HTML report generation. |
| `xmlOutputDirectory` | `codenarc.xmlOutputDirectory` | `${project.build.directory}` | Directory for `CodeNarc.xml`. |
| `xmlOutput` | `codenarc.xmlOutput` | `true` | Disable XML output with `false`; analysis and thresholds still run. |
| `includes` | `codenarc.includes` | `**/*.groovy` | Ant-style patterns added to each source `FileSet`. |
| `excludes` | `codenarc.excludes` | none | Ant-style patterns added to each source `FileSet`; excludes take precedence. |
| `includeMain` | `codenarc.includeMain` | `true` | Includes main sources. |
| `includeTests` | `codenarc.includeTests` | `false` | Includes test sources. |
| `sources` | `codenarc.sources` | `src/main/groovy` | Custom main-source Maven `FileSet`s. |
| `testSources` | `codenarc.testSources` | `src/test/groovy` | Custom test-source Maven `FileSet`s. |
| `defaultRuleSets` | `codenarc.defaultRuleSets` | `rulesets/basic.xml,rulesets/exceptions.xml,rulesets/imports.xml` | Replaces the default rulesets. |
| `additionalRuleSets` | `codenarc.additionalRulesets` | none | Appends custom ruleset files. |
| `maxPriority1Violations` | `codenarc.maxPriority1Violations` | `-1` | Priority 1 threshold. |
| `maxPriority2Violations` | `codenarc.maxPriority2Violations` | `-1` | Priority 2 threshold. |
| `maxPriority3Violations` | `codenarc.maxPriority3Violations` | `-1` | Priority 3 threshold. |
| `ignoreExistingReport` | `codenarc.ignoreExistingReport` | `true` | With `false`, reuse an existing XML report if present. |

The XML element and Maven property names are different in some cases. Configure XML elements by the names in the table,
and use the corresponding `codenarc.*` property for command-line overrides.

### Generating a Report as Part of the Site Lifecycle

The CodeNarc Plugin can also be used for reporting: simply add the plugin definition to the `<reporting>` section of your `pom.xml`:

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

With this configuration, `mvn site` normally generates `target/site/codenarc.html` when a readable XML report is
available. The report appears as **CodeNarc Report** in the Project Reports section.

The report goal executes `codenarc:verify` first. Configure analysis roots, rulesets, XML location, and thresholds on
the plugin's build configuration. A threshold failure can prevent normal report generation.

### Using HTML Report Generation as a Standalone Goal

The `codenarc:codenarc` report goal can also be used outside the reporting mechanism. Declare the plugin in your
`<build>` section:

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
                        <goal>codenarc</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

Direct invocation with `mvn codenarc:codenarc` normally writes the report below Maven's report output directory,
normally `target/reports/codenarc.html`. If `CodeNarc.xml` is missing or unreadable, or `skip` is true, HTML generation
is skipped. Setting `xmlOutput` to `false` prevents a new XML report from being written, but does not delete an existing
report, which the HTML goal may still read. Clean stale output when needed.

### Troubleshooting

* If sources are missing, check the selected roots, `includeMain`, `includeTests`, and the include/exclude patterns;
  see [source roots](examples/custom_source_roots.html) and [file selection](examples/including_excluding_files.html).
* If a ruleset fails to load, check the built-in name or the path and contents of the
  [custom ruleset file](examples/custom_rule_sets.html).
* If the build fails on violations, inspect the counts and adjust the matching priority thresholds.
* If HTML is missing, check `codenarc.skip`, XML output, and the XML output directory. With
  `ignoreExistingReport=false`, clean stale reports before reuse.
