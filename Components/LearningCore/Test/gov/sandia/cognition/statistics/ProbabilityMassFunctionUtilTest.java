/*
 * File:                ProbabilityMassFunctionUtilTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Feb 4, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. 
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */
package gov.sandia.cognition.statistics;

import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.math.MathUtil;
import gov.sandia.cognition.statistics.distribution.BetaBinomialDistribution;
import gov.sandia.cognition.statistics.distribution.BinomialDistribution;
import gov.sandia.cognition.statistics.distribution.DefaultDataDistribution;
import gov.sandia.cognition.statistics.distribution.ScalarDataDistribution;
import gov.sandia.cognition.statistics.distribution.UniformIntegerDistribution;
import gov.sandia.cognition.testutil.RandomUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import junit.framework.TestCase;
import static org.junit.Assert.assertThrows;

/**
 * JUnit tests for class ProbabilityMassFunctionUtilTest
 * @author Kevin R. Dixon
 */
public class ProbabilityMassFunctionUtilTest
    extends TestCase
{

    public Random random = new Random( 1 );
    
    /**
     * Entry point for JUnit tests for class ProbabilityMassFunctionUtilTest
     * @param testName name of this test
     */
    public ProbabilityMassFunctionUtilTest(
        String testName)
    {
        super(testName);
    }

    /**
     * Constructors
     */
    public void testConstructors()
    {
        System.out.println( "Constructors" );
        ProbabilityMassFunctionUtil instance = new ProbabilityMassFunctionUtil();
        assertNotNull( instance );
    }

    /**
     * Test of getEntropy method, of class ProbabilityMassFunctionUtil.
     */
    public void testGetEntropy()
    {
        System.out.println( "getEntropy" );
        ProbabilityMassFunction<Number> pmf =
            new BinomialDistribution.PMF( 10, random.nextDouble() );
        
        double sum = 0.0;
        for( Number x : pmf.getDomain() )
        {
            double p = pmf.evaluate( x );
            sum -= p*MathUtil.log2( p );
        }
        assertEquals( sum, ProbabilityMassFunctionUtil.getEntropy( pmf ) );
    }

    /**
     * Test of sample method, of class ProbabilityMassFunctionUtil.
     */
    public void testSample()
    {
        System.out.println( "sample" );
        BinomialDistribution.PMF pmf =
            new BinomialDistribution.PMF( 10, random.nextDouble() );
        
        int numSamples = 1000;

        Random random1a = new Random( 1 );
        ArrayList<Number> r1a =
            ProbabilityMassFunctionUtil.sample( pmf, random1a, numSamples );
        assertEquals( numSamples, r1a.size() );
        
        Random random1b = new Random( 1 );
        ArrayList<Number> r1b =
            ProbabilityMassFunctionUtil.sample( pmf, random1b, numSamples );
        assertEquals( numSamples, r1b.size() );
        
        for( int i = 0; i < numSamples; i++ )
        {
//            assertNotSame( r1a.get(i), r1b.get(i) );
            assertEquals( r1a.get(i), r1b.get(i) );
        }
        
        ScalarDataDistribution.PMF s1a = new ScalarDataDistribution.PMF( r1a );
        for( Number x : pmf.getDomain() )
        {
            assertEquals( pmf.evaluate( x ), s1a.evaluate( x.doubleValue() ), Math.sqrt(numSamples/pmf.getVariance()) );
        }
        
    }

    /**
     * Test of sampleInto method with an array of ints, of class
     * ProbabilityMassFunctionUtil. It gives the same samples as the sample
     * method, and only writes to its part of the array.
     */
    public void testSampleIntoInts()
    {
        final BinomialDistribution.PMF pmf =
            new BinomialDistribution.PMF(10, 0.4);
        final int start = 2;
        for (final int length : new int[] {0, 1, 5, 100})
        {
            final long seed = this.random.nextLong();
            final ArrayList<Number> expected =
                ProbabilityMassFunctionUtil.sample(pmf, new Random(seed), length);
            final int[] output = new int[length + 5];
            Arrays.fill(output, -1);
            ProbabilityMassFunctionUtil.sampleInto(
                pmf, new Random(seed), output, start, length);
            for (int i = 0; i < output.length; i++)
            {
                final boolean inside = i >= start && i < start + length;
                assertEquals(inside ? expected.get(i - start).intValue() : -1,
                    output[i]);
            }
        }
    }

    /**
     * Single sample
     */
    public void testSingleSample()
    {
        System.out.println( "Single sample" );
        BinomialDistribution.PMF pmf =
            new BinomialDistribution.PMF( 10, random.nextDouble() );

        Random r1 = new Random(1);
        Random r2 = new Random(1);

        for( int n = 0; n < 100; n++ )
        {
            assertEquals( ProbabilityMassFunctionUtil.sampleSingle(pmf, r1),
                ProbabilityMassFunctionUtil.sample(pmf, r2, 1).get(0) );
        }

        int numSamples = 1000;
        ArrayList<Number> singleSamples = new ArrayList<Number>( numSamples );
        for( int i = 0; i < numSamples; i++ )
        {
            singleSamples.add( ProbabilityMassFunctionUtil.sampleSingle(pmf,r1) );
        }
        ArrayList<Number> multiSamples = ProbabilityMassFunctionUtil.sampleMultiple(pmf, r2, numSamples);

        for( int i = 0; i < numSamples; i++ )
        {
            assertEquals( singleSamples.get(i), multiSamples.get(i) );
        }

    }


    /**
     * Single sample from weights and a domain.
     */
    public void testSingleSampleWeights()
    {
        System.out.println( "Single sample from weights" );

        final java.util.List<String> domain =
            java.util.Arrays.asList( "a", "b", "c" );
        final Random r = new Random(1);

        // Only the last value has any weight, so it is the only possible
        // sample.
        final double[] lastOnly = { 0.0, 0.0, 1.0 };
        for( int i = 0; i < 100; i++ )
        {
            assertEquals( "c",
                ProbabilityMassFunctionUtil.sampleSingle( lastOnly, domain, r ) );
        }

        // Weights do not need to sum to one. Check the sample frequencies.
        final double[] weights = { 1.0, 2.0, 7.0 };
        final int numSamples = 10000;
        final int[] counts = new int[ domain.size() ];
        for( int i = 0; i < numSamples; i++ )
        {
            final String sample =
                ProbabilityMassFunctionUtil.sampleSingle( weights, domain, r );
            assertNotNull( sample );
            counts[ domain.indexOf( sample ) ]++;
        }
        assertEquals( 0.1, counts[0] / (double) numSamples, 0.02 );
        assertEquals( 0.2, counts[1] / (double) numSamples, 0.02 );
        assertEquals( 0.7, counts[2] / (double) numSamples, 0.02 );

        // With no positive weight there is nothing to sample.
        assertThrows( IllegalArgumentException.class,
            () -> ProbabilityMassFunctionUtil.sampleSingle(
                new double[] { 0.0, 0.0, 0.0 }, domain, r ) );
    }

    /**
     * inverse
     */
    public void testInverse()
    {
        System.out.println( "inverse" );

        BinomialDistribution.CDF cdf =
            new BinomialDistribution.CDF( 10, random.nextDouble() );

        int numSamples = 1000;
        ArrayList<Number> samples = cdf.sample(random, numSamples);
        for( int n = 0; n < samples.size(); n++ )
        {
            double p = cdf.evaluate(samples.get(n));
            InputOutputPair<Number,Double> result = 
                ProbabilityMassFunctionUtil.inverse(cdf, p);
            Number xhat = result.getInput();
            double phat = result.getOutput();
            double pxhat = cdf.evaluate(xhat);
            assertEquals( pxhat, phat );
            assertTrue( phat <= p );
            Integer xhatp1 = xhat.intValue()+1;
            double phatp1 = cdf.evaluate(xhatp1);
            assertTrue( phatp1 >= p );
        }

    }

    /**
     * computeCumulativeValue
     */
    public void testComputeCumulativeValue()
    {
        System.out.println( "computeCumulativeValue" );

        BinomialDistribution.CDF cdf = new BinomialDistribution.CDF(
            random.nextInt(10) + 10, random.nextDouble() );
        for( Integer x : cdf.getDomain() )
        {
            double phat = ProbabilityMassFunctionUtil.computeCumulativeValue(x,cdf);
            double p = cdf.evaluate(x);
            assertEquals( p, phat, 1e-5 );
        }
        
    }

    /**
     * computeCumulativeValue outside the support: inputs above the maximum
     * support, up to the largest int, give the value at the maximum support.
     */
    public void testComputeCumulativeValueOutsideSupport()
    {
        BetaBinomialDistribution distribution =
            new BetaBinomialDistribution(10, 2.0, 3.0);
        double atMax = ProbabilityMassFunctionUtil.computeCumulativeValue(
            10, distribution);
        assertEquals(1.0, atMax, 1e-10);

        int[] belowSupport = { -1, Integer.MIN_VALUE };
        for (int input : belowSupport)
        {
            assertEquals(0.0,
                ProbabilityMassFunctionUtil.computeCumulativeValue(
                    input, distribution));
        }

        int[] aboveSupport = { 11, Integer.MAX_VALUE - 1, Integer.MAX_VALUE };
        for (int input : aboveSupport)
        {
            assertEquals(atMax,
                ProbabilityMassFunctionUtil.computeCumulativeValue(
                    input, distribution));
        }
    }

    /**
     * computeCumulativeValue for a support that ends at the largest int.
     */
    public void testComputeCumulativeValueAtLargestInt()
    {
        UniformIntegerDistribution distribution =
            new UniformIntegerDistribution(
                Integer.MAX_VALUE - 2, Integer.MAX_VALUE);

        assertEquals(0.0, ProbabilityMassFunctionUtil.computeCumulativeValue(
            Integer.MAX_VALUE - 3, distribution));
        assertEquals(2.0 / 3.0,
            ProbabilityMassFunctionUtil.computeCumulativeValue(
                Integer.MAX_VALUE - 1, distribution), 1e-10);
        assertEquals(1.0, ProbabilityMassFunctionUtil.computeCumulativeValue(
            Integer.MAX_VALUE, distribution), 1e-10);
    }

    /**
     * Tests that a value with a weight or probability of zero is never
     * sampled, for the smallest and largest random numbers.
     */
    public void testSampleSingleNeverZeroProbability()
    {
        final List<String> domain = Arrays.asList("a", "b");
        final Random smallest = RandomUtil.createFixedDouble(0.0);
        assertEquals("b", ProbabilityMassFunctionUtil.sampleSingle(
            new double[] {0.0, 1.0}, domain, smallest));

        final DefaultDataDistribution.PMF<String> pmf =
            new DefaultDataDistribution.PMF<>(domain);
        pmf.set("a", 0.0);
        assertEquals(domain, new ArrayList<>(pmf.getDomain()));
        assertEquals("b",
            ProbabilityMassFunctionUtil.sampleSingle(pmf, smallest));

        // Subtracting 1/6 six times from the largest random number leaves a
        // tiny bit more than zero because of rounding.
        final Random largest = RandomUtil.createFixedDouble(Math.nextDown(1.0));
        assertEquals(6, ProbabilityMassFunctionUtil.sampleSingle(
            new UniformIntegerDistribution.PMF(1, 6), largest).intValue());
    }
}
