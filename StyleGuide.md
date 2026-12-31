# Cognitive Foundry style guide

How Foundry code is written, so that changes match the existing house style
rather than generic Java defaults. `Contributing.md` has the short list
of rules; this file has the details, the reasons and examples. Where the two
seem to disagree, `Contributing.md` wins; please report the difference.

The formatter settings are in `Tools/Configuration/netbeans/style.properties`
and the Checkstyle rules in `Tools/Configuration/checkstyle/foundry-checks.xml`.
Classes that show the style well include `Perceptron`,
`FactorizationMachineStochasticGradient`, `FeatureHashing`, `ArgumentChecker`
and `AbstractAnytimeBatchLearner`.

Older files use an earlier style (see "Older styles" near the end). For a
small edit, match the style of the file you are in. For a large change to a
file, bring the whole file to the current style, in its own commit first.

## 1. Formatting

### Layout
- 4-space indent, no tabs, no trailing whitespace, newline at end of file.
- **80-column target.** When editing an existing method, match its line
  wrapping. If the method or file regularly uses longer lines, keep similar
  expressions on one line where that reads naturally. Look at the method
  first, then the rest of the file.
- Prefer keeping a generic type on one line,
  even if the line runs a little over 80 columns. If a declaration needs
  wrapping, try wrapping around the type before splitting its type arguments.
  `@PublicationReference` strings and TODO lines can also run over.
  Don't rewrap existing lines just for length.
- **Braces on their own line everywhere**: class, method and every control
  block put `{` on its own line. `else`, `catch`, `finally` and the `while`
  of a do/while go on a new line after `}`.
- Always use braces, even for one-line bodies.
- One blank line after the class's opening `{`, between members, and before
  the class's closing `}`.
- Continuation indent is 4 spaces (not 8).

### Class declarations
`extends` and `implements` each go on their own line, indented 4:

```java
public class Perceptron
    extends AbstractAnytimeSupervisedBatchLearner<Vectorizable, Boolean, LinearBinaryCategorizer>
    implements MeasurablePerformanceAlgorithm, VectorFactoryContainer
{
```

Utility classes and other root classes say `extends Object` explicitly
(`ArgumentChecker`, `VectorUtil`). Keep this in new code: it is a reminder
that nearly every class is meant to extend something, and to be extended
(see 5.1).

### Method declarations: parameters always wrapped
Every parameter goes on its own line after the `(`, indented 4, even when
there is only one. Parameters are `final`. Nothing else is on the opening
line.

```java
public void setLearningRate(
    final double learningRate)
{
    ArgumentChecker.assertIsPositive("learningRate", learningRate);
    this.learningRate = learningRate;
}
```

Methods with no parameters stay on one line: `public double getLearningRate()`.
Interface methods are wrapped the same way, without `final`, and are written
with an explicit `public`.

### Expressions and statements
- No spaces inside parentheses: `foo(a, b)`, `if (x)`.
- Binary operators lead continuation lines (the operator starts the new
  line): `+ 0.5 * this.getRegularizationPenalty();`
- Multi-clause conditions are column-aligned, with padding after `(`:

  ```java
  if (   (actual && prediction <= this.marginPositive)
      || (!actual && prediction >= -this.marginNegative))
  ```

- Short ternaries are fine, wrapped with `?` and `:` leading.
- Enhanced for loops wrap the `:` onto the next line when long.
- **Locals are `final` whenever they aren't reassigned**, including loop
  variables (`for (final VectorEntry entry : input)`).
- **Always qualify members with `this.`**: fields (`this.result`) and
  instance methods (`this.getData()`).
- Inside a class, read fields directly (`this.result`) in hot loops, and go
  through getters and setters elsewhere. Constructors always use setters
  (see section 4).

### Lambdas
Lambda parameters get the same wrapped, `final`, explicitly typed treatment:

```java
input.forEachEntry((
    final int index,
    final double value) ->
{
    sum.value += value * factors.get(factorIndex, index);
});
```

Allowed in new code: the diamond operator `<>`, lambdas and method
references. Not allowed: streams and `Optional`. The build targets
Java 8, and plain loops are the norm and usually faster on this code.

### Imports
Explicit single-type imports, no wildcards (tests may use
`import static org.junit.Assert.*;`). Foundry imports first, then `java.*`,
roughly alphabetical, as NetBeans orders them.

## 2. File headers and Javadoc

### File header
New files use the short header:

```java
/*
 * File:            FactorizationMachineStochasticGradient.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2013 Cognitive Foundry. All rights reserved.
 */
```

