/*
 * File:                SparseVectorTest.java
 * Authors:             Kevin Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright March 23, 2006, Sandia Corporation.  Under the terms of Contract 
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by 
 * or on behalf of the U.S. Government. Export of this program may require a 
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.math.matrix.mtj;

import gov.sandia.cognition.collection.ArrayUtil;
import gov.sandia.cognition.math.matrix.DimensionalityMismatchException;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorTestHarness;
import gov.sandia.cognition.math.matrix.custom.CustomDenseVectorFactory;
import gov.sandia.cognition.math.matrix.custom.CustomSparseVectorFactory;
import java.util.Arrays;
import java.util.Random;
import static org.junit.Assert.assertThrows;

/**
 * JUnit tests for class SparseVector
 * @author Kevin R. Dixon
 */
public class SparseVectorTest extends VectorTestHarness
{

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Constructor
     * @param testName Name
     */
    public SparseVectorTest(
        String testName)
    {
        super(testName);
    }

    protected SparseVector createCopy(
        Vector vector)
    {
        return new SparseVector( vector );
    }

    protected SparseVector createVector(
        int numDim)
    {
        return new SparseVector( numDim );
    }

    @Override
    protected Vector createRandom()
    {
        Vector v = super.createRandom();
        if( v.getDimensionality() > 1 )
        {
            int index = RANDOM.nextInt(v.getDimensionality());
            v.setElement(index, 0.0);
            ((SparseVector) v).compact();
        }
        return v;
    }
    
    /**
     * Test of getNumNonZeroElements method, of class gov.sandia.isrc.math.matrix.mtj.SparseVector.
     */
    @SuppressWarnings("deprecation")
    public void testGetNumNonZeroElements()
    {
        System.out.println("getNumNonZeroElements");

        int index1 = 2;
        int index2 = 1;
        int index3 = 3;
        
        SparseVector instance = new SparseVector( 4 );
        
        assertEquals( 0, instance.getNumElementsUsed() );
        
        instance.setElement( index1, 2.718 );
        assertEquals( 1, instance.getNumElementsUsed() );
        
        instance.setElement( index2, -3.14 );
        assertEquals( 2, instance.getNumElementsUsed() );
        
        instance.setElement( index2, 0.0 );
        assertEquals( 2, instance.getNumElementsUsed() );
        
        instance.setElement( index2, 1.0 );
        assertEquals( 2, instance.getNumElementsUsed() );
        
        instance.setElement( index2, 0.0 );
        instance.setElement( index1, 0.0 );
        assertEquals( 2, instance.getNumElementsUsed() );
        
        instance.setElement( index3, 1.0 );
        assertEquals( 3, instance.getNumElementsUsed() );
        
    }

    /**
     *  Test of compact
     */
    public void testCompact()
    {
        System.out.println( "compact" );
        
        SparseVector v1 = (SparseVector) this.createRandom();
        
        v1.setElement( 0, 0.0 );
        v1.compact();
        
    }

    /**
     * Test of isSparse method.
     */
    public void testIsSparse()
    {
        // We expect isSparse to be consistent for a data structure.
        Vector v1 = this.createRandom();
        assertTrue(v1.isSparse());
        assertTrue(v1.isSparse());
        assertTrue(this.createRandom().isSparse());
        assertTrue(this.createVector(v1.getDimensionality()).isSparse());
    }
    
    /**
     * Unused capacity must not introduce a zero into a fully stored vector.
     */
    public void testExtremaWithSpareCapacity()
    {
        final SparseVector vector = new SparseVector(2, 5);
        vector.setElement(0, 1.0);
        vector.setElement(1, 2.0);
        assertEquals(1.0, vector.getMinValue(), 0.0);
        vector.scaleEquals(-1.0);
        assertEquals(-1.0, vector.getMaxValue(), 0.0);

        final SparseVector empty = new SparseVector(0, 5);
        assertEquals(Double.POSITIVE_INFINITY, empty.getMinValue(), 0.0);
        assertEquals(Double.NEGATIVE_INFINITY, empty.getMaxValue(), 0.0);
    }

