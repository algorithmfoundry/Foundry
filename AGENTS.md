# Notes for AI coding agents

This file is for AI coding agents working on the Cognitive Foundry.
People are welcome to read it too.
`Contributing.md` has the rules for everyone: contributions, design, style,
testing and documentation. `StyleGuide.md` has the details and examples.
Follow both. This file adds what an agent needs on top: build details, the
traps that have caught agents before, how to work with the maintainer, and
how to learn from review.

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

- One concept per branch. A new utility that also replaces code elsewhere
  goes on its own branch.
- Branch names: `feature-<topic>` for additions, `fix-<topic>` for bug fixes.
- Start each branch from `master`, or from the approved branch it builds on
  when that hasn't reached `master` yet. Never start one from `integration`:
  the branch would carry every other branch merged there.
- Work happens on a fork and reaches the main repository only through pull
  requests. Never push to the main repository.
- When fixing a bug, write a test that fails first, then fix it. Run the whole
  component's tests, plus the components that use the changed code, before
  calling it done.
- New public classes and methods need full Javadoc, including `@since` with
  the next release number (currently 4.1.0).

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
  for changes users would notice. Keep it to one short line, like the older
  releases' entries; benchmarks and explanations go in the commit message.

## Things that have caught agents before

- **Two `SparseVector` classes.** `gov.sandia.cognition.math.matrix.mtj` has its
  own `SparseVector`, and MTJ has `no.uib.cipr.matrix.sparse.SparseVector`.
  Inside the `mtj` package, importing MTJ's class silently changes what
  existing code refers to. Use the fully qualified MTJ name instead.
- **Two matrix packages.** `math.matrix.mtj` (MTJ-based, the default) and
  `math.matrix.custom` are separate implementations of the same interfaces.
  A fix in one usually needs checking in the other, and the `custom` package
  is often the better model for sparse code.
- **MTJ's general methods are not sparse-aware.** Its `dot`, `add` and
  element lookups often walk every element, or insert sparse elements one at
  a time with an array shift. Read MTJ's source before relying on one in a
  sparse path, and follow the sparse rules in `Contributing.md`. In tests,
  check entry counts, NaN and stored zeros, not just values.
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

## Working with the maintainer

- The maintainer reviews each change locally with the agent, one branch at a
  time, before anything goes to GitHub. Don't push to any remote, and don't
  open pull requests or issues or comment on GitHub, unless the maintainer
  says so for that change.
- Commit locally on your own branch. When the maintainer or another agent is
  using the main checkout, work in a separate git worktree, and don't switch
  branches or edit files in a checkout someone else is using.
- Before showing a change, run the pre-review pass in
  `.agents/skills/pre-review/SKILL.md`, so review time goes to design rather
  than to bugs. It is an Agent Skill, which many coding agents load from
  `.agents/skills`; agents that don't can read and follow the file.
- Present each change as a review packet: what changed and why, how to see
  the diff, the tests run with their counts and which new tests failed before
  the fix, benchmarks before and after for performance work, judgement calls
  and doubts, and anything found but left alone.
- When a decision is the maintainer's (a public API or behavior change, a new
  utility, anything hard to undo), give the options with a recommendation,
  smallest first, and ask.
- Fold fixes from review into the commits they fix before the branch leaves
  the machine.
- Approved branches merge into a local `integration` branch for a full build.
  It is only for testing them together: never push it, and recreate it from
  `master` for each batch.
- Once a branch is approved, squash its review rounds and fixups into one
  commit per concept, keeping commits that are separate concepts. Squash
  only after review, because separate commits let the maintainer drop
  pieces. Never squash anything already upstream, and keep "Fixes #N." lines.
- Small, related branches go upstream together as a batch, grouped by theme,
  as `Contributing.md` describes; a large or risky branch goes on its own.
  This is a judgement call each time. To build a batch, merge only the chosen
  branches into a new branch from `master` and run the full build. Before
  pushing, show the maintainer the list of branches in it and get their
  confirmation.
- When the maintainer relays notes from another reviewer or agent, evaluate
  them, measuring when it matters, and say which you would take and why,
  rather than applying them all.

## Learning from review

Each round of review should make the next one shorter. Feedback should move
from bugs and style toward design.

1. **Sort each piece of feedback**: a fix for this change only, a general
   rule, or a correction to an existing rule.
2. **Record a general rule with its scope.** Keep the maintainer's own words,
   the case it came from, and how far it applies. If you are generalizing
   beyond what was said, say so and confirm before recording it: a rule taken
   too far costs as much as one missed. ("No boolean flag parameters" was
   narrowed to booleans that switch what a method does.)
3. **Put it in one place.** Rules for everyone go in `Contributing.md`,
   details and examples in `StyleGuide.md`, agent practice in this file, and
   checks that can be run in the pre-review skill. Propose the edit on its
   own small branch, reviewed like code. Link rather than copy. An agent with
   its own memory can record the rule there at once, until the edit lands.
4. **Look back after each upstream batch**: which feedback came up more than
   once, which rules were wrong or too broad, and which checks never catch
   anything. Propose the edits.
5. **Brief subagents with these files.** Point a subagent at this file,
   `Contributing.md`, `StyleGuide.md` and the pre-review skill rather than
   restating rules in its brief, so a fix to a rule reaches every agent.
