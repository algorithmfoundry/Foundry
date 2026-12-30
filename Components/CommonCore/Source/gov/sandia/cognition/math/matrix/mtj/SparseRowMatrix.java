/*
 * File:                SparseRowMatrix.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright February 21, 2006, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.math.matrix.mtj;

import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixEntry;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.util.ArgumentChecker;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import no.uib.cipr.matrix.sparse.FlexCompRowMatrix;

/**
 * A sparse matrix, represented as a collection of sparse row vectors. 
 * Generally, this is the fastest sparse matrix for premultiplying against
 * a vector.
 * 
 * @author Kevin R. Dixon
 * @since 1.0
 */
public class SparseRowMatrix
    extends AbstractSparseMatrix
{

    /**
     * Creates a new empty instance of SparseRowMatrix.
     * 
     * @param numRows Number of rows in the matrix.
     * @param numColumns Number of columns in the matrix.
     */
    protected SparseRowMatrix(
        int numRows,
        int numColumns )
    {
        this( new no.uib.cipr.matrix.sparse.FlexCompRowMatrix(
            numRows, numColumns ) );

        ArgumentChecker.assertIsNonNegative("numRows", numRows);
        ArgumentChecker.assertIsNonNegative("numColumns", numColumns);

    }

    /**
     * Copy constructor for SparseRowMatrix matrices
     * 
     * @param matrix Matrix from which to copy the internal MTJ matrix.
     */
    protected SparseRowMatrix(
        SparseRowMatrix matrix )
    {
        this( (FlexCompRowMatrix) matrix.getInternalMatrix().copy() );
    }

    /**
     * Copy constructor for general matrices, copies over nonzero values.
     * 
     * @param matrix Matrix from which to copy the nonzero elements into this.
     */
    protected SparseRowMatrix(
        Matrix matrix )
    {
        this( matrix.getNumRows(), matrix.getNumColumns() );

        for (MatrixEntry e : matrix)
        {
            double value = e.getValue();

            if (value != 0.0)
            {
                this.setElement( e.getRowIndex(), e.getColumnIndex(), value );
            }
        }
    }

    /**
     * Creates a SparseRowMatrix based on the appropriate MTJ matrix,
     * does NOT create a copy of internalMatrix.
     * 
     * @param internalMatrix New internal matrix for this, no copy made.
     */
    protected SparseRowMatrix(
        FlexCompRowMatrix internalMatrix )
    {
        super( internalMatrix );
    }

    @Override
    public FlexCompRowMatrix getInternalMatrix()
    {
        return (FlexCompRowMatrix) super.getInternalMatrix();
    }

    @Override
    public void scaledPlusEquals(
        final double scaleFactor,
        final AbstractMTJMatrix other )
    {
        if (other instanceof SparseRowMatrix)
        {
            // Add the matching rows, since MTJ would search for each element
            // and shift the ones after it to insert it.
            this.assertSameDimensions( other );
            final SparseRowMatrix sparse = (SparseRowMatrix) other;
            for (int i = 0; i < this.getNumRows(); i++)
            {
                this.getRow( i ).scaledPlusEquals(
                    scaleFactor, sparse.getRow( i ) );
            }
        }
        else
        {
            super.scaledPlusEquals( scaleFactor, other );
        }
    }

    @Override
    public boolean isSymmetric(
        final double effectiveZero )
    {
        this.assertIsSquare();
        return isSymmetric( this.getInternalRows(), effectiveZero );
    }

    @Override
    public void forEachElement(
        final RowColumnValueConsumer consumer )
    {
        for (int i = 0; i < this.getNumRows(); i++)
        {
            final int rowIndex = i;
            this.getRow( i ).forEachElement( (
                final int columnIndex,
                final double value) ->
                consumer.consume( rowIndex, columnIndex, value ) );
        }
    }

    @Override
    public void forEachEntry(
        final RowColumnValueConsumer consumer )
    {
        for (int i = 0; i < this.getNumRows(); i++)
        {
            final int rowIndex = i;
            this.getRow( i ).forEachEntry( (
                final int columnIndex,
                final double value) ->
                consumer.consume( rowIndex, columnIndex, value ) );
        }
    }

    @Override
    public void forEachElementByRow(
        final RowColumnValueConsumer consumer )
    {
        this.forEachElement( consumer );
    }

    @Override
    public void dotTimesEquals(
        final AbstractMTJMatrix matrix )
    {
        if (matrix instanceof SparseRowMatrix)
        {
            // Walk the matching rows together, rather than searching for each
            // element.
            this.assertSameDimensions( matrix );
            final FlexCompRowMatrix internal = this.getInternalMatrix();
            final FlexCompRowMatrix other =
                ((SparseRowMatrix) matrix).getInternalMatrix();
            for (int i = 0; i < this.getNumRows(); i++)
            {
                SparseVector.intersectionDotTimesEquals(
                    internal.getRow( i ), other.getRow( i ) );
            }
        }
        else
        {
            super.dotTimesEquals( matrix );
        }
    }

    public SparseColumnMatrix transpose()
    {
        SparseColumnMatrix result = new SparseColumnMatrix(
            this.getNumColumns(), this.getNumRows() );
        this.transposeInto( result );
        return result;
    }

    public SparseRowMatrix times(
        final AbstractMTJMatrix matrix )
    {
        this.assertMultiplicationDimensions( matrix );
        if (matrix instanceof DiagonalMatrixMTJ)
        {
            // MTJ's general multiply also uses the zeros off the diagonal.
            final SparseRowMatrix scaled = (SparseRowMatrix) this.clone();
            scaled.scaleColumnsEquals(
                ((DiagonalMatrixMTJ) matrix).getDiagonal() );
            return scaled;
        }

        final SparseRowMatrix result = new SparseRowMatrix(
            this.getNumRows(), matrix.getNumColumns() );
        if (matrix instanceof AbstractSparseMatrix)
        {
            // Multiply row by row, visiting only the stored entries. A matrix
            // stored by column is copied by row first.
            SparseRowMatrix right;
            if (matrix instanceof SparseRowMatrix)
            {
                right = (SparseRowMatrix) matrix;
            }
            else
            {
                right = new SparseRowMatrix(
                    matrix.getNumRows(), matrix.getNumColumns() );
                copyStoredEntries( matrix.getInternalMatrix(),
                    right.getInternalMatrix() );
            }
            final no.uib.cipr.matrix.sparse.SparseVector[] rows =
                sparseVectorProducts( this.getInternalRows(),
                    right.getInternalRows(), result.getNumColumns() );
            for (int i = 0; i < rows.length; i++)
            {
                result.getInternalMatrix().setRow( i, rows[i] );
            }
        }
        else if (matrix instanceof DenseMatrix)
        {
            // Multiply row by row, reusing one array for each row's product.
            final no.uib.cipr.matrix.DenseMatrix dense =
                ((DenseMatrix) matrix).getInternalMatrix();
            final double[] rowProduct = new double[result.getNumColumns()];
            for (int i = 0; i < result.getNumRows(); i++)
            {
                SparseVector.timesInto(
                    this.getInternalMatrix().getRow( i ), dense,
                    rowProduct );
                result.getInternalMatrix().setRow( i,
                    SparseVectorFactoryMTJ.INSTANCE.copyArray(
                        rowProduct ).getInternalVector() );
            }
        }
        else
        {
            // The general multiply stores every result entry, zeros included,
            // so remove the zeros.
            this.timesInto( matrix, result );
            result.compact();
        }
        return result;
    }

    @Override
    public SparseVector times(
        final AbstractMTJVector vector )
    {
        // Each element of the product is a row times the vector, over the
        // indices both store when the vector is sparse. They come in index
        // order, so storing only the nonzero ones adds each to the end.
        vector.assertDimensionalityEquals( this.getNumColumns() );
        final no.uib.cipr.matrix.Vector internal = vector.getInternalVector();
        final no.uib.cipr.matrix.sparse.SparseVector sparse =
            vector instanceof SparseVector
            ? ((SparseVector) vector).getInternalVector() : null;
        final SparseVector result = new SparseVector( this.getNumRows() );
        for (int i = 0; i < this.getNumRows(); i++)
        {
            final no.uib.cipr.matrix.sparse.SparseVector row =
                this.getInternalMatrix().getRow( i );
            final double value = sparse != null
                ? SparseVector.intersectionDotProduct( row, sparse )
                : row.dot( internal );
            if (value != 0.0)
            {
                result.getInternalVector().set( i, value );
            }
        }
        return result;
    }

    /**
     * Gets the MTJ vectors that store the rows of this matrix. They are not
     * copies, so changing one changes this matrix, but the array that holds
     * them is new, so replacing an element of it does not.
     *
     * @return
     *      The rows of this matrix.
     */
    protected no.uib.cipr.matrix.sparse.SparseVector[] getInternalRows()
    {
        final no.uib.cipr.matrix.sparse.SparseVector[] rows =
            new no.uib.cipr.matrix.sparse.SparseVector[this.getNumRows()];
        for (int i = 0; i < rows.length; i++)
        {
            rows[i] = this.getInternalMatrix().getRow( i );
        }
        return rows;
    }

    /**
     * Gets the MTJ vectors that store the rows of this matrix at the indices
     * a sparse vector stores, in the same order. Like getInternalRows, they
     * are not copies, but the array that holds them is new.
     *
     * @param   selector
     *      The sparse vector whose stored indices pick the rows.
     * @return
     *      The selected rows of this matrix.
     */
    protected no.uib.cipr.matrix.sparse.SparseVector[] getInternalRowsStoredBy(
        final no.uib.cipr.matrix.sparse.SparseVector selector)
    {
        final int[] indices = selector.getRawIndex();
        final no.uib.cipr.matrix.sparse.SparseVector[] result =
            new no.uib.cipr.matrix.sparse.SparseVector[selector.getUsed()];
        for (int p = 0; p < result.length; p++)
        {
            result[p] = this.getInternalMatrix().getRow( indices[p] );
        }
        return result;
    }

    public SparseRowMatrix getSubMatrix(
        int minRow,
        int maxRow,
        int minColumn,
        int maxColumn )
    {

        ArgumentChecker.assertIsAtLeast("maxRow", maxRow, minRow);
        ArgumentChecker.assertIsAtLeast("maxColumn", maxColumn, minColumn);
        int numRows = maxRow - minRow + 1;
        int numColumns = maxColumn - minColumn + 1;
        SparseRowMatrix submatrix = new SparseRowMatrix( numRows, numColumns );
        this.getSubMatrixInto(
            minRow, maxRow, minColumn, maxColumn, submatrix );
        return submatrix;
    }

    /**
     * Gets the specified row of the matrix, using MTJ's internal routine
     * to speed things up.
     *
     * @param rowIndex Zero-based row index.
     * @return SparseVector with the same dimensions as this has columns.
     */
    @Override
    public SparseVector getRow(
        int rowIndex )
    {
        return new SparseVector( this.getInternalMatrix().getRow( rowIndex ) );
    }

    /**
     * Sets the specified row of the matrix using rowVector, using MTJ's
     * internal routine to speed things up.
     *
     * @param rowIndex Zero-based row index.
     * @param rowVector SparseVector containing the elements to replace in 
     *        this.
     */
    public void setRow(
        int rowIndex,
        SparseVector rowVector )
    {
        this.getInternalMatrix().setRow(
            rowIndex, rowVector.getInternalVector() );
    }

    public void compact()
    {
        this.getInternalMatrix().compact();
    }

    @Override
    public int getEntryCount()
    {
        final FlexCompRowMatrix m = this.getInternalMatrix();
        final int rowCount = this.getNumRows();
        int result = 0;
        for (int i = 0; i < rowCount; i++)
        {
            result += m.getRow(i).getUsed();
        }
        return result;
    }

    /**
     * Custom deserialization is needed.
     *
     * @param in The ObjectInputStream to deserialize from.
     * @throws java.io.IOException If there is an error with the stream.
     * @throws java.lang.ClassNotFoundException If a class used by this one 
     *         cannot be found.
     */
    private void readObject(
        ObjectInputStream in )
        throws IOException, ClassNotFoundException
    {
        in.defaultReadObject();
        int numRows = in.readInt();
        int numCols = in.readInt();
        this.setInternalMatrix( new FlexCompRowMatrix( numRows, numCols ) );

        for (int i = 0; i < numRows; i++)
        {
            SparseVector row = (SparseVector) in.readObject();
            this.setRow( i, row );
        }

        this.compact();

    }


    /**
     * Custom serialization is needed.
     *
     * @param out The ObjectOutputStream to write this object to.
     * @throws java.io.IOException If there is an error writing to the stream.
     */
    private void writeObject(
        ObjectOutputStream out )
        throws IOException
    {

        this.compact();

        out.defaultWriteObject();

        int numRows = this.getNumRows();
        int numCols = this.getNumColumns();
        out.writeInt( numRows );
        out.writeInt( numCols );
        for (int i = 0; i < numRows; i++)
        {
            out.writeObject( this.getRow( i ) );
        }
    }

    @Override
    public MatrixFactory<?> getMatrixFactory()
    {
        return SparseMatrixFactoryMTJ.INSTANCE;
    }
    
}
