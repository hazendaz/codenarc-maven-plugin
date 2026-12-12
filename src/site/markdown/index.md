## CodeNarc Maven Plugin

The CodeNarc Maven Plugin runs [CodeNarc](https://codenarc.github.io/CodeNarc/) against Groovy sources in a Maven build.
It can write a CodeNarc XML report, enforce priority-based violation thresholds, and generate an HTML report for Maven
Site. The plugin supplies CodeNarc 4.0.0 and Groovy 6.0.1.

Java 17 or newer and Maven 3.9.0 or newer are required. See [Usage](usage.html) for installation and configuration.
The [FAQ](faq.html) covers common version and configuration questions.

### Goals overview

The plugin provides these goals:

* [codenarc:verify](usage.html#Goals) - analyzes Groovy sources, writes `target/CodeNarc.xml` by default, and
  optionally fails the build when priority violation limits are exceeded.
* [codenarc:codenarc](usage.html#Goals) - first executes `codenarc:verify`, then reads the XML report and generates
  the CodeNarc HTML report.
* [codenarc:help](usage.html#Goals) - displays goal and parameter help.

### Usage

Detailed instructions are on the [Usage](usage.html) page. The Examples section covers:

* [Custom Rule Sets](examples/custom_rule_sets.html)
* [Including/Excluding Files](examples/including_excluding_files.html)
* [Custom Source Roots](examples/custom_source_roots.html)
* [Separate Steps for Analysis and Failing the Build](examples/separate_steps_for_analysis_and_failing_the_build.html)

See the [historical sample generated report](sample/codenarc.html) or browse the
[project test fixtures](https://github.com/hazendaz/codenarc-maven-plugin/tree/master/src/test/resources/projects).
