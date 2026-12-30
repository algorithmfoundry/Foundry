/*
 * File:                MatrixUnionIteratorMTJTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Framework Lite
 *
 * Copyright July 28, 2006, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 *
 */

package gov.sandia.cognition.math.matrix.mtj;

import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import junit.framework.*;
import gov.sandia.cognition.math.matrix.MatrixUnionIterator;
import gov.sandia.cognition.math.matrix.TwoMatrixEntry;
import java.util.NoSuchElementException;
import java.util.Random;
import static org.junit.Assert.assertThrows;

/**
 * This class implements JUnit tests for the following classes:
 *
 *     MatrixUnionIteratorMTJ
 *
 * @author Justin Basilico
 * @since 1.0
 */
public class MatrixUnionIteratorMTJTest
    extends TestCase
{
    protected Random random = new Random(1);
    
    public MatrixUnionIteratorMTJTest(
        String testName)
    {
        super(testName);
    }

    public static Test suite()
    {
        TestSuite suite = new TestSuite(MatrixUnionIteratorMTJTest.class);
        
        return suite;
    }
    
    /**
     * Test of hasNext method, of class gov.sandia.isrc.math.matrix.MatrixUnionIterator.
     */
    public void testHasNext()
    {
        Matrix first  = MatrixFactory.getDefault().createUniformRandom(4, 7, 1.0, 2.0, random);
        Matrix second = MatrixFactory.getDefault().createUniformRandom(4, 7, 3.0, 4.0, random);
        
        MatrixUnionIterator instance = 
            new MatrixUnionIteratorMTJ( new DenseMatrix( first ), new DenseMatrix( second) );
        
        for (int j = 0; j < 7; j++)
        {
            for (int i = 0; i < 4; i++)
            {
                assertTrue(instance.hasNext());
                TwoMatrixEntry entry = instance.next();
                assertEquals(first.getElement(i, j), entry.getFirstValue());
                assertEquals(second.getElement(i, j), entry.getSecondValue());
            }
        }
        
        assertFalse(instance.hasNext());
    }

    /**
     * Tests matrices that store different elements, where the last of them is
     * left waiting after both iterators have run out.
     */
    public void testDifferentElements()
    {
        final SparseRowMatrix first = new SparseRowMatrix(2, 2);
        first.setElement(0, 0, 0.001);
        final SparseRowMatrix second = new SparseRowMatrix(2, 2);
        second.setElement(1, 1, 5.0);

        final MatrixUnionIterator instance =
            new MatrixUnionIteratorMTJ(first, second);
        assertTrue(instance.hasNext());
        TwoMatrixEntry entry = instance.next();
        assertEquals(0, entry.getRowIndex());
        assertEquals(0, entry.getColumnIndex());
        assertEquals(0.001, entry.getFirstValue());
        assertEquals(0.0, entry.getSecondValue());
        assertTrue(instance.hasNext());
        entry = instance.next();
        assertEquals(1, entry.getRowIndex());
        assertEquals(1, entry.getColumnIndex());
        assertEquals(0.0, entry.getFirstValue());
        assertEquals(5.0, entry.getSecondValue());
        assertFalse(instance.hasNext());
        assertThrows(NoSuchElementException.class, () -> instance.next());

        assertFalse(first.equals(second, 0.01));
        assertFalse(second.equals(first, 0.01));
        assertTrue(first.equals(second, 5.0));
    }

    /**
     * Tests that equals for two sparse matrices, which uses the iterator, is
     * the same as comparing every element, for each way of storing them.
     */
    public void testEqualsRandom()
    {
        final double tolerance = 0.5;
        int equalCount = 0;
        for (int trial = 0; trial < 500; trial++)
        {
            final AbstractMTJMatrix[] matrices = {
                new SparseRowMatrix(3, 4), new SparseColumnMatrix(3, 4),
                new SparseRowMatrix(3, 4), new SparseColumnMatrix(3, 4)};
            for (final AbstractMTJMatrix matrix : matrices)
            {
                for (int k = random.nextInt(4); k > 0; k--)
                {
                    matrix.setElement(random.nextInt(3), random.nextInt(4),
                        random.nextDouble());
                }
            }
            for (final AbstractMTJMatrix first : matrices)
            {
                for (final AbstractMTJMatrix second : matrices)
                {
                    boolean expected = true;
                    for (int i = 0; i < 3; i++)
                    {
                        for (int j = 0; j < 4; j++)
                        {
                            expected &= Math.abs(first.getElement(i, j)
                                - second.getElement(i, j)) <= tolerance;
                        }
                    }
                    assertEquals(expected, first.equals(second, tolerance));
                    equalCount += expected ? 1 : 0;
                }
            }
        }
        // Both answers come up often.
        assertTrue(equalCount > 1000 && equalCount < 7000);
    }

    /**
     * Test of next method, of class gov.sandia.isrc.math.matrix.MatrixUnionIterator.
     */
    public void testNext()
    {
        Matrix first  = MatrixFactory.getDefault().createUniformRandom(4, 7, 1.0, 2.0, random);
        Matrix second = MatrixFactory.getDefault().createUniformRandom(4, 7, 3.0, 4.0, random);
        
        MatrixUnionIterator instance = 
            new MatrixUnionIteratorMTJ( new DenseMatrix( first ), new DenseMatrix( second) );
        
        for (int j = 0; j < 7; j++)
        {
            for (int i = 0; i < 4; i++)
            {
                TwoMatrixEntry entry = instance.next();
                assertEquals(first.getElement(i, j), entry.getFirstValue());
                assertEquals(second.getElement(i, j), entry.getSecondValue());
            }
        }
        assertThrows(NoSuchElementException.class, () -> instance.next());
    }

    /**
     * Test of remove method, of class gov.sandia.isrc.math.matrix.MatrixUnionIterator.
     */
    public void testRemove()
    {
        DenseMatrix first  = new DenseMatrix( MatrixFactory.getDefault().createUniformRandom(4, 7, 1.0, 2.0, random) );
        DenseMatrix second = new DenseMatrix( MatrixFactory.getDefault().createUniformRandom(4, 7, 3.0, 4.0, random) );
        
        MatrixUnionIteratorMTJ instance = 
            new MatrixUnionIteratorMTJ( first, second );
        
        for (int j = 0; j < 7; j++)
        {
            for (int i = 0; i < 4; i++)
            {
                assertTrue(instance.hasNext());
                TwoMatrixEntry entry = instance.next();
                instance.remove();
                assertEquals(0.0, first.getElement(i, j) );
                assertEquals(0.0, second.getElement(i, j) );
            }
        }
        

    }
    
}
