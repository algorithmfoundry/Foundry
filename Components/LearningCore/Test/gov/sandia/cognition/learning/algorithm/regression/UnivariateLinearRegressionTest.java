/*
 * File:            UnivariateLinearRegressionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 * 
 * Copyright 2011 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.regression;

import gov.sandia.cognition.learning.data.DefaultWeightedInputOutputPair;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.scalar.LinearFunction;
import gov.sandia.cognition.math.UnivariateStatisticsUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class UnivariateLinearRegression.
 *
 * @author  Justin Basilico
 * @since   3.3.3
 */
public class UnivariateLinearRegressionTest
{
    /** The tolerance for rounding error. */
    public static final double EPSILON = 1e-10;

    /** Random number generator. */
    protected Random random = new Random(211);

    /**
     * Creates a new test.
     */
    public UnivariateLinearRegressionTest()
    {
        super();
    }

    /**
     * Test of constructors of class UnivariateLinearRegression.
     */
    @Test
    public void testConstructors()
    {
        UnivariateLinearRegression instance = new UnivariateLinearRegression();
        assertNotNull(instance);
    }

    /**
     * Test of learn method, of class UnivariateLinearRegression.
     */
    @Test
    public void testLearn()
    {
        UnivariateLinearRegression instance = new UnivariateLinearRegression();

        Collection<InputOutputPair<Double, Double>> data = new LinkedList<InputOutputPair<Double, Double>>();

        // Empty should be 0x+0
        LinearFunction result = instance.learn(data);
        assertEquals(0.0, result.getOffset(), 0.0);
        assertEquals(0.0, result.getSlope(), 0.0);

        // One data point should have b=x
        data.add(DefaultInputOutputPair.create(4.0, 7.0));
        result = instance.learn(data);
        assertEquals(7.0, result.getOffset(), 0.0);
        assertEquals(0.0, result.getSlope(), 0.0);

        // Duplicate first data point.
        data.add(DefaultInputOutputPair.create(4.0, 7.0));
        result = instance.learn(data);
        assertEquals(7.0, result.getOffset(), 0.0);
        assertEquals(0.0, result.getSlope(), 0.0);

        // Now here is a real function.
        data.add(DefaultInputOutputPair.create(5.0, 6.0));
        result = instance.learn(data);
        assertEquals(11.0, result.getOffset(), 0.0);
        assertEquals(-1.0, result.getSlope(), 0.0);

        data.add(DefaultInputOutputPair.create(0.5, 10.5));
        result = instance.learn(data);
        assertEquals(11.0, result.getOffset(), 0.0);
        assertEquals(-1.0, result.getSlope(), 0.0);

        // Generate some random functions and put random data through them.
        double epsilon = 1e-10;
        for (int i = 0; i < 10; i++)
        {
            LinearFunction f = new LinearFunction(random.nextDouble(),
                random.nextDouble());

            data.clear();
            int pointCount = random.nextInt(100) + 1;
            for (int j = 0; j < pointCount; j++)
            {
                double x = 1000.0 * random.nextDouble();
                double y = f.evaluate(x);
                data.add(DefaultInputOutputPair.create(x, y));
            }

            result = instance.learn(data);

            assertEquals(f.getOffset(), result.getOffset(), epsilon);
            assertEquals(f.getSlope(), result.getSlope(), epsilon);
        }

        // Now do random weights too.
        for (int i = 0; i < 10; i++)
        {
            LinearFunction f = new LinearFunction(random.nextDouble(),
                random.nextDouble());

            data.clear();
            int pointCount = random.nextInt(100) + 1;
            for (int j = 0; j < pointCount; j++)
            {
                double weight = 10.0 * random.nextDouble();
                double x = 1000.0 * random.nextDouble();
                double y = f.evaluate(x);
                data.add(DefaultWeightedInputOutputPair.create(x, y, weight));
            }

            result = instance.learn(data);

            assertEquals(f.getOffset(), result.getOffset(), epsilon);
            assertEquals(f.getSlope(), result.getSlope(), epsilon);
        }

        for (int i = 0; i < 10; i++)
        {
            double noisyness = random.nextDouble();
            LinearFunction f = new LinearFunction(random.nextDouble(), random.nextDouble());

            data.clear();
            int pointCount = random.nextInt(100) + 1;
            for (int j = 0; j < pointCount; j++)
            {
                double noise = random.nextGaussian();
                double x = 1000.0 * noisyness * random.nextDouble();
                double y = f.evaluate(x) + noise;
                data.add(DefaultInputOutputPair.create(x, y));
            }

            result = instance.learn(data);

            assertEquals(f.getOffset(), result.getOffset(), noisyness);
            assertEquals(f.getSlope(), result.getSlope(), noisyness);
        }
    }

