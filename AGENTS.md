# Development guide for agents

## Repository overview

This repository builds a single Maven plugin, `com.github.hazendaz.maven:codenarc-maven-plugin`. The plugin runs CodeNarc against Groovy source files, writes its XML analysis report, optionally enforces priority violation limits, and can render an HTML report through Maven Site.

### Layout

- `pom.xml`: plugin build, dependency versions, compiler/test configuration, coverage settings, and plugin descriptor generation.
- `src/main/java/io/github/crizzis/codenarc/`: Mojo entry points, source resolution, CodeNarc runner setup, XML parsing, and report rendering.
- `src/main/resources/`: plugin report messages.
- `src/test/java/`: unit and Maven integration tests, plus XML/report fixtures and test support.
- `src/test/resources/projects/`: miniature Maven projects used to exercise the goals end to end.
- `src/site/`: Maven Site pages, examples, FAQ, and report sample.
- `.github/workflows/`: CI, coverage reporting, static analysis, and publishing automation.
- `.mvn/`, `mvnw`, `mvnw.cmd`: Maven wrapper and repository-wide Maven settings.

## Key implementation areas

- `CodeNarcVerifyMojo`: `verify` goal, bound to Maven’s `verify` phase. It resolves configured source sets and rulesets, runs analysis, writes `CodeNarc.xml` by default, and enforces configured priority thresholds.
- `CodeNarcReportMojo`: `codenarc` report goal, bound to `site`; its `@Execute(goal = "verify")` declaration runs analysis before parsing the XML and rendering HTML.
- `AnalysisScopeConfig` and `FileSetResolver`: main/test selection, defaults, and merging of global include/exclude patterns into source file sets.
- `runner/CodeNarcRunnerFactory` and `FileSetSourceAnalyzer`: CodeNarc runner and XML report configuration, and adaptation of Maven file sets to CodeNarc analysis.
- `integration/GroovyCompilerPluginIntegration`: extension point for extracting Groovy compiler source roots. Verify concrete implementations and their registration before relying on an integration in a change.
- `parser/`: reads CodeNarc XML into the analysis model.
- `report/`: creates the Maven Site report and renders its summary and violation tables.

The plugin descriptor is generated from annotations; inspect `target/classes/META-INF/maven/plugin.xml` after a successful `process-classes` build when validating goals, parameters, defaults, or lifecycle metadata. Do not commit generated build output.

## Requirements and build commands

The plugin descriptor requires Java 17 and Maven 3.9.0. The POM compiles main and test code for Java 17 and uses CodeNarc 4.0.0 with Groovy 6.0.1. CI additionally runs Java 25 and checks Maven 3.9.16 and Maven 4.0.0-rc-7. Prefer the checked-in wrapper:

```sh
./mvnw test
./mvnw verify
./mvnw clean verify
```

On Windows, use `mvnw.cmd` with the same Maven goals. `test` runs unit tests; the Failsafe `integration-test` and `verify` goals run in the corresponding lifecycle phases, so use `verify` to include integration tests. `clean verify` is useful when validating behavior involving generated or previously existing reports.

For inspection and report-related verification:

```sh
./mvnw codenarc:help -Ddetail=true -Dgoal=verify
./mvnw site
```

The first command is intended for use in a Maven project where the plugin is available. The second builds this repository’s Maven Site; it is not a substitute for the unit and integration test suite.

## Testing and coverage

Unit tests use JUnit Jupiter and Mockito. Integration tests use fixture projects from `src/test/resources/projects/` and execute Maven in forked processes through the project test helpers. Follow the established `MavenProjectTest` pattern when adding goal-level tests, and assert both execution results and relevant generated files/content.

The POM sets `jacoco.minimum.coverage` to `0.84`. JaCoCo is configured to append execution data; Surefire and Failsafe JVM arguments include its agent, and Failsafe passes the agent into forked Maven test processes. Keep this data flow intact when changing test plugin configuration or JVM arguments. The Coveralls workflow runs `./mvnw install` and then invokes `jacoco:report` and Coveralls reporting. Do not weaken assertions, skip meaningful tests, remove coverage instrumentation, or lower coverage expectations to make a build pass.

## Implementation guidelines

- Read the affected Mojo, helper, tests, POM, and generated descriptor before changing behavior. Investigate existing failures from their first relevant error and reproduce narrowly before fixing them.
- Preserve existing behavior and compatibility for goal names, parameter names, `codenarc.*` user properties, defaults, lifecycle bindings, and report locations unless explicitly asked otherwise.
- Keep Maven `@Mojo`, `@Parameter`, and `@Execute` declarations consistent with implementation and tests. Maven plugin descriptor generation is part of the user-visible API.
- Reuse the current source-resolution, CodeNarc-runner, parser, and reporting abstractions rather than introducing parallel paths or unnecessary dependencies.
- Keep failures visible and meaningful; do not silently turn configuration or analysis errors into success.
- Keep changes scoped to the requested behavior. Do not opportunistically alter unrelated implementation, dependencies, POM configuration, tests, or docs.

## Cross-platform requirements

The main CI matrix runs on Windows, Linux, and macOS. Avoid platform-specific path separators, shell assumptions, file-case assumptions, and process behavior. Use `Path`/`File` APIs consistently with neighboring code and keep Maven integration fixtures portable. Run the wrapper commands appropriate to the local OS; platform behavior that cannot be exercised locally should not be described as verified.

## Documentation and releases

Keep the README’s Maven examples aligned with Mojo annotations, the generated descriptor, POM versions, and integration tests. Update only documentation directly affected by a behavior change; do not duplicate or broadly rewrite Maven Site content without a request. Reference actual paths, goals, parameters, and commands.

Release and publishing configuration is maintained in the POM and `.github/workflows/sonatype.yaml`; do not change release settings as a side effect of ordinary feature work. Never publish or make release changes unless explicitly requested. Do not commit or push unless explicitly requested.
