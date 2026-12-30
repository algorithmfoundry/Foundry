/*
 * File:            RandomUtil.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.testutil;

import java.util.Random;

/**
 * Utility class for creating random number generators for tests.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class RandomUtil
    extends Object
{
    /**
     * Protected to prevent creation of singleton class.
     */
    protected RandomUtil()
    {
        super();
    }

    /**
     * Creates a random number generator whose nextDouble method always returns
     * the given value. It is for testing sampling at chosen points, such as the
     * two ends of its range: 0.0 and {@code Math.nextDown(1.0)}. The other
     * methods still return random values.
     *
     * @param   value
     *      The value for nextDouble to return.
     * @return
     *      The random number generator.
     */
    public static Random createFixedDouble(
        final double value)
    {
        return new Random(1)
        {
            @Override
            public double nextDouble()
            {
                return value;
            }
        };
    }

}
