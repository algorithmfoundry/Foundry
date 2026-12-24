/*
 * File:            ParallelSparseMatrixTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix.custom;

import gov.sandia.cognition.math.matrix.DimensionalityMismatchException;
import gov.sandia.cognition.math.matrix.Vector;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for class {@link ParallelSparseMatrix}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class ParallelSparseMatrixTest
    extends Object
{

    /**
     * Creates a new test.
     */
    public ParallelSparseMatrixTest()
    {
        super();
    }

    /**
     * Tests that multiplying by a vector of the wrong size fails, like it does
     * for {@link SparseMatrix}.
     */
    @Test
    public void testTimesVectorWrongSize()
    {
        final SparseMatrix serial = new SparseMatrix(2, 3);
        serial.setElement(0, 0, 1.0);
        serial.setElement(1, 2, 2.0);
        final ParallelSparseMatrix parallel = new ParallelSparseMatrix(serial, 2);

        for (int size : new int[] {0, 2, 4})
        {
            this.assertTimesFails(serial, new DenseVector(size));
            this.assertTimesFails(serial, new SparseVector(size));
            this.assertTimesFails(parallel, new DenseVector(size));
            this.assertTimesFails(parallel, new SparseVector(size));
        }
    }

    /**
     * Asserts that a matrix rejects a vector because of its size.
     *
     * @param   matrix
     *      The matrix.
     * @param   vector
     *      The vector to multiply the matrix by.
     */
    private void assertTimesFails(
        final SparseMatrix matrix,
        final Vector vector)
    {
        boolean exceptionThrown = false;
        try
        {
            matrix.times(vector);
        }
        catch (DimensionalityMismatchException e)
        {
            exceptionThrown = true;
        }
        finally
        {
            assertTrue(exceptionThrown);
        }
    }

}
