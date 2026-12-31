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
- `git log --oneline <base>..HEAD` and `git diff --stat <base>...HEAD` (three
  dots, so newer changes on the base don't show): one concept per branch, no
  unrelated changes, no reformatting of code the change does not otherwise
  touch, and a reformat only in its own earlier commit.
- Work that is no longer needed has been removed: counters, buffers, helpers
  or branches left from an earlier version of the change.

## 2. Mechanical checks
- `git diff --check <base>...HEAD`: no trailing whitespace or tabs.
- Apply the [80-column target](../../../StyleGuide.md#layout),
  including its exceptions.
- Imports: single-type, no wildcards, no unused ones.
- Code still compiles on Java 8 (the build uses `--release 8`): no `var`,
  streams, `Optional` or newer APIs, and no overloaded method reference passed
  to an overloaded method (see `AGENTS.md`).

## 3. The principles, against the diff
Answer each question in `Contributing.md`'s Principles for this change, by
looking rather than from memory. For each, this is what to do:
1. **Surprise:** read each new or changed signature without its body and say
   what you would expect it to do. Check its name, defaults, `@param`
   constraints and argument checks against that.
2. **Build on it:** for each parameter type, constant and `private` member,
   ask whether it could be more general, a property or open to subclasses.
   Where speed matters, check that there is both a flexible way in and a fast
   one, and that callers in loops use the fast one.
3. **Existing users:** find the callers of everything whose behavior changed,
   and check what each relies on. For a fix, compare everything the method
   returns or changes with the last release, not only the part that was wrong.
4. **One pass:** read the diff next to a similar class, and note where you had
   to stop or go back.
5. **One idea:** describe each new class, interface and method in one sentence.
   If that takes an "and", or it names several other classes, try splitting
   it. For an interface, ask whether each method is essential to the idea or
   could be built from the others.
6. **Smallest:** look for an existing utility for each new helper or loop, by
   searching the `*Util`, `Vector` and `Matrix` methods for what it does.
   Handwritten versions of `MathUtil.divideOrZero` and
   `ArrayUtil.gallopingSearch` both reached review.
   Then count the added lines of library code, without tests and comments. Try
   a smaller version of every large new piece, not only the largest, and
   report the sizes before and after. Look for:
   - a new method or special case that isn't needed once a condition, or
     something it calls, is corrected;
   - the same logic written twice, or a helper that only moves lines out of
     its one caller instead of naming a step of its own;
   - a setting or flag for something existing pieces can already be combined
     to do;
   - new public or protected methods that only buy a small speedup;
   - a fix for something no caller does, where a simpler guard or a note in
     the Javadoc would be enough.
7. **Layer:** for each special case or workaround, name what it works around,
   and say why the fix isn't there.
8. **Where else:** search all components for the same pattern. List what you
   found and what you did about each.
9. **Work:** follow what each loop calls, into the class's own methods and the
   libraries', looking for copies and repeated work. Say what the change adds
   to the common case, and time that case as well as the one you changed.
10. **Same answer:** change the order of the input and the implementation it
    runs on, and run it twice.
11. **Evidence:** run the feature or algorithm from the outside. If the change
    affects a formula, a gradient, a statistic, a sampler, an optimizer or an
    algorithm with a textbook definition, such as a clustering or a graph
    measure, don't wait to be asked for a double check:
    - Compare it with a separate calculation from the definition, or with a
      published example, on many random and difficult inputs.
    - Break the code on purpose in a few places, and see whether the tests
      notice.
    - Where the right behavior is a convention, say what well-known libraries
      do.

Then check the diff against the specific rules for what it touches: the
style, design and implementation lists in `Contributing.md`, and the matching
sections of `StyleGuide.md`. Match the file's own style for a small edit to
an older file.

## 4. Tests
- Full build from the top folder: `mvn -B -ntp verify` (never `install`).
  Report the totals, and compare with the base branch's.
- Each new test for a fix fails without the fix: save the source change as a
  patch file outside the repository, reverse it with `git apply -R`, run the
  test, then apply it again. Don't use `git stash`, which all worktrees share.
- Every path the code chooses between is tested, and so is state reused
  between paths, empty input, and for numeric code values that cancel, NaN,
  Infinity and very large and very small values.
- Randomness seeded through a `Random` field and `setRandom`; results
  compared with the library's own equality.

## 5. Numeric and central code
- For performance changes, measure before and after on the base branch and
  this one, at large and small sizes, and check that results for finite
  values are unchanged (bit for bit where the order of operations is the
  same).
- For vector and matrix code, check both matrix packages against section 5.14
  of `StyleGuide.md`. Run unusual shapes in a small heap (`-Xmx48m`): very
  long or wide, very tall, empty, fully stored, cancelling. Sparse tests cover
  stored zeros and check entry counts as well as values.

## 6. Words
- Reread the Javadoc, code comments and test comments against the final
  code; they go stale as a change goes through rounds.
- `@since` on new public classes and methods.
- A `ChangeLog.txt` line under the right component for anything users would
  notice: one short line, like the older releases' entries, with no
  benchmarks or explanation. Those go in the commit message. Build changes
  don't get a line.

## 7. Commits
- Messages: a past-tense first line ending with a period, an explanation,
  "Fixes #N." on its own line if it fixes an issue, and the trailer
  `Assisted-by: AI coding`.
- Author email is the GitHub noreply address of the person you work for.
- Fixes from earlier review rounds are folded into the commits they fix.

## 8. Review packet
End with the packet `AGENTS.md` describes: what changed and why, a current
command to see the diff, tests run with counts and which new tests failed
before the fix, benchmarks before and after, the sizes of the large new
pieces and the smaller versions tried, how the math was checked, judgement
calls and doubts, and anything found but left alone.
