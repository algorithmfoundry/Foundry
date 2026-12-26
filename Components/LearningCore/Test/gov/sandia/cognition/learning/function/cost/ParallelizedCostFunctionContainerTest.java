/*
 * File:                ParallelizedCostFunctionContainerTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Sep 22, 2008, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. 
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */
package gov.sandia.cognition.learning.function.cost;

import gov.sandia.cognition.algorithm.ParallelUtil;
import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.algorithm.gradient.GradientDescendable;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.DefaultTargetEstimatePair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.data.TargetEstimatePair;
import gov.sandia.cognition.learning.function.vector.LinearVectorFunction;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import java.util.ArrayList;
import java.util.Random;
import junit.framework.TestCase;

/**
 * JUnit tests for class ParallelizedCostFunctionContainerTest
 * @author Kevin R. Dixon
 */
public class ParallelizedCostFunctionContainerTest
    extends TestCase
{

    /**
     * Entry point for JUnit tests for class ParallelizedCostFunctionContainerTest
     * @param testName name of this test
     */
    public ParallelizedCostFunctionContainerTest(
        String testName)
    {
        super(testName);
    }
    
    /**
     * Random
     */
    public Random RANDOM = new Random( 0 );

    /**
     * Test of getCostFunction method, of class ParallelizedCostFunctionContainer.
     */
    public void testGetCostFunction()
    {
        System.out.println( "getCostFunction" );
        ParallelizedCostFunctionContainer instance = new ParallelizedCostFunctionContainer();
        assertNull( instance.getCostFunction() );
        SumSquaredErrorCostFunction costFunction = new SumSquaredErrorCostFunction();
        instance.setCostFunction( costFunction );
        assertSame( costFunction, instance.getCostFunction() );
        
        instance = new ParallelizedCostFunctionContainer( costFunction );
        assertSame( costFunction, instance.getCostFunction() );
    }

    /**
     * Test of setCostFunction method, of class ParallelizedCostFunctionContainer.
     */
    public void testSetCostFunction()
    {
        System.out.println( "setCostFunction" );
        ParallelizedCostFunctionContainer instance = new ParallelizedCostFunctionContainer();
        assertNull( instance.getCostFunction() );
        SumSquaredErrorCostFunction costFunction = new SumSquaredErrorCostFunction();
        instance.setCostFunction( costFunction );
        assertSame( costFunction, instance.getCostFunction() );
    }

    /**
     * Test of createPartitions method, of class ParallelizedCostFunctionContainer.
     */
    public void testCreatePartitions()
    {
        System.out.println( "createPartitions" );
        ParallelizedCostFunctionContainer instance = new ParallelizedCostFunctionContainer();
        try
        {
            instance.createPartitions();
            fail( "Should have thrown null-pointer exception since we have not set the cost function!" );
        }
        catch (Exception e)
        {
            System.out.println( "Good: " + e );
        }

    }

    /**
     * Test of createThreadPool method, of class ParallelizedCostFunctionContainer.
     */
    public void testCreateThreadPool()
    {
        System.out.println( "createThreadPool" );
        ParallelizedCostFunctionContainer instance = new ParallelizedCostFunctionContainer();
        instance.createThreadPool();
    }

    /**
     * Test of clone method, of class ParallelizedCostFunctionContainer.
     */
    public void testClone()
    {
        System.out.println( "clone" );
        ParallelizedCostFunctionContainer instance = new ParallelizedCostFunctionContainer();
        instance.setCostFunction( new SumSquaredErrorCostFunction() );
        ParallelizedCostFunctionContainer clone = instance.clone();
        assertNotNull( clone );
        assertNotSame( instance, clone );
        assertNotSame( instance.getCostFunction(), clone.getCostFunction() );
        assertNotSame( instance.getThreadPool(), clone.getThreadPool() );
        assertEquals( instance.getNumThreads(), clone.getNumThreads() );
    }

    /**
     * Test of evaluate method, of class ParallelizedCostFunctionContainer.
     */
    public void testEvaluate()
    {
        System.out.println( "evaluate" );
        
        int num = 100;
        int dim = 3;
        double r = 1.0;
        
        MultivariateDiscriminant f = new MultivariateDiscriminant(
            MatrixFactory.getDefault().createUniformRandom( dim, dim, -r, r, RANDOM ) );
            
            new LinearVectorFunction( RANDOM.nextDouble() );
            
        ArrayList<InputOutputPair<Vector,Vector>> data =
            new ArrayList<InputOutputPair<Vector, Vector>>( num );
        for( int n = 0; n < num; n++ )
        {
            data.add( new DefaultInputOutputPair<Vector, Vector>(
                VectorFactory.getDefault().createUniformRandom( dim, -r, r, RANDOM ),
                VectorFactory.getDefault().createUniformRandom( dim, -r, r, RANDOM ) ) );
        }
        
        ParallelizedCostFunctionContainer instance = new ParallelizedCostFunctionContainer();
        SumSquaredErrorCostFunction costFunction = new SumSquaredErrorCostFunction();
        instance.setCostFunction( costFunction );
        instance.setThreadPool( ParallelUtil.createThreadPool( 10 ) );
        instance.setCostParameters( data );
        
        Double result = instance.evaluate( f );
        
        costFunction.setCostParameters( data );
        assertEquals( costFunction.evaluate( f ), result, 1e-5 );

    }

    /**
     * Test of evaluatePerformance method, of class ParallelizedCostFunctionContainer.
     */
    public void testEvaluatePerformance()
    {
        System.out.println( "evaluatePerformance" );
        ParallelizedCostFunctionContainer instance = new ParallelizedCostFunctionContainer();
        instance.setCostFunction( new SumSquaredErrorCostFunction() );
        
        int dim = 3;
        double r = 1.0;
        int num = 10;
        ArrayList<TargetEstimatePair<Vector,Vector>> data =
            new ArrayList<TargetEstimatePair<Vector, Vector>>( num );
        for( int n = 0; n < num; n++ )
        {
            data.add(new DefaultTargetEstimatePair<Vector, Vector>(
                VectorFactory.getDefault().createUniformRandom( dim, -r, r, RANDOM ),
                VectorFactory.getDefault().createUniformRandom( dim, -r, r, RANDOM ) ) );
        }        
        Double result = instance.evaluatePerformance( data );
        assertEquals( instance.getCostFunction().evaluatePerformance( data ), result );

    }

    /**
     * Test of computeParameterGradient method, of class ParallelizedCostFunctionContainer.
     */
    public void testComputeParameterGradient()
    {
        System.out.println( "computeParameterGradient" );
        
        int num = 100;
        int dim = 3;
        double r = 1.0;
        
        MultivariateDiscriminant f = new MultivariateDiscriminant(
            MatrixFactory.getDefault().createUniformRandom( dim, dim, -r, r, RANDOM ) );
            
            new LinearVectorFunction( RANDOM.nextDouble() );
            
        ArrayList<InputOutputPair<Vector,Vector>> data =
            new ArrayList<InputOutputPair<Vector, Vector>>( num );
        for( int n = 0; n < num; n++ )
        {
            data.add( new DefaultInputOutputPair<Vector, Vector>(
                VectorFactory.getDefault().createUniformRandom( dim, -r, r, RANDOM ),
                VectorFactory.getDefault().createUniformRandom( dim, -r, r, RANDOM ) ) );
        }
        
        ParallelizedCostFunctionContainer instance = new ParallelizedCostFunctionContainer();
        SumSquaredErrorCostFunction costFunction = new SumSquaredErrorCostFunction();
        instance.setCostFunction( costFunction );
        instance.setCostParameters( data );

        instance.setThreadPool( ParallelUtil.createThreadPool( 1 ));
        Vector result = instance.computeParameterGradient( f );
        instance.getCostFunction().setCostParameters( data );
        Vector expected = instance.getCostFunction().computeParameterGradient( f );
        if( !result.equals( expected, 1e-5 ) )
        {
            assertEquals( expected, result );
        }
        
    }

    /**
     * Test of evaluate and computeParameterGradient with fewer examples than
     * threads, of class ParallelizedCostFunctionContainer.
     */
    public void testFewerExamplesThanThreads()
    {
        int dim = 3;
        double r = 1.0;
        int numThreads = 4;

        MultivariateDiscriminant f = new MultivariateDiscriminant(
            MatrixFactory.getDefault().createUniformRandom( dim, dim, -r, r, RANDOM ) );
        SumSquaredErrorCostFunction costFunction = new SumSquaredErrorCostFunction();
        ParallelizedCostFunctionContainer instance = new ParallelizedCostFunctionContainer(
            costFunction, ParallelUtil.createThreadPool( numThreads ) );

        ArrayList<InputOutputPair<Vector, Vector>> data =
            new ArrayList<InputOutputPair<Vector, Vector>>();
        for( int num = 1; num <= numThreads + 1; num++ )
        {
            data.add( new DefaultInputOutputPair<Vector, Vector>(
                VectorFactory.getDefault().createUniformRandom( dim, -r, r, RANDOM ),
                VectorFactory.getDefault().createUniformRandom( dim, -r, r, RANDOM ) ) );
            instance.setCostParameters( data );
            costFunction.setCostParameters( data );

            assertEquals( costFunction.evaluate( f ), instance.evaluate( f ), 1e-5 );
            assertTrue( costFunction.computeParameterGradient( f ).equals(
                instance.computeParameterGradient( f ), 1e-5 ) );
        }
    }

    /**
     * Test of evaluate and computeParameterGradient without any examples, of
     * class ParallelizedCostFunctionContainer.
     */
    public void testNoExamples()
    {
        MultivariateDiscriminant f = new MultivariateDiscriminant( 1, 1 );
        ParallelizedCostFunctionContainer instance = new ParallelizedCostFunctionContainer(
            new SumSquaredErrorCostFunction(), ParallelUtil.createThreadPool( 4 ) );
        instance.setCostParameters( new ArrayList<InputOutputPair<Vector, Vector>>() );

        assertEquals( 0.0, instance.evaluate( f ), 0.0 );

        boolean exceptionThrown = false;
        try
        {
            instance.computeParameterGradient( f );
        }
        catch (IllegalArgumentException e)
        {
            exceptionThrown = true;
        }
        finally
        {
            assertTrue( exceptionThrown );
        }
    }

    /**
     * Tests that an exception from computing part of the cost reaches the
     * caller.
     */
    public void testEvaluateFailure()
    {
        final IllegalStateException failure = new IllegalStateException();
        ParallelizedCostFunctionContainer instance = this.createFailing( failure );
        boolean exceptionThrown = false;
        try
        {
            instance.evaluate( new MultivariateDiscriminant( 1, 1 ) );
        }
        catch (RuntimeException e)
        {
            exceptionThrown = true;
            assertSame( failure, e.getCause().getCause() );
        }
        finally
        {
            assertTrue( exceptionThrown );
        }
    }

    /**
     * Tests that an exception from computing part of the gradient reaches the
     * caller.
     */
    public void testComputeParameterGradientFailure()
    {
        final IllegalStateException failure = new IllegalStateException();
        ParallelizedCostFunctionContainer instance = this.createFailing( failure );
        boolean exceptionThrown = false;
        try
        {
            instance.computeParameterGradient( new MultivariateDiscriminant( 1, 1 ) );
        }
        catch (RuntimeException e)
        {
            exceptionThrown = true;
            assertSame( failure, e.getCause().getCause() );
        }
        finally
        {
            assertTrue( exceptionThrown );
        }
    }

    /**
     * Creates a container whose cost function always throws an exception.
     *
     * @param   failure
     *      The exception to throw.
     * @return
     *      The container, with one example.
     */
    private ParallelizedCostFunctionContainer createFailing(
        final RuntimeException failure )
    {
        ParallelizedCostFunctionContainer instance = new ParallelizedCostFunctionContainer(
            new SumSquaredErrorCostFunction()
        {
            @Override
            public Object evaluatePartial(
                Evaluator<? super Vector, ? extends Vector> evaluator )
            {
                throw failure;
            }

            @Override
            public Object computeParameterGradientPartial(
                GradientDescendable function )
            {
                throw failure;
            }
        }, ParallelUtil.createThreadPool( 2 ) );
        ArrayList<InputOutputPair<Vector, Vector>> data =
            new ArrayList<InputOutputPair<Vector, Vector>>();
        data.add( new DefaultInputOutputPair<Vector, Vector>(
            VectorFactory.getDefault().copyValues( 1.0 ),
            VectorFactory.getDefault().copyValues( 1.0 ) ) );
        instance.setCostParameters( data );
        return instance;
    }

}
