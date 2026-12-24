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

import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorTestHarness;
import gov.sandia.cognition.math.matrix.custom.CustomDenseVectorFactory;
import gov.sandia.cognition.math.matrix.custom.CustomSparseVectorFactory;

/**
 * JUnit tests for class SparseVector
 * @author Kevin R. Dixon
 */
public class SparseVectorTest extends VectorTestHarness
{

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
     * Tests that the hash code, which visits only the stored elements, is the
     * same as that of the equal dense vectors and custom vectors, which look
     * up every element. Stored zeros, including negative zero, do not change
     * it.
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
            assertTrue(new DenseVector(sum).equals(plus, 0.0));

            final Vector minus = vector.minus(other);
            assertFalse(minus.isSparse());
            assertTrue(new DenseVector(difference).equals(minus, 0.0));

            // Zero minus zero is not negative zero.
            assertEquals(0, Double.compare(0.0, minus.get(0)));

            // The arguments are not changed.
            assertTrue(new DenseVector(values).equals(vector, 0.0));
            assertEquals(3, vector.getEntryCount());
            assertTrue(new DenseVector(otherValues).equals(other, 0.0));
        }

        final Vector[] sparseOthers =
        {
            SparseVectorFactoryMTJ.INSTANCE.copyArray(otherValues),
            CustomSparseVectorFactory.INSTANCE.copyArray(otherValues)
        };
        for (final Vector other : sparseOthers)
        {
            assertTrue(vector.plus(other).isSparse());
            assertTrue(new DenseVector(sum).equals(vector.plus(other), 0.0));
            assertTrue(vector.minus(other).isSparse());
            assertTrue(new DenseVector(difference).equals(
                vector.minus(other), 0.0));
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
}
