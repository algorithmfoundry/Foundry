/*
 * File:                MatrixVectorMultiplyFunctionTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright October 5, 2006, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.learning.function.cost;

import gov.sandia.cognition.learning.algorithm.gradient.GradientDescendableApproximator;
import gov.sandia.cognition.learning.algorithm.regression.ParameterDifferentiableCostMinimizer;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.math.matrix.NumericalDifferentiator;
import gov.sandia.cognition.math.signals.LinearDynamicalSystem;
import java.util.ArrayList;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.data.TargetEstimatePair;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import java.util.Collection;

/**
 * This class implements JUnit tests for the following classes:
 *
 *     MeanSquaredErrorCostFunction
 *
 * @author Kevin R. Dixon
 * @since 1.0
 */
public class MeanSquaredErrorCostFunctionTest 
    extends SupervisedCostFunctionTestHarness<Vector,Vector>
{

    /**
     * Creates a new instance of MeanSquaredErrorCostFunctionTest.
     *
     * @param  testName The test name.
     */
    public MeanSquaredErrorCostFunctionTest(
        String testName)
    {
        super(testName);
    }


    @Override
    public MeanSquaredErrorCostFunction createInstance()
    {
        return new MeanSquaredErrorCostFunction( this.createRandomCostParameters() );
    }

    @Override
    public Collection<? extends InputOutputPair<Vector, Vector>> createRandomCostParameters()
    {
        return this.createVectorCostParameters();
    }

    @Override
    public MultivariateDiscriminant createEvaluator()
    {
        return this.createVectorFunction();
    }

    /**
     * Constructors
     */
    @Override
    public void testConstructors()
    {
        MeanSquaredErrorCostFunction instance = new MeanSquaredErrorCostFunction();
        assertNull(instance.getCostParameters());        
        instance = new MeanSquaredErrorCostFunction(this.createRandomCostParameters());
        assertNotNull(instance.getCostParameters());
    }
    

    /**
     * Test of evaluate method, of class MeanSquaredErrorCostFunction.
     */
    @Override
    public void testKnownValues()
    {
        System.out.println("evaluate");

        MeanSquaredErrorCostFunction costFunction = this.createInstance();
        MultivariateDiscriminant estimateFunction = this.createEvaluator();
        double totalSquaredError = 0.0;
        double weightSum = 0.0;

        Collection<TargetEstimatePair<Vector,Vector>> tepairs =
            this.createTargetEstimatePairs(costFunction, estimateFunction);
        for( TargetEstimatePair<Vector,Vector> pair : tepairs )
        {
            Vector error = pair.getTarget().minus( pair.getEstimate() );
            double weight = DatasetUtil.getWeight(pair);
            totalSquaredError += weight * error.norm2Squared();
            weightSum += weight;
        }

        double expected = totalSquaredError / weightSum;
        
        double result = costFunction.evaluate( estimateFunction );
        assertEquals( expected, result, TOLERANCE );
    }


    /**
     * Test of differentiate method, of class MeanSquaredErrorCostFunction.
     */
    public void testDifferentiate()
    {
        System.out.println("differentiate");
        
        MultivariateDiscriminant targetFunction = this.createEvaluator();
        MultivariateDiscriminant estimateFunction = this.createEvaluator();
        
        ArrayList<InputOutputPair<Vector,Vector>> dataset = 
            new ArrayList<InputOutputPair<Vector,Vector>>();
        MeanSquaredErrorCostFunction dummy = 
            new MeanSquaredErrorCostFunction( dataset );
        assertNull( dummy.computeParameterGradient(targetFunction) );


        // Compare with a numerical gradient of the cost itself, rather than
        // repeating the formula. Weights are random.
        MeanSquaredErrorCostFunction costFunction = this.createInstance();
        Vector expected = NumericalDifferentiator.VectorJacobian.differentiate(
            estimateFunction,
            new ParameterDifferentiableCostMinimizer.ParameterCostEvaluatorDerivativeBased(
                estimateFunction.clone(), costFunction ),
            1e-6 );
        Vector result = costFunction.computeParameterGradient( estimateFunction );
        assertTrue( expected.equals( result, TOLERANCE ) );
    }

    /**
     * Test of computeParameterGradient method, of class
     * MeanSquaredErrorCostFunction, against known values.
     */
    public void testComputeParameterGradientKnownValues()
    {
        // For f(x) = w * x with x = 1 and a target of 0, the cost is w^2.
        VectorFactory<?> factory = VectorFactory.getDefault();
        MultivariateDiscriminant function = new MultivariateDiscriminant( 1, 1 );
        function.convertFromVector( factory.copyValues( 2.0 ) );
        ArrayList<InputOutputPair<Vector,Vector>> dataset =
            new ArrayList<InputOutputPair<Vector,Vector>>();
        dataset.add( new DefaultInputOutputPair<Vector,Vector>(
            factory.copyValues( 1.0 ), factory.copyValues( 0.0 ) ) );
        MeanSquaredErrorCostFunction instance =
            new MeanSquaredErrorCostFunction( dataset );

        assertEquals( 4.0, instance.evaluate( function ) );
        assertEquals( factory.copyValues( 4.0 ),
            instance.computeParameterGradient( function ) );
    }

    /**
     * Tests that the gradient for each example of a stateful function is taken
     * from the same state as its error.
     */
    public void testComputeParameterGradientStateful()
    {
        final VectorFactory<?> factory = VectorFactory.getDefault();
        final LinearDynamicalSystem function = new LinearDynamicalSystem(1, 1);
        function.convertFromVector(factory.copyValues(0.5, 1.0));
        final ArrayList<InputOutputPair<Vector, Vector>> data =
            new ArrayList<InputOutputPair<Vector, Vector>>();
        data.add(DefaultInputOutputPair.create(
            (Vector) factory.copyValues(1.0), (Vector) factory.copyValues(0.0)));
        data.add(DefaultInputOutputPair.create(
            (Vector) factory.copyValues(2.0), (Vector) factory.copyValues(1.0)));

        // From state 1, the errors are 1.5 and 1.75, and the gradients are the
        // states and inputs: (1, 1) and (1.5, 2).
        function.setState(factory.copyValues(1.0));
        final Vector result = new MeanSquaredErrorCostFunction(data)
            .computeParameterGradient(
                new GradientDescendableApproximator(function));
        assertTrue(factory.copyValues(4.125, 5.0).equals(
            result, TOLERANCE));
        assertEquals(factory.copyValues(2.75), function.getState());
    }

}