    /**
     * Even nonzero data outside the used prefix must be ignored.
     */
    public void testReductionsIgnoreUnusedData()
    {
        final SparseVector vector = new SparseVector(4, 5);
        vector.setElement(0, 3.0);
        vector.setElement(2, 1.0);
        vector.setElement(2, 0.0);
        final double[] data = vector.getInternalVector().getRawData();
        data[2] = Double.NaN;
        data[3] = Double.NEGATIVE_INFINITY;
        data[4] = Double.POSITIVE_INFINITY;

        assertEquals(3.0, vector.sum(), 0.0);
        assertEquals(1, vector.countNonZeros());
        assertEquals(0.0, vector.getMinValue(), 0.0);
        assertEquals(3.0, vector.getMaxValue(), 0.0);
        assertEquals(2, vector.getEntryCount());
        assertSame(data, vector.getInternalVector().getRawData());
    }

    @Override
    public void testGetMinValue()
    {
        super.testGetMinValue();
        
        SparseVector v = new SparseVector(10);
        assertEquals(0.0, v.getMinValue(), 0.0);
        
        v.set(1, 10.0);
        assertEquals(0.0, v.getMinValue(), 0.0);
    }
    
    @Override
    public void testGetMaxValue()
    {
        super.testGetMaxValue();
        
        SparseVector v = new SparseVector(10);
        assertEquals(0.0, v.getMaxValue(), 0.0);
        
        v.set(1, -10);
        assertEquals(0.0, v.getMaxValue(), 0.0);
    }

    /**
     * Tests that the dot product follows the stored-entries rule in both
     * orders, for every mix of dense and sparse vectors: a NaN that meets an
     * element a sparse vector does not store gives no term, but one that
     * meets a stored zero, or a dense vector's zero, gives NaN.
     */
    public void testDotProductStoredEntries()
    {
        // x is [2, NaN, 0], which a sparse vector stores at indices 0 and 1.
        final SparseVector sparseX = new SparseVector(3);
        sparseX.setElement(0, 2.0);
        sparseX.setElement(1, Double.NaN);
        final DenseVector denseX = new DenseVector(sparseX);

        // y is [3, 0, 0], which a sparse vector stores at index 0 only,
        // unless it also stores the zero at index 1.
        final SparseVector sparseY = new SparseVector(3);
        sparseY.setElement(0, 3.0);
        final SparseVector sparseYStoredZero = new SparseVector(sparseY);
        sparseYStoredZero.getInternalVector().set(1, 0.0);
        final DenseVector denseY = new DenseVector(sparseY);

        // The NaN meets an unstored element: only 2 times 3 counts.
        assertDotProduct(6.0, sparseX, sparseY);
        assertDotProduct(6.0, denseX, sparseY);

        // The NaN meets a stored zero.
        assertDotProduct(Double.NaN, sparseX, sparseYStoredZero);
        assertDotProduct(Double.NaN, denseX, sparseYStoredZero);
        assertDotProduct(Double.NaN, sparseX, denseY);
        assertDotProduct(Double.NaN, denseX, denseY);
    }

    /**
     * Tests that equal vectors of every type have the same hash code. Stored
     * zeros, including negative zero, do not change it.
     */
    public void testHashCodeMatchesOtherVectors()
    {
        final double[][] arrays = {
            {},
            {0.0},
            {0.0, 0.0, 0.0, 0.0},
            {1.0, 0.0, -2.5, 0.0, 3.0},
            {0.0, 0.0, 0.0, 7.0},
            {Double.NaN, 0.0, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY},
            {-0.0, 1.0e-300, 0.0, -1.0e300, 0.0, 0.0, 0.0, 4.0}};
        for (final double[] array : arrays)
        {
            // Store every element, zeros and negative zero included, in a
            // sparse vector with room for more.
            final SparseVector storingZeros = new SparseVector(array.length,
                2 * array.length);
            for (int i = 0; i < array.length; i++)
            {
                storingZeros.getInternalVector().set(i, array[i]);
            }

            final int expected = new DenseVector(array).hashCode();
            assertEquals(expected, storingZeros.hashCode());
            assertEquals(expected, new SparseVector(storingZeros).hashCode());
            assertEquals(expected,
                CustomDenseVectorFactory.INSTANCE.copyArray(array).hashCode());
            assertEquals(expected,
                CustomSparseVectorFactory.INSTANCE.copyArray(array).hashCode());
            storingZeros.compact();
            assertEquals(expected, storingZeros.hashCode());

            // A compressed custom vector keeps an element that is set to zero.
            final gov.sandia.cognition.math.matrix.custom.SparseVector custom =
                CustomSparseVectorFactory.INSTANCE.createVector(
                    array.length);
            for (int i = 0; i < array.length; i++)
            {
                custom.set(i, 1.0);
            }
            custom.compress();
            for (int i = 0; i < array.length; i++)
            {
                custom.set(i, array[i]);
            }
            assertEquals(array.length, custom.getEntryCount());
            assertEquals(expected, custom.hashCode());
        }

        // Vectors that differ only in dimensionality or in where an element
        // is have different hash codes.
        assertFalse(new SparseVector(3).hashCode()
            == new SparseVector(4).hashCode());
        final SparseVector first = new SparseVector(4);
        first.setElement(1, 2.0);
        final SparseVector second = new SparseVector(4);
        second.setElement(2, 2.0);
        assertFalse(first.hashCode() == second.hashCode());
    }

