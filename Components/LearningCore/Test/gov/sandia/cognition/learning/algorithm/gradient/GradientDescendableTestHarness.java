/*
 * File:                GradientDescendableTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Framework Lite
 *
 * Copyright March 1, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 *
 */
package gov.sandia.cognition.learning.algorithm.gradient;

import gov.sandia.cognition.math.matrix.DifferentiableVectorFunction;
import junit.framework.*;
import gov.sandia.cognition.math.matrix.Vector;
import java.util.Random;

/**
 * Unit tests for GradientDescendableTest
 *
 * @author Kevin R. Dixon
 * @since  1.0
 */
public class GradientDescendableTestHarness extends TestCase
{
    protected Random random = new Random(1);
    
    public GradientDescendableTestHarness(String testName)
    {
        super(testName);
    }

    public static double EPS = 1e-4;
    
    /**
     * Tests the first-order approximation power of the gradient!
     * @param instance 
     * @param input 
     */
    public static void testGradient(
        GradientDescendable instance,
        Vector input )
    {
        
        System.out.print( "testGradient: " + instance.getClass().getSimpleName() );

        // Compare the "claimed" actual gradient to a forward-difference one.
        // The theory here is that I believe the approximation algorithm
        // produces reasonable results, so the actual should be close to the
        // forward-difference approximation
        double error = new GradientChecker().computeParameterGradientError(
            instance, input );
        System.out.println( " Error = " + error );
        assertEquals( 0.0, error, EPS );
    }
    
    
    /**
     * Tests the derivative of a function with respect to its input by
     * comparing it to a forward-difference approximation.
     * @param function
     * @param input
     */
    public static void testDifferentiate(
        DifferentiableVectorFunction function,
        Vector input )
    {
        System.out.print( "testDifferentiate: "
            + function.getClass().getSimpleName() );

        double error = new GradientChecker().computeInputGradientError(
            function, input );
        System.out.println( " Error = " + error );
        assertEquals( 0.0, error, EPS );
    }

}
