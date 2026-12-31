/*
 * File:                BernoulliBayesianEstimatorTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Nov 17, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.statistics.bayesian.conjugate;

import gov.sandia.cognition.statistics.distribution.BernoulliDistribution;
import gov.sandia.cognition.statistics.distribution.BetaBinomialDistribution;
import gov.sandia.cognition.statistics.distribution.BetaDistribution;
import gov.sandia.cognition.util.ObjectUtil;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Unit tests for BernoulliBayesianEstimatorTest.
 *
 * @author krdixon
 */
public class BernoulliBayesianEstimatorTest
    extends ConjugatePriorBayesianEstimatorTestHarness<Number,Double,BetaDistribution>
{

    /**
     * Tests for class BernoulliBayesianEstimatorTest.
     * @param testName Name of the test.
     */
    public BernoulliBayesianEstimatorTest(
        String testName)
    {
        super(testName);
    }


    /**
     * Tests the constructors of class BernoulliBayesianEstimatorTest.
     */
    public void testConstructors()
    {
        System.out.println( "Constructors" );

        BernoulliBayesianEstimator instance = new BernoulliBayesianEstimator();
        assertEquals( 1.0, instance.getInitialBelief().getAlpha() );
        assertEquals( 1.0, instance.getInitialBelief().getBeta() );

        BetaDistribution beta = new BetaDistribution.CDF( RANDOM.nextDouble(), RANDOM.nextDouble() );
        instance = new BernoulliBayesianEstimator( beta );
        assertSame( beta, instance.getInitialBelief() );

    }

    /**
     * Tests that the prior counts as as many samples as alpha plus beta, which
     * is its weight in the mean of the posterior.
     */
    public void testComputeEquivalentSampleSizeKnownValues()
    {
        final BernoulliBayesianEstimator instance =
            new BernoulliBayesianEstimator(new BetaDistribution(3.0, 1.0));
        final double priorSize = instance.computeEquivalentSampleSize(
            instance.getInitialBelief());
        assertEquals(4.0, priorSize);

        // The mean of the prior is 3 / 4 and that of the data is 1 / 5.
        final BetaDistribution posterior =
            instance.learn(Arrays.asList(0, 0, 1, 0, 0));
        assertEquals((priorSize * 0.75 + 5.0 * 0.2) / (priorSize + 5.0),
            posterior.getMeanAsDouble(), TOLERANCE);
    }

    @Override
    public BernoulliBayesianEstimator createInstance()
    {
        return new BernoulliBayesianEstimator();
    }
    
    @Override
    public BernoulliDistribution.PMF createConditionalDistribution()
    {
        return new BernoulliDistribution.PMF( RANDOM.nextDouble() );
    }

    @Override
    public void testKnownValues()
    {

        BernoulliBayesianEstimator instance = new BernoulliBayesianEstimator(
            new BetaDistribution.CDF( 4.8, 19.2 ) );

        ArrayList<Number> data = new ArrayList<Number>( 100 );
        for( int i = 0; i < 100; i++ )
        {
            if( i < 26 )
            {
                data.add( 1 );
            }
            else
            {
                data.add( 0 );
            }
        }

        BetaDistribution result = instance.learn(data);
        System.out.println( "Result: " + ObjectUtil.toString(result) );
        assertEquals( 30.8, result.getAlpha() );
        assertEquals( 93.2, result.getBeta() );

        assertEquals(30.8 / 124.0,
            instance.createPredictiveDistribution(result).getP(), TOLERANCE);
    }

    /**
     * Tests the predictive distribution against data simulated from the
     * posterior. This replaces the test in the harness, whose
     * Kolmogorov-Smirnov test needs data with more than two distinct values.
     */
    @Override
    public void testCreatePredictiveDistribution()
    {
        final BernoulliBayesianEstimator instance = this.createInstance();
        final BetaDistribution posterior =
            instance.learn(Arrays.asList(1, 0, 0, 1, 0, 0, 0));
        final int numSamples = 100000;
        int ones = 0;
        for (final double p : posterior.sampleAsDoubles(RANDOM, numSamples))
        {
            ones += instance.createConditionalDistribution(p).sampleAsInt(
                RANDOM);
        }

        final BernoulliDistribution.PMF predictive =
            instance.createPredictiveDistribution(posterior)
                .getProbabilityFunction();
        final double expected = (double) ones / numSamples;
        assertEquals(expected, predictive.evaluate(1), 0.01);
        assertEquals(1.0 - expected, predictive.evaluate(0), 0.01);
    }

    /**
     * Tests that the predictive distribution is the same as that of a binomial
     * with one trial.
     */
    public void testCreatePredictiveDistributionMatchesBinomial()
    {
        final double[][] parameters =
            {{1.0, 1.0}, {0.5, 3.0}, {1.0e-5, 1.0e-4}, {200.0, 1.0}};
        for (final double[] p : parameters)
        {
            final BetaDistribution posterior = new BetaDistribution(p[0], p[1]);
            final BernoulliDistribution.PMF actual =
                new BernoulliBayesianEstimator().createPredictiveDistribution(
                    posterior).getProbabilityFunction();
            final BetaBinomialDistribution.PMF expected =
                new BinomialBayesianEstimator(1).createPredictiveDistribution(
                    posterior).getProbabilityFunction();
            assertEquals(expected.evaluate(0), actual.evaluate(0), TOLERANCE);
            assertEquals(expected.evaluate(1), actual.evaluate(1), TOLERANCE);
        }
    }

}
