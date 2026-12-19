# Notes for AI coding agents

This file is for AI coding agents working on the Cognitive Foundry.
People are welcome to read it too.
`Contributing.md` has the full contribution, design, style, testing and
documentation guidelines; follow it. This file adds the practical details an
agent needs, the design rules that reviews keep asking for, and the mistakes
to avoid.

## The project

The Cognitive Foundry is a Java library for machine learning, statistics and
math, first developed at Sandia National Laboratories in 2006. It is a mature
project that has gone through a long dormant phase, but now is being fixed
up a bit to get it into good shape as an artifact: the goal is correctness,
a working build on current Java, and careful fixes, not large new features
or big rewrites.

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
mvn -B verify                                    # build and test everything
mvn -B verify -DskipTests                        # build only
mvn -B verify -pl Components/LearningCore -am    # one component and what it needs
mvn -B verify -pl Components/LearningCore -am -Dtest=ProbabilityMassFunctionUtilTest -Dsurefire.failIfNoSpecifiedTests=false
```

- Use `verify`, not `install`. `install` copies development snapshots into the
  local Maven repository, where other builds and checkouts can pick them up.
  With `-pl`, add `-am` so the components it needs are built from this
  checkout too.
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
- Tests must be repeatable. Seed all randomness through the same API the
  algorithms use: a `protected Random random = new Random(1);` field in the
  test, passed to the code under test with `setRandom` (or its constructor),
  and checked with `assertSame(random, instance.getRandom())`. Algorithms take
  randomness through `Randomized`, never as a seed. Never use `Math.random()`
  or an unseeded `Random`.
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

- One concept per branch. Don't mix in reformatting or unrelated cleanups; a
  reformat goes in its own commit before the real change, and a new utility
  that also replaces code elsewhere goes on its own branch.
- Branches that were each reviewed can go to the main repository together, in
  one pull request whose branch merges each of them separately. Merge that
  pull request with a merge commit, never a squash or rebase, so each branch
  stays visible in the history.
- Branch names: `feature-<topic>` for additions, `fix-<topic>` for bug fixes.
- Work happens on a fork and reaches the main repository only through pull
  requests. Never push to the main repository.
- When fixing a bug, write a test that fails first, then fix it. Run the whole
  component's tests, plus the components that use the changed code, before
  calling it done.
- Make the code look like the code around it. Most of the code base uses its
  own Java idioms; don't reformat code you aren't otherwise changing.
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
  that issue, as "Fixes #34." on its own line after the explanation, not in
  the first line. GitHub closes the issue when the commit reaches `master`.
- AI-assisted commits and pull requests end with the trailer
  `Assisted-by: AI coding`.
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
- **Sparse stays sparse.** In a sparse code path, don't make a dense
  intermediate or a dense result, don't loop over every index, and don't make
  an array with a slot for every row or column. Scratch memory is bounded by
  what the input stores. Results of sparse operations store no zero entries;
  check entry counts in tests, not just values. Products use a sparse side's
  stored entries, stored zeros included, and skip its unstored ones.
- **XStream.** It is only used in `gov.sandia.cognition.io` and
  `io.serialization`. XML reading is still only for trusted or controlled
  sources; XStream can run code while reading. By default it reads only the
  Foundry's classes, MTJ's and standard Java types, and refuses
  `java.lang.reflect.Constructor` and `Method`
  (`XStreamSerializationHandler.createDefaultXStream`). Don't widen that
  default, and never allow all types. To read other classes, make a dedicated
  `io.serialization.XStreamSerializationHandler` from your own `XStream`
  object (starting from `createDefaultXStream()`) and allow them on it before
  reading; a class refused once stays refused on that object. The shared
  default handler serves the static methods in `gov.sandia.cognition.io`;
  configure it only once, when the program starts. Fields that should never
  be written or read, like a reflective `Constructor`, are `transient`.
- **netlib-java** picks native or pure Java BLAS once, when it loads; nothing
  in the Foundry switches it at run time. It has no native libraries for Apple
  Silicon or 64-bit ARM Linux.

## Code style

`Contributing.md` lists the style rules: braces on their own line, `this.`
on member access, `final` parameters, one parameter per line, generic types
named with a `Type` suffix, full-sentence Javadoc and so on. For a small edit,
match the style of the file; for a large change, bring the whole file to the
current style, in its own commit first.

## Design rules from review

These come up again and again in reviews. Following them saves a round.

- **Small and readable.** Keep changes small. Reuse existing utilities
  (`ArrayUtil`, `CollectionUtil`, `ObjectUtil`, `MathUtil`, `VectorUtil` and
  so on) before writing a loop, check or copy by hand. Avoid allocations and
  copies, including ones hidden inside a class's own methods.
- **New utilities are welcome, but the bar is high.** Add one when it is
  general enough to be reused across the library, with tests, in the matching
  `*Util` class. Don't add one for a single special case.
- **Names say what happens and nothing more.** A method that returns a new
  object starts with `create` (`ArrayUtil.createRange`). Don't use names that
  suggest caching or hidden state unless they have it. Use verbs for
  actions, and don't repeat what the parameter types already say.
  `getInternal*` returns an object's own internals, uncopied, and nothing
  else. Name variables for what they mean (`learningRate`, not `eta`). A
  method's return variable is named `result`.
- **Booleans configure; they don't switch what a method does.** A boolean
  setting or option is fine. A boolean parameter that makes a method do
  substantially different work is not: write two methods, which can share a
  private helper.
- **No hidden tuning constants.** When a fix seems to need a tolerance,
  threshold or iteration cap, first look for a design that needs none. If one
  is really needed, make it a bean property with a `DEFAULT_*` constant, a
  getter and a validating setter. A factor from a cost model names its terms.
- **Argument checks** use `ArgumentChecker`, with the real argument name. State
  the constraint in the `@param` text ("Must be positive.") and don't add
  `@throws IllegalArgumentException` for it. Write checks as `!(x > 0.0)` so
  NaN fails.
- **Control flow.** Prefer `if` / `else if` chains, ordered from special cases
  to the general one, with a comment on each branch. Don't use `switch`, and
  avoid `break`; `continue` only as a guard at the top of a loop body.
  Compute a value once and name it with a `final` local, including casts.
- **Measure before choosing between designs**, across sizes, densities and
  adversarial shapes. Leave an unproven optimization as a `// COULD DO:`
  comment rather than code.
- **Tests cover every path** when code chooses between them, including state
  reused between paths, empty input and values that cancel. Compare with the
  library's own equality (`Vector.equals(other, epsilon)`, `MathUtil.equals`)
  rather than new assertion helpers. Keep test comments in step with the
  code.
