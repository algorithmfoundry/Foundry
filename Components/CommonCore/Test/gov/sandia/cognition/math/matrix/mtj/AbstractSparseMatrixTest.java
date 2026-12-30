/*
 * File:                AbstractSparseMatrixTest.java
 * Authors:             Kevin Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Framework Lite
 *
 * Copyright August 8, 2006, Sandia Corporation.  Under the terms of Contract 
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by 
 * or on behalf of the U.S. Government. Export of this program may require a 
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 *
 */


package gov.sandia.cognition.math.matrix.mtj;

import gov.sandia.cognition.math.MathUtil;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixTestHarness;
import gov.sandia.cognition.math.matrix.Vector;
import junit.framework.Test;
import junit.framework.TestSuite;

/**
 * JUnit test for class AbstractSparseMatrix
 * @author krdixon
 */
public class AbstractSparseMatrixTest extends MatrixTestHarness
{
    
    public AbstractSparseMatrixTest(String testName)
    {
        super(testName);
    }

    public static Test suite()
    {
        TestSuite suite = new TestSuite(AbstractSparseMatrixTest.class);
        
        return suite;
    }

    protected AbstractSparseMatrix createCopy(Matrix matrix)
    {
        if( RANDOM.nextBoolean() )
        {
            return new SparseRowMatrix( matrix );
        }
        else
        {
            return new SparseColumnMatrix( matrix );
        }
    }

    protected AbstractSparseMatrix createMatrix(int numRows, int numColumns)
    {
        if( RANDOM.nextBoolean() )
        {
            return new SparseRowMatrix( numRows, numColumns );
        }
        else
        {
            return new SparseColumnMatrix( numRows, numColumns );
        }
    }    

    
    /**
     * Test of compact method, of class gov.sandia.isrc.math.matrix.mtj.AbstractSparseMatrix.
     */
    public void testCompact()
    {
        System.out.println("compact");
        

        AbstractSparseMatrix m1 = (AbstractSparseMatrix) this.createRandom();
        m1.setElement(0,0, 0.0);
        Matrix m2 = m1.clone();
        assertEquals( m1, m2 );
        
        m1.compact();
        
        assertEquals( m1, m2 );
        
    }


    /**
     * Test that multiplying sparse matrices stores only the nonzero entries
     * of the result.
     */
    public void testTimesStoresOnlyNonZeros()
    {
        System.out.println( "times stores only nonzeros" );

        // The example from issue #34: a sparse matrix times a diagonal one.
        final Matrix m = this.createMatrix( 2, 2 );
        m.setElement( 0, 0, 1.0 );
        m.setElement( 1, 1, 10.0 );
        final Matrix d = this.createMatrix( 2, 2 );
        d.setElement( 0, 0, 1.0 );
        d.setElement( 1, 1, 0.1 );
        for (Matrix product : new Matrix[] { m.times( d ), d.times( m ) })
        {
            assertEquals( 2, product.getEntryCount() );
            assertEquals( 1.0, product.getElement( 0, 0 ), 1e-10 );
            assertEquals( 1.0, product.getElement( 1, 1 ), 1e-10 );
            assertEquals( 0.0, product.getElement( 0, 1 ), 0.0 );
            assertEquals( 0.0, product.getElement( 1, 0 ), 0.0 );
        }

        // Random sparse matrices should agree with the dense product and
        // store exactly its nonzero entries.
        final java.util.Random random = new java.util.Random( 1 );
        for (int trial = 0; trial < 10; trial++)
        {
            final Matrix a = this.createMatrix( 20, 30 );
            final Matrix b = this.createMatrix( 30, 15 );
            fillSparse( a, 0.1, random );
            fillSparse( b, 0.1, random );

            final Matrix expected = new DenseMatrix( a ).times(
                new DenseMatrix( b ) );

            // Copying to a sparse matrix keeps only the nonzero entries.
            final int expectedEntries =
                new SparseMatrix( expected ).getEntryCount();

            // Every mix of sparse row, sparse column and dense matrices should
            // give the same product, and a sparse result should store only
            // its nonzero entries.
            final Matrix[] lefts = { new SparseMatrix( a ),
                new SparseColumnMatrix( a ), new DenseMatrix( a ) };
            final Matrix[] rights = { new SparseMatrix( b ),
                new SparseColumnMatrix( b ), new DenseMatrix( b ) };
            for (Matrix left : lefts)
            {
                for (Matrix right : rights)
                {
                    final Matrix mixed = left.times( right );
                    assertEquals( expected, mixed, 1e-10 );
                    if (mixed instanceof AbstractSparseMatrix)
                    {
                        assertEquals( expectedEntries, mixed.getEntryCount() );
                    }
                }
            }

            // A sparse matrix times a vector should store only the nonzero
            // entries of the result too.
            final Vector x = SparseVectorFactoryMTJ.INSTANCE.createVector( 30 );
            x.setElement( random.nextInt( 30 ), 1.0 );
            x.setElement( random.nextInt( 30 ), 2.0 );
            final Vector y = a.times( x );
            final Vector expectedY = new DenseMatrix( a ).times(
                DenseVectorFactoryMTJ.INSTANCE.copyVector( x ) );
            assertEquals( expectedY, y, 1e-10 );
            assertEquals( expectedY.countNonZeros(), y.getEntryCount() );

            // A dense matrix times a sparse vector should match too.
            assertEquals( expectedY, new DenseMatrix( a ).times( x ), 1e-10 );

            // So should a sparse vector times a dense matrix.
            assertEquals( DenseVectorFactoryMTJ.INSTANCE.copyVector( x ).times(
                new DenseMatrix( b ) ), x.times( new DenseMatrix( b ) ), 1e-10 );
        }
    }

