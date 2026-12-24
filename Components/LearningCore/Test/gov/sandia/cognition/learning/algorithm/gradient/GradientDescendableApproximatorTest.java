/*
 * File:                GradientDescendableApproximatorTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright November 12, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.learning.algorithm.gradient;

import gov.sandia.cognition.evaluator.AbstractStatefulEvaluator;
import gov.sandia.cognition.learning.function.scalar.AtanFunction;
import gov.sandia.cognition.learning.function.vector.DifferentiableGeneralizedLinearModel;
import gov.sandia.cognition.learning.function.vector.ElementWiseDifferentiableVectorFunction;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.VectorizableVectorFunction;
import gov.sandia.cognition.math.signals.LinearDynamicalSystem;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import java.util.Random;
import junit.framework.TestCase;

/**
 *
 * @author Kevin R. Dixon
 */
public class GradientDescendableApproximatorTest extends TestCase
{

    public GradientDescendableApproximatorTest(String testName)
    {
        super(testName);
    }

    int NUM_INPUTS = 3;

    int NUM_OUTPUTS = 2;

    double DELTA_SIZE = 1e-5;
    
    /** The random number generator for the tests. */
    private Random random = new Random(1);

    public static class F1
        extends MultivariateDiscriminant
    {

        public int evals = 0;
        

        public F1(
            int numInputs,
            int numOutputs,
            Random random)
        {
            super(MatrixFactory.getDefault().createUniformRandom(numOutputs, numInputs, -10.0, 10.0, random));
        }

        public F1(
            F1 other)
        {
            super(other);
        }

        public F1 clone()
        {
            return new F1(this);
        }

        public Vector evaluate(
            Vector input)
        {
            this.evals++;
            return super.evaluate(input);
        }

    }

    public static class F2
        extends DifferentiableGeneralizedLinearModel
    {

        public int evals = 0;

        public F2(
            int numInputs,
            int numOutputs,
            Random random)
        {
            super(new MultivariateDiscriminant(
                MatrixFactory.getDefault().createUniformRandom(numOutputs, numInputs, -10.0, 10.0, random)),
                new ElementWiseDifferentiableVectorFunction(new AtanFunction(1.0)));
//            super( MatrixFactory.getDefault().createUniformRandom( numOutputs, numInputs, -10.0, 10.0 )
        }

        public F2(
            F2 other)
        {
            super(other);
        }

        public F2 clone()
        {
            return new F2(this);
        }

        public Vector evaluate(
            Vector input)
        {
            this.evals++;
            return super.evaluate(input);
        }

    }

    /**
     * A function that multiplies its input by its parameters. It returns its
     * own parameter vector rather than a copy, and can fail part way through.
     */
    public static class SharedParametersFunction
        extends AbstractCloneableSerializable
        implements VectorizableVectorFunction
    {

        /** The parameters. */
        protected Vector parameters;

        /** The number of evaluations left before it fails. */
        protected int evaluationsLeft;

        /**
         * Creates a new {@link SharedParametersFunction}.
         *
         * @param   parameters
         *      The parameters.
         * @param   evaluationsLeft
         *      The number of evaluations before it fails.
         */
        public SharedParametersFunction(
            final Vector parameters,
            final int evaluationsLeft)
        {
            super();

            this.parameters = parameters;
            this.evaluationsLeft = evaluationsLeft;
        }

        @Override
        public SharedParametersFunction clone()
        {
            final SharedParametersFunction clone =
                (SharedParametersFunction) super.clone();
            clone.parameters = this.parameters.clone();
            return clone;
        }

        @Override
        public Vector evaluate(
            final Vector input)
        {
            if (this.evaluationsLeft <= 0)
            {
                throw new IllegalStateException("No evaluations left.");
            }
            this.evaluationsLeft--;
            return input.dotTimes(this.parameters);
        }

        @Override
        public Vector convertToVector()
        {
            return this.parameters;
        }

        @Override
        public void convertFromVector(
            final Vector parameters)
        {
            // Copy the values, so the vector stays the same object.
            for (int i = 0; i < parameters.getDimensionality(); i++)
            {
                this.parameters.setElement(i, parameters.getElement(i));
            }
        }

    }

