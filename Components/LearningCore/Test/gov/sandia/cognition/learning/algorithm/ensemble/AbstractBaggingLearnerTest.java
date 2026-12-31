/*
 * File:            AbstractBaggingLearnerTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry Learning Core
 * 
 * Copyright 2011 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.ensemble;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.algorithm.perceptron.Perceptron;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import junit.framework.TestCase;

/**
 * Unit tests for class AbstractBaggingLearner.
 *
 * @author  Justin Basilico
 * @since   3.3.3
 */
public class AbstractBaggingLearnerTest
    extends TestCase
{
    protected Random random;

    /**
     * Creates a new test.
     *
     * @param   testName The test name.
     */
    public AbstractBaggingLearnerTest(
        String testName)
    {
        super(testName);

        this.random = new Random(1);
    }

    /**
     * Test of constructors of class BaggingCategorizerLearner.
     */
    public void testConstructors()
    {
        Perceptron learner = null;
        double percentToSample = BaggingCategorizerLearner.DEFAULT_PERCENT_TO_SAMPLE;
        int maxIterations = BaggingCategorizerLearner.DEFAULT_MAX_ITERATIONS;
        AbstractBaggingLearner<Vector, Boolean, ?, ?> instance =
            new BaggingCategorizerLearner<Vector, Boolean>();
        assertSame(learner, instance.getLearner());
        assertEquals(percentToSample, instance.getPercentToSample(), 0.0);
        assertEquals(maxIterations, instance.getMaxIterations());
        assertNotNull(instance.getRandom());

        learner = new Perceptron();
        instance = new BaggingCategorizerLearner<Vector, Boolean>(learner);
        assertSame(learner, instance.getLearner());
        assertEquals(percentToSample, instance.getPercentToSample(), 0.0);
        assertEquals(maxIterations, instance.getMaxIterations());
        assertNotNull(instance.getRandom());

        percentToSample = percentToSample / 3.4;
        maxIterations = maxIterations * 9;
        instance = new BaggingCategorizerLearner<Vector, Boolean>(learner, maxIterations, percentToSample, random);
        assertSame(learner, instance.getLearner());
        assertEquals(percentToSample, instance.getPercentToSample(), 0.0);
        assertEquals(maxIterations, instance.getMaxIterations());
        assertSame(random, instance.getRandom());
    }

    /**
     * Test of getResult method, of class BaggingCategorizerLearner.
     */
    public void testGetResult()
    {
        final AbstractBaggingLearner<Vector, Boolean, ?, ?> instance =
            new BaggingCategorizerLearner<>(
                new Perceptron(), 2, 1.0, new Random(1));
        assertNull(instance.getResult());

        final List<InputOutputPair<Vector, Boolean>> data = Arrays.asList(
            new DefaultInputOutputPair<Vector, Boolean>(
                new Vector2(1.0, 0.0), true),
            new DefaultInputOutputPair<Vector, Boolean>(
                new Vector2(3.0, 0.0), false));
        final Evaluator<?, ?> first = instance.learn(data);
        assertNotNull(first);
        assertSame(first, instance.getResult());

        // Learning again makes a new result.
        final Evaluator<?, ?> second = instance.learn(data);
        assertNotSame(first, second);
        assertSame(second, instance.getResult());
    }

    /**
     * Test of getLearner method, of class BaggingCategorizerLearner.
     */
    public void testGetLearner()
    {
        this.testSetLearner();
    }

    /**
     * Test of setLearner method, of class BaggingCategorizerLearner.
     */
    public void testSetLearner()
    {
        BaggingCategorizerLearner<Vector, Boolean> instance =
            new BaggingCategorizerLearner<Vector, Boolean>();
        PropertyChecker.checkGetSetSame(instance::getLearner,
            instance::setLearner,
            null,
            Arrays.asList(
                new Perceptron(), new Perceptron(), null, new Perceptron()));
    }

    /**
     * Test of getPercentToSample method, of class BaggingCategorizerLearner.
     */
    public void testGetPercentToSample()
    {
        this.testSetPercentToSample();
    }

    /**
     * Test of setPercentToSample method, of class BaggingCategorizerLearner.
     */
    public void testSetPercentToSample()
    {
        AbstractBaggingLearner<Vector, Boolean, ?, ?> instance =
            new BaggingCategorizerLearner<Vector, Boolean>();
        PropertyChecker.checkGetSet(instance::getPercentToSample,
            instance::setPercentToSample,
            BaggingCategorizerLearner.DEFAULT_PERCENT_TO_SAMPLE,
            Arrays.asList(0.99, 0.5, 0.0001),
            Arrays.asList(0.0, -0.1));
    }

    /**
     * Test of getRandom method, of class BaggingCategorizerLearner.
     */
    public void testGetRandom()
    {
        this.testSetRandom();
    }

    /**
     * Test of setRandom method, of class BaggingCategorizerLearner.
     */
    public void testSetRandom()
    {
        AbstractBaggingLearner<Vector, Boolean, ?, ?> instance =
            new BaggingCategorizerLearner<Vector, Boolean>();
        Random random = new Random(1);
        assertNotNull(instance.getRandom());
        PropertyChecker.checkGetSetSame(instance::getRandom,
            instance::setRandom,
            instance.getRandom(),
            Arrays.asList(random, new Random(47), null, new Random(1)));
    }

}
