/*
 * File:                VectorNaiveBayesCategorizerTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry Learning Core
 *
 * Copyright November 24, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. Export
 * of this program may require a license from the United States Government.
 */

package gov.sandia.cognition.learning.algorithm.bayes;

import gov.sandia.cognition.learning.algorithm.IncrementalLearner;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.DefaultWeightedValueDiscriminant;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.math.matrix.mtj.Vector3;
import gov.sandia.cognition.statistics.DataDistribution;
import gov.sandia.cognition.statistics.distribution.DefaultDataDistribution;
import gov.sandia.cognition.statistics.distribution.UnivariateGaussian;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import junit.framework.TestCase;

/**
 * Unit tests for class VectorNaiveBayesCategorizer.
 *
 * @author  Justin Basilico
 * @since   3.1
 */
public class VectorNaiveBayesCategorizerTest
    extends TestCase
{

    /**
     * Creates a new test.
     *
     * @param   testName
     *      The test name.
     */
    public VectorNaiveBayesCategorizerTest(
        final String testName)
    {
        super(testName);
    }

    /**
     * Test of constructors for class VectorNaiveBayesCategorizer.
     */
    public void testConstructors()
    {
        VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> instance = new VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF>();
        assertEquals( 0.0, instance.getPriors().getTotal(), 0.0 );
        assertTrue(instance.getConditionals().isEmpty());

        DataDistribution<String> priors = new DefaultDataDistribution<String>();
        Map<String, List<UnivariateGaussian.PDF>> conditionals =
            new LinkedHashMap<String, List<UnivariateGaussian.PDF>>();
        instance = new VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF>(priors, conditionals);
        assertSame(priors, instance.getPriors());
        assertSame(conditionals, instance.getConditionals());
    }

    /**
     * Test of clone method, of class VectorNaiveBayesCategorizer.
     */
    public void testClone()
    {
        VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> instance = new VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF>();
        VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> clone = instance.clone();
        assertNotSame(instance.getPriors(), clone.getPriors());
        assertNotSame(instance.getConditionals(), clone.getConditionals());
    }

    /**
     * Test of evaluate method, of class VectorNaiveBayesCategorizer.
     */
    public void testEvaluate()
    {
        Vector2 input = new Vector2(1, 2);
        VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> instance = new VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF>();
        assertNull(instance.evaluate(input));

        instance.getPriors().increment("a", 3);
        instance.getConditionals().put("a", new ArrayList<UnivariateGaussian.PDF>());
        instance.getConditionals().get("a").add(new UnivariateGaussian.PDF(3.0, 10.0));
        instance.getConditionals().get("a").add(new UnivariateGaussian.PDF(5.0, 1.0));
        assertEquals("a", instance.evaluate(input));

        instance.getPriors().increment("b", 2);
        instance.getConditionals().put("b", new ArrayList<UnivariateGaussian.PDF>());
        instance.getConditionals().get("b").add(new UnivariateGaussian.PDF(0.0, 1.0));
        instance.getConditionals().get("b").add(new UnivariateGaussian.PDF(1.0, 1.0));
        assertEquals("b", instance.evaluate(input));

    }

    /**
     * Test of getCategories method, of class VectorNaiveBayesCategorizer.
     */
    public void testGetCategories()
    {
        VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> instance = new VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF>();
        assertTrue(instance.getCategories().isEmpty());

        instance.getPriors().increment("a", 1);
        instance.getConditionals().put("a", new ArrayList<UnivariateGaussian.PDF>());
        assertEquals(1, instance.getCategories().size());
        assertTrue(instance.getCategories().contains("a"));

        instance.getPriors().increment("b", 1);
        instance.getConditionals().put("b", new ArrayList<UnivariateGaussian.PDF>());
        assertEquals(2, instance.getCategories().size());
        assertTrue(instance.getCategories().contains("a"));
        assertTrue(instance.getCategories().contains("b"));
    }

    /**
     * Test of getInputDimensionality method, of class VectorNaiveBayesCategorizer.
     */
    public void testGetInputDimensionality()
    {
        VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> instance = new VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF>();
        assertEquals(0, instance.getInputDimensionality());

        instance.getPriors().increment("a", 1);
        instance.getConditionals().put("a", new ArrayList<UnivariateGaussian.PDF>());
        assertEquals(0, instance.getInputDimensionality());

        instance.getConditionals().get("a").add(new UnivariateGaussian.PDF());
        assertEquals(1, instance.getInputDimensionality());

        instance.getConditionals().get("a").add(new UnivariateGaussian.PDF());
        assertEquals(2, instance.getInputDimensionality());
    }

    /**
     * Test of getPriors method, of class VectorNaiveBayesCategorizer.
     */
    public void testGetPriors()
    {
        this.testSetPriors();
    }

    /**
     * Test of setPriors method, of class VectorNaiveBayesCategorizer.
     */
    public void testSetPriors()
    {
        VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> instance = new VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF>();
        assertEquals( 0.0, instance.getPriors().getTotal(), 0.0 );

        DataDistribution<String> priors = new DefaultDataDistribution<String>();
        instance.setPriors(priors);
        assertSame(priors, instance.getPriors());

        priors = null;
        instance.setPriors(priors);
        assertSame(priors, instance.getPriors());

        priors = new DefaultDataDistribution<String>();
        instance.setPriors(priors);
        assertSame(priors, instance.getPriors());
    }

    /**
     * Test of getConditionals method, of class VectorNaiveBayesCategorizer.
     */
    public void testGetConditionals()
    {
        this.testSetConditionals();
    }

    /**
     * Test of setConditionals method, of class VectorNaiveBayesCategorizer.
     */
    public void testSetConditionals()
    {
        VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> instance = new VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF>();
        assertTrue(instance.getConditionals().isEmpty());

        Map<String, List<UnivariateGaussian.PDF>> conditionals =
            new LinkedHashMap<String, List<UnivariateGaussian.PDF>>();
        instance.setConditionals(conditionals);
        assertSame(conditionals, instance.getConditionals());

        conditionals = null;
        instance.setConditionals(conditionals);
        assertSame(conditionals, instance.getConditionals());

        conditionals = new LinkedHashMap<String, List<UnivariateGaussian.PDF>>();
        instance.setConditionals(conditionals);
        assertSame(conditionals, instance.getConditionals());
    }

    /**
     * Test of the VectorNaiveBayesCategorizer.Learner class.
     */
    public void testLearner()
    {
        VectorNaiveBayesCategorizer.Learner<String, UnivariateGaussian.PDF> learner =
            new VectorNaiveBayesCategorizer.Learner<String, UnivariateGaussian.PDF>(
                new UnivariateGaussian.MaximumLikelihoodEstimator());

        ArrayList<InputOutputPair<Vector3, String>> data =
            new ArrayList<InputOutputPair<Vector3, String>>();

        data.add(DefaultInputOutputPair.create(new Vector3(-1.0, 0.0, 3.0), "a"));
        data.add(DefaultInputOutputPair.create(new Vector3(2.0, 1.0, 9.0), "b"));
        data.add(DefaultInputOutputPair.create(new Vector3(4.0, 0.0, 9.2), "b"));
        data.add(DefaultInputOutputPair.create(new Vector3(-5.0, 1.0, 2.0), "a"));
        data.add(DefaultInputOutputPair.create(new Vector3(-7.0, 1.0, 3.0), "a"));

        VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> instance = learner.learn(data);
        assertEquals(2, instance.getCategories().size());
        assertTrue(instance.getCategories().contains("a"));
        assertTrue(instance.getCategories().contains("b"));
        assertEquals(3.0, instance.getPriors().get("a"));
        assertEquals(2.0, instance.getPriors().get("b"));
        assertEquals(5.0, instance.getPriors().getTotal());
        assertEquals(2, instance.getConditionals().size());
        assertEquals(3, instance.getConditionals().get("a").size());
        assertEquals(3, instance.getConditionals().get("b").size());
        assertEquals(3, instance.getInputDimensionality());
        
        for (InputOutputPair<Vector3, String> example : data)
        {
            assertEquals(example.getOutput(), instance.evaluate(example.getInput()));
        }
    }

    /**
     * Test of evaluateWithDiscriminant method, of class
     * VectorNaiveBayesCategorizer.
     */
    public void testEvaluateWithDiscriminant()
    {
        final VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> instance =
            new VectorNaiveBayesCategorizer.BatchGaussianLearner<String>()
                .learn(this.createData());
        for (final InputOutputPair<Vector3, String> example
            : this.createData())
        {
            final Vector3 input = example.getInput();
            final double posteriorA = instance.computePosterior(input, "a");
            final double posteriorB = instance.computePosterior(input, "b");
            final double expected = Math.log(
                Math.max(posteriorA, posteriorB) / (posteriorA + posteriorB));

            final DefaultWeightedValueDiscriminant<String> result =
                instance.evaluateWithDiscriminant(input);
            assertEquals(instance.evaluate(input), result.getValue());
            assertEquals(expected, result.getDiscriminant(), 1.0e-10);
        }
    }

    /**
     * Test of the VectorNaiveBayesCategorizer.BatchGaussianLearner class.
     */
    public void testBatchGaussianLearner()
    {
        final VectorNaiveBayesCategorizer.BatchGaussianLearner<String> learner =
            new VectorNaiveBayesCategorizer.BatchGaussianLearner<String>();
        final ArrayList<InputOutputPair<Vector3, String>> data =
            this.createData();
        final VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> instance =
            learner.learn(data);

        // It has to learn the same categorizer as the general learner.
        final VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> expected =
            new VectorNaiveBayesCategorizer.Learner<String, UnivariateGaussian.PDF>(
                new UnivariateGaussian.MaximumLikelihoodEstimator()).learn(data);
        this.assertGaussiansEqual(expected, instance);
        for (final InputOutputPair<Vector3, String> example : data)
        {
            assertEquals(example.getOutput(),
                instance.evaluate(example.getInput()));
        }
    }

    /**
     * Tests the VectorNaiveBayesCategorizer.BatchGaussianLearner class on
     * features that are constant within a category, including a category with
     * just one example.
     */
    public void testBatchGaussianLearnerConstantFeature()
    {
        final ArrayList<InputOutputPair<Vector3, String>> data =
            new ArrayList<InputOutputPair<Vector3, String>>();
        // The sum of squares of 0.1 is less than the square of the sum divided
        // by the count after rounding.
        data.add(DefaultInputOutputPair.create(new Vector3(0.1, 0.0, 1.0), "a"));
        data.add(DefaultInputOutputPair.create(new Vector3(0.1, 0.0, 2.0), "a"));
        data.add(DefaultInputOutputPair.create(new Vector3(0.1, 0.0, 4.0), "a"));
        data.add(DefaultInputOutputPair.create(new Vector3(0.7, 1.0, 3.0), "b"));

        final VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> instance =
            new VectorNaiveBayesCategorizer.BatchGaussianLearner<String>()
                .learn(data);
        final VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> expected =
            new VectorNaiveBayesCategorizer.Learner<String, UnivariateGaussian.PDF>(
                new UnivariateGaussian.MaximumLikelihoodEstimator()).learn(data);
        this.assertGaussiansEqual(expected, instance);
        for (final InputOutputPair<Vector3, String> example : data)
        {
            assertEquals(example.getOutput(),
                instance.evaluate(example.getInput()));
        }
    }

    /**
     * Tests the VectorNaiveBayesCategorizer.BatchGaussianLearner class on
     * values that are large compared to their variance, like timestamps.
     */
    public void testBatchGaussianLearnerLargeValues()
    {
        final double offset = 1.0e9;
        final ArrayList<InputOutputPair<Vector3, String>> data =
            new ArrayList<InputOutputPair<Vector3, String>>();
        for (int i = 1; i <= 5; i++)
        {
            data.add(DefaultInputOutputPair.create(
                new Vector3(offset + i, -offset - 2 * i, i), "a"));
        }

        final List<UnivariateGaussian.PDF> gaussians =
            new VectorNaiveBayesCategorizer.BatchGaussianLearner<String>(0.0)
                .learn(data).getConditionals().get("a");
        assertEquals(offset + 3.0, gaussians.get(0).getMean(), 1.0e-6);
        assertEquals(2.5, gaussians.get(0).getVariance(), 1.0e-10);
        assertEquals(-offset - 6.0, gaussians.get(1).getMean(), 1.0e-6);
        assertEquals(10.0, gaussians.get(1).getVariance(), 1.0e-10);
        assertEquals(3.0, gaussians.get(2).getMean(), 1.0e-10);
        assertEquals(2.5, gaussians.get(2).getVariance(), 1.0e-10);
    }

    /**
     * Tests that the VectorNaiveBayesCategorizer.BatchGaussianLearner class
     * counts the zeros that sparse vectors do not store.
     */
    public void testBatchGaussianLearnerSparse()
    {
        // The features have no zeros, some zeros, and only zeros.
        final double[][] values = {
            {1.0, 0.0, 0.0}, {2.0, 3.0, 0.0}, {4.0, 0.0, 0.0},
            {-1.0, -2.0, 0.0}, {-3.0, 0.0, 0.0}};
        final ArrayList<InputOutputPair<Vector, String>> sparse =
            new ArrayList<InputOutputPair<Vector, String>>();
        final ArrayList<InputOutputPair<Vector, String>> dense =
            new ArrayList<InputOutputPair<Vector, String>>();
        for (int i = 0; i < values.length; i++)
        {
            final String category = i < 3 ? "a" : "b";
            final Vector vector =
                VectorFactory.getSparseDefault().copyArray(values[i]);
            sparse.add(DefaultInputOutputPair.create(vector, category));
            dense.add(DefaultInputOutputPair.create(
                VectorFactory.getDenseDefault().copyVector(vector), category));
        }

        final VectorNaiveBayesCategorizer.BatchGaussianLearner<String> learner =
            new VectorNaiveBayesCategorizer.BatchGaussianLearner<String>();
        final VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> expected =
            new VectorNaiveBayesCategorizer.Learner<String, UnivariateGaussian.PDF>(
                new UnivariateGaussian.MaximumLikelihoodEstimator()).learn(dense);
        this.assertGaussiansEqual(expected, learner.learn(sparse));
        this.assertGaussiansEqual(expected, learner.learn(dense));
    }

    /**
     * Tests the default variance of the
     * VectorNaiveBayesCategorizer.BatchGaussianLearner class.
     */
    public void testBatchGaussianLearnerDefaultVariance()
    {
        assertEquals(
            UnivariateGaussian.MaximumLikelihoodEstimator.DEFAULT_VARIANCE,
            VectorNaiveBayesCategorizer.BatchGaussianLearner.DEFAULT_DEFAULT_VARIANCE);
        final VectorNaiveBayesCategorizer.BatchGaussianLearner<String> learner =
            new VectorNaiveBayesCategorizer.BatchGaussianLearner<String>(0.5);
        assertEquals(0.5, learner.getDefaultVariance());
        final ArrayList<InputOutputPair<Vector3, String>> data =
            this.createData();
        final double withVariance = learner.learn(data)
            .getConditionals().get("a").get(0).getVariance();

        learner.setDefaultVariance(0.0);
        assertEquals(0.0, learner.getDefaultVariance());
        final double withoutVariance = learner.learn(data)
            .getConditionals().get("a").get(0).getVariance();
        assertEquals(28.0 / 3.0, withoutVariance, 1.0e-10);
        assertEquals(withoutVariance + 0.5, withVariance, 1.0e-10);

        for (final double badValue : new double[] {-1.0, Double.NaN})
        {
            boolean exceptionThrown = false;
            try
            {
                learner.setDefaultVariance(badValue);
            }
            catch (IllegalArgumentException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                assertTrue(exceptionThrown);
            }
            assertEquals(0.0, learner.getDefaultVariance());
        }
    }

    /**
     * Test of the VectorNaiveBayesCategorizer.OnlineLearner class.
     */
    public void testOnlineLearner()
    {
        VectorNaiveBayesCategorizer.OnlineLearner<String, RunningMeanGaussian> learner =
            new VectorNaiveBayesCategorizer.OnlineLearner<String, RunningMeanGaussian>();
        assertNull(learner.getDistributionLearner());

        final RunningMeanLearner distributionLearner = new RunningMeanLearner();
        learner = new VectorNaiveBayesCategorizer.OnlineLearner<String, RunningMeanGaussian>(
            distributionLearner);
        assertSame(distributionLearner, learner.getDistributionLearner());

        final VectorNaiveBayesCategorizer<String, RunningMeanGaussian> instance =
            learner.createInitialLearnedObject();
        assertTrue(instance.getCategories().isEmpty());

        final ArrayList<InputOutputPair<Vector3, String>> data =
            this.createData();
        learner.update(instance, data.get(0));
        assertEquals(1, instance.getCategories().size());
        assertEquals(1.0, instance.getPriors().get("a"));
        assertEquals(3, instance.getInputDimensionality());
        for (int i = 1; i < data.size(); i++)
        {
            learner.update(instance, data.get(i));
        }

        assertEquals(2, instance.getCategories().size());
        assertEquals(3.0, instance.getPriors().get("a"));
        assertEquals(2.0, instance.getPriors().get("b"));
        final double[] meansA = {-13.0 / 3.0, 2.0 / 3.0, 8.0 / 3.0};
        final double[] meansB = {3.0, 0.5, 9.1};
        for (int i = 0; i < 3; i++)
        {
            assertEquals(meansA[i],
                instance.getConditionals().get("a").get(i).getMean(), 1.0e-10);
            assertEquals(meansB[i],
                instance.getConditionals().get("b").get(i).getMean(), 1.0e-10);
        }
        for (final InputOutputPair<Vector3, String> example : data)
        {
            assertEquals(example.getOutput(),
                instance.evaluate(example.getInput()));
        }
    }

    /**
     * Creates a small data set with two categories.
     *
     * @return
     *      The data.
     */
    private ArrayList<InputOutputPair<Vector3, String>> createData()
    {
        final ArrayList<InputOutputPair<Vector3, String>> result =
            new ArrayList<InputOutputPair<Vector3, String>>();
        result.add(DefaultInputOutputPair.create(new Vector3(-1.0, 0.0, 3.0), "a"));
        result.add(DefaultInputOutputPair.create(new Vector3(2.0, 1.0, 9.0), "b"));
        result.add(DefaultInputOutputPair.create(new Vector3(4.0, 0.0, 9.2), "b"));
        result.add(DefaultInputOutputPair.create(new Vector3(-5.0, 1.0, 2.0), "a"));
        result.add(DefaultInputOutputPair.create(new Vector3(-7.0, 1.0, 3.0), "a"));
        return result;
    }

    /**
     * Asserts that two categorizers have the same priors and Gaussians.
     *
     * @param   expected
     *      The expected categorizer.
     * @param   actual
     *      The actual categorizer.
     */
    private void assertGaussiansEqual(
        final VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> expected,
        final VectorNaiveBayesCategorizer<String, UnivariateGaussian.PDF> actual)
    {
        assertEquals(expected.getCategories(), actual.getCategories());
        for (final String category : expected.getCategories())
        {
            assertEquals(expected.getPriors().get(category),
                actual.getPriors().get(category));
            final List<UnivariateGaussian.PDF> expectedConditionals =
                expected.getConditionals().get(category);
            final List<UnivariateGaussian.PDF> actualConditionals =
                actual.getConditionals().get(category);
            assertEquals(expectedConditionals.size(), actualConditionals.size());
            for (int i = 0; i < expectedConditionals.size(); i++)
            {
                assertEquals(expectedConditionals.get(i).getMean(),
                    actualConditionals.get(i).getMean(), 1.0e-10);
                assertEquals(expectedConditionals.get(i).getVariance(),
                    actualConditionals.get(i).getVariance(), 1.0e-10);
            }
        }
    }

    /**
     * A Gaussian with unit variance that keeps count of the values its mean
     * was computed from.
     */
    private static class RunningMeanGaussian
        extends UnivariateGaussian.PDF
    {

        /** The number of values seen. */
        private int count = 0;

    }

    /**
     * Learns the mean of a Gaussian one value at a time.
     */
    private static class RunningMeanLearner
        extends AbstractCloneableSerializable
        implements IncrementalLearner<Double, RunningMeanGaussian>
    {

        @Override
        public RunningMeanGaussian createInitialLearnedObject()
        {
            return new RunningMeanGaussian();
        }

        @Override
        public void update(
            final RunningMeanGaussian target,
            final Double data)
        {
            target.count++;
            target.setMean(target.getMean()
                + (data - target.getMean()) / target.count);
        }

        @Override
        public void update(
            final RunningMeanGaussian target,
            final Iterable<? extends Double> data)
        {
            for (final Double value : data)
            {
                this.update(target, value);
            }
        }

    }

}