    /**
     * Test that multiplying a sparse matrix by a diagonal one, in either
     * order, stores only the nonzero entries of the result, also when the
     * diagonal has a zero.
     */
    public void testTimesDiagonalStoresOnlyNonZeros()
    {
        System.out.println( "times diagonal stores only nonzeros" );

        final Matrix m = this.createMatrix( 2, 2 );
        m.setElement( 0, 0, 1.0 );
        m.setElement( 0, 1, 3.0 );
        m.setElement( 1, 1, 10.0 );
        for (double last : new double[] { 0.1, 0.0 })
        {
            final Vector diagonal = new Vector2( 2.0, last );
            final Matrix sparse =
                SparseMatrixFactoryMTJ.INSTANCE.createDiagonal( diagonal );
            final Matrix banded =
                DiagonalMatrixFactoryMTJ.INSTANCE.createDiagonal( diagonal );

            // The diagonal scales the columns, so a zero at the end clears
            // both entries of the last column.
            for (Matrix d : new Matrix[] { sparse, banded })
            {
                final Matrix product = m.times( d );
                assertTrue( product instanceof AbstractSparseMatrix );
                assertEquals( last == 0.0 ? 1 : 3, product.getEntryCount() );
                assertEquals( 2.0, product.getElement( 0, 0 ), 1e-10 );
                assertEquals( 3.0 * last, product.getElement( 0, 1 ), 1e-10 );
                assertEquals( 0.0, product.getElement( 1, 0 ), 0.0 );
                assertEquals( 10.0 * last, product.getElement( 1, 1 ), 1e-10 );
            }

            // The other way around it scales the rows, so a zero at the end
            // clears the only entry of the last row.
            for (Matrix d : new Matrix[] { sparse, banded })
            {
                final Matrix product = d.times( m );
                assertTrue( product instanceof AbstractSparseMatrix );
                assertEquals( last == 0.0 ? 2 : 3, product.getEntryCount() );
                assertEquals( 2.0, product.getElement( 0, 0 ), 1e-10 );
                assertEquals( 6.0, product.getElement( 0, 1 ), 1e-10 );
                assertEquals( 0.0, product.getElement( 1, 0 ), 0.0 );
                assertEquals( 10.0 * last, product.getElement( 1, 1 ), 1e-10 );
            }
        }
    }

