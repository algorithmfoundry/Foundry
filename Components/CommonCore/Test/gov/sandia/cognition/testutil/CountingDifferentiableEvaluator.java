/*
 * File:            CountingDifferentiableEvaluator.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.testutil;

import gov.sandia.cognition.math.DifferentiableEvaluator;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A {@link CountingEvaluator} that also counts the calls to differentiate.
 *
 * @param   <InputType>
 *      The type of input.
 * @param   <OutputType>
 *      The type of output.
 * @param   <DerivativeType>
 *      The type of derivative.
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class CountingDifferentiableEvaluator
    <InputType, OutputType, DerivativeType>
    extends CountingEvaluator<InputType, OutputType>
    implements DifferentiableEvaluator<InputType, OutputType, DerivativeType>
{
    /** The evaluator to differentiate. */
    private final DifferentiableEvaluator<? super InputType,
        ? extends OutputType, ? extends DerivativeType> differentiable;

    /** The number of calls to differentiate. */
    private final AtomicInteger differentiateCount;

    /**
     * Creates a new counting evaluator.
     *
     * @param   evaluator
     *      The evaluator to call.
     */
    public CountingDifferentiableEvaluator(
        final DifferentiableEvaluator<? super InputType,
            ? extends OutputType, ? extends DerivativeType> evaluator)
    {
        super(evaluator);

        this.differentiable = evaluator;
        this.differentiateCount = new AtomicInteger();
    }

    @Override
    public DerivativeType differentiate(
        final InputType input)
    {
        this.differentiateCount.incrementAndGet();
        return this.differentiable.differentiate(input);
    }

    @Override
    public void resetCounts()
    {
        super.resetCounts();
        this.differentiateCount.set(0);
    }

    /**
     * Gets the number of calls to differentiate since the last reset.
     *
     * @return
     *      The number of calls.
     */
    public int getDifferentiateCount()
    {
        return this.differentiateCount.get();
    }

}
