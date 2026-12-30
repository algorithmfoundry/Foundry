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
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.statistics.Distribution;
import gov.sandia.cognition.statistics.distribution.IndependentVectorDistribution;
import gov.sandia.cognition.statistics.distribution.UniformDistribution;
import gov.sandia.cognition.testutil.AssertUtil;
import gov.sandia.cognition.testutil.CloneChecker;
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

        final Distribution<Vector> inputs = new IndependentVectorDistribution(
            3, new UniformDistribution(-1.0, 1.0));
        ArrayList<InputOutputPair<Vector, Vector>> data =
            DatasetUtil.createInputOutputPairs(
                inputs.sample(random, 20), target);

        GaussNewtonAlgorithm instance =
            this.createInstance( new MultivariateDiscriminant( 3, 1 ) );
        Vector result = instance.learn( data ).convertToVector();
        AssertUtil.assertEquals( target.convertToVector(), result, 1e-5 );
    }

    /**
     * Test of clone method, of class GaussNewtonAlgorithm.
     */
    public void testClone()
    {
        CloneChecker.check(this.createInstance(new MultivariateDiscriminant(3, 1)));
    }

}
