/*
 * File:                ArgumentCheckerTest.java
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
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.SparseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.Vector3;
import java.util.Arrays;
import java.util.Collections;
import junit.framework.TestCase;
import static org.junit.Assert.assertThrows;

/**
 * Unit tests for class ArgumentChecker.
 *
 * @author  Justin Basilico
 * @since   3.1
 */
public class ArgumentCheckerTest
    extends TestCase
{
    /**
     * Creates a new test.
     *
     * @param   testName The test name.
     */
    public ArgumentCheckerTest(
        String testName)
    {
        super(testName);
    }

    /**
     * Test of assertIsNotNull method, of class ArgumentChecker.
     */
    public void testAssertIsNotNull()
    {
        String argument = "x";
        ArgumentChecker.assertIsNotNull(argument, new Object());
        assertThrows(IllegalArgumentException.class,
            () -> ArgumentChecker.assertIsNotNull(argument, null));
    }

    /**
     * Test of assertIsPositive method, of class ArgumentChecker.
     */
    public void testAssertIsPositive_String_int()
    {
        String argument = "x";
        int[] goodValues = {1, 2, 3, 5, 12, 103, 1000, Integer.MAX_VALUE};
        for (int value : goodValues)
        {
            ArgumentChecker.assertIsPositive(argument, value);
        }

        int[] badValues = {0, -1, -2, -3, -5, -12, -103, -100, Integer.MIN_VALUE};
        for (int badValue : badValues)
        {
            boolean exceptionThrown = false;
            try
            {
                ArgumentChecker.assertIsPositive(argument, badValue);
            }
            catch (IllegalArgumentException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                 assertTrue("Should have been an exception: " + badValue,
                     exceptionThrown);
            }
        }
    }

    /**
     * Test of assertIsPositive method, of class ArgumentChecker.
     */
    public void testAssertIsPositive_String_long()
    {
        String argument = "x";
        ArgumentChecker.assertIsPositive(argument, 1L);
        ArgumentChecker.assertIsPositive(argument, 2L);
        assertThrows(IllegalArgumentException.class,
            () -> ArgumentChecker.assertIsPositive(argument, 0L));

        assertThrows(IllegalArgumentException.class,
            () -> ArgumentChecker.assertIsPositive(argument, -1L));
    }

    /**
     * Test of assertIsPositive method, of class ArgumentChecker.
     */
    public void testAssertIsPositive_String_double()
    {
        String argument = "x";
        double[] goodValues = {0.1, 1.0, 1.1, 2.3, 3.4, 12.13, 103, 1000,
            Math.PI, Math.E, Double.MIN_VALUE, Double.MIN_NORMAL,
            Double.POSITIVE_INFINITY};
        for (double value : goodValues)
        {
            ArgumentChecker.assertIsPositive(argument, value);
        }

        double[] badValues = {0.0, -0.0, -0.1, -1.0, -1.1, -2.3, -3.4, -12.13, -103, -1000,
            -Math.PI, -Math.E, -Double.MIN_VALUE, -Double.MIN_NORMAL,
            Double.NEGATIVE_INFINITY, Double.NaN};
        for (double badValue : badValues)
        {
            boolean exceptionThrown = false;
            try
            {
                ArgumentChecker.assertIsPositive(argument, badValue);
            }
            catch (IllegalArgumentException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                 assertTrue("Should have been an exception: " + badValue,
                     exceptionThrown);
            }
        }
    }

    /**
     * Test of assertIsNonNegative method, of class ArgumentChecker.
     */
    public void testAssertIsNonNegative_String_int()
    {
        String argument = "x";
        int[] goodValues = {0, 1, 2, 3, 5, 12, 103, 1000, Integer.MAX_VALUE};
        for (int value : goodValues)
        {
            ArgumentChecker.assertIsNonNegative(argument, value);
        }

        int[] badValues = {-1, -2, -3, -5, -12, -103, -100, Integer.MIN_VALUE};
        for (int badValue : badValues)
        {
            boolean exceptionThrown = false;
            try
            {
                ArgumentChecker.assertIsNonNegative(argument, badValue);
            }
            catch (IllegalArgumentException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                 assertTrue("Should have been an exception: " + badValue,
                     exceptionThrown);
            }
        }
    }

    /**
     * Test of assertIsNonNegative method, of class ArgumentChecker.
     */
    public void testAssertIsNonNegative_String_long()
    {
        String argument = "x";
        ArgumentChecker.assertIsNonNegative(argument, 0L);
        ArgumentChecker.assertIsNonNegative(argument, 1L);
        ArgumentChecker.assertIsNonNegative(argument, 2L);
        assertThrows(IllegalArgumentException.class,
            () -> ArgumentChecker.assertIsNonNegative(argument, -1L));
    }

    /**
     * Test of assertIsNonNegative method, of class ArgumentChecker.
     */
    public void testAssertIsNonNegative_String_double()
    {
        String argument = "x";
        double[] goodValues = {0.0, -0.0, 0.1, 1.0, 1.1, 2.3, 3.4, 12.13, 103, 1000,
            Math.PI, Math.E, Double.MIN_VALUE, Double.MIN_NORMAL,
            Double.POSITIVE_INFINITY};
        for (double value : goodValues)
        {
            ArgumentChecker.assertIsNonNegative(argument, value);
        }

        double[] badValues = {-0.1, -1.0, -1.1, -2.3, -3.4, -12.13, -103, -1000,
            -Math.PI, -Math.E, -Double.MIN_VALUE, -Double.MIN_NORMAL,
            Double.NEGATIVE_INFINITY, Double.NaN};
        for (double badValue : badValues)
        {
            boolean exceptionThrown = false;
            try
            {
                ArgumentChecker.assertIsNonNegative(argument, badValue);
            }
            catch (IllegalArgumentException e)
            {
                exceptionThrown = true;
            }
            finally
            {
                 assertTrue("Should have been an exception: " + badValue,
                     exceptionThrown);
            }
        }
    }

    /**
     * Test of assertIsInRangeInclusive method, of class ArgumentChecker.
     */
    public void testAssertIsInRangeInclusive()
    {
        String argument = "x";
        ArgumentChecker.assertIsInRangeInclusive(argument, 0.0, 0.0, 0.0);
        ArgumentChecker.assertIsInRangeInclusive(argument, 1.1, 1.1, 3.4);
        ArgumentChecker.assertIsInRangeInclusive(argument, 2.1, 1.1, 3.4);
        ArgumentChecker.assertIsInRangeInclusive(argument, 3.4, 1.1, 3.4);

        double[] badValues = { -0.1, 0.0, 1.0, 1.09, 3.41, 3.5, 10.0,
            Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NaN};
        for (double badValue : badValues)
        {
            assertThrows(IllegalArgumentException.class,
                () -> ArgumentChecker.assertIsInRangeInclusive(argument,
                    badValue, 1.1, 3.4));
        }
    }

    /**
     * Test of assertIsInRangeExclusive method, of class ArgumentChecker.
     */
    public void testAssertIsInRangeExclusive()
    {
        String argument = "x";
        ArgumentChecker.assertIsInRangeExclusive(argument, 1.2, 1.1, 3.4);
        ArgumentChecker.assertIsInRangeExclusive(argument, 2.1, 1.1, 3.4);
        ArgumentChecker.assertIsInRangeExclusive(argument, 3.1, 1.1, 3.4);

        double[] badValues = { -0.1, 0.0, 1.0, 1.1, 3.4, 3.5, 10.0,
            Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NaN};
        for (double badValue : badValues)
            {
            assertThrows(IllegalArgumentException.class,
                () -> ArgumentChecker.assertIsInRangeExclusive(argument,
                    badValue, 1.1, 3.4));
        }
    }

    /**
     * Test of assertIsInRangeExclusive method, of class ArgumentChecker, for
     * vectors.
     */
    public void testAssertIsInRangeExclusiveVector()
    {
        ArgumentChecker.assertIsInRangeExclusive("x",
            new Vector3(1.2, 2.1, 3.3), 1.1, 3.4);
        ArgumentChecker.assertIsInRangeExclusive("x",
            SparseVectorFactoryMTJ.INSTANCE.createVector(0), 1.1, 3.4);
        ArgumentChecker.assertIsInRangeExclusive("x",
            SparseVectorFactoryMTJ.INSTANCE.createVector(3), -1.0, 1.0);

        final double[] badValues = {0.0, 1.1, 3.4, 10.0,
            Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NaN};
        for (final double badValue : badValues)
        {
            for (int i = 0; i < 3; i++)
            {
                final Vector vector = new Vector3(2.0, 2.0, 2.0);
                vector.set(i, badValue);
                final IllegalArgumentException error = assertThrows(
                    IllegalArgumentException.class, () ->
                    ArgumentChecker.assertIsInRangeExclusive(
                        "x", vector, 1.1, 3.4));
                assertTrue(error.getMessage().startsWith("x element " + i));
                assertTrue(error.getMessage().contains("was " + badValue));
            }
        }

        // Elements that are not stored are zero.
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsInRangeExclusive("x",
                SparseVectorFactoryMTJ.INSTANCE.createVector(3), 0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsInRangeExclusive("x",
                (Vector) null, 0.0, 1.0));
    }

    /**
     * Test of assertIsNotEmpty method, of class ArgumentChecker.
     */
    public void testAssertIsNotEmpty()
    {
        ArgumentChecker.assertIsNotEmpty("x", Collections.singleton(1));
        ArgumentChecker.assertIsNotEmpty("x", Collections.singleton(null));
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsNotEmpty("x", Collections.emptyList()));
        assertEquals("x cannot be empty.", error.getMessage());
        error = assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsNotEmpty("x", null));
        assertEquals("x cannot be null.", error.getMessage());
    }

    /** Checks sizes independently of element types. */
    public void testAssertSameSize()
    {
        ArgumentChecker.assertSameSize("x", Collections.singleton(1),
            "y", Collections.singleton("a"));
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () -> ArgumentChecker.assertSameSize(
                "left", Collections.emptyList(), "right", Collections.singleton(1)));
        assertTrue(error.getMessage().contains("left"));
        assertTrue(error.getMessage().contains("right"));
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertSameSize("x", null, "y", Collections.emptyList()));
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertSameSize("x", Collections.emptyList(), "y", null));
    }

    /**
     * Test of assertSameSize method, of class ArgumentChecker, for sizes.
     */
    public void testAssertSameSizeInt()
    {
        ArgumentChecker.assertSameSize("x", 0, "y", 0);
        ArgumentChecker.assertSameSize("x", 3, "y", 3);
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertSameSize("x", 3, "y", 4));
        assertEquals("x and y must have the same size (3 != 4).",
            error.getMessage());
    }

    /**
     * Test of assertSizeEquals method, of class ArgumentChecker.
     */
    public void testAssertSizeEquals()
    {
        ArgumentChecker.assertSizeEquals("x", 0, 0);
        ArgumentChecker.assertSizeEquals("x", 4, 4);
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertSizeEquals("x", 3, 4));
        assertEquals("x must have size 4 (was 3).", error.getMessage());
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertSizeEquals("x", 5, 4));
    }

    /**
     * Test of assertIsAtLeast method, of class ArgumentChecker.
     */
    public void testAssertIsAtLeast()
    {
        ArgumentChecker.assertIsAtLeast("x", 2, 2);
        ArgumentChecker.assertIsAtLeast("x", Integer.MAX_VALUE, 2);
        ArgumentChecker.assertIsAtLeast("x", -3, -3);
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsAtLeast("x", 1, 2));
        assertEquals("x must be at least 2 (was 1).", error.getMessage());
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsAtLeast("x", Integer.MIN_VALUE, 2));
    }

    /**
     * Test of assertDimensionalityEquals method, of class ArgumentChecker.
     */
    public void testAssertDimensionalityEquals()
    {
        ArgumentChecker.assertDimensionalityEquals("x", new Vector3(), 3);
        ArgumentChecker.assertDimensionalityEquals("x",
            SparseVectorFactoryMTJ.INSTANCE.createVector(0), 0);
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertDimensionalityEquals("x", new Vector3(), 2));
        assertEquals("x must have dimensionality 2 (was 3).",
            error.getMessage());
        error = assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertDimensionalityEquals("x", null, 2));
        assertEquals("x cannot be null.", error.getMessage());
    }

    /**
     * Test of assertIsSquare method, of class ArgumentChecker.
     */
    public void testAssertIsSquare()
    {
        final MatrixFactory<?> factory = MatrixFactory.getDefault();
        ArgumentChecker.assertIsSquare("x", factory.createMatrix(3, 3));
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsSquare("x", factory.createMatrix(3, 5)));
        assertEquals("x must be square (was 3x5).", error.getMessage());
        error = assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsSquare("x", null));
        assertEquals("x cannot be null.", error.getMessage());
    }

    /**
     * Test of assertIsPositive method for a vector, of class ArgumentChecker.
     */
    public void testAssertIsPositiveVector()
    {
        ArgumentChecker.assertIsPositive("x",
            new Vector3(1.0, Double.MIN_VALUE, Double.POSITIVE_INFINITY));
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsPositive("x",
                new Vector3(1.0, 0.0, 3.0)));
        assertEquals("x element 1 must be positive (was 0.0).",
            error.getMessage());
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsPositive("x",
                new Vector3(1.0, 2.0, Double.NaN)));
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsPositive("x",
                SparseVectorFactoryMTJ.INSTANCE.createVector(2)));
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsPositive("x", null));
    }

    /**
     * Test of assertIsNonNegative method for a vector, of class
     * ArgumentChecker.
     */
    public void testAssertIsNonNegativeVector()
    {
        ArgumentChecker.assertIsNonNegative("x",
            new Vector3(1.0, 0.0, Double.POSITIVE_INFINITY));
        ArgumentChecker.assertIsNonNegative("x",
            SparseVectorFactoryMTJ.INSTANCE.createVector(2));
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsNonNegative("x",
                new Vector3(1.0, -2.0, 3.0)));
        assertEquals("x element 1 cannot be negative (was -2.0).",
            error.getMessage());
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsNonNegative("x",
                new Vector3(1.0, 2.0, Double.NaN)));
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsNonNegative("x", null));
    }

    /**
     * Test of assertIsInRangeInclusive method for integers, of class
     * ArgumentChecker.
     */
    public void testAssertIsInRangeInclusiveInt()
    {
        ArgumentChecker.assertIsInRangeInclusive("x", 0, 0, 3);
        ArgumentChecker.assertIsInRangeInclusive("x", 3, 0, 3);
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsInRangeInclusive("x", 4, 0, 3));
        assertEquals("x must be between 0 and 3 (was 4).",
            error.getMessage());
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsInRangeInclusive("x", -1, 0, 3));
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsInRangeInclusive("x", 0, 0, -1));
    }

    /**
     * Test of assertIsInRangeLowerExclusive method, of class ArgumentChecker.
     */
    public void testAssertIsInRangeLowerExclusive()
    {
        ArgumentChecker.assertIsInRangeLowerExclusive(
            "x", 0.1, 0.0, 1.0);
        ArgumentChecker.assertIsInRangeLowerExclusive(
            "x", 1.0, 0.0, 1.0);
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsInRangeLowerExclusive(
                "x", 0.0, 0.0, 1.0));
        assertEquals("x must be greater than 0.0 and at most 1.0 (was 0.0).",
            error.getMessage());
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsInRangeLowerExclusive(
                "x", 1.1, 0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsInRangeLowerExclusive(
                "x", Double.NaN, 0.0, 1.0));
    }

    /**
     * Test of assertIsInRangeUpperExclusive method, of class ArgumentChecker.
     */
    public void testAssertIsInRangeUpperExclusive()
    {
        ArgumentChecker.assertIsInRangeUpperExclusive(
            "x", 0.0, 0.0, 1.0);
        ArgumentChecker.assertIsInRangeUpperExclusive(
            "x", 0.9, 0.0, 1.0);
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsInRangeUpperExclusive(
                "x", 1.0, 0.0, 1.0));
        assertEquals("x must be at least 0.0 and less than 1.0 (was 1.0).",
            error.getMessage());
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsInRangeUpperExclusive(
                "x", -0.1, 0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsInRangeUpperExclusive(
                "x", Double.NaN, 0.0, 1.0));
    }

    /**
     * Test of assertSizeAtLeast method, of class ArgumentChecker.
     */
    public void testAssertSizeAtLeast()
    {
        ArgumentChecker.assertSizeAtLeast("x", 2, 2);
        ArgumentChecker.assertSizeAtLeast("x", 3, 2);
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertSizeAtLeast("x", 1, 2));
        assertEquals("x must have size at least 2 (was 1).",
            error.getMessage());
    }

    /**
     * Test of assertIsAtLeast method for doubles, of class ArgumentChecker.
     */
    public void testAssertIsAtLeastDouble()
    {
        ArgumentChecker.assertIsAtLeast("x", 1.5, 1.5);
        ArgumentChecker.assertIsAtLeast("x", Double.POSITIVE_INFINITY, 1.5);
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsAtLeast("x", 1.4, 1.5));
        assertEquals("x must be at least 1.5 (was 1.4).",
            error.getMessage());
        assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsAtLeast("x", Double.NaN, 1.5));
    }

    /**
     * Test of assertIsAllFinite method for a vector, of class ArgumentChecker.
     */
    public void testAssertIsAllFiniteVector()
    {
        ArgumentChecker.assertIsAllFinite("x",
            new Vector3(-Double.MAX_VALUE, 0.0, Double.MAX_VALUE));
        final Vector sparse = SparseVectorFactoryMTJ.INSTANCE.createVector(9);
        ArgumentChecker.assertIsAllFinite("x", sparse);

        // The index is the one in the vector, not among the stored entries.
        sparse.set(2, 1.0);
        sparse.set(7, Double.NaN);
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsAllFinite("x", sparse));
        assertEquals("x element 7 must be finite (was NaN).",
            error.getMessage());
        error = assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsAllFinite("x",
                new Vector3(1.0, Double.NEGATIVE_INFINITY, Double.NaN)));
        assertEquals("x element 1 must be finite (was -Infinity).",
            error.getMessage());
        error = assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsAllFinite("x", (Vector) null));
        assertEquals("x cannot be null.", error.getMessage());
    }

    /**
     * Test of assertIsAllFinite method for a matrix, of class ArgumentChecker.
     */
    public void testAssertIsAllFiniteMatrix()
    {
        for (final MatrixFactory<?> factory : Arrays.asList(
            MatrixFactory.getDenseDefault(), MatrixFactory.getSparseDefault()))
        {
            final Matrix matrix = factory.createMatrix(3, 5);
            matrix.set(0, 1, 2.0);
            ArgumentChecker.assertIsAllFinite("x", matrix);

            matrix.set(1, 4, Double.POSITIVE_INFINITY);
            final IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () ->
                ArgumentChecker.assertIsAllFinite("x", matrix));
            assertEquals("x element (1, 4) must be finite (was Infinity).",
                error.getMessage());
        }
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertIsAllFinite("x", (Matrix) null));
        assertEquals("x cannot be null.", error.getMessage());
    }

    /**
     * Test of assertHasNoNaN method for a vector, of class ArgumentChecker.
     */
    public void testAssertHasNoNaNVector()
    {
        ArgumentChecker.assertHasNoNaN("x", new Vector3(
            Double.NEGATIVE_INFINITY, 0.0, Double.POSITIVE_INFINITY));
        final Vector sparse = SparseVectorFactoryMTJ.INSTANCE.createVector(9);
        ArgumentChecker.assertHasNoNaN("x", sparse);

        // The index is the one in the vector, not among the stored entries.
        sparse.set(2, Double.POSITIVE_INFINITY);
        sparse.set(7, Double.NaN);
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertHasNoNaN("x", sparse));
        assertEquals("x element 7 cannot be NaN.", error.getMessage());
        error = assertThrows(IllegalArgumentException.class, () ->
            ArgumentChecker.assertHasNoNaN("x", (Vector) null));
        assertEquals("x cannot be null.", error.getMessage());
    }

    /**
     * Test of assertHasNoNaN method for a matrix, of class ArgumentChecker.
     */
    public void testAssertHasNoNaNMatrix()
    {
        for (final MatrixFactory<?> factory : Arrays.asList(
            MatrixFactory.getDenseDefault(), MatrixFactory.getSparseDefault()))
        {
            final Matrix matrix = factory.createMatrix(3, 5);
            matrix.set(0, 1, Double.NEGATIVE_INFINITY);
            ArgumentChecker.assertHasNoNaN("x", matrix);

            matrix.set(1, 4, Double.NaN);
            final IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () ->
                ArgumentChecker.assertHasNoNaN("x", matrix));
            assertEquals("x element (1, 4) cannot be NaN.",
                error.getMessage());
        }
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            ArgumentChecker.assertHasNoNaN("x", (Matrix) null));
        assertEquals("x cannot be null.", error.getMessage());
    }
}
