/*
 * File:            VectorStandardizerTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.data.feature;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.algorithm.InputOutputTransformedBatchLearner;
import gov.sandia.cognition.learning.algorithm.regression.MultivariateLinearRegression;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.math.matrix.DimensionalityMismatchException;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.Vectorizable;
import gov.sandia.cognition.math.matrix.custom.CustomDenseVectorFactory;
import gov.sandia.cognition.math.matrix.custom.CustomSparseVectorFactory;
import gov.sandia.cognition.math.matrix.mtj.DenseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.SparseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.math.matrix.mtj.Vector3;
import gov.sandia.cognition.util.ObjectUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link VectorStandardizer}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class VectorStandardizerTest
    extends Object
{

    /** The tolerance for comparing values with round-off. */
    protected static final double EPSILON = 1e-10;

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public VectorStandardizerTest()
    {
        super();
    }

    /**
     * Creates random data whose elements have different scales.
     *
     * @param   count
     *      The number of vectors to create.
     * @return
     *      The new data, with three dimensions.
     */
    protected List<Vector> createData(
        final int count)
    {
        final List<Vector> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++)
        {
            result.add(new Vector3(
                this.random.nextGaussian(),
                1000.0 + 50.0 * this.random.nextGaussian(),
                0.001 * this.random.nextDouble()));
        }
        return result;
    }

    /**
     * Tests the constructors of class VectorStandardizer.
     */
    @Test
    public void testConstructors()
    {
        VectorStandardizer instance = new VectorStandardizer();
        assertNull(instance.getMean());
        assertNull(instance.getStandardDeviation());
        assertEquals(-1, instance.getInputDimensionality());
        assertEquals(-1, instance.getOutputDimensionality());

        final Vector mean = new Vector2(1.0, -2.0);
        final Vector standardDeviation = new Vector2(3.0, 4.0);
        instance = new VectorStandardizer(mean, standardDeviation);
        assertSame(mean, instance.getMean());
        assertSame(standardDeviation, instance.getStandardDeviation());
        assertEquals(2, instance.getInputDimensionality());
        assertEquals(2, instance.getOutputDimensionality());
    }

    /**
     * Tests that the constructor rejects different dimensionalities.
     */
    @Test(expected=DimensionalityMismatchException.class)
    public void testConstructorDimensionalityMismatch()
    {
        new VectorStandardizer(new Vector2(), new Vector3(1.0, 1.0, 1.0));
    }

    /**
     * Test of clone method, of class VectorStandardizer.
     */
    @Test
    public void testClone()
    {
        final VectorStandardizer instance = new VectorStandardizer(
            new Vector2(1.0, -2.0), new Vector2(3.0, 4.0));
        final VectorStandardizer clone = instance.clone();
        assertNotSame(instance, clone);
        assertNotSame(instance.getMean(), clone.getMean());
        assertEquals(instance.getMean(), clone.getMean());
        assertNotSame(instance.getStandardDeviation(),
            clone.getStandardDeviation());
        assertEquals(instance.getStandardDeviation(),
            clone.getStandardDeviation());

        assertNull(new VectorStandardizer().clone().getMean());
    }

    /**
     * Tests that a standardizer can be serialized.
     */
    @Test
    public void testSerialization()
        throws Exception
    {
        final VectorStandardizer instance = new VectorStandardizer(
            new Vector2(1.0, -2.0), new Vector2(3.0, 4.0));
        final VectorStandardizer copy = ObjectUtil.deepCopy(instance);
        assertEquals(instance.getMean(), copy.getMean());
        assertEquals(instance.getStandardDeviation(),
            copy.getStandardDeviation());
    }

    /**
     * Test of evaluate method, of class VectorStandardizer.
     */
    @Test
    public void testEvaluate()
    {
        final VectorStandardizer instance = new VectorStandardizer(
            new Vector2(1.0, -2.0), new Vector2(2.0, 4.0));
        final Vector input = new Vector2(5.0, 0.0);
        assertEquals(new Vector2(2.0, 0.5), instance.evaluate(input));
        assertEquals(new Vector2(0.0, 0.0),
            instance.evaluate(new Vector2(1.0, -2.0)));

        // The input and the parameters are not changed.
        assertEquals(new Vector2(5.0, 0.0), input);
        assertEquals(new Vector2(1.0, -2.0), instance.getMean());
        assertEquals(new Vector2(2.0, 4.0), instance.getStandardDeviation());
    }

    /**
     * Tests that evaluate rejects an input with the wrong dimensionality.
     */
    @Test(expected=DimensionalityMismatchException.class)
    public void testEvaluateDimensionalityMismatch()
    {
        new VectorStandardizer(new Vector2(), new Vector2(1.0, 1.0)).evaluate(
            new Vector3());
    }

    /**
     * Tests learning and evaluating with each type of vector, dense and
     * sparse.
     */
    @Test
    public void testVectorTypes()
    {
        final double[][] values =
        {
            {0.0, 2.0, 0.0},
            {4.0, 0.0, 0.0},
            {0.0, 0.0, 0.0},
            {0.0, 6.0, 0.0}
        };
        final VectorFactory<?>[] factories =
        {
            DenseVectorFactoryMTJ.INSTANCE,
            SparseVectorFactoryMTJ.INSTANCE,
            CustomDenseVectorFactory.INSTANCE,
            CustomSparseVectorFactory.INSTANCE
        };
        for (final VectorFactory<?> factory : factories)
        {
            final List<Vector> data = new ArrayList<>();
            for (final double[] row : values)
            {
                data.add(factory.copyArray(row));
            }
            final VectorStandardizer result =
                new VectorStandardizer.Learner().learn(data);
            assertTrue(result.getMean().equals(
                new Vector3(1.0, 2.0, 0.0), EPSILON));
            assertTrue(result.getStandardDeviation().equals(
                new Vector3(Math.sqrt(3.0), Math.sqrt(6.0), 1.0), EPSILON));
            assertTrue(result.evaluate(data.get(1)).equals(new Vector3(
                Math.sqrt(3.0), -2.0 / Math.sqrt(6.0), 0.0), EPSILON));
            assertFalse(result.evaluate(data.get(1)).isSparse());

            // The data is not changed.
            assertEquals(new Vector3(4.0, 0.0, 0.0), data.get(1));
        }
    }

    /**
     * Tests that the result is only sparse when both the input and the mean
     * are.
     */
    @Test
    public void testEvaluateSparseMean()
    {
        final double[] input = {0.0, 3.0, 0.0, 5.0, 0.0};
        final double[] mean = {0.0, 1.0, 2.0, 5.0, 0.0};
        final Vector standardDeviation = VectorFactory.getDenseDefault()
            .copyValues(1.0, 2.0, 4.0, 8.0, 16.0);
        final Vector expected = VectorFactory.getDenseDefault()
            .copyValues(0.0, 1.0, -0.5, 0.0, 0.0);
        final Vector scaled = VectorFactory.getDenseDefault()
            .copyValues(0.0, 1.5, 0.0, 0.625, 0.0);
        final VectorFactory<?>[] sparseFactories =
        {
            SparseVectorFactoryMTJ.INSTANCE,
            CustomSparseVectorFactory.INSTANCE
        };
        for (final VectorFactory<?> factory : sparseFactories)
        {
            final VectorStandardizer instance = new VectorStandardizer(
                factory.copyArray(mean), standardDeviation);
            final Vector sparse = instance.evaluate(factory.copyArray(input));
            assertTrue(sparse.isSparse());
            assertEquals(2, sparse.countNonZeros());
            assertTrue(expected.equals(sparse, 0.0));

            final Vector dense = instance.evaluate(
                VectorFactory.getDenseDefault().copyArray(input));
            assertFalse(dense.isSparse());
            assertTrue(expected.equals(dense, 0.0));

            // A mean of zeros only scales.
            instance.setMean(factory.createVector(5));
            final Vector scaledSparse =
                instance.evaluate(factory.copyArray(input));
            assertTrue(scaledSparse.isSparse());
            assertEquals(2, scaledSparse.getEntryCount());
            assertTrue(scaled.equals(scaledSparse, 0.0));
        }
    }

    /**
     * Test of reverse method, of class VectorStandardizer.
     */
    @Test
    public void testReverse()
    {
        final List<Vector> data = this.createData(20);
        final VectorStandardizer instance =
            new VectorStandardizer.Learner().learn(data);
        final VectorStandardizer reverse = instance.reverse();
        for (final Vector example : data)
        {
            assertTrue(example.equals(
                reverse.evaluate(instance.evaluate(example)), EPSILON));
        }

        // Reversing twice gives the original.
        final VectorStandardizer twice = reverse.reverse();
        assertTrue(instance.getMean().equals(twice.getMean(), EPSILON));
        assertTrue(instance.getStandardDeviation().equals(
            twice.getStandardDeviation(), EPSILON));
    }

    /**
     * Test of setMean method, of class VectorStandardizer.
     */
    @Test
    public void testSetMean()
    {
        final VectorStandardizer instance = new VectorStandardizer();
        final Vector mean = new Vector2(1.0, -2.0);
        instance.setMean(mean);
        assertSame(mean, instance.getMean());
        try
        {
            instance.setMean(null);
            fail("Exception should have been thrown.");
        }
        catch (IllegalArgumentException e)
        {
            assertSame(mean, instance.getMean());
        }
    }

    /**
     * Test of setStandardDeviation method, of class VectorStandardizer.
     */
    @Test
    public void testSetStandardDeviation()
    {
        final VectorStandardizer instance = new VectorStandardizer();
        final Vector standardDeviation = new Vector2(1.0, 2.0);
        instance.setStandardDeviation(standardDeviation);
        assertSame(standardDeviation, instance.getStandardDeviation());

        final Vector[] badValues =
        {
            null,
            new Vector2(1.0, 0.0),
            new Vector2(-1.0, 1.0),
            new Vector2(1.0, Double.NaN),
            new Vector2(1.0, Double.POSITIVE_INFINITY),
            SparseVectorFactoryMTJ.INSTANCE.createVector(2)
        };
        for (final Vector badValue : badValues)
        {
            try
            {
                instance.setStandardDeviation(badValue);
                fail("Exception should have been thrown for " + badValue);
            }
            catch (IllegalArgumentException e)
            {
                assertSame(standardDeviation, instance.getStandardDeviation());
            }
        }
    }

    /**
     * Test of learn method, of class VectorStandardizer.Learner. Compares each
     * element with the version for single values.
     */
    @Test
    public void testLearn()
    {
        final List<Vector> data = this.createData(100);
        final VectorStandardizer result =
            new VectorStandardizer.Learner().learn(data);
        final List<Vector> standardized = new ArrayList<>();
        for (final Vector example : data)
        {
            standardized.add(result.evaluate(example));
        }

        for (int i = 0; i < 3; i++)
        {
            final List<Double> values = new ArrayList<>();
            for (final Vector example : data)
            {
                values.add(example.get(i));
            }
            final StandardDistributionNormalizer expected =
                StandardDistributionNormalizer.learn(values);
            for (int j = 0; j < data.size(); j++)
            {
                assertEquals(expected.evaluate(values.get(j)),
                    standardized.get(j).get(i), EPSILON);
            }
        }

        // Standardized data doesn't need any more standardizing.
        final VectorStandardizer again =
            new VectorStandardizer.Learner().learn(standardized);
        assertTrue(again.getMean().isZero(EPSILON));
        assertTrue(again.getStandardDeviation().equals(
            new Vector3(1.0, 1.0, 1.0), EPSILON));
    }

    /**
     * Tests that an element that is always the same becomes exactly zero, even
     * when its value can't be represented exactly.
     */
    @Test
    public void testLearnConstantElement()
    {
        final List<Vector> data = new ArrayList<>();
        for (int i = 0; i < 1000; i++)
        {
            data.add(new Vector2(0.1, i));
        }
        final VectorStandardizer result =
            new VectorStandardizer.Learner().learn(data);
        assertEquals(0.1, result.getMean().get(0), 0.0);
        assertEquals(1.0, result.getStandardDeviation().get(0), 0.0);
        assertEquals(0.0, result.evaluate(data.get(0)).get(0), 0.0);

        // Other values are only shifted.
        assertEquals(1.0, result.evaluate(new Vector2(1.1, 0.0)).get(0),
            EPSILON);
    }

    /**
     * Tests learning from a single example.
     */
    @Test
    public void testLearnOneExample()
    {
        final Vector example = new Vector2(3.0, -4.0);
        final VectorStandardizer result = new VectorStandardizer.Learner()
            .learn(Collections.singleton(example));
        assertEquals(example, result.getMean());
        assertNotSame(example, result.getMean());
        assertEquals(new Vector2(1.0, 1.0), result.getStandardDeviation());
    }

    /**
     * Tests that learn rejects data it can't learn from.
     */
    @Test
    public void testLearnBadData()
    {
        final List<Collection<Vector>> badData = new ArrayList<>();
        badData.add(null);
        badData.add(Collections.<Vector>emptyList());
        badData.add(Arrays.<Vector>asList(
            new Vector2(1.0, 2.0), new Vector2(1.0, Double.NaN)));
        badData.add(Arrays.<Vector>asList(
            new Vector2(1.0, 2.0), new Vector2(1.0, Double.POSITIVE_INFINITY)));
        final VectorStandardizer.Learner instance =
            new VectorStandardizer.Learner();
        for (final Collection<Vector> data : badData)
        {
            try
            {
                instance.learn(data);
                fail("Exception should have been thrown for " + data);
            }
            catch (IllegalArgumentException e)
            {
                // The data was rejected, as expected.
            }
        }
    }

    /**
     * Tests that learn rejects examples with different dimensionalities.
     */
    @Test(expected=DimensionalityMismatchException.class)
    public void testLearnDimensionalityMismatch()
    {
        new VectorStandardizer.Learner().learn(
            Arrays.<Vector>asList(new Vector2(), new Vector3()));
    }

    /**
     * Tests standardizing both the inputs and outputs of a supervised learner,
     * which uses the reverse for the outputs.
     */
    @Test
    public void testInputOutputTransformedBatchLearner()
    {
        final List<InputOutputPair<Vectorizable, Vectorizable>> data =
            new ArrayList<>();
        for (final Vector input : this.createData(50))
        {
            // The output is a linear function of the input.
            data.add(DefaultInputOutputPair.<Vectorizable, Vectorizable>create(
                input, new Vector2(
                    2.0 * input.get(0) + 7.0,
                    input.get(1) - 1000.0 * input.get(2))));
        }

        final Evaluator<Vectorizable, Vectorizable> result =
            InputOutputTransformedBatchLearner.create(
                new VectorStandardizer.Learner(),
                new MultivariateLinearRegression(),
                new VectorStandardizer.Learner()).learn(data);
        for (final InputOutputPair<Vectorizable, Vectorizable> example : data)
        {
            assertTrue(example.getOutput().convertToVector().equals(
                result.evaluate(example.getInput()).convertToVector(), 1e-6));
        }
    }

}
