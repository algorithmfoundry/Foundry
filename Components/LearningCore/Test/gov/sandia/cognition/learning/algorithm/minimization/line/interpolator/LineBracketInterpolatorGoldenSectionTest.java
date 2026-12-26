/*
 * File:                LineBracketInterpolatorGoldenSectionTest.java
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

import gov.sandia.cognition.evaluator.Evaluator;
import static org.junit.Assert.assertThrows;

/**
 * JUnit tests for class LineBracketInterpolatorGoldenSectionTest
 * @author Kevin R. Dixon
 */
public class LineBracketInterpolatorGoldenSectionTest
    extends LineBracketInterpolatorTestHarness<Evaluator<Double,Double>>
{

    /**
     * Entry point for JUnit tests for class LineBracketInterpolatorGoldenSectionTest
     * @param testName name of this test
     */
    public LineBracketInterpolatorGoldenSectionTest(
        String testName)
    {
        super(testName);
    }

    @Override
    public LineBracketInterpolatorGoldenSection createInstance()
    {
        return new LineBracketInterpolatorGoldenSection();
    }

    /**
     * Tests setTolerance of class LineBracketInterpolatorGoldenSection with bad
     * values.
     */
    public void testSetToleranceBad()
    {
        final LineBracketInterpolatorGoldenSection instance =
            new LineBracketInterpolatorGoldenSection();
        for (final double bad : new double[] {0.0, Double.NaN})
        {
            assertThrows(IllegalArgumentException.class, () ->
                instance.setTolerance(bad));
        }
    }
}
