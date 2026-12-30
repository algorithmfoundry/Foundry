/*
 * File:                MaximumAPosterioriCategorizerTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Mar 26, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.learning.function.categorization;

import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.DefaultWeightedValueDiscriminant;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.statistics.ProbabilityFunction;
import gov.sandia.cognition.statistics.distribution.DefaultDataDistribution;
import gov.sandia.cognition.statistics.distribution.MultivariateGaussian;
import gov.sandia.cognition.statistics.distribution.UnivariateGaussian;
import gov.sandia.cognition.testutil.AssertUtil;
import gov.sandia.cognition.testutil.CloneChecker;
import gov.sandia.cognition.util.WeightedValue;
import java.util.ArrayList;
import java.util.Arrays;
import junit.framework.TestCase;
import java.util.Random;
import static org.junit.Assert.assertThrows;

/**
 * Unit tests for MaximumAPosterioriCategorizerTest.
 *
 * @author krdixon
 */
public class MaximumAPosterioriCategorizerTest
    extends TestCase
{

    /**
     * Random number generator to use for a fixed random seed.
     */
    public final Random RANDOM = new Random( 1 );

    /**
     * Default tolerance of the regression tests, {@value}.
     */
    public final double TOLERANCE = 1e-5;

    /**
     * Number of samples, {@value}.
     */
    public final int NUM_SAMPLES = 1000;

    /**
     * Tests for class MaximumAPosterioriCategorizerTest.
     * @param testName Name of the test.
     */
    public MaximumAPosterioriCategorizerTest(
        String testName)
    {
        super(testName);
    }

    /**
     * Creates an instance
     * @return
     * Instance
     */
    public MaximumAPosterioriCategorizer<Double,String> createInstance()
    {
        MaximumAPosterioriCategorizer<Double,String> instance =
            new MaximumAPosterioriCategorizer<Double, String>();
        instance.addCategory( "A", RANDOM.nextDouble(), new UnivariateGaussian.PDF(
            RANDOM.nextGaussian(), RANDOM.nextDouble() * 10 ) );
        instance.addCategory( "B", RANDOM.nextDouble(), new UnivariateGaussian.PDF(
            RANDOM.nextGaussian(), RANDOM.nextDouble() * 10 ) );
        instance.addCategory( "C", RANDOM.nextDouble(), new UnivariateGaussian.PDF(
            RANDOM.nextGaussian(), RANDOM.nextDouble() * 10 ) );
        return instance;
    }


    /**
     * Tests the constructors of class MaximumAPosterioriCategorizerTest.
     */
    public void testConstructors()
    {
        System.out.println( "Constructors" );

        MaximumAPosterioriCategorizer<Double,String> instance =
            new MaximumAPosterioriCategorizer<Double, String>();
        assertNotNull( instance.getCategories() );
        assertEquals( 0, instance.getCategories().size() );
    }

    /**
     * Test of sampleInputOutputPairs method, of class
     * MaximumAPosterioriCategorizer.
     */
    public void testSampleInputOutputPairs()
    {
        // The categories are so far apart that each sample shows which it is.
        final MaximumAPosterioriCategorizer<Double, String> instance =
            new MaximumAPosterioriCategorizer<>();
        instance.addCategory("low", 3.0, new UnivariateGaussian.PDF(-100.0, 1.0));
        instance.addCategory("high", 1.0, new UnivariateGaussian.PDF(100.0, 1.0));

        final ArrayList<InputOutputPair<Double, String>> samples =
            instance.sampleInputOutputPairs(new Random(1), NUM_SAMPLES);
        assertEquals(NUM_SAMPLES, samples.size());
        int lowCount = 0;
        for (final InputOutputPair<Double, String> sample : samples)
        {
            assertEquals(sample.getInput() < 0.0 ? "low" : "high",
                sample.getOutput());
            if (sample.getOutput().equals("low"))
            {
                lowCount++;
            }
        }
        assertEquals(0.75, (double) lowCount / NUM_SAMPLES, 0.05);

        // The observations are the same ones that sample gives.
        assertEquals(instance.sample(new Random(1), NUM_SAMPLES),
            DatasetUtil.inputsList(samples));

        assertTrue(instance.sampleInputOutputPairs(new Random(1), 0).isEmpty());
    }

    /**
     * Test of clone method, of class MaximumAPosterioriCategorizer.
     */
    public void testClone()
    {
        System.out.println("clone");
        MaximumAPosterioriCategorizer<Double,String> instance =
            this.createInstance();
        CloneChecker.check(instance);
    }

    /**
     * Test of addCategory method, of class MaximumAPosterioriCategorizer.
     */
    public void testAddCategory()
    {
        System.out.println("addCategory");
        MaximumAPosterioriCategorizer<Double,String> instance =
            this.createInstance();
        String newCategory = "Nothing there";
        WeightedValue<ProbabilityFunction<Double>> categoryValue =
            instance.getCategory(newCategory);
        assertEquals( 0.0, categoryValue.getWeight() );
        assertNull( categoryValue.getValue() );

        UnivariateGaussian.PDF pdf = new UnivariateGaussian.PDF();
        double prior = RANDOM.nextDouble();
        instance.addCategory(newCategory, prior, pdf);
        categoryValue = instance.getCategory(newCategory);
        assertTrue( categoryValue.getWeight() > 0.0 );
        assertTrue( prior != categoryValue.getWeight() );
        assertSame( pdf, categoryValue.getValue() );

    }

    /**
     * Test of getCategory method, of class MaximumAPosterioriCategorizer.
     */
    public void testGetCategory()
    {
        System.out.println("getCategory");
        MaximumAPosterioriCategorizer<Double,String> instance = this.createInstance();
        for( String category : instance.getCategories() )
        {
            WeightedValue<ProbabilityFunction<Double>> categoryValue =
                instance.getCategory(category);
            assertTrue( categoryValue.getWeight() > 0.0 );
        }

        WeightedValue<ProbabilityFunction<Double>> categoryValue =
            instance.getCategory("Nothing there");
        assertEquals( 0.0, categoryValue.getWeight() );
        assertNull( categoryValue.getValue() );


    }

    /**
     * Test of getCategories method, of class MaximumAPosterioriCategorizer.
     */
    public void testGetCategories()
    {
        System.out.println("getCategories");
        MaximumAPosterioriCategorizer<Double,String> instance = this.createInstance();
        assertEquals( 3, instance.getCategories().size() );
    }

    /**
     * Test of evaluate method, of class MaximumAPosterioriCategorizer.
     */
    public void testEvaluate()
    {
        System.out.println("evaluate");
        MaximumAPosterioriCategorizer<Double,String> instance = this.createInstance();
        ArrayList<? extends Double> observations = instance.sample(RANDOM,10);
        for( Double observation : observations )
        {
            String categoryMAP = instance.evaluate(observation);
            double maxPosterior = Double.NEGATIVE_INFINITY;
            String maxCategory = null;
            for( String category : instance.getCategories() )
            {
                WeightedValue<ProbabilityFunction<Double>> categoryValue =
                    instance.getCategory(category);
                double prior = categoryValue.getWeight();
                double conditional = categoryValue.getValue().evaluate(observation);
                double posterior = prior*conditional;
                if( maxPosterior < posterior )
                {
                    maxPosterior = posterior;
                    maxCategory = category;
                }
            }

            assertEquals( maxCategory, categoryMAP );
        }

    }

    /**
     * Tests that changing a clone doesn't change the original.
     */
    public void testCloneIsIndependent()
    {
        final MaximumAPosterioriCategorizer<Double, String> instance =
            new MaximumAPosterioriCategorizer<Double, String>();
        final UnivariateGaussian.PDF conditional =
            new UnivariateGaussian.PDF(1.0, 2.0);
        instance.addCategory("a", 1.0, conditional);

        final MaximumAPosterioriCategorizer<Double, String> clone =
            instance.clone();
        clone.addCategory("b", 3.0, new UnivariateGaussian.PDF(5.0, 2.0));
        assertEquals(2, clone.getCategories().size());
        assertEquals(0.25, clone.getCategory("a").getWeight());
        assertNotSame(conditional, clone.getCategory("a").getValue());

        assertEquals(1, instance.getCategories().size());
        assertEquals(1.0, instance.getCategory("a").getWeight());
        assertSame(conditional, instance.getCategory("a").getValue());
    }

    /**
     * Test of getMean method, of class MaximumAPosterioriCategorizer.
     */
    public void testGetMean()
    {
        final MaximumAPosterioriCategorizer<Double, String> instance =
            new MaximumAPosterioriCategorizer<Double, String>();
        assertNull(instance.getMean());
        instance.addCategory("a", 1.0, new UnivariateGaussian.PDF(2.0, 1.0));
        assertEquals(2.0, instance.getMean(), TOLERANCE);
        instance.addCategory("b", 3.0, new UnivariateGaussian.PDF(-4.0, 1.0));
        assertEquals(-2.5, instance.getMean(), TOLERANCE);
    }

    /**
     * Test of getMean method, of class MaximumAPosterioriCategorizer, for
     * vectors.
     */
    public void testGetMeanVector()
    {
        final MaximumAPosterioriCategorizer<Vector, String> instance =
            new MaximumAPosterioriCategorizer<Vector, String>();
        final Vector meanA = new Vector2(2.0, 0.0);
        final Vector meanB = new Vector2(-4.0, 1.0);
        final Matrix covariance =
            MatrixFactory.getDefault().createIdentity(2, 2);
        instance.addCategory(
            "a", 1.0, new MultivariateGaussian.PDF(meanA, covariance));
        instance.addCategory(
            "b", 3.0, new MultivariateGaussian.PDF(meanB, covariance));
        AssertUtil.assertEquals(
            new Vector2(-2.5, 0.75), instance.getMean(), TOLERANCE);

        // The means of the conditionals have to stay the same.
        assertEquals(new Vector2(2.0, 0.0), meanA);
        assertEquals(new Vector2(-4.0, 1.0), meanB);
    }

    /**
     * Tests that getMean fails with a clear exception when a conditional has
     * no mean, or one that can't be averaged.
     */
    public void testGetMeanUnsupported()
    {
        final MaximumAPosterioriCategorizer<String, String> instance =
            new MaximumAPosterioriCategorizer<String, String>();
        instance.addCategory("a", 1.0,
            new DefaultDataDistribution.PMF<String>(Arrays.asList("x", "y")));
        assertThrows(UnsupportedOperationException.class,
            () -> instance.getMean());
    }

    /**
     * Tests evaluating an observation that is so unlikely in every category
     * that its probabilities all round to zero.
     */
    public void testEvaluateUnlikelyObservation()
    {
        final MaximumAPosterioriCategorizer<Double, String> instance =
            new MaximumAPosterioriCategorizer<Double, String>();
        instance.addCategory("A", 1.0, new UnivariateGaussian.PDF(0.0, 1.0));
        instance.addCategory("B", 1.0, new UnivariateGaussian.PDF(200.0, 1.0));
        assertEquals(0.0, instance.computePosterior(99.0, "A"));
        assertEquals(0.0, instance.computePosterior(101.0, "B"));

        assertEquals("A", instance.evaluate(99.0));
        assertEquals("B", instance.evaluate(101.0));

        // The discriminant is the posterior, which is still zero.
        assertEquals(0.0, instance.evaluateWithDiscriminant(101.0).getWeight());
    }

    /**
     * Test of evaluate method, of class MaximumAPosterioriCategorizer, when
     * some posteriors are NaN.
     */
    public void testEvaluateNaN()
    {
        final MaximumAPosterioriCategorizer<Double, String> instance =
            new MaximumAPosterioriCategorizer<Double, String>();
        instance.addCategory("A", 1.0,
            new UnivariateGaussian.PDF(Double.NaN, 1.0));
        instance.addCategory("B", 1.0, new UnivariateGaussian.PDF(0.0, 1.0));
        instance.addCategory("C", 1.0, new UnivariateGaussian.PDF(5.0, 1.0));

        // The category whose posterior is NaN is ignored.
        assertEquals("B", instance.evaluate(1.0));
        assertEquals("C", instance.evaluate(4.0));

        // Every posterior is NaN.
        assertNull(instance.evaluate(Double.NaN));
    }

    /**
     * Tests that the discriminant is the posterior of the best category.
     */
    public void testEvaluateWithDiscriminant()
    {
        final MaximumAPosterioriCategorizer<Double, String> instance =
            this.createInstance();
        for (double input = -5.0; input <= 5.0; input += 0.5)
        {
            double expected = 0.0;
            for (String category : instance.getCategories())
            {
                expected = Math.max(expected,
                    instance.computePosterior(input, category));
            }
            final DefaultWeightedValueDiscriminant<String> result =
                instance.evaluateWithDiscriminant(input);
            assertEquals(expected, result.getWeight(), 1.0e-10);
            assertEquals(expected,
                instance.computePosterior(input, result.getValue()), 1.0e-10);
        }
    }

    /**
     * Test of computePosterior method, of class MaximumAPosterioriCategorizer.
     */
    public void testComputePosterior()
    {
        final MaximumAPosterioriCategorizer<Double, String> instance =
            this.createInstance();
        final WeightedValue<ProbabilityFunction<Double>> category =
            instance.getCategory("A");
        assertEquals(
            category.getWeight() * category.getValue().evaluate(0.5),
            instance.computePosterior(0.5, "A"), TOLERANCE);
        assertEquals(0.0, instance.computePosterior(0.5, "Nothing there"));
    }

    /**
     * Test of computeLogPosterior method, of class
     * MaximumAPosterioriCategorizer.
     */
    public void testComputeLogPosterior()
    {
        final MaximumAPosterioriCategorizer<Double, String> instance =
            this.createInstance();
        for (String category : instance.getCategories())
        {
            assertEquals(Math.log(instance.computePosterior(0.5, category)),
                instance.computeLogPosterior(0.5, category), 1.0e-10);
        }
        assertEquals(Double.NEGATIVE_INFINITY,
            instance.computeLogPosterior(0.5, "Nothing there"));
    }

    /**
     * Test of class MaximumAPosterioriCategorizer.Learner.
     */
    public void testLearner()
    {
        MaximumAPosterioriCategorizer.Learner<Double, String> learner =
            new MaximumAPosterioriCategorizer.Learner<Double, String>();
        assertNull(learner.getConditionalLearner());

        final UnivariateGaussian.MaximumLikelihoodEstimator conditionalLearner =
            new UnivariateGaussian.MaximumLikelihoodEstimator();
        learner = new MaximumAPosterioriCategorizer.Learner<Double, String>(
            conditionalLearner);
        assertSame(conditionalLearner, learner.getConditionalLearner());

        final MaximumAPosterioriCategorizer.Learner<Double, String> clone =
            learner.clone();
        assertNotNull(clone.getConditionalLearner());
        assertNotSame(conditionalLearner, clone.getConditionalLearner());

        final ArrayList<InputOutputPair<Double, String>> data =
            new ArrayList<InputOutputPair<Double, String>>();
        final ArrayList<Double> valuesA = new ArrayList<Double>();
        final ArrayList<Double> valuesB = new ArrayList<Double>();
        for (int i = 0; i < NUM_SAMPLES; i++)
        {
            // Make the second category three times as likely as the first.
            final boolean isA = i % 4 == 0;
            final double value = RANDOM.nextGaussian() + (isA ? -5.0 : 5.0);
            data.add(DefaultInputOutputPair.create(value, isA ? "A" : "B"));
            (isA ? valuesA : valuesB).add(value);
        }

        final MaximumAPosterioriCategorizer<Double, String> instance =
            learner.learn(data);
        assertEquals(2, instance.getCategories().size());
        assertEquals(0.25, instance.getCategory("A").getWeight(), TOLERANCE);
        assertEquals(0.75, instance.getCategory("B").getWeight(), TOLERANCE);
        assertEquals(conditionalLearner.learn(valuesA).evaluate(-4.0),
            instance.getCategory("A").getValue().evaluate(-4.0), TOLERANCE);
        assertEquals(conditionalLearner.learn(valuesB).evaluate(4.0),
            instance.getCategory("B").getValue().evaluate(4.0), TOLERANCE);
        assertEquals("A", instance.evaluate(-5.0));
        assertEquals("B", instance.evaluate(5.0));

        // The priors move the boundary between the categories.
        assertEquals("B", instance.evaluate(0.0));
    }

}
