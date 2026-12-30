/*
 * File:            ForgetronBasicTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.perceptron.kernel;

import gov.sandia.cognition.learning.function.categorization.DefaultKernelBinaryCategorizer;
import gov.sandia.cognition.learning.function.kernel.Kernel;
import gov.sandia.cognition.learning.function.kernel.KernelUtil;
import gov.sandia.cognition.learning.function.kernel.LinearKernel;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link Forgetron.Basic}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class ForgetronBasicTest
    extends Object
{

    /** The tolerance for comparing numbers. */
    protected static final double TOLERANCE = 1e-10;

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public ForgetronBasicTest()
    {
        super();
    }

    /**
     * Test of constructors of class Forgetron.Basic.
     */
    @Test
    public void testConstructors()
    {
        Forgetron.Basic<Vector> instance = new Forgetron.Basic<>();
        assertNull(instance.getKernel());
        assertEquals(Forgetron.Basic.DEFAULT_BUDGET, instance.getBudget());

        final Kernel<? super Vector> kernel = new LinearKernel();
        instance = new Forgetron.Basic<>(kernel, 7);
        assertSame(kernel, instance.getKernel());
        assertEquals(7, instance.getBudget());
    }

    /**
     * Test of update method, of class Forgetron.Basic.
     */
    @Test
    public void testUpdate()
    {
        final Forgetron.Basic<Vector> instance =
            new Forgetron.Basic<>(new LinearKernel(), 3);
        final DefaultKernelBinaryCategorizer<Vector> learned =
            instance.createInitialLearnedObject();
        assertEquals(0, learned.getExampleCount());

        // The most that the weights are scaled by is 4^(-1 / 8), and the norm
        // is at most (1 / 4) sqrt(4 / log(4)). This example is small, so it is
        // under the limit of the norm.
        final double scale = Math.pow(4.0, -1.0 / 8.0);
        final double maxNorm = 0.25 * Math.sqrt(4.0 / Math.log(4.0));
        instance.update(learned, new Vector2(0.1, 0.0), true);
        assertEquals(1, learned.getExampleCount());
        assertEquals(scale, learned.get(0).getWeight(), TOLERANCE);

        // It is right about this one, so nothing changes.
        instance.update(learned, new Vector2(2.0, 0.0), true);
        assertEquals(1, learned.getExampleCount());
        assertEquals(scale, learned.get(0).getWeight(), TOLERANCE);

        // This one is large, so it is scaled down to the limit.
        final Vector large = new Vector2(0.0, 10.0);
        instance.update(learned, large, false);
        assertEquals(2, learned.getExampleCount());
        assertSame(large, learned.get(1).getValue());
        assertTrue(learned.get(1).getWeight() < 0.0);
        assertEquals(maxNorm, KernelUtil.norm2(learned), TOLERANCE);
        assertFalse(learned.evaluate(large));
    }

    /**
     * Tests that the oldest examples are the ones removed.
     */
    @Test
    public void testBudget()
    {
        final Forgetron.Basic<Vector> instance =
            new Forgetron.Basic<>(new LinearKernel(), 3);
        final DefaultKernelBinaryCategorizer<Vector> learned =
            instance.createInitialLearnedObject();
        Vector last = null;
        int errorCount = 0;
        for (int i = 0; i < 100; i++)
        {
            // The labels are random, so it keeps making errors.
            final Vector input = new Vector2(
                this.random.nextGaussian(), this.random.nextGaussian());
            final boolean label = this.random.nextBoolean();
            final double actual = label ? +1.0 : -1.0;
            if (learned.evaluateAsDouble(input) * actual <= 0.0)
            {
                errorCount++;
                last = input;
            }
            instance.update(learned, input, label);
            assertEquals(Math.min(3, errorCount), learned.getExampleCount());
            assertSame(last,
                learned.get(learned.getExampleCount() - 1).getValue());
        }
        assertTrue(errorCount > 3);

        // With a smaller budget, the next error removes more than one.
        final Vector newest = new Vector2(1.0, 1.0);
        final boolean wrong = learned.evaluateAsDouble(newest) < 0.0;
        instance.setBudget(1);
        instance.update(learned, newest, wrong);
        assertEquals(1, learned.getExampleCount());
        assertSame(newest, learned.get(0).getValue());
    }

}
