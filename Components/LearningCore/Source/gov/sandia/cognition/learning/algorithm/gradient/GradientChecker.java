/*
 * File:            GradientChecker.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.gradient;

import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationType;
import gov.sandia.cognition.learning.function.cost.DifferentiableCostFunction;
import gov.sandia.cognition.math.DifferentiableEvaluator;
import gov.sandia.cognition.math.matrix.DifferentiableVectorFunction;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.NumericalDifferentiator;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import gov.sandia.cognition.util.ArgumentChecker;
import gov.sandia.cognition.util.ObjectUtil;

/**
 * Checks that a function computes its gradient correctly, by comparing it to
 * a forward-difference approximation that only uses the function's output. It
 * is meant for testing hand-written gradients, since a wrong one often makes
 * learning worse without failing. For example:
 * <pre>
 * GradientChecker checker = new GradientChecker();
 * double error = checker.computeParameterGradientError(function, input);
 * assertEquals(0.0, error, 1e-5);
 * </pre>
 * Each method returns the size of the difference between the two gradients:
 * the square root of the sum of its squared elements. It is close to zero for
 * a correct gradient, but not exactly zero because one side is approximate.
 * How close depends on the scale of the function, its input and its gradient,
 * so the caller decides what is close enough.
 * <br><br>
 * The error can be large for a correct gradient at a point where the function
 * has a kink, such as a rectified linear function at zero. Checking a gradient
 * evaluates the function once more than it has inputs or parameters.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 * @see     NumericalDifferentiator
 */
