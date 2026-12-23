/*
 * File:                HolmCorrectionTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Jun 21, 2011, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.statistics.method;

import gov.sandia.cognition.util.AbstractCloneableSerializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for class HolmCorrectionTest.
 * @author krdixon
 */
public class HolmCorrectionTest
    extends MultipleHypothesisComparisonTestHarness
{

    /**
     * Default Constructor
     */
    public HolmCorrectionTest()
    {
    }

    @Override
    public HolmCorrection createInstance()
    {
        return new HolmCorrection();
    }

    /**
     * Tests the constructors of class HolmCorrectionTest.
     */
    @Test
    @Override
    public void testConstructors()
    {
        System.out.println( "Constructors" );

        HolmCorrection instance = new HolmCorrection();
        assertNotNull( instance.getPairwiseTest() );
    }

    @Test
    @Override
    public void testKnownValues()
    {
        System.out.println( "Known Values" );

        Collection<? extends Collection<Double>> experiment = createData1();
        HolmCorrection instance = this.createInstance();
        HolmCorrection.Statistic result =
            instance.evaluateNullHypotheses( experiment );
        System.out.println( "Result: " + result );

        // The comparison with the r-th smallest of the m p-values (counting
        // from 0) gets the Sidak-adjusted alpha for m - r comparisons, up to
        // the first accepted one. Here that is the second smallest, so the
        // largest has the same adjusted alpha as it does.
        final int firstAcceptedRank = 1;
        final int treatmentCount = result.getTreatmentCount();
        assertEquals( 3, treatmentCount );
        final int comparisonCount = treatmentCount * (treatmentCount - 1) / 2;
        final double alpha = result.getUncompensatedAlpha();
        for( int i = 0; i < treatmentCount; i++ )
        {
            for( int j = i + 1; j < treatmentCount; j++ )
            {
                final double p = result.getNullHypothesisProbability( i, j );
                int rank = 0;
                for( int k = 0; k < treatmentCount; k++ )
                {
                    for( int l = k + 1; l < treatmentCount; l++ )
                    {
                        if( result.getNullHypothesisProbability( k, l ) < p )
                        {
                            rank++;
                        }
                    }
                }

                final double expected =
                    SidakCorrection.adjust( alpha, comparisonCount
                        - Math.min( rank, firstAcceptedRank ) );
                assertEquals( expected, result.getAdjustedAlpha( i, j ),
                    TOLERANCE );
                assertEquals( expected, result.getAdjustedAlpha( j, i ),
                    TOLERANCE );
                assertEquals( p >= expected,
                    result.acceptNullHypothesis( i, j ) );
            }
        }
    }

    /**
     * Every pair from the first accepted one on, in order of p-value, must be
     * accepted, even if its p-value is below its own threshold.
     */
    @Test
    public void testStopsAtFirstAccepted()
    {
        System.out.println( "Stops at first accepted" );

        final double alpha = 0.05;
        final double first = SidakCorrection.adjust( alpha, 3 );
        final double second = SidakCorrection.adjust( alpha, 2 );

        // The second smallest is accepted, so the largest is too, even though
        // it is below alpha.
        this.checkPairs( alpha,
            new double[]{ 0.04, 0.001, 0.03 },
            new double[]{ second, first, second },
            new boolean[]{ true, false, true } );

        // The smallest is accepted, so all of them are.
        this.checkPairs( alpha,
            new double[]{ 0.02, 0.03, 0.04 },
            new double[]{ first, first, first },
            new boolean[]{ true, true, true } );

        // None is accepted, so each has its own threshold.
        this.checkPairs( alpha,
            new double[]{ 0.04, 0.02, 0.001 },
            new double[]{ alpha, second, first },
            new boolean[]{ false, false, false } );
    }

    /**
     * Checks the thresholds and decisions for three treatments.
     * @param alpha
     * Uncompensated alpha
     * @param pvalues
     * P-values of the pairs (0,1), (0,2) and (1,2)
     * @param expectedAlphas
     * Expected adjusted alphas of those pairs
     * @param expectedAccepts
     * Whether each of those pairs should be accepted
     */
    private void checkPairs(
        final double alpha,
        final double[] pvalues,
        final double[] expectedAlphas,
        final boolean[] expectedAccepts )
    {
        final HolmCorrection instance =
            new HolmCorrection( new FixedPairwiseTest( pvalues ) );
        final Collection<? extends Collection<Integer>> treatments =
            Arrays.asList( Collections.singleton( 0 ),
                Collections.singleton( 1 ), Collections.singleton( 2 ) );
        final HolmCorrection.Statistic result =
            instance.evaluateNullHypotheses( treatments, alpha );
        for( int i = 0; i < 3; i++ )
        {
            for( int j = i + 1; j < 3; j++ )
            {
                final int pair = i + j - 1;
                assertEquals( pvalues[pair],
                    result.getNullHypothesisProbability( i, j ), 0.0 );
                assertEquals( expectedAlphas[pair],
                    result.getAdjustedAlpha( i, j ), TOLERANCE );
                assertEquals( expectedAlphas[pair],
                    result.getAdjustedAlpha( j, i ), TOLERANCE );
                assertEquals( expectedAccepts[pair],
                    result.acceptNullHypothesis( i, j ) );
                assertEquals( expectedAccepts[pair],
                    result.acceptNullHypothesis( j, i ) );
            }
        }
    }

    /**
     * Pairwise test that returns given p-values for three treatments, each
     * holding only its own index.
     */
    private static class FixedPairwiseTest
        extends AbstractCloneableSerializable
        implements NullHypothesisEvaluator<Collection<? extends Number>>
    {

        /**
         * P-values of the pairs (0,1), (0,2) and (1,2)
         */
        private final double[] pvalues;

        /**
         * Creates a new instance of FixedPairwiseTest
         * @param pvalues
         * P-values of the pairs (0,1), (0,2) and (1,2)
         */
        private FixedPairwiseTest(
            final double[] pvalues )
        {
            this.pvalues = pvalues;
        }

        @Override
        public ConfidenceStatistic evaluateNullHypothesis(
            final Collection<? extends Number> data1,
            final Collection<? extends Number> data2 )
        {
            final int i = data1.iterator().next().intValue();
            final int j = data2.iterator().next().intValue();
            return new AbstractConfidenceStatistic( this.pvalues[i + j - 1] )
            {
                @Override
                public double getTestStatistic()
                {
                    return 0.0;
                }
            };
        }

    }

}