    /**
     * Tests every range of subVector, including empty ones, on a vector that
     * stores zeros. The result does not store them.
     */
    public void testSubVectorRanges()
    {
        final double[] array =
            {0.0, 3.0, 0.0, 0.0, Double.NaN, -2.0, 0.0, 5.0, 0.0};
        final SparseVector vector = new SparseVector(array.length, 20);
        for (int i = 1; i < 8; i += 2)
        {
            // This stores a zero at 3.
            vector.getInternalVector().set(i, array[i]);
        }
        vector.getInternalVector().set(4, array[4]);
        for (int min = 0; min < array.length; min++)
        {
            for (int max = min - 1; max < array.length; max++)
            {
                final double[] expected =
                    Arrays.copyOfRange(array, min, max + 1);
                final SparseVector actual = vector.subVector(min, max);
                assertTrue(Arrays.equals(expected, actual.toArray()));
                assertEquals(ArrayUtil.countNonZeros(expected),
                    actual.getEntryCount());
            }
        }

        // Changing the result does not change the original.
        vector.subVector(1, 5).setElement(0, 7.0);
        assertEquals(3.0, vector.getElement(1));
    }

    /**
     * Tests that adding or subtracting a dense vector gives a dense vector,
     * and that a sparse one still gives a sparse vector.
     */
    public void testPlusAndMinusResultType()
    {
        final double[] values = {0.0, 2.0, 0.0, Double.NaN, 0.0, -1.0};
        final double[] otherValues =
            {0.0, 5.0, 3.0, 1.0, Double.NEGATIVE_INFINITY, -1.0};
        final double[] sum =
            {0.0, 7.0, 3.0, Double.NaN, Double.NEGATIVE_INFINITY, -2.0};
        final double[] difference =
            {0.0, -3.0, -3.0, Double.NaN, Double.POSITIVE_INFINITY, 0.0};
        final SparseVector vector = SparseVectorFactoryMTJ.INSTANCE.copyArray(
            values);

        final Vector[] denseOthers =
        {
            DenseVectorFactoryMTJ.INSTANCE.copyArray(otherValues),
            CustomDenseVectorFactory.INSTANCE.copyArray(otherValues)
        };
        for (final Vector other : denseOthers)
        {
            final Vector plus = vector.plus(other);
            assertFalse(plus.isSparse());
            assertEquals(new DenseVector(sum), plus, 0.0);

            final Vector minus = vector.minus(other);
            assertFalse(minus.isSparse());
            assertEquals(new DenseVector(difference), minus, 0.0);

            // Zero minus zero is not negative zero.
            assertEquals(0, Double.compare(0.0, minus.get(0)));

            // The arguments are not changed.
            assertEquals(new DenseVector(values), vector, 0.0);
            assertEquals(3, vector.getEntryCount());
            assertEquals(new DenseVector(otherValues), other, 0.0);
        }

        final Vector[] sparseOthers =
        {
            SparseVectorFactoryMTJ.INSTANCE.copyArray(otherValues),
            CustomSparseVectorFactory.INSTANCE.copyArray(otherValues)
        };
        for (final Vector other : sparseOthers)
        {
            assertTrue(vector.plus(other).isSparse());
            assertEquals(new DenseVector(sum), vector.plus(other), 0.0);
            assertTrue(vector.minus(other).isSparse());
            assertEquals(new DenseVector(difference), vector.minus(other), 0.0);
        }
    }

    /**
     * Asserts that the dot product of two vectors, taken in both orders
     * through the general Vector method, is the expected value.
     *
     * @param   expected
     *      The expected dot product, which may be NaN.
     * @param   first
     *      The first vector.
     * @param   second
     *      The second vector.
     */
    protected static void assertDotProduct(
        final double expected,
        final Vector first,
        final Vector second)
    {
        assertEquals(expected, first.dotProduct(second), 0.0);
        assertEquals(expected, second.dotProduct(first), 0.0);
    }

