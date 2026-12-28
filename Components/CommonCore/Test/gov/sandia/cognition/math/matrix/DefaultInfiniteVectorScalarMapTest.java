/*
 * File:            DefaultInfiniteVectorScalarMapTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix;

import gov.sandia.cognition.collection.ScalarMapTestHarness;

/**
 * Tests class {@link DefaultInfiniteVector} as a scalar map. Its tests as a
 * vector are in {@link DefaultInfiniteVectorTest}. They are separate because a
 * test class can only extend one harness.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class DefaultInfiniteVectorScalarMapTest
    extends ScalarMapTestHarness
{
    /**
     * Creates a new test.
     *
     * @param   testName
     *      The test name.
     */
    public DefaultInfiniteVectorScalarMapTest(
        final String testName)
    {
        super(testName);
    }

    @Override
    public DefaultInfiniteVector<Integer> createInstance()
    {
        final int min = RANDOM.nextInt(100);
        final int max = RANDOM.nextInt(100) + min;
        final DefaultInfiniteVector<Integer> result =
            new DefaultInfiniteVector<>();
        for (int i = min; i <= max; i++)
        {
            result.set(i, RANDOM.nextGaussian());
        }
        return result;
    }

    @Override
    public void testConstructors()
    {
        assertTrue(new DefaultInfiniteVector<Integer>().isEmpty());
        assertTrue(new DefaultInfiniteVector<Integer>(10).isEmpty());
    }

}
