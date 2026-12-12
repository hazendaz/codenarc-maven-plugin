## Separate Steps for Analysis and Failing the Build

The typical use of the `codenarc:verify` goal is to perform CodeNarc analysis (producing a CodeNarc XML report) and fail the build if it does not meet the configured quality criteria. All of this happens within a single execution of the goal.

In a customized build, analysis and enforcement can run in separate phases. A reporting goal invokes `verify` before
rendering HTML, so an enforced threshold failure can prevent report generation. Plan the report and enforcement
executions accordingly.

Use `<ignoreExistingReport>` to control report reuse. It defaults to `true`, so normal executions rerun CodeNarc instead
of parsing existing XML. Setting it to `false` makes an execution parse `CodeNarc.xml` in the configured
`xmlOutputDirectory` if the file exists. A missing file causes analysis to run normally; an existing unreadable or
malformed report is reported as an execution error.

For example, to perform analysis during `process-resources` without enforcing thresholds yet, use the following
configuration. It relies on the default disabled thresholds; do not set enforcing thresholds in plugin-wide configuration.

```xml
<build>
    <plugins>
        <plugin>
            <groupId>com.github.hazendaz.maven</groupId>
            <artifactId>codenarc-maven-plugin</artifactId>
            <version>1.0.0</version>
            <executions>
                <execution>
                    <id>perform-codenarc-analysis</id>
                    <phase>process-resources</phase>
                    <goals>
                        <goal>verify</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

You can then define another execution of the `codenarc:verify` goal to consume the report generated in the previous execution (and fail the build if the specified criteria are not met), in another lifecycle phase (e.g. `verify`)

```xml
<execution>
    <id>analyze-results</id>
    <phase>verify</phase>
    <goals>
        <goal>verify</goal>
    </goals>
    <configuration>
        <ignoreExistingReport>false</ignoreExistingReport>
        <maxPriority1Violations>2</maxPriority1Violations>
        <maxPriority2Violations>3</maxPriority2Violations>
        <maxPriority3Violations>1</maxPriority3Violations>
    </configuration>
</execution>
```

**Warning**: this is an advanced use case scenario. Please take special care when using the above approach and make sure you understand the implications it may have on your build.
In particular, run `clean` when stale XML must not be consumed by `codenarc:verify`.
