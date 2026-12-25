/*
 * File:            GradientCheckerTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.gradient;

import gov.sandia.cognition.learning.algorithm.factor.machine.FactorizationMachine;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.cost.SumSquaredErrorCostFunction;
import gov.sandia.cognition.learning.function.scalar.AtanFunction;
import gov.sandia.cognition.learning.function.scalar.PolynomialFunction;
import gov.sandia.cognition.learning.function.scalar.RectifiedLinearFunction;
import gov.sandia.cognition.learning.function.vector.DifferentiableFeedforwardNeuralNetwork;
import gov.sandia.cognition.learning.function.vector.ElementWiseDifferentiableVectorFunction;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.math.DifferentiableEvaluator;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.signals.LinearDynamicalSystem;
import java.util.Collections;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link GradientChecker}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class GradientCheckerTest
    extends Object
{

    /** The error to allow for a correct gradient. */
    protected double epsilon = 1e-5;

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public GradientCheckerTest()
    {
        super();
    }

    /**
     * Creates a random vector with values between -1 and 1.
     *
     * @param   dimensionality
     *      The dimensionality of the vector.
     * @return
     *      A new random vector.
     */
    protected Vector createRandomVector(
        final int dimensionality)
    {
        return VectorFactory.getDefault().createUniformRandom(
            dimensionality, -1.0, 1.0, this.random);
    }

    /**
     * Creates a linear function of one input with the given weight.
     *
     * @param   weight
     *      The weight.
     * @return
     *      A new linear function.
     */
    protected MultivariateDiscriminant createLinear(
        final double weight)
    {
        return new MultivariateDiscriminant(
            MatrixFactory.getDefault().copyArray(new double[][] {{weight}}));
    }

    /**
     * Creates a linear dynamical system that is not in its default state.
     *
     * @return
     *      A new system with a state of 2.
     */
    protected LinearDynamicalSystem createSystem()
    {
        final LinearDynamicalSystem result = new LinearDynamicalSystem(
            MatrixFactory.getDefault().copyArray(new double[][] {{0.5}}),
            MatrixFactory.getDefault().copyArray(new double[][] {{1.5}}));
        result.setState(VectorFactory.getDefault().copyValues(2.0));
        return result;
    }

    /**
     * Test of constants of class GradientChecker.
     */
    @Test
    public void testConstants()
    {
        assertEquals(1.5e-8, GradientChecker.DEFAULT_DELTA, 0.0);
    }

    /**
     * Test of constructors of class GradientChecker.
     */
    @Test
    public void testConstructors()
    {
        GradientChecker instance = new GradientChecker();
        assertEquals(GradientChecker.DEFAULT_DELTA, instance.getDelta(), 0.0);

        instance = new GradientChecker(1e-4);
        assertEquals(1e-4, instance.getDelta(), 0.0);
    }

    /**
     * Test of clone method, of class GradientChecker.
     */
    @Test
    public void testClone()
    {
        final GradientChecker instance = new GradientChecker(1e-4);
        final GradientChecker clone = (GradientChecker) instance.clone();
        assertNotSame(instance, clone);
        assertEquals(instance.getDelta(), clone.getDelta(), 0.0);
    }

    /**
     * Test of computeInputGradientError method, of class GradientChecker, for
     * a vector function.
     */
    @Test
    public void testComputeInputGradientErrorVectorFunction()
    {
        final GradientChecker instance = new GradientChecker();
        final Vector input = this.createRandomVector(4);
        final Vector inputCopy = input.clone();
        assertEquals(0.0, instance.computeInputGradientError(
            new ElementWiseDifferentiableVectorFunction(new AtanFunction()),
            input), this.epsilon);
        assertEquals(inputCopy, input);

        // This claims a derivative of the identity instead of twice that.
        final ElementWiseDifferentiableVectorFunction wrong =
            new ElementWiseDifferentiableVectorFunction(new AtanFunction())
            {
                @Override
                public Vector evaluate(
                    final Vector input)
                {
                    return input.scale(2.0);
                }

                @Override
                public Matrix differentiate(
                    final Vector input)
                {
                    return MatrixFactory.getDefault().createIdentity(
                        input.getDimensionality(), input.getDimensionality());
                }
            };
        assertEquals(2.0, instance.computeInputGradientError(wrong, input),
            this.epsilon);

        // At a kink, a correct derivative does not match its approximation.
        assertEquals(1.0, instance.computeInputGradientError(
            new ElementWiseDifferentiableVectorFunction(
                new RectifiedLinearFunction()),
            VectorFactory.getDefault().copyValues(0.0)), this.epsilon);
    }

    /**
     * Test of computeInputGradientError method, of class GradientChecker, for
     * a scalar-valued function.
     */
    @Test
    public void testComputeInputGradientErrorScalarValued()
    {
        final GradientChecker instance = new GradientChecker();
        final Vector input = VectorFactory.getDefault().copyValues(3.0, 4.0);
        assertEquals(0.0, instance.computeInputGradientError(
            new SquaredNorm(2.0), input), this.epsilon);

        // The gradient is (6, 8) but this gives (3, 4).
        assertEquals(5.0, instance.computeInputGradientError(
            new SquaredNorm(1.0), input), this.epsilon);

        // A gradient that is not a number must not look correct.
        assertTrue(Double.isNaN(instance.computeInputGradientError(
            new SquaredNorm(Double.NaN), input)));
    }

    /**
     * Test of computeParameterGradientError method, of class GradientChecker,
     * for a vector function.
     */
    @Test
    public void testComputeParameterGradientErrorVectorFunction()
    {
        final GradientChecker instance = new GradientChecker();
        final DifferentiableFeedforwardNeuralNetwork network =
            new DifferentiableFeedforwardNeuralNetwork(
                3, 4, 2, new AtanFunction(), this.random);
        final Vector parameters = network.convertToVector().clone();
        assertEquals(0.0, instance.computeParameterGradientError(
            network, this.createRandomVector(3)), this.epsilon);
        assertEquals(parameters, network.convertToVector());

        // The gradient with respect to the weight is the input.
        final MultivariateDiscriminant wrong = new MultivariateDiscriminant(
            MatrixFactory.getDefault().copyArray(new double[][] {{2.0}}))
        {
            @Override
            public Matrix computeParameterGradient(
                final Vector input)
            {
                return super.computeParameterGradient(input).scale(-1.0);
            }
        };
        assertEquals(6.0, instance.computeParameterGradientError(
            wrong, VectorFactory.getDefault().copyValues(3.0)), this.epsilon);
    }

    /**
     * Test of computeParameterGradientError method, of class GradientChecker,
     * for a function that fails for changed parameters.
     */
    @Test
    public void testComputeParameterGradientErrorUnchangedAfterFailure()
    {
        final MultivariateDiscriminant function = new MultivariateDiscriminant(
            MatrixFactory.getDefault().copyArray(new double[][] {{2.0}}))
        {
            @Override
            public Vector evaluate(
                final Vector input)
            {
                if (this.convertToVector().getElement(0) != 2.0)
                {
                    throw new IllegalStateException("changed");
                }
                return super.evaluate(input);
            }
        };

        boolean exceptionThrown = false;
        try
        {
            new GradientChecker().computeParameterGradientError(
                function, VectorFactory.getDefault().copyValues(3.0));
        }
        catch (IllegalStateException e)
        {
            exceptionThrown = true;
        }
        finally
        {
            assertTrue(exceptionThrown);
        }
        assertEquals(2.0, function.convertToVector().getElement(0), 0.0);
    }

    /**
     * Test of computeParameterGradientError method, of class GradientChecker,
     * for a scalar-valued function.
     */
    @Test
    public void testComputeParameterGradientErrorScalarValued()
    {
        final GradientChecker instance = new GradientChecker();
        final FactorizationMachine machine = new FactorizationMachine(3, 2);
        final Vector parameters =
            this.createRandomVector(machine.getParameterCount());
        machine.convertFromVector(parameters);
        assertEquals(0.0, instance.computeParameterGradientError(
            machine, this.createRandomVector(3)), this.epsilon);
        assertTrue(parameters.equals(machine.convertToVector(), 0.0));

        // The input does not have to be a vector.
        final PolynomialFunction polynomial = new PolynomialFunction(3.0);
        assertEquals(0.0, instance.computeParameterGradientError(
            polynomial, 2.0), this.epsilon);
        assertEquals(3.0, polynomial.getExponent(), 0.0);

        // At zero parameters the only gradient is one for the bias.
        final FactorizationMachine wrong = new FactorizationMachine()
        {
            @Override
            public Vector computeParameterGradient(
                final Vector input)
            {
                return super.computeParameterGradient(input).scale(3.0);
            }
        };
        assertEquals(2.0, instance.computeParameterGradientError(
            wrong, VectorFactory.getDefault().createVector(0)), this.epsilon);
    }

    /**
     * Test of computeParameterGradientError method, of class GradientChecker,
     * for a cost function.
     */
    @Test
    public void testComputeParameterGradientErrorCostFunction()
    {
        final GradientChecker instance = new GradientChecker();
        final InputOutputPair<Vector, Vector> example =
            new DefaultInputOutputPair<>(
                VectorFactory.getDefault().copyValues(1.0),
                VectorFactory.getDefault().copyValues(0.0));

        // The cost of weight w on this example is w^2 / 2, whose gradient is
        // w. These cost functions give a multiple of that.
        final MultivariateDiscriminant function = this.createLinear(2.0);
        assertEquals(0.0, instance.computeParameterGradientError(
            new ScaledGradientCostFunction(example, 1.0), function),
            this.epsilon);
        assertEquals(2.0, instance.computeParameterGradientError(
            new ScaledGradientCostFunction(example, 2.0), function),
            this.epsilon);
        assertEquals(2.0, function.convertToVector().getElement(0), 0.0);
    }

    /**
     * Test of computeParameterGradientError method, of class GradientChecker,
     * for a vector function that changes its state when it is evaluated.
     */
    @Test
    public void testComputeParameterGradientErrorStatefulVectorFunction()
    {
        final LinearDynamicalSystem system = this.createSystem();
        final GradientDescendable function =
            new GradientDescendableApproximator(system);
        assertEquals(0.0, new GradientChecker().computeParameterGradientError(
            function, VectorFactory.getDefault().copyValues(3.0)),
            this.epsilon);
        assertEquals(2.0, system.getState().getElement(0), 0.0);
    }

    /**
     * Test of computeParameterGradientError method, of class GradientChecker,
     * for a scalar-valued function that changes its state when it is
     * evaluated.
     */
    @Test
    public void testComputeParameterGradientErrorStatefulScalarValued()
    {
        // This adds the number of earlier evaluations to its output, which
        // does not affect its gradient.
        final PolynomialFunction function = new PolynomialFunction(3.0)
        {
            /** The number of evaluations of this object so far. */
            private int count = 0;

            @Override
            public double evaluate(
                final double input)
            {
                final double result = super.evaluate(input) + this.count;
                this.count++;
                return result;
            }
        };
        assertEquals(0.0, new GradientChecker().computeParameterGradientError(
            function, 2.0), this.epsilon);
        assertEquals(8.0, function.evaluate(2.0), 0.0);
    }

    /**
     * Test of computeParameterGradientError method, of class GradientChecker,
     * for the cost of a function that changes its state when it is evaluated.
     */
    @Test
    public void testComputeParameterGradientErrorStatefulCostFunction()
    {
        final InputOutputPair<Vector, Vector> example =
            new DefaultInputOutputPair<>(
                VectorFactory.getDefault().copyValues(3.0),
                VectorFactory.getDefault().copyValues(1.0));
        final LinearDynamicalSystem system = this.createSystem();
        final GradientDescendable function =
            new GradientDescendableApproximator(system);
        assertEquals(0.0, new GradientChecker().computeParameterGradientError(
            new SumSquaredErrorCostFunction(Collections.singletonList(example)),
            function), this.epsilon);
        assertEquals(2.0, system.getState().getElement(0), 0.0);
    }

    /**
     * Test of getDelta method, of class GradientChecker.
     */
    @Test
    public void testGetDelta()
    {
        final GradientChecker instance = new GradientChecker(1e-4);
        assertEquals(1e-4, instance.getDelta(), 0.0);
    }

    /**
     * Test of setDelta method, of class GradientChecker.
     */
    @Test
    public void testSetDelta()
    {
        final GradientChecker instance = new GradientChecker();
        instance.setDelta(1e-3);
        assertEquals(1e-3, instance.getDelta(), 0.0);

        // The delta is used: x^2 is off by exactly delta for each element.
        assertEquals(1e-3, instance.computeInputGradientError(
            new SquaredNorm(2.0), VectorFactory.getDefault().copyValues(1.0)),
            1e-9);

        for (final double bad : new double[] {0.0, -1.0, Double.NaN})
        {
            boolean exceptionThrown = false;
            try
            {
                instance.setDelta(bad);
            }
            catch (IllegalArgumentException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                assertTrue(exceptionThrown);
            }
            assertEquals(1e-3, instance.getDelta(), 0.0);
        }
    }

    /**
     * The squared 2-norm, with a gradient of a given multiple of the input.
     * The correct multiple is 2.
     */
    protected static class SquaredNorm
        extends Object
        implements DifferentiableEvaluator<Vector, Double, Vector>
    {

        /** The multiple of the input to give as the gradient. */
        protected double multiple;

        /**
         * Creates a new squared norm.
         *
         * @param   multiple
         *      The multiple of the input to give as the gradient.
         */
        public SquaredNorm(
            final double multiple)
        {
            super();

            this.multiple = multiple;
        }

        @Override
        public Double evaluate(
            final Vector input)
        {
            return input.norm2Squared();
        }

        @Override
        public Vector differentiate(
            final Vector input)
        {
            return input.scale(this.multiple);
        }

    }

    /**
     * The sum-squared error on one example, with a gradient of a given
     * multiple of the correct one for a linear function of an input of 1 and
     * a target of 0.
     */
    protected static class ScaledGradientCostFunction
        extends SumSquaredErrorCostFunction
    {

        /** The multiple of the correct gradient to give. */
        protected double multiple;

        /**
         * Creates a new cost function.
         *
         * @param   example
         *      The example to compute the cost on.
         * @param   multiple
         *      The multiple of the correct gradient to give.
         */
        public ScaledGradientCostFunction(
            final InputOutputPair<Vector, Vector> example,
            final double multiple)
        {
            super(Collections.singletonList(example));

            this.multiple = multiple;
        }

        @Override
        public Vector computeParameterGradient(
            final GradientDescendable function)
        {
            return function.convertToVector().scale(this.multiple);
        }

    }

}
