/*
 * File:                GaussNewtonAlgorithmTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Jul 4, 2008, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. 
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */
package gov.sandia.cognition.learning.algorithm.regression;

import gov.sandia.cognition.learning.algorithm.SupervisedLearnerTestHarness;
import gov.sandia.cognition.learning.algorithm.gradient.GradientDescendable;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import java.util.ArrayList;
import java.util.Random;

/**
 * JUnit tests for class GaussNewtonAlgorithmTest
 * @author Kevin R. Dixon
 */
public class GaussNewtonAlgorithmTest
    extends SupervisedLearnerTestHarness
{

    /**
     * Entry point for JUnit tests for class GaussNewtonAlgorithmTest
     * @param testName name of this test
     */
    public GaussNewtonAlgorithmTest(
        String testName)
    {
        super(testName);
    }

    @Override
    public GaussNewtonAlgorithm createInstance(
        GradientDescendable objectToOptimize )
    {
        GaussNewtonAlgorithm gna = new GaussNewtonAlgorithm();
        gna.setObjectToOptimize( objectToOptimize );
        return gna;
    }

    /**
     * Tests learning a linear function with several inputs.
     */
    public void testLearnLinearFunction()
    {
        Random random = new Random( 1 );
        VectorFactory<?> factory = VectorFactory.getDefault();
        MultivariateDiscriminant target = new MultivariateDiscriminant( 3, 1 );
        target.convertFromVector( factory.copyValues( 1.0, -2.0, 0.5 ) );

        ArrayList<InputOutputPair<Vector, Vector>> data =
            new ArrayList<InputOutputPair<Vector, Vector>>();
        for( int i = 0; i < 20; i++ )
        {
            Vector input = factory.createUniformRandom( 3, -1.0, 1.0, random );
            data.add( new DefaultInputOutputPair<Vector, Vector>(
                input, target.evaluate( input ) ) );
        }

        GaussNewtonAlgorithm instance =
            this.createInstance( new MultivariateDiscriminant( 3, 1 ) );
        Vector result = instance.learn( data ).convertToVector();
        assertTrue( target.convertToVector().equals( result, 1e-5 ) );
    }

}
