/*
 * File:                IntVectorTest.java
 * Authors:             Jeremy Wendt
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright July 19, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.collection;

import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import org.junit.Test;

/**
 *
 * @author jdwendt
 */
public class IntArrayListTest
{

    /** Random number generator. */
    protected Random random = new Random(1);

    /**
     * Test that randomizeOrder gives every order about equally often.
     */
    @Test
    public void testRandomizeOrder()
    {
        for (int size = 0; size <= 1; ++size)
        {
            IntArrayList instance = IntArrayList.range(size);
            instance.randomizeOrder(random);
            assertEquals(IntArrayList.range(size), instance);
        }

        // There are 2 orders of 2 elements and 6 orders of 3 elements.
        checkRandomizeOrder(2, 2);
        checkRandomizeOrder(3, 6);
    }

    /**
     * Checks that randomizeOrder gives every order about equally often.
     *
     * @param size The number of elements to shuffle.
     * @param numOrders The number of possible orders of the elements.
     */
    private void checkRandomizeOrder(
        final int size,
        final int numOrders)
    {
        final int expectedCount = 1000;
        final Map<IntArrayList, Integer> counts = new LinkedHashMap<>();
        for (int i = 0; i < numOrders * expectedCount; ++i)
        {
            final IntArrayList instance = IntArrayList.range(size);
            instance.randomizeOrder(random);
            counts.merge(instance, 1, Integer::sum);
        }

        assertEquals(numOrders, counts.size());
        for (int count : counts.values())
        {
            assertEquals(expectedCount, count, 150);
        }
    }

    @Test
    public void basicTest()
    {
        IntArrayList v = new IntArrayList(10);
        v.add(1);
        v.add(2);
        v.add(3);
        v.add(4);

        assertEquals(4, v.size());
        for (int i = 0; i < v.size(); ++i)
        {
            assertEquals(i + 1, v.get(i), 1e-12);
        }

        v.decreaseTo(3);
        assertEquals(3, v.size());
        for (int i = 0; i < v.size(); ++i)
        {
            assertEquals(i + 1, v.get(i), 1e-12);
        }
        // decreaseTo has to be less than the current size
        try
        {
            v.decreaseTo(4);
            assertTrue(false);
        }
        catch (IllegalArgumentException iae)
        {
            // This is the correct path
        }

        v.increaseTo(15);
        // Just increases the backing-store size, not the visible size
        assertEquals(3, v.size());
        for (int i = 0; i < v.size(); ++i)
        {
            assertEquals(i + 1, v.get(i), 1e-12);
        }
        try
        {
            v.increaseTo(4);
            assertTrue(false);
        }
        catch (IllegalArgumentException iae)
        {
            // This is the correct path
        }

        IntArrayList d = new IntArrayList(10);
        d.add(1);
        d.add(2);
        d.add(3);
        assertTrue(v.equals(d));
        assertTrue(d.equals(v));
        assertTrue(v.equals(v));
        assertEquals(v.hashCode(), d.hashCode());

        try
        {
            v.get(4);
            assertTrue(false);
        }
        catch (ArrayIndexOutOfBoundsException aioobe)
        {
            // The correct path
        }

        try
        {
            v.get(-1);
            assertTrue(false);
        }
        catch (ArrayIndexOutOfBoundsException aioobe)
        {
            // The correct path
        }

        v.plusEquals(1, 3);
        v.set(0, 2);
        assertEquals(2, v.get(0), 1e-12);
        assertEquals(5, v.get(1), 1e-12);
        try
        {
            v.set(-1, 1);
            assertTrue(false);
        }
        catch (ArrayIndexOutOfBoundsException aioobe)
        {
            // The correct path
        }
        try
        {
            v.set(5, 1);
            assertTrue(false);
        }
        catch (ArrayIndexOutOfBoundsException aioobe)
        {
            // The correct path
        }
        try
        {
            v.plusEquals(-1, 1);
            assertTrue(false);
        }
        catch (ArrayIndexOutOfBoundsException aioobe)
        {
            // The correct path
        }
        try
        {
            v.plusEquals(5, 1);
            assertTrue(false);
        }
        catch (ArrayIndexOutOfBoundsException aioobe)
        {
            // The correct path
        }

        v.swap(0, 1);
        assertEquals(5, v.get(0), 1e-12);
        assertEquals(2, v.get(1), 1e-12);
        try
        {
            v.swap(5, 1);
            assertTrue(false);
        }
        catch (ArrayIndexOutOfBoundsException aioobe)
        {
            // The correct path
        }
        try
        {
            v.swap(-1, 1);
            assertTrue(false);
        }
        catch (ArrayIndexOutOfBoundsException aioobe)
        {
            // The correct path
        }

        v.clear();
        assertEquals(0, v.size());
        v.shrinkToFit();
    }

    /**
     * Test of adding to a list that has no storage allocated.
     */
    @Test
    public void testAddWithZeroCapacity()
    {
        IntArrayList instance = new IntArrayList(0);
        for (int i = 0; i < 5; ++i)
        {
            instance.add(i);
            assertEquals(i + 1, instance.size());
        }
        for (int i = 0; i < 5; ++i)
        {
            assertEquals(i, instance.get(i), 0.0);
        }

        instance = IntArrayList.zeros(0);
        instance.add(1);
        assertEquals(1, instance.size());

        instance.reserve(0);
        assertEquals(0, instance.size());
        instance.add(2);
        assertEquals(1, instance.size());
        assertEquals(2, instance.get(0), 0.0);
    }

    /**
     * Test of shrinkToFit method, of class IntArrayList.
     */
    @Test
    public void testShrinkToFit()
    {
        IntArrayList instance = new IntArrayList(10);
        instance.add(1);
        instance.add(2);
        instance.shrinkToFit();
        assertEquals(2, instance.length());
        assertEquals(2, instance.size());
        assertEquals(1, instance.get(0), 0.0);
        assertEquals(2, instance.get(1), 0.0);

        instance.add(3);
        assertEquals(3, instance.size());
        assertEquals(3, instance.get(2), 0.0);

        // An empty list shrinks to no storage but can still grow.
        instance.clear();
        instance.shrinkToFit();
        assertEquals(0, instance.length());
        instance.add(4);
        assertEquals(1, instance.size());
        assertEquals(4, instance.get(0), 0.0);
    }

}