Older files have the Sandia header, which adds `Company: Sandia National
Laboratories` and the contract text. **Never edit or remove an existing
Sandia copyright header.** A blank line, then `package`.

The package stays `gov.sandia.cognition.*` and the Maven groupId
`gov.sandia.foundry`, also for code written after Sandia.

### Class Javadoc
- Every type, field, constructor and method has Javadoc, private ones
  included.
- The opening sentence says what it is: "Implements a ...".
- Explain the math when it helps, in plain text:
  "It is defined as: l(z, y) = 0.5 * (z - y)^2."
- Tags, aligned with spaces: `@param <Type>` for generics, then `@author`
  (one per author), `@since` (the version the class first appeared in), then
  `@see`.

  ```java
   * @author  Justin Basilico
   * @since   3.4.0
   * @see     FactorizationMachine
  ```

- `{@code}` is the usual inline code markup, and `{@link}` refers to types.

### Member Javadoc
The tag goes on one line and the description, indented, on the next:

```java
/**
 * Sets the learning rate. It governs the step size of the algorithm.
 *
 * @param   learningRate
 *      The learning rate. Must be positive.
 * @return
 *      ...
 */
```

Older code puts the description on the same line as the tag
(`@param  maxIterations The maximum number of iterations.`); match the file.

- **State constraints concisely in the `@param` text** ("Cannot be null.",
  "Must be positive.", "Cannot be negative.") and enforce them with
  `ArgumentChecker`. Don't add `@throws IllegalArgumentException` for
  argument checks; the `@param` text already says it.
- Constructors: "Creates a new {@link ClassName}." / "... with default
  parameters." / "... with the given parameters."
- A getter and setter share the same descriptive sentence ("Gets the X." /
  "Sets the X.").
- Overrides of interface methods usually carry only `@Override`, no Javadoc.
- Constants: `/** The default learning rate is {@value}. */`
- Fields: a one-line `/** ... */` comment each.
- Every package has a `package-info.java` with a short Javadoc, `@author`,
  `@since` and the `@gov.sandia.cognition.annotation.Documentation`
  annotation.

### Comments in code
- Line comments describe intent, not mechanics:
  `// Compute the step size for this example.`
- Say when there is nothing to do: `// else - The classification was
  correct, no need to update.`, `// Nothing to clean up.`
- **TODOs start in column 0**, so they stand out, and often carry a
  signature:

  ```java
  // TODO: Can we avoid creating the byte arrays?
  // -- jbasilico (2015-10-30)
  ```

- `// Note: ...` explains a design choice that isn't obvious, such as why
  fields are protected.
- `// COULD DO: ...` records an optimization or extension that hasn't been
  shown to be worth its code yet.

## 3. Naming

- **Descriptive names over math notation.** Name a variable for what it
  means, not for its symbol in the paper: `learningRate`, not `eta`;
  `regularization`, not `lambda`; `stepSize`, `lossDerivative`,
  `factorCount`, `dimensionality`. If the paper's symbol helps the reader,
  mention it in the Javadoc ("The learning rate (eta in the paper)."). Short
  names are fine for loop indices and small local math where the formula is
  right there (`x`, `y`, `d`), but not for fields, parameters or public API,
  except for letters that readers already know, such as `k` for how many to
  pick and `n` for how many there are (`KDTree.findNearest(key, k, metric)`).
- **Generic type parameters are full words ending in `Type`**: `InputType`,
  `OutputType`, `DataType`, `ResultType`, `KeyType`. Not `T` or `E`.
- The qualifier goes after the noun for related fields: `marginPositive` /
  `marginNegative`, `DEFAULT_MARGIN_POSITIVE`.
- Class name prefixes and suffixes form a vocabulary:

  | Pattern | Meaning |
  |---|---|
  | `Foo` (interface) | The concept. |
  | `AbstractFoo` | A partial implementation with shared plumbing. |
  | `DefaultFoo` | The standard implementation of interface `Foo`, e.g. `DefaultInputOutputPair`. |
  | `FooUtil` | Static helpers: `VectorUtil`, `DatasetUtil`, `ArgumentChecker`. `extends Object`, and no `private` constructor (on purpose; keep it). |
  | `FooFactory` | Creates `Foo`s; has `getDefault()` and sometimes `getDenseDefault()` / `getSparseDefault()`. |
  | `FooContainer` | An object that holds and exposes a `Foo` (`VectorFactoryContainer`). |
  | `FooLearner` | A learning algorithm whose result is a `Foo`. |
  | `...Function`, `...Evaluator`, `...Handler` | Functional objects. |
  | `FooTest`, `FooTestHarness` | A unit test; an abstract reusable test base. |

