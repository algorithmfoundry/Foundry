/*
 * File:                VectorUtil.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright March 12, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. Export
 * of this program may require a license from the United States Government.
 * See CopyrightHistory.txt for complete details.
 *
 */

package gov.sandia.cognition.math.matrix;

import gov.sandia.cognition.util.ArgumentChecker;
import java.util.Iterator;

/**
 * Utility methods for dealing with vectors.
 *
 * @author  Justin Basilico
 * @since   3.0
 */
public class VectorUtil
    extends Object
{

    /**
     * Gets the dimensionality of the given vector, if it is not null.
     * Otherwise, -1 is returned.
     *
     * @param   vector
     *      The vector to get the dimensionality of.
     * @return
     *      The dimensionality of the given vector, if it is not null.
     *      Otherwise, -1 is returned.
     */
    public static int safeGetDimensionality(
        final Vectorizable vector)
    {
        if (vector == null)
        {
            return -1;
        }
        else
        {
            return safeGetDimensionality(vector.convertToVector());
        }
    }

    /**
     * Gets the dimensionality of the given vector, if it is not null.
     * Otherwise, -1 is returned.
     *
     * @param   vector
     *      The vector to get the dimensionality of.
     * @return
     *      The dimensionality of the given vector, if it is not null.
     *      Otherwise, -1 is returned.
     */
    public static int safeGetDimensionality(
        final Vector vector)
    {
        if (vector == null)
        {
            return -1;
        }
        else
        {
            return vector.getDimensionality();
        }
    }

    /**
     * Returns a new vector whose elements are the elements of the original
     * vector, divided by the sum of the values of the elements. If the sum is
     * zero, then the result is just a duplicate of the input vector.
     *
     * @param   input
     *      The vector to divide by its sum.
     * @return
     *      A new vector whose elements are the elements from the given vector,
     *      divided by its sum.
     * @since   4.1.0
     */
    public static Vector divideBySum(
        final Vector input)
    {
        final Vector result = input.clone();
        divideBySumEquals(result);
        return result;
    }

    /**
     * Divides all of the given elements of the vector by the sum of the
     * elements. If the sum is zero, then the vector is not modified.
     *
     * @param   vector
     *      The vector to divide the elements by the sum. It is modified by
     *      this method.
     * @since   4.1.0
     */
    public static void divideBySumEquals(
        final Vector vector)
    {
        final double sum = vector.sum();
        if (sum != 0.0)
        {
            vector.scaleEquals(1.0 / sum);
        }
    }

    /**
     * Evaluates the softmax function on the given vector and returns the
     * output in a new vector. Since the output has no zeros unless an element
     * underflows, a sparse input gives a dense result. See
     * {@link #softmaxEquals(Vector)}.
     *
     * @param   input
     *      The input vector. It is not modified.
     * @return
     *      A new vector of the same dimensionality with the output of the
     *      softmax.
     * @since   4.1.0
     */
    public static Vector softmax(
        final Vector input)
    {
        final Vector result = input.cloneDense();
        softmaxEquals(result);
        return result;
    }

    /**
     * Evaluates the softmax function on the given vector in-place. Each
     * element x_i becomes e^x_i / \sum_j e^x_j, so the outputs are between 0
     * and 1 and sum to 1. The largest element is subtracted before taking
     * exponents so that large elements do not overflow, while elements far
     * below the largest one underflow to zero. If there is a NaN or a positive
     * infinity, or every element is negative infinity, then every output is
     * NaN.
     *
     * @param   vector
     *      The input vector. The output is written over its elements. For a
     *      sparse vector, this stores every element.
     * @since   4.1.0
     */
    public static void softmaxEquals(
        final Vector vector)
    {
        final double max = vector.getMaxValue();
        vector.transformEquals((
            final double value) ->
        {
            return Math.exp(value - max);
        });
        divideBySumEquals(vector);
    }

    /**
     * Returns a new vector whose elements are the elements of the original
     * vector, divided by the 1-norm of the vector (the sum of the absolute
     * values of the elements). If the 1-norm is zero (which means all the
     * elements are zero), then the result is just a duplicate of the input
     * (zero) vector.
     *
     * @param   input
     *      The vector to divide by its 1-norm.
     * @return
     *      A new vector whose elements are the elements from the given vector,
     *      divided by its 1-norm.
     */
    public static Vector divideByNorm1(
        final Vector input)
    {
        final Vector clone = input.clone();
        divideByNorm1Equals(clone);
        return clone;
    }

    /**
     * Divides all of the given elements of the vector by the 1-norm (the sum
     * of the absolute values of the elements). If the 1-norm is zero (which
     * means all the elements are zero), then the vector is not modified.
     *
     * @param   vector
     *      The vector to divide the elements by the 1-norm. It is modified by
     *      this method.
     */
    public static void divideByNorm1Equals(
        final Vector vector)
    {
        final double norm1 = vector.norm1();
        if (norm1 != 0.0)
        {
            vector.scaleEquals(1.0 / norm1);
        }
    }

    /**
     * Returns a new vector whose elements are the elements of the original
     * vector, divided by the 2-norm of the vector (the square root of the sum
     * of the squared values of the elements). If the 2-norm is zero (which 
     * means all the elements are zero), then the result is just a duplicate 
     * of the input (zero) vector.
     *
     * @param   input
     *      The vector to divide by its 2-norm.
     * @return
     *      A new vector whose elements are the elements from the given vector,
     *      divided by its 2-norm.
     */
    public static Vector divideByNorm2(
        final Vector input)
    {
        final Vector clone = input.clone();
        divideByNorm2Equals(clone);
        return clone;
    }

    /**
     * Divides all of the given elements of the vector by the 2-norm (the square 
     * root of the sum of the squared values of the elements). If the 2-norm is 
     * zero (which means all the elements are zero), then the vector is not 
     * modified.
     *
     * @param   vector
     *      The vector to divide the elements by the 2-norm. It is modified by
     *      this method.
     */
    public static void divideByNorm2Equals(
        final Vector vector)
    {
        final double norm2 = vector.norm2();
        if (norm2 != 0.0)
        {
            vector.scaleEquals(1.0 / norm2);
        }
    }
    
    /**
     * Performs linear interpolation between two vectors.
     *
     * If percent is between 0.0 and 1.0, the result is: percent (y - x) + x.
     * If percent is less than 0.0, the result is x. If percent is
     * greater than 1.0, the result is y.
     *
     * @param   first
     *      The first vector. Sometimes this is referred to as x.
     * @param second
     *      The second vector. Sometimes this is referred to as y.
     * @param   percent
     *      A value between 0.0 and 1.0 to interpolate between the two vectors.
     *      Sometimes this is also referred to as alpha.
     * @return
     *      A new vector that is linearly interpolated between the two vectors
     *      vectors.
     */
    public static Vector interpolateLinear(
        final Vectorizable first,
        final Vectorizable second,
        final double percent)
    {
        return interpolateLinear(
            first.convertToVector(), second.convertToVector(), percent);
    }

    /**
     * Performs linear interpolation between two vectors.
     * 
     * If percent is between 0.0 and 1.0, the result is: percent * (y - x) + x.
     * If percent is less than 0.0, the result is x. If percent is greater than
     * 1.0, the result is y.
     *
     * @param   first
     *      The first vector. Sometimes this is referred to as x.
     * @param second
     *      The second vector. Sometimes this is referred to as y.
     * @param   percent
     *      A value between 0.0 and 1.0 to interpolate between the two vectors.
     *      Sometimes this is also referred to as alpha.
     * @return
     *      A new vector that is linearly interpolated between the two vectors
     *      vectors.
     */
    public static Vector interpolateLinear(
        final Vector first,
        final Vector second,
        final double percent)
    {
        if (percent <= 0.0)
        {
            // The result is just the first value.
            return first.clone();
        }
        else if (percent >= 1.0)
        {
            // The result is just the second value.
            return second.clone();
        }

        // Do the interpolation: alpha * (y - x) + x
        final Vector result = second.minus(first);
        result.scaleEquals(percent);
        result.plusEquals(first);
        return result;
    }

    /**
     * Asserts that all of the dimensionalities of the vectors in the
     * given set of data equal the given dimensionality.
     *
     * @param   data
     *      A collection of input-output pairs.
     * @param   dimensionality
     *      The dimensionality that all the inputs must have.
     * @throws  DimensionalityMismatchException
     *      If the dimensionalities are not all equal.
     */
    public static void assertDimensionalitiesAllEqual(
        final Iterable<? extends Vectorizable> data,
        final int dimensionality)
    {
        if (data != null)
        {
            for (Vectorizable example : data)
            {
                if (example == null)
                {
                    // Ignore null examples.
                    continue;
                }

                final Vector vector = example.convertToVector();
                if (vector == null)
                {
                    // Ignore null vectors.
                    continue;
                }

                // Make sure this dimensionality is correct.
                vector.assertDimensionalityEquals(dimensionality);
            }
        }
    }
    
    /**
     * Finds the next entry in the iterator that is non-zero or null if it
     * runs out of elements in the iterator. Note that {@code -0.0} is treated
     * as zero and {@code NaN} is treated as non-zero.
     *
     * @param   iterator
     *      The iterator to find the next non-zero entry in. Cannot be null.
     * @return
     *      The entry for the next non-zero value in the given iterator, or null
     *      if there is no such entry.
     * @since   4.1.0
     */
    public static VectorEntry nextNonZeroOrNull(
        final Iterator<VectorEntry> iterator)
    {
        ArgumentChecker.assertIsNotNull("iterator", iterator);

        // Go through the iterator to find the match.
        while (iterator.hasNext())
        {
            // Get the next element and see if it is a non-zero.
            final VectorEntry next = iterator.next();
            if (next.getValue() != 0.0)
            {
                // Not a zero, so found what we were looking for.
                return next;
            }
        }

        // Didn't find any remaining non-zero entries.
        return null;
    }

    /**
     * Asserts that there are no NaN or infinite values in a collection of
     * vectors, such as the data to cluster. If the assertion is violated, an
     * IllegalArgumentException is thrown that says which example and element is
     * the problem, counting from zero. Null examples are ignored. For
     * input-output pairs, use DatasetUtil.assertIsAllFinite.
     *
     * @param   data
     *      The vectors to check. Cannot be null.
     * @since   4.1.0
     */
    public static void assertIsAllFinite(
        final Iterable<? extends Vectorizable> data)
    {
        ArgumentChecker.assertIsNotNull("data", data);
        int index = 0;
        for (final Vectorizable example : data)
        {
            if (example != null)
            {
                // Only make the name when it is needed, since most data is
                // good.
                final Vector vector = example.convertToVector();
                if (!vector.isAllFinite())
                {
                    ArgumentChecker.assertIsAllFinite(
                        "data example " + index, vector);
                }
            }
            index++;
        }
    }

    /**
     * Asserts that there are no NaN values in a collection of vectors, such as
     * the data to cluster. Infinite values are allowed. If the assertion is
     * violated, an IllegalArgumentException is thrown that says which example
     * and element is the problem, counting from zero. Null examples are
     * ignored. For input-output pairs, use DatasetUtil.assertHasNoNaN.
     *
     * @param   data
     *      The vectors to check. Cannot be null.
     * @since   4.1.0
     */
    public static void assertHasNoNaN(
        final Iterable<? extends Vectorizable> data)
    {
        ArgumentChecker.assertIsNotNull("data", data);
        int index = 0;
        for (final Vectorizable example : data)
        {
            if (example != null)
            {
                // Only make the name when it is needed, since most data is
                // good.
                final Vector vector = example.convertToVector();
                if (vector.hasNaN())
                {
                    ArgumentChecker.assertHasNoNaN(
                        "data example " + index, vector);
                }
            }
            index++;
        }
    }

}
