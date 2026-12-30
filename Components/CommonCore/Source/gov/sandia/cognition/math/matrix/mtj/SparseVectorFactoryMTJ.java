/*
 * File:                SparseVectorFactoryMTJ.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright May 22, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.math.matrix.mtj;

import gov.sandia.cognition.collection.ArrayUtil;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.SparseVectorFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.Vector1D;

/**
 * Factory for MTJ's SparseVector
 *
 * @author Kevin R. Dixon
 * @since  1.0
 *
 */
public class SparseVectorFactoryMTJ
    extends SparseVectorFactory<SparseVector>
{

    /**
     * Default instance of this
     */
    public final static SparseVectorFactoryMTJ INSTANCE = new SparseVectorFactoryMTJ();

    /** Creates a new instance of SparseVectorFactoryMTJ */
    public SparseVectorFactoryMTJ()
    {
        super();
    }

    public SparseVector copyVector(
        Vector m)
    {
        return new SparseVector(m);
    }

    public SparseVector createVector(
        int dim)
    {
        return new SparseVector(dim);
    }

    /**
     * {@inheritDoc}
     *
     * The nonzero values are counted first, so the vector's arrays are made
     * once at their exact size.
     */
    @Override
    public SparseVector copyArray(
        final double[] values)
    {
        final int nonZeroCount = ArrayUtil.countNonZeros(values);
        final int[] indices = new int[nonZeroCount];
        final double[] nonZeroValues = new double[nonZeroCount];
        int p = 0;
        for (int i = 0; i < values.length; i++)
        {
            if (values[i] != 0.0)
            {
                indices[p] = i;
                nonZeroValues[p] = values[i];
                p++;
            }
        }
        return new SparseVector(new no.uib.cipr.matrix.sparse.SparseVector(
            values.length, indices, nonZeroValues, false));
    }

    @Override
    public SparseVector copyArray(
        final int dimensionality,
        final int[] indices,
        final double[] values)
    {
        final SparseVector result =
            super.copyArray(dimensionality, indices, values);

        // Remove the zeros left where a zero replaced another value.
        result.compact();
        return result;
    }

    @Override
    public SparseVector createVectorCapacity(
        int dimensionality,
        int initialCapacity)
    {
        return new SparseVector(dimensionality, initialCapacity);
    }
    
    @Override
    public Vector1D createVector1D(
        final double x)
    {
        return new Vector1(x);
    }

    @Override
    public Vector2 createVector2D(
        final double x,
        final double y)
    {
        return new Vector2(x, y);
    }

    @Override
    public Vector3 createVector3D(
        final double x,
        final double y,
        final double z)
    {
        return new Vector3(x, y, z);
    }

    /**
     * Creates a new wrapper for a sparse MTJ vector.
     *
     * @param   internalVector
     *      The MTJ vector to wrap.
     * @return
     *      A wrapper of the given MTJ vector.
     */
    public SparseVector createWrapper(
        final no.uib.cipr.matrix.sparse.SparseVector internalVector)
    {
        return new SparseVector(internalVector);
    }

    @Override
    public MatrixFactory<?> getAssociatedMatrixFactory()
    {
        return SparseMatrixFactoryMTJ.INSTANCE;
    }
    
}