    /**
     * Test of times on empty dimensions, stored zeros, and a matrix times
     * itself, checking that the inputs are left alone.
     */
    public void testTimesEdgeCases()
    {
        System.out.println( "times edge cases" );

        final java.util.Random random = new java.util.Random( 2 );
        final int[][] shapes = { { 0, 3, 2 }, { 3, 0, 2 }, { 3, 2, 0 },
            { 4, 4, 4 } };
        for (int[] shape : shapes)
        {
            final Matrix a = this.createMatrix( shape[0], shape[1] );
            final Matrix b = this.createMatrix( shape[1], shape[2] );
            fillSparse( a, 0.5, random );
            fillSparse( b, 0.5, random );
            if (a.getNumRows() > 0 && a.getNumColumns() > 0)
            {
                // An entry set and then cleared stays stored, as a zero.
                a.setElement( 0, 0, 1.0 );
                a.setElement( 0, 0, 0.0 );
            }

            final DenseMatrix aCopy = new DenseMatrix( a );
            final DenseMatrix bCopy = new DenseMatrix( b );
            final Matrix expected = aCopy.times( bCopy );
            final int expectedEntries =
                new SparseMatrix( expected ).getEntryCount();
            final Matrix[] lefts = { a, new SparseMatrix( a ),
                new SparseColumnMatrix( a ), aCopy };
            final Matrix[] rights = { b, new SparseMatrix( b ),
                new SparseColumnMatrix( b ), bCopy };
            for (Matrix left : lefts)
            {
                for (Matrix right : rights)
                {
                    final Matrix product = left.times( right );
                    assertEquals( shape[0], product.getNumRows() );
                    assertEquals( shape[2], product.getNumColumns() );
                    assertEquals( expected, product, 1e-10 );
                    if (product instanceof AbstractSparseMatrix)
                    {
                        assertEquals( expectedEntries,
                            product.getEntryCount() );
                    }

                    // The product must not share storage with the inputs.
                    if (product.getNumRows() > 0
                        && product.getNumColumns() > 0)
                    {
                        product.setElement( 0, 0, 100.0 );
                    }
                }
            }
            assertEquals( aCopy, a, 0.0 );
            assertEquals( bCopy, b, 0.0 );

            // A sparse matrix times a sparse or dense vector should store
            // only the nonzero elements of the product.
            final double[] values = new double[shape[1]];
            for (int k = 0; k < values.length; k++)
            {
                values[k] = random.nextBoolean() ? random.nextGaussian() : 0.0;
            }
            final Vector expectedY = aCopy.times(
                DenseVectorFactoryMTJ.INSTANCE.copyArray( values ) );
            for (Vector x : new Vector[] {
                SparseVectorFactoryMTJ.INSTANCE.copyArray( values ),
                DenseVectorFactoryMTJ.INSTANCE.copyArray( values ) })
            {
                final Vector y = a.times( x );
                assertEquals( expectedY, y, 1e-10 );
                assertEquals( expectedY.countNonZeros(), y.getEntryCount() );
            }

            if (shape[0] == shape[1])
            {
                assertEquals( aCopy.times( aCopy ), a.times( a ), 1e-10 );
            }
        }
    }

