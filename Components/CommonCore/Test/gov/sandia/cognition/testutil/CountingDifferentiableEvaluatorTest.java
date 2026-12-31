/*
 * File:            CountingDifferentiableEvaluatorTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.testutil;

import gov.sandia.cognition.math.DifferentiableEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link CountingDifferentiableEvaluator}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class CountingDifferentiableEvaluatorTest
{
    /**
     * Test that evaluate and differentiate are counted separately.
     */
    @Test
    public void testCounts()
    {
        final CountingDifferentiableEvaluator<Double, Double, Double> instance =
            new CountingDifferentiableEvaluator<>(new Square());
        assertEquals(0, instance.getEvaluateCount());
        assertEquals(0, instance.getDifferentiateCount());

        assertEquals(9.0, instance.evaluate(3.0), 0.0);
        assertEquals(6.0, instance.differentiate(3.0), 0.0);
        assertEquals(8.0, instance.differentiate(4.0), 0.0);
        assertEquals(1, instance.getEvaluateCount());
        assertEquals(2, instance.getDifferentiateCount());

        instance.resetCounts();
        assertEquals(0, instance.getEvaluateCount());
        assertEquals(0, instance.getDifferentiateCount());
    }

    /** Squares its input. */
    private static class Square
        extends Object
        implements DifferentiableEvaluator<Double, Double, Double>
    {
        @Override
        public Double evaluate(
            final Double input)
        {
            return input * input;
        }

        @Override
        public Double differentiate(
            final Double input)
        {
            return 2.0 * input;
        }
    }

}
