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

import gov.sandia.cognition.math.matrix.custom.CustomDenseVectorFactory;
import gov.sandia.cognition.math.matrix.custom.CustomSparseVectorFactory;
import gov.sandia.cognition.math.matrix.mtj.DenseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.SparseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.math.matrix.mtj.Vector3;
import gov.sandia.cognition.testutil.AssertUtil;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.Random;
import junit.framework.TestCase;
import static org.junit.Assert.assertThrows;

/**
 * Unit tests for class VectorUtil.
 *
 * @author  Justin Basilico
 * @since   3.0
 */
public class VectorUtilTest
    extends TestCase
{

    /** The random number generator for the tests. */
    protected Random random = new Random(3334);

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
     * Test of softmax method, of class VectorUtil.
     */
    public void testSoftmax()
    {
        VectorFactory<?> vf = VectorFactory.getDenseDefault();
        assertEquals(vf.copyValues(0.5, 0.5),
            VectorUtil.softmax(vf.copyValues(0.0, 0.0)));
        assertEquals(vf.copyValues(1.0, 0.0, 0.0),
            VectorUtil.softmax(vf.copyValues(10000.0, 0.0, 1.0)));
        assertEquals(vf.copyValues(0.0, 1.0, 0.0),
            VectorUtil.softmax(vf.copyValues(-10000.0, 1.0, -1000000.0)));

        double x = random.nextGaussian();
        double y0 = 1.0 / (1.0 + Math.exp(-x));
        double y1 = 1.0 - y0;
        AssertUtil.assertEquals(
            vf.copyValues(y0, y1),
            VectorUtil.softmax(vf.copyValues(x, 0)), 1e-10);

        Vector input = vf.createUniformRandom(10, random);
        Vector inputCopy = input.clone();
        Vector result = VectorUtil.softmax(input);
        assertNotSame(input, result);
        assertEquals(inputCopy, input);
        assertEquals(1.0, result.norm1(), 1e-10);
        assertEquals(1.0, result.sum(), 1e-10);

        // Matches the definition, e^x_i / sum_j e^x_j.
        Vector expected = input.clone();
        double sum = 0.0;
        for (int i = 0; i < expected.getDimensionality(); i++)
        {
            final double value = Math.exp(expected.get(i));
            expected.set(i, value);
            sum += value;
        }
        expected.scaleEquals(1.0 / sum);
        AssertUtil.assertEquals(expected, result, 1e-10);

        // Adding a constant to every element does not change the output.
        Vector shifted = input.clone();
        shifted.transformEquals((
            final double value) ->
        {
            return value + 1000.0;
        });
        AssertUtil.assertEquals(result, VectorUtil.softmax(shifted), 1e-10);

        // Single input is always 1.
        assertEquals(vf.copyValues(1.0),
            VectorUtil.softmax(vf.copyValues(12.34)));

        // Empty does nothing.
        assertEquals(vf.copyValues(),
            VectorUtil.softmax(vf.copyValues()));

        // Negative infinity gives zero.
        assertEquals(vf.copyValues(0.0, 1.0, 0.0), VectorUtil.softmax(
            vf.copyValues(Double.NEGATIVE_INFINITY, 2.0,
                Double.NEGATIVE_INFINITY)));

        // NaN, positive infinity or all negative infinity gives NaN.
        Vector nan = vf.copyValues(Double.NaN, Double.NaN);
        assertEquals(nan,
            VectorUtil.softmax(vf.copyValues(Double.NaN, 1.0)));
        assertEquals(nan,
            VectorUtil.softmax(vf.copyValues(1.0, Double.NaN)));
        assertEquals(nan, VectorUtil.softmax(
            vf.copyValues(Double.POSITIVE_INFINITY, 1.0)));
        assertEquals(nan, VectorUtil.softmax(
            vf.copyValues(Double.NEGATIVE_INFINITY,
                Double.NEGATIVE_INFINITY)));

        // A dense input keeps its type.
        Vector customDense = CustomDenseVectorFactory.INSTANCE.copyValues(
            1.0, 2.0, 3.0);
        result = VectorUtil.softmax(customDense);
        assertSame(customDense.getClass(), result.getClass());
        AssertUtil.assertEquals(
            VectorUtil.softmax(vf.copyValues(1.0, 2.0, 3.0)), result, 1e-10);
    }

    /**
     * Test of softmax method on sparse vectors, of class VectorUtil.
     */
    public void testSoftmaxSparse()
    {
        VectorFactory<?> dense = VectorFactory.getDenseDefault();
        Vector expected = VectorUtil.softmax(
            dense.copyValues(0.0, -1.0, 0.0, 2.0, 0.0));
        for (VectorFactory<?> vf : new VectorFactory<?>[] {
            VectorFactory.getSparseDefault(),
            CustomSparseVectorFactory.INSTANCE})
        {
            // The unstored zeros count as elements.
            Vector input = vf.createVector(5);
            input.set(1, -1.0);
            input.set(3, 2.0);
            Vector inputCopy = input.clone();
            Vector result = VectorUtil.softmax(input);
            assertFalse(result.isSparse());
            AssertUtil.assertEquals(expected, result, 1e-10);
            assertEquals(inputCopy, input);
            assertEquals(2, input.getEntryCount());

            // An all-zero sparse vector is uniform.
            result = VectorUtil.softmax(vf.createVector(4));
            assertFalse(result.isSparse());
            assertEquals(dense.copyValues(0.25, 0.25, 0.25, 0.25), result);

            // Negative values with unstored zeros.
            input = vf.createVector(3);
            input.set(0, -3.0);
            AssertUtil.assertEquals(
                VectorUtil.softmax(dense.copyValues(-3.0, 0.0, 0.0)),
                VectorUtil.softmax(input), 1e-10);
        }
    }

    /**
     * Test of softmaxEquals method, of class VectorUtil.
     */
    public void testSoftmaxEquals()
    {
        VectorFactory<?> vf = VectorFactory.getDenseDefault();

        Vector input = vf.createUniformRandom(10, random);
        Vector v = input.clone();
        VectorUtil.softmaxEquals(v);
        assertEquals(VectorUtil.softmax(input), v);

        // Empty does nothing.
        v = vf.copyValues();
        VectorUtil.softmaxEquals(v);
        assertEquals(0, v.getDimensionality());

        // A sparse vector stores every element.
        for (VectorFactory<?> sparse : new VectorFactory<?>[] {
            VectorFactory.getSparseDefault(),
            CustomSparseVectorFactory.INSTANCE})
        {
            v = sparse.createVector(5);
            v.set(1, -1.0);
            v.set(3, 2.0);
            VectorUtil.softmaxEquals(v);
            assertTrue(v.isSparse());
            assertEquals(5, v.getEntryCount());
            AssertUtil.assertEquals(VectorUtil.softmax(
                vf.copyValues(0.0, -1.0, 0.0, 2.0, 0.0)), v, 1e-10);
        }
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
        AssertUtil.assertEquals(expected, result, epsilon);

        alpha = 0.1;
        expected = new Vector3(3.0, 1.1, -0.4);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        AssertUtil.assertEquals(expected, result, epsilon);

        alpha = 0.2;
        expected = new Vector3(3.0, 1.2, -0.8);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        AssertUtil.assertEquals(expected, result, epsilon);

        alpha = 0.5;
        expected = new Vector3(3.0, 1.5, -2.0);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        AssertUtil.assertEquals(expected, result, epsilon);

        alpha = 0.8;
        expected = new Vector3(3.0, 1.8, -3.2);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        AssertUtil.assertEquals(expected, result, epsilon);

        alpha = 0.9;
        expected = new Vector3(3.0, 1.9, -3.6);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        AssertUtil.assertEquals(expected, result, epsilon);

        alpha = 1.0;
        expected = new Vector3(3.0, 2.0, -4.0);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        AssertUtil.assertEquals(expected, result, epsilon);


        // Boundry cases.
        alpha = -0.1;
        expected = new Vector3(3.0, 1.0, 0.0);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        AssertUtil.assertEquals(expected, result, epsilon);

        alpha = 1.1;
        expected = new Vector3(3.0, 2.0, -4.0);
        result = VectorUtil.interpolateLinear(first, second, alpha);
        AssertUtil.assertEquals(expected, result, epsilon);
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
        assertThrows(IllegalArgumentException.class,
            () -> VectorUtil.nextNonZeroOrNull(null));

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

    /**
     * Test of assertDimensionalitiesAllEqual method, of class VectorUtil.
     */
    public void testAssertDimensionalitiesAllEqual()
    {
        VectorUtil.assertDimensionalitiesAllEqual(null, 2);
        VectorUtil.assertDimensionalitiesAllEqual(
            Arrays.<Vector>asList(new Vector2(), null, new Vector2()), 2);
        assertThrows(DimensionalityMismatchException.class,
            () -> VectorUtil.assertDimensionalitiesAllEqual(
                Arrays.<Vector>asList(new Vector2(), new Vector3()), 2));
    }

    /**
     * Test of assertIsAllFinite method, of class VectorUtil.
     */
    public void testAssertIsAllFinite()
    {
        VectorUtil.assertIsAllFinite(Collections.<Vector>emptyList());
        VectorUtil.assertIsAllFinite(Arrays.asList(
            new Vector2(Double.MAX_VALUE, 0.0), new Vector3(1.0, 2.0, 3.0)));

        // The null is ignored, but counts as an example.
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class,
            () -> VectorUtil.assertIsAllFinite(Arrays.asList(
                new Vector2(1.0, 2.0), null,
                new Vector2(3.0, Double.NEGATIVE_INFINITY))));
        assertEquals("data example 2 element 1 must be finite (was -Infinity).",
            error.getMessage());
        error = assertThrows(IllegalArgumentException.class,
            () -> VectorUtil.assertIsAllFinite(null));
        assertEquals("data cannot be null.", error.getMessage());
    }

    /**
     * Test of assertHasNoNaN method, of class VectorUtil.
     */
    public void testAssertHasNoNaN()
    {
        VectorUtil.assertHasNoNaN(Collections.<Vector>emptyList());
        VectorUtil.assertHasNoNaN(Arrays.asList(
            new Vector2(Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)));

        // The null is ignored, but counts as an example.
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class,
            () -> VectorUtil.assertHasNoNaN(Arrays.asList(
                new Vector2(1.0, 2.0), null, new Vector2(3.0, Double.NaN))));
        assertEquals("data example 2 element 1 cannot be NaN.",
            error.getMessage());
        error = assertThrows(IllegalArgumentException.class,
            () -> VectorUtil.assertHasNoNaN(null));
        assertEquals("data cannot be null.", error.getMessage());
    }

}
