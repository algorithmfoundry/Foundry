# Notes for AI coding agents

This file is for AI coding agents (Claude, Codex, Copilot, Cursor and others)
working on the Cognitive Foundry. People are welcome to read it too.
`Contributing.md` has the full contribution, design, style, testing and
documentation guidelines; follow it. This file adds the practical details an
agent needs and the mistakes to avoid.

## The project

The Cognitive Foundry is a Java library for machine learning, statistics and
math, first developed at Sandia National Laboratories. It is in maintenance
mode: the goal is correctness, a working build on current Java, and careful
fixes, not large new features or rewrites.

- Main repository: https://github.com/algorithmfoundry/Foundry
- Website: https://cognitivefoundry.org
- Java packages are under `gov.sandia.cognition`.
- The code targets Java 8 and must keep building and running there.

## Layout

The project has its own layout. Keep it; don't convert it to the standard
Maven layout (`src/main/java` and so on).

- `Components/<Name>/Source`: the code of each component.
- `Components/<Name>/Test`: its tests, in the same packages as the code.
- `Components/<Name>/Build`: build output. Never commit it.
- `Tools/PackageAll`: builds one combined jar of everything.
- `Tools/Configuration`: old Checkstyle and PMD settings.
- `Dependencies`, `build.xml`, `nbproject`: the older Ant and NetBeans build.
  NetBeans regenerates the files in `nbproject` when it upgrades a project;
  don't commit those regenerated changes, and don't edit them by hand.

Components, in build order, and what each depends on:

| Component | Depends on |
|---|---|
| CommonCore | (MTJ, netlib-java, XStream) |
| CommonData | CommonCore |
| LearningCore | CommonCore, CommonData |
| TextCore | CommonData, LearningCore |
| GraphCore | CommonCore |
| FrameworkCore | CommonCore |
| FrameworkLearning | LearningCore, FrameworkCore |
| *Examples | the matching Core components; never published |

## Building and testing

Maven is the build. From the top folder:

```bash
mvn -B install                                   # build and test everything
mvn -B install -DskipTests                       # build only
mvn -B install -pl Components/LearningCore -am   # one component and what it needs
mvn -B install -pl Components/LearningCore -Dtest=ProbabilityMassFunctionUtilTest -Dsurefire.failIfNoSpecifiedTests=false
```

- A full build and test run takes about half a minute once dependencies are
  downloaded.
- On Java 9 and later, a profile compiles against the Java 8 API
  (`--release 8`). Don't remove it: newer Java APIs clash with some Foundry
  classes (for example `FiniteCapacityBuffer.addFirst` against Java 21's
  `List`).
- Only classes named `*Test` are tests. Classes named `*TestHarness` are shared
  test bases for interfaces (for example `MatrixTestHarness`); test classes
  extend them.
- Tests use both JUnit 3 (`extends TestCase`) and JUnit 4 (`@Test`). Match the
  style of the test class you're editing.
- Tests must be repeatable. Use a seeded `Random` (usually `new Random(1)`) and
  pass it to the code under test. Never use `Math.random()` or an unseeded
  `Random`.
- Tests use netlib-java's pure Java BLAS, so results don't depend on the
  machine. `-Dnetlib.blas=com.github.fommil.netlib.NativeSystemBLAS` tests
  native BLAS instead.
- On Java 9 and later the build runs tests with `--add-opens` for
  `java.base/java.util` and `java.base/java.lang`, which XStream needs on
  Java 17 and later to handle classes such as `TreeMap`. Don't add more
  packages to it to make a failing test pass without understanding why.
- GitHub Actions (`.github/workflows/build.yml`) builds and tests on Java 8,
  17, 21 and 25, and runs the matrix tests with native BLAS on Linux.

## Making changes

- One concept per branch and per pull request. Don't mix in reformatting or
  unrelated cleanups.
- Branch names: `feature-<topic>` for additions, `fix-<topic>` for bug fixes.
- Work happens on a fork and reaches the main repository only through pull
  requests. Never push to the main repository.
- When fixing a bug, write a test that fails first, then fix it. Run the whole
  component's tests, plus the components that use the changed code, before
  calling it done.
- Make the code look like the code around it. Most of the code base predates
  modern Java idioms; don't modernize code you aren't otherwise changing.
- Avoid adding dependencies.
- New public classes and methods need full Javadoc, including `@since` with
  the next release number (currently 4.1.0).
- File headers: existing files keep their headers, including the Sandia
  copyright notices. New files use the short header:

  ```java
  /*
   * File:            ExampleClass.java
   * Authors:         <Author Name>
   * Project:         Cognitive Foundry <Component Name>
   *
   * Copyright <Year> Cognitive Foundry. All rights reserved.
   */
  ```

## Commit messages

- The first line is a complete sentence in the past tense, ending with a
  period, for example "Fixed sparse matrix multiplication storing zeros." Then
  a blank line and a short explanation of what was wrong and why the change
  fixes it.
- Mention an issue number only when the change clearly fixes or implements
  that issue, as "Fixes #34." on its own line.
- AI-assisted commits and pull requests end with the trailer
  `Assisted-by: AI coding`. Don't add `Co-Authored-By` lines naming an AI tool
  or vendor.
- Use the GitHub noreply address of the person you are working for as the
  author email, not a private address.
- Add a line to the "Changes since last release" section of `ChangeLog.txt`
  for changes users would notice.

## Things that have caught agents before

- **Two `SparseVector` classes.** `gov.sandia.cognition.math.matrix.mtj` has its
  own `SparseVector`, and MTJ has `no.uib.cipr.matrix.sparse.SparseVector`.
  Inside the `mtj` package, importing MTJ's class silently changes what
  existing code refers to. Use the fully qualified MTJ name instead.
- **Two matrix packages.** `math.matrix.mtj` (MTJ-based, the default) and
  `math.matrix.custom` are separate implementations of the same interfaces.
  A fix in one usually needs checking in the other.
- **Sparse results.** Operations on sparse matrices and vectors should not
  store zero entries. Check entry counts in tests, not just values.
- **XStream.** It is only used in `gov.sandia.cognition.io` and
  `io.serialization`. Treat XML from outside as untrusted; XStream can run
  code while reading it. It only reads allowed classes: the Foundry's, MTJ's
  and standard Java types (`XStreamSerializationHandler.createDefaultXStream`).
  Don't widen that default, and never allow all types. Tests that read other
  classes should allow them on their own `XStream` object, before reading.
- **netlib-java** picks native or pure Java BLAS once, when it loads; nothing
  in the Foundry switches it at run time. It has no native libraries for Apple
  Silicon or 64-bit ARM Linux.

## Code style

`Contributing.md` lists the style rules: braces on their own line, `this.`
on member access, `final` parameters, one parameter per line, generic types
named with a `Type` suffix, full-sentence Javadoc and so on. A fuller style
guide is being written; when it lands it will be linked here.
