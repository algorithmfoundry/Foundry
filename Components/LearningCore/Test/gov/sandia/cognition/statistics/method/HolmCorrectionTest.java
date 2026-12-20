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

import java.util.Collection;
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
        // from 0) gets the Sidak-adjusted alpha for m - r comparisons.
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
                    SidakCorrection.adjust( alpha, comparisonCount - rank );
                assertEquals( expected, result.getAdjustedAlpha( i, j ),
                    TOLERANCE );
                assertEquals( expected, result.getAdjustedAlpha( j, i ),
                    TOLERANCE );
                assertEquals( p >= expected,
                    result.acceptNullHypothesis( i, j ) );
            }
        }
    }

}