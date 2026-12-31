/*
 * File:                BernoulliDistributionTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Feb 5, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. 
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */
package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.collection.CollectionUtil;
import gov.sandia.cognition.collection.IntegerSpan;
import gov.sandia.cognition.math.UnivariateStatisticsUtil;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.statistics.ClosedFormIntegerDistributionTestHarness;
import gov.sandia.cognition.testutil.CloneChecker;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.ArrayList;
import java.util.Arrays;
import static org.junit.Assert.assertThrows;

/**
 * JUnit tests for class BernoulliDistributionTest
 * @author Kevin R. Dixon
 */
public class BernoulliDistributionTest
    extends ClosedFormIntegerDistributionTestHarness
{

    /**
     * Entry point for JUnit tests for class BernoulliDistributionTest
     * @param testName name of this test
     */
    public BernoulliDistributionTest(
        String testName)
    {
        super(testName);
        NUM_SAMPLES = 10*NUM_SAMPLES;
    }

    /**
     * Test of getVariance method, of class BernoulliDistribution.
     */
    public void testGetVariance()
    {
        System.out.println( "getVariance" );
        BernoulliDistribution instance = this.createInstance();
        double variance = instance.getP() * (1.0-instance.getP());
        double result = instance.getVariance();
        assertEquals( variance, result );
    }
    
    /**
     * Test getMean
     */
    public void testGetMean()
    {
        System.out.println( "getMean" );
        BernoulliDistribution instance = this.createInstance();
        double mean = instance.getP();
        double result = instance.getMean();
        assertEquals( mean, result );        
    }

    /**
     * Test of getDomain method, of class BernoulliDistribution.
     */
    @Override
    public void testKnownGetDomain()
    {
        System.out.println( "getDomain" );
        BernoulliDistribution instance = this.createInstance();
        IntegerSpan result = instance.getDomain();
        assertEquals( 2, result.size() );
        assertEquals( 0, CollectionUtil.getElement(result,0).intValue() );
        assertEquals( 1, CollectionUtil.getElement(result,1).intValue() );
    }

    /**
     * Test of getP method, of class BernoulliDistribution.
     */
    public void testGetP()
    {
        System.out.println( "getP" );
        double p = RANDOM.nextDouble();
        BernoulliDistribution instance = new BernoulliDistribution.PMF( p );
        assertEquals( p, instance.getP() );
        
        instance = new BernoulliDistribution.PMF();
        assertEquals( BernoulliDistribution.DEFAULT_P, instance.getP() );
    }

    /**
     * Test of setP method, of class BernoulliDistribution.
     */
    public void testSetP()
    {
        System.out.println( "setP" );
        double p = RANDOM.nextDouble();
        BernoulliDistribution instance = new BernoulliDistribution.PMF( p );
        double p2 = p * RANDOM.nextDouble();
        PropertyChecker.checkGetSet(instance::getP, instance::setP,
            p,
            Arrays.asList(p2, 0.0, 1.0),
            Arrays.asList(-1.0, 2.0));
    }

    @Override
    public void testPMFKnownValues()
    {
        System.out.println( "PMF.knownValues" );
        BernoulliDistribution.PMF pmf =
            this.createInstance().getProbabilityFunction();
        assertEquals( 0.0, pmf.evaluate( -1 ) );
        assertEquals( 1.0-pmf.getP(), pmf.evaluate( 0 ) );
        assertEquals( pmf.getP(), pmf.evaluate( 1 ) );
        assertEquals( 0.0, pmf.evaluate( 2 ) );
    }

    @Override
    public BernoulliDistribution createInstance()
    {
        return new BernoulliDistribution( RANDOM.nextDouble() );
    }

    @Override
    public void testKnownConvertToVector()
    {
        System.out.println( "CDF.knownConvertToVector" );
        BernoulliDistribution cdf = this.createInstance();
        Vector x = cdf.convertToVector();
        assertEquals( 1, x.getDimensionality() );
        assertEquals( cdf.getP(), x.getElement( 0 ) );
    }

    @Override
    public void testCDFKnownValues()
    {
        System.out.println( "CDF.knownValues" );
        BernoulliDistribution.CDF cdf = this.createInstance().getCDF();
        assertEquals( 0.0, cdf.evaluate( -1 ) );
        assertEquals( 1.0-cdf.getP(), cdf.evaluate( 0 ) );
        assertEquals( 1.0, cdf.evaluate( 1 ) );
        assertEquals( 1.0, cdf.evaluate( 2 ) );        
    }

    @Override
    public void testDistributionConstructors()
    {
        System.out.println( "Constructors" );
        BernoulliDistribution instance = new BernoulliDistribution();
        assertEquals( BernoulliDistribution.DEFAULT_P, instance.getP() );

        double p = RANDOM.nextDouble();
        instance = new BernoulliDistribution( p );
        assertEquals( p, instance.getP() );

        BernoulliDistribution d2 = new BernoulliDistribution( instance );
        assertNotSame( instance, d2 );
        assertEquals( instance.getP(), d2.getP() );

    }

    @Override
    public void testCDFConstructors()
    {
        System.out.println( "CDF.Constructors" );
        BernoulliDistribution.CDF instance = new BernoulliDistribution.CDF();
        assertEquals( BernoulliDistribution.DEFAULT_P, instance.getP() );

        double p = RANDOM.nextDouble();
        instance = new BernoulliDistribution.CDF( p );
        assertEquals( p, instance.getP() );

        BernoulliDistribution.CDF d2 = new BernoulliDistribution.CDF( instance );
        assertNotSame( instance, d2 );
        assertEquals( instance.getP(), d2.getP() );

        String b = instance.toString();
        System.out.println( "Bernoulli: " + b );
        assertTrue( b.length() > 0 );
    }

    @Override
    public void testPMFConstructors()
    {
        System.out.println( "PMF.Constructors" );
        BernoulliDistribution.PMF instance = new BernoulliDistribution.PMF();
        assertEquals( BernoulliDistribution.DEFAULT_P, instance.getP() );

        double p = RANDOM.nextDouble();
        instance = new BernoulliDistribution.PMF( p );
        assertEquals( p, instance.getP() );

        BernoulliDistribution.PMF d2 = new BernoulliDistribution.PMF( instance );
        assertNotSame( instance, d2 );
        assertEquals( instance.getP(), d2.getP() );
    }

    /**
     * Test of class BernoulliDistribution.SufficientStatistic.
     */
    public void testSufficientStatistic()
    {
        final BernoulliDistribution.SufficientStatistic instance =
            new BernoulliDistribution.SufficientStatistic();
        assertEquals(0, instance.getCount());
        assertEquals(0, instance.getSuccessCount());
        assertEquals(BernoulliDistribution.DEFAULT_P, instance.getP());
        assertEquals(BernoulliDistribution.DEFAULT_P, instance.create().getP());

        // Any type of number can be used.
        instance.update(1);
        assertEquals(1.0, instance.getP());
        instance.update(0.0);
        instance.update(Arrays.asList(0L, 0));
        assertEquals(4, instance.getCount());
        assertEquals(1, instance.getSuccessCount());
        assertEquals(0.25, instance.getP());
        assertEquals(0.25, instance.create().getP());

        final BernoulliDistribution target = new BernoulliDistribution(0.9);
        instance.create(target);
        assertEquals(0.25, target.getP());

        for (final Number bad : new Number[] {-1, 2, 0.5, Double.NaN})
        {
            assertThrows(IllegalArgumentException.class,
                () -> instance.update(bad));
        }
        assertEquals(4, instance.getCount());
        assertEquals(1, instance.getSuccessCount());

        CloneChecker.check(instance);
    }

    /**
     * Test of method BernoulliDistribution.SufficientStatistic.update(boolean).
     */
    public void testSufficientStatisticUpdateBoolean()
    {
        final BernoulliDistribution.SufficientStatistic instance =
            new BernoulliDistribution.SufficientStatistic();
        instance.update(false);
        assertEquals(1, instance.getCount());
        assertEquals(0, instance.getSuccessCount());
        instance.update(true);
        assertEquals(2, instance.getCount());
        assertEquals(1, instance.getSuccessCount());

        // Boolean objects and numbers can be used together with it.
        instance.update(Boolean.FALSE);
        instance.update(0);
        assertEquals(4, instance.getCount());
        assertEquals(1, instance.getSuccessCount());
        assertEquals(0.25, instance.getP());
    }

    /**
     * Test of class BernoulliDistribution.IncrementalEstimator.
     */
    public void testIncrementalEstimator()
    {
        final BernoulliDistribution.IncrementalEstimator instance =
            new BernoulliDistribution.IncrementalEstimator();
        final double p = 0.3;
        final ArrayList<Number> data =
            new BernoulliDistribution(p).sample(RANDOM, 10000);

        final BernoulliDistribution.SufficientStatistic result =
            instance.createInitialLearnedObject();
        for (final Number value : data)
        {
            instance.update(result, value);
        }
        assertEquals(p, result.getP(), 0.02);
        assertEquals(UnivariateStatisticsUtil.computeMean(data),
            result.create().getP(), 1e-12);
        assertEquals(result.getP(), instance.learn(data).getP());

        CloneChecker.check(instance);
    }

}
