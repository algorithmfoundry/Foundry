/*
 * File:            SoftmaxFunctionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2017 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.function.vector;

import gov.sandia.cognition.learning.function.scalar.SigmoidFunction;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import java.util.Random;
import org.junit.Test;
import static gov.sandia.cognition.testutil.AssertUtil.*;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link SoftmaxFunction}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class SoftmaxFunctionTest
    extends Object
{

    /** The random number generator for the tests. */
    protected Random random = new Random(3334);

    /**
     * Creates a new test.
     */
    public SoftmaxFunctionTest()
    {
        super();
    }

    /**
     * Test constructors of class SoftmaxFunction.
     */
    @Test
    public void testConstructors()
    {
        SoftmaxFunction instance = new SoftmaxFunction();
        assertNotNull(instance);
    }

    /**
     * Test of clone method, of class SoftmaxFunction.
     */
    @Test
    public void testClone()
    {
        SoftmaxFunction instance = new SoftmaxFunction();
        SoftmaxFunction clone = instance.clone();
        assertNotNull(clone);
        assertNotSame(instance, clone);
    }

    /**
     * Test of evaluate method, of class SoftmaxFunction.
     */
    @Test
    public void testEvaluate()
    {
        SoftmaxFunction instance = new SoftmaxFunction();
        VectorFactory<?> vf = VectorFactory.getDenseDefault();

        assertEquals(vf.copyValues(0.5, 0.5),
            instance.evaluate(vf.copyValues(0.0, 0.0)));
        assertEquals(vf.copyValues(1.0, 0.0, 0.0),
            instance.evaluate(vf.copyValues(10000.0, 0.0, 1.0)));
        assertEquals(vf.copyValues(0.0, 1.0, 0.0),
            instance.evaluate(vf.copyValues(-10000.0, 1.0, -1000000.0)));

        double x = random.nextGaussian();
        double y0 = SigmoidFunction.logistic(x);
        double y1 = 1.0 - y0;
        assertEquals(
            vf.copyValues(y0, y1),
            instance.evaluate(vf.copyValues(x, 0)), 1e-10);

        Vector input = vf.createUniformRandom(10, random);
        Vector inputCopy = input.clone();
        assertEquals(1.0, instance.evaluate(input).norm1(), 1e-10);
        assertEquals(1.0, instance.evaluate(input).sum(), 1e-10);
        assertEquals(inputCopy, input);

        // Single input is always 1.
        assertEquals(vf.copyValues(1.0),
            instance.evaluate(vf.copyValues(12.34)));

        // Empty does nothing.
        assertEquals(vf.copyValues(), instance.evaluate(vf.copyValues()));
    }

}
