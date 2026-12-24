/*
 * File:                SequentialMinimalOptimizationTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright August 04, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. Export
 * of this program may require a license from the United States Government.
 * See CopyrightHistory.txt for complete details.
 *
 */

package gov.sandia.cognition.learning.algorithm.svm;

import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.categorization.KernelBinaryCategorizer;
import gov.sandia.cognition.learning.function.kernel.LinearKernel;
import gov.sandia.cognition.learning.function.kernel.RadialBasisKernel;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.util.DefaultWeightedValue;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Random;
import junit.framework.TestCase;

/**
 * Unit tests for class SequentialMinimalOptimization.
 *
 * @author  Justin Basilico
 * @since   3.1
 */
public class SequentialMinimalOptimizationTest
    extends TestCase
{
    protected Random random = new Random(211);

    /**
     * Creates a new test.
     *
     * @param   testName The test name.
     */
    public SequentialMinimalOptimizationTest(
        String testName)
    {
        super(testName);
    }

    /**
     * Test of learn method, of class SimplifiedSequentialMinimalOptimization.
     */
    public void testLearn()
    {

        // Generate some data using the example synthetic data from Platt's
        // original SMO paper.
        int d = 300;
        int pointsToGenerate = 100;
        final ArrayList<InputOutputPair<Vector, Boolean>> data =
            new ArrayList<InputOutputPair<Vector, Boolean>>(pointsToGenerate);

        Vector target = VectorFactory.getDenseDefault().createUniformRandom(d, -1.0, 1.0, random);
        while (data.size() < pointsToGenerate)
        {
            Vector input = VectorFactory.getSparseDefault().createVector(d, 0.0);

            for (int i = 0; i < d / 10; i++)
            {
                int index = random.nextInt(d);
                input.setElement(index, 1.0);
            }

            double dotProduct = input.dotProduct(target);
            if (dotProduct < -1.0)
            {
                data.add(DefaultInputOutputPair.create(input, false));
            }
            else if (dotProduct > +1.0)
            {
                data.add(DefaultInputOutputPair.create(input, true));
            }
            // else - The dot product wsa between -1.0 and +1.0, try again.
        }

        SequentialMinimalOptimization<Vector> instance =
            new SequentialMinimalOptimization<Vector>();
        instance.setKernel(new LinearKernel());
        instance.setRandom(random);
        instance.setMaxIterations(1000);
        instance.setMaxPenalty(100.0);
instance.setKernelCacheSize(0);

        final KernelBinaryCategorizer<Vector, ?> result = instance.learn(data);
        assertSame(result, instance.getResult());

        for (InputOutputPair<Vector, Boolean> example : data)
        {
//            System.out.println("" + example.getInput() + " -> " + example.getOutput());
            assertEquals(example.getOutput(), result.evaluate(example.getInput()));
        }
    }

    /**
     * Test of getResult method, of class SimplifiedSequentialMinimalOptimization.
     */
    public void testGetResult()
    {
        // Tested by testLearn.
    }

    /**
     * Test of getRandom method, of class SimplifiedSequentialMinimalOptimization.
     */
    public void testGetRandom()
    {
        this.testSetRandom();
    }

    /**
     * Test of setRandom method, of class SimplifiedSequentialMinimalOptimization.
     */
    public void testSetRandom()
    {
        SimplifiedSequentialMinimalOptimization<String> instance =
            new SimplifiedSequentialMinimalOptimization<String>();
        assertNotNull(instance.getRandom());

        Random random = new Random(1);
        instance.setRandom(random);
        assertSame(random, instance.getRandom());

        random = new Random(1);
        instance.setRandom(random);
        assertSame(random, instance.getRandom());

        random = null;
        instance.setRandom(random);
        assertSame(random, instance.getRandom());

        random = new Random(1);
        instance.setRandom(random);
        assertSame(random, instance.getRandom());
    }

    /**
     * Tests that learning finds the optimum when the categories overlap.
     */
    public void testLearnOverlapping()
    {
        final double maxPenalty = 1.0;
        for (int trial = 0; trial < 10; trial++)
        {
            final ArrayList<InputOutputPair<Vector, Boolean>> data =
                this.createOverlappingData(100);
            final SequentialMinimalOptimization<Vector> instance =
                new SequentialMinimalOptimization<Vector>(
                    new RadialBasisKernel(1.0), this.random);
            instance.setMaxPenalty(maxPenalty);
            final KernelBinaryCategorizer<Vector, DefaultWeightedValue<Vector>>
                result = instance.learn(data);
            assertTrue(instance.getIteration() < instance.getMaxIterations());

            this.assertOptimal(data, result, maxPenalty,
                2.0 * instance.getErrorTolerance());
        }
    }

    /**
     * Tests the bias when the weights of all the examples end up at zero or
     * the maximum penalty, so that none of them determines it exactly. It has
     * to be one that every example allows.
     */
    public void testLearnAllWeightsAtBounds()
    {
        final double maxPenalty = 0.1;
        int count = 0;
        for (int trial = 0; trial < 200; trial++)
        {
            final ArrayList<InputOutputPair<Vector, Boolean>> data =
                this.createOverlappingData(10);
            final SequentialMinimalOptimization<Vector> instance =
                new SequentialMinimalOptimization<Vector>(
                    new LinearKernel(), this.random);
            instance.setMaxPenalty(maxPenalty);
            final KernelBinaryCategorizer<Vector, DefaultWeightedValue<Vector>>
                result = instance.learn(data);

            boolean allAtBounds = true;
            for (DefaultWeightedValue<Vector> support : result.getExamples())
            {
                allAtBounds &= Math.abs(support.getWeight()) == maxPenalty;
            }
            if (allAtBounds)
            {
                count++;
                this.assertOptimal(data, result, maxPenalty,
                    2.0 * instance.getErrorTolerance());
            }
        }

        // Make sure that the case was tested.
        assertTrue("" + count, count >= 10);
    }

    /**
     * Tests that the kernel cache doesn't change what is learned, whether it
     * holds every value or has to evict some.
     */
    public void testLearnWithKernelCache()
    {
        final ArrayList<InputOutputPair<Vector, Boolean>> data =
            this.createOverlappingData(60);
        final KernelBinaryCategorizer<Vector, ?> expected =
            this.learnWithKernelCache(data, 0);
        for (int kernelCacheSize : new int[] {2, 100, 10000})
        {
            final KernelBinaryCategorizer<Vector, ?> actual =
                this.learnWithKernelCache(data, kernelCacheSize);
            assertEquals(expected.getBias(), actual.getBias(), 0.0);
            assertEquals(expected.getExamples().size(),
                actual.getExamples().size());
            for (InputOutputPair<Vector, Boolean> example : data)
            {
                assertEquals(expected.evaluateAsDouble(example.getInput()),
                    actual.evaluateAsDouble(example.getInput()), 0.0);
            }
        }
    }

    /**
     * Asserts that a categorizer is the optimum for the data, by checking the
     * Karush-Kuhn-Tucker conditions. For the margin y * f(x) of each example
     * they are:
     *
     *     weight = 0          margin >= 1
     *     0 < weight < C      margin == 1
     *     weight = C          margin <= 1
     *
     * @param   data
     *      The data it was learned from.
     * @param   categorizer
     *      The categorizer to check.
     * @param   maxPenalty
     *      The maximum penalty (C) it was learned with.
     * @param   tolerance
     *      The tolerance for the margins.
     */
    private void assertOptimal(
        final ArrayList<InputOutputPair<Vector, Boolean>> data,
        final KernelBinaryCategorizer<Vector, DefaultWeightedValue<Vector>> categorizer,
        final double maxPenalty,
        final double tolerance)
    {
        final IdentityHashMap<Vector, Double> weights =
            new IdentityHashMap<Vector, Double>();
        double sum = 0.0;
        for (DefaultWeightedValue<Vector> support : categorizer.getExamples())
        {
            weights.put(support.getValue(), Math.abs(support.getWeight()));
            sum += support.getWeight();
        }
        assertEquals(0.0, sum, 1.0e-6);

        for (InputOutputPair<Vector, Boolean> example : data)
        {
            final double output =
                categorizer.evaluateAsDouble(example.getInput());
            final double margin = example.getOutput() ? output : -output;
            final Double weight = weights.get(example.getInput());
            if (weight == null)
            {
                assertTrue("" + margin, margin >= 1.0 - tolerance);
            }
            else if (weight < maxPenalty)
            {
                assertEquals(1.0, margin, tolerance);
            }
            else
            {
                assertEquals(maxPenalty, weight, 0.0);
                assertTrue("" + margin, margin <= 1.0 + tolerance);
            }
        }
    }

    /**
     * Learns with the given kernel cache size and a new random number
     * generator, so that each call makes the same choices.
     *
     * @param   data
     *      The data to learn from.
     * @param   kernelCacheSize
     *      The kernel cache size.
     * @return
     *      The learned categorizer.
     */
    private KernelBinaryCategorizer<Vector, ?> learnWithKernelCache(
        final ArrayList<InputOutputPair<Vector, Boolean>> data,
        final int kernelCacheSize)
    {
        final SequentialMinimalOptimization<Vector> instance =
            new SequentialMinimalOptimization<Vector>(
                new RadialBasisKernel(1.0), new Random(1));
        instance.setMaxPenalty(1.0);
        instance.setKernelCacheSize(kernelCacheSize);
        return instance.learn(data);
    }

    /**
     * Tests learning with more examples than an int can count pairs of.
     */
    public void testLearnManyExamples()
    {
        final int count = 46341;
        assertTrue(count * count < 0);
        final Vector input = new Vector2(1.0, 0.0);
        final ArrayList<InputOutputPair<Vector, Boolean>> data =
            new ArrayList<InputOutputPair<Vector, Boolean>>(count);
        for (int i = 0; i < count; i++)
        {
            data.add(DefaultInputOutputPair.create(input, i % 2 == 0));
        }

        final SequentialMinimalOptimization<Vector> instance =
            new SequentialMinimalOptimization<Vector>(
                new LinearKernel(), this.random);
        instance.setMaxIterations(1);
        assertNotNull(instance.learn(data));
    }

    /**
     * Tests learning from data it cannot learn from.
     */
    public void testLearnBadData()
    {
        final SequentialMinimalOptimization<Vector> instance =
            new SequentialMinimalOptimization<Vector>(
                new LinearKernel(), this.random);
        assertNull(instance.learn(null));

        final ArrayList<InputOutputPair<Vector, Boolean>> data =
            new ArrayList<InputOutputPair<Vector, Boolean>>();
        assertNull(instance.learn(data));
        data.add(null);
        assertNull(instance.learn(data));

        data.add(DefaultInputOutputPair.create(
            (Vector) new Vector2(1.0, 0.0), true));
        boolean exceptionThrown = false;
        try
        {
            instance.learn(data);
        }
        catch (IllegalArgumentException e)
        {
            exceptionThrown = true;
        }
        finally
        {
            assertTrue(exceptionThrown);
        }
    }

    /**
     * Creates two-dimensional data with a Gaussian for each category, close
     * enough that they overlap.
     *
     * @param   count
     *      The number of examples to create.
     * @return
     *      The examples, half in each category.
     */
    private ArrayList<InputOutputPair<Vector, Boolean>> createOverlappingData(
        final int count)
    {
        final ArrayList<InputOutputPair<Vector, Boolean>> result =
            new ArrayList<InputOutputPair<Vector, Boolean>>(count);
        for (int i = 0; i < count; i++)
        {
            final boolean category = i % 2 == 0;
            final double center = category ? 0.5 : -0.5;
            final Vector input = new Vector2(
                center + this.random.nextGaussian(),
                center + this.random.nextGaussian());
            result.add(DefaultInputOutputPair.create(input, category));
        }
        return result;
    }

    /**
     * Test of getMaxPenalty method, of class SequentialMinimalOptimization.
     */
    public void testGetMaxPenalty()
    {
        this.testSetMaxPenalty();
    }

    /**
     * Test of setMaxPenalty method, of class SequentialMinimalOptimization.
     */
    public void testSetMaxPenalty()
    {
        final SequentialMinimalOptimization<Vector> instance =
            new SequentialMinimalOptimization<Vector>();
        assertEquals(SequentialMinimalOptimization.DEFAULT_MAX_PENALTY,
            instance.getMaxPenalty(), 0.0);

        double maxPenalty = 0.0;
        for (double goodValue : new double[] {0.1, 100.0, Double.POSITIVE_INFINITY})
        {
            maxPenalty = goodValue;
            instance.setMaxPenalty(maxPenalty);
            assertEquals(maxPenalty, instance.getMaxPenalty(), 0.0);
        }

        for (double badValue : new double[] {0.0, -1.0, Double.NaN})
        {
            boolean exceptionThrown = false;
            try
            {
                instance.setMaxPenalty(badValue);
            }
            catch (IllegalArgumentException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                assertTrue(exceptionThrown);
            }
            assertEquals(maxPenalty, instance.getMaxPenalty(), 0.0);
        }
    }

    /**
     * Test of getErrorTolerance method, of class SequentialMinimalOptimization.
     */
    public void testGetErrorTolerance()
    {
        this.testSetErrorTolerance();
    }

    /**
     * Test of setErrorTolerance method, of class SequentialMinimalOptimization.
     */
    public void testSetErrorTolerance()
    {
        final SequentialMinimalOptimization<Vector> instance =
            new SequentialMinimalOptimization<Vector>();
        assertEquals(SequentialMinimalOptimization.DEFAULT_ERROR_TOLERANCE,
            instance.getErrorTolerance(), 0.0);

        double errorTolerance = 0.0;
        for (double goodValue : new double[] {0.0, 0.1})
        {
            errorTolerance = goodValue;
            instance.setErrorTolerance(errorTolerance);
            assertEquals(errorTolerance, instance.getErrorTolerance(), 0.0);
        }

        for (double badValue : new double[] {-0.1, Double.NaN})
        {
            boolean exceptionThrown = false;
            try
            {
                instance.setErrorTolerance(badValue);
            }
            catch (IllegalArgumentException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                assertTrue(exceptionThrown);
            }
            assertEquals(errorTolerance, instance.getErrorTolerance(), 0.0);
        }
    }

    /**
     * Test of getEffectiveZero method, of class SequentialMinimalOptimization.
     */
    public void testGetEffectiveZero()
    {
        this.testSetEffectiveZero();
    }

    /**
     * Test of setEffectiveZero method, of class SequentialMinimalOptimization.
     */
    public void testSetEffectiveZero()
    {
        final SequentialMinimalOptimization<Vector> instance =
            new SequentialMinimalOptimization<Vector>();
        assertEquals(SequentialMinimalOptimization.DEFAULT_EFFECTIVE_ZERO,
            instance.getEffectiveZero(), 0.0);

        double effectiveZero = 0.0;
        for (double goodValue : new double[] {0.0, 0.1})
        {
            effectiveZero = goodValue;
            instance.setEffectiveZero(effectiveZero);
            assertEquals(effectiveZero, instance.getEffectiveZero(), 0.0);
        }

        for (double badValue : new double[] {-0.1, Double.NaN})
        {
            boolean exceptionThrown = false;
            try
            {
                instance.setEffectiveZero(badValue);
            }
            catch (IllegalArgumentException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                assertTrue(exceptionThrown);
            }
            assertEquals(effectiveZero, instance.getEffectiveZero(), 0.0);
        }
    }

    /**
     * Test of getKernelCacheSize method, of class SequentialMinimalOptimization.
     */
    public void testGetKernelCacheSize()
    {
        this.testSetKernelCacheSize();
    }

    /**
     * Test of setKernelCacheSize method, of class SequentialMinimalOptimization.
     */
    public void testSetKernelCacheSize()
    {
        final SequentialMinimalOptimization<Vector> instance =
            new SequentialMinimalOptimization<Vector>();
        assertEquals(SequentialMinimalOptimization.DEFAULT_KERNEL_CACHE_SIZE,
            instance.getKernelCacheSize());

        int kernelCacheSize = 0;
        for (int goodValue : new int[] {0, 10})
        {
            kernelCacheSize = goodValue;
            instance.setKernelCacheSize(kernelCacheSize);
            assertEquals(kernelCacheSize, instance.getKernelCacheSize());
        }

        for (int badValue : new int[] {-1})
        {
            boolean exceptionThrown = false;
            try
            {
                instance.setKernelCacheSize(badValue);
            }
            catch (IllegalArgumentException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                assertTrue(exceptionThrown);
            }
            assertEquals(kernelCacheSize, instance.getKernelCacheSize());
        }
    }

}