    /**
     * Tests that learn gives a slope of zero when all the inputs are the same,
     * even when computing their mean could round it to a different value.
     */
    @Test
    public void testLearnIdenticalInputs()
    {
        final UnivariateLinearRegression instance =
            new UnivariateLinearRegression();

        final Collection<InputOutputPair<Double, Double>> data =
            new LinkedList<>();
        data.add(DefaultInputOutputPair.create(0.1, 1.0));
        data.add(DefaultInputOutputPair.create(0.1, 2.0));
        data.add(DefaultInputOutputPair.create(0.1, 4.0));
        LinearFunction result = instance.learn(data);
        assertEquals(0.0, result.getSlope(), 0.0);
        assertEquals(7.0 / 3.0, result.getOffset(), EPSILON);

        for (int i = 0; i < 100; i++)
        {
            final double input = 100.0 * this.random.nextGaussian();
            data.clear();
            for (int j = 0; j < 20; j++)
            {
                data.add(DefaultWeightedInputOutputPair.create(input,
                    this.random.nextGaussian(), this.random.nextDouble()));
            }
            assertEquals(0.0, instance.learn(data).getSlope(), 0.0);
        }
    }

    /**
     * Tests that learn counts each example by the absolute value of its weight
     * and ignores examples with a weight of zero.
     */
    @Test
    public void testLearnWeights()
    {
        final UnivariateLinearRegression instance =
            new UnivariateLinearRegression();

        // Repeat examples to get the expected result without using weights.
        final LinearFunction expected = UnivariateLinearRegression.learn(
            new double[] {1.0, 1.0, 2.0, 4.0, 4.0, 4.0},
            new double[] {3.0, 3.0, 1.0, 5.0, 5.0, 5.0});

        final Collection<InputOutputPair<Double, Double>> data =
            new LinkedList<>();
        data.add(DefaultWeightedInputOutputPair.create(
            Double.NaN, Double.POSITIVE_INFINITY, 0.0));
        data.add(DefaultWeightedInputOutputPair.create(1.0, 3.0, 2.0));
        data.add(DefaultInputOutputPair.create(2.0, 1.0));
        data.add(DefaultWeightedInputOutputPair.create(4.0, 5.0, -3.0));
        assertFunctionEquals(expected, instance.learn(data));

        // With only weights of zero it is the same as having no data.
        data.clear();
        data.add(DefaultWeightedInputOutputPair.create(1.0, 3.0, 0.0));
        data.add(DefaultWeightedInputOutputPair.create(2.0, 4.0, 0.0));
        final LinearFunction result = instance.learn(data);
        assertEquals(0.0, result.getSlope(), 0.0);
        assertEquals(0.0, result.getOffset(), 0.0);
    }

    /**
     * Tests that learn gives NaN when an example that counts has a NaN.
     */
    @Test
    public void testLearnNaN()
    {
        final LinearFunction result = UnivariateLinearRegression.learn(
            new double[] {1.0, Double.NaN, 3.0},
            new double[] {1.0, 2.0, 3.0});
        assertTrue(Double.isNaN(result.getSlope()));
        assertTrue(Double.isNaN(result.getOffset()));
    }