- Names often spell out the algorithm in full
  (`OnlinePassiveAggressivePerceptron`,
  `FactorizationMachineStochasticGradient`). Longer and clear beats
  acronyms.
- Constants: `DEFAULT_<PROPERTY>` for every configurable parameter that has a
  default.
- **Method names tell the caller what to expect.** Read the name where it is
  called, without the Javadoc, and ask what someone would think it does. Look
  at what similar methods in the library and the JDK are called. These are
  hints from past reviews, not required prefixes:
  - `create` says that the result is new. It helps when a caller could wonder:
    `ArrayUtil.range` might have been reusing an array, so it became
    `createRange`. When another word says more, use that.
  - `clone` says that the result is a copy of `this`, perhaps in another form
    (`cloneDense`; `toDense` might not copy).
  - `find` suits a search or a selection, and returns what it found, even when
    that is a new list (`KDTree.findNearest`, `CollectionUtil.findFirstK`).
  - Watch for words that promise something else. `storedDotProduct` read as if
    the result were cached, so it became `intersectionDotProduct`.
  - A name covers everything the method does. `normalizeSample` also drew a new
    sample when the first one failed, so that part became its own method,
    `sampleInLogSpace`.
  - `is` suits a yes or no question (`isZero`, `MathUtil.isAllFinite`).
  - Leave out what the call already shows, such as the parameter types:
    `timesInto(..., DenseMatrix ...)` rather than `timesDenseInto`.
- **`getInternal*` returns the object's own internals, uncopied**, like
  `getInternalMatrix()`. An accessor that builds something new, even an array
  of shared parts, is not `getInternal*` API: keep it `protected` and say in
  its Javadoc what is new and what is shared.
- **A method's return variable is named `result`.**
- **A method that works like a binary operator names its argument `other`**
  (`plus`, `dotProduct`, `euclideanDistanceSquared`).

## 4. Class anatomy (the usual order)

1. `public static final` constants, mostly `DEFAULT_*`, each with
   `{@value}`.
2. Fields, each with a one-line Javadoc. Configuration fields first, then
   working state. Per-run scratch state is `transient`. **New classes make
   fields `protected` by default**, so subclasses can extend the
   implementation (5.1); use `private` for state guarded by invariants or for
   internal bookkeeping. Older classes that use `private` are fine as they
   are.
3. Constructors as a **telescoping chain**: the no-argument constructor
   calls the next with `DEFAULT_*` values, down to one full constructor that
   calls `super(...)` and then **the setters**. It never assigns fields
   directly, so validation lives in one place:

   ```java
   public Perceptron()
   {
       this(DEFAULT_MAX_ITERATIONS);
   }
   ...
   public Perceptron(final int maxIterations, ..., final VectorFactory<?> vectorFactory)
   {
       super(maxIterations);

       this.setMarginPositive(marginPositive);
       this.setMarginNegative(marginNegative);
       this.setVectorFactory(vectorFactory);
   }
   ```

   Every class with parameters has a public no-argument constructor, as a
   bean must. Cloneable data classes also have a copy constructor that takes
   their own type, even when a more general constructor would accept it.
4. The `clone()` override, if needed.
5. The core behavior (`evaluate`, `learn`, or the `initializeAlgorithm` /
   `step` / `cleanupAlgorithm` trio).
6. Other public methods, then helpers.
7. Getters and setters at the bottom, in field order, each pair together.

## 5. Design principles

### 5.1 Classes are open implementations
The Foundry deliberately leans on inheritance. Classes are written as open
implementations that others extend: `protected` fields, `protected` helper
methods, template methods (`initializeAlgorithm` / `step` /
`cleanupAlgorithm`), and almost every class extends some `Abstract*` base.
When adding code, look for the base class to extend, and leave useful
extension points rather than making classes `final` or hiding everything
behind private members.

The tradeoff: `protected` members are API for outside subclasses, and direct
field writes skip setter validation. So use `private` where it clearly
matters: state whose invariants a setter enforces and that subclasses have no
reason to write, or internal bookkeeping whose representation may change.
Otherwise default to `protected`.

