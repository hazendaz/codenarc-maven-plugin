## Custom Rule Sets

By default, the plugin uses CodeNarc's
[Basic](https://codenarc.github.io/CodeNarc/codenarc-rules-basic.html),
[Exceptions](https://codenarc.github.io/CodeNarc/codenarc-rules-exceptions.html), and
[Imports](https://codenarc.github.io/CodeNarc/codenarc-rules-imports.html) rule sets.

Use `<defaultRuleSets>` to replace the defaults. Use `<additionalRuleSets>` to append custom ruleset files. The XML
element names are significant: the collection parameter is `defaultRuleSets`, not `defaultRulesets`.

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
        <defaultRuleSets>
            <defaultRuleSet>rulesets/formatting.xml</defaultRuleSet>
            <defaultRuleSet>rulesets/comments.xml</defaultRuleSet>
            <defaultRuleSet>rulesets/groovyism.xml</defaultRuleSet>
        </defaultRuleSets>
        <additionalRuleSets>
            <additionalRuleSet>${project.basedir}/config/custom-rules.xml</additionalRuleSet>
        </additionalRuleSets>
    </configuration>
</plugin>
```
This configuration replaces the three default rulesets with Formatting, Comments, and Groovyism, then appends
`config/custom-rules.xml`. Configuring `defaultRuleSets` replaces, rather than extends, the built-in defaults.
`additionalRuleSets` entries must be ruleset files and resolve to paths or files visible to the Maven build.

A detailed reference of the standard CodeNarc rule sets you can use can be found on the [CodeNarc website](https://codenarc.github.io/CodeNarc/codenarc-rule-index.html). It also shows [how to create a rule set](https://codenarc.github.io/CodeNarc/codenarc-creating-ruleset.html).
