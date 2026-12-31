/*
 * File:                BetaBinomialDistributionTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Apr 11, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.statistics.ClosedFormIntegerDistributionTestHarness;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.Arrays;
import java.util.Collection;
import static org.junit.Assert.assertThrows;

/**
 * Unit tests for BetaBinomialDistributionTest.
 *
 * @author krdixon
 */
public class BetaBinomialDistributionTest
    extends ClosedFormIntegerDistributionTestHarness
{

    /**
     * Tests for class BetaBinomialDistributionTest.
     * @param testName Name of the test.
     */
    public BetaBinomialDistributionTest(
        String testName)
    {
        super(testName);
    }


    @Override
    public void testDistributionConstructors()
    {
        System.out.println( "Distribution constructors" );

        BetaBinomialDistribution instance = new BetaBinomialDistribution();
        assertEquals( BetaBinomialDistribution.DEFAULT_N, instance.getN() );
        assertEquals( BetaBinomialDistribution.DEFAULT_SHAPE, instance.getShape() );
        assertEquals( BetaBinomialDistribution.DEFAULT_SCALE, instance.getScale() );

        int n = RANDOM.nextInt(10) + 10;
        double shape = RANDOM.nextDouble() * 10.0;
        double scale = RANDOM.nextDouble() * 10.0;
        instance = new BetaBinomialDistribution(n, shape, scale);
        assertEquals( n, instance.getN() );
        assertEquals( shape, instance.getShape() );
        assertEquals( scale, instance.getScale() );

        BetaBinomialDistribution i2 = new BetaBinomialDistribution(instance);
        assertNotSame( instance, i2 );
        assertEquals( instance.getN(), i2.getN() );
        assertEquals( instance.getShape(), i2.getShape() );
        assertEquals( instance.getScale(), i2.getScale() );
    }

    @Override
    public void testPMFConstructors()
    {
        System.out.println( "PMF.constructors" );

        BetaBinomialDistribution.PMF instance = new BetaBinomialDistribution.PMF();
        assertEquals( BetaBinomialDistribution.DEFAULT_N, instance.getN() );
        assertEquals( BetaBinomialDistribution.DEFAULT_SHAPE, instance.getShape() );
        assertEquals( BetaBinomialDistribution.DEFAULT_SCALE, instance.getScale() );

        int n = RANDOM.nextInt(10) + 10;
        double shape = RANDOM.nextDouble() * 10.0;
        double scale = RANDOM.nextDouble() * 10.0;
        instance = new BetaBinomialDistribution.PMF(n, shape, scale);
        assertEquals( n, instance.getN() );
        assertEquals( shape, instance.getShape() );
        assertEquals( scale, instance.getScale() );

        BetaBinomialDistribution.PMF i2 = new BetaBinomialDistribution.PMF(instance);
        assertNotSame( instance, i2 );
        assertEquals( instance.getN(), i2.getN() );
        assertEquals( instance.getShape(), i2.getShape() );
        assertEquals( instance.getScale(), i2.getScale() );
    }

    @Override
    public void testCDFConstructors()
    {
        System.out.println( "CDF.constructors" );

        BetaBinomialDistribution.CDF instance = new BetaBinomialDistribution.CDF();
        assertEquals( BetaBinomialDistribution.DEFAULT_N, instance.getN() );
        assertEquals( BetaBinomialDistribution.DEFAULT_SHAPE, instance.getShape() );
        assertEquals( BetaBinomialDistribution.DEFAULT_SCALE, instance.getScale() );

        int n = RANDOM.nextInt(10) + 10;
        double shape = RANDOM.nextDouble() * 10.0;
        double scale = RANDOM.nextDouble() * 10.0;
        instance = new BetaBinomialDistribution.CDF(n, shape, scale);
        assertEquals( n, instance.getN() );
        assertEquals( shape, instance.getShape() );
        assertEquals( scale, instance.getScale() );

        BetaBinomialDistribution.CDF i2 = new BetaBinomialDistribution.CDF(instance);
        assertNotSame( instance, i2 );
        assertEquals( instance.getN(), i2.getN() );
        assertEquals( instance.getShape(), i2.getShape() );
        assertEquals( instance.getScale(), i2.getScale() );
    }


    /**
     * Test of getShape method, of class BetaBinomialDistribution.
     */
    public void testGetShape()
    {
        System.out.println("getShape");
        BetaBinomialDistribution instance = this.createInstance();
        assertTrue( instance.getShape() > 0.0 );
    }

    /**
     * Test of setShape method, of class BetaBinomialDistribution.
     */
    public void testSetShape()
    {
        System.out.println("setShape");
        BetaBinomialDistribution instance = this.createInstance();
        double shape = instance.getShape();
        assertTrue( shape > 0.0 );
        shape += RANDOM.nextDouble();
        instance.setShape(shape);
        assertEquals( shape, instance.getShape() );

        assertThrows( Exception.class, () -> instance.setShape(0.0) );

    }

    /**
     * Test of getScale method, of class BetaBinomialDistribution.
     */
    public void testGetScale()
    {
        System.out.println("getScale");
        BetaBinomialDistribution instance = this.createInstance();
        assertTrue( instance.getScale() > 0.0 );
    }

    /**
     * Test of setScale method, of class BetaBinomialDistribution.
     */
    public void testSetScale()
    {
        System.out.println("setScale");
        BetaBinomialDistribution instance = this.createInstance();
        PropertyChecker.checkGetSet(instance::getScale, instance::setScale,
            instance.getScale(),
            Arrays.asList(RANDOM.nextDouble()),
            Arrays.asList(0.0));
    }

    /**
     * Test of getN method, of class BetaBinomialDistribution.
     */
    public void testGetN()
    {
        System.out.println("getN");
        BetaBinomialDistribution instance = this.createInstance();
        assertTrue( instance.getN() > 0 );
    }

    /**
     * Test of setN method, of class BetaBinomialDistribution.
     */
    public void testSetN()
    {
        System.out.println("setN");
        BetaBinomialDistribution instance = this.createInstance();
        PropertyChecker.checkGetSet(instance::getN, instance::setN,
            instance.getN(),
            Arrays.asList(RANDOM.nextInt(11)),
            Arrays.asList(0));
    }

    @Override
    public BetaBinomialDistribution createInstance()
    {
        return new BetaBinomialDistribution( 10, 5.0, 8.0 );
    }

    @Override
    public void testKnownGetDomain()
    {
        System.out.println( "Known getDomain" );

        BetaBinomialDistribution instance = this.createInstance();
        Collection<? extends Number> domain = instance.getDomain();
        double n = 0;
        assertEquals( instance.n+1, domain.size() );
        for( Number x : domain )
        {
            assertEquals( n, x.doubleValue() );
            n++;
        }
    }

    @Override
    public void testPMFKnownValues()
    {
        System.out.println( "PMF Known values" );

        // http://www.vosesoftware.com/ModelRiskHelp/index.htm#Distributions/Discrete_distributions/Beta-Binomial_distribution.htm
        BetaBinomialDistribution.PMF instance =
            new BetaBinomialDistribution.PMF( 30, 10, 7 );

        assertEquals( 0.08775265, instance.evaluate(18), TOLERANCE );
        assertEquals( 0.014954774, instance.evaluate(26), TOLERANCE );
        assertEquals( 0.021450649, instance.evaluate(10), TOLERANCE );
        assertEquals( 0.061496092, instance.evaluate(14), TOLERANCE );

    }

    @Override
    public void testCDFKnownValues()
    {
        System.out.println( "CDF Known vaules" );

        // The probabilities of 0, 1 and 2 are 1/6, 1/3 and 1/2.
        BetaBinomialDistribution.CDF cdf =
            new BetaBinomialDistribution.CDF( 2, 2.0, 1.0 );
        assertEquals( 0.0, cdf.evaluate( -1 ), TOLERANCE );
        assertEquals( 1.0 / 6.0, cdf.evaluate( 0 ), TOLERANCE );
        assertEquals( 0.5, cdf.evaluate( 1 ), TOLERANCE );
        assertEquals( 1.0, cdf.evaluate( 2 ), TOLERANCE );
    }

    @Override
    public void testKnownConvertToVector()
    {
        System.out.println( "Known convertToVector" );

        BetaBinomialDistribution instance = this.createInstance();
        Vector p = instance.convertToVector();
        assertEquals( 3, p.getDimensionality() );
        assertEquals( instance.getN(), (int) p.getElement(0) );
        assertEquals( instance.getShape(), p.getElement(1) );
        assertEquals( instance.getScale(), p.getElement(2) );
    }

    @Override
    public void testCDFConvertFromVector()
    {
        System.out.println( "CDF.convertFromVector" );

        // The harness test sets random parameters below 1.0, which are not
        // valid here because n must be a positive integer.
        BetaBinomialDistribution.CDF cdf = this.createInstance().getCDF();
        Vector x1 = cdf.convertToVector();

        Vector y1 = VectorFactory.getDefault().copyValues( 4.0, 2.0, 3.0 );
        cdf.convertFromVector( y1 );
        assertEquals( 4, cdf.getN() );
        assertEquals( 2.0, cdf.getShape(), 0.0 );
        assertEquals( 3.0, cdf.getScale(), 0.0 );
        Vector y2 = cdf.convertToVector();
        assertNotSame( y1, y2 );
        assertEquals( y1, y2 );

        cdf.convertFromVector( x1 );
        Vector x2 = cdf.convertToVector();
        assertNotSame( x1, x2 );
        assertEquals( x1, x2 );
    }

    /**
     * Tests that the estimator recovers a distribution from its mean and
     * variance.
     */
    public void testMomentMatchingEstimatorLearnMoments()
    {
        final BetaBinomialDistribution[] distributions = {
            new BetaBinomialDistribution(10, 2.0, 3.0),
            new BetaBinomialDistribution(2, 0.5, 0.25),
            new BetaBinomialDistribution(30, 10.0, 7.0),
            new BetaBinomialDistribution(100, 1.0, 40.0)};
        for (final BetaBinomialDistribution expected : distributions)
        {
            final BetaBinomialDistribution actual =
                BetaBinomialDistribution.MomentMatchingEstimator.learn(
                    expected.getN(), expected.getMeanAsDouble(),
                    expected.getVariance());
            assertEquals(expected.getN(), actual.getN());
            assertEquals(expected.getShape(), actual.getShape(), TOLERANCE);
            assertEquals(expected.getScale(), actual.getScale(), TOLERANCE);
        }
    }

    /**
     * Tests that the estimator matches the mean and variance of data.
     */
    public void testMomentMatchingEstimatorLearn()
    {
        final BetaBinomialDistribution.MomentMatchingEstimator instance =
            new BetaBinomialDistribution.MomentMatchingEstimator();

        // The mean is 8 / 5 and the variance is 9.2 / 4.
        BetaBinomialDistribution result =
            instance.learn(Arrays.asList(4, 0, 1, 2, 1));
        assertEquals(4, result.getN());
        assertEquals(1.6, result.getMeanAsDouble(), TOLERANCE);
        assertEquals(2.3, result.getVariance(), TOLERANCE);

        result = instance.learn(
            new BetaBinomialDistribution(10, 2.0, 3.0).sample(RANDOM, 100000));
        assertEquals(10, result.getN());
        assertEquals(2.0, result.getShape(), 0.1);
        assertEquals(3.0, result.getScale(), 0.1);

        // No beta-binomial distribution has a variance this small, but the
        // mean still matches.
        result = instance.learn(Arrays.asList(5, 5, 5, 6));
        assertEquals(6, result.getN());
        assertEquals(5.25, result.getMeanAsDouble(), TOLERANCE);
    }

}


