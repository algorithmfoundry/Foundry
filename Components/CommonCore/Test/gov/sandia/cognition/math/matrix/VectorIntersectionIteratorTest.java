/*
 * File:            VectorIntersectionIteratorTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2015 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix;

import gov.sandia.cognition.math.matrix.custom.CustomDenseVectorFactory;
import gov.sandia.cognition.math.matrix.custom.CustomSparseVectorFactory;
import gov.sandia.cognition.math.matrix.mtj.DenseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.SparseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.Vector3;
import java.util.NoSuchElementException;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link VectorIntersectionIterator}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class VectorIntersectionIteratorTest
    extends Object
{

    /**
     * Creates a new test.
     */
    public VectorIntersectionIteratorTest()
    {
        super();
    }

    /**
     * Asserts that the iterator's next entry matches the expected index and
     * values using exact equality (handling NaN safely).
     *
     * @param   iterator
     *      The iterator to advance.
     * @param   expectedIndex
     *      The expected entry index.
     * @param   expectedFirst
     *      The expected value from the first vector.
     * @param   expectedSecond
     *      The expected value from the second vector.
     */
    private static void assertNextEntry(
        final VectorIntersectionIterator iterator,
        final int expectedIndex,
        final double expectedFirst,
        final double expectedSecond)
    {
        final TwoVectorEntry entry = iterator.next();
        assertEquals(expectedIndex, entry.getIndex());
        assertEquals(expectedFirst, entry.getFirstValue(), 0.0);
        assertEquals(expectedSecond, entry.getSecondValue(), 0.0);
    }

    /**
     * Test of constructor null validation for the first vector.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNullFirst()
    {
        new VectorIntersectionIterator(null, new Vector3());
    }

    /**
     * Test of constructor null validation for the second vector.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorNullSecond()
    {
        new VectorIntersectionIterator(new Vector3(), null);
    }

    /**
     * Test of constructor validation, of class VectorIntersectionIterator.
     */
    @Test(expected = DimensionalityMismatchException.class)
    public void testConstructorDimensionalityMismatch()
    {
        final VectorFactory<?> dense = DenseVectorFactoryMTJ.INSTANCE;
        new VectorIntersectionIterator(
            dense.createVector(2), dense.createVector(3));
    }

    /**
     * Test of hasNext method, of class VectorIntersectionIterator.
     */
    @Test
    public void testHasNext()
    {
        VectorIntersectionIterator instance = new VectorIntersectionIterator(
            new Vector3(2.0, 0.0, 4.4),
            new Vector3(1.0, 3.3, 0.0));
        assertTrue(instance.hasNext());
        // Calling hasNext repeatedly must not skip entries.
        assertTrue(instance.hasNext());
        instance.next();
        assertFalse(instance.hasNext());
        assertFalse(instance.hasNext());

        // Zero-dimensional vectors.
        final VectorFactory<?> dense = DenseVectorFactoryMTJ.INSTANCE;
        instance = new VectorIntersectionIterator(
            dense.createVector(0), dense.createVector(0));
        assertFalse(instance.hasNext());

        // All-zero dense vectors.
        Vector a = dense.createVector(10);
        Vector b = dense.createVector(10);
        assertFalse(new VectorIntersectionIterator(a, b).hasNext());

        // One empty/zero vector and one non-zero vector (both orders).
        b.set(4, 2.0);
        assertFalse(new VectorIntersectionIterator(a, b).hasNext());
        assertFalse(new VectorIntersectionIterator(b, a).hasNext());

        // All-zero sparse vectors.
        final VectorFactory<?> sparse = SparseVectorFactoryMTJ.INSTANCE;
        a = sparse.createVector(10);
        b = sparse.createVector(10);
        assertFalse(new VectorIntersectionIterator(a, b).hasNext());

        // Disjoint non-empty vectors (either side exhausting first).
        a.set(1, 3.0);
        b.set(5, 4.0);
        assertFalse(new VectorIntersectionIterator(a, b).hasNext());
        assertFalse(new VectorIntersectionIterator(b, a).hasNext());

        // Sparse vectors with matches and mismatches before, between, after.
        a = sparse.createVector(10);
        b = sparse.createVector(10);
        a.set(1, 3);
        b.set(1, 3);
        b.set(2, 5);
        a.set(5, 6);
        b.set(5, 6);
        a.set(8, 4);
        b.set(7, 4);

        instance = new VectorIntersectionIterator(a, b);
        assertTrue(instance.hasNext());
        assertTrue(instance.hasNext());
        instance.next();
        assertTrue(instance.hasNext());
        instance.next();
        assertFalse(instance.hasNext());
    }

    /**
     * Test of next method, of class VectorIntersectionIterator.
     */
    @Test
    public void testNext()
    {
        VectorIntersectionIterator instance = new VectorIntersectionIterator(
            new Vector3(2.0, 0.0, 4.4),
            new Vector3(1.0, 3.3, 5.5));
        assertNextEntry(instance, 0, 2.0, 1.0);
        assertTrue(instance.hasNext());
        assertNextEntry(instance, 2, 4.4, 5.5);
        assertFalse(instance.hasNext());

        // Calling next() without hasNext() first on dense vectors with leading
        // zeros, -0.0, negative values, Infinity, and NaN.
        final VectorFactory<?> dense = DenseVectorFactoryMTJ.INSTANCE;
        final Vector d1 = dense.copyValues(
            0.0, -0.0, -2.5, Double.NaN, Double.POSITIVE_INFINITY, 0.0, 3.0);
        final Vector d2 = dense.copyValues(
            1.0, 4.0, 1.5, 2.0, Double.NEGATIVE_INFINITY, -0.0, -6.0);
        instance = new VectorIntersectionIterator(d1, d2);
        assertNextEntry(instance, 2, -2.5, 1.5);
        assertNextEntry(instance, 3, Double.NaN, 2.0);
        assertNextEntry(
            instance, 4, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY);
        assertNextEntry(instance, 6, 3.0, -6.0);
        assertFalse(instance.hasNext());

        // Sparse MTJ vectors with mismatches before, between, and after.
        final VectorFactory<?> sparse = SparseVectorFactoryMTJ.INSTANCE;
        final Vector a = sparse.createVector(10);
        final Vector b = sparse.createVector(10);
        a.set(1, 3);
        b.set(1, 3);
        b.set(2, 5);
        a.set(5, 6);
        b.set(5, 7);
        a.set(8, 4);
        b.set(7, 4);

        instance = new VectorIntersectionIterator(a, b);
        assertTrue(instance.hasNext());
        assertNextEntry(instance, 1, 3.0, 3.0);
        assertTrue(instance.hasNext());
        assertNextEntry(instance, 5, 6.0, 7.0);
        assertFalse(instance.hasNext());

        // Same vector passed twice, all entries matching.
        final Vector v = new Vector3(1.0, -2.0, 3.0);
        instance = new VectorIntersectionIterator(v, v);
        for (int i = 0; i < 3; i++)
        {
            assertTrue(instance.hasNext());
            assertNextEntry(instance, i, v.get(i), v.get(i));
        }
        assertFalse(instance.hasNext());

        // Mixed dense and sparse vectors across MTJ and custom packages.
        final Vector customDense = new CustomDenseVectorFactory().copyValues(
            5.0, 0.0, 2.0, 0.0, 9.0);
        final Vector customSparse =
            new CustomSparseVectorFactory().createVector(5);
        customSparse.set(0, 1.0);
        customSparse.set(1, 7.0);
        customSparse.set(4, 3.0);

        instance = new VectorIntersectionIterator(customDense, customSparse);
        assertTrue(instance.hasNext());
        assertNextEntry(instance, 0, 5.0, 1.0);
        assertTrue(instance.hasNext());
        assertNextEntry(instance, 4, 9.0, 3.0);
        assertFalse(instance.hasNext());

        final Vector mtjDense = dense.copyValues(5.0, 0.0, 2.0, 0.0, 9.0);
        instance = new VectorIntersectionIterator(mtjDense, customSparse);
        assertNextEntry(instance, 0, 5.0, 1.0);
        assertNextEntry(instance, 4, 9.0, 3.0);
        assertFalse(instance.hasNext());
    }

    /**
     * Test that next() throws NoSuchElementException when exhausted.
     */
    @Test(expected = NoSuchElementException.class)
    public void testNextExhausted()
    {
        final VectorIntersectionIterator instance =
            new VectorIntersectionIterator(new Vector3(), new Vector3());
        instance.next();
    }

    /**
     * Test of remove method, of class VectorIntersectionIterator.
     */
    @Test
    public void testRemove()
    {
        final VectorFactory<?> sparse = SparseVectorFactoryMTJ.INSTANCE;
        final Vector a = sparse.createVector(10);
        final Vector b = sparse.createVector(10);

        a.set(1, 3);
        b.set(1, 3);
        b.set(2, 5);
        a.set(5, 6);
        b.set(5, 7);
        a.set(8, 4);
        b.set(7, 4);

        VectorIntersectionIterator instance =
            new VectorIntersectionIterator(a, b);
        assertEquals(1, instance.next().getIndex());
        instance.remove();
        assertEquals(0.0, a.get(1), 0.0);
        assertEquals(0.0, b.get(1), 0.0);
        assertEquals(5.0, b.get(2), 0.0);
        assertEquals(3, a.getEntryCount());
        assertEquals(4, b.getEntryCount());

        assertTrue(instance.hasNext());
        assertEquals(5, instance.next().getIndex());
        instance.remove();
        assertEquals(0.0, a.get(5), 0.0);
        assertEquals(0.0, b.get(5), 0.0);
        assertEquals(5.0, b.get(2), 0.0);
        assertEquals(4.0, a.get(8), 0.0);
        assertEquals(4.0, b.get(7), 0.0);
        assertEquals(3, a.getEntryCount());
        assertEquals(4, b.getEntryCount());
        assertFalse(instance.hasNext());

        // Dense vectors and same vector passed twice.
        final Vector dense = new Vector3(1.0, 2.0, 3.0);
        instance = new VectorIntersectionIterator(dense, dense);
        assertEquals(0, instance.next().getIndex());
        instance.remove();
        assertEquals(0.0, dense.get(0), 0.0);
        assertEquals(2.0, dense.get(1), 0.0);
        assertEquals(3.0, dense.get(2), 0.0);
        assertEquals(1, instance.next().getIndex());
        assertEquals(2, instance.next().getIndex());
        assertFalse(instance.hasNext());

        // Remove on custom.SparseVector leaves explicit zeros that subsequent
        // iterations must skip.
        final VectorFactory<?> customSparse = new CustomSparseVectorFactory();
        final Vector cs1 = customSparse.createVector(6);
        final Vector cs2 = customSparse.createVector(6);
        cs1.set(1, 2.0);
        cs2.set(1, 3.0);
        cs1.set(4, 5.0);
        cs2.set(4, 6.0);
        instance = new VectorIntersectionIterator(cs1, cs2);
        assertEquals(1, instance.next().getIndex());
        instance.remove();
        assertEquals(0.0, cs1.get(1), 0.0);
        assertEquals(0.0, cs2.get(1), 0.0);
        assertEquals(2, cs1.getEntryCount());
        assertEquals(2, cs2.getEntryCount());
        assertEquals(4, instance.next().getIndex());
        assertFalse(instance.hasNext());

        // Iterating again skips the explicit zeros written by remove().
        instance = new VectorIntersectionIterator(cs1, cs2);
        assertTrue(instance.hasNext());
        assertNextEntry(instance, 4, 5.0, 6.0);
        assertFalse(instance.hasNext());
    }

    /**
     * Test that remove() throws IllegalStateException before next().
     */
    @Test(expected = IllegalStateException.class)
    public void testRemoveBeforeNext()
    {
        final VectorIntersectionIterator instance =
            new VectorIntersectionIterator(
                new Vector3(1.0, 2.0, 3.0), new Vector3(1.0, 2.0, 3.0));
        instance.remove();
    }

    /**
     * Test that calling remove() twice throws IllegalStateException.
     */
    @Test(expected = IllegalStateException.class)
    public void testRemoveTwice()
    {
        final VectorIntersectionIterator instance =
            new VectorIntersectionIterator(
                new Vector3(1.0, 2.0, 3.0), new Vector3(1.0, 2.0, 3.0));
        instance.next();
        instance.remove();
        instance.remove();
    }

    /**
     * Test that remove() throws IllegalStateException after exhaustion.
     */
    @Test(expected = IllegalStateException.class)
    public void testRemoveAfterExhaustedNext()
    {
        final VectorIntersectionIterator instance =
            new VectorIntersectionIterator(
                new Vector3(1.0, 0.0, 0.0), new Vector3(1.0, 0.0, 0.0));
        instance.next();
        try
        {
            instance.next();
            fail("Expected NoSuchElementException");
        }
        catch (NoSuchElementException expected)
        {
            // Expected.
        }
        instance.remove();
    }

}