    /**
     * Tests adding a scaled sparse vector: in place when this one stores all
     * of the other's indices, and merging from the first one it does not.
     */
    public void testScaledPlusEqualsSparse()
    {
        // This is [1, 0, 2, 0, 0, 0], with a stored zero at index 3.
        final SparseVector vector = createStoring(6,
            new int[] {0, 2, 3}, new double[] {1.0, 2.0, 0.0});

        // In place with only nonzero sums, the stored zero can stay.
        SparseVector result = (SparseVector) vector.clone();
        result.scaledPlusEquals(2.0, createStoring(6,
            new int[] {0, 2}, new double[] {1.0, 3.0}));
        assertEquals(
            new DenseVector(3.0, 0.0, 8.0, 0.0, 0.0, 0.0), result, 0.0);
        assertEquals(3, result.getEntryCount());

        // In place with a sum that cancels.
        result = (SparseVector) vector.clone();
        result.minusEquals(createStoring(6,
            new int[] {2}, new double[] {2.0}));
        assertStoresOnlyNonZeros(result, 1.0, 0.0, 0.0, 0.0, 0.0, 0.0);

        // In place up to index 2, which cancels, then merged. The zero the
        // other vector stores at index 4 is not stored.
        final SparseVector other = createStoring(6, new int[] {0, 2, 4, 5},
            new double[] {4.0, -2.0, 0.0, Double.NaN});
        result = (SparseVector) vector.clone();
        result.plusEquals(other);
        assertStoresOnlyNonZeros(result, 5.0, 0.0, 0.0, 0.0, 0.0, Double.NaN);

        // Merged from the start, with indices before, between and shared.
        result = createStoring(6,
            new int[] {1, 2, 5}, new double[] {5.0, 1.0, 7.0});
        result.scaledPlusEquals(-0.5, vector);
        assertStoresOnlyNonZeros(result, -0.5, 5.0, 0.0, 0.0, 0.0, 7.0);

        // Adding a vector to itself, and taking it from itself.
        result = (SparseVector) vector.clone();
        result.plusEquals(result);
        assertStoresOnlyNonZeros(result, 2.0, 0.0, 4.0, 0.0, 0.0, 0.0);
        result.minusEquals(result);
        assertEquals(0, result.getEntryCount());

        // Adding zero times a vector changes nothing, even with a NaN.
        result = (SparseVector) vector.clone();
        result.scaledPlusEquals(0.0, other);
        assertEquals(vector, result, 0.0);
        assertEquals(3, result.getEntryCount());

        // Empty vectors.
        result = new SparseVector(6);
        result.plusEquals(vector);
        assertStoresOnlyNonZeros(result, 1.0, 0.0, 2.0, 0.0, 0.0, 0.0);
        result.plusEquals(new SparseVector(6));
        assertStoresOnlyNonZeros(result, 1.0, 0.0, 2.0, 0.0, 0.0, 0.0);
        result = new SparseVector(0);
        result.plusEquals(new SparseVector(0));
        assertEquals(0, result.getEntryCount());

        // The dimensionalities must match, even when adding zero times one.
        for (final double scaleFactor : new double[] {0.0, 1.0})
        {
            assertThrows(DimensionalityMismatchException.class,
                () -> vector.scaledPlusEquals(scaleFactor,
                    new SparseVector(5)));
        }
    }

