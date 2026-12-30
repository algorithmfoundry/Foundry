/*
 * File:            AbstractLogisticRegressionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.regression;

import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.Vectorizable;
import gov.sandia.cognition.math.matrix.mtj.Vector1;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.testutil.CloneChecker;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for class {@link AbstractLogisticRegression}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class AbstractLogisticRegressionTest
    extends Object
{

    /**
     * Creates a new test.
     */
    public AbstractLogisticRegressionTest()
    {
        super();
    }

    /**
     * Tests the constructor.
     */
    @Test
    public void testConstructor()
    {
        final GradientLogisticRegression instance =
            new GradientLogisticRegression(0.5, 0.25, 7);
        assertEquals(0.5, instance.getRegularization(), 0.0);
        assertEquals(0.25, instance.getTolerance(), 0.0);
        assertEquals(7, instance.getMaxIterations());
        assertNull(instance.getObjectToOptimize());
        assertNull(instance.getResult());

        assertThrows(IllegalArgumentException.class,
            () -> new GradientLogisticRegression(-0.5, 0.25, 7));
        assertThrows(IllegalArgumentException.class,
            () -> new GradientLogisticRegression(0.5, -0.25, 7));
        assertThrows(IllegalArgumentException.class,
            () -> new GradientLogisticRegression(0.5, 0.25, -1));
    }

    /**
     * Tests the getters and setters.
     */
    @Test
    public void testProperties()
    {
        final GradientLogisticRegression instance =
            new GradientLogisticRegression(0.5, 0.25, 7);
        PropertyChecker.checkGetSet(instance::getRegularization,
            instance::setRegularization, 0.5, Arrays.asList(0.0, 2.0),
            Arrays.asList(-0.1, Double.NEGATIVE_INFINITY));
        PropertyChecker.checkGetSet(instance::getTolerance,
            instance::setTolerance, 0.25, Arrays.asList(0.0, 1e-5),
            Arrays.asList(-0.1, Double.NEGATIVE_INFINITY));
        PropertyChecker.checkGetSetSame(instance::getObjectToOptimize,
            instance::setObjectToOptimize, null, Arrays.asList(
                new LogisticRegression.Function(1), null));
    }

    /**
     * Tests clones, both before and after learning. The functions have no
     * equals method to compare them, so this compares their parameters.
     */
    @Test
    public void testClone()
    {
        final GradientLogisticRegression instance = createInstance();
        new CloneChecker(instance).resets("objectToOptimize").check();

        final LogisticRegression.Function result =
            instance.learn(createData());
        new CloneChecker(instance)
            .resets("objectToOptimize", "result", "iteration")
            .check();

        final AbstractLogisticRegression<Vectorizable, Double,
            LogisticRegression.Function> clone = instance.clone();
        final Vector parameters = result.convertToVector().clone();
        assertEquals(parameters, clone.getResult().convertToVector());
        assertEquals(instance.getObjectToOptimize().convertToVector(),
            clone.getObjectToOptimize().convertToVector());

        // Learning with the clone leaves the result of the original alone.
        clone.setRegularization(5.0);
        assertNotEquals(parameters, clone.learn(createData())
            .convertToVector());
        assertSame(result, instance.getResult());
        assertEquals(parameters, result.convertToVector());
    }

    /**
     * Tests a simple subclass by comparing it with {@link LogisticRegression},
     * with and without regularization. Learning again gives the same answer and
     * leaves the object to optimize alone.
     */
    @Test
    public void testLearn()
    {
        for (final double regularization : new double[] {0.0, 0.5})
        {
            final LogisticRegression expectedLearner =
                new LogisticRegression(regularization);
            expectedLearner.setObjectToOptimize(
                new LogisticRegression.Function(1));
            final Vector expected =
                expectedLearner.learn(createData()).convertToVector();

            final GradientLogisticRegression instance = createInstance();
            instance.setRegularization(regularization);
            final Vector initial = instance.getObjectToOptimize()
                .convertToVector().clone();
            final LogisticRegression.Function result =
                instance.learn(createData());
            assertSame(result, instance.getResult());
            assertTrue(instance.getIteration() < instance.getMaxIterations());
            assertTrue(expected.equals(result.convertToVector(), 1e-5));
            assertEquals(initial, instance.getObjectToOptimize()
                .convertToVector());
            assertEquals(result.convertToVector(),
                instance.learn(createData()).convertToVector());
        }
    }

    /**
     * Creates a learner to test.
     *
     * @return The learner.
     */
    private static GradientLogisticRegression createInstance()
    {
        final GradientLogisticRegression instance =
            new GradientLogisticRegression(0.0, 1e-9, 100000);
        instance.setObjectToOptimize(new LogisticRegression.Function(1));
        return instance;
    }

    /**
     * Creates data that can't be separated, so that there is a best answer
     * without regularization.
     *
     * @return The data.
     */
    private static List<InputOutputPair<Vectorizable, Double>> createData()
    {
        return Arrays.asList(
            createExample(-2.0, 0.0),
            createExample(-1.0, 0.0),
            createExample(0.0, 1.0),
            createExample(0.5, 0.0),
            createExample(1.0, 1.0),
            createExample(2.0, 1.0));
    }

    /**
     * Creates an example.
     *
     * @param x The input.
     * @param y The output.
     * @return The example.
     */
    private static InputOutputPair<Vectorizable, Double> createExample(
        final double x,
        final double y)
    {
        return new DefaultInputOutputPair<>(new Vector1(x), y);
    }

    /**
     * Simple subclass that uses gradient ascent.
     */
    private static class GradientLogisticRegression
        extends AbstractLogisticRegression<Vectorizable, Double,
            LogisticRegression.Function>
    {

        /** The size of the steps to take. */
        private static final double LEARNING_RATE = 0.2;

        /**
         * Creates a new learner.
         *
         * @param regularization The regularization.
         * @param tolerance The tolerance.
         * @param maxIterations The maximum number of iterations.
         */
        GradientLogisticRegression(
            final double regularization,
            final double tolerance,
            final int maxIterations)
        {
            super(regularization, tolerance, maxIterations);
        }

        @Override
        protected boolean initializeAlgorithm()
        {
            this.result = this.objectToOptimize.clone();
            return true;
        }

        @Override
        protected boolean step()
        {
            final Vector weights = this.result.convertToVector();
            final Vector gradient = weights.scale(-this.regularization);
            for (final InputOutputPair<? extends Vectorizable, Double> example
                : this.getData())
            {
                final double error = example.getOutput()
                    - this.result.evaluate(example.getInput());
                // The last parameter is the bias.
                gradient.plusEquals(new Vector2(
                    error * example.getInput().convertToVector().getElement(0),
                    error));
            }
            gradient.scaleEquals(LEARNING_RATE);
            this.result.convertFromVector(weights.plus(gradient));
            return gradient.norm2() > this.tolerance;
        }

        @Override
        protected void cleanupAlgorithm()
        {
        }

    }

}