### 5.2 Interfaces first, with a deep vocabulary of small types
The library is built from many small, composable interfaces (`Evaluator`,
`BatchLearner`, `IncrementalLearner`, `Vectorizable`, `Distribution`,
`Weighted`, `Named`, `Randomized`, ...), with `Abstract*` bases supplying
plumbing and `Default*` classes as the plain implementations. Capabilities
are mixed in as extra interfaces rather than through deep concrete
hierarchies. When adding a feature, first ask which existing interface it is
an instance of, and implement that.

Each type should be close to atomic: defined once by its essentials, so that
nobody needs to come back and change it later. This matters most for
interfaces, since every method on one is something each implementation has to
provide.
- Put only what defines the idea in the interface. What can be built from
  that goes in a `default` method, an `Abstract*` base or a utility.
- A second idea gets its own type, and a class that needs both combines them.
- Keep types from having to know about each other. One design for
  standardizing inputs put a flag in three regression learners. Instead,
  `VectorStandardizer` works in front of any learner, and the learned
  functions have an `unstandardize` method, so no learner knows about it.

This is a goal rather than a strict rule: some ideas need several methods, and
splitting a type that is only ever used whole makes it harder to follow.

A `default` method on an interface is fine for an easy helper, or to add a
method without breaking classes that already implement the interface. Be
careful when implementations are meant to differ: one that forgets to override
the default silently gets the general behavior (see 5.14).

Interfaces have refinements with primitive fast paths, such as
`ScalarFunction.evaluateAsDouble` next to the boxed `evaluate`. Hot paths
call the primitive version.

### 5.3 Algorithms are JavaBeans; data comes in through `learn`
All parameters and configuration are set on the learner object as bean
properties, then the data is passed to `learn(data)`, which returns the
result. So:
- No data in constructors, and no static `train(...)` entry points.
- Every tunable is a property with a getter, a setter and a `DEFAULT_*`
  constant.
- The learner holds the latest result (`getResult()`), so it can be
  inspected during a run and after.
- An example's weight generally means the same as repeating the example: a
  weight of 3 gives the same answer as three copies, and fractional weights
  fill in between. This makes a good test.

### 5.4 The anytime, iterative algorithm lifecycle
Most learners extend `AbstractAnytimeBatchLearner` (or its supervised
version). `learn()` is a template method: `initializeAlgorithm()` (which
returns `false` for invalid or empty data, and then `learn` returns `null`),
then repeated `step()` (which returns `true` to keep going) up to
`maxIterations`, with listener events around each step, then
`cleanupAlgorithm()` to drop scratch state. Algorithms can be stopped from
outside and are "anytime": `getResult()` is valid after any step. Extend this
rather than writing your own loop. Many also implement
`MeasurablePerformanceAlgorithm.getPerformance()`, which returns a
`NamedValue` (`DefaultNamedValue.create("objective", ...)`).

### 5.5 Everything is `CloneableSerializable`
Nearly every object extends `AbstractCloneableSerializable`. `clone()` is a
"smart copy": start from `super.clone()` (shallow), then deep-copy what must
be independent and reset per-run state (`clone.result = null;`). Override
`clone()` with a covariant return type. Any new class with mutable reference
fields or run state should override it. This is what lets learners be used as
prototypes in ensembles, cross-validation and factories.

A clone doesn't share state that either object changes. It copies its `Random`
(`ObjectUtil.deepCopy`), so that the results of one don't depend on how the
other is used, and any helper that keeps state while it runs, such as a line
minimizer. For the same reason, don't keep such a helper in a `static` field.

Don't add `serialVersionUID`. Objects are saved as XML through XStream, and
were never meant for long-term storage.

### 5.6 Validate with `ArgumentChecker` and fail fast
Check preconditions with `ArgumentChecker.assertIsPositive`,
`assertIsNonNegative`, `assertIsNotNull`, `assertIsInRangeInclusive` and so
on, passing the argument name. They throw `IllegalArgumentException` with a
consistent message ("learningRate must be positive (was -1.0)."). Write
checks as `!(value > 0.0)` so NaN fails. Use these rather than hand-written
checks or Java `assert`.
- Check for a null argument with `assertIsNotNull`. Don't throw
  `NullPointerException` by hand: it should come from Java itself, unless there
  is a really good reason. `DynamicArrayMap` has one, because `java.util.Map`
  documents that exception for null keys.
- When one vector or matrix argument has the wrong size, use an
  `ArgumentChecker` check, which says which argument is wrong. When two
  vectors or matrices don't match each other, throw
  `DimensionalityMismatchException`, as `assertSameDimensionality` does.
