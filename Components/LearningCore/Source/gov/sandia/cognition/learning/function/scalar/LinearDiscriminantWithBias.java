/*
 * File:                LinearDiscriminantWithBias.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Sep 30, 2011, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.learning.function.scalar;

import gov.sandia.cognition.learning.data.feature.VectorStandardizer;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.Vectorizable;
import gov.sandia.cognition.util.ArgumentChecker;

/**
 * A LinearDiscriminant with an additional bias term that gets added to the
 * output of the dot product.
 * @author Kevin R. Dixon
 * @since 3.2.1
 */
public class LinearDiscriminantWithBias 
    extends LinearDiscriminant
{

    /**
     * Bias term that gets added to the output of the dot product.
     */
    protected double bias;

    /** 
     * Creates a new instance of LinearDiscriminantWithBias 
     */
    public LinearDiscriminantWithBias()
    {
        this( (Vector) null );
    }

    /**
     * Creates a new instance of LinearClassifier
     * @param weightVector
     * Weight Vector to dot-product with the input
     */
    public LinearDiscriminantWithBias(
        final Vector weightVector )
    {
        this( weightVector, 0.0 );
    }

    /**
     * Creates a new instance of LinearClassifier
     * @param weightVector
     * Weight Vector to dot-product with the input
     * @param bias
     * Bias term that gets added to the output of the dot product.
     */
    public LinearDiscriminantWithBias(
        final Vector weightVector,
        final double bias )
    {
        super( weightVector );
        this.setBias(bias);
    }

    @Override
    public LinearDiscriminantWithBias clone()
    {
        return (LinearDiscriminantWithBias) super.clone();
    }

    /**
     * Getter for bias.
     * @return 
     * Bias term that gets added to the output of the dot product.
     */
    public double getBias()
    {
        return this.bias;
    }

    /**
     * Setter for bias.
     * @param bias
     * Bias term that gets added to the output of the dot product.
     */
    public void setBias(
        double bias)
    {
        this.bias = bias;
    }

    @Override
    public double evaluateAsDouble(
        final Vectorizable input)
    {
        return this.bias + super.evaluateAsDouble(input);
    }

    /**
     * Converts this function of standardized vectors into the same function of
     * the original vectors, so that standardizing becomes part of the weights
     * and bias:
     * <BR><BR>
     *    weight'_i = weight_i / standardDeviation_i
     * <BR>
     *    bias' = bias - sum_i weight'_i * mean_i
     *
     * @param   standardizer
     *      The standardizer for the inputs of this function. Cannot be null.
     * @return
     *      A new function that gives the same value for a vector as this one
     *      does for the standardized vector.
     * @since   4.1.0
     */
    public LinearDiscriminantWithBias unstandardize(
        final VectorStandardizer standardizer)
    {
        final Vector weights = this.getWeightVector().dotDivide(
            standardizer.getStandardDeviation());
        return new LinearDiscriminantWithBias(weights,
            this.getBias() - weights.dotProduct(standardizer.getMean()));
    }

    @Override
    public Vector convertToVector()
    {
        final int dim = this.getInputDimensionality() + 1;
        Vector p = VectorFactory.getDefault().createVector(dim);
        for( int i = 0; i < dim-1; i++ )
        {
            p.setElement(i, this.weightVector.getElement(i) );
        }
        p.setElement(dim-1, this.bias);
        return p;
    }

    @Override
    public void convertFromVector(
        Vector parameters)
    {
        final int dim = this.getInputDimensionality() + 1;
        ArgumentChecker.assertDimensionalityEquals(
            "parameters", parameters, dim);
        this.setWeightVector( parameters.subVector(0, dim-2) );
        this.setBias( parameters.getElement(dim-1) );
    }

}
