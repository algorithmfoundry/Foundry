/*
 * File:            SoftmaxFunction.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2017 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.function.vector;

import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationType;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFunction;
import gov.sandia.cognition.math.matrix.VectorUtil;
import gov.sandia.cognition.util.AbstractCloneableSerializable;

/**
 * Implements a softmax function for the given input vector. The softmax for
 * the i-th element of vector x of dimensionality d is defined as:
 *   f(x_i) = e^x_i / \sum_{j=1}^{d} e^x_j.
 * This makes each element of the output vector between 0 and 1, with the
 * elements summing to 1. This can be seen as the multiclass extension of the
 * logistic function for binary classification.
 * <p>
 * See {@link VectorUtil#softmaxEquals(Vector)} for how it handles large, NaN
 * and infinite elements.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
@PublicationReference(
    author="Wikipedia",
    title="Softmax function",
    type=PublicationType.WebPage,
    year=2017,
    url="https://en.wikipedia.org/wiki/Softmax_function"
)
public class SoftmaxFunction
    extends AbstractCloneableSerializable
    implements VectorFunction
{

    /**
     * Creates a new {@link SoftmaxFunction}.
     */
    public SoftmaxFunction()
    {
        super();
    }

    @Override
    public SoftmaxFunction clone()
    {
        return (SoftmaxFunction) super.clone();
    }

    @Override
    public Vector evaluate(
        final Vector input)
    {
        return VectorUtil.softmax(input);
    }

}