- The name passed to `ArgumentChecker` is the real argument or field name
  (`"proportionSum"`), not a description (`"sum of weights"`).
- A private assertion helper takes the argument name first, like
  `ArgumentChecker`, and its name says exactly what it checks
  (`assertCumulativeTotalIsPositive`, not `assertPositiveTotal`, which sounds
  like it adds things up).

### 5.7 No hidden tuning constants
When a fix seems to need a tolerance, threshold or iteration cap, first look
for a design that needs none (for example, stopping a search when the
criterion no longer strictly improves). If one is really needed, make it a
configurable bean property with a `DEFAULT_*` constant, a getter and a
validating setter, never a `private static final`. A factor that comes from a
cost model is not a tuning constant: name its terms (`sortCost + lookupCost`)
so it reads as the model.

### 5.8 Missing values: null and null-safe helpers, not `Optional`
- Return `null` and say so in the Javadoc ("... or null if there is none").
  Methods may be named `...OrNull` (`VectorUtil.nextNonZeroOrNull`).
- Return a sentinel where the type is primitive and the meaning is clear
  (`VectorUtil.safeGetDimensionality` returns -1 for a null vector).
- Use the null-tolerant helpers named `...Safe` / `safe...`:
  `ObjectUtil.equalsSafe`, `hashCodeSafe`, `cloneSafe`, and
  `CollectionUtil.isEmpty` / `size`, which accept null.
- Learners return `null` from `learn` when `initializeAlgorithm` rejects the
  data.

Don't add `Optional` returns to the public API.

### 5.9 Pluggable strategy objects with sensible defaults
Behavior is configured by injecting small strategy objects: `VectorFactory`,
`Random`, kernels, loss functions, divergence functions, hash functions,
activation functions, sub-learners. Each has a default
(`VectorFactory.getDefault()`, `SquaredErrorLoss.getInstance()`). Stateless
strategies offer a shared `getInstance()` but still have a public
constructor. Classes that hold one implement the matching `*Container`
interface.
- **Randomness is always injectable**, through a constructor parameter and
  `Randomized` (`getRandom` / `setRandom`), so results can be reproduced.
  A method can also take the `Random` as an argument. Never use
  `Math.random()`, and never take a seed in place of a `Random`. Avoid
  creating a `Random` with a fixed seed inside the code: first look for a
  design that needs no randomness or can be given a `Random`. It is a last
  resort for randomness that only affects speed and never the result, with a
  comment saying why.
- **Vectors are created through a `VectorFactory`**, never with
  `new DenseVector`, so dense, sparse, MTJ and custom implementations can be
  swapped.

### 5.10 Performance-conscious numerics
- In-place operations are the norm in loops: `plusEquals`,
  `scaledPlusEquals`, `increment` and `decrement` rather than `plus`, which
  allocates.
- Per-run caches are `transient` and set to null in `cleanupAlgorithm`.
- Small mutable holders (`MutableDouble`) accumulate inside lambdas without
  boxing.
- Numerically stable helpers are in `LogMath` and `MathUtil` (including
  `softmax`, `logSumExp` and NaN-safe equality); use them rather than naive
  formulas. Multiplying or exponentiating many small probabilities underflows
  to zero, so work with their logs.
- Scratch memory is bounded by the size of the input, never by output
  produced so far or anything else that depends on processing order. Choosing
  an algorithm per item is fine when the choice passes both a time test and
  that memory test.
- **Measure before choosing between designs**, across small, large and
  unusual inputs. Leave an unproven optimization as a `// COULD DO:` comment
  rather than code.
- Use `long` for counts that add up sizes and can pass `Integer.MAX_VALUE`.

### 5.11 Distributions as families of nested classes
Statistical distributions follow an interface lattice (`Distribution` ->
`ComputableDistribution` -> `ClosedFormDistribution` ->
`UnivariateDistribution` ...). A distribution class nests its companions as
`public static class` members: `PDF`, `CDF`, `MaximumLikelihoodEstimator`,
`WeightedMaximumLikelihoodEstimator`, `SufficientStatistic`,
`IncrementalEstimator` (see `UnivariateGaussian`). New distributions follow
that shape and plug into the matching `*TestHarness`.

### 5.12 Scholarly provenance in annotations
Algorithms cite their sources with `@PublicationReference` /
`@PublicationReferences` (author, title, year, `PublicationType`,
publication, url, and `notes` such as "Algorithm 1"). New algorithm
implementations include one. Read the source before citing it: the first
reference should describe the method that the code implements, and `notes` says
what each one covers, such as the equation used or a proof. Say in the Javadoc
where the code differs from it. Related: `@ModelingApproximation`,
`@SoftwareReference`, `@Documentation`.

