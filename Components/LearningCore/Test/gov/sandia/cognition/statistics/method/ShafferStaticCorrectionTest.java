/*
 * File:                ShafferStaticCorrectionTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright May 25, 2011, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.statistics.method;

import gov.sandia.cognition.util.ArrayIndexSorter;
import java.util.concurrent.Callable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for class ShafferStaticCorrectionTest.
 * @author krdixon
 */
public class ShafferStaticCorrectionTest
    extends MultipleHypothesisComparisonTestHarness
{

    /**
     * Default Constructor
     */
    public ShafferStaticCorrectionTest()
    {
    }

    @Override
    public ShafferStaticCorrection createInstance()
    {
        return new ShafferStaticCorrection();
    }

    /**
     * Tests the constructors of class ShafferStaticCorrectionTest.
     */
    @Test
    @Override
    public void testConstructors()
    {
        System.out.println( "Constructors" );
        ShafferStaticCorrection instance = new ShafferStaticCorrection();
        assertNotNull( instance );
    }

    @Override
    @Test
    public void testKnownValues()
    {
        System.out.println( "Known Values" );

        // The possible numbers of true hypotheses among all pairwise
        // comparisons of k treatments (Shaffer 1986), leaving out 0, which
        // is never used as a number of comparisons.
        assertEquals( Arrays.asList( 1, 3 ),
            ShafferStaticCorrection.Statistic.possibleTruthsSorted( 3 ) );
        assertEquals( Arrays.asList( 1, 2, 3, 6 ),
            ShafferStaticCorrection.Statistic.possibleTruthsSorted( 4 ) );
        assertEquals( Arrays.asList( 1, 2, 3, 4, 6, 10 ),
            ShafferStaticCorrection.Statistic.possibleTruthsSorted( 5 ) );

        // With three treatments, the smallest p-value is compared against
        // the Sidak-adjusted alpha for all 3 comparisons. Once it is
        // rejected, at most one of the other two hypotheses can be true, so
        // the next one is compared against the alpha itself. On this data
        // that one is accepted, which ends the procedure: the last one is
        // accepted too, and keeps an adjusted alpha of 0.
        Collection<? extends Collection<Double>> experiment = createData1();
        ShafferStaticCorrection instance = this.createInstance();
        ShafferStaticCorrection.Statistic result =
            instance.evaluateNullHypotheses( experiment );
        System.out.println( "Result: " + result );
        assertEquals( 3, result.getTreatmentCount() );
        final double alpha = result.getUncompensatedAlpha();

        // The pairs (0,1), (0,2) and (1,2), sorted by p-value.
        final int[][] pairs = { { 0, 1 }, { 0, 2 }, { 1, 2 } };
        final double[] pvalues = new double[ pairs.length ];
        for( int n = 0; n < pairs.length; n++ )
        {
            pvalues[n] = result.getNullHypothesisProbability(
                pairs[n][0], pairs[n][1] );
        }
        final int[] order = ArrayIndexSorter.sortArrayAscending( pvalues );
        final int[] smallest = pairs[order[0]];
        final int[] middle = pairs[order[1]];
        final int[] largest = pairs[order[2]];

        final double first = SidakCorrection.adjust( alpha, 3 );
        assertEquals( first, result.getAdjustedAlpha(
            smallest[0], smallest[1] ), TOLERANCE );
        assertEquals( first, result.getAdjustedAlpha(
            smallest[1], smallest[0] ), TOLERANCE );
        assertTrue( pvalues[order[0]] < first );
        assertFalse( result.acceptNullHypothesis( smallest[0], smallest[1] ) );

        assertEquals( alpha, result.getAdjustedAlpha( middle[0], middle[1] ),
            TOLERANCE );
        assertTrue( pvalues[order[1]] >= alpha );
        assertTrue( result.acceptNullHypothesis( middle[0], middle[1] ) );

        assertEquals( 0.0, result.getAdjustedAlpha( largest[0], largest[1] ),
            0.0 );
        assertTrue( result.acceptNullHypothesis( largest[0], largest[1] ) );
    }

//    @Test
//    public void testRuntime()
//    {
//        System.out.println( "True Negative Rate" );
//
//        final int numSamples = 100;
//        ThreadPoolExecutor threadPool = ParallelUtil.createThreadPool();
//
//        for( int treatmentCount = 3; treatmentCount < 100; treatmentCount++ )
//        {
//            ArrayList<ArrayList<Number>> treatments =
//                new ArrayList<ArrayList<Number>>( treatmentCount );
//            for( int n = 0; n < treatmentCount; n++ )
//            {
//                final double p = ((double) n)/treatmentCount;
//                BinomialDistribution target = new BinomialDistribution( 100, p );
//                treatments.add( target.sample(RANDOM, NUM_SAMPLES) );
//            }
//
//            ArrayList<TimerTask> tasks = new ArrayList<TimerTask>( numSamples );
//            for( int n = 0; n < numSamples; n++ )
//            {
//                tasks.add( new TimerTask(ObjectUtil.cloneSmartElementsAsArrayList(treatments)) );
//            }
//
//            ArrayList<Double> times;
//            try
//            {
//                times =
//                    ParallelUtil.executeInParallel(tasks, threadPool);
//            }
//            catch (Exception ex)
//            {
//                throw new RuntimeException( ex );
//            }
//
//
//            System.out.println( treatmentCount + " " + StudentTConfidence.INSTANCE.computeConfidenceInterval(times,0.95) );
//
//
//        }
//
//
//    }


    public class TimerTask
        implements Callable<Double>
    {

        ArrayList<ArrayList<Number>> treatments;

        MultipleHypothesisComparison<Collection<? extends Number>> instance;

        public TimerTask(ArrayList<ArrayList<Number>> treatments)
        {
            this.instance = createInstance();
            this.treatments = treatments;
        }

        @Override
        public Double call()
            throws Exception
        {
            long start = System.currentTimeMillis();
            instance.evaluateNullHypotheses(treatments);
            long stop = System.currentTimeMillis();
            return (stop-start)/1000.0;
        }



    }

    /**
     *
     * @param treatments
     */
    public double treatmentStatisticsTimer(
        ArrayList<ArrayList<Number>> treatments )
    {
        MultipleHypothesisComparison<Collection<? extends Number>> instance =
            this.createInstance();
        long start = System.currentTimeMillis();
        MultipleHypothesisComparison.Statistic result =
            instance.evaluateNullHypotheses(treatments);
        long stop = System.currentTimeMillis();
        return (stop-start)/1000.0;
    }

}