    /**
     * A stateful function that adds its input times its parameters to its
     * state. It changes its state object in place and returns it as the output,
     * and can fail after changing it.
     */
    public static class AccumulatingFunction
        extends AbstractStatefulEvaluator<Vector, Vector, Vector>
        implements VectorizableVectorFunction
    {

        /** The parameters. */
        protected Vector parameters;

        /** The number of evaluations left before it fails. */
        protected int evaluationsLeft;

        /**
         * Creates a new {@link AccumulatingFunction}.
         *
         * @param   parameters
         *      The parameters.
         * @param   evaluationsLeft
         *      The number of evaluations before it fails.
         */
        public AccumulatingFunction(
            final Vector parameters,
            final int evaluationsLeft)
        {
            super();

            this.parameters = parameters;
            this.evaluationsLeft = evaluationsLeft;
        }

        @Override
        public AccumulatingFunction clone()
        {
            final AccumulatingFunction clone =
                (AccumulatingFunction) super.clone();
            clone.parameters = this.parameters.clone();
            return clone;
        }

        @Override
        public Vector createDefaultState()
        {
            return VectorFactory.getDefault().createVector(
                this.parameters.getDimensionality());
        }

        @Override
        public Vector evaluate(
            final Vector input)
        {
            final Vector state = this.getState();
            state.plusEquals(input.dotTimes(this.parameters));
            if (this.evaluationsLeft <= 0)
            {
                throw new IllegalStateException("No evaluations left.");
            }
            this.evaluationsLeft--;
            return state;
        }

        @Override
        public Vector convertToVector()
        {
            return this.parameters.clone();
        }

        @Override
        public void convertFromVector(
            final Vector parameters)
        {
            this.parameters = parameters.clone();
        }

    }

    public GradientDescendableApproximator createInstance()
    {
        return new GradientDescendableApproximator(new F2(NUM_INPUTS, NUM_OUTPUTS, random), DELTA_SIZE);
    }

    public void testConstructors()
    {
        System.out.println( "Constructors" );

        GradientDescendableApproximator instance = new GradientDescendableApproximator();
        assertNull( instance.getFunction() );        
    }

    /**
     * Test of clone method, of class gov.sandia.cognition.learning.algorithm.gradient.GradientDescendableApproximator.
     */
    public void testClone()
    {
        System.out.println("clone");

        GradientDescendableApproximator instance = this.createInstance();
        GradientDescendableApproximator clone = instance.clone();


        assertNotSame(instance, clone);
        assertNotSame(instance.getFunction(), clone.getFunction());
        assertEquals(instance.getFunction().convertToVector(), clone.getFunction().convertToVector());
    }

    /**
     * Test of getFunction method, of class gov.sandia.cognition.learning.algorithm.gradient.GradientDescendableApproximator.
     */
    public void testGetFunction()
    {
        System.out.println("getFunction");

        GradientDescendableApproximator instance = this.createInstance();
        assertNotNull(instance);
    }

    /**
     * Test of setFunction method, of class gov.sandia.cognition.learning.algorithm.gradient.GradientDescendableApproximator.
     */
    public void testSetFunction()
    {
        System.out.println("setFunction");

        GradientDescendableApproximator instance = this.createInstance();
        assertNotNull(instance);

        VectorizableVectorFunction f = instance.getFunction();
        instance.setFunction(null);
        assertNull(instance.getFunction());

        instance.setFunction(f);
        assertSame(f, instance.getFunction());

    }

    /**
     * Test of convertToVector method, of class gov.sandia.cognition.learning.algorithm.gradient.GradientDescendableApproximator.
     */
    public void testConvertToVector()
    {
        System.out.println("convertToVector");

        GradientDescendableApproximator instance = this.createInstance();
        assertEquals(instance.getFunction().convertToVector(), instance.convertToVector());

    }

