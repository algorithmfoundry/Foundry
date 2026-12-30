/*
 * File:                LineBracketInterpolatorHermiteParabolaTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Jun 27, 2008, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. 
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */
package gov.sandia.cognition.learning.algorithm.minimization.line.interpolator;

import gov.sandia.cognition.learning.algorithm.minimization.line.InputOutputSlopeTriplet;
import gov.sandia.cognition.learning.algorithm.minimization.line.LineBracket;
import gov.sandia.cognition.math.DifferentiableUnivariateScalarFunction;
import gov.sandia.cognition.learning.function.scalar.PolynomialFunction;

/**
 * JUnit tests for class LineBracketInterpolatorHermiteParabolaTest
 * @author Kevin R. Dixon
 */
public class LineBracketInterpolatorHermiteParabolaTest
    extends LineBracketInterpolatorTestHarness<DifferentiableUnivariateScalarFunction>
{

    /**
     * Entry point for JUnit tests for class LineBracketInterpolatorHermiteParabolaTest
     * @param testName name of this test
     */
    public LineBracketInterpolatorHermiteParabolaTest(
        String testName)
    {
        super(testName);
    }

    @Override
    public LineBracketInterpolatorHermiteParabola createInstance()
    {
        return new LineBracketInterpolatorHermiteParabola();
    }

    /**
     * Tests that a slope at either end is enough to find the minimum of a
     * parabola, and that it computes one when there are none.
     */
    public void testMissingSlope()
    {
        // This is (x - 3)^2, with the points at 1 and 7.
        final PolynomialFunction.Quadratic function =
            new PolynomialFunction.Quadratic( 9.0, -6.0, 1.0 );
        final Double[][] slopes =
            { { -4.0, 8.0 }, { -4.0, null }, { null, 8.0 }, { null, null } };
        for( Double[] slope : slopes )
        {
            final LineBracket bracket = new LineBracket(
                new InputOutputSlopeTriplet( 1.0, 4.0, slope[0] ),
                new InputOutputSlopeTriplet( 7.0, 16.0, slope[1] ), null );
            assertEquals( 3.0, this.createInstance().findMinimum(
                bracket, -10.0, 10.0, function ), 1e-10 );
            // It only computes the slope of the lower bound, and only when the
            // upper bound has none either.
            final Double lower = slope[1] == null ? Double.valueOf( -4.0 )
                : slope[0];
            assertEquals( lower, bracket.getLowerBound().getSlope() );
            assertEquals( slope[1], bracket.getUpperBound().getSlope() );
        }
    }

    /**
     * Tests that it can't use a bound with an infinite value.
     */
    public void testHasSufficientPointsInfinite()
    {
        final InputOutputSlopeTriplet finite =
            new InputOutputSlopeTriplet( 1.0, 4.0, -4.0 );
        final InputOutputSlopeTriplet infinite = new InputOutputSlopeTriplet(
            2.0, Double.POSITIVE_INFINITY, null );
        final LineBracketInterpolatorHermiteParabola instance =
            this.createInstance();
        assertTrue( instance.hasSufficientPoints(
            new LineBracket( finite, finite, null ) ) );
        assertFalse( instance.hasSufficientPoints(
            new LineBracket( infinite, finite, null ) ) );
        assertFalse( instance.hasSufficientPoints(
            new LineBracket( finite, infinite, null ) ) );
        assertFalse( instance.hasSufficientPoints(
            new LineBracket( null, finite, null ) ) );
    }

}
