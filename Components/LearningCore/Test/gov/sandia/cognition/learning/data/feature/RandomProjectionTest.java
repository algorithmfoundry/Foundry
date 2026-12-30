/*
 * File:            RandomProjectionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.data.feature;

import gov.sandia.cognition.learning.function.scalar.TanHFunction;
import gov.sandia.cognition.learning.function.vector.ElementWiseVectorFunction;
import gov.sandia.cognition.learning.function.vector.GeneralizedLinearModel;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.math.UnivariateStatisticsUtil;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.testutil.CloneChecker;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link RandomProjection}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class RandomProjectionTest
    extends Object
{

    /** Random number generator. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public RandomProjectionTest()
    {
        super();
    }

    /**
     * Test of constants of class RandomProjection.
     */
    @Test
    public void testConstants()
    {
        assertEquals(100, RandomProjection.DEFAULT_OUTPUT_DIMENSIONALITY);
    }

    /**
     * Test of constructors of class RandomProjection.
     */
    @Test
    public void testConstructors()
    {
        RandomProjection instance = new RandomProjection();
        assertEquals(RandomProjection.DEFAULT_OUTPUT_DIMENSIONALITY,
            instance.getOutputDimensionality());
        assertNotNull(instance.getRandom());

        instance = new RandomProjection(7);
        assertEquals(7, instance.getOutputDimensionality());
        assertNotNull(instance.getRandom());

        instance = new RandomProjection(8, this.random);
        assertEquals(8, instance.getOutputDimensionality());
        assertSame(this.random, instance.getRandom());
    }

    /**
     * Test of clone method, of class RandomProjection.
     */
    @Test
    public void testClone()
    {
        CloneChecker.check(new RandomProjection(7, this.random));
    }

    /**
     * Test of learn method, of class RandomProjection.
     */
    @Test
    public void testLearn()
    {
        final RandomProjection instance = new RandomProjection(3, this.random);
        final List<Vector> data = Arrays.asList(
            VectorFactory.getDefault().createGaussianRandom(5, this.random),
            VectorFactory.getDefault().createGaussianRandom(5, this.random));
        final MultivariateDiscriminant result = instance.learn(data);
        assertEquals(5, result.getInputDimensionality());
        assertEquals(3, result.getOutputDimensionality());
        assertEquals(3, result.evaluate(data.get(0)).getDimensionality());

        // No dimensionality to use.
        assertNull(instance.learn(null));
        assertNull(instance.learn(Collections.<Vector>emptyList()));
    }

    /**
     * Test of createProjection method, of class RandomProjection.
     */
    @Test
    public void testCreateProjection()
    {
        final int outputs = 40;
        final int inputs = 500;
        final RandomProjection instance =
            new RandomProjection(outputs, this.random);
        final Matrix projection =
            instance.createProjection(inputs).getDiscriminant();
        assertEquals(outputs, projection.getNumRows());
        assertEquals(inputs, projection.getNumColumns());

        // The elements should have a mean of 0 and a variance of 1 / outputs.
        final List<Double> values = new ArrayList<>();
        for (int i = 0; i < outputs; i++)
        {
            for (int j = 0; j < inputs; j++)
            {
                values.add(projection.get(i, j));
            }
        }
        assertEquals(0.0,
            UnivariateStatisticsUtil.computeMean(values), 0.005);
        assertEquals(1.0, outputs
            * UnivariateStatisticsUtil.computeVariance(values), 0.05);

        // Each projection is different, but can be repeated.
        assertFalse(projection.equals(
            instance.createProjection(inputs).getDiscriminant()));
        assertEquals(
            new RandomProjection(2, new Random(3)).createProjection(4)
                .getDiscriminant(),
            new RandomProjection(2, new Random(3)).createProjection(4)
                .getDiscriminant());

        // The input can have no dimensions, but not a negative number of them.
        assertEquals(new RandomProjection(2).createProjection(0)
            .evaluate(VectorFactory.getDefault().createVector(0)),
            VectorFactory.getDefault().createVector(2));
        assertThrows(IllegalArgumentException.class,
            () -> instance.createProjection(-1));
    }

    /**
     * Test that projections approximately keep the distances between vectors.
     */
    @Test
    public void testKeepsDistances()
    {
        final int count = 10;
        final List<Vector> data = new ArrayList<>();
        for (int i = 0; i < count; i++)
        {
            data.add(VectorFactory.getDefault().createUniformRandom(
                2000, -1.0, 3.0, this.random));
        }
        final MultivariateDiscriminant projection =
            new RandomProjection(1000, this.random).learn(data);
        for (int i = 0; i < count; i++)
        {
            for (int j = 0; j < i; j++)
            {
                final double expected =
                    data.get(i).euclideanDistance(data.get(j));
                final double actual = projection.evaluate(data.get(i))
                    .euclideanDistance(projection.evaluate(data.get(j)));
                assertEquals(1.0, actual / expected, 0.1);
            }
        }
    }

    /**
     * Test that sparse and dense vectors have the same projection.
     */
    @Test
    public void testSparseInput()
    {
        final Vector sparse =
            VectorFactory.getSparseDefault().createVector(1000);
        sparse.setElement(3, 2.0);
        sparse.setElement(900, -4.0);
        final MultivariateDiscriminant projection =
            new RandomProjection(5, this.random).createProjection(1000);
        assertTrue(projection.evaluate(
            VectorFactory.getDenseDefault().copyVector(sparse)).equals(
                projection.evaluate(sparse), 1e-12));
    }

    /**
     * Test of creating random nonlinear features.
     */
    @Test
    public void testNonlinearFeatures()
    {
        final Vector input =
            VectorFactory.getDefault().createGaussianRandom(6, this.random);
        final MultivariateDiscriminant projection =
            new RandomProjection(4, this.random).createProjection(6);
        final GeneralizedLinearModel features = new GeneralizedLinearModel(
            projection, new ElementWiseVectorFunction(new TanHFunction()));
        assertTrue(projection.evaluate(input).transform(Math::tanh).equals(
            features.evaluate(input), 1e-12));
    }

    /**
     * Test of get and setOutputDimensionality methods, of class
     * RandomProjection.
     */
    @Test
    public void testGetSetOutputDimensionality()
    {
        final RandomProjection instance = new RandomProjection();
        PropertyChecker.checkGetSet(instance::getOutputDimensionality,
            instance::setOutputDimensionality,
            RandomProjection.DEFAULT_OUTPUT_DIMENSIONALITY,
            Arrays.asList(1, 5000),
            Arrays.asList(0, -1));
    }

}