    /**
     * Test that products use the stored entries of sparse matrices and
     * vectors, stored zeros included, and never the entries they do not
     * store, whichever way the matrices are stored.
     */
    public void testTimesUsesStoredEntries()
    {
        System.out.println( "times uses stored entries" );

        // Row 0 of a is [1, NaN], and b(1, 0), which meets the NaN in
        // c(0, 0), is either a stored zero or not stored.
        for (boolean storeZero : new boolean[] { true, false })
        {
            final double expected = storeZero ? Double.NaN : 2.0;
            for (String leftKind : new String[] { "row", "column", "dense" })
            {
                for (String rightKind : new String[] { "row", "column" })
                {
                    final Matrix a = createKind( leftKind, 2, 2 );
                    a.setElement( 0, 0, 1.0 );
                    a.setElement( 0, 1, Double.NaN );
                    final Matrix b = createKind( rightKind, 2, 2 );
                    b.setElement( 0, 0, 2.0 );
                    if (storeZero)
                    {
                        b.setElement( 1, 0, 1.0 );
                        b.setElement( 1, 0, 0.0 );
                    }
                    assertTrue( MathUtil.equals( expected,
                        a.times( b ).getElement( 0, 0 ) ) );

                    // A dense matrix or vector stores its zeros. (Dense times
                    // dense goes to BLAS, which skips zeros in its second
                    // argument, so it is left out.)
                    final boolean sparseLeft = !leftKind.equals( "dense" );
                    if (sparseLeft)
                    {
                        assertTrue( MathUtil.equals( Double.NaN, a.times(
                            new DenseMatrix( b ) ).getElement( 0, 0 ) ) );
                    }

                    // The same goes for a vector x that is b's column 0.
                    final Vector x =
                        SparseVectorFactoryMTJ.INSTANCE.createVector( 2 );
                    x.setElement( 0, 2.0 );
                    if (storeZero)
                    {
                        x.setElement( 1, 1.0 );
                        x.setElement( 1, 0.0 );
                    }
                    assertTrue( MathUtil.equals( expected,
                        a.times( x ).getElement( 0 ) ) );
                    if (sparseLeft)
                    {
                        assertTrue( MathUtil.equals( Double.NaN, a.times(
                            DenseVectorFactoryMTJ.INSTANCE.copyVector( x ) )
                            .getElement( 0 ) ) );
                    }

                    // And for x as a row vector times a matrix whose
                    // column 0 is [1, NaN], dense or sparse.
                    assertTrue( MathUtil.equals( expected, x.times(
                        new DenseMatrix( a.transpose() ) ).getElement( 0 ) ) );
                    assertTrue( MathUtil.equals( expected,
                        x.times( a.transpose() ).getElement( 0 ) ) );
                }
            }
        }
    }

    /**
     * Test that a clone keeps stored zeros, so that it gives the same products
     * with NaN, and that changing it leaves the original alone.
     */
    public void testCloneStoredZeros()
    {
        final Matrix matrix = this.createMatrix( 3, 2 );
        matrix.setElement( 0, 0, 1.0 );
        matrix.setElement( 2, 0, 1.0 );
        matrix.setElement( 2, 0, 0.0 );
        matrix.setElement( 1, 1, Double.NaN );
        this.checkCopy( matrix, matrix.clone() );

        final Matrix empty = this.createMatrix( 0, 4 );
        assertEquals( empty, empty.clone() );
    }

    /**
     * Checks a copy of a 3x2 matrix that stores 1.0 at (0, 0), zero at (2, 0)
     * and NaN at (1, 1).
     *
     * @param matrix The original matrix.
     * @param copy The copy, which this changes.
     */
    protected void checkCopy(
        final Matrix matrix,
        final Matrix copy )
    {
        assertSame( matrix.getClass(), copy.getClass() );
        assertEquals( matrix, copy );
        assertEquals( 3, copy.getEntryCount() );

        // The stored zero times NaN is NaN.
        final Vector vector = SparseVectorFactoryMTJ.INSTANCE.createVector( 2 );
        vector.setElement( 0, Double.NaN );
        assertEquals( Double.NaN, matrix.times( vector ).getElement( 2 ) );
        assertEquals( Double.NaN, copy.times( vector ).getElement( 2 ) );

        copy.setElement( 0, 0, 5.0 );
        copy.setElement( 0, 1, 6.0 );
        assertEquals( 1.0, matrix.getElement( 0, 0 ) );
        assertEquals( 0.0, matrix.getElement( 0, 1 ) );
        assertEquals( 3, matrix.getEntryCount() );
    }