    /**
     * Test of convertFromVector method, of class gov.sandia.cognition.learning.algorithm.gradient.GradientDescendableApproximator.
     */
    public void testConvertFromVector()
    {
        System.out.println("convertFromVector");

        GradientDescendableApproximator instance = this.createInstance();
        GradientDescendableApproximator clone = instance.clone();

        Vector p = instance.convertToVector();
        p.scaleEquals(this.random.nextDouble());
        instance.convertFromVector(p);
        assertEquals(p, instance.convertToVector());

        Vector pc = clone.convertToVector();
        assertFalse(pc.equals(instance.convertToVector()));
        instance.convertFromVector(pc);
        assertEquals(pc, instance.convertToVector());


    }

    /**
     * Test of evaluate method, of class gov.sandia.cognition.learning.algorithm.gradient.GradientDescendableApproximator.
     */
    public void testEvaluate()
    {
        System.out.println("evaluate");


        double r = 1.0;
        Vector input = VectorFactory.getDefault().createUniformRandom(NUM_INPUTS, -r, r, random);
        GradientDescendableApproximator instance = this.createInstance();
        assertEquals(instance.getFunction().evaluate(input), instance.evaluate(input));

    }

    /**
     * Test of computeParameterGradient method, of class gov.sandia.cognition.learning.algorithm.gradient.GradientDescendableApproximator.
     */
    public void testComputeParameterGradient()
    {
        System.out.println("computeParameterGradient");

        double r = 1.0;

        for (int i = 0; i < 10; i++)
        {
            Vector input = VectorFactory.getDefault().createUniformRandom(NUM_INPUTS, -r, r, random);
            GradientDescendableApproximator instance = this.createInstance();

            Matrix Jhat = instance.computeParameterGradient(input);
            Matrix J = ((GradientDescendable) instance.getFunction()).computeParameterGradient(input);

            double delta = J.minus(Jhat).normFrobenius();
            System.out.println("Norm = " + delta);
//                + ", Evals: " + ((F1) instance.getFunction()).evals + " J: " + J.getNumRows() * J.getNumColumns() );

            if (delta > 1e-3)
            {
                System.out.println("Jacobian:\n" + J);
                System.out.println("Jacobian estimate:\n" + Jhat);
            }
            assertEquals(0.0, delta, 1e-3);

        }

    }

    /**
     * Tests that computeParameterGradient leaves the parameters of the function
     * exactly as they were.
     */
    public void testComputeParameterGradientRestoresParameters()
    {
        final Vector input = VectorFactory.getDefault().createUniformRandom(
            NUM_INPUTS, -1.0, 1.0, random);
        final GradientDescendableApproximator instance = this.createInstance();
        final Vector expected = instance.convertToVector().clone();

        final Matrix first = instance.computeParameterGradient(input);
        assertEquals(expected, instance.convertToVector());

        // Repeated calls don't drift.
        for (int i = 0; i < 100; i++)
        {
            assertEquals(first, instance.computeParameterGradient(input));
        }
        assertEquals(expected, instance.convertToVector());
    }

    /**
     * Tests that computeParameterGradient restores the parameters when the
     * function returns its own parameter vector, and when evaluating it fails.
     */
    public void testComputeParameterGradientRestoresSharedParameters()
    {
        final VectorFactory<?> factory = VectorFactory.getDefault();
        final Vector input = factory.copyValues(3.0, 4.0);
        final Vector expected = factory.copyValues(1.0, 2.0);

        // It takes three evaluations: one for the original parameters and one
        // for each of the two parameters.
        final SharedParametersFunction function =
            new SharedParametersFunction(expected.clone(), 3);
        final Matrix gradient =
            GradientDescendableApproximator.computeParameterGradient(
                function, input, DELTA_SIZE);
        assertTrue(gradient.equals(
            MatrixFactory.getDefault().createDiagonal(input), 1e-5));
        assertEquals(0, function.evaluationsLeft);
        assertEquals(expected, function.convertToVector());

        // Fail at each evaluation in turn.
        for (int evaluations = 0; evaluations < 3; evaluations++)
        {
            function.evaluationsLeft = evaluations;
            boolean exceptionThrown = false;
            try
            {
                GradientDescendableApproximator.computeParameterGradient(
                    function, input, DELTA_SIZE);
            }
            catch (IllegalStateException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                assertTrue(exceptionThrown);
            }
            assertEquals(expected, function.convertToVector());
        }
    }