### 5.13 Conservative API evolution
The library is a long-lived public API. Changes are additive: new overloads,
new interfaces, new default constants. Existing public signatures and
behavior are kept, and fixes go in with tests. Deprecate rather than remove.

In a minor release such as 4.1, a bug fix can change results, and a small
change that users can easily pick up is fine, such as a new interface method
for outside implementations to add. The ChangeLog says what they need to do.
Big refactoring waits for a major release.

The ChangeLog records each change by component (General, Common, Learning,
Text, Graph).

### 5.14 Vectors and matrices
- Sparse vectors are first-class: visit nonzeros with `forEachEntry`
  callbacks or `VectorEntry` iteration rather than index loops over every
  element.
- **Sparse stays sparse:**
  - No dense intermediate in a sparse code path, and no dense result when
    both inputs are sparse.
  - No array with a slot for every row or column of a matrix in a vector
    path; get each row or column as the loop needs it.
  - Scratch memory is bounded by what the input stores, not by its
    dimensions.
- **The stored-entries rule:** products use a sparse side's stored entries,
  stored zeros included, and never its unstored entries; a dense side stores
  every element; results store only nonzeros. So a stored zero times NaN
  gives NaN, but an unstored entry gives no term, whichever way the vectors
  and matrices are stored. Dense times dense goes to BLAS and is the
  exception. For NaN and infinity this is a preference: follow it where that
  costs nothing, but don't add code or time only to enforce it. Matrix
  `dotTimes` doesn't always follow it.
- **Keep the two matrix packages parallel.** Put an operation in each
  package's abstract base classes rather than in a `default` method on
  `Vector` or `Matrix`: a package that didn't override the default could
  switch to the other package's types without anyone noticing.
- **The two packages aren't meant to be mixed.** An operation on one matrix from
  each has to give the right values, but the general methods in the abstract
  classes are enough for that. Don't add special cases to make it fast.
- Measure across densities and shapes, including very wide, very tall, empty
  and cancelling ones, in a small heap.
- Vector times matrix is more common in the Foundry than matrix times
  matrix; make its paths fast first.

## 6. How the code is written

The goals: code that is easy to read first, tight computationally where
possible, broken into small pieces, with utility classes so code isn't
repeated, and the principle of least constraint for interfaces and generics.

### Least constraint in, most useful out
- **Accept the most general type that works**: `Iterable` or `Collection`
  rather than `List`; `Vectorizable` rather than `Vector`; `? extends` for
  inputs and `? super` for consumers. A typical signature:
  `Evaluator<? super InputType, ? extends OutputType>`.
- **Return a useful, specific type** when the method creates it
  (`ArrayList`, `LinkedList`), and interface types (`Set`, `Iterable`,
  `List`) for views of internal state.
- **Consider the caller's declaration.** When a utility creates a collection,
  prefer the element interface that captures what the method guarantees.
  For example, an `ArrayList<WeightedTargetEstimatePair<T, E>>` can be
  assigned directly to a `List<WeightedTargetEstimatePair<T, E>>`. Using
  `DefaultWeightedTargetEstimatePair` as the element type prevents that
  assignment. A factory for a specific implementation can return that
  concrete element type.
- **General entry point, specific fast path inside.** Accept the general
  type, then check `instanceof` for a cheaper route:
  `CollectionUtil.size(Iterable)` uses `Collection.size()` when it can, and
  `asArrayList` returns the same object if it is already an `ArrayList`
  (aliasing, so callers must not change it). Pair this with overloads for
  common specific types (`getFirst(List)` next to `getFirst(Iterable)`).

### Small pieces that delegate
- Methods are short. Long methods are the exception, and are usually the
  core numeric loop of an algorithm.
- **Overload ladders that funnel into one implementation**: telescoping
  constructors, and utility overloads that compute a missing input and
  delegate to the version that takes it. For example
  `sampleIndexFromProportions(random, proportions)` sums the array, then
  calls `sampleIndexFromProportions(random, proportions, proportionSum)`. The
  version with the precomputed value is public, so callers that already have
  the sum skip the extra pass. Write new utilities the same way.
- Parallel overloads for `double[]` and `Vector` (and `int` / `long` /
  `double` in `ArgumentChecker`) rather than one boxed or generic version.