    /**
     * Test that a vector times a sparse matrix matches the matrix's transpose
     * times the vector, with NaN in the matrix meeting stored and missing
     * zeros in the vector, and with sparse vectors of very different sizes.
     */
    public void testVectorTimesMatchesTransposeTimes()
    {
        System.out.println( "vector times matches transpose times" );

        final java.util.Random random = new java.util.Random( 3 );
        for (String kind : new String[] { "row", "column" })
        {
            for (int trial = 0; trial < 10; trial++)
            {
                final Matrix a = createKind( kind, 40, 300 );
                fillSparse( a, trial < 5 ? 0.05 : 0.003, random );
                a.setElement( random.nextInt( 40 ), random.nextInt( 300 ),
                    Double.NaN );

                // A vector with many stored elements, some of them zeros.
                final Vector x =
                    SparseVectorFactoryMTJ.INSTANCE.createVector( 40 );
                final Vector y =
                    SparseVectorFactoryMTJ.INSTANCE.createVector( 300 );
                for (int i = 0; i < 300; i++)
                {
                    if (random.nextDouble() < (trial % 2 == 0 ? 0.9 : 0.02))
                    {
                        y.setElement( i, 1.0 );
                        y.setElement( i, random.nextBoolean()
                            ? 0.0 : random.nextGaussian() );
                    }
                    if (i < 40 && random.nextBoolean())
                    {
                        x.setElement( i, 1.0 );
                        x.setElement( i, random.nextBoolean()
                            ? 0.0 : random.nextGaussian() );
                    }
                }

                assertEquals( a.transpose().times( x ), x.times( a ), 1e-10 );
                final Vector product = a.times( y );
                assertEquals( product, y.times( a.transpose() ), 1e-10 );

                // Against a dot product of each row over the stored
                // elements of both. The matrix stores no zeros, so its zeros
                // are the elements it does not store.
                for (int i = 0; i < 40; i++)
                {
                    double expected = 0.0;
                    for (gov.sandia.cognition.math.matrix.VectorEntry entry
                        : y)
                    {
                        final double value = a.getElement( i,
                            entry.getIndex() );
                        if (value != 0.0)
                        {
                            expected += value * entry.getValue();
                        }
                    }
                    assertEquals( expected, product.getElement( i ), 1e-10 );
                }
            }
        }
    }

    /**
     * Test that a sparse vector times a sparse matrix gives a sparse vector
     * that stores only its nonzero elements, even when the matrix is very
     * wide, as the matrix's transpose times the vector does.
     */
    public void testVectorTimesSparseMatrixIsSparse()
    {
        System.out.println( "vector times sparse matrix is sparse" );

        final java.util.Random random = new java.util.Random( 6 );
        for (String kind : new String[] { "row", "column" })
        {
            final Matrix a = createKind( kind, 30, 20 );
            fillSparse( a, 0.1, random );
            final Vector x =
                SparseVectorFactoryMTJ.INSTANCE.createVector( 30 );
            x.setElement( 3, 2.0 );
            x.setElement( 17, -1.0 );
            final Vector product = x.times( a );
            final Vector expected = DenseVectorFactoryMTJ.INSTANCE
                .copyVector( x ).times( new DenseMatrix( a ) );
            assertTrue( product instanceof SparseVector );
            assertEquals( expected, product, 1e-10 );
            assertEquals( expected.countNonZeros(), product.getEntryCount() );

        }

        // An empty vector times a very wide empty matrix stores nothing. (A
        // matrix stored by column makes an MTJ vector for every column, so
        // only the one stored by row is this wide.)
        final Matrix wide = createKind( "row", 1, 10000000 );
        final Vector empty = SparseVectorFactoryMTJ.INSTANCE.createVector( 1 );
        final Vector emptyProduct = empty.times( wide );
        assertEquals( 10000000, emptyProduct.getDimensionality() );
        assertEquals( 0, emptyProduct.getEntryCount() );
    }