    /**
     * Tests that computeParameterGradient evaluates a stateful function from
     * the same state each time, and leaves that state as it was.
     */
    public void testComputeParameterGradientStateful()
    {
        final VectorFactory<?> factory = VectorFactory.getDefault();
        final LinearDynamicalSystem function = new LinearDynamicalSystem(1, 1);
        function.convertFromVector(factory.copyValues(0.5, 1.0));
        final Vector state = factory.copyValues(2.0);
        function.setState(state);
        final Vector input = factory.copyValues(3.0);
        final GradientDescendableApproximator instance =
            new GradientDescendableApproximator(function, DELTA_SIZE);

        // The output is A * state + B * input, so the gradient is the state
        // and the input.
        final Matrix expected = MatrixFactory.getDefault().copyArray(
            new double[][] {{2.0, 3.0}});
        final Matrix first = instance.computeParameterGradient(input);
        assertTrue(expected.equals(first, 1e-5));
        assertSame(state, function.getState());
        assertEquals(factory.copyValues(2.0), state);

        // A second call starts from the same state.
        assertEquals(first, instance.computeParameterGradient(input));

        // It also works from the default state, when none has been set.
        function.setState(null);
        assertTrue(MatrixFactory.getDefault().copyArray(
            new double[][] {{0.0, 3.0}}).equals(
                instance.computeParameterGradient(input), 1e-5));
        assertEquals(function.createDefaultState(), function.getState());
    }

    /**
     * Tests that computeParameterGradient works for a function that changes its
     * state object in place, and restores the state when evaluating it fails.
     */
    public void testComputeParameterGradientRestoresSharedState()
    {
        final VectorFactory<?> factory = VectorFactory.getDefault();
        final Vector input = factory.copyValues(3.0, 4.0);
        final Vector parameters = factory.copyValues(1.0, 2.0);
        final Vector expected = factory.copyValues(5.0, 6.0);
        final Vector state = expected.clone();

        // It takes three evaluations: one for the original parameters and one
        // for each of the two parameters.
        final AccumulatingFunction function =
            new AccumulatingFunction(parameters, 3);
        function.setState(state);
        final Matrix gradient =
            GradientDescendableApproximator.computeParameterGradient(
                function, input, DELTA_SIZE);
        assertTrue(gradient.equals(
            MatrixFactory.getDefault().createDiagonal(input), 1e-5));
        assertEquals(0, function.evaluationsLeft);
        assertSame(state, function.getState());
        assertEquals(expected, state);

        // Fail at each evaluation in turn.
        for (int evaluations = 0; evaluations < 3; evaluations++)
        {
            function.evaluationsLeft = evaluations;
            boolean exceptionThrown = false;
            try
            {
                GradientDescendableApproximator.computeParameterGradient(
                    function, input, DELTA_SIZE);
            }
            catch (IllegalStateException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                assertTrue(exceptionThrown);
            }
            assertSame(state, function.getState());
            assertEquals(expected, state);
            assertEquals(parameters, function.convertToVector());
        }
    }

    /**
     * Test of getDeltaSize method, of class gov.sandia.cognition.learning.algorithm.gradient.GradientDescendableApproximator.
     */
    public void testGetDeltaSize()
    {
        System.out.println("getDeltaSize");

        GradientDescendableApproximator instance = this.createInstance();

        double result = instance.getDeltaSize();
        assertEquals(DELTA_SIZE, result);

    }

    /**
     * Test of setDeltaSize method, of class gov.sandia.cognition.learning.algorithm.gradient.GradientDescendableApproximator.
     */
    public void testSetDeltaSize()
    {
        System.out.println("setDeltaSize");

        GradientDescendableApproximator instance = this.createInstance();

        double result = instance.getDeltaSize();
        assertEquals(DELTA_SIZE, result);

        result *= this.random.nextDouble();
        instance.setDeltaSize(result);
        assertEquals(result, instance.getDeltaSize());
    }

}
