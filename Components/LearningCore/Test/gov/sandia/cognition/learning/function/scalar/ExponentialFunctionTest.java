/*
 * File:            ExponentialFunctionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2016 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.function.scalar;

import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link ExponentialFunction}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class ExponentialFunctionTest
    extends Object
{

    /** The random number generator for the tests. */
    protected Random random = new Random(138373);

    /**
     * Creates a new test.
     */
    public ExponentialFunctionTest()
    {
        super();
    }

    /**
     * Test of constructors of class ExponentialFunction.
     */
    @Test
    public void testConstructors()
    {
        ExponentialFunction instance = new ExponentialFunction();
        assertNotNull(instance);
    }

    /**
     * Test of clone method, of class ExponentialFunction.
     */
    @Test
    public void testClone()
    {
        ExponentialFunction instance = new ExponentialFunction();
        ExponentialFunction clone = instance.clone();
        assertNotNull(clone);
        assertNotSame(instance, clone);
    }

    /**
     * Test of evaluate method, of class ExponentialFunction.
     */
    @Test
    public void testEvaluate()
    {
        ExponentialFunction instance = new ExponentialFunction();
        assertEquals(1.0, instance.evaluate(0.0), 0.0);
        assertEquals(Math.E, instance.evaluate(1.0), 1e-15);
        assertEquals(1.0 / Math.E, instance.evaluate(-1.0), 1e-15);
        assertEquals(0.0, instance.evaluate(Double.NEGATIVE_INFINITY), 0.0);
        assertEquals(Double.POSITIVE_INFINITY,
            instance.evaluate(Double.POSITIVE_INFINITY), 0.0);
        assertTrue(Double.isNaN(instance.evaluate(Double.NaN)));

        for (int i = 0; i < 10; i++)
        {
            double x = (this.random.nextDouble() - 0.5) * 200.0;
            assertEquals(Math.exp(x), instance.evaluate(x), 0.0);
        }
    }

    /**
     * Test of differentiate method, of class ExponentialFunction.
     */
    @Test
    public void testDifferentiate()
    {
        ExponentialFunction instance = new ExponentialFunction();
        assertEquals(1.0, instance.differentiate(0.0), 0.0);
        assertEquals(Math.E, instance.differentiate(1.0), 1e-15);
        assertEquals(1.0 / Math.E, instance.differentiate(-1.0), 1e-15);
        assertTrue(Double.isNaN(instance.differentiate(Double.NaN)));

        for (int i = 0; i < 10; i++)
        {
            double x = (this.random.nextDouble() - 0.5) * 200.0;
            assertEquals(instance.evaluate(x), instance.differentiate(x), 0.0);
        }
    }

    /**
     * Test of toString method, of class ExponentialFunction.
     */
    @Test
    public void testToString()
    {
        assertEquals("e^x", new ExponentialFunction().toString());
    }

}