    /**
     * Test of static learn method, of class UnivariateLinearRegression.
     */
    @Test
    public void testLearnArrays()
    {
        // No data.
        LinearFunction result = UnivariateLinearRegression.learn(
            new double[0], new double[0]);
        assertEquals(0.0, result.getSlope(), 0.0);
        assertEquals(0.0, result.getOffset(), 0.0);

        // One example.
        result = UnivariateLinearRegression.learn(
            new double[] {4.0}, new double[] {7.0});
        assertEquals(0.0, result.getSlope(), 0.0);
        assertEquals(7.0, result.getOffset(), 0.0);

        // The means are 2.5 and 3.5, so the slope is 7 / 5.
        result = UnivariateLinearRegression.learn(
            new double[] {1.0, 2.0, 3.0, 4.0},
            new double[] {1.0, 4.0, 3.0, 6.0});
        assertEquals(1.4, result.getSlope(), EPSILON);
        assertEquals(0.0, result.getOffset(), EPSILON);

        // The arrays must match and exist.
        final double[][][] badArguments = {
            {{1.0, 2.0}, {1.0}},
            {{1.0}, {1.0, 2.0}},
            {null, {1.0}},
            {{1.0}, null}};
        for (final double[][] bad : badArguments)
        {
            boolean exceptionThrown = false;
            try
            {
                UnivariateLinearRegression.learn(bad[0], bad[1]);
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
    }

    /**
     * Tests learn on inputs that are very large compared to their spread.
     */
    @Test
    public void testLearnLargeInputs()
    {
        final LinearFunction result = UnivariateLinearRegression.learn(
            new double[] {1e9 + 4.0, 1e9 + 7.0, 1e9 + 13.0, 1e9 + 16.0},
            new double[] {8.0, 14.0, 26.0, 32.0});
        assertEquals(2.0, result.getSlope(), EPSILON);
    }

    /**
     * Test of class UnivariateLinearRegression.IncrementalEstimator.
     */
    @Test
    public void testIncrementalEstimator()
    {
        final UnivariateLinearRegression batch =
            new UnivariateLinearRegression();
        final UnivariateLinearRegression.IncrementalEstimator instance =
            new UnivariateLinearRegression.IncrementalEstimator();

        final UnivariateLinearRegression.SufficientStatistic statistic =
            instance.createInitialLearnedObject();
        assertEquals(0, statistic.getCount());
        assertNotSame(statistic, instance.createInitialLearnedObject());

        // It should match the batch learner after every example.
        final List<InputOutputPair<Double, Double>> data =
            this.createWeightedData(50);
        for (int i = 0; i < data.size(); i++)
        {
            instance.update(statistic, data.get(i));
            final LinearFunction expected = batch.learn(data.subList(0, i + 1));
            final LinearFunction result = statistic.create();
            assertEquals(expected.getSlope(), result.getSlope(), 0.0);
            assertEquals(expected.getOffset(), result.getOffset(), 0.0);
        }
        assertEquals(data.size(), statistic.getCount());

        // It should also match when given all of the data at once.
        assertFunctionEquals(batch.learn(data), instance.learn(data).create());
    }

    /**
     * Test of constructors of class
     * UnivariateLinearRegression.SufficientStatistic.
     */
    @Test
    public void testSufficientStatisticConstructors()
    {
        final UnivariateLinearRegression.SufficientStatistic instance =
            new UnivariateLinearRegression.SufficientStatistic();
        assertEquals(0, instance.getCount());
        assertEquals(0.0, instance.getWeightSum(), 0.0);
        assertEquals(0.0, instance.getInputMean(), 0.0);
        assertEquals(0.0, instance.getOutputMean(), 0.0);
        assertEquals(0.0, instance.getInputSumSquaredDifferences(), 0.0);
        assertEquals(0.0, instance.getOutputSumSquaredDifferences(), 0.0);
        assertEquals(0.0, instance.getSumDifferenceProducts(), 0.0);
        assertEquals(0.0, instance.create().getSlope(), 0.0);
        assertEquals(0.0, instance.create().getOffset(), 0.0);
    }

    /**
     * Test of clone method, of class
     * UnivariateLinearRegression.SufficientStatistic.
     */
    @Test
    public void testSufficientStatisticClone()
    {
        final UnivariateLinearRegression.SufficientStatistic instance =
            new UnivariateLinearRegression.SufficientStatistic();
        instance.update(1.0, 2.0);
        final UnivariateLinearRegression.SufficientStatistic clone =
            instance.clone();
        assertNotSame(instance, clone);
        clone.update(3.0, 8.0);
        assertEquals(1, instance.getCount());
        assertEquals(1.0, instance.getInputMean(), 0.0);
        assertEquals(2, clone.getCount());
        assertEquals(3.0, clone.create().getSlope(), EPSILON);
    }

    /**
     * Test of update methods, of class
     * UnivariateLinearRegression.SufficientStatistic.
     */
    @Test
    public void testSufficientStatisticUpdate()
    {
        final UnivariateLinearRegression.SufficientStatistic instance =
            new UnivariateLinearRegression.SufficientStatistic();
        instance.update(1.0, 2.0);
        instance.update(4.0, 5.0, -2.0);
        instance.update(DefaultWeightedInputOutputPair.create(5.0, 0.0, 1.0));

        // An example with a weight of zero is counted, but has no effect.
        instance.update(100.0, 100.0, 0.0);

        assertEquals(4, instance.getCount());
        assertEquals(4.0, instance.getWeightSum(), 0.0);
        assertEquals(3.5, instance.getInputMean(), EPSILON);
        assertEquals(3.0, instance.getOutputMean(), EPSILON);
        assertEquals(9.0, instance.getInputSumSquaredDifferences(), EPSILON);
        assertEquals(18.0, instance.getOutputSumSquaredDifferences(), EPSILON);
        assertEquals(0.0, instance.getSumDifferenceProducts(), EPSILON);

        // The function given to create is changed to the result.
        final LinearFunction result = new LinearFunction(10.0, 20.0);
        instance.create(result);
        assertEquals(0.0, result.getSlope(), EPSILON);
        assertEquals(3.0, result.getOffset(), EPSILON);
    }

    /**
     * Test of getCorrelation method, of class
     * UnivariateLinearRegression.SufficientStatistic.
     */
    @Test
    public void testSufficientStatisticGetCorrelation()
    {
        final UnivariateLinearRegression.SufficientStatistic instance =
            new UnivariateLinearRegression.SufficientStatistic();
        assertEquals(1.0, instance.getCorrelation(), 0.0);

        // It is one when the inputs or the outputs are all the same.
        instance.update(1.0, 2.0);
        assertEquals(1.0, instance.getCorrelation(), 0.0);
        instance.update(3.0, 2.0);
        assertEquals(1.0, instance.getCorrelation(), 0.0);

        // A decreasing line.
        final UnivariateLinearRegression.SufficientStatistic line =
            new UnivariateLinearRegression.SufficientStatistic();
        line.update(1.0, 5.0);
        line.update(2.0, 3.0);
        line.update(4.0, -1.0);
        assertEquals(-1.0, line.getCorrelation(), EPSILON);

        // A weight counts the same as repeating the example.
        final UnivariateLinearRegression.SufficientStatistic weighted =
            new UnivariateLinearRegression.SufficientStatistic();
        final List<Double> inputs = new ArrayList<>();
        final List<Double> outputs = new ArrayList<>();
        for (int i = 0; i < 20; i++)
        {
            final double input = this.random.nextGaussian();
            final double output = input + this.random.nextGaussian();
            final int weight = i % 4;
            weighted.update(input, output, weight);
            for (int j = 0; j < weight; j++)
            {
                inputs.add(input);
                outputs.add(output);
            }
        }
        assertEquals(
            UnivariateStatisticsUtil.computeCorrelation(inputs, outputs),
            weighted.getCorrelation(), EPSILON);
    }

    /**
     * Test of plus and plusEquals methods, of class
     * UnivariateLinearRegression.SufficientStatistic.
     */
    @Test
    public void testSufficientStatisticPlus()
    {
        final List<InputOutputPair<Double, Double>> data =
            this.createWeightedData(30);
        final UnivariateLinearRegression.SufficientStatistic expected =
            new UnivariateLinearRegression.SufficientStatistic();
        expected.update(data);

        // Splitting at the ends combines with an empty statistic.
        for (int split = 0; split <= data.size(); split++)
        {
            final UnivariateLinearRegression.SufficientStatistic first =
                new UnivariateLinearRegression.SufficientStatistic();
            first.update(data.subList(0, split));
            final UnivariateLinearRegression.SufficientStatistic second =
                new UnivariateLinearRegression.SufficientStatistic();
            second.update(data.subList(split, data.size()));

            final UnivariateLinearRegression.SufficientStatistic result =
                first.plus(second);
            assertNotSame(first, result);
            assertEquals(split, first.getCount());
            assertStatisticEquals(expected, result);

            first.plusEquals(second);
            assertStatisticEquals(expected, first);
            assertEquals(data.size() - split, second.getCount());
        }

        // Adding a statistic to itself doubles the weight of each example.
        final UnivariateLinearRegression.SufficientStatistic doubled =
            expected.clone();
        doubled.plusEquals(doubled);
        assertEquals(2 * expected.getCount(), doubled.getCount());
        assertEquals(2.0 * expected.getWeightSum(), doubled.getWeightSum(),
            EPSILON);
        assertFunctionEquals(expected.create(), doubled.create());

        // Two empty statistics are still empty.
        final UnivariateLinearRegression.SufficientStatistic empty =
            new UnivariateLinearRegression.SufficientStatistic();
        assertStatisticEquals(empty, empty.plus(empty));
    }

    /**
     * Creates random data with positive and negative weights.
     *
     * @param   count
     *      The number of examples to create.
     * @return
     *      The random data.
     */
    private List<InputOutputPair<Double, Double>> createWeightedData(
        final int count)
    {
        final List<InputOutputPair<Double, Double>> result =
            new ArrayList<>(count);
        for (int i = 0; i < count; i++)
        {
            final double input = 10.0 * this.random.nextGaussian();
            final double output =
                3.0 * input - 2.0 + this.random.nextGaussian();
            result.add(DefaultWeightedInputOutputPair.create(
                input, output, this.random.nextGaussian()));
        }
        return result;
    }

    /**
     * Asserts that two linear functions are equal up to rounding.
     *
     * @param   expected
     *      The expected function.
     * @param   actual
     *      The actual function.
     */
    private static void assertFunctionEquals(
        final LinearFunction expected,
        final LinearFunction actual)
    {
        assertEquals(expected.getSlope(), actual.getSlope(), EPSILON);
        assertEquals(expected.getOffset(), actual.getOffset(), EPSILON);
    }

    /**
     * Asserts that two statistics are equal up to rounding.
     *
     * @param   expected
     *      The expected statistic.
     * @param   actual
     *      The actual statistic.
     */
    private static void assertStatisticEquals(
        final UnivariateLinearRegression.SufficientStatistic expected,
        final UnivariateLinearRegression.SufficientStatistic actual)
    {
        assertEquals(expected.getCount(), actual.getCount());
        assertEquals(expected.getWeightSum(), actual.getWeightSum(), EPSILON);
        assertEquals(expected.getInputMean(), actual.getInputMean(), EPSILON);
        assertEquals(expected.getOutputMean(), actual.getOutputMean(), EPSILON);
        assertEquals(expected.getInputSumSquaredDifferences(),
            actual.getInputSumSquaredDifferences(), EPSILON);
        // These can be large, so allow for more rounding.
        assertEquals(expected.getOutputSumSquaredDifferences(),
            actual.getOutputSumSquaredDifferences(), EPSILON
            * Math.max(1.0, expected.getOutputSumSquaredDifferences()));
        assertEquals(expected.getCorrelation(), actual.getCorrelation(),
            EPSILON);
        assertEquals(expected.getSumDifferenceProducts(),
            actual.getSumDifferenceProducts(), EPSILON);
        assertFunctionEquals(expected.create(), actual.create());
    }

}
