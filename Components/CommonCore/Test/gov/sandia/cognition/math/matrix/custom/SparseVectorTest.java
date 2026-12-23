/*
 * File:            SparseVectorTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 * 
 * Copyright 2016 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix.custom;

import gov.sandia.cognition.math.matrix.custom.SparseVector;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorEntry;
import gov.sandia.cognition.math.matrix.VectorTestHarness;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Unit tests for class {@link SparseVector}.
 * 
 * @author  Justin Basilico
 */
public class SparseVectorTest
    extends VectorTestHarness
{

    /** 
     * Creates a new instance of SparseVectorTest
     * @param testName Name of the test
     */
    public SparseVectorTest(
        String testName)
    {
        super(testName);
    }
    
    @Override
    protected Vector createVector(
        final int numDim)
    {
        return new SparseVector(numDim);
    }

    @Override
    protected Vector createCopy(
        final Vector vector)
    {
        final SparseVector result = new SparseVector(vector.getDimensionality());
        vector.forEachNonZero((i, v) -> result.set(i, v));
        return result;
    }

    @Override
    public void testIsSparse()
    {
        assertTrue(this.createVector(10).isSparse());
    }

    /**
     * Test of dotTimes and dotTimesEquals methods, of class SparseVector, when
     * one vector stores an index after the last stored index of the other.
     */
    public void testDotTimesSparseIndexAfterLast()
    {
        final SparseVector v1 = new SparseVector(
            new DenseVector(new double[] {1.0, 2.0, 3.0}));
        final SparseVector v2 = new SparseVector(3);
        v2.set(1, 5.0);
        final Vector expected = new DenseVector(new double[] {0.0, 10.0, 0.0});

        Vector result = v1.dotTimes(v2);
        assertEquals(expected, result);
        assertEquals(1, result.getEntryCount());

        result = v2.dotTimes(v1);
        assertEquals(expected, result);
        assertEquals(1, result.getEntryCount());

        // The inputs are not changed by dotTimes.
        assertEquals(3, v1.getEntryCount());
        assertEquals(1, v2.getEntryCount());

        v1.dotTimesEquals(v2);
        assertEquals(expected, v1);
        assertEquals(1, v1.getEntryCount());
    }

    /**
     * Test of dotTimes method, of class SparseVector, for vectors that store
     * no index in common.
     */
    public void testDotTimesSparseDisjoint()
    {
        final SparseVector v1 = new SparseVector(
            new DenseVector(new double[] {1.0, 0.0, 3.0, 0.0}));
        final SparseVector v2 = new SparseVector(
            new DenseVector(new double[] {0.0, 2.0, 0.0, 4.0}));
        final Vector expected = new SparseVector(4);

        Vector result = v1.dotTimes(v2);
        assertEquals(expected, result);
        assertEquals(0, result.getEntryCount());

        result = v2.dotTimes(v1);
        assertEquals(expected, result);
        assertEquals(0, result.getEntryCount());
    }

    /**
     * Test of dotTimes method, of class SparseVector, for vectors that store
     * nothing.
     */
    public void testDotTimesSparseEmpty()
    {
        final SparseVector empty = new SparseVector(3);
        final SparseVector v = new SparseVector(
            new DenseVector(new double[] {1.0, 0.0, 3.0}));

        Vector result = empty.dotTimes(v);
        assertEquals(empty, result);
        assertEquals(0, result.getEntryCount());

        result = empty.dotTimes(empty);
        assertEquals(empty, result);
        assertEquals(0, result.getEntryCount());

        result = v.dotTimes(empty);
        assertEquals(empty, result);
        assertEquals(0, result.getEntryCount());
    }

    /**
     * Test of dotTimes method, of class SparseVector, for vectors that store
     * the same indices.
     */
    public void testDotTimesSparseSameIndices()
    {
        final SparseVector v1 = new SparseVector(
            new DenseVector(new double[] {1.0, 0.0, 3.0, 0.0}));
        final SparseVector v2 = new SparseVector(
            new DenseVector(new double[] {-2.0, 0.0, 4.0, 0.0}));
        final Vector expected =
            new DenseVector(new double[] {-2.0, 0.0, 12.0, 0.0});

        Vector result = v1.dotTimes(v2);
        assertEquals(expected, result);
        assertEquals(2, result.getEntryCount());

        result = v2.dotTimes(v1);
        assertEquals(expected, result);
        assertEquals(2, result.getEntryCount());
    }

    /**
     * Test of stack method, of class SparseVector, when the vectors store
     * zeros. It copies them, like clone does.
     */
    public void testStackStoredZeros()
    {
        // Subtracting leaves a stored zero at the first index.
        final SparseVector v1 = new SparseVector(
            new DenseVector(new double[] {1.0, 2.0}));
        v1.minusEquals(new SparseVector(
            new DenseVector(new double[] {1.0, 3.0})));
        assertEquals(2, v1.getEntryCount());
        final SparseVector v2 = new SparseVector(
            new DenseVector(new double[] {0.0, 4.0, Double.NaN}));

        Vector result = v1.stack(v2);
        assertEquals(new DenseVector(
            new double[] {0.0, -1.0, 0.0, 4.0, Double.NaN}), result);
        assertEquals(4, result.getEntryCount());

        result = v2.stack(v1);
        assertEquals(new DenseVector(
            new double[] {0.0, 4.0, Double.NaN, 0.0, -1.0}), result);
        assertEquals(4, result.getEntryCount());

        result = v1.stack(v1);
        assertEquals(new DenseVector(
            new double[] {0.0, -1.0, 0.0, -1.0}), result);
        assertEquals(4, result.getEntryCount());

        // Every stored value is a zero.
        final SparseVector zeros = v1.clone();
        zeros.minusEquals(v1);
        assertEquals(2, zeros.getEntryCount());
        result = zeros.stack(zeros);
        assertEquals(new DenseVector(4), result);
        assertEquals(4, result.getEntryCount());
    }

    /**
     * Test of iterator method, of class SparseVector, when there are no
     * entries left.
     */
    public void testIteratorNextPastEnd()
    {
        final SparseVector v = new SparseVector(3);
        v.set(1, 5.0);
        final Iterator<VectorEntry> iterator = v.iterator();
        assertEquals(5.0, iterator.next().getValue());
        assertNextThrows(iterator);
        // It keeps throwing the exception.
        assertNextThrows(iterator);

        // There are no entries or no dimensions.
        assertNextThrows(new SparseVector(3).iterator());
        assertNextThrows(new SparseVector(0).iterator());
    }

    /**
     * Asserts that an iterator has no entries left and that its next method
     * throws a NoSuchElementException.
     *
     * @param iterator The iterator to check.
     */
    private static void assertNextThrows(
        final Iterator<VectorEntry> iterator)
    {
        assertFalse(iterator.hasNext());
        try
        {
            iterator.next();
        }
        catch (NoSuchElementException e)
        {
            return;
        }
        fail("Expected NoSuchElementException");
    }

}
