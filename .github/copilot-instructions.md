# Copilot instructions

## Project context

This repository builds `com.github.hazendaz.maven:codenarc-maven-plugin`, a Maven plugin that runs CodeNarc against Groovy sources. Its main goals are implemented by `CodeNarcVerifyMojo` and `CodeNarcReportMojo`; analysis setup, source selection, report parsing, and rendering are separated into `runner`, `integration`, `parser`, and `report` packages under `src/main/java/io/github/crizzis/codenarc`.

The POM sets Java source/release/test versions to 17, declares Maven 3.9.0 as the minimum, uses CodeNarc 4.0.0 and Groovy 6.0.1, and packages as a Maven plugin. The plugin descriptor under `META-INF/maven/plugin.xml` is generated from Mojo annotations and is the authoritative reference for exposed goals, lifecycle phases, requirements, and parameter defaults.

## Repository-specific working rules

- Inspect the relevant Mojo, helper classes, tests, and generated descriptor behavior before proposing or making a change.
- Keep changes focused. Avoid new dependencies and architectural changes unless explicitly requested.
- Preserve existing goal names, parameter names/user properties, defaults, output paths, and failure behavior for backward compatibility unless the task specifically changes them.
- Add or update focused unit and integration tests for behavioral changes. Never weaken tests or lower coverage thresholds to make a build pass.
- Do not infer integrations from the `GroovyCompilerPluginIntegration` interface alone. Inspect available implementations and registration before claiming compiler-plugin integration behavior.
- Keep file/path handling portable. Do not assume Unix separators, shell commands, or case-sensitive filesystems; CI runs on Windows, Linux, and macOS.
- Do not claim a build, test, or verification passed unless you ran that exact command successfully.

## Maven plugin implementation

- Implement Maven goals as Mojos using the existing Maven Plugin Annotations pattern. Check `@Mojo` phase and resolution requirements, `@Parameter` user-property names/default values, and `@Execute` interactions whenever editing goal behavior.
- A parameter or Mojo change affects the generated descriptor and user-facing plugin configuration. Keep XML element names, documented `codenarc.*` properties, and descriptor values consistent.
- `verify` analyzes sources and writes `CodeNarc.xml` by default. It applies priority thresholds after analysis; negative thresholds disable enforcement. `codenarc` is a Maven report that runs `verify` and renders existing XML; do not assume HTML is generated if analysis is skipped or XML output is disabled.
- Standard roots are `src/main/groovy` and `src/test/groovy`; test analysis is opt-in. Global include/exclude patterns are applied to configured Maven `FileSet`s. Review `FileSetResolver` before changing root or pattern behavior.
- The XML parser and report renderer are separate from CodeNarc execution. Prefer existing abstractions and test the boundary whose behavior changes.

## Tests and verification

Tests live under `src/test/java`; Maven project integration fixtures and sample reports are under `src/test/resources`. Unit tests use JUnit Jupiter, Mockito, and the repository’s test helpers. Integration tests in `CodeNarcGoalIT` and `VerifyGoalIT` launch Maven against fixture projects; keep those fixtures self-contained and use platform-neutral paths.

Useful commands from the repository root:

```sh
./mvnw test
./mvnw verify
./mvnw clean verify
./mvnw codenarc:help -Ddetail=true -Dgoal=verify
```

Use `mvnw.cmd` on Windows. The project configures Failsafe’s `integration-test` and `verify` goals, so `verify` runs the integration-test phase as well as unit tests. Do not assume `test` runs those Failsafe integration tests.

JaCoCo is configured with a minimum coverage property of `0.84`. The Failsafe JVM arguments include the JaCoCo agent and append execution data, so integration-test JVMs contribute coverage alongside unit tests. The Coveralls workflow runs `./mvnw install`, then generates the JaCoCo report with `jacoco:report`; preserve this coverage collection when changing test execution or JVM arguments.

CI checks the test command on Java 25 across Windows, Linux, and macOS, and has additional Maven 3.9.16 and Maven 4.0.0-rc-7 checks. For reproducible local verification, use the Maven wrapper and run the narrowest command that covers the change, then `verify` when integration behavior or generated plugin metadata is affected.

## Style and documentation

Follow neighboring Java style, license headers, naming, formatting, and established test patterns. Avoid unrelated formatting changes. For user-facing behavior changes, update the README and any directly affected configuration examples; keep goal names, defaults, property names, and output paths aligned with the actual Mojo annotations and generated descriptor. Avoid broad documentation rewrites when a focused correction is sufficient.