- **Booleans configure; they don't switch what a method does.** A boolean
  setting or option is fine. A boolean parameter that makes a method do
  substantially different work is not: write two methods, which can chain or
  share a private helper.
- **Put a general helper in the class it is about**: static helpers that
  only work on MTJ sparse vectors live in the Foundry's `mtj.SparseVector`,
  not in the matrix classes that call them.

### Utilities before repetition
- Anything needed twice goes into a `*Util` class. The most used are
  `ObjectUtil` (mostly `cloneSafe` / `cloneSmart` in `clone()` methods),
  `ArgumentChecker`, `CollectionUtil`, `DatasetUtil`,
  `UnivariateStatisticsUtil` and `MathUtil`.
- Before writing a loop, null check, clone or statistic by hand, look for the
  existing utility.
- New utilities are welcome, but the bar is high: add one, with tests, when
  it is general enough to reuse across the library, not for a single special
  case. When unsure, propose it with options first.
- A new utility that also replaces code in many other places goes on its own
  branch, so the main change stays reviewable.

### Readable first, then tight
- **Comment the intent of each step**, including branches that do nothing.
  Comments say why, not what.
- **Explicit `if` / `else` with a comment on each branch**, even when a
  branch returns. Guard-style early returns are used too, mainly at the top
  for invalid input.
- **`final` locals as named intermediate results**: `rawOutput`,
  `prediction`, `lossDerivative`, `stepSize` each get a name, so the math
  reads like the paper's equations.
- **Choose the algorithm by case for speed**: for example, one sample does a
  single linear scan, while many samples build cumulative proportions once
  and binary search. Compute things once outside loops, reuse holders
  (`MutableDouble`) inside lambdas, and visit only nonzeros.
- **Numerical robustness built in quietly**: the sampling loops stop at
  `lastIndex` and return it, so round-off can't run off the end; checks
  written as `!(value > 0.0)` reject NaN; `LogMath` gives stable log sums.

### Control flow that's easy to follow
- **Avoid `break`**, and never use labeled `break` or `continue`. Loops end
  through their condition, a flag (`keepGoing`), or a `return` from a small
  method. Restructure the loop condition, or pull the loop into a method that
  returns.
- **Avoid `do` / `while`** unless the body really has to run once before the
  check; a plain `while` is easier to follow.
- **`continue` only as a guard at the top of a loop body** to skip an item
  (`if (example == null) { continue; }`), not in the middle of the logic.
- **Branches go from special to general**: null or invalid input first, then
  cheaper specific cases, then the general fallback (see
  `CollectionUtil.size` and `asArrayList`). Write every multi-way choice as
  an `if` / `else if` chain in that order, with a comment on each branch.
- **Don't use `switch`**, with its fall-through and `break`s, including
  Java 17's switch expressions. Use an `if` / `else if` chain ending in an
  `else` that handles or rejects the remaining case.
- **Document implicit else branches**: `// else - The classification was
  correct, no need to update.`
- **Ternaries keep locals `final`** for short single-assignment choices, such
  as `final double prediction = activation == null ? raw : activation.evaluate(raw);`.
  Longer choices use a `final` declared before an `if` / `else` that assigns
  it once.
- **Shallow nesting**: deep logic moves into helper methods.
- **Compute once, name it**: a value used twice, or one that appears in a
  formula, gets its own `final` local, and values that don't change in a
  loop are computed before it. That includes casts and `instanceof` checks of
  the same object. (`array.length` in a loop condition is fine; the JIT
  handles it.)

## 7. Tests

- The test tree mirrors the source: `Components/<Module>/Test/...` matches
  `Source/...`, with a `FooTest` for each `Foo`. Only `*Test` classes run.
- Older tests use JUnit 3 (`extends TestCase` and a `(String testName)`
  constructor); newer ones use JUnit 4 (`@Test`,
  `import static org.junit.Assert.*`). New test classes use JUnit 4; match
  the style of an existing test class you add to.
- The usual methods, in order: `testConstants` (asserts each `DEFAULT_*`),
  `testConstructors` (each constructor's resulting properties, using
  `assertSame` for injected objects), `testClone`, then one test per behavior
  method, then `testGet/Set<Property>`, including that bad values throw
  `IllegalArgumentException`.
- Abstract `*TestHarness` classes hold shared contract tests for an
  interface (`ClosedFormUnivariateDistributionTestHarness`,
  `RingTestHarness`); concrete tests extend them.
- Expected values are often computed in the test by an independent naive
  formula (for example the O(kn^2) factorization machine formula against the
  O(kn) implementation).
