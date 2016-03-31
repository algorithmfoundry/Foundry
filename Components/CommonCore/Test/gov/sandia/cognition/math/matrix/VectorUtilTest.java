/*
 * File:                VectorUtilTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright March 16, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 * See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.math.matrix;

import gov.sandia.cognition.math.matrix.mtj.DenseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.SparseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.math.matrix.mtj.Vector3;
import java.util.Iterator;
import junit.framework.TestCase;

/**
 * Unit tests for class VectorUtil.
 *
 * @author  Justin Basilico
 * @since   3.0
 */
public class VectorUtilTest
    extends TestCase
{
    /**
     * Creates a new test.
     *
     * @param   testName The test name.
     */
    public VectorUtilTest(
        String testName)
    {
        super(testName);
    }

    public void testConstructor()
    {
        System.out.println( "Constructor" );
        VectorUtil vu = new VectorUtil();
        assertNotNull( vu );
    }

    /**
     * Test of safeGetDimensionality method, of class VectorUtil.
     */
    public void testSafeGetDimensionality_Vectorizable()
    {
        Vectorizable vector = null;
        int dimensionality = -1;
        assertEquals(dimensionality, VectorUtil.safeGetDimensionality(vector));

        vector = new Vector2();
        dimensionality = 2;
        assertEquals(dimensionality, VectorUtil.safeGetDimensionality(vector));

        vector = new Vector3();
        dimensionality = 3;
        assertEquals(dimensionality, VectorUtil.safeGetDimensionality(vector));
    }

    /**
     * Test of safeGetDimensionality method, of class VectorUtil.
     */
    public void testSafeGetDimensionality_Vector()
    {
        Vector vector = null;
        int dimensionality = -1;
        assertEquals(dimensionality, VectorUtil.safeGetDimensionality(vector));
        
        vector = new Vector2();
        dimensionality = 2;
        assertEquals(dimensionality, VectorUtil.safeGetDimensionality(vector));

        vector = new Vector3();
        dimensionality = 3;
        assertEquals(dimensionality, VectorUtil.safeGetDimensionality(vector));
    }

    /**
     * Test of divideBySum method, of class VectorUtil.
     */
    public void testDivideBySum()
    {
        Vector input = new Vector2();
        Vector inputCopy = input.clone();
        Vector result = VectorUtil.divideBySum(input);
        assertEquals(input, result);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);

        input = new Vector2(1.0, 0.0);
        inputCopy = input.clone();
        result = VectorUtil.divideBySum(input);
        assertEquals(input, result);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);

        input = new Vector3(1.0, 3.0, 0.0);
        inputCopy = input.clone();
        result = VectorUtil.divideBySum(input);
        assertEquals(new Vector3(0.25, 0.75, 0.0), result);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);

        // Negative values divide by the sum, not the 1-norm.
        input = new Vector3(-1.0, 3.0, 0.0);
        inputCopy = input.clone();
        result = VectorUtil.divideBySum(input);
        assertEquals(new Vector3(-0.5, 1.5, 0.0), result);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);

        // Values that cancel to a zero sum are not modified.
        input = new Vector2(1.0, -1.0);
        inputCopy = input.clone();
        result = VectorUtil.divideBySum(input);
        assertEquals(input, result);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);

        // Sparse vectors stay sparse.
        input = SparseVectorFactoryMTJ.INSTANCE.createVector(10);
        input.setElement(2, 1.0);
        input.setElement(7, 3.0);
        inputCopy = input.clone();
        result = VectorUtil.divideBySum(input);
        assertEquals(2, result.getEntryCount());
        assertEquals(0.25, result.get(2), 0.0);
        assertEquals(0.75, result.get(7), 0.0);
        assertEquals(inputCopy, input);
    }

    /**
     * Test of divideBySumEquals method, of class VectorUtil.
     */
    public void testDivideBySumEquals()
    {
        Vector input = new Vector2();
        Vector expected = input.clone();
        VectorUtil.divideBySumEquals(input);
        assertEquals(expected, input);

        input = new Vector2(1.0, 0.0);
        expected = input.clone();
        VectorUtil.divideBySumEquals(input);
        assertEquals(expected, input);

        input = new Vector3(1.0, 3.0, 0.0);
        expected = new Vector3(0.25, 0.75, 0.0);
        VectorUtil.divideBySumEquals(input);
        assertEquals(expected, input);

        // Negative values divide by the sum, not the 1-norm.
        input = new Vector3(-1.0, 3.0, 0.0);
        expected = new Vector3(-0.5, 1.5, 0.0);
        VectorUtil.divideBySumEquals(input);
        assertEquals(expected, input);

        // Values that cancel to a zero sum are not modified.
        input = new Vector2(1.0, -1.0);
        expected = input.clone();
        VectorUtil.divideBySumEquals(input);
        assertEquals(expected, input);

        // Sparse vectors stay sparse.
        input = SparseVectorFactoryMTJ.INSTANCE.createVector(10);
        input.setElement(2, 1.0);
        input.setElement(7, 3.0);
        VectorUtil.divideBySumEquals(input);
        assertEquals(2, input.getEntryCount());
        assertEquals(0.25, input.get(2), 0.0);
        assertEquals(0.75, input.get(7), 0.0);
    }

    /**
     * Test of divideByNorm1 method, of class VectorUtil.
     */
    public void testDivideByNorm1()
    {
        Vector input = new Vector2();
        Vector inputCopy = input.clone();
        Vector result = VectorUtil.divideByNorm1(input);
        assertEquals(input, result);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);

        input = new Vector2(1.0, 0.0);
        inputCopy = input.clone();
        result = VectorUtil.divideByNorm1(input);
        assertEquals(input, result);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);

        input = new Vector3(1.0, -3.0, 0.0);
        inputCopy = input.clone();
        result = VectorUtil.divideByNorm1(input);
        assertEquals(new Vector3(0.25, -0.75, 0.0), result);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);
    }
    
    /**
     * Test of divideByNorm1Equals method, of class VectorUtil.
     */
    public void testDivideByNorm1Equals()
    {
        Vector input = new Vector2();
        Vector expected = input.clone();
        VectorUtil.divideByNorm1Equals(input);
        assertEquals(expected, input);

        input = new Vector2(1.0, 0.0);
        expected = input.clone();
        VectorUtil.divideByNorm1Equals(input);
        assertEquals(expected, input);

        input = new Vector3(-1.0, 3.0, 0.0);
        expected = new Vector3(-0.25, 0.75, 0.0);
        VectorUtil.divideByNorm1Equals(input);
        assertEquals(expected, input);
    }
    
    /**
     * Test of divideByNorm1 method, of class VectorUtil.
     */
    public void testDivideByNorm2()
    {
        Vector input = new Vector2();
        Vector inputCopy = input.clone();
        Vector result = VectorUtil.divideByNorm2(input);
        assertEquals(input, result);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);

        input = new Vector2(1.0, 0.0);
        inputCopy = input.clone();
        result = VectorUtil.divideByNorm2(input);
        assertEquals(input, result);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);

        input = new Vector3(-1.0, 3.0, 0.0);
        inputCopy = input.clone();
        result = VectorUtil.divideByNorm2(input);
        assertEquals(new Vector3(-1 / Math.sqrt(10), 3 / Math.sqrt(10), 0.0), result);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);
    }
    
    /**
     * Test of divideByNorm2Equals method, of class VectorUtil.
     */
    public void testDivideByNorm2Equals()
    {
        Vector input = new Vector2();
        Vector expected = input.clone();
        VectorUtil.divideByNorm2Equals(input);
        assertEquals(expected, input);

        input = new Vector2(1.0, 0.0);
        expected = input.clone();
        VectorUtil.divideByNorm2Equals(input);
        assertEquals(expected, input);

        input = new Vector3(-1.0, 3.0, 0.0);
        expected = new Vector3(-1 / Math.sqrt(10), 3 / Math.sqrt(10), 0.0);
        VectorUtil.divideByNorm2Equals(input);
        assertEquals(expected, input);
    }

    /**
     * Test of interpolateLinear method, of class VectorUtil.
     */
    public void testInterpolateLinear()
    {

        double epsilon = 1e-10;
        Vector first = new Vector3(3.0, 1.0, 0.0);
        Vector second = new Vector3(3.0, 2.0, -4.0);

        double alpha;
        Vector expected;
        Vector result;

        alpha = 0.0;
        expected = first.clone();
        result = VectorUtil.interpolateLinear(first, second, alpha);
        assertTrue(expected.equals(result, epsilon));

        alpha = 0.1;
        expected = new Vector3(3.0, 1.1, -0.4);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        assertTrue(expected.equals(result, epsilon));

        alpha = 0.2;
        expected = new Vector3(3.0, 1.2, -0.8);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        assertTrue(expected.equals(result, epsilon));

        alpha = 0.5;
        expected = new Vector3(3.0, 1.5, -2.0);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        assertTrue(expected.equals(result, epsilon));

        alpha = 0.8;
        expected = new Vector3(3.0, 1.8, -3.2);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        assertTrue(expected.equals(result, epsilon));

        alpha = 0.9;
        expected = new Vector3(3.0, 1.9, -3.6);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        assertTrue(expected.equals(result, epsilon));

        alpha = 1.0;
        expected = new Vector3(3.0, 2.0, -4.0);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        assertTrue(expected.equals(result, epsilon));


        // Boundry cases.
        alpha = -0.1;
        expected = new Vector3(3.0, 1.0, 0.0);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        assertTrue(expected.equals(result, epsilon));

        alpha = 1.1;
        expected = new Vector3(3.0, 2.0, -4.0);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        assertTrue(expected.equals(result, epsilon));
    }

    /**
     * Asserts that nextNonZeroOrNull returns an entry matching the expected
     * index and value using exact equality (handling NaN safely).
     *
     * @param   iterator
     *      The iterator to advance.
     * @param   expectedIndex
     *      The expected entry index.
     * @param   expectedValue
     *      The expected entry value.
     */
    private static void assertNextNonZero(
        final Iterator<VectorEntry> iterator,
        final int expectedIndex,
        final double expectedValue)
    {
        final VectorEntry result = VectorUtil.nextNonZeroOrNull(iterator);
        assertNotNull(result);
        assertEquals(expectedIndex, result.getIndex());
        assertEquals(expectedValue, result.getValue(), 0.0);
    }

    /**
     * Test of nextNonZeroOrNull method, of class VectorUtil.
     */
    public void testNextNonZeroOrNull()
    {
        // Null iterator throws IllegalArgumentException.
        try
        {
            VectorUtil.nextNonZeroOrNull(null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException expected)
        {
            // Expected.
        }

        // All zeros returns null.
        assertNull(VectorUtil.nextNonZeroOrNull(new Vector3().iterator()));

        // Empty (0-dimensional) vector returns null.
        final VectorFactory<?> dense = DenseVectorFactoryMTJ.INSTANCE;
        assertNull(VectorUtil.nextNonZeroOrNull(
            dense.createVector(0).iterator()));

        // All non-zeros returns each entry in order, then null.
        Iterator<VectorEntry> iter = new Vector3(5.0, 4.0, 3.0).iterator();
        assertNextNonZero(iter, 0, 5.0);
        assertNextNonZero(iter, 1, 4.0);
        assertNextNonZero(iter, 2, 3.0);
        assertNull(VectorUtil.nextNonZeroOrNull(iter));

        // Leading zeros, interior zeros, -0.0, negative, Infinity, and NaN.
        final Vector mixed = dense.copyValues(
            0.0, -0.0, -2.5, 0.0, Double.NaN,
            Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 0.0, 7.0, 0.0);
        iter = mixed.iterator();
        assertNextNonZero(iter, 2, -2.5);
        assertNextNonZero(iter, 4, Double.NaN);
        assertNextNonZero(iter, 5, Double.POSITIVE_INFINITY);
        assertNextNonZero(iter, 6, Double.NEGATIVE_INFINITY);
        assertNextNonZero(iter, 8, 7.0);
        assertNull(VectorUtil.nextNonZeroOrNull(iter));

        // Sparse MTJ vector with non-zeros and trailing emptiness.
        final Vector sparse = SparseVectorFactoryMTJ.INSTANCE.createVector(10);
        assertNull(VectorUtil.nextNonZeroOrNull(sparse.iterator()));
        sparse.set(3, -1.5);
        sparse.set(8, 4.0);
        iter = sparse.iterator();
        assertNextNonZero(iter, 3, -1.5);
        assertNextNonZero(iter, 8, 4.0);
        assertNull(VectorUtil.nextNonZeroOrNull(iter));
    }
}
