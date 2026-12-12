## Separate Steps for Analysis and Failing the Build

The typical use of the `codenarc:verify` goal is to perform CodeNarc analysis (producing a CodeNarc XML report) and fail the build if it does not meet the configured quality criteria. All of this happens within a single execution of the goal.

For certain customized build, though, it might make sense to perform the analysis in one build phase, and then act upon the result in another. An example scenario for such a build is when you need to *both* generate the HTML report *and* fail a build with substandard code quality
(if *codenarc:codenarc* is configured to fail the build under certain conditions - either as a standalone goal or as part of reporting - then a failing build will prevent the HTML report from being generated).

Use `<ignoreExistingReport>` to control report reuse. It defaults to `true`, so normal executions rerun CodeNarc instead
of parsing existing XML. Setting it to `false` makes an execution parse `${xmlOutputDirectory}/CodeNarc.xml` if that
file exists. If the file does not exist or cannot be read, behavior differs: a missing file causes analysis to run
normally, while an existing unreadable or malformed report is reported as an execution error.

For example, to perform CodeNarc analysis during the `process-resources` phase but not fail the build just yet, you can use the following configuration:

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
