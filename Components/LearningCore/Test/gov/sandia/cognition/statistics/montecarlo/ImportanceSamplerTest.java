/*
 * File:                ImportanceSamplerTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Feb 12, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.statistics.montecarlo;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.statistics.ProbabilityFunction;
import gov.sandia.cognition.statistics.distribution.GammaDistribution;
import gov.sandia.cognition.statistics.distribution.MultivariateGaussian;
import gov.sandia.cognition.statistics.distribution.UnivariateGaussian;
import gov.sandia.cognition.util.DefaultWeightedValue;
import gov.sandia.cognition.util.WeightedValue;
import java.util.ArrayList;
import java.util.Random;

/**
 * Unit tests for ImportanceSamplerTest.
 *
 * @author krdixon
 */
public class ImportanceSamplerTest
    extends MonteCarloSamplerTestHarness<Double,WeightedValue<Double>,Evaluator<Double,Double>>
{

    /**
     * Tests for class ImportanceSamplerTest.
     * @param testName Name of the test.
     */
    public ImportanceSamplerTest(
        String testName)
    {
        super(testName);
        NUM_SAMPLES = 100;
    }


    @Override
    public ImportanceSampler<Double> createInstance()
    {
        double mean = 5.0;
        double variance = 5.0;
        return new ImportanceSampler<Double>(
            new UnivariateGaussian.PDF( mean, variance ) );
    }

    @Override
    public GammaDistribution.PDF createTargetFunctionInstance()
    {
        double shape = 5.0;
        double scale = 1.0;
        return new GammaDistribution.PDF( shape, scale );
    }

    @Override
    public void testKnownValues()
    {
        System.out.println( "Known Values" );

        // Each sample comes from the importance distribution and is weighted
        // by the target density over the importance density.
        ImportanceSampler<Double> instance = this.createInstance();
        GammaDistribution.PDF target = this.createTargetFunctionInstance();
        ProbabilityFunction<Double> importance =
            instance.getImportanceDistribution();
        ArrayList<DefaultWeightedValue<Double>> samples =
            instance.sample( target, new Random( 1 ), NUM_SAMPLES );
        ArrayList<? extends Double> expected =
            importance.sample( new Random( 1 ), NUM_SAMPLES );
        assertEquals( NUM_SAMPLES, samples.size() );
        for( int n = 0; n < NUM_SAMPLES; n++ )
        {
            final double x = expected.get( n );
            assertEquals( x, samples.get( n ).getValue(), 0.0 );
            assertEquals( target.evaluate( x ) / importance.evaluate( x ),
                samples.get( n ).getWeight(), TOLERANCE );
        }

        // At x = 5, Gamma(5, 1) has density 5^4 e^-5 / 4! and N(5, 5) has
        // density 1 / sqrt(10 pi).
        assertEquals( 0.175467369767851, target.evaluate( 5.0 ), TOLERANCE );
        assertEquals( 0.178412411615277, importance.evaluate( 5.0 ),
            TOLERANCE );
    }



    /**
     * Tests samples that round to a value whose density is zero.
     */
    public void testSampleZeroDensity()
    {
        // About half of the samples are too small for a double, and round to
        // zero.
        final GammaDistribution.PDF importance =
            new GammaDistribution.PDF(0.001, 1.0);
        final ArrayList<DefaultWeightedValue<Double>> samples =
            new ImportanceSampler<>(importance).sample(
                x -> 1.0, new Random(1), 100);
        int zeros = 0;
        for (DefaultWeightedValue<Double> sample : samples)
        {
            final double density = importance.evaluate(sample.getValue());
            if (density == 0.0)
            {
                zeros++;
                assertEquals(0.0, sample.getWeight());
            }
            else
            {
                assertEquals(1.0 / density, sample.getWeight());
            }
        }
        assertTrue(zeros > 0);
    }

    /**
     * Tests weights when both of the densities are too small for a double.
     */
    public void testSampleTinyDensities()
    {
        // The target has its mean one standard deviation away in the first
        // dimension, so the log of the weight is x / deviation - 0.5.
        final int dimensionality = 12;
        final double deviation = 1e30;
        final Matrix covariance = MatrixFactory.getDefault().createIdentity(
            dimensionality, dimensionality).scale(deviation * deviation);
        final Vector mean =
            VectorFactory.getDefault().createVector(dimensionality);
        final MultivariateGaussian.PDF importance =
            new MultivariateGaussian.PDF(mean, covariance);
        final Vector targetMean = mean.clone();
        targetMean.setElement(0, deviation);
        final MultivariateGaussian.PDF target =
            new MultivariateGaussian.PDF(targetMean, covariance);

        for (DefaultWeightedValue<Vector> sample
            : new ImportanceSampler<>(importance).sample(
                target, new Random(1), 100))
        {
            final Vector x = sample.getValue();
            assertEquals(0.0, importance.evaluate(x));
            assertEquals(0.0, target.evaluate(x));
            assertEquals(Math.exp(x.getElement(0) / deviation - 0.5),
                sample.getWeight(), 1e-10);
        }
    }

    /**
     * Tests the constructors of class ImportanceSamplerTest.
     */
    public void testConstructors()
    {
        System.out.println( "Constructors" );

        ImportanceSampler<Double> instance = new ImportanceSampler<Double>();
        assertNull( instance.getImportanceDistribution() );

        GammaDistribution.PDF f = this.createTargetFunctionInstance();
        instance = new ImportanceSampler<Double>( f );
        assertSame( f, instance.getImportanceDistribution() );
    }

    /**
     * Test of getImportanceDistribution method, of class ImportanceSampler.
     */
    public void testGetImportanceDistribution()
    {
        System.out.println("getImportanceDistribution");
        ImportanceSampler<Double> instance = new ImportanceSampler<Double>();
        assertNull( instance.getImportanceDistribution() );
    }

    /**
     * Test of setImportanceDistribution method, of class ImportanceSampler.
     */
    public void testSetImportanceDistribution()
    {
        System.out.println("setImportanceDistribution");
        ImportanceSampler<Double> instance = new ImportanceSampler<Double>();
        assertNull( instance.getImportanceDistribution() );

        GammaDistribution.PDF f = this.createTargetFunctionInstance();
        instance.setImportanceDistribution(f);
        assertSame( f, instance.getImportanceDistribution() );

    }


}
