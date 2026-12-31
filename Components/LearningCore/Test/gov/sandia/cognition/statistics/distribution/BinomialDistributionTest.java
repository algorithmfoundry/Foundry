/*
 * File:                BinomialDistribution.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright August 19, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.statistics.ClosedFormIntegerDistributionTestHarness;
import gov.sandia.cognition.testutil.CloneChecker;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.ArrayList;
import java.util.Arrays;
import static org.junit.Assert.assertThrows;

/**
 *
 * @author Kevin R. Dixon
 */
public class BinomialDistributionTest
    extends ClosedFormIntegerDistributionTestHarness
{

    /**
     * Constructor
     * @param testName Tests
     */
    public BinomialDistributionTest(
        String testName )
    {
        super( testName );
    }

    @Override
    public BinomialDistribution createInstance()
    {
        double p = RANDOM.nextDouble();
        int N = RANDOM.nextInt( 10 ) + 5;
        return new BinomialDistribution( N, p );
    }

    /**
     * Default constructor
     */
    public void testDefaultConstructor()
    {
        System.out.println( "Default constructor" );
        BinomialDistribution bi = new BinomialDistribution.PMF();
        assertEquals( BinomialDistribution.DEFAULT_P, bi.getP() );
        assertEquals( BinomialDistribution.DEFAULT_N, bi.getN() );

        bi = new BinomialDistribution.CDF();
        assertEquals( BinomialDistribution.DEFAULT_P, bi.getP() );
        assertEquals( BinomialDistribution.DEFAULT_N, bi.getN() );

    }

    @Override
    public void testPMFKnownValues()
    {
        System.out.println( "PMF.evaluate" );

        // I got these values from octave's binomial_pdf() function
        assertEquals( 0.4782969000, BinomialDistribution.PMF.evaluate( 7, 0, 0.1 ), TOLERANCE );
        assertEquals( 0.0025515000, BinomialDistribution.PMF.evaluate( 7, 4, 0.1 ), TOLERANCE );
        assertEquals( 0.1384150213, BinomialDistribution.PMF.evaluate( 25, 4, 0.1 ), TOLERANCE );
        assertEquals( 0.0572314020, BinomialDistribution.PMF.evaluate( 25, 4, 0.3 ), TOLERANCE );

    }

    @Override
    public void testCDFKnownValues()
    {
        System.out.println( "CDF.evaluate" );

        BinomialDistribution.CDF cdf = new BinomialDistribution.CDF( 10, 0.25 );

        // I got these numbers from octave's function binomial_cdf(x,N,p)
        assertEquals( 0.244025, cdf.evaluate( 1.0 ), TOLERANCE  );
        assertEquals( 0.244025, cdf.evaluate( 1.5 ), TOLERANCE  );

        assertEquals( 0.980272, cdf.evaluate( 5.0 ), TOLERANCE  );
        assertEquals( 0.980272, cdf.evaluate( 5.9 ), TOLERANCE  );

        assertEquals( 0.999970, cdf.evaluate( 8.0 ), TOLERANCE  );

        assertEquals( 1.0, cdf.evaluate( 10.0 ), TOLERANCE  );
    }

    /**
     * Test of getN method, of class gov.sandia.cognition.learning.util.statistics.BinomialDistribution.CumulativeDistribution.
     */
    public void testGetN()
    {
        System.out.println( "getN" );

        int N = 10;
        double p = RANDOM.nextDouble();
        BinomialDistribution.PMF instance = new BinomialDistribution.PMF( N, p );

        assertEquals( N, instance.getN() );

    }

    /**
     * Test of setN method, of class gov.sandia.cognition.learning.util.statistics.BinomialDistribution.CumulativeDistribution.
     */
    public void testSetN()
    {
        System.out.println( "setN" );
        int N = 10;
        double p = RANDOM.nextDouble();
        BinomialDistribution.PMF instance = new BinomialDistribution.PMF( N, p );
        PropertyChecker.checkGetSet(instance::getN, instance::setN,
            N,
            Arrays.asList(N + 1, 1),
            Arrays.asList(0));
    }

    /**
     * Test of getP method, of class gov.sandia.cognition.learning.util.statistics.BinomialDistribution.CumulativeDistribution.
     */
    public void testGetP()
    {
        System.out.println( "getP" );

        int N = 10;
        double p = RANDOM.nextDouble();
        BinomialDistribution.CDF instance = new BinomialDistribution.CDF( N, p );

        assertEquals( p, instance.getP() );
    }

    /**
     * Test of setP method, of class gov.sandia.cognition.learning.util.statistics.BinomialDistribution.CumulativeDistribution.
     */
    public void testSetP()
    {
        System.out.println( "setP" );
        int N = 10;
        double p = RANDOM.nextDouble();
        BinomialDistribution.CDF instance = new BinomialDistribution.CDF( N, p );
        PropertyChecker.checkGetSet(instance::getP, instance::setP,
            p,
            Arrays.asList(p / 2.0, 1.0, 0.0),
            Arrays.asList(1.1, -1.1));
    }

    /**
     * Test of getDomain method, of class BinomialDistribution.
     */
    @Override
    public void testKnownGetDomain()
    {
        System.out.println( "getDomain" );

        int N = 10;
        BinomialDistribution.PMF b = new BinomialDistribution.PMF( N, RANDOM.nextDouble() );
        int index = 0;
        for (Number v : b.getDomain())
        {
            assertEquals( index, v.intValue() );
            index++;
        }

        assertEquals( N + 1, index );
    }

    @Override
    public void testKnownConvertToVector()
    {
        System.out.println( "CDF.convertToVector" );
        
        BinomialDistribution cdf = this.createInstance();
        Vector x = cdf.convertToVector();
        assertEquals( 2, x.getDimensionality() );
        assertEquals( (double) cdf.getN(), x.getElement( 0 ) );
        assertEquals( cdf.getP(), x.getElement( 1 ) );
    }

    @Override
    public void testCDFConvertFromVector()
    {
        BinomialDistribution cdf = this.createInstance();
        
        Vector x1 = cdf.convertToVector();
        assertNotNull( x1 );
        int N = x1.getDimensionality();
        
        // Create a new parameterization of the CDF
        // (try using positive parameters as some distributions need
        // positive parameters)
        final double r = 2.0;
        Vector y1 = VectorFactory.getDefault().copyValues( RANDOM.nextInt( 10 ) + 1, RANDOM.nextDouble() );
        cdf.convertFromVector( y1 );
        Vector y2 = cdf.convertToVector();
        assertNotNull( y2 );
        assertNotSame( y1, y2 );
        assertEquals( y1, y2 );
        
        // Convert back to the original parameterization
        cdf.convertFromVector( x1 );
        Vector x2 = cdf.convertToVector();
        assertNotNull( x2 );
        assertNotSame( x1, x2 );
        assertEquals( x1, x2 );
        
        assertThrows( Exception.class, () -> cdf.convertFromVector( null ) );
        
        final Vector tooShort =
            VectorFactory.getDefault().createUniformRandom( N-1, r, r, RANDOM );
        assertThrows(Exception.class, () -> cdf.convertFromVector( tooShort ));
        
        final Vector tooLong =
            VectorFactory.getDefault().createUniformRandom( N+1, r, r, RANDOM );
        assertThrows(Exception.class,
            () -> cdf.convertFromVector( tooLong ));
        
    }

    @Override
    public void testPMFConstructors()
    {
        System.out.println( "PMF Constructors" );
        BinomialDistribution.PMF instance = new BinomialDistribution.PMF();
        assertEquals( BinomialDistribution.DEFAULT_P, instance.getP() );
        assertEquals( BinomialDistribution.DEFAULT_N, instance.getN() );

        double p = RANDOM.nextDouble();
        int N = RANDOM.nextInt( 10 ) + 1;
        instance = new BinomialDistribution.PMF( N, p );
        assertEquals( N, instance.getN() );
        assertEquals( p, instance.getP() );

        BinomialDistribution.PMF d2 = new BinomialDistribution.PMF( instance );
        assertEquals( instance.getN(), d2.getN() );
        assertEquals( instance.getP(), d2.getP() );
    }
    
    @Override
    public void testDistributionConstructors()
    {
        System.out.println( "Constructors" );
        BinomialDistribution instance = new BinomialDistribution();
        assertEquals( BinomialDistribution.DEFAULT_P, instance.getP() );
        assertEquals( BinomialDistribution.DEFAULT_N, instance.getN() );

        double p = RANDOM.nextDouble();
        int N = RANDOM.nextInt( 10 ) + 1;
        instance = new BinomialDistribution( N, p );
        assertEquals( N, instance.getN() );
        assertEquals( p, instance.getP() );

        BinomialDistribution d2 = new BinomialDistribution( instance );
        assertEquals( instance.getN(), d2.getN() );
        assertEquals( instance.getP(), d2.getP() );

    }

    @Override
    public void testCDFConstructors()
    {
        System.out.println( "CDF Constructors" );
        BinomialDistribution.CDF instance = new BinomialDistribution.CDF();
        assertEquals( BinomialDistribution.DEFAULT_P, instance.getP() );
        assertEquals( BinomialDistribution.DEFAULT_N, instance.getN() );

        double p = RANDOM.nextDouble();
        int N = RANDOM.nextInt( 10 ) + 1;
        instance = new BinomialDistribution.CDF( N, p );
        assertEquals( N, instance.getN() );
        assertEquals( p, instance.getP() );

        BinomialDistribution.CDF d2 = new BinomialDistribution.CDF( instance );
        assertEquals( instance.getN(), d2.getN() );
        assertEquals( instance.getP(), d2.getP() );
    }

    /** Checks accuracy at the edge of the distribution. */
    public void testTailAccuracy()
    {
        assertEquals(-1e-20,
            new BinomialDistribution.PMF(1, 1e-20).logEvaluate(0), 1e-35);
    }

    /**
     * Test of class BinomialDistribution.SufficientStatistic.
     */
    public void testSufficientStatistic()
    {
        final BinomialDistribution.SufficientStatistic statistic =
            new BinomialDistribution.SufficientStatistic(4);
        assertEquals(4, statistic.getNumTrials());
        assertEquals(0, statistic.getCount());
        assertEquals(0, statistic.getSuccessCount());
        assertEquals(BinomialDistribution.DEFAULT_P, statistic.getP());

        // Any type of number can be used.
        statistic.update(4);
        assertEquals(1.0, statistic.getP());
        statistic.update(0.0);
        statistic.update(Arrays.asList(1L, 1));
        assertEquals(4, statistic.getCount());
        assertEquals(6, statistic.getSuccessCount());
        assertEquals(6.0 / 16.0, statistic.getP());

        final BinomialDistribution created = statistic.create();
        assertEquals(4, created.getN());
        assertEquals(6.0 / 16.0, created.getP());

        final BinomialDistribution target = new BinomialDistribution(9, 0.9);
        statistic.create(target);
        assertEquals(4, target.getN());
        assertEquals(6.0 / 16.0, target.getP());

        for (final Number bad : new Number[] {-1, 5, 0.5, Double.NaN})
        {
            assertThrows(IllegalArgumentException.class,
                () -> statistic.update(bad));
        }
        assertEquals(4, statistic.getCount());
        assertEquals(6, statistic.getSuccessCount());
        assertThrows(IllegalArgumentException.class,
            () -> new BinomialDistribution.SufficientStatistic(0));

        CloneChecker.check(statistic);
    }

    /**
     * Test of class BinomialDistribution.IncrementalEstimator.
     */
    public void testIncrementalEstimator()
    {
        final BinomialDistribution.IncrementalEstimator instance =
            new BinomialDistribution.IncrementalEstimator(5);
        PropertyChecker.checkGetSet(instance::getNumTrials,
            instance::setNumTrials, 5, Arrays.asList(2, 100),
            Arrays.asList(0, -1));

        final int numTrials = 8;
        final double p = 0.3;
        final BinomialDistribution.IncrementalEstimator estimator =
            new BinomialDistribution.IncrementalEstimator(numTrials);
        assertEquals(numTrials, estimator.getNumTrials());
        final ArrayList<Number> data =
            new BinomialDistribution(numTrials, p).sample(RANDOM, 10000);

        final BinomialDistribution.SufficientStatistic result =
            estimator.createInitialLearnedObject();
        for (final Number value : data)
        {
            estimator.update(result, value);
        }
        assertEquals(p, result.getP(), 0.01);
        assertEquals(result.getP(), estimator.learn(data).getP());

        // No other probability should make the data more likely.
        final double best =
            logLikelihood(data, numTrials, result.getP());
        assertTrue(best
            > logLikelihood(data, numTrials, result.getP() - 1e-3));
        assertTrue(best
            > logLikelihood(data, numTrials, result.getP() + 1e-3));

        CloneChecker.check(estimator);
    }

    /**
     * Computes the log likelihood of data for a binomial distribution.
     *
     * @param   data
     *      The data.
     * @param   numTrials
     *      The number of trials.
     * @param   p
     *      The probability of a positive outcome.
     * @return
     *      The log likelihood.
     */
    private static double logLikelihood(
        final ArrayList<Number> data,
        final int numTrials,
        final double p)
    {
        final BinomialDistribution.PMF distribution =
            new BinomialDistribution.PMF(numTrials, p);
        double result = 0.0;
        for (final Number value : data)
        {
            result += distribution.logEvaluate(value);
        }
        return result;
    }

}