    /**
     * Test a product whose result vectors are longer than the entries the
     * inner vectors store, so every result sorts its indices instead of
     * summing into an array as long as the result. The first rows cancel to
     * nothing.
     */
    public void testTimesWideResultWithFewEntries()
    {
        System.out.println( "times wide result with few entries" );

        final java.util.Random random = new java.util.Random( 5 );
        for (String kind : new String[] { "row", "column" })
        {
            // Each row of b stores 10 of 100 columns, the same ones, so
            // [1, -1] rows of a cancel exactly.
            final Matrix b = createKind( kind, 2, 100 );
            for (int j = 0; j < 100; j += 10)
            {
                final double value = random.nextGaussian();
                b.setElement( 0, j, value );
                b.setElement( 1, j, value );
            }
            final Matrix a = createKind( kind, 30, 2 );
            for (int i = 0; i < 30; i++)
            {
                a.setElement( i, 0, 1.0 );
                a.setElement( i, 1, i < 10 ? -1.0 : random.nextGaussian() );
            }

            final Matrix product = a.times( b );
            final Matrix expected =
                new DenseMatrix( a ).times( new DenseMatrix( b ) );
            assertEquals( expected, product, 1e-10 );
            assertEquals( new SparseMatrix( expected ).getEntryCount(),
                product.getEntryCount() );
        }
    }

    /**
     * Test that sums that cancel exactly are not stored, in each of the ways
     * a sparse product can add up its results.
     */
    public void testTimesDropsCancelledSums()
    {
        System.out.println( "times drops cancelled sums" );

        // Each row of a is [1, 1], and b's rows are [1, 0, 3, 0...] and
        // [-1, 0, 0...], so column 0 of the product cancels. A result of 3
        // columns, no more than the 3 entries b stores, sums in an array; a
        // longer one sorts its indices.
        final int[][] shapes = { { 2, 3 }, { 2, 4 }, { 2, 1000 } };
        for (int[] shape : shapes)
        {
            for (String kind : new String[] { "row", "column" })
            {
                final Matrix a = createKind( kind, shape[0], 2 );
                for (int i = 0; i < shape[0]; i++)
                {
                    a.setElement( i, 0, 1.0 );
                    a.setElement( i, 1, 1.0 );
                }
                final Matrix b = createKind( kind, 2, shape[1] );
                b.setElement( 0, 0, 1.0 );
                b.setElement( 0, 2, 3.0 );
                b.setElement( 1, 0, -1.0 );

                final Matrix product = a.times( b );
                assertEquals( shape[0], product.getEntryCount() );
                for (int i = 0; i < shape[0]; i++)
                {
                    assertEquals( 0.0, product.getElement( i, 0 ), 0.0 );
                    assertEquals( 3.0, product.getElement( i, 2 ), 0.0 );
                }
            }
        }
    }

    /**
     * Test a product whose results switch back and forth between summing
     * into an array and sorting their indices, so the array and the sort
     * buffer are reused, including after an empty result and after one that
     * cancels exactly.
     */
    public void testTimesAlternatesAccumulators()
    {
        System.out.println( "times alternates accumulators" );

        // The inner vectors store 64 + 2 + 64 entries, at least the result
        // length of 64, so a result sums into an array when its work is
        // large (64 or more entries) and sorts when it is small. Inner
        // vector 2 equals inner vector 0, so weights 1 and -1 on them
        // cancel exactly.
        final java.util.Random random = new java.util.Random( 7 );
        final double[][] inner = new double[3][64];
        for (int j = 0; j < 64; j++)
        {
            inner[0][j] = random.nextGaussian();
            inner[2][j] = inner[0][j];
        }
        inner[1][3] = random.nextGaussian();
        inner[1][40] = random.nextGaussian();
        final double[][] outer = {
            { 1.0, 0.0, 0.0 },    // array
            { 0.0, 2.0, 0.0 },    // sorting
            { 0.5, 1.0, 0.0 },    // array, after a sorted result
            { 0.0, 0.0, 0.0 },    // empty, sorting
            { 1.0, 0.0, -1.0 },   // array, cancels exactly
            { 0.0, 1.0, 1.0 },    // array, after a cancelled result
            { 0.0, 3.0, 0.0 } };  // sorting

        // With rows, the outer vectors are the rows of a and the inner ones
        // the rows of b. With columns, they are the columns of b and of a.
        for (String kind : new String[] { "row", "column" })
        {
            final boolean rows = kind.equals( "row" );
            final Matrix a = rows ? createKind( kind, 7, 3 )
                : createKind( kind, 64, 3 );
            final Matrix b = rows ? createKind( kind, 3, 64 )
                : createKind( kind, 3, 7 );
            for (int i = 0; i < 7; i++)
            {
                for (int k = 0; k < 3; k++)
                {
                    if (outer[i][k] != 0.0)
                    {
                        (rows ? a : b).setElement(
                            rows ? i : k, rows ? k : i, outer[i][k] );
                    }
                }
            }
            for (int k = 0; k < 3; k++)
            {
                for (int j = 0; j < 64; j++)
                {
                    if (inner[k][j] != 0.0)
                    {
                        (rows ? b : a).setElement(
                            rows ? k : j, rows ? j : k, inner[k][j] );
                    }
                }
            }

            final Matrix product = a.times( b );
            final Matrix expected =
                new DenseMatrix( a ).times( new DenseMatrix( b ) );
            assertEquals( expected, product, 1e-10 );
            assertEquals( new SparseMatrix( expected ).getEntryCount(),
                product.getEntryCount() );
            final Vector cancelled =
                rows ? product.getRow( 4 ) : product.getColumn( 4 );
            assertEquals( 0, cancelled.getEntryCount() );
        }
    }

