/*
 * File:            CountingEvaluator.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.testutil;

import gov.sandia.cognition.evaluator.Evaluator;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * An evaluator that counts how many times another evaluator is called. It is
 * for testing how much work an algorithm does. It can be used from several
 * threads if the other evaluator can.
 *
 * @param   <InputType>
 *      The type of input.
 * @param   <OutputType>
 *      The type of output.
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class CountingEvaluator<InputType, OutputType>
    extends Object
    implements Evaluator<InputType, OutputType>
{
    /** The evaluator to call. */
    private final Evaluator<? super InputType, ? extends OutputType> evaluator;

    /** The number of calls to evaluate. */
    private final AtomicInteger evaluateCount;

    /**
     * Creates a new counting evaluator.
     *
     * @param   evaluator
     *      The evaluator to call.
     */
    public CountingEvaluator(
        final Evaluator<? super InputType, ? extends OutputType> evaluator)
    {
        super();

        this.evaluator = evaluator;
        this.evaluateCount = new AtomicInteger();
    }

    @Override
    public OutputType evaluate(
        final InputType input)
    {
        this.evaluateCount.incrementAndGet();
        return this.evaluator.evaluate(input);
    }

    /**
     * Sets the counts back to zero.
     */
    public void resetCounts()
    {
        this.evaluateCount.set(0);
    }

    /**
     * Gets the number of calls to evaluate since the last reset.
     *
     * @return
     *      The number of calls.
     */
    public int getEvaluateCount()
    {
        return this.evaluateCount.get();
    }

}
