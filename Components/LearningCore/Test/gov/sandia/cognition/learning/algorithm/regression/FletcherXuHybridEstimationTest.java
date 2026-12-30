/*
 * File:                FletcherXuHybridEstimationTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Jul 5, 2008, Sandia Corporation.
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
import gov.sandia.cognition.learning.function.cost.SumSquaredErrorCostFunction;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.learning.function.vector.ThreeLayerFeedforwardNeuralNetwork;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.testutil.CloneChecker;
import java.util.ArrayList;
import java.util.Random;
import static org.junit.Assert.assertThrows;

/**
 * JUnit tests for class FletcherXuHybridEstimationTest
 * @author Kevin R. Dixon
 */
public class FletcherXuHybridEstimationTest
    extends SupervisedLearnerTestHarness
{

    /**
     * Entry point for JUnit tests for class FletcherXuHybridEstimationTest
     * @param testName name of this test
     */
    public FletcherXuHybridEstimationTest(
        String testName)
    {
        super(testName);
    }

    @Override
    public FletcherXuHybridEstimation createInstance(
        GradientDescendable objectToOptimize )
    {
        FletcherXuHybridEstimation fx = new FletcherXuHybridEstimation();
        fx.setObjectToOptimize( objectToOptimize );
        return fx;
    }

    /**
     * Tests learning a neural network from noisy examples.
     */
    public void testLearnNeuralNetwork()
    {
        Random random = new Random( 1 );
        VectorFactory<?> factory = VectorFactory.getDefault();
        ThreeLayerFeedforwardNeuralNetwork target =
            new ThreeLayerFeedforwardNeuralNetwork( 3, 4, 2 );
        ThreeLayerFeedforwardNeuralNetwork initial =
            new ThreeLayerFeedforwardNeuralNetwork( 3, 4, 2 );
        int numParameters = target.convertToVector().getDimensionality();
        target.convertFromVector(
            factory.createUniformRandom( numParameters, -2.0, 2.0, random ) );
        initial.convertFromVector(
            factory.createUniformRandom( numParameters, -1.0, 1.0, random ) );

        ArrayList<InputOutputPair<Vector, Vector>> data =
            new ArrayList<InputOutputPair<Vector, Vector>>();
        for( int i = 0; i < 100; i++ )
        {
            Vector input = factory.createUniformRandom( 3, -1.0, 1.0, random );
            Vector noise = factory.createUniformRandom( 2, -0.1, 0.1, random );
            data.add( new DefaultInputOutputPair<Vector, Vector>(
                input, target.evaluate( input ).plus( noise ) ) );
        }

        // The best fit to the data costs no more than the network that
        // generated it.
        GradientDescendable result = this.createInstance( initial ).learn( data );
        SumSquaredErrorCostFunction cost = new SumSquaredErrorCostFunction( data );
        assertTrue( cost.evaluate( result ) <= cost.evaluate( target ) );
    }

    /**
     * Tests setReductionTest of class FletcherXuHybridEstimation with bad
     * values.
     */
    public void testSetReductionTestBad()
    {
        final FletcherXuHybridEstimation instance =
            new FletcherXuHybridEstimation();
        for (final double bad : new double[] {-0.1, 1.1, Double.NaN})
        {
            assertThrows(IllegalArgumentException.class, () ->
                instance.setReductionTest(bad));
        }
    }

    /**
     * Test of clone method, of class FletcherXuHybridEstimation.
     */
    public void testClone()
    {
        CloneChecker.check(this.createInstance(new MultivariateDiscriminant(3, 1)));
    }

}