@PublicationReference(
    author="Wikipedia",
    title="Numerical differentiation",
    type=PublicationType.WebPage,
    year=2009,
    url="http://en.wikipedia.org/wiki/Numerical_differentiation"
)
public class GradientChecker
    extends AbstractCloneableSerializable
{

    /**
     * The default delta is {@value}. It is about the square root of the
     * precision of a double, which balances the error from the curvature of
     * the function with the error from rounding, for values around one.
     */
    public static final double DEFAULT_DELTA = 1.5e-8;

    /** The amount to change each value by to approximate the gradient. */
    protected double delta;

    /**
     * Creates a new {@link GradientChecker} with the default delta.
     */
    public GradientChecker()
    {
        this(DEFAULT_DELTA);
    }

    /**
     * Creates a new {@link GradientChecker} with the given delta.
     *
     * @param   delta
     *      The amount to change each value by to approximate the gradient.
     *      Must be positive.
     */
    public GradientChecker(
        final double delta)
    {
        super();

        this.setDelta(delta);
    }

    /**
     * Computes the error in the derivative of a vector function with respect
     * to its input.
     *
     * @param   function
     *      The function whose derivative to check.
     * @param   input
     *      The input to check the derivative at.
     * @return
     *      The Frobenius norm of the difference between the function's
     *      derivative and its approximation.
     */
    public double computeInputGradientError(
        final DifferentiableVectorFunction function,
        final Vector input)
    {
        final Matrix actual = function.differentiate(input);
        final Matrix approximation =
            NumericalDifferentiator.MatrixJacobian.differentiate(
                input, function, this.getDelta());
        return actual.minus(approximation).normFrobenius();
    }

    /**
     * Computes the error in the gradient of a scalar-valued function with
     * respect to its input.
     *
     * @param   function
     *      The function whose gradient to check.
     * @param   input
     *      The input to check the gradient at.
     * @return
     *      The 2-norm of the difference between the function's gradient and
     *      its approximation.
     */
    public double computeInputGradientError(
        final DifferentiableEvaluator<? super Vector, Double, Vector> function,
        final Vector input)
    {
        final Vector actual = function.differentiate(input);
        final Vector approximation =
            NumericalDifferentiator.VectorJacobian.differentiate(
                input, function, this.getDelta());
        return actual.minus(approximation).norm2();
    }

    /**
     * Computes the error in the gradient of a vector function with respect to
     * its parameters. The check uses copies of the function, so it does not
     * change the function or its state.
     *
     * @param   function
     *      The function whose parameter gradient to check, at its current
     *      parameters.
     * @param   input
     *      The input to check the parameter gradient for.
     * @return
     *      The Frobenius norm of the difference between the function's
     *      parameter gradient and its approximation.
     */
    public double computeParameterGradientError(
        final GradientDescendable function,
        final Vector input)
    {
        // Use a new copy each time because evaluating may change its state.
        final Matrix actual = ObjectUtil.cloneSafe(function)
            .computeParameterGradient(input);
        final Matrix approximation =
            NumericalDifferentiator.MatrixJacobian.differentiate(
                function.convertToVector(),
                (final Vector parameters) ->
                {
                    final GradientDescendable copy =
                        ObjectUtil.cloneSafe(function);
                    copy.convertFromVector(parameters);
                    return copy.evaluate(input);
                },
                this.getDelta());
        return actual.minus(approximation).normFrobenius();
    }

    /**
     * Computes the error in the gradient of a scalar-valued function with
     * respect to its parameters. The check uses copies of the function, so it
     * does not change the function or its state.
     *
     * @param   <InputType>
     *      The type of input to the function. For example, {@link Vector}.
     * @param   function
     *      The function whose parameter gradient to check, at its current
     *      parameters.
     * @param   input
     *      The input to check the parameter gradient for.
     * @return
     *      The 2-norm of the difference between the function's parameter
     *      gradient and its approximation.
     */
    public <InputType> double computeParameterGradientError(
        final ParameterGradientEvaluator<? super InputType, Double, Vector> function,
        final InputType input)
    {
        // Use a new copy each time because evaluating may change its state.
        final Vector actual = ObjectUtil.cloneSafe(function)
            .computeParameterGradient(input);
        final Vector approximation =
            NumericalDifferentiator.VectorJacobian.differentiate(
                function.convertToVector(),
                (final Vector parameters) ->
                {
                    final ParameterGradientEvaluator<? super InputType, Double, Vector> copy =
                        ObjectUtil.cloneSafe(function);
                    copy.convertFromVector(parameters);
                    return copy.evaluate(input);
                },
                this.getDelta());
        return actual.minus(approximation).norm2();
    }

    /**
     * Computes the error in the gradient of a cost function with respect to
     * the parameters of the function it computes the cost of. The check uses
     * copies of that function, so it does not change the function or its state.
     * <br><br>
     * For a function with state, check one example at a time. The effect of
     * the parameters on later examples through the state is part of the
     * approximation, but not of gradients that treat the state as a constant.
     *
     * @param   costFunction
     *      The cost function whose gradient to check. It must already have the
     *      data to compute the cost on.
     * @param   function
     *      The function to compute the cost of, at its current parameters.
     * @return
     *      The 2-norm of the difference between the cost function's gradient
     *      and its approximation.
     */
    public double computeParameterGradientError(
        final DifferentiableCostFunction costFunction,
        final GradientDescendable function)
    {
        // Use a new copy each time because evaluating may change its state.
        final Vector actual = costFunction.computeParameterGradient(
            ObjectUtil.cloneSafe(function));
        final Vector approximation =
            NumericalDifferentiator.VectorJacobian.differentiate(
                function.convertToVector(),
                (final Vector parameters) ->
                {
                    final GradientDescendable copy =
                        ObjectUtil.cloneSafe(function);
                    copy.convertFromVector(parameters);
                    return costFunction.evaluate(copy);
                },
                this.getDelta());
        return actual.minus(approximation).norm2();
    }

    /**
     * Gets the amount to change each value by to approximate the gradient.
     *
     * @return
     *      The amount to change each value by.
     */
    public double getDelta()
    {
        return this.delta;
    }

    /**
     * Sets the amount to change each value by to approximate the gradient. Use
     * a larger one when the inputs or parameters are much larger than one.
     *
     * @param   delta
     *      The amount to change each value by. Must be positive.
     */
    public void setDelta(
        final double delta)
    {
        ArgumentChecker.assertIsPositive("delta", delta);
        this.delta = delta;
    }

}
