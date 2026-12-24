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

import gov.sandia.cognition.learning.function.scalar.AtanFunction;
import gov.sandia.cognition.learning.function.vector.DifferentiableGeneralizedLinearModel;
import gov.sandia.cognition.learning.function.vector.ElementWiseDifferentiableVectorFunction;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.VectorizableVectorFunction;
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
