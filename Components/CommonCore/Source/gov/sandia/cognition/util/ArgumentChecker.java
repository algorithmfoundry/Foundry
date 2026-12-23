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
        final int firstSize = first.size();
        final int secondSize = second.size();
        if (firstSize != secondSize)
        {
            throw new IllegalArgumentException(firstName + " and " + secondName
                + " must have the same size (" + firstSize + " != " + secondSize + ").");
        }
    }
}
