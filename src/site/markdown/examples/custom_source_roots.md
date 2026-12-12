## Custom Source Roots

By default, CodeNarc Maven Plugin assumes `src/main/groovy` to be the compile sources root, and `src/test/groovy` to be the test sources root.
If you need to include additional sources in the analysis, or use a nonstandard project layout, you can use the `<sources>` and `<testSources>` properties:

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
        <sources>
            <fileSet>
                <directory>src/main/groovy</directory>
            </fileSet>
            <fileSet>
                <directory>src/main/additional</directory>
            </fileSet>
        </sources>
        <testSources>
            <fileSet>
                <directory>src/test-sources/groovy</directory>
                <excludes>
                    <exclude>**/*ExcludedTest.groovy</exclude>
                </excludes>
            </fileSet>
        </testSources>
        <includeTests>true</includeTests>
    </configuration>
</plugin>
```
Note that `<sources>` and `<testSources>` use Maven [`FileSet`](https://maven.apache.org/shared/file-management/fileset.html)
entries. The plugin uses the `<directory>`, `<includes>`, and `<excludes>` fields.

Global `<includes>` and `<excludes>` patterns are appended to every configured source `FileSet`. For example:

```xml
<configuration>
    <excludes>
        <exclude>**/*.gr</exclude>
    </excludes>
    <sources>
        <fileSet>
            <directory>src/main/additional</directory>
        </fileSet>
    </sources>
</configuration>
```

The excludes can instead be declared in the `FileSet` itself when the pattern applies only to that root:

```xml
<configuration>
    <sources>
        <fileSet>
            <directory>src/main/additional</directory>
            <excludes>
                <exclude>**/*.gr</exclude>
            </excludes>
        </fileSet>
    </sources>
</configuration>
```
Both approaches remove `.gr` files from the named root. If a global `<includes>` or `<excludes>` pattern and a
`FileSet` pattern are both present, the plugin combines both lists and removes duplicates. The default global include
pattern `**/*.groovy` remains active unless overridden: a narrower `FileSet` include alone will not restrict it.
