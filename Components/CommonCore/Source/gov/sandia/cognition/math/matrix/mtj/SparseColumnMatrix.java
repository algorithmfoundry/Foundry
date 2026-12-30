/*
 * File:                SparseColumnMatrix.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright April 11, 2006, Sandia Corporation.  Under the terms of Contract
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
import java.util.Arrays;
import no.uib.cipr.matrix.sparse.FlexCompColMatrix;

/**
 * A sparse matrix, represented as a collection of sparse column vectors. 
 * Generally, this is the slowest sparse matrix for premultiplying against
 * a vector.
 *
 * @author Kevin R. Dixon
 * @since  1.0
 */
public class SparseColumnMatrix
    extends AbstractSparseMatrix
{

    /**
     * Creates a new empty instance of SparseColumnMatrix.
     * 
     * @param numRows Number of rows in the matrix.
     * @param numColumns Number of columns in the matrix.
     */
    protected SparseColumnMatrix(
        int numRows,
        int numColumns )
    {
        this( new no.uib.cipr.matrix.sparse.FlexCompColMatrix(
            numRows, numColumns ) );


        ArgumentChecker.assertIsNonNegative("numRows", numRows);
        ArgumentChecker.assertIsNonNegative("numColumns", numColumns);

    }

    /**
     * Copy constructor for SparseColumnMatrix matrices.
     * 
     * @param matrix Matrix from which to copy the internal MTJ matrix.
     */
    protected SparseColumnMatrix(
        SparseColumnMatrix matrix )
    {
        this( matrix.copyInternalMatrix() );
    }

    /**
     * Copy constructor for general matrices, copies over nonzero values.
     * 
     * @param matrix Matrix from which to copy the nonzero elements into this.
     */
    protected SparseColumnMatrix(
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
     * Creates a SparseColumnMatrix based on the appropriate MTJ matrix,
     * does NOT create a copy of internalMatrix.
     * 
     * @param internalMatrix New internal matrix for this, no copy made.
     */
    protected SparseColumnMatrix(
        FlexCompColMatrix internalMatrix )
    {
        super( internalMatrix );
    }

    @Override
    public FlexCompColMatrix getInternalMatrix()
    {
        return (FlexCompColMatrix) super.getInternalMatrix();
    }

    @Override
    protected FlexCompColMatrix copyInternalMatrix()
    {
        // MTJ's copy inserts the nonzeros one at a time and drops stored
        // zeros, so copy whole columns instead.
        final FlexCompColMatrix internal = this.getInternalMatrix();
        final int columnCount = internal.numColumns();
        final FlexCompColMatrix result =
            new FlexCompColMatrix( internal.numRows(), columnCount );
        for (int j = 0; j < columnCount; j++)
        {
            result.setColumn( j, internal.getColumn( j ).copy() );
        }
        return result;
    }

    public SparseColumnMatrix times(
        final AbstractMTJMatrix matrix )
    {
        this.assertMultiplicationDimensions( matrix );
        if (matrix instanceof DiagonalMatrixMTJ)
        {
            // MTJ's general multiply also uses the zeros off the diagonal.
            final SparseColumnMatrix scaled = (SparseColumnMatrix) this.clone();
            scaled.scaleColumnsEquals(
                ((DiagonalMatrixMTJ) matrix).getDiagonal() );
            return scaled;
        }

        final SparseColumnMatrix result = new SparseColumnMatrix(
            this.getNumRows(), matrix.getNumColumns() );
        if (matrix instanceof AbstractSparseMatrix)
        {
            // Multiply column by column, visiting only the stored entries. A
            // matrix stored by row is copied by column first.
            SparseColumnMatrix right;
            if (matrix instanceof SparseColumnMatrix)
            {
                right = (SparseColumnMatrix) matrix;
            }
            else
            {
                right = new SparseColumnMatrix(
                    matrix.getNumRows(), matrix.getNumColumns() );
                copyStoredEntries( matrix.getInternalMatrix(),
                    right.getInternalMatrix() );
            }
            final no.uib.cipr.matrix.sparse.SparseVector[] columns =
                sparseVectorProducts( right.getInternalColumns(),
                    this.getInternalColumns(), result.getNumRows() );
            for (int j = 0; j < columns.length; j++)
            {
                result.getInternalMatrix().setColumn( j, columns[j] );
            }
        }
        else if (matrix instanceof DenseMatrix)
        {
            // Column j of the product is the sum, over the elements d of
            // column j of the dense matrix, of d times the matching column of
            // this matrix. One array is reused for each column's product.
            final double[] data =
                ((DenseMatrix) matrix).getInternalMatrix().getData();
            final no.uib.cipr.matrix.sparse.SparseVector[] columns =
                this.getInternalColumns();
            final double[] columnProduct = new double[result.getNumRows()];
            for (int j = 0; j < result.getNumColumns(); j++)
            {
                Arrays.fill( columnProduct, 0.0 );
                for (int k = 0; k < columns.length; k++)
                {
                    // The dense matrix stores its columns one after another.
                    // Every element is stored, so zeros take part too.
                    final double weight = data[j * columns.length + k];
                    SparseVector.scaledPlusInto(
                        weight, columns[k], columnProduct );
                }
                result.getInternalMatrix().setColumn( j,
                    SparseVectorFactoryMTJ.INSTANCE.copyArray(
                        columnProduct ).getInternalVector() );
            }
        }
        else
        {
            // The general multiply stores every result entry, zeros included,
            // so remove the zeros.
            this.getInternalMatrix().mult( matrix.getInternalMatrix(),
                result.getInternalMatrix() );
            result.compact();
        }
        return result;
    }

    @Override
    public SparseVector times(
        final AbstractMTJVector vector )
    {
        // The product is the sum, over the stored elements x of the vector,
        // of x times the matching column. A sparse vector needs only its own
        // columns; a dense vector stores every element.
        vector.assertDimensionalityEquals( this.getNumColumns() );
        if (vector instanceof SparseVector)
        {
            final no.uib.cipr.matrix.sparse.SparseVector sparse =
                ((SparseVector) vector).getInternalVector();
            return new SparseVector( weightedSum(
                Arrays.copyOf( sparse.getRawData(), sparse.getUsed() ),
                this.getInternalColumnsStoredBy( sparse ),
                this.getNumRows() ) );
        }
        else
        {
            return new SparseVector( weightedSum(
                vector instanceof DenseVector
                    ? ((DenseVector) vector).getArray() : vector.toArray(),
                this.getInternalColumns(), this.getNumRows() ) );
        }
    }

    /**
     * Gets the MTJ vectors that store the columns of this matrix. They are
     * not copies, so changing one changes this matrix, but the array that
     * holds them is new, so replacing an element of it does not.
     *
     * @return
     *      The columns of this matrix.
     */
    protected no.uib.cipr.matrix.sparse.SparseVector[] getInternalColumns()
    {
        final no.uib.cipr.matrix.sparse.SparseVector[] columns =
            new no.uib.cipr.matrix.sparse.SparseVector[this.getNumColumns()];
        for (int i = 0; i < columns.length; i++)
        {
            columns[i] = this.getInternalMatrix().getColumn( i );
        }
        return columns;
    }

    /**
     * Gets the MTJ vectors that store the columns of this matrix at the
     * indices a sparse vector stores, in the same order. Like
     * getInternalColumns, they are not copies, but the array that holds them
     * is new.
     *
     * @param   selector
     *      The sparse vector whose stored indices pick the columns.
     * @return
     *      The selected columns of this matrix.
     */
    protected no.uib.cipr.matrix.sparse.SparseVector[]
        getInternalColumnsStoredBy(
        final no.uib.cipr.matrix.sparse.SparseVector selector)
    {
        final int[] indices = selector.getRawIndex();
        final no.uib.cipr.matrix.sparse.SparseVector[] result =
            new no.uib.cipr.matrix.sparse.SparseVector[selector.getUsed()];
        for (int p = 0; p < result.length; p++)
        {
            result[p] = this.getInternalMatrix().getColumn( indices[p] );
        }
        return result;
    }

    public SparseColumnMatrix getSubMatrix(
        int minRow,
        int maxRow,
        int minColumn,
        int maxColumn )
    {
        ArgumentChecker.assertIsAtLeast("maxRow", maxRow, minRow);
        ArgumentChecker.assertIsAtLeast("maxColumn", maxColumn, minColumn);
        int numRows = maxRow - minRow + 1;
        int numColumns = maxColumn - minColumn + 1;
        SparseColumnMatrix submatrix =
            new SparseColumnMatrix( numRows, numColumns );

        this.getSubMatrixInto(
            minRow, maxRow, minColumn, maxColumn, submatrix );
        return submatrix;
    }

    /**
     * Gets the specified column of the matrix, using MTJ's internal routine
     * to speed things up 
     *
     * @param columnIndex
     *          zero-based column index 
     * @return SparseVector with the same dimensions as this has rows
     */
    @Override
    public SparseVector getColumn(
        int columnIndex )
    {
        return new SparseVector(
            this.getInternalMatrix().getColumn( columnIndex ) );
    }

    /**
     * Sets the column of the matrix using the given SparseVector, using MTJ's
     * internal routine to speed things up 
     *
     * @param columnIndex Zero-based column index.
     * @param columnVector SparseVector containing the elements to replace in 
     *        this.
     */
    public void setColumn(
        int columnIndex,
        SparseVector columnVector )
    {
        this.getInternalMatrix().setColumn(
            columnIndex, columnVector.getInternalVector() );
    }

    @Override
    public void scaledPlusEquals(
        final double scaleFactor,
        final AbstractMTJMatrix other )
    {
        if (other instanceof SparseColumnMatrix)
        {
            // Add the matching columns, since MTJ would search for each element
            // and shift the ones after it to insert it.
            this.assertSameDimensions( other );
            final SparseColumnMatrix sparse = (SparseColumnMatrix) other;
            for (int j = 0; j < this.getNumColumns(); j++)
            {
                this.getColumn( j ).scaledPlusEquals(
                    scaleFactor, sparse.getColumn( j ) );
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
        return isSymmetric( this.getInternalColumns(), effectiveZero );
    }

    @Override
    public void forEachElement(
        final RowColumnValueConsumer consumer )
    {
        for (int j = 0; j < this.getNumColumns(); j++)
        {
            final int columnIndex = j;
            this.getColumn( j ).forEachElement( (
                final int rowIndex,
                final double value) ->
                consumer.consume( rowIndex, columnIndex, value ) );
        }
    }

    @Override
    public void forEachEntry(
        final RowColumnValueConsumer consumer )
    {
        for (int j = 0; j < this.getNumColumns(); j++)
        {
            final int columnIndex = j;
            this.getColumn( j ).forEachEntry( (
                final int rowIndex,
                final double value) ->
                consumer.consume( rowIndex, columnIndex, value ) );
        }
    }

    @Override
    public void forEachElementByColumn(
        final RowColumnValueConsumer consumer )
    {
        this.forEachElement( consumer );
    }

    @Override
    public void dotTimesEquals(
        final AbstractMTJMatrix matrix )
    {
        if (matrix instanceof SparseColumnMatrix)
        {
            // Walk the matching columns together, rather than searching for
            // each element.
            this.assertSameDimensions( matrix );
            final FlexCompColMatrix internal = this.getInternalMatrix();
            final FlexCompColMatrix other =
                ((SparseColumnMatrix) matrix).getInternalMatrix();
            for (int j = 0; j < this.getNumColumns(); j++)
            {
                SparseVector.intersectionDotTimesEquals(
                    internal.getColumn( j ), other.getColumn( j ) );
            }
        }
        else
        {
            super.dotTimesEquals( matrix );
        }
    }

    public SparseRowMatrix transpose()
    {
        SparseRowMatrix result = new SparseRowMatrix(
            this.getNumColumns(), this.getNumRows() );
        this.transposeInto( result );
        return result;
    }

    public void compact()
    {
        this.getInternalMatrix().compact();
    }

    @Override
    public int getEntryCount()
    {
        final FlexCompColMatrix m = this.getInternalMatrix();
        final int columnCount = this.getNumColumns();
        int result = 0;
        for (int i = 0; i < columnCount; i++)
        {
            result += m.getColumn(i).getUsed();
        }
        return result;
    }
    
    /**
     * Custom deserialization is needed.
     *
     * @param in The ObjectInputStream to deseralize from.
     * @throws java.io.IOException If there is an error with the stream.
     * @throws java.lang.ClassNotFoundException If a class used by this one 
     *         cannot be found.
     */
    private void readObject(
        ObjectInputStream in )
        throws IOException, ClassNotFoundException
    {
        // Do the default stuff.
        in.defaultReadObject();

        // Read the meta-data.
        int numRows = in.readInt();
        int numCols = in.readInt();

        // Set the internal matrix.
        this.setInternalMatrix( new FlexCompColMatrix( numRows, numCols ) );

        // Read the rows.
        for (int i = 0; i < numCols; i++)
        {
            SparseVector col = (SparseVector) in.readObject();
            this.setColumn( i, col );
        }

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
        out.defaultWriteObject();

        int numRows = this.getNumRows();
        int numCols = this.getNumColumns();
        out.writeInt( numRows );
        out.writeInt( numCols );
        for (int i = 0; i < numCols; i++)
        {
            out.writeObject( this.getColumn( i ) );
        }
    }
    
    @Override
    public MatrixFactory<?> getMatrixFactory()
    {
        return SparseMatrixFactoryMTJ.INSTANCE;
    }

}