    /**
     * Creates an empty MTJ matrix of the given kind.
     *
     * @param   kind
     *      "row", "column" or "dense".
     * @param   numRows
     *      The number of rows.
     * @param   numColumns
     *      The number of columns.
     * @return
     *      The new matrix.
     */
    private static Matrix createKind(
        final String kind,
        final int numRows,
        final int numColumns)
    {
        if (kind.equals( "row" ))
        {
            return new SparseRowMatrix( numRows, numColumns );
        }
        else if (kind.equals( "column" ))
        {
            return new SparseColumnMatrix( numRows, numColumns );
        }
        else
        {
            return new DenseMatrix( numRows, numColumns );
        }
    }

    /**
     * Sets random elements of a matrix to random nonzero values.
     *
     * @param   matrix
     *      The matrix to fill.
     * @param   density
     *      The probability that each element is set.
     * @param   random
     *      The random number generator to use.
     */
    private static void fillSparse(
        final Matrix matrix,
        final double density,
        final java.util.Random random)
    {
        for (int i = 0; i < matrix.getNumRows(); i++)
        {
            for (int j = 0; j < matrix.getNumColumns(); j++)
            {
                if (random.nextDouble() < density)
                {
                    matrix.setElement( i, j, random.nextDouble() + 0.5 );
                }
            }
        }
    }

    /**
     * Test of sparseSolve
     */
    public void testSolveSparseVector()
    {
        System.out.println( "solveSparseVector" );
        
        
        double prob = 0.2;
        
        int M = 100;
        int N = 100;
        
        AbstractSparseMatrix A = this.createMatrix( M, N );
        SparseVector x = new SparseVector( N );
        int nA = 0;
        int nx = 0;
        for( int i = 0; i < M; i++ )
        {
            for( int j = 0; j < N; j++ )
            {
                if( RANDOM.nextDouble() < prob )
                {
                    nA++;
                    A.setElement( i, j, RANDOM.nextDouble() );
                }
                
                if( i == 0 )
                {
                    if( RANDOM.nextDouble() < prob )
                    {
                        nx++;
                        x.setElement( j, RANDOM.nextDouble() );
                    }
                }
            }            
            
        }
                
        SparseVector b = A.times( x );
        System.out.printf( "Solving (%d,%d -> %d) = (%d -> %d)\n", M, N, nA, N, nx );
        System.out.flush();
        
        DenseMatrix Ad = new DenseMatrix( A );
        Vector xdhat = Ad.solve( b );
        
        SparseVector xhat = A.solve( b );
        Vector bhat = A.times( xdhat );
        

        
        assertEquals( b, bhat, 1e-5 );
        
        
    }
    
    public void testIsSparse()
    {
        Matrix m1 = this.createRandom();
        assertTrue(m1.isSparse());
        assertTrue(m1.isSparse());
        assertTrue(this.createRandom().isSparse());
        assertTrue(this.createMatrix(m1.getNumRows(), m1.getNumColumns()).isSparse());
    }
    
}
