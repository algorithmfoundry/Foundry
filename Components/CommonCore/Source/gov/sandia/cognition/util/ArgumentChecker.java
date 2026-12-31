/*
 * File:                ArgumentChecker.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright June 16, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. Export
 * of this program may require a license from the United States Government.
 * See CopyrightHistory.txt for complete details.
 */

package gov.sandia.cognition.util;

import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.Vector;
import java.util.Collection;

/**
 * A utility class for checking arguments to a function. If the constraint is
 * violated, then an IllegalArgumentException is thrown.
 * 
 * @author  Justin Basilico
 * @since   3.1
 */
public class ArgumentChecker
    extends Object
{

    /**
     * Asserts that the given value is not null. If the assertion is violated,
     * an IllegalArgumentException is thrown.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     */
    public static void assertIsNotNull(
        final String argument,
        final Object value)
    {
        if (value == null)
        {
            throw new IllegalArgumentException(argument + " cannot be null.");
        }
    }

    /**
     * Asserts the given value is positive (> 0). If the assertion is violated,
     * an IllegalArgumentException is thrown.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     */
    public static void assertIsPositive(
        final String argument,
        final int value)
    {
        if (!(value > 0))
        {
            throw new IllegalArgumentException(argument + " must be positive "
                + "(was " + value + ").");
        }
    }

    /**
     * Asserts the given value is positive (> 0). If the assertion is violated,
     * an IllegalArgumentException is thrown.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     */
    public static void assertIsPositive(
        final String argument,
        final long value)
    {
        if (value <= 0)
        {
            throw new IllegalArgumentException(argument + " must be positive "
                + "(was " + value + ").");
        }
    }

    /**
     * Asserts the given value is positive (> 0.0). If the assertion is
     * violated, an IllegalArgumentException is thrown. NaNs fail the assertion.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     */
    public static void assertIsPositive(
        final String argument,
        final double value)
    {
        if (!(value > 0.0))
        {
            throw new IllegalArgumentException(argument + " must be positive "
                + "(was " + value + ").");
        }
    }

    /**
     * Asserts that all elements of the given vector are positive. If the
     * assertion is violated, an IllegalArgumentException is thrown. NaNs are
     * treated as not positive.
     *
     * @param   argument
     *      The name of the argument.
     * @param   vector
     *      The vector to check the elements of. Cannot be null.
     * @since   4.1.0
     */
    public static void assertIsPositive(
        final String argument,
        final Vector vector)
    {
        assertIsNotNull(argument, vector);
        final int dimensionality = vector.getDimensionality();
        for (int i = 0; i < dimensionality; i++)
        {
            final double value = vector.get(i);
            if (!(value > 0.0))
            {
                throw new IllegalArgumentException(argument + " element " + i
                    + " must be positive (was " + value + ").");
            }
        }
    }

    /**
     * Asserts that the given argument is non-negative (>=0.0). If the assertion
     * is violated, an IllegalArgumentException is thrown.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     */
    public static void assertIsNonNegative(
        final String argument,
        final int value)
    {
        if (!(value >= 0))
        {
            throw new IllegalArgumentException(argument + " cannot be negative "
                + "(was " + value + ").");
        }
    }

    /**
     * Asserts that the given argument is non-negative (>=0.0). If the assertion
     * is violated, an IllegalArgumentException is thrown. NaNs fail the
     * assertion.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     */
    public static void assertIsNonNegative(
        final String argument,
        final long value)
    {
        if (value < 0)
        {
            throw new IllegalArgumentException(argument + " cannot be negative "
                + "(was " + value + ").");
        }
    }

    /**
     * Asserts that the given argument is non-negative (>=0.0). If the assertion
     * is violated, an IllegalArgumentException is thrown.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     */
    public static void assertIsNonNegative(
        final String argument,
        final double value)
    {
        if (!(value >= 0.0))
        {
            throw new IllegalArgumentException(argument + " cannot be negative "
                + "(was " + value + ").");
        }
    }

    /**
     * Asserts that all elements of the given vector are non-negative. If the
     * assertion is violated, an IllegalArgumentException is thrown. NaNs are
     * treated as not non-negative.
     *
     * @param   argument
     *      The name of the argument.
     * @param   vector
     *      The vector to check the elements of. Cannot be null.
     * @since   4.1.0
     */
    public static void assertIsNonNegative(
        final String argument,
        final Vector vector)
    {
        assertIsNotNull(argument, vector);
        final int dimensionality = vector.getDimensionality();
        for (int i = 0; i < dimensionality; i++)
        {
            final double value = vector.get(i);
            if (!(value >= 0.0))
            {
                throw new IllegalArgumentException(argument + " element " + i
                    + " cannot be negative (was " + value + ").");
            }
        }
    }

    /**
     * Asserts that the given argument is in the given range, inclusive.
     * If the assertion is violated, an IllegalArgumentException is thrown.
     * NaNs are treated as outside of the range.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     * @param   lowerBound
     *      The lower bound of the value (inclusive).
     * @param   upperBound
     *      The upper bound of the value (inclusive).
     */
    public static void assertIsInRangeInclusive(
        final String argument,
        final double value,
        final double lowerBound,
        final double upperBound)
    {
        if (!(value >= lowerBound && value <= upperBound))
        {
            throw new IllegalArgumentException(
                "" + argument + " must be between "
                + lowerBound + " and " + upperBound + " (was " + value + ").");
        }
    }

    /**
     * Asserts that the given argument is in the given range, inclusive.
     * If the assertion is violated, an IllegalArgumentException is thrown.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     * @param   lowerBound
     *      The lower bound of the value (inclusive).
     * @param   upperBound
     *      The upper bound of the value (inclusive).
     * @since   4.1.0
     */
    public static void assertIsInRangeInclusive(
        final String argument,
        final int value,
        final int lowerBound,
        final int upperBound)
    {
        if (value < lowerBound || value > upperBound)
        {
            throw new IllegalArgumentException(argument + " must be between "
                + lowerBound + " and " + upperBound + " (was " + value + ").");
        }
    }

    /**
     * Asserts that the given argument is in the given range, exclusive.
     * If the assertion is violated, an IllegalArgumentException is thrown.
     * NaNs are treated as outside of the range.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     * @param   lowerBound
     *      The lower bound of the value (exclusive).
     * @param   upperBound
     *      The upper bound of the value (exclusive).
     */
    public static void assertIsInRangeExclusive(
        final String argument,
        final double value,
        final double lowerBound,
        final double upperBound)
    {
        if (!(value > lowerBound && value < upperBound))
        {
            throw new IllegalArgumentException(
                "" + argument + " must be between "
                + lowerBound + " and " + upperBound + " (was " + value + ").");
        }
    }

    /**
     * Asserts that all elements of the given vector are in the given range,
     * exclusive. If the assertion is violated, an IllegalArgumentException is
     * thrown. NaNs are treated as outside of the range. Elements that a sparse
     * vector does not store are checked as zeros.
     *
     * @param   argument
     *      The name of the argument.
     * @param   vector
     *      The vector to check the elements of. Cannot be null.
     * @param   lowerBound
     *      The lower bound of the elements (exclusive).
     * @param   upperBound
     *      The upper bound of the elements (exclusive).
     * @since   4.1.0
     */
    public static void assertIsInRangeExclusive(
        final String argument,
        final Vector vector,
        final double lowerBound,
        final double upperBound)
    {
        assertIsNotNull(argument, vector);
        final int dimensionality = vector.getDimensionality();
        for (int i = 0; i < dimensionality; i++)
        {
            final double value = vector.get(i);
            if (!(value > lowerBound && value < upperBound))
            {
                throw new IllegalArgumentException(
                    argument + " element " + i + " must be between "
                    + lowerBound + " and " + upperBound
                    + " (was " + value + ").");
            }
        }
    }

    /**
     * Asserts that the given argument is greater than the given lower bound and
     * at most the given upper bound. If the assertion is violated, an
     * IllegalArgumentException is thrown. NaNs are treated as outside of the
     * range.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     * @param   lowerBound
     *      The lower bound of the value (exclusive).
     * @param   upperBound
     *      The upper bound of the value (inclusive).
     * @since   4.1.0
     */
    public static void assertIsInRangeLowerExclusive(
        final String argument,
        final double value,
        final double lowerBound,
        final double upperBound)
    {
        if (!(value > lowerBound && value <= upperBound))
        {
            throw new IllegalArgumentException(argument
                + " must be greater than " + lowerBound + " and at most "
                + upperBound + " (was " + value + ").");
        }
    }

    /**
     * Asserts that the given argument is at least the given lower bound and
     * less than the given upper bound. If the assertion is violated, an
     * IllegalArgumentException is thrown. NaNs are treated as outside of the
     * range.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     * @param   lowerBound
     *      The lower bound of the value (inclusive).
     * @param   upperBound
     *      The upper bound of the value (exclusive).
     * @since   4.1.0
     */
    public static void assertIsInRangeUpperExclusive(
        final String argument,
        final double value,
        final double lowerBound,
        final double upperBound)
    {
        if (!(value >= lowerBound && value < upperBound))
        {
            throw new IllegalArgumentException(argument
                + " must be at least " + lowerBound + " and less than "
                + upperBound + " (was " + value + ").");
        }
    }

    /**
     * Asserts that the given collection is not null or empty. If the assertion
     * is violated, an IllegalArgumentException is thrown.
     *
     * @param   argument
     *      The name of the argument.
     * @param   collection
     *      The collection to check. Cannot be null or empty.
     * @since   4.1.0
     */
    public static void assertIsNotEmpty(
        final String argument,
        final Collection<?> collection)
    {
        assertIsNotNull(argument, collection);
        if (collection.isEmpty())
        {
            throw new IllegalArgumentException(argument + " cannot be empty.");
        }
    }

    /**
     * Checks that two collections have the same size.
     *
     * @param firstName Name of the first argument.
     * @param first First collection. Cannot be null.
     * @param secondName Name of the second argument.
     * @param second Second collection. Cannot be null and must have the
     *     same size as the first.
     * @since 4.1.0
     */
    public static void assertSameSize(
        final String firstName,
        final Collection<?> first,
        final String secondName,
        final Collection<?> second)
    {
        assertIsNotNull(firstName, first);
        assertIsNotNull(secondName, second);
        assertSameSize(firstName, first.size(), secondName, second.size());
    }

    /**
     * Asserts that two sizes are the same, such as the lengths of two arrays.
     * If the assertion is violated, an IllegalArgumentException is thrown. To
     * check that two vectors match, use
     * {@link Vector#assertSameDimensionality}.
     *
     * @param   firstName
     *      The name of the first argument.
     * @param   firstSize
     *      The size of the first argument.
     * @param   secondName
     *      The name of the second argument.
     * @param   secondSize
     *      The size of the second argument. Must be the same as the first.
     * @since   4.1.0
     */
    public static void assertSameSize(
        final String firstName,
        final int firstSize,
        final String secondName,
        final int secondSize)
    {
        if (firstSize != secondSize)
        {
            throw new IllegalArgumentException(firstName + " and " + secondName
                + " must have the same size (" + firstSize + " != "
                + secondSize + ").");
        }
    }

    /**
     * Asserts that a size is the expected one, such as the length of an array.
     * If the assertion is violated, an IllegalArgumentException is thrown.
     *
     * @param   argument
     *      The name of the argument.
     * @param   size
     *      The size of the argument.
     * @param   expectedSize
     *      The size that the argument must have.
     * @since   4.1.0
     */
    public static void assertSizeEquals(
        final String argument,
        final int size,
        final int expectedSize)
    {
        if (size != expectedSize)
        {
            throw new IllegalArgumentException(argument + " must have size "
                + expectedSize + " (was " + size + ").");
        }
    }

    /**
     * Asserts that a size is at least the given minimum, such as the number of
     * examples in a dataset. If the assertion is violated, an
     * IllegalArgumentException is thrown.
     *
     * @param   argument
     *      The name of the argument.
     * @param   size
     *      The size of the argument.
     * @param   minimum
     *      The smallest size allowed.
     * @since   4.1.0
     */
    public static void assertSizeAtLeast(
        final String argument,
        final int size,
        final int minimum)
    {
        if (size < minimum)
        {
            throw new IllegalArgumentException(argument
                + " must have size at least " + minimum + " (was " + size
                + ").");
        }
    }

    /**
     * Asserts that the given value is at least the given minimum. If the
     * assertion is violated, an IllegalArgumentException is thrown.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     * @param   minimum
     *      The smallest value allowed.
     * @since   4.1.0
     */
    public static void assertIsAtLeast(
        final String argument,
        final int value,
        final int minimum)
    {
        if (value < minimum)
        {
            throw new IllegalArgumentException(argument + " must be at least "
                + minimum + " (was " + value + ").");
        }
    }

    /**
     * Asserts that the given value is at least the given minimum. If the
     * assertion is violated, an IllegalArgumentException is thrown. NaNs are
     * treated as less than the minimum.
     *
     * @param   argument
     *      The name of the argument.
     * @param   value
     *      The value of the argument.
     * @param   minimum
     *      The smallest value allowed.
     * @since   4.1.0
     */
    public static void assertIsAtLeast(
        final String argument,
        final double value,
        final double minimum)
    {
        if (!(value >= minimum))
        {
            throw new IllegalArgumentException(argument + " must be at least "
                + minimum + " (was " + value + ").");
        }
    }

    /**
     * Asserts that the given vector is not null and has the given
     * dimensionality. If the assertion is violated, an
     * IllegalArgumentException is thrown. To check that two vectors match, use
     * {@link Vector#assertSameDimensionality}.
     *
     * @param   argument
     *      The name of the argument.
     * @param   vector
     *      The vector to check. Cannot be null.
     * @param   dimensionality
     *      The dimensionality that the vector must have.
     * @since   4.1.0
     */
    public static void assertDimensionalityEquals(
        final String argument,
        final Vector vector,
        final int dimensionality)
    {
        assertIsNotNull(argument, vector);
        if (vector.getDimensionality() != dimensionality)
        {
            throw new IllegalArgumentException(argument
                + " must have dimensionality " + dimensionality
                + " (was " + vector.getDimensionality() + ").");
        }
    }

    /**
     * Asserts that the given matrix is not null and is square. If the
     * assertion is violated, an IllegalArgumentException is thrown.
     *
     * @param   argument
     *      The name of the argument.
     * @param   matrix
     *      The matrix to check. Cannot be null.
     * @since   4.1.0
     */
    public static void assertIsSquare(
        final String argument,
        final Matrix matrix)
    {
        assertIsNotNull(argument, matrix);
        if (!matrix.isSquare())
        {
            throw new IllegalArgumentException(argument + " must be square"
                + " (was " + matrix.getNumRows() + "x"
                + matrix.getNumColumns() + ").");
        }
    }

    /**
     * Asserts that all elements of the given vector are finite, which means
     * that none of them are NaN or infinite. If the assertion is violated, an
     * IllegalArgumentException is thrown that says which element is not.
     *
     * @param   argument
     *      The name of the argument.
     * @param   vector
     *      The vector to check the elements of. Cannot be null.
     * @since   4.1.0
     */
    public static void assertIsAllFinite(
        final String argument,
        final Vector vector)
    {
        assertIsNotNull(argument, vector);
        vector.forEachEntry((
            final int index,
            final double value) ->
        {
            if (!Double.isFinite(value))
            {
                throw new IllegalArgumentException(argument + " element "
                    + index + " must be finite (was " + value + ").");
            }
        });
    }

    /**
     * Asserts that all elements of the given matrix are finite, which means
     * that none of them are NaN or infinite. If the assertion is violated, an
     * IllegalArgumentException is thrown that gives the row and column of an
     * element that is not.
     *
     * @param   argument
     *      The name of the argument.
     * @param   matrix
     *      The matrix to check the elements of. Cannot be null.
     * @since   4.1.0
     */
    public static void assertIsAllFinite(
        final String argument,
        final Matrix matrix)
    {
        assertIsNotNull(argument, matrix);
        matrix.forEachEntry((
            final int rowIndex,
            final int columnIndex,
            final double value) ->
        {
            if (!Double.isFinite(value))
            {
                throw new IllegalArgumentException(argument + " element ("
                    + rowIndex + ", " + columnIndex
                    + ") must be finite (was " + value + ").");
            }
        });
    }

    /**
     * Asserts that none of the elements of the given vector are NaN. Infinite
     * elements are allowed. If the assertion is violated, an
     * IllegalArgumentException is thrown that says which element is NaN.
     *
     * @param   argument
     *      The name of the argument.
     * @param   vector
     *      The vector to check the elements of. Cannot be null.
     * @since   4.1.0
     */
    public static void assertHasNoNaN(
        final String argument,
        final Vector vector)
    {
        assertIsNotNull(argument, vector);
        vector.forEachEntry((
            final int index,
            final double value) ->
        {
            if (Double.isNaN(value))
            {
                throw new IllegalArgumentException(argument + " element "
                    + index + " cannot be NaN.");
            }
        });
    }

    /**
     * Asserts that none of the elements of the given matrix are NaN. Infinite
     * elements are allowed. If the assertion is violated, an
     * IllegalArgumentException is thrown that gives the row and column of an
     * element that is NaN.
     *
     * @param   argument
     *      The name of the argument.
     * @param   matrix
     *      The matrix to check the elements of. Cannot be null.
     * @since   4.1.0
     */
    public static void assertHasNoNaN(
        final String argument,
        final Matrix matrix)
    {
        assertIsNotNull(argument, matrix);
        matrix.forEachEntry((
            final int rowIndex,
            final int columnIndex,
            final double value) ->
        {
            if (Double.isNaN(value))
            {
                throw new IllegalArgumentException(argument + " element ("
                    + rowIndex + ", " + columnIndex + ") cannot be NaN.");
            }
        });
    }
}
