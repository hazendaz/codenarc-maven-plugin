## Including/Excluding Files

The default behavior of the plugin is to include all source files matching the pattern `**/*.groovy`. Also, test sources are excluded by default.

If you want to include test sources in the analysis, use:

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
                <includeTests>true</includeTests>
            </configuration>
        </plugin>
    </plugins>
</build>
```
Similarly, `<includeMain>false</includeMain>` can be used to disable the default compile source inclusion.

To include/exclude specific files, use the `<includes>`/`<excludes>` property with a collection of Ant-style patterns:

```xml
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
        <includes>
            <include>**/*Included.groovy</include>
        </includes>
        <excludes>
            <exclude>**/*NotReallyIncluded.groovy</exclude>
        </excludes>
    </configuration>
</plugin>
```
For the default source roots, this selects files ending with `Included.groovy`, except those ending with
`NotReallyIncluded.groovy`: excludes take precedence. With custom roots, global patterns are combined with
[file-set patterns](custom_source_roots.html).
