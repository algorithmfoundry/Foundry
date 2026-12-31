# Notes for AI coding agents

This file is for AI coding agents working on the Cognitive Foundry.
People are welcome to read it too.
`Contributing.md` has the rules for everyone: contributions, design, style,
testing and documentation. `StyleGuide.md` has the details and examples.
Follow both, and start with the principles in `Contributing.md`: they are
how to decide when no rule fits. This file adds what an agent needs on top:
build details, the traps that have caught agents before, how to work with the
maintainer, and how to learn from review.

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
- `gov.sandia.cognition.testutil`, in CommonCore's tests: assertions and checks
  for any component's tests, described in section 7 of `StyleGuide.md`.
  LearningCore and TextCore can use CommonCore's test classes. To let another
  component, copy the `test-jar` dependency in their `pom.xml` and the
  `common-core.test.classes` lines in their `nbproject/project.properties`.
- `Components/<Name>/Build`: build output. Never commit it.
- `Tools/PackageAll`: builds one combined jar of everything.
- `Tools/Configuration`: settings for Checkstyle and the other Ant build tools.
- `Dependencies`, `ivy.xml`, `build.xml`, `nbproject`: the Ant and NetBeans
  build. `ivy.xml` lists its libraries; keep their versions the same as in
  `Dependencies/nblibraries.properties` and the `pom.xml` files. Settings all
  components share are in `Tools/Configuration/ant-common.xml`. NetBeans
  regenerates the files in `nbproject` when it upgrades a project. Commit that
  only as a deliberate upgrade of every project, in its own commit. Don't edit
  those files by hand, except for `project.properties` when a library changes.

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

There are two builds, Maven and Ant. Check changes with Maven, from the top
folder:

```bash
mvn -B verify                                    # build and test everything
mvn -B verify -DskipTests                        # build only
mvn -B verify -pl Components/LearningCore -am    # one component and what it needs
mvn -B verify -pl Components/LearningCore -am -Dtest=ProbabilityMassFunctionUtilTest -Dsurefire.failIfNoSpecifiedTests=false
```

The Ant build, which NetBeans uses, downloads its libraries when they are
missing or `ivy.xml` changes:

```bash
ant jar                                          # build everything
ant test                                         # test everything
(cd Components/LearningCore && ant test)         # test one component
ant -f build-tools.xml coverage                  # report test coverage
ant -f build-tools.xml checkstyle                # check style (Java 21 or later)
ant -f build-tools.xml pmd                       # find common mistakes
ant -f build-tools.xml cpd                       # find copied code
ant -f build-tools.xml spotbugs                  # find likely bugs (Java 11 or later)
```

The `build-tools.xml` targets also work in one component's folder. They put
their reports in its `Build/reports`. The top `Build/reports` has the coverage
and copied code reports for all of the components.

- Use `verify`, not `install`. `install` copies development snapshots into the
  local Maven repository, where other builds and checkouts can pick them up.
  With `-pl`, add `-am` so the components it needs are built from this
  checkout too.
- A full build and test run takes from half a minute to a few minutes,
  depending on the computer and what else is running. Adding `-T 3` builds
  components in parallel. Other agents may be building too, so run only one or
  two builds at once.
- On Java 9 and later, a profile compiles against the Java 8 API
  (`--release 8`). Don't remove it: newer Java APIs clash with some Foundry
  classes (for example `FiniteCapacityBuffer.addFirst` against Java 21's
  `List`).
- The build fails on compiler warnings (`-Werror`). Fix the cause rather than
  turning the check off.
- Only classes named `*Test` are tests. Classes named `*TestHarness` are shared
  test bases for interfaces (for example `MatrixTestHarness`); test classes
  extend them.
- Tests use both JUnit 3 (`extends TestCase`) and JUnit 4 (`@Test`). Match the
  style of the test class you're editing.
- Tests must be repeatable. Seed all randomness through the same API the
  algorithms use: a `protected Random random = new Random(1);` field in the
  test, passed to the code under test with `setRandom` (or its constructor),
  and checked with `assertSame(random, instance.getRandom())`. Algorithms take
  randomness through `Randomized` or a `Random` argument, never as a seed.
  Never use `Math.random()` or an unseeded `Random`.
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

