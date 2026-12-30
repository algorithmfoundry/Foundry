/*
 * File:            RandomUtilTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.testutil;

import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link RandomUtil}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class RandomUtilTest
{
    /**
     * Test of createFixedDouble method, of class RandomUtil.
     */
    @Test
    public void testCreateFixedDouble()
    {
        for (final double value : new double[] {0.0, 0.25, Math.nextDown(1.0)})
        {
            final Random random = RandomUtil.createFixedDouble(value);
            assertEquals(value, random.nextDouble(), 0.0);
            assertEquals(value, random.nextDouble(), 0.0);
        }
    }

}
