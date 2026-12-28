/*
 * File:            OnlineMultiPerceptronTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.perceptron;

import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.categorization.LinearBinaryCategorizer;
import gov.sandia.cognition.learning.function.categorization.LinearMultiCategorizer;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.mtj.SparseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.statistics.Distribution;
import gov.sandia.cognition.statistics.distribution.IndependentVectorDistribution;
import gov.sandia.cognition.statistics.distribution.UniformDistribution;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link OnlineMultiPerceptron}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class OnlineMultiPerceptronTest
    extends Object
{

    /** The tolerance for comparing values. */
    private static final double EPSILON = 1.0e-10;

    /** The random number generator, with a fixed seed. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public OnlineMultiPerceptronTest()
    {
        super();
    }

    /**
     * Test of the constants of class OnlineMultiPerceptron.
     */
    @Test
    public void testConstants()
    {
        assertEquals(0.0, OnlineMultiPerceptron.DEFAULT_MIN_MARGIN, 0.0);
        assertEquals(0.001,
            OnlineMultiPerceptron.ProportionalUpdate.DEFAULT_MIN_MARGIN, 0.0);
    }

    /**
     * Test of the constructors of class OnlineMultiPerceptron and its
     * variants.
     */
    @Test
    public void testConstructors()
    {
        final VectorFactory<?> defaultFactory = VectorFactory.getDefault();
        this.assertProperties(0.0, defaultFactory,
            new OnlineMultiPerceptron<String>());
        this.assertProperties(0.0, defaultFactory,
            new OnlineMultiPerceptron.UniformUpdate<String>());
        this.assertProperties(0.001, defaultFactory,
            new OnlineMultiPerceptron.ProportionalUpdate<String>());

        final double minMargin = 0.5;
        for (final OnlineMultiPerceptron<String> instance
            : this.createInstances(minMargin))
        {
            this.assertProperties(minMargin, defaultFactory, instance);
        }

        final VectorFactory<?> factory = new SparseVectorFactoryMTJ();
        this.assertProperties(minMargin, factory,
            new OnlineMultiPerceptron<String>(minMargin, factory));
        this.assertProperties(minMargin, factory,
            new OnlineMultiPerceptron.UniformUpdate<String>(
                minMargin, factory));
        this.assertProperties(minMargin, factory,
            new OnlineMultiPerceptron.ProportionalUpdate<String>(
                minMargin, factory));
    }

    /**
     * Test of createInitialLearnedObject method, of class
     * OnlineMultiPerceptron.
     */
    @Test
    public void testCreateInitialLearnedObject()
    {
        for (final OnlineMultiPerceptron<String> instance
            : this.createInstances(0.5))
        {
            final LinearMultiCategorizer<String> result =
                instance.createInitialLearnedObject();
            assertTrue(result.getCategories().isEmpty());
            assertNotSame(result, instance.createInitialLearnedObject());
        }
    }

    /**
     * Test of update method, of class OnlineMultiPerceptron. Only the category
     * with the highest score is decremented.
     */
    @Test
    public void testUpdate()
    {
        final LinearMultiCategorizer<String> target = this.createTarget();
        new OnlineMultiPerceptron<String>().update(target,
            DefaultInputOutputPair.create(new Vector2(1.0, 2.0), "a"));
        this.assertPrototype(target, "a", 1.0, 2.0, 1.0);
        this.assertPrototype(target, "b", 1.0, 0.0, 0.0);
        this.assertPrototype(target, "c", 2.0, -2.0, -1.0);
        this.assertPrototype(target, "d", -1.0, 0.0, 0.0);
    }

    /**
     * Test of update method, of class OnlineMultiPerceptron.UniformUpdate. All
     * the categories that score higher share the update equally.
     */
    @Test
    public void testUpdateUniform()
    {
        final LinearMultiCategorizer<String> target = this.createTarget();
        new OnlineMultiPerceptron.UniformUpdate<String>().update(target,
            DefaultInputOutputPair.create(new Vector2(1.0, 2.0), "a"));
        this.assertPrototype(target, "a", 1.0, 2.0, 1.0);
        this.assertPrototype(target, "b", 0.5, -1.0, -0.5);
        this.assertPrototype(target, "c", 2.5, -1.0, -0.5);
        this.assertPrototype(target, "d", -1.0, 0.0, 0.0);
    }

    /**
     * Test of update method, of class OnlineMultiPerceptron.ProportionalUpdate.
     * The categories that score higher share the update in proportion to how
     * much higher they score.
     */
    @Test
    public void testUpdateProportional()
    {
        // The scores are a: 0, b: 1 and c: 3, so with a margin of 1 the
        // differences are 2 and 4. The score of d is -1, so its difference is
        // exactly 0 and it has no share.
        final LinearMultiCategorizer<String> target = this.createTarget();
        new OnlineMultiPerceptron.ProportionalUpdate<String>(1.0).update(
            target,
            DefaultInputOutputPair.create(new Vector2(1.0, 2.0), "a"));
        final double shareB = 2.0 / 6.0;
        final double shareC = 4.0 / 6.0;
        this.assertPrototype(target, "a", 1.0, 2.0, 1.0);
        this.assertPrototype(target, "b",
            1.0 - shareB, -2.0 * shareB, -shareB);
        this.assertPrototype(target, "c",
            3.0 - shareC, -2.0 * shareC, -shareC);
        this.assertPrototype(target, "d", -1.0, 0.0, 0.0);
    }

    /**
     * Tests that OnlineMultiPerceptron.ProportionalUpdate handles an example
     * whose margin is exactly the minimum one, where there is nothing to
     * update in proportion to.
     */
    @Test
    public void testUpdateProportionalExactMargin()
    {
        final LinearMultiCategorizer<String> target =
            new LinearMultiCategorizer<>();
        this.putPrototype(target, "a", 1.0, 0.0);
        this.putPrototype(target, "b", 0.0, 0.0);
        new OnlineMultiPerceptron.ProportionalUpdate<String>(1.0).update(
            target,
            DefaultInputOutputPair.create(new Vector2(1.0, 2.0), "a"));
        this.assertPrototype(target, "a", 1.0, 0.0, 0.0);
        this.assertPrototype(target, "b", 0.0, 0.0, 0.0);
    }

    /**
     * Tests that no variant changes the prototypes for a correct example, and
     * that an example with too small a margin counts as an error.
     */
    @Test
    public void testUpdateMargin()
    {
        final InputOutputPair<Vector, String> example =
            DefaultInputOutputPair.create(
                (Vector) new Vector2(1.0, 0.0), "a");
        for (final double minMargin : new double[] {0.5, 2.0})
        {
            for (final OnlineMultiPerceptron<String> instance
                : this.createInstances(minMargin))
            {
                final LinearMultiCategorizer<String> target =
                    new LinearMultiCategorizer<>();
                this.putPrototype(target, "a", 1.0, 0.0);
                this.putPrototype(target, "b", 0.0, 0.0);
                instance.update(target, example);
                if (minMargin < 1.0)
                {
                    this.assertPrototype(target, "a", 1.0, 0.0, 0.0);
                    this.assertPrototype(target, "b", 0.0, 0.0, 0.0);
                }
                else
                {
                    this.assertPrototype(target, "a", 2.0, 0.0, 1.0);
                    this.assertPrototype(target, "b", -1.0, 0.0, -1.0);
                }
            }
        }
    }

    /**
     * Tests that updating with a category that hasn't been seen before adds a
     * prototype for it.
     */
    @Test
    public void testUpdateNewCategory()
    {
        for (final OnlineMultiPerceptron<String> instance
            : this.createInstances(0.5))
        {
            final LinearMultiCategorizer<String> target =
                instance.createInitialLearnedObject();
            instance.update(target,
                DefaultInputOutputPair.create(new Vector2(1.0, 0.0), "a"));
            this.assertPrototype(target, "a", 0.0, 0.0, 0.0);
            instance.update(target,
                DefaultInputOutputPair.create(new Vector2(0.0, 1.0), "b"));
            this.assertPrototype(target, "a", 0.0, -1.0, -1.0);
            this.assertPrototype(target, "b", 0.0, 1.0, 1.0);
        }
    }

    /**
     * Test of learn method, of class OnlineMultiPerceptron, on data that a
     * linear categorizer can separate.
     */
    @Test
    public void testLearn()
    {
        final int dimensionality = 10;
        final LinearMultiCategorizer<String> real =
            new LinearMultiCategorizer<>();
        for (final String category : new String[] {"a", "b", "c"})
        {
            real.getPrototypes().put(category, new LinearBinaryCategorizer(
                VectorFactory.getDenseDefault().createUniformRandom(
                    dimensionality, -1.0, 1.0, this.random), 0.0));
        }

        final Distribution<Vector> inputs = new IndependentVectorDistribution(
            dimensionality, new UniformDistribution(-1.0, 1.0));
        final ArrayList<InputOutputPair<Vector, String>> data =
            DatasetUtil.createInputOutputPairs(
                inputs.sample(this.random, 5000), real);

        final int trainCount = 4000;
        for (final OnlineMultiPerceptron<String> instance
            : this.createInstances(0.001))
        {
            final LinearMultiCategorizer<String> learned =
                instance.learn(data.subList(0, trainCount));
            int correctCount = 0;
            for (final InputOutputPair<Vector, String> example
                : data.subList(trainCount, data.size()))
            {
                if (example.getOutput().equals(
                    learned.evaluate(example.getInput())))
                {
                    correctCount++;
                }
            }
            final double accuracy =
                (double) correctCount / (data.size() - trainCount);
            assertTrue("" + accuracy, accuracy >= 0.9);
        }
    }

    /**
     * Test of getMinMargin method, of class OnlineMultiPerceptron.
     */
    @Test
    public void testGetMinMargin()
    {
        this.testSetMinMargin();
    }

    /**
     * Test of setMinMargin method, of class OnlineMultiPerceptron. A margin of
     * zero is allowed, except for proportional updates.
     */
    @Test
    public void testSetMinMargin()
    {
        for (final OnlineMultiPerceptron<String> instance
            : this.createInstances(0.5))
        {
            for (final double goodValue : new double[] {0.1, 1.0, 104.1})
            {
                instance.setMinMargin(goodValue);
                assertEquals(goodValue, instance.getMinMargin(), 0.0);
            }

            final boolean isProportional = instance
                instanceof OnlineMultiPerceptron.ProportionalUpdate;
            this.assertMinMarginAllowed(instance, 0.0, !isProportional);
            this.assertMinMarginAllowed(instance, -0.1, false);
            this.assertMinMarginAllowed(instance, -1.0, false);
        }
    }

    /**
     * Test of getVectorFactory method, of class OnlineMultiPerceptron.
     */
    @Test
    public void testGetVectorFactory()
    {
        this.testSetVectorFactory();
    }

    /**
     * Test of setVectorFactory method, of class OnlineMultiPerceptron.
     */
    @Test
    public void testSetVectorFactory()
    {
        final OnlineMultiPerceptron<String> instance =
            new OnlineMultiPerceptron<>();
        final VectorFactory<?> vectorFactory = new SparseVectorFactoryMTJ();
        instance.setVectorFactory(vectorFactory);
        assertSame(vectorFactory, instance.getVectorFactory());
    }

    /**
     * Creates one of each variant of the algorithm.
     *
     * @param   minMargin
     *      The minimum margin. Must be positive.
     * @return
     *      The instances.
     */
    private List<OnlineMultiPerceptron<String>> createInstances(
        final double minMargin)
    {
        return Arrays.asList(
            new OnlineMultiPerceptron<String>(minMargin),
            new OnlineMultiPerceptron.UniformUpdate<String>(minMargin),
            new OnlineMultiPerceptron.ProportionalUpdate<String>(minMargin));
    }

    /**
     * Creates a categorizer that gives the input (1, 2) the scores a: 0, b: 1,
     * c: 3 and d: -1.
     *
     * @return
     *      The categorizer.
     */
    private LinearMultiCategorizer<String> createTarget()
    {
        final LinearMultiCategorizer<String> result =
            new LinearMultiCategorizer<>();
        this.putPrototype(result, "a", 0.0, 0.0);
        this.putPrototype(result, "b", 1.0, 0.0);
        this.putPrototype(result, "c", 3.0, 0.0);
        this.putPrototype(result, "d", -1.0, 0.0);
        return result;
    }

    /**
     * Puts a prototype without a bias in a categorizer.
     *
     * @param   target
     *      The categorizer to change.
     * @param   category
     *      The category.
     * @param   x
     *      The first weight.
     * @param   y
     *      The second weight.
     */
    private void putPrototype(
        final LinearMultiCategorizer<String> target,
        final String category,
        final double x,
        final double y)
    {
        target.getPrototypes().put(category,
            new LinearBinaryCategorizer(new Vector2(x, y), 0.0));
    }

    /**
     * Asserts that a prototype has the given weights and bias.
     *
     * @param   target
     *      The categorizer.
     * @param   category
     *      The category of the prototype.
     * @param   x
     *      The expected first weight.
     * @param   y
     *      The expected second weight.
     * @param   bias
     *      The expected bias.
     */
    private void assertPrototype(
        final LinearMultiCategorizer<String> target,
        final String category,
        final double x,
        final double y,
        final double bias)
    {
        final LinearBinaryCategorizer prototype =
            target.getPrototypes().get(category);
        assertTrue(category + ": " + prototype.getWeights(),
            new Vector2(x, y).equals(prototype.getWeights(), EPSILON));
        assertEquals(category, bias, prototype.getBias(), EPSILON);
    }

    /**
     * Asserts that an instance has the given properties.
     *
     * @param   minMargin
     *      The expected minimum margin.
     * @param   vectorFactory
     *      The expected vector factory.
     * @param   instance
     *      The instance to check.
     */
    private void assertProperties(
        final double minMargin,
        final VectorFactory<?> vectorFactory,
        final OnlineMultiPerceptron<String> instance)
    {
        assertEquals(minMargin, instance.getMinMargin(), 0.0);
        assertSame(vectorFactory, instance.getVectorFactory());
    }

    /**
     * Asserts whether an instance accepts a minimum margin.
     *
     * @param   instance
     *      The instance to set the minimum margin of.
     * @param   minMargin
     *      The minimum margin.
     * @param   expected
     *      True if it should be accepted.
     */
    private void assertMinMarginAllowed(
        final OnlineMultiPerceptron<String> instance,
        final double minMargin,
        final boolean expected)
    {
        boolean allowed = true;
        try
        {
            instance.setMinMargin(minMargin);
        }
        catch (IllegalArgumentException e)
        {
            allowed = false;
        }
        assertEquals(expected, allowed);
    }

}