- Before starting, fetch and check that the problem still exists on the
  latest `upstream/master` and isn't already fixed on another branch. Bug
  reports and local checkouts go stale quickly.
- Check that nobody else is already doing the work. Several agents often work
  at once, so look at `git worktree list`, the recently changed branches
  (`git branch --sort=-committerdate`) and any other sessions you can see. If
  something overlaps, say so before starting.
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
  calling it done. A change that only follows a Java platform update, such as
  naming UTF-8 explicitly, doesn't need a test that fails first.
- New public classes and methods need full Javadoc, including `@since` with
  the next release number (currently 4.1.0).

## Commit messages

- Follow step 7 of `Contributing.md` for the first line, the explanation and
  issue numbers. Keep the explanation short.
- Mention an issue number only when the change clearly fixes or implements
  that issue: GitHub closes the issue when the commit reaches `master`.
- AI-assisted commits and pull requests end with the trailer
  `Assisted-by: AI coding`.
- Use the GitHub noreply address of the person you are working for as the
  author email, not a private address.
- Add a line to the "Changes since last release" section of `ChangeLog.txt`
  for changes users would notice. Keep it to one short line, like the older
  releases' entries; benchmarks and explanations go in the commit message.
  It is for people using the library, so leave out changes to the build.

## Things that have caught agents before

- **`git stash` is shared by every worktree**, and the maintainer keeps work
  in it. Don't use it. To set a change aside, save it as a patch file outside
  the repository or make a temporary commit on your own branch.
- **Temporary folders get emptied.** macOS cleaned out two worktrees in
  `/private/tmp`, and one had 24 uncommitted files. Put worktrees beside the
  main checkout or where your tool keeps them, never in a temporary folder,
  and commit unfinished work on your own branch before you stop.
- **`ChangeLog.txt` conflicts on nearly every merge**, because branches add
  lines in the same place. Keep both sides, then compare the file with the
  new base: only your own lines should differ. A rebase has silently dropped
  other branches' lines.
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
- **A newer JDK doesn't catch every Java 8 compile error.** `--release 8` checks
  the API, but not Java 8's own compiler rules. `vector.transform(Math::abs)`
  built locally and broke `master` on Java 8, which finds it ambiguous because
  both `abs` and `transform` are overloaded. Pass a lambda there
  (`value -> Math.abs(value)`). GitHub lets a pull request merge while its
  checks are failing, so look at the Java 8 job and tell the maintainer if it
  fails.
- **Web fetch tools often can't read a paper's PDF**, especially a scan.
  Download it and read the pages as text or images. If you can't, say so rather
  than citing it from memory.
- **netlib-java** picks native or pure Java BLAS once, when it loads; nothing
  in the Foundry switches it at run time. It has no native libraries for Apple
  Silicon or 64-bit ARM Linux.

In the matrix code (`gov.sandia.cognition.math.matrix`):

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
  sparse path, and follow section 5.14 of `StyleGuide.md`. In tests,
  check entry counts, NaN and stored zeros, not just values.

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
- Give a `git diff` command that works now in every message that asks for a
  review, even if an earlier message had one: branches move, and the
  maintainer may be coming back days later. Give one for each branch that waits
  for review. Use three dots (`git diff upstream/master...<branch>`): with two,
  newer changes on `master` look as if the branch removed them. Compare a branch
  that builds on another with that branch. For a large change, add a second
  command for the library code alone.
- Explain in the packet any line that would make a reader stop, such as a
  method that returns a constant, a removed limit or an unusual `finally`. If
  the reason isn't clear from the code, put it in a comment there too.
- Write for someone who last saw the code ten years ago. Say what a class or
  algorithm is for before what is wrong with it, and show the problem with a
  small example: the input, what it gave, and what it should give. Do the same
  for each follow-up you suggest: say who would notice and what they would see,
  so that it can be chosen without asking what it means.
