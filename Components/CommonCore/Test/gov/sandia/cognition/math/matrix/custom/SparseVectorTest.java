/*
 * File:            SparseVectorTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 * 
 * Copyright 2016 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix.custom;

import gov.sandia.cognition.math.matrix.custom.SparseVector;
import gov.sandia.cognition.math.matrix.Matrix;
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
     * Test of outerProduct method, of class SparseVector, when products are
     * zero.
     */
    public void testOuterProductStoresNoZeros()
    {
        // The first index is a stored zero.
        final SparseVector v = createWithStoredZero();
        final DenseVector dense = new DenseVector(
            new double[] {0.0, 5.0, Double.NaN});
        // A stored zero times NaN is NaN.
        final Matrix expected = new DenseMatrix(new double[][] {
            {0.0, 0.0, Double.NaN},
            {0.0, 10.0, Double.NaN},
            {0.0, 0.0, 0.0}});

        Matrix result = v.outerProduct(dense);
        assertEquals(expected, result);
        assertEquals(3, result.getEntryCount());

        result = v.outerProduct(new SparseVector(dense));
        assertEquals(expected, result);
        assertEquals(3, result.getEntryCount());

        // The other vector stores the zero.
        result = new SparseVector(dense).outerProduct(v);
        assertEquals(expected.transpose(), result);
        assertEquals(3, result.getEntryCount());

        // The products underflow.
        final SparseVector tiny = new SparseVector(1);
        tiny.set(0, Double.MIN_VALUE);
        assertEquals(0, tiny.outerProduct(tiny).getEntryCount());
        assertEquals(0, tiny.outerProduct(
            new DenseVector(new double[] {0.5})).getEntryCount());
    }

    /**
     * Test of subVector method, of class SparseVector, when the vector stores
     * a zero.
     */
    public void testSubVectorStoredZero()
    {
        final SparseVector v = createWithStoredZero();
        final Vector result = v.subVector(0, 1);
        assertEquals(new DenseVector(new double[] {0.0, 2.0}), result);
        assertEquals(1, ((SparseVector) result).countNonZeros());
        assertEquals(1, result.getEntryCount());
    }

    /**
     * Creates the vector (0, 2, 0), which stores its first zero but not its
     * last.
     *
     * @return A new sparse vector that stores a zero.
     */
    private static SparseVector createWithStoredZero()
    {
        final SparseVector result = new SparseVector(
            new DenseVector(new double[] {1.0, 2.0, 0.0}));
        result.set(0, 0.0);
        assertEquals(2, result.getEntryCount());
        return result;
    }

    /**
     * Test of compact method, of class SparseVector.
     */
    public void testCompact()
    {
        final SparseVector v = new SparseVector(new DenseVector(
            new double[] {1.0, 0.0, 2.0, Double.NaN, 3.0}));
        v.compress();
        v.set(0, 0.0);
        v.set(4, 0.0);
        assertEquals(4, v.getEntryCount());

        // Compacting again changes nothing.
        for (int i = 0; i < 2; i++)
        {
            v.compact();
            assertEquals(2, v.getEntryCount());
            assertTrue(v.isCompressed());
            assertEquals(5, v.getDimensionality());
            assertEquals(0.0, v.get(0));
            assertEquals(2.0, v.get(2));
            assertTrue(Double.isNaN(v.get(3)));
            assertEquals(0.0, v.get(4));
        }

        // It can still be changed.
        v.set(1, 5.0);
        v.compact();
        assertEquals(3, v.getEntryCount());
        assertEquals(5.0, v.get(1));

        // Everything is removed, or there is nothing to remove.
        v.scaleEquals(0.0);
        v.set(3, 0.0);
        v.compact();
        assertEquals(0, v.getEntryCount());
        final SparseVector empty = new SparseVector(0);
        empty.compact();
        assertEquals(0, empty.getEntryCount());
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

    /**
     * Test of incrementAll method, of class SparseVector.
     */
    public void testIncrementAll()
    {
        final SparseVector instance = new SparseVector(3);
        instance.setElement(1, 3.0);
        instance.incrementAll(0.0);
        assertEquals(1, instance.getEntryCount());

        instance.incrementAll(-3.0);
        assertEquals(-3.0, instance.getElement(0), 0.0);
        assertEquals(0.0, instance.getElement(1), 0.0);
        assertEquals(-3.0, instance.getElement(2), 0.0);
    }
}
