/*
 * File:                MatrixFactoryTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Jun 25, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.math.matrix;

import gov.sandia.cognition.math.matrix.custom.CustomDenseMatrixFactory;
import gov.sandia.cognition.math.matrix.custom.CustomSparseMatrixFactory;
import java.util.Arrays;
import java.util.Random;
import static org.junit.Assert.assertThrows;

/**
 * Unit tests for MatrixFactoryTest.
 *
 * @author krdixon
 */
public class MatrixFactoryTest
    extends MatrixFactoryTestHarness
{

    /**
     * Random number generator to use for a fixed random seed.
     */
    public Random random = new Random( 1 );

    /**
     * Default tolerance of the regression tests, {@value}.
     */
    public double EPS = 1e-5;

    /**
     * Tests for class MatrixFactoryTest.
     * @param testName Name of the test.
     */
    public MatrixFactoryTest(
        String testName)
    {
        super(testName);
    }

    @Override
    public MatrixFactory<?> createFactory()
    {
        return MatrixFactory.getDefault();
    }

    @Override
    public Matrix createRandomMatrix()
    {
        int M = random.nextInt(10) + 1;
        int N = random.nextInt(10) + 1;
        return this.createFactory().createUniformRandom(M, N, -RANGE, RANGE, random);
    }

    /**
     * Tests copyArray with rows of different sizes.
     */
    public void testCopyArrayRowSizes()
    {
        assertThrows(IllegalArgumentException.class, () ->
            MatrixFactory.getDefault().copyArray(
                new double[][] {{1.0, 2.0}, {3.0}}));
    }

    /**
     * Tests copyArray with the row, column and value of each entry, in random
     * order, against setting each element.
     */
    public void testCopyArrayEntriesRandom()
    {
        // The matrix is small enough that some entries are repeated.
        final int numRows = 7;
        final int numColumns = 30;
        final int count = 150;
        final int[] rowIndices = new int[count];
        final int[] columnIndices = new int[count];
        final double[] values = new double[count];
        final double[][] expected = new double[numRows][numColumns];
        for (int i = 0; i < count; i++)
        {
            // Leave the last row empty.
            rowIndices[i] = this.random.nextInt(numRows - 1);
            columnIndices[i] = this.random.nextInt(numColumns);
            values[i] = i % 5 == 0 ? 0.0 : this.random.nextGaussian();
            expected[rowIndices[i]][columnIndices[i]] = values[i];
        }

        for (final MatrixFactory<?> factory : Arrays.asList(
            MatrixFactory.getDenseDefault(),
            MatrixFactory.getSparseDefault(),
            CustomDenseMatrixFactory.INSTANCE,
            CustomSparseMatrixFactory.INSTANCE))
        {
            final Matrix result = factory.copyArray(
                numRows, numColumns, rowIndices, columnIndices, values);
            assertEquals(numRows, result.getNumRows());
            assertEquals(numColumns, result.getNumColumns());
            for (int i = 0; i < numRows; i++)
            {
                for (int j = 0; j < numColumns; j++)
                {
                    assertEquals(expected[i][j], result.getElement(i, j), 0.0);
                }
            }

            if (result.isSparse())
            {
                // No zeros are stored.
                result.forEachEntry((i, j, value) ->
                    assertTrue(value != 0.0));
            }

            // Bad indices are not allowed, even for a zero.
            for (final int bad : new int[] {-1, 3})
            {
                assertThrows(RuntimeException.class, () -> factory.copyArray(
                    3, 3, new int[] {bad}, new int[] {1}, new double[] {0.0}));
                assertThrows(RuntimeException.class, () -> factory.copyArray(
                    3, 3, new int[] {1}, new int[] {bad}, new double[] {0.0}));
            }
        }
    }
}
