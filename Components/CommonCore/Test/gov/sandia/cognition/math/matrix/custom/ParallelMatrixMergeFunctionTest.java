/*
 * File:            ParallelMatrixMergeFunctionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix.custom;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for class {@link ParallelMatrixMergeFunction}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class ParallelMatrixMergeFunctionTest
    extends Object
{

    /**
     * Creates a new test.
     */
    public ParallelMatrixMergeFunctionTest()
    {
        super();
    }

    /**
     * Tests that the pieces of a dot product are merged into the whole one,
     * for different numbers of pieces and threads.
     */
    @Test
    public void testSolveDotProduct()
    {
        final double[] left = {1.0, 2.0, 3.0, 4.0, 5.0};
        final double[] right = {5.0, -4.0, 3.0, -2.0, 1.0};
        for (int numPieces = 1; numPieces <= 7; numPieces++)
        {
            for (int numThreads = 1; numThreads <= 3; numThreads++)
            {
                final double result = ParallelMatrixMergeFunction.solve(left,
                    right, numPieces, numThreads, left.length,
                    DotProduct::new);
                assertEquals(3.0, result, 0.0);
            }
        }
    }

    /**
     * Tests that the pieces are given to merge in order, that they cover every
     * row once, and that there are as many as asked for, unless there are fewer
     * rows than that.
     */
    @Test
    public void testSolvePieces()
    {
        for (int numRows = 1; numRows <= 12; numRows++)
        {
            for (int numPieces = 1; numPieces <= 14; numPieces++)
            {
                final List<int[]> ranges = solveRanges(numPieces, numRows);
                assertEquals(Math.min(numPieces, numRows), ranges.size());
                int nextRow = 0;
                for (final int[] range : ranges)
                {
                    assertEquals(nextRow, range[0]);
                    assertTrue(range[0] < range[1]);
                    nextRow = range[1];
                }
                assertEquals(numRows, nextRow);
            }
        }
    }

    /**
     * Tests that with no rows there is still one empty piece, so that there is
     * something to merge.
     */
    @Test
    public void testSolveNoRows()
    {
        final List<int[]> ranges = solveRanges(3, 0);
        assertEquals(1, ranges.size());
        assertArrayEquals(new int[] {0, 0}, ranges.get(0));

        final double[] empty = {};
        assertEquals(0.0, ParallelMatrixMergeFunction.solve(
            empty, empty, 3, 2, 0, DotProduct::new), 0.0);
    }

    /**
     * Tests that merge gets the exception from a piece that failed, and that
     * what it throws reaches the caller.
     */
    @Test
    public void testSolveFailure()
    {
        // The second piece runs out of values on the right.
        final double[] left = {1.0, 2.0, 3.0, 4.0};
        final double[] right = {1.0, 2.0};
        final IllegalStateException e = assertThrows(
            IllegalStateException.class,
            () -> ParallelMatrixMergeFunction.solve(
                left, right, 2, 2, left.length, DotProduct::new));
        assertTrue(e.getCause() instanceof ExecutionException);
        assertTrue(e.getCause().getCause()
            instanceof ArrayIndexOutOfBoundsException);
    }

    /**
     * Gets the range of rows of each piece.
     *
     * @param numPieces The number of pieces to ask for.
     * @param numRows The number of rows.
     * @return The minimum and maximum row of each piece, as given to merge.
     */
    private static List<int[]> solveRanges(
        final int numPieces,
        final int numRows)
    {
        return ParallelMatrixMergeFunction.solve(
            null, null, numPieces, 2, numRows, Ranges::new);
    }

    /**
     * Gets a result that is ready.
     *
     * @param <T> The type of the result.
     * @param piece The piece to get it from.
     * @return The result.
     */
    private static <T> T get(
        final Future<T> piece)
    {
        assertTrue(piece.isDone());
        try
        {
            return piece.get();
        }
        catch (InterruptedException | ExecutionException e)
        {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Computes a dot product.
     */
    private static class DotProduct
        extends ParallelMatrixMergeFunction<double[], double[], Double>
    {

        /**
         * Creates a new piece.
         *
         * @param left The left values.
         * @param right The right values.
         * @param minRow The minimum row.
         * @param maxRow The maximum row, not inclusive.
         */
        DotProduct(
            final double[] left,
            final double[] right,
            final int minRow,
            final int maxRow)
        {
            super(left, right, minRow, maxRow);
        }

        @Override
        public Double call()
        {
            double sum = 0.0;
            for (int i = this.minRow; i < this.maxRow; i++)
            {
                sum += this.input1[i] * this.input2[i];
            }
            return sum;
        }

        @Override
        protected Double merge(
            final List<Future<Double>> pieces)
        {
            double sum = 0.0;
            for (final Future<Double> piece : pieces)
            {
                sum += get(piece);
            }
            return sum;
        }

    }

    /**
     * Collects the range of rows of each piece.
     */
    private static class Ranges
        extends ParallelMatrixMergeFunction<Object, Object, List<int[]>>
    {

        /**
         * Creates a new piece.
         *
         * @param input1 Not used.
         * @param input2 Not used.
         * @param minRow The minimum row.
         * @param maxRow The maximum row, not inclusive.
         */
        Ranges(
            final Object input1,
            final Object input2,
            final int minRow,
            final int maxRow)
        {
            super(input1, input2, minRow, maxRow);
        }

        @Override
        public List<int[]> call()
        {
            return Arrays.asList(new int[] {this.minRow, this.maxRow});
        }

        @Override
        protected List<int[]> merge(
            final List<Future<List<int[]>>> pieces)
        {
            final List<int[]> result = new ArrayList<>();
            for (final Future<List<int[]>> piece : pieces)
            {
                result.addAll(get(piece));
            }
            return result;
        }

    }

}
