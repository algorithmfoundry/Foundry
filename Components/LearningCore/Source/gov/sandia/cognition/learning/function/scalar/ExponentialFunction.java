/*
 * File:            ExponentialFunction.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2016 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.function.scalar;

import gov.sandia.cognition.math.AbstractDifferentiableUnivariateScalarFunction;

/**
 * Implementation of an exponential function. It is just f(x) = e^x, which is
 * also its own derivative.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class ExponentialFunction
    extends AbstractDifferentiableUnivariateScalarFunction
{

    /**
     * Creates a new {@link ExponentialFunction}.
     */
    public ExponentialFunction()
    {
        super();
    }

    @Override
    public ExponentialFunction clone()
    {
        return (ExponentialFunction) super.clone();
    }

    @Override
    public double evaluate(
        final double input)
    {
        return Math.exp(input);
    }

    @Override
    public double differentiate(
        final double input)
    {
        return Math.exp(input);
    }

    @Override
    public String toString()
    {
        return "e^x";
    }

}