- When a decision is the maintainer's (a public API or behavior change, a new
  utility, anything hard to undo), give the options with a recommendation,
  smallest first, and ask. For each option show the few lines of code that
  would differ, what it costs, and what other well-known libraries do when
  that is relevant.
- End with where things stand: which branches wait for review, which are
  approved but not pushed, and what you would do next.
- Approved branches merge into a local `integration` branch for a full build.
  It is only for testing them together: never push it, and recreate it from
  `master` for each batch.
- Once the maintainer approves a branch, squash it, rebase it on the latest
  `upstream/master` and run the full build without being asked. Then ask one
  question that covers pushing it, opening the pull request and turning on
  any automatic fixing of the pull request.
- "Approve and send" answers that question in advance: do all of it without
  asking again. It covers only the branches named or just presented. Stop and
  ask if the build fails, or if the rebase changes more than `ChangeLog.txt`
  or needs a decision.
- Squash to a single commit unless there is a clear reason to keep some
  history, such as separate concepts or a reformatting commit; say what you
  kept and why. Squash only after review, because separate commits let the
  maintainer drop pieces. Never squash anything already upstream, and keep
  "Fixes #N." lines.
- Small, related branches go upstream together as a batch, grouped by theme,
  as `Contributing.md` describes; a large or risky branch goes on its own.
  This is a judgement call each time. To build a batch, merge only the chosen
  branches into a new branch from `master` and run the full build. Before
  pushing, show the maintainer the list of branches in it and get their
  confirmation.
- Once the maintainer says a branch is merged, finish the cleanup without
  being asked:
  1. Fetch, and check that its changes are in `upstream/master`.
  2. Remove the worktree, the local branch and the branch on the fork that
     you made for it. Check first that the worktree has nothing uncommitted
     and that neither branch has newer commits.
  3. Fast-forward the main checkout (`git merge --ff-only upstream/master`)
     if it is clean, on `master` and not in use by another agent.
  4. Say what is left from the original request, including follow-ups found
     along the way, or that nothing is.

  Ask before deleting anything else. Keep the maintainer's own older feature
  branches, locally and on the fork, even when newer ones replace them.
- When the maintainer relays notes from another reviewer or agent, evaluate
  them, measuring when it matters, and say which you would take and why,
  rather than applying them all.

## Learning from review

Each round of review should make the next one shorter. Feedback should move
from bugs and style toward design.

When turning a case into guidance, check that it isn't tied to the part of
the library it came from. Recent work shapes what comes to mind, so look for
an example from another part, and put advice that only fits one part in its
own section.

1. **Sort each piece of feedback**: a fix for this change only, a case of an
   existing principle, a new rule, or a correction to an existing rule.
2. **Prefer a principle to a rule.** Ask which principle in `Contributing.md`
   would have led to the right answer. If one would, sharpen its wording or
   use a better example rather than adding a rule. Add a rule only for what
   can't be worked out: a convention, a decision between reasonable options,
   or a fact about the project.
3. **Record a new rule with its scope.** Keep the maintainer's own words,
   the case it came from, and how far it applies. If you are generalizing
   beyond what was said, say so and confirm before recording it: a rule taken
   too far costs as much as one missed. ("No boolean flag parameters" was
   narrowed to booleans that switch what a method does.)
4. **Put it in one place.** Principles and rules for everyone go in
   `Contributing.md`, details and examples in `StyleGuide.md`, agent practice
   in this file, and checks that can be run in the pre-review skill. Propose
   the edit on its own small branch, reviewed like code. Link rather than copy.
   An agent with its own memory can record the rule there at once, until the
   edit lands.
5. **Look back after each upstream batch**: which feedback came up more than
   once, which rules were wrong or too broad, which rules a principle now
   covers, and which checks never catch anything. Propose the edits,
   removals included.
6. **Brief subagents with these files.** Point a subagent at this file,
   `Contributing.md`, `StyleGuide.md` and the pre-review skill rather than
   restating rules in its brief, so a fix to a rule reaches every agent.