    /**
     * Tests that an element-wise product skips the elements a sparse vector
     * does not store, even against NaN, but uses its stored zeros.
     */
    public void testDotTimesEqualsStoredEntries()
    {
        // This is [0, 4, 0, 0, 1], with a stored zero at index 2.
        final SparseVector vector = createStoring(5,
            new int[] {1, 2, 4}, new double[] {4.0, 0.0, 1.0});
        final double infinity = Double.POSITIVE_INFINITY;

        // A NaN and an infinity meet unstored elements, and a NaN meets the
        // stored zero.
        final DenseVector dense = new DenseVector(
            Double.NaN, 2.0, Double.NaN, infinity, 5.0);
        dense.dotTimesEquals(vector);
        assertEquals(
            new DenseVector(0.0, 8.0, Double.NaN, 0.0, 5.0), dense, 0.0);

        // The same between two sparse vectors, in both orders. The last
        // element of the first vector meets an unstored one.
        final SparseVector other = createStoring(5, new int[] {0, 1, 2, 3},
            new double[] {Double.NaN, 2.0, Double.NaN, infinity});
        SparseVector result = (SparseVector) other.clone();
        result.dotTimesEquals(vector);
        assertStoresOnlyNonZeros(result, 0.0, 8.0, Double.NaN, 0.0, 0.0);
        result = (SparseVector) vector.clone();
        result.dotTimesEquals(other);
        assertStoresOnlyNonZeros(result, 0.0, 8.0, Double.NaN, 0.0, 0.0);

        // A dense vector stores its zeros, so they are used.
        result = (SparseVector) other.clone();
        result.dotTimesEquals(new DenseVector(vector));
        assertEquals(new DenseVector(Double.NaN, 8.0, Double.NaN, Double.NaN,
            0.0), result, 0.0);

        // Empty vectors.
        dense.dotTimesEquals(new SparseVector(5));
        assertEquals(new DenseVector(5), dense, 0.0);
        result.dotTimesEquals(new SparseVector(5));
        assertEquals(0, result.getEntryCount());
        result.dotTimesEquals(vector);
        assertEquals(0, result.getEntryCount());

        // The dimensionalities must match.
        for (final Vector first : new Vector[] {vector, dense})
        {
            for (final Vector second : new Vector[]
                {new SparseVector(6), new DenseVector(6)})
            {
                assertThrows(DimensionalityMismatchException.class,
                    () -> first.dotTimesEquals(second));
            }
        }
    }

    /**
     * Tests that in-place operations on a row of a sparse matrix change the
     * matrix, which shares the row's storage.
     */
    public void testInPlaceOperationsChangeSharedRow()
    {
        final SparseRowMatrix matrix = new SparseRowMatrix(1, 4);
        matrix.setElement(0, 2, 1.0);
        final SparseVector row = matrix.getRow(0);

        // Added in place, then merged.
        row.plusEquals(createStoring(4, new int[] {2}, new double[] {4.0}));
        assertEquals(5.0, matrix.getElement(0, 2), 0.0);
        row.plusEquals(createStoring(4,
            new int[] {0, 3}, new double[] {2.0, 3.0}));
        assertEquals(
            new DenseVector(2.0, 0.0, 5.0, 3.0), matrix.getRow(0), 0.0);

        // Multiplied, which removes two elements.
        row.dotTimesEquals(createStoring(4,
            new int[] {2}, new double[] {2.0}));
        assertStoresOnlyNonZeros(matrix.getRow(0), 0.0, 0.0, 10.0, 0.0);
    }

    /**
     * Tests the operations against the same ones on arrays, for random
     * vectors of several sizes and densities. Many of the values are small
     * integers, so they cancel and include stored zeros.
     */
    public void testSparseOperationsMatchArrays()
    {
        final int[] dimensionalities = {1, 2, 7, 40};
        final double[] densities = {0.0, 0.1, 0.5, 1.0};
        for (int trial = 0; trial < 1000; trial++)
        {
            final int dimensionality = dimensionalities[
                this.random.nextInt(dimensionalities.length)];
            final SparseVector first = this.createRandomStoring(dimensionality,
                densities[this.random.nextInt(densities.length)]);
            final SparseVector second = this.createRandomStoring(
                dimensionality,
                densities[this.random.nextInt(densities.length)]);
            final double scaleFactor = this.random.nextInt(5) - 2.5;
            final double[] sum = new double[dimensionality];
            final double[] product = new double[dimensionality];
            double distance = 0.0;
            for (int i = 0; i < dimensionality; i++)
            {
                final double x = first.getElement(i);
                final double y = second.getElement(i);
                sum[i] = x + scaleFactor * y;
                product[i] = x * y;
                distance += (x - y) * (x - y);
            }

            // Without the zeros it already stored, the sum stores no others.
            SparseVector result = (SparseVector) first.clone();
            result.compact();
            result.scaledPlusEquals(scaleFactor, second);
            assertStoresOnlyNonZeros(result, sum);
            result = (SparseVector) first.clone();
            result.scaledPlusEquals(scaleFactor, second);
            assertEquals(new DenseVector(sum), result, 0.0);

            assertEuclideanDistanceSquared(distance, first, second);
            assertEuclideanDistanceSquared(distance, first,
                new DenseVector(second));

            result = (SparseVector) first.clone();
            result.dotTimesEquals(second);
            assertStoresOnlyNonZeros(result, product);
            final DenseVector dense = new DenseVector(first);
            dense.dotTimesEquals(second);
            assertEquals(new DenseVector(product), dense, 0.0);
        }
    }

