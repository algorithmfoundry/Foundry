/*
 * File:                ArrayUtil.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright September 23, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. Export
 * of this program may require a license from the United States Government.
 * See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.collection;

import java.util.Arrays;

/**
 * Utility class for handling arrays.
 * 
 * @author  Justin Basilico
 * @since   3.1
 */
public class ArrayUtil
    extends Object
{

    /**
     * Creates a new copy of the given array.
     *
     * @param   array
     *      The array to copy.
     * @return
     *      A copy of the given array.
     */
    public static boolean[] copy(
        final boolean[] array)
    {
        if (array == null)
        {
            return null;
        }
        else
        {
            return Arrays.copyOf(array, array.length);
        }
    }

    /**
     * Creates a new copy of the given array.
     *
     * @param   array
     *      The array to copy.
     * @return
     *      A copy of the given array.
     */
    public static int[] copy(
        final int[] array)
    {
        if (array == null)
        {
            return null;
        }
        else
        {
            return Arrays.copyOf(array, array.length);
        }
    }

    /**
     * Creates a new copy of the given array.
     *
     * @param   array
     *      The array to copy.
     * @return
     *      A copy of the given array.
     */
    public static long[] copy(
        final long[] array)
    {
        if (array == null)
        {
            return null;
        }
        else
        {
            return Arrays.copyOf(array, array.length);
        }
    }

    /**
     * Creates a new copy of the given array.
     *
     * @param   array
     *      The array to copy.
     * @return
     *      A copy of the given array.
     */
    public static double[] copy(
        final double[] array)
    {
        if (array == null)
        {
            return null;
        }
        else
        {
            return Arrays.copyOf(array, array.length);
        }
    }

    /**
     * Creates a new copy of the given array. Does not copy the elements.
     *
     * @param   <T>
     *      The type of data in the array.
     * @param   array
     *      The array to copy. Does not copy the elements.
     * @return
     *      A copy of the given array.
     */
    public static <T> T[] copy(
        final T[] array)
    {
        if (array == null)
        {
            return null;
        }
        else
        {
            return Arrays.copyOf(array, array.length);
        }
    }

    /**
     * Reverses the ordering of elements in an array.
     *
     * @param   array
     *      The array to reverse the elements in.
     */
    public static void reverse(
        final boolean[] array)
    {
        if (array != null)
        {
            final int length = array.length;
            int i = 0;
            int j = length - 1;
            while (i < j)
            {
                final boolean temp = array[i];
                array[i] = array[j];
                array[j] = temp;
                i++;
                j--;
            }
        }
    }

    /**
     * Reverses the ordering of elements in an array.
     *
     * @param   array
     *      The array to reverse the elements in.
     */
    public static void reverse(
        final int[] array)
    {
        if (array != null)
        {
            final int length = array.length;
            int i = 0;
            int j = length - 1;
            while (i < j)
            {
                final int temp = array[i];
                array[i] = array[j];
                array[j] = temp;
                i++;
                j--;
            }
        }
    }

    /**
     * Reverses the ordering of elements in an array.
     *
     * @param   array
     *      The array to reverse the elements in.
     */
    public static void reverse(
        final long[] array)
    {
        if (array != null)
        {
            final int length = array.length;
            int i = 0;
            int j = length - 1;
            while (i < j)
            {
                final long temp = array[i];
                array[i] = array[j];
                array[j] = temp;
                i++;
                j--;
            }
        }
    }

    /**
     * Reverses the ordering of elements in an array.
     *
     * @param   array
     *      The array to reverse the elements in.
     */
    public static void reverse(
        final double[] array)
    {
        if (array != null)
        {
            final int length = array.length;
            int i = 0;
            int j = length - 1;
            while (i < j)
            {
                final double temp = array[i];
                array[i] = array[j];
                array[j] = temp;
                i++;
                j--;
            }
        }
    }

    /**
     * Reverses the ordering of elements in an array.
     *
     * @param   array
     *      The array to reverse the elements in.
     */
    public static void reverse(
        final Object[] array)
    {
        if (array != null)
        {
            final int length = array.length;
            int i = 0;
            int j = length - 1;
            while (i < j)
            {
                final Object temp = array[i];
                array[i] = array[j];
                array[j] = temp;
                i++;
                j--;
            }
        }
    }

    /**
     * Determines if the given array is null or empty (length 0).
     *
     * @param   array
     *      The array.
     * @return
     *      True if the array is null or length 0. Otherwise, false.
     */
    public static boolean isEmpty(
        final boolean[] array)
    {
        return array == null || array.length <= 0;
    }

    /**
     * Determines if the given array is null or empty (length 0).
     *
     * @param   array
     *      The array.
     * @return
     *      True if the array is null or length 0. Otherwise, false.
     */
    public static boolean isEmpty(
        final int[] array)
    {
        return array == null || array.length <= 0;
    }

    /**
     * Determines if the given array is null or empty (length 0).
     *
     * @param   array
     *      The array.
     * @return
     *      True if the array is null or length 0. Otherwise, false.
     */
    public static boolean isEmpty(
        final long[] array)
    {
        return array == null || array.length <= 0;
    }
    
    /**
     * Determines if the given array is null or empty (length 0).
     *
     * @param   array
     *      The array.
     * @return
     *      True if the array is null or length 0. Otherwise, false.
     */
    public static boolean isEmpty(
        final double[] array)
    {
        return array == null || array.length <= 0;
    }
    
    /**
     * Determines if the given array is null or empty (length 0).
     *
     * @param   array
     *      The array.
     * @return
     *      True if the array is null or length 0. Otherwise, false.
     */
    public static boolean isEmpty(
        final Object[] array)
    {
        return array == null || array.length <= 0;
    }

    /**
     * Creates an array of the integers 0 through n - 1, in order.
     *
     * @param   n
     *      The length of the array. Cannot be negative.
     * @return
     *      The array {0, 1, ..., n - 1}.
     */
    public static int[] createRange(
        final int n)
    {
        return createRange(0, n);
    }

    /**
     * Creates an array of the integers start through end - 1, in order. The
     * end is exclusive, as in IntStream.range and Arrays.copyOfRange, so the
     * array has length end - start.
     *
     * @param   start
     *      The first integer in the array.
     * @param   end
     *      One more than the last integer in the array. Cannot be less than
     *      start.
     * @return
     *      The array {start, start + 1, ..., end - 1}.
     */
    public static int[] createRange(
        final int start,
        final int end)
    {
        final int[] result = new int[end - start];
        for (int i = 0; i < result.length; i++)
        {
            result[i] = start + i;
        }
        return result;
    }

    /**
     * Counts the nonzero values in the given array.
     *
     * @param   array
     *      The array. Cannot be null.
     * @return
     *      The number of values in the array that are not zero.
     */
    public static int countNonZeros(
        final double[] array)
    {
        int result = 0;
        for (final double value : array)
        {
            if (value != 0.0)
            {
                result++;
            }
        }
        return result;
    }

    /**
     * Searches a sorted range of an array for a key, the way
     * Arrays.binarySearch does, but probing forward from the start of the
     * range at steps that double (1, 2, 4, ...) until it passes the key, and
     * then searching only the last step. This costs time logarithmic in how
     * far the key is from the start, instead of in the length of the range,
     * so it is faster when the key is usually near the start, as when walking
     * the elements of one sorted array through a larger one, each search
     * starting just after the last.
     *
     * @param   array
     *      The array to search. The range must be sorted in increasing order.
     * @param   fromIndex
     *      The index of the first element to search (inclusive).
     * @param   toIndex
     *      The index of the last element to search (exclusive).
     * @param   key
     *      The value to search for.
     * @return
     *      The index of the key, if it is in the range; otherwise
     *      (-(insertion point) - 1), where the insertion point is the index
     *      of the first element greater than the key, or toIndex if there is
     *      none. As with Arrays.binarySearch, the result is at least zero
     *      exactly when the key is found.
     */
    public static int gallopingSearch(
        final int[] array,
        final int fromIndex,
        final int toIndex,
        final int key)
    {
        // Probe at offsets 1, 2, 4, ... from the start. The element at half
        // the final offset is less than the key, and the one at the final
        // offset is not (or is past the end), so the key's place is between.
        // An offset that would pass the end becomes the length instead, which
        // keeps it from overflowing.
        final int length = toIndex - fromIndex;
        int bound = 1;
        while (bound < length && array[fromIndex + bound] < key)
        {
            bound = bound <= length / 2 ? bound * 2 : length;
        }
        return Arrays.binarySearch(array, fromIndex + bound / 2,
            fromIndex + Math.min(bound + 1, length), key);
    }

}