- **Seed all randomness, through the same API the algorithms use**: a
  `protected Random random = new Random(1);` field (or one set in the
  constructor), passed to the code under test with `setRandom`, and checked
  with `assertSame(random, instance.getRandom())`. When a test picks between
  implementations at random, draw from one shared seeded `Random`, not a new
  one each time, or it will always pick the same one.
- Compare with the library's own equality (`Vector.equals(other, epsilon)`,
  `Matrix.equals(other, epsilon)`, `MathUtil.equals`) rather than new
  assertion helpers.
- **Use the shared test tools** in `gov.sandia.cognition.testutil` rather than
  writing the same checks by hand:

  | Tool | What it checks or does |
  |---|---|
  | `CloneChecker` | A clone has equal fields and shares nothing that can change. It reads the fields themselves, since a getter may copy and hide a problem. |
  | `EqualsChecker` | `equals` and `hashCode` agree, within and between groups of equal objects. |
  | `PropertyChecker` | A getter and setter: the initial value, good values, and bad ones that must be refused. |
  | `AssertUtil.assertEquals` | Two vectors or matrices are equal within a tolerance, showing both if not. |
  | `CountingEvaluator` | Counts how often a function is called. |
  | `RandomUtil.createFixedDouble` | Creates a `Random` that always gives the same `nextDouble`. |

- Check for exceptions with `assertThrows`, not a `try` block and a flag.
- When code chooses between paths, test every path and any state reused
  between them (scratch arrays, buffers), including empty and cancelling
  inputs. For sparse code, check entry counts as well as values, and include
  NaN and stored zeros. When fixing a bug, first write the test that fails.
- Keep test comments in step with the code they describe.
- Keep the empty test methods NetBeans generated, one per public method, even
  when another test covers the method. Fill them in when you can; remove one
  only when its method no longer exists.
- Test class Javadoc: "Unit tests for {@link Foo}."

## 8. Older styles you'll see

For a small edit, match the file's existing style. For a large change to a
file, bring the whole file to the current style, so it ends up consistent
either way. Don't reformat files you aren't otherwise changing.

**Reformatting goes in its own commit**, before the real change: a
formatting-only commit ("Reformatted Foo to the current style. No behavior
change."), then the functional commit. That keeps the real change readable in
review and keeps `git blame` useful.

- **The earlier style** (also in JUnit 3 tests): spaces inside parentheses
  (`super( maxIterations );`, `assertEquals( 0, x );`), non-final parameters,
  short or capitalized math names (`N`, `M`), `<BR><BR>` paragraphs in
  Javadoc, and the inline `@param name Description` form.
- **Pre-diamond verbosity**: explicit type arguments
  (`new ArrayList<InputOutputPair<Vector2, Boolean>>()`) instead of `<>`. Use
  the diamond in new code; rewrite old code only as part of a large change.
- **Checkstyle rules the code doesn't follow**: the configuration includes
  some (`AvoidInlineConditionals`, `MagicNumber`, `DesignForExtension`,
  `HiddenField`). Treat it as aspirational; the code is the real standard.

## 9. Checklist for a new class

- [ ] Short file header, `package gov.sandia.cognition...`
- [ ] Class Javadoc saying what it is, the math if any, `@author`, `@since`
      (the next release), and `@PublicationReference` for algorithms
- [ ] Implements the right existing interfaces and extends the right
      `Abstract*` base (`AbstractCloneableSerializable` at least)
- [ ] `DEFAULT_*` constants with `{@value}`; telescoping constructors ending
      in setters; a public no-argument constructor
- [ ] Setters validate with `ArgumentChecker`; constraints in the `@param`
      text, no `@throws` for argument checks
- [ ] No boolean parameters that switch behavior and no hidden tuning
      constants; method names tell the caller what to expect
- [ ] `clone()` resets run state and deep-copies owned mutable objects
- [ ] Injected `Random` and `VectorFactory`; scratch memory bounded by the
      input
- [ ] For vector and matrix code, section 5.14
- [ ] `protected` fields and extension points (`private` only for state
      guarded by invariants, or internal state); `extends Object` on root
      classes
- [ ] Braces on their own lines, wrapped `final` parameters, `this.`
      everywhere, [80-column target](#layout)
- [ ] Diamond and lambdas are fine; no streams or `Optional`
- [ ] JUnit 4 test with constants, constructors, clone, behavior and setter
      tests, and seeded randomness
- [ ] ChangeLog entry under the right component