    /**
     * Tests the squared Euclidean distance between sparse and dense vectors.
     * An element a sparse vector does not store is a zero.
     */
    public void testEuclideanDistanceSquaredMixed()
    {
        // These are [1, 0, 2, 0] and [3, 5, 0, -1], with a stored zero.
        final SparseVector first = createStoring(4,
            new int[] {0, 1, 2}, new double[] {1.0, 0.0, 2.0});
        final SparseVector second = createStoring(4,
            new int[] {0, 1, 3}, new double[] {3.0, 5.0, -1.0});
        final SparseVector nan = createStoring(4,
            new int[] {3}, new double[] {Double.NaN});
        assertEuclideanDistanceSquared(34.0, first, second);
        assertEuclideanDistanceSquared(34.0, first, new DenseVector(second));
        assertEuclideanDistanceSquared(5.0, first, new DenseVector(4));
        assertEuclideanDistanceSquared(5.0, first, new SparseVector(4));
        assertEuclideanDistanceSquared(Double.NaN, first, nan);
        assertEuclideanDistanceSquared(Double.NaN, first,
            new DenseVector(nan));
        assertEuclideanDistanceSquared(0.0,
            new SparseVector(0), new DenseVector(0));

        // The dimensionalities must match, in both orders.
        final Vector longer = new DenseVector(5);
        for (final Vector[] pair : new Vector[][]
            {{first, longer}, {longer, first}})
        {
            assertThrows(DimensionalityMismatchException.class,
                () -> pair[0].euclideanDistanceSquared(pair[1]));
        }
    }

    /**
     * Creates a sparse vector that stores the given values, zeros included.
     * Its raw arrays have room for every element, so they can be longer than
     * it uses.
     *
     * @param   dimensionality
     *      The dimensionality.
     * @param   indices
     *      The indices to store, in increasing order.
     * @param   values
     *      The values to store, the same length as indices.
     * @return
     *      A new sparse vector.
     */
    protected static SparseVector createStoring(
        final int dimensionality,
        final int[] indices,
        final double[] values)
    {
        final SparseVector result = new SparseVector(dimensionality,
            dimensionality);
        for (int p = 0; p < indices.length; p++)
        {
            result.getInternalVector().set(indices[p], values[p]);
        }
        return result;
    }

    /**
     * Creates a random sparse vector. Half its values are integers from -2
     * to 2 and the rest are Gaussian.
     *
     * @param   dimensionality
     *      The dimensionality.
     * @param   density
     *      The probability of storing each element.
     * @return
     *      A new sparse vector.
     */
    protected SparseVector createRandomStoring(
        final int dimensionality,
        final double density)
    {
        final SparseVector result = new SparseVector(dimensionality);
        for (int i = 0; i < dimensionality; i++)
        {
            if (this.random.nextDouble() < density)
            {
                result.getInternalVector().set(i, this.random.nextBoolean()
                    ? this.random.nextInt(5) - 2
                    : this.random.nextGaussian());
            }
        }
        return result;
    }

    /**
     * Asserts that a sparse vector has the expected elements, and stores
     * only the nonzero ones.
     *
     * @param   actual
     *      The vector to check.
     * @param   expected
     *      The expected elements, which may include NaN.
     */
    protected static void assertStoresOnlyNonZeros(
        final SparseVector actual,
        final double... expected)
    {
        assertEquals(new DenseVector(expected), actual, 0.0);
        assertEquals(ArrayUtil.countNonZeros(expected),
            actual.getEntryCount());
    }

    /**
     * Asserts the squared Euclidean distance between two vectors, taken in
     * both orders.
     *
     * @param   expected
     *      The expected squared distance, which may be NaN.
     * @param   first
     *      The first vector.
     * @param   second
     *      The second vector.
     */
    protected static void assertEuclideanDistanceSquared(
        final double expected,
        final Vector first,
        final Vector second)
    {
        assertEquals(expected, first.euclideanDistanceSquared(second), 1e-10);
        assertEquals(expected, second.euclideanDistanceSquared(first), 1e-10);
    }
}
