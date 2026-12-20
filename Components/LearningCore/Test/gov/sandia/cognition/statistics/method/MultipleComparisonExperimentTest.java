/*
 * File:                MultipleComparisonExperimentTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Jun 2, 2011, Sandia Corporation.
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
 * Tests for class MultipleComparisonExperimentTest.
 * @author krdixon
 */
public class MultipleComparisonExperimentTest
    extends MultipleHypothesisComparisonTestHarness
{

    /**
     * Default Constructor
     */
    public MultipleComparisonExperimentTest()
    {
    }

    /**
     * Tests the constructors of class MultipleComparisonExperimentTest.
     */
    @Test
    public void testConstructors()
    {
        System.out.println( "Constructors" );
        MultipleComparisonExperiment instance = new MultipleComparisonExperiment();
        assertSame( MultipleComparisonExperiment.DEFAULT_BLOCK_EXPERIMENT_COMPARISON, instance.getBlockExperimentComparison() );
        assertSame( MultipleComparisonExperiment.DEFAULT_POST_HOC_TEST, instance.getPostHocTest() );
        assertEquals( MultipleComparisonExperiment.DEFAULT_ALPHA, instance.getAlpha(), TOLERANCE );
    }

    /**
     * Test of getBlockExperimentComparison method, of class MultipleComparisonExperiment.
     */
    @Test
    public void testGetBlockExperimentComparison()
    {
        System.out.println("getBlockExperimentComparison");
        MultipleComparisonExperiment instance = this.createInstance();
        BlockExperimentComparison<Number> blockExperimentComparison =
            instance.getBlockExperimentComparison();
        assertNotNull( blockExperimentComparison );
    }

    /**
     * Test of setBlockExperimentComparison method, of class MultipleComparisonExperiment.
     */
    @Test
    public void testSetBlockExperimentComparison()
    {
        System.out.println("setBlockExperimentComparison");
        MultipleComparisonExperiment instance = this.createInstance();
        BlockExperimentComparison<Number> blockExperimentComparison =
            instance.getBlockExperimentComparison();
        assertNotNull( blockExperimentComparison );
        instance.setBlockExperimentComparison(null);
        assertNull( instance.getBlockExperimentComparison() );
        instance.setBlockExperimentComparison(blockExperimentComparison);
        assertSame( blockExperimentComparison, instance.getBlockExperimentComparison() );
    }

    /**
     * Test of getPostHocTest method, of class MultipleComparisonExperiment.
     */
    @Test
    public void testGetPostHocTest()
    {
        System.out.println("getPostHocTest");
        MultipleComparisonExperiment instance = this.createInstance();
        MultipleHypothesisComparison<Collection<? extends Number>> postHocTest =
            instance.getPostHocTest();
        assertNotNull( postHocTest );
    }

    /**
     * Test of setPostHocTest method, of class MultipleComparisonExperiment.
     */
    @Test
    public void testSetPostHocTest()
    {
        System.out.println("setPostHocTest");
        MultipleComparisonExperiment instance = this.createInstance();
        MultipleHypothesisComparison<Collection<? extends Number>> postHocTest =
            instance.getPostHocTest();
        assertNotNull( postHocTest );
        instance.setPostHocTest(null);
        assertNull( instance.getPostHocTest() );
        instance.setPostHocTest(postHocTest);
        assertSame( postHocTest, instance.getPostHocTest() );
    }

    /**
     * Test of getAlpha method, of class MultipleComparisonExperiment.
     */
    @Test
    public void testGetAlpha()
    {
        System.out.println("getAlpha");
        MultipleComparisonExperiment instance = this.createInstance();
        assertEquals( MultipleComparisonExperiment.DEFAULT_UNCOMPENSATED_ALPHA, instance.getAlpha(), TOLERANCE );
    }

    /**
     * Test of setAlpha method, of class MultipleComparisonExperiment.
     */
    @Test
    public void testSetAlpha()
    {
        System.out.println("setAlpha");
        double alpha = RANDOM.nextDouble();
        MultipleComparisonExperiment instance = this.createInstance();
        instance.setAlpha(alpha);
        assertEquals( alpha, instance.getAlpha(), TOLERANCE );
    }

    @Override
    public MultipleComparisonExperiment createInstance()
    {
        return new MultipleComparisonExperiment();
    }

    @Test
    @Override
    public void testKnownValues()
    {
        System.out.println( "Known Values" );

        // The block experiment rejects its null hypothesis on this data, so
        // the post-hoc test runs and its results pass through.
        Collection<? extends Collection<Double>> experiment = createData1();
        MultipleComparisonExperiment instance = this.createInstance();
        MultipleComparisonExperiment.Statistic result =
            instance.evaluateNullHypotheses( experiment );
        System.out.println( "Result: " + result );

        ConfidenceStatistic block =
            FriedmanConfidence.INSTANCE.evaluateNullHypothesis( experiment );
        final double blockProbability = block.getNullHypothesisProbability();
        assertEquals( blockProbability, result.getNullHypothesisProbability(),
            TOLERANCE );
        assertEquals( block.getTestStatistic(), result.getTestStatistic(),
            TOLERANCE );
        assertTrue( blockProbability < instance.getAlpha() );

        MultipleHypothesisComparison.Statistic postHoc =
            NemenyiConfidence.INSTANCE.evaluateNullHypotheses(
                experiment, instance.getAlpha() );
        assertNotNull( result.getMultipleComparisonResult() );
        assertEquals( 3, result.getTreatmentCount() );
        assertEquals( instance.getAlpha(), result.getUncompensatedAlpha(),
            TOLERANCE );
        for( int i = 0; i < 3; i++ )
        {
            for( int j = 0; j < 3; j++ )
            {
                assertEquals( postHoc.getTestStatistic( i, j ),
                    result.getTestStatistic( i, j ), TOLERANCE );
                assertEquals( postHoc.getNullHypothesisProbability( i, j ),
                    result.getNullHypothesisProbability( i, j ), TOLERANCE );
                assertEquals( postHoc.acceptNullHypothesis( i, j ),
                    result.acceptNullHypothesis( i, j ) );
            }
        }

        // With a smaller alpha the block experiment does not reject its null
        // hypothesis, so there is no post-hoc result.
        instance.setAlpha( blockProbability / 2.0 );
        result = instance.evaluateNullHypotheses( experiment );
        assertEquals( blockProbability, result.getNullHypothesisProbability(),
            TOLERANCE );
        assertNull( result.getMultipleComparisonResult() );
        assertEquals( 0, result.getTreatmentCount() );
        assertEquals( 0.0, result.getUncompensatedAlpha(), 0.0 );
        assertTrue( Double.isNaN( result.getTestStatistic( 0, 1 ) ) );
        assertEquals( 1.0, result.getNullHypothesisProbability( 0, 1 ), 0.0 );
        assertTrue( result.acceptNullHypothesis( 0, 1 ) );
    }

}
