/*
 * File:                SumSquaredErrorCostFunctionTest.java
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
package gov.sandia.cognition.learning.function.cost;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.algorithm.gradient.GradientDescendableApproximator;
import gov.sandia.cognition.learning.algorithm.regression.ParameterDifferentiableCostMinimizer;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.DefaultWeightedInputOutputPair;
import gov.sandia.cognition.learning.data.DefaultWeightedTargetEstimatePair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.data.TargetEstimatePair;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.NumericalDifferentiator;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.signals.LinearDynamicalSystem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;

/**
 * JUnit tests for class SumSquaredErrorCostFunctionTest
 * @author Kevin R. Dixon
 */
public class SumSquaredErrorCostFunctionTest
    extends SupervisedCostFunctionTestHarness<Vector,Vector>
{

    /**
     * Entry point for JUnit tests for class SumSquaredErrorCostFunctionTest
     * @param testName name of this test
     */
    public SumSquaredErrorCostFunctionTest(
        String testName)
    {
        super(testName);
    }


    @Override
    public SumSquaredErrorCostFunction createInstance()
    {
        return new SumSquaredErrorCostFunction( this.createRandomCostParameters() );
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
     * Test of clone method, of class SumSquaredErrorCostFunction.
     */
    public void testConstructors()
    {
        System.out.println( "constructors" );
        
        SumSquaredErrorCostFunction sse = new SumSquaredErrorCostFunction();
        assertNull( sse.getCostParameters() );
        Collection<? extends InputOutputPair<Vector,Vector>> data = this.createRandomCostParameters();
        sse = new SumSquaredErrorCostFunction(data);
        assertNotNull(sse.getCostParameters());
        assertSame(data, sse.getCostParameters());
        
    }

    /**
     * Test of evaluatePerformance method, of class SumSquaredErrorCostFunction.
     */
    @Override
    public void testKnownValues()
    {
        System.out.println( "evaluatePerformance" );
        
        SumSquaredErrorCostFunction instance = this.createInstance();
        Evaluator<? super Vector, ? extends Vector> f = this.createEvaluator();
        Collection<TargetEstimatePair<Vector,Vector>> ted = this.createTargetEstimatePairs(instance, f);
        double actual = 0.0;
        double weightSum = 0.0;
        for( InputOutputPair<? extends Vector,Vector> sample : instance.getCostParameters() )
        {
            Vector input = sample.getInput();
            Vector output = sample.getOutput();
            Vector estimate = f.evaluate( input );
            double weight = DatasetUtil.getWeight(sample);
            actual += weight * output.minus( estimate ).norm2Squared();
            weightSum += weight;
            ted.add(DefaultWeightedTargetEstimatePair.create(
                output, estimate, weight) );
        }
        
        actual /= (weightSum*2.0);
        
        assertEquals( actual, instance.evaluatePerformance( ted ), TOLERANCE );
        assertEquals( instance.evaluate( f ), instance.evaluatePerformance( ted ), TOLERANCE );

        SumSquaredErrorCostFunction dummy = new SumSquaredErrorCostFunction(
            new LinkedList<InputOutputPair<Vector,Vector>>());
        assertEquals( 0.0, dummy.evaluate(f) );

    }

    /**
     * Test of computeParameterGradient method, of class SumSquaredErrorCostFunction.
     */
    public void testComputeParameterGradient()
    {
        System.out.println( "computeParameterGradient" );
        
        SumSquaredErrorCostFunction instance = this.createInstance();
        
        // Compare with a numerical gradient of the cost itself, rather than
        // repeating the formula. Weights are random.
        MultivariateDiscriminant fhat = this.createEvaluator();
        Vector expected = NumericalDifferentiator.VectorJacobian.differentiate(
            fhat,
            new ParameterDifferentiableCostMinimizer.ParameterCostEvaluatorDerivativeBased(
                fhat.clone(), instance ),
            1e-6 );
        assertTrue( expected.equals(
            instance.computeParameterGradient( fhat ), TOLERANCE ) );

        SumSquaredErrorCostFunction dummy = new SumSquaredErrorCostFunction(
            new LinkedList<InputOutputPair<Vector,Vector>>());
        try
        {
            dummy.computeParameterGradient(fhat);
            fail( "Should fail without data!" );
        }
        catch (Exception e)
        {
            System.out.println( "Good: " + e );
        }

    }
    
    /**
     * Test of computeParameterGradient method, of class SumSquaredErrorCostFunction.
     */
    public void testCache()
    {
        System.out.println( "cache" );

        SumSquaredErrorCostFunction instance = this.createInstance();
        MultivariateDiscriminant fhat = this.createEvaluator();
        SumSquaredErrorCostFunction.Cache cache = 
            SumSquaredErrorCostFunction.Cache.compute( fhat, instance.getCostParameters() );
        
        assertEquals( instance.evaluate( fhat ), cache.parameterCost, TOLERANCE );
        assertEquals( instance.computeParameterGradient( fhat ), cache.Jte );
        
    }

    /**
     * Test of computeParameterGradient method and Cache, of class
     * SumSquaredErrorCostFunction, against known values.
     */
    public void testComputeParameterGradientKnownValues()
    {
        // For f(x) = w * x with x = 1 and a target of 0, the cost is w^2 / 2.
        VectorFactory<?> factory = VectorFactory.getDefault();
        MultivariateDiscriminant function = new MultivariateDiscriminant( 1, 1 );
        function.convertFromVector( factory.copyValues( 2.0 ) );
        LinkedList<InputOutputPair<Vector,Vector>> dataset =
            new LinkedList<InputOutputPair<Vector,Vector>>();
        dataset.add( new DefaultInputOutputPair<Vector,Vector>(
            factory.copyValues( 1.0 ), factory.copyValues( 0.0 ) ) );
        SumSquaredErrorCostFunction instance =
            new SumSquaredErrorCostFunction( dataset );

        Vector expected = factory.copyValues( 2.0 );
        assertEquals( 2.0, instance.evaluate( function ) );
        assertEquals( expected, instance.computeParameterGradient( function ) );

        SumSquaredErrorCostFunction.Cache cache =
            SumSquaredErrorCostFunction.Cache.compute( function, dataset );
        assertEquals( 2.0, cache.parameterCost );
        assertEquals( expected, cache.Jte );
        assertEquals( 1.0, cache.J.getElement( 0, 0 ) );
        assertEquals( 1.0, cache.JtJ.getElement( 0, 0 ) );

        // The Gauss-Newton step goes from w = 2 straight to the minimum at 0.
        assertTrue( expected.equals(
            cache.JtJ.solve( cache.Jte ), TOLERANCE ) );
    }

    /**
     * Test of JtJ in Cache, of class SumSquaredErrorCostFunction.
     */
    public void testCacheJtJ()
    {
        // The second derivatives of the cost of a linear function are exactly
        // JtJ. Weights are random and there are several outputs.
        SumSquaredErrorCostFunction instance = this.createInstance();
        MultivariateDiscriminant function = this.createEvaluator();
        final ParameterDifferentiableCostMinimizer.ParameterCostEvaluatorDerivativeBased cost =
            new ParameterDifferentiableCostMinimizer.ParameterCostEvaluatorDerivativeBased(
                function.clone(), instance );
        Matrix expected = NumericalDifferentiator.MatrixJacobian.differentiate(
            function.convertToVector(), cost::differentiate, 1e-3 );
        SumSquaredErrorCostFunction.Cache cache =
            SumSquaredErrorCostFunction.Cache.compute(
                function, instance.getCostParameters() );
        assertTrue( expected.equals( cache.JtJ, TOLERANCE ) );

        // Jacobians that cancel must not cancel in JtJ. For f(x) = w * x with
        // inputs of 1 and -1, it is (1 * 1 + 3 * 1) / 4 with weights 1 and 3.
        VectorFactory<?> factory = VectorFactory.getDefault();
        LinkedList<InputOutputPair<Vector,Vector>> dataset =
            new LinkedList<InputOutputPair<Vector,Vector>>();
        dataset.add( new DefaultWeightedInputOutputPair<Vector,Vector>(
            factory.copyValues( 1.0 ), factory.copyValues( 0.0 ), 1.0 ) );
        dataset.add( new DefaultWeightedInputOutputPair<Vector,Vector>(
            factory.copyValues( -1.0 ), factory.copyValues( 0.0 ), 3.0 ) );
        cache = SumSquaredErrorCostFunction.Cache.compute(
            new MultivariateDiscriminant( 1, 1 ), dataset );
        assertEquals( 1.0, cache.JtJ.getElement( 0, 0 ) );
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
        final Vector expected = factory.copyValues(4.125 / 2.0, 5.0 / 2.0);
        final Vector result = new SumSquaredErrorCostFunction(data)
            .computeParameterGradient(
                new GradientDescendableApproximator(function));
        assertTrue(expected.equals(result, TOLERANCE));
        assertEquals(factory.copyValues(2.75), function.getState());

        // The cache computes the same gradient.
        function.setState(factory.copyValues(1.0));
        final SumSquaredErrorCostFunction.Cache cache =
            SumSquaredErrorCostFunction.Cache.compute(
                new GradientDescendableApproximator(function), data);
        assertTrue(expected.equals(cache.Jte, TOLERANCE));
        assertEquals(2.5 / 2.0, cache.J.getElement(0, 0), TOLERANCE);
        assertEquals(3.0 / 2.0, cache.J.getElement(0, 1), TOLERANCE);
        assertEquals(factory.copyValues(2.75), function.getState());
    }

}
