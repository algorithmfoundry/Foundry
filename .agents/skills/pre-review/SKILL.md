---
name: pre-review
description: Checks a Cognitive Foundry branch against the project's rules before it is shown to the maintainer for review. Use it before presenting any change for review.
---

# Pre-review pass

Run this pass on the current branch before showing it to the maintainer for
review, comparing it with the base branch the maintainer names (`master` if
none is named). The goal is that the maintainer's review goes to design, not
to bugs or rules that are already written down. The rules are in
`Contributing.md`, the details in `StyleGuide.md`, and agent practice in
`AGENTS.md`; read the parts that the change touches.

Fix what you can. Then report what you checked, what you fixed, and anything
left for the maintainer to decide.

## 1. Scope
- `git log --oneline <base>..HEAD` and `git diff --stat <base>`: one concept
  per branch, no unrelated changes, no reformatting of code the change does
  not otherwise touch, and a reformat only in its own earlier commit.
- Work that is no longer needed has been removed: counters, buffers, helpers
  or branches left from an earlier version of the change.

## 2. Mechanical checks
- `git diff --check <base>`: no trailing whitespace or tabs.
- Apply the [80-column target](../../../StyleGuide.md#layout),
  including its exceptions.
- Imports: single-type, no wildcards, no unused ones.
- Code still compiles on Java 8 (the build uses `--release 8`): no `var`,
  streams, `Optional` or newer APIs.

## 3. The rules, against the diff
- Names say what happens: `create*` for new objects, nothing that sounds
  cached, verbs for actions, no repeating the parameter types, `getInternal*`
  only for real internals, `result` for the return variable.
- No boolean parameters that switch what a method does; no hidden tuning
  constants.
- Arguments checked with `ArgumentChecker` and the real argument name;
  constraints in the `@param` text, no `@throws` for argument checks; checks
  written so NaN fails.
- Control flow: `if` / `else if` from special to general, a comment on each
  branch, no `switch`, no `break`, `continue` only as a guard; values
  computed once and named, casts hoisted out of loops.
- Existing utilities used rather than hand-written loops or copies; a new
  utility only if general enough to reuse, and offered as an option.
- No avoidable allocations or copies, including ones hidden in a class's own
  methods.
- Sparse code stays sparse: no dense intermediates or full-length loops, no
  array with a slot for every row or column, scratch bounded by what the
  input stores, results storing no zeros, the stored-entries rule for
  products. `long` for counts that add up sizes.
- Style matches the file (current style for new code; the file's own style
  for a small edit to an older file).

## 4. Tests
- Full build from the top folder: `mvn -B -ntp verify` (never `install`).
  Report the totals, and compare with the base branch's.
- Each new test for a fix fails without the fix: stash the source change,
  run the test, restore it.
- Every path the code chooses between is tested, and so is state reused
  between paths, empty input, values that cancel, and for numeric code NaN,
  Infinity and stored zeros. Sparse tests check entry counts as well as
  values.
- Randomness seeded through a `Random` field and `setRandom`; results
  compared with the library's own equality.

## 5. Numeric and central code
- Run unusual shapes in a small heap (`-Xmx48m`): very long or wide, very
  tall, empty, fully stored, cancelling.
- For performance changes, measure before and after on the base branch and
  this one, at large and small sizes, and check that results for finite
  values are unchanged (bit for bit where the order of operations is the
  same).

## 6. Words
- Reread the Javadoc, code comments and test comments against the final
  code; they go stale as a change goes through rounds.
- `@since` on new public classes and methods.
- A `ChangeLog.txt` line under the right component for anything users would
  notice: one short line, like the older releases' entries, with no
  benchmarks or explanation. Those go in the commit message.

## 7. Commits
- Messages: a past-tense first line ending with a period, an explanation,
  "Fixes #N." on its own line if it fixes an issue, and the trailer
  `Assisted-by: AI coding`.
- Author email is the GitHub noreply address of the person you work for.
- Fixes from earlier review rounds are folded into the commits they fix.

## 8. Review packet
End with the packet `AGENTS.md` describes: what changed and why, how to see
the diff, tests run with counts and which new tests failed before the fix,
benchmarks before and after, judgement calls and doubts, and anything found
but left alone.
