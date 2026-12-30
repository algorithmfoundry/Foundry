/*
 * File:            KernelBinaryCategorizerOnlineLearnerAdapterTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.perceptron.kernel;

import gov.sandia.cognition.learning.algorithm.perceptron.OnlinePerceptron;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.function.categorization.DefaultKernelBinaryCategorizer;
import gov.sandia.cognition.learning.function.kernel.LinearKernel;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link KernelBinaryCategorizerOnlineLearnerAdapter}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class KernelBinaryCategorizerOnlineLearnerAdapterTest
    extends Object
{

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public KernelBinaryCategorizerOnlineLearnerAdapterTest()
    {
        super();
    }

    /**
     * Test of constructors of class
     * KernelBinaryCategorizerOnlineLearnerAdapter.
     */
    @Test
    public void testConstructors()
    {
        KernelBinaryCategorizerOnlineLearnerAdapter<Vector> instance =
            new KernelBinaryCategorizerOnlineLearnerAdapter<>();
        assertNull(instance.getKernel());
        assertNull(instance.getLearner());

        final LinearKernel kernel = new LinearKernel();
        final OnlinePerceptron learner = new OnlinePerceptron();
        instance = new KernelBinaryCategorizerOnlineLearnerAdapter<>(
            kernel, learner);
        assertSame(kernel, instance.getKernel());
        assertSame(learner, instance.getLearner());
    }

    /**
     * Tests that each update method does the same as the learner's own.
     */
    @Test
    public void testUpdate()
    {
        final LinearKernel kernel = new LinearKernel();
        final OnlinePerceptron learner = new OnlinePerceptron();
        final KernelBinaryCategorizerOnlineLearnerAdapter<Vector> instance =
            new KernelBinaryCategorizerOnlineLearnerAdapter<>(kernel, learner);
        final DefaultKernelBinaryCategorizer<Vector> expected =
            learner.createInitialLearnedObject(kernel);
        final DefaultKernelBinaryCategorizer<Vector> pairs =
            instance.createInitialLearnedObject();
        final DefaultKernelBinaryCategorizer<Vector> objects =
            instance.createInitialLearnedObject();
        final DefaultKernelBinaryCategorizer<Vector> primitives =
            instance.createInitialLearnedObject();
        for (int i = 0; i < 20; i++)
        {
            final Vector input = new Vector2(
                this.random.nextGaussian(), this.random.nextGaussian());
            final boolean output = this.random.nextBoolean();
            learner.update(expected, input, output);
            instance.update(pairs, DefaultInputOutputPair.create(
                input, output));
            instance.update(objects, input, Boolean.valueOf(output));
            instance.update(primitives, input, output);
        }

        assertTrue(expected.getExampleCount() > 0);
        final Vector test = new Vector2(1.0, -2.0);
        final double value = expected.evaluateAsDouble(test);
        assertEquals(value, pairs.evaluateAsDouble(test), 0.0);
        assertEquals(value, objects.evaluateAsDouble(test), 0.0);
        assertEquals(value, primitives.evaluateAsDouble(test), 0.0);
    }

}
