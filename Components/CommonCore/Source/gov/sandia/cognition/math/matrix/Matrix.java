/*
 * File:                Matrix.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright April 12, 2006, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 * 
 */

package gov.sandia.cognition.math.matrix;

import gov.sandia.cognition.math.ComplexNumber;
import gov.sandia.cognition.math.MutableBoolean;
import gov.sandia.cognition.math.Ring;
import java.text.NumberFormat;
import java.util.Iterator;
import java.util.List;

/**
 * Defines the base functionality for all implementations of a Matrix
 *
 * @author Kevin R. Dixon
 * @since 1.0
 */
public interface Matrix
    extends java.lang.Iterable<MatrixEntry>, Ring<Matrix>, Vectorizable
{

    @Override
    public Matrix clone();

    /**
     * Gets an iterator over the entries of this matrix. It visits every entry
     * that is not zero, but may skip ones that are zero. Dense matrices visit
     * every entry, while sparse and diagonal matrices visit only the ones they
     * store, which can include zeros. The order depends on the type of matrix.
     * The iterator may return the same entry object each time with new values,
     * so do not keep an entry after moving to the next one.
     *
     * @return
     *      An iterator over the entries of this matrix.
     */
    @Override
    public Iterator<MatrixEntry> iterator();

    /**
     * Creates a dense copy of this matrix. It is always a new matrix, even if
     * this one is already dense.
     *
     * @return
     *      A new dense matrix with the same values.
     * @since   4.1.0
     */
    public Matrix cloneDense();

    /**
     * Creates a sparse copy of this matrix that stores only the nonzero
     * elements. It is always a new matrix, even if this one is already sparse.
     * Unlike {@code clone()}, it does not keep any zeros that are stored.
     *
     * @return
     *      A new sparse matrix with the same values.
     * @since   4.1.0
     */
    public Matrix cloneSparse();

    /**
     * Returns the number of rows in the Matrix 
     *
     * @return Number of rows in the Matrix
     */
    public int getNumRows();

    /**
     * Returns the number of columns in the Matrix 
     *
     * @return Number of columns in the Matrix
     */
    public int getNumColumns();
    
    /**
     * Gets the value of the element of the matrix at the zero-based row and
     * column indices. It throws an ArrayIndexOutOfBoundsException if either
     * index is out of range.
     * It is a convenience method for {@code getElement}.
     * 
     * @param   rowIndex
     *      The zero-based row index. Must be between 0 (inclusive) and the
     *      number of rows (exclusive).
     * @param   columnIndex
     *      The zero-based column index. Must be between 0 (inclusive) and the
     *      number of columns (exclusive).
     * @return 
     *      The value at the given row and column in the matrix.
     * @since   3.4.0
     */
    public double get(
        final int rowIndex,
        final int columnIndex);
    
    /**
     * Sets the value of the element of the matrix at the zero-based row and
     * column indices. It throws an ArrayIndexOutOfBoundsException if either
     * index is out of range.
     * It is a convenience method for {@code setElement}.
     * 
     * @param   rowIndex
     *      The zero-based row index. Must be between 0 (inclusive) and the
     *      number of rows (exclusive).
     * @param   columnIndex
     *      The zero-based column index. Must be between 0 (inclusive) and the
     *      number of columns (exclusive).
     * @param   value 
     *      The value to set at the given row and column in the matrix.
     * @since   3.4.0
     */
    public void set(
        final int rowIndex,
        final int columnIndex,
        final double value);

    /**
     * Gets the Matrix element at the specified zero-based indices
     * throws ArrayIndexOutOfBoundsException if either rowIndex or columnIndex
     * are less than 0, or greater than the number of rows (columns) minus one
     * ({@code 0 <= index <= num-1})
     * 
     * @param rowIndex Zero-based index into the Matrix
     * @param columnIndex Zero-based index into the Matrix
     * @return The value at rowIndex, columnIndex
     */
    public double getElement(
        int rowIndex,
        int columnIndex );

    /**
     * Sets the Matrix element at the specified zero-based indices
     * throws ArrayIndexOutOfBoundsException if either rowIndex or columnIndex
     * are less than 0, or greater than the number of rows (columns) minus one
     * ({@code 0 <= index <= num-1})
     * 
     * @param rowIndex Zero-based index into the rows of the Matrix
     * @param columnIndex Zero-based index into the columns of the Matrix
     * @param value Value to set at the specified index
     */
    public void setElement(
        int rowIndex,
        int columnIndex,
        double value );

    /**
     * Gets the embedded submatrix inside of the Matrix, specified by the
     * inclusive, zero-based indices such that the result matrix will have size
     * (maxRow-minRow+1) x (maxColum-minCcolumn+1)
     * 
     * 
     * @param  minRow Zero-based index into the rows of the Matrix, must be less 
     *        than or equal to maxRow
     * @param  maxRow Zero-based index into the rows of the Matrix, must be 
     *         greater than or equal to minRow
     * @param  minColumn Zero-based index into the rows of the Matrix, must be 
     *         less than or equal to maxColumn
     * @param  maxColumn Zero-based index into the rows of the Matrix, must be 
     *         greater than or equal to minColumn
     * @return the Matrix of dimension (maxRow-minRow+1)x(maxColumn-minColumn+1)
     */
    public Matrix getSubMatrix(
        int minRow,
        int maxRow,
        int minColumn,
        int maxColumn );

    /**
     * Sets the submatrix inside of the Matrix, specified by the zero-based 
     * indices.
     *
     * @param  minRow Zero-based index into the rows of the Matrix, must be less 
     *         than or equal to maxRow
     * @param  minColumn Zero-based index into the rows of the Matrix, must be 
     *         less than or equal to maxColumn
     * @param  submatrix Matrix containing the values to set at the specified 
     *         indices
     */
    public void setSubMatrix(
        int minRow,
        int minColumn,
        Matrix submatrix );

    /**
     * Determines if the matrix is symmetric.
     *
     * @return true if the matrix is symmetric, false otherwise
     */
    public boolean isSymmetric();

    /**
     * Determines if the matrix is effectively symmetric 
     *
     * @param effectiveZero
     *          tolerance to determine symmetry
     * @return true if effectively symmetric, false otherwise
     */
    public boolean isSymmetric(
        double effectiveZero );

    /**
     * Checks to see if the dimensions are the same between <code>this</code> 
     * and <code>otherMatrix</code>
     *
     * @param otherMatrix 
     *          matrix against which to check
     * @return true if 
     *         <code>this.getNumRows() == otherMatrix.getNumRows()</code> and 
     *         <code>this.getNumColumns() == otherMatrix.getNumColumns()</code>
     */
    public boolean checkSameDimensions(
        Matrix otherMatrix );

    /**
     * Throws a DimensionalityMismatchException if dimensions between this
     * and otherMatrix aren't the same 
     *
     * @param otherMatrix
     *          Matrix dimensions to compare to this
     */
    public void assertSameDimensions(
        Matrix otherMatrix );

    /**
     * Checks to see if the dimensions are appropriate for:
     * <code>this.times( postMultiplicationMatrix )</code>
     *
     * @param postMultiplicationMatrix
     *          matrix by which <code>this</code> is to be multiplied
     * @return true if <code>this.getNumColumns() ==
     *          postMultlicationMatrix.getNumColumns()</code>, false otherwise
     */
    public boolean checkMultiplicationDimensions(
        Matrix postMultiplicationMatrix );
    
    /**
     * Checks to see if the dimensions are appropriate for:
     * <code>this.times(postMultiplicationMatrix)</code>.
     *
     * @param postMultiplicationMatrix
     *          Matrix by which this is to be multiplied.
     */
    public void assertMultiplicationDimensions(
        final Matrix postMultiplicationMatrix);

    /**
     * Matrix multiplication of <code>this</code> and <code>matrix</code>,
     * operates like the "<code>*</code>" operator in Matlab
     * 
     * @param matrix <code>this.getNumColumns()==matrix.getNumRows()</code>
     * @return Matrix multiplication of <code>this</code> and
     *         <code>matrix</code>, will <code>this.getNumRows()</code> rows and
     *         <code>matrix.getNumColumns()</code> columns
     */
    public Matrix times(
        final Matrix matrix );

    /**
     * Returns the transpose of <code>this</code> 
     *
     * @return Matrix whose elements are equivalent to:
     *         <code>this.getElement(i, j) == this.transpose().getElement(j, i)
     *         </code> for any valid <code>i, j</code>.
     */
    public Matrix transpose();

    /**
     * Computes the full-blown inverse of <code>this</code>, which must be a
     * square matrix
     * 
     * @return Inverse of <code>this</code>, such that
     *         <code>this.times(this.inverse()) == this.inverse().times(this)
     *         == </code>identity matrix
     */
    public Matrix inverse();

    /**
     * Computes the effective pseudo-inverse of <code>this</code>, using a
     * rather expensive procedure (SVD)
     *
     * @return full singular-value pseudo-inverse of <code>this</code>
     */
    public Matrix pseudoInverse();

    /**
     * Computes the effective pseudo-inverse of <code>this</code>, using a
     * rather expensive procedure (SVD)
     *
     * @param effectiveZero
     *          effective zero to pass along to the SVD
     *
     * @return effective pseudo-inverse of <code>this</code>
     */
    public Matrix pseudoInverse(
        double effectiveZero );

    /**
     * Element-wise division of {@code this} by {@code other}. Note that if
     * {@code other} has zero elements the result will contain {@code NaN}
     * values.
     *
     * @param   other
     *      The other ring whose elements will divide into this one.
     * @return
     *      A new ring of equal size whose elements are equal to the
     *      corresponding element in {@code this} divided by the element in
     *      {@code other}.
     */
    public Matrix dotDivide(
        final Matrix other);

    /**
     * Inline element-wise division of {@code this} by {@code other}. Note
     * that if {@code other} has zero elements this will contain {@code NaN}
     * values.
     *
     * @param   other
     *      The other vector whose elements will divide into this one.
     */
    public void dotDivideEquals(
        final Matrix other);

    /**
     * Computes the natural logarithm of the determinant of <code>this</code>.
     * Very computationally intensive.  Please THINK LONG AND HARD before
     * invoking this method on sparse matrices, as they have to be converted
     * to a DenseMatrix first.
     * 
     * @return natural logarithm of the determinant of <code>this</code>
     */
    public ComplexNumber logDeterminant();

    /**
     * Computes the trace of <code>this</code>, which is the sum of the diagonal
     * elements. It is equivalent to the sum of the eigenvalues (which
     * is probably the most interesting result in all of algebra!).
     * 
     * @return trace of <code>this</code>
     */
    public double trace();

    /**
     * Computes the rank of <code>this</code>, which is the number of
     * linearly independent rows and columns in <code>this</code>.  Rank is
     * typically based on the SVD, which is a fairly computationally expensive
     * procedure and should be used carefully
     *
     * @return rank of <code>this</code>, equivalent to the number of linearly
     *         independent rows and columns in <code>this</code>
     */
    public int rank();

    /**
     * Computes the effective rank of <code>this</code>, which is the number of
     * linearly independent rows and columns in <code>this</code>.  Rank is
     * typically based on the SVD, which is a fairly computationally expensive
     * procedure and should be used carefully
     *
     * @param effectiveZero
     *          parameter to pass along to SVD to determine linear dependence
     *
     * @return rank of <code>this</code>, equivalent to the number of linearly
     *         indepenedent rows and columns in <code>this</code>
     */
    public int rank(
        double effectiveZero );

    /**
     * Compute the Frobenius norm of <code>this</code>, which is just a fancy
     * way of saying that I will square each element, add those up, and square
     * root the result.  This is probably the most intuitive of the matrix norms
     *
     * @return Frobenius norm of <code>this</code>
     */
    public double normFrobenius();
    
    /**
     * Compute the squared Frobenius norm of <code>this</code>, which is just a 
     * fancy way of saying that I will square each element and add those up.
     *
     * @return Frobenius norm of <code>this</code>
     */
    public double normFrobeniusSquared();

    /**
     * Determines if the matrix is square (numRows == numColumns) 
     *
     * @return true if square, false if nonsquare
     */
    public boolean isSquare();

    /**
     * Throws a DimensionalityMismatchException if this matrix is not square.
     *
     * @since   4.1.0
     */
    public void assertIsSquare();

    /**
     * Solves for "X" in the equation: this*X = B
     *
     * @param B Must satisfy this.getNumRows() == B.getNumRows();
     * @return X Matrix with dimensions (this.getNumColumns() x B.getNumColumns())
     */
    public Matrix solve(
        final Matrix B );

    /**
     * Solves for "x" in the equation: this*x = b
     *
     * @param b must satisfy this.getNumRows() == b.getDimensionality()
     * @return x Vector with dimensions (this.getNumColumns())
     */
    public Vector solve(
        final Vector b );

    /**
     * Formats the matrix as an identity matrix.  This does not have to be
     * square.
     */
    public void identity();

    /**
     * Returns the column vector from the equation
     * return = this * vector 
     *
     * @param vector
     *          Vector by which to post-multiply this, must have the
     *          same number of rows as this
     * @return Vector with the same dimensionality as the number of rows as
     *         this and vector
     */
    public Vector times(
        final Vector vector );

    /**
     * Returns true if this matrix has a potentially sparse underlying
     * structure. This can indicate that it is faster to only process the
     * non-zero elements rather than to do dense operations on it. Of course,
     * even with a sparse structure, there may be no zero elements or
     * conversely even with a non-sparse (dense) structure there may be many
     * zero elements.
     *
     * @return
     *      True if the matrix has a potentially sparse structure. Otherwise,
     *      false.
     */
    public boolean isSparse();
    
    /**
     * Gets the number of active entries in the matrix. Must be between 0
     * and the number of rows times the number of columns.
     * 
     * @return 
     *      The number of active entries in the matrix.
     */
    public int getEntryCount();

    /**
     * Determines if all of the elements in this matrix are finite, which means
     * that none of them are NaN or infinite. Only the entries that the matrix
     * stores are visited, since the others are zero.
     *
     * @return
     *      True if all of the elements are finite, including when there are
     *      none.
     * @since   4.1.0
     */
    public default boolean isAllFinite()
    {
        final MutableBoolean result = new MutableBoolean(true);
        this.forEachEntry((
            final int rowIndex,
            final int columnIndex,
            final double value) ->
        {
            if (!Double.isFinite(value))
            {
                result.value = false;
            }
        });
        return result.value;
    }

    /**
     * Determines if any of the elements in this matrix are NaN. To also find
     * infinite elements, use {@link #isAllFinite}. Only the entries that the
     * matrix stores are visited, since the others are zero.
     *
     * @return
     *      True if at least one of the elements is NaN.
     * @since   4.1.0
     */
    public default boolean hasNaN()
    {
        final MutableBoolean result = new MutableBoolean(false);
        this.forEachEntry((
            final int rowIndex,
            final int columnIndex,
            final double value) ->
        {
            if (Double.isNaN(value))
            {
                result.value = true;
            }
        });
        return result.value;
    }

    /**
     * Gets the specified column from the zero-based index and returns a
     * vector that corresponds to that column.
     *
     * @param columnIndex
     *          zero-based index into the matrix
     * @return Vector with elements equal to the number of rows in this
     */
    public Vector getColumn(
        int columnIndex );

    /**
     * Gets the specified row from the zero-based index and returns a vector
     * that corresponds to that column 
     *
     * @param rowIndex
     *          zero-based index into the matrix
     * @return Vector with elements equal to the number of columns in this
     */
    public Vector getRow(
        int rowIndex );

    /**
     * Sets the specified column from the given columnVector 
     *
     * @param columnIndex
     *          zero-based index into the matrix
     * @param columnVector
     *          vector to replace in this, must have same number of elements
     *          as this has rows
     */
    public void setColumn(
        int columnIndex,
        Vector columnVector );

    /**
     * Sets the specified row from the given rowVector
     *
     * @param rowIndex
     *          zero-based index into the matrix
     * @param rowVector 
     *          vector to replace in this, must have the same number of elements
     *          as this has columns
     */
    public void setRow(
        int rowIndex,
        Vector rowVector );

    /**
     * Returns a new vector containing the sum across the rows.
     *
     * @return
     *      A new vector containing the sum of the rows. Its dimensionality is
     *      equal to the number of columns.
     * @since   3.0
     */
    public Vector sumOfRows();

    /**
     * Returns a new vector containing the sum across the columns.
     *
     * @return
     *      A new vector containing the sum of the columns. Its dimensionality
     *      is equal to the number of rows.
     * @since   3.0
     */
    public Vector sumOfColumns();
    
    /**
     * Increments the value at the given position by 1.
     * 
     * @param   row
     *      The zero-based row index.
     * @param   column 
     *      The zero-based column index.
     */
    public void increment(
        final int row,
        final int column);
    
    /**
     * Increments the value at the given position by the given value.
     * 
     * @param   row
     *      The zero-based row index.
     * @param   column 
     *      The zero-based column index.
     * @param   value
     *      The value to add.
     */    
    public void increment(
        final int row,
        final int column,
        final double value);
    
    /**
     * Decrements the value at the given position by 1.
     * 
     * @param   row
     *      The zero-based row index.
     * @param   column 
     *      The zero-based column index.
     */
    public void decrement(
        final int row,
        final int column);
    
    /**
     * Decrements the value at the given position by the given value.
     * 
     * @param   row
     *      The zero-based row index.
     * @param   column 
     *      The zero-based column index.
     * @param   value
     *      The value to subtract.
     */    
    public void decrement(
        final int row,
        final int column,
        final double value);
    
    /**
     * uploads a matrix from a column-stacked vector of parameters, so that
     * v(k) = A(i,j) = A( k%M, k/M )
     *
     * @param parameters column-stacked version of this
     */
    @Override
    public void convertFromVector(
        Vector parameters );

    /**
     * Creates a column-stacked version of this, so that
     * v(k) = A(i,j) = v(j*M+i)
     *
     * @return column-stacked Vector representing this
     */
    @Override
    public Vector convertToVector();

    /**
     * Converts this matrix to a new array of array of doubles, in the same
     * order as they are in the matrix. The returned will be safe in that no
     * references are maintained by this class.
     *
     * @return
     *      This matrix as a dense array. The length of the first layer of
     *      the array will be equal to the number of rows and the second
     *      layer will be equal to the number of columns.
     */
    public double[][] toArray();
    
    /**
     * Returns a column-stacked view of this matrix as a list. This means that
     * v(k) = A(i,j) = v(j*M+i).
     * 
     * @return 
     *      The values in this matrix as a column-stacked list.
     */
    public List<Double> valuesAsList();

    @Override
    public String toString();

    /**
     * Converts the vector to a {@code String}, using the given formatter.
     *
     * @param   format The number format to use.
     * @return  The String representation of the Matrix.
     */
    public String toString(
        final NumberFormat format);
    
    /**
     * Gets a matrix factory, typically one associated with this type of matrix.
     * 
     * @return 
     *      A matrix factory.
     */
    public MatrixFactory<?> getMatrixFactory();

    /**
     * Applies the given function to each element in this matrix. This is a
     * dense operation that includes all values, even on a sparse matrix.
     *
     * @param   consumer
     *      The consumer for the elements. It is called for each element in the
     *      matrix, in any order. To choose the order, use forEachElementByRow
     *      or forEachElementByColumn. It must not change the matrix.
     * @since   4.1.0
     */
    public default void forEachElement(
        final RowColumnValueConsumer consumer)
    {
        this.forEachElementByRow(consumer);
    }

    /**
     * Applies the given function to each element in this matrix, row by row.
     * This is a dense operation that includes all values, even on a sparse
     * matrix. When the order doesn't matter, forEachElement can be faster.
     *
     * @param   consumer
     *      The consumer for the elements. It is called for each element in the
     *      matrix, row by row and in order by increasing column index
     *      within each row. It must not change the matrix.
     * @since   4.1.0
     */
    public default void forEachElementByRow(
        final RowColumnValueConsumer consumer)
    {
        final int numRows = this.getNumRows();
        final int numColumns = this.getNumColumns();
        for (int i = 0; i < numRows; i++)
        {
            for (int j = 0; j < numColumns; j++)
            {
                consumer.consume(i, j, this.getElement(i, j));
            }
        }
    }

    /**
     * Applies the given function to each element in this matrix, column by
     * column. This is a dense operation that includes all values, even on a
     * sparse matrix. When the order doesn't matter, forEachElement can be
     * faster.
     *
     * @param   consumer
     *      The consumer for the elements. It is called for each element in the
     *      matrix, column by column and in order by increasing row index
     *      within each column. It must not change the matrix.
     * @since   4.1.0
     */
    public default void forEachElementByColumn(
        final RowColumnValueConsumer consumer)
    {
        final int numRows = this.getNumRows();
        final int numColumns = this.getNumColumns();
        for (int j = 0; j < numColumns; j++)
        {
            for (int i = 0; i < numRows; i++)
            {
                consumer.consume(i, j, this.getElement(i, j));
            }
        }
    }

    /**
     * Applies the given function to each entry this matrix stores, which can
     * include zeros. A dense matrix stores every element, which is what the
     * default implementation assumes. This can be faster than looping over
     * the entries using an iterator.
     *
     * @param   consumer
     *      The consumer for the entries. It is called for each stored entry in
     *      the matrix, in any order. It must not change the matrix.
     * @since   4.1.0
     */
    public default void forEachEntry(
        final RowColumnValueConsumer consumer)
    {
        this.forEachElement(consumer);
    }

    /**
     * Applies the given function to each nonzero element in this matrix, which
     * includes NaN.
     *
     * @param   consumer
     *      The consumer for the nonzero elements. It is called for each nonzero
     *      element in the matrix, in any order. It must not change the matrix.
     * @since   4.1.0
     */
    public default void forEachNonZero(
        final RowColumnValueConsumer consumer)
    {
        this.forEachEntry((
            final int rowIndex,
            final int columnIndex,
            final double value) ->
        {
            if (value != 0.0)
            {
                consumer.consume(rowIndex, columnIndex, value);
            }
        });
    }

    /**
     * Applies the given function to each entry this matrix stores, which can
     * include zeros, and sets them to the result. Elements that are not
     * stored stay zero. A dense matrix stores every element. Entries that
     * become zero can stay stored.
     *
     * @param   function
     *      The function from row index, column index and value to the new
     *      value. It is called for each stored entry in the matrix, in any
     *      order. It must not change the matrix.
     * @since   4.1.0
     */
    public default void transformEntriesEquals(
        final RowColumnValueTransform function)
    {
        for (final MatrixEntry entry : this)
        {
            entry.setValue(function.transform(entry.getRowIndex(),
                entry.getColumnIndex(), entry.getValue()));
        }
    }

    /**
     * Applies the given function to each nonzero element in this matrix, which
     * includes NaN, and sets them to the result. Entries that become zero can
     * stay stored.
     *
     * @param   function
     *      The function from row index, column index and value to the new
     *      value. It is called for each nonzero element in the matrix, in any
     *      order. It must not change the matrix.
     * @since   4.1.0
     */
    public default void transformNonZerosEquals(
        final RowColumnValueTransform function)
    {
        this.transformEntriesEquals((
            final int rowIndex,
            final int columnIndex,
            final double value) ->
            value == 0.0 ? value
                : function.transform(rowIndex, columnIndex, value));
    }

    /**
     * Adds a scalar to each entry on the main diagonal, up to the smaller
     * of the row and column counts. Adding zero leaves storage unchanged.
     *
     * @param value Amount to add to each diagonal entry.
     * @since 4.1.0
     */
    public default void incrementDiagonal(
        final double value)
    {
        if (value == 0.0)
        {
            return;
        }
        final int count = Math.min(this.getNumRows(), this.getNumColumns());
        for (int i = 0; i < count; i++)
        {
            this.increment(i, i, value);
        }
    }

    /**
     * Adds a value to every element. For a sparse matrix this includes the
     * elements it does not store, so a nonzero value fills it in. A diagonal
     * matrix cannot store the result, so it throws an exception unless its
     * only element is on the diagonal. Adding zero leaves storage unchanged.
     *
     * @param   value
     *      The value to add to each element.
     * @since   4.1.0
     */
    public default void incrementAll(
        final double value)
    {
        if (value == 0.0)
        {
            return;
        }
        final int rowCount = this.getNumRows();
        final int columnCount = this.getNumColumns();
        for (int i = 0; i < rowCount; i++)
        {
            for (int j = 0; j < columnCount; j++)
            {
                this.increment(i, j, value);
            }
        }
    }

    /**
     * Subtracts a value from every element. For a sparse matrix this includes
     * the elements it does not store, so a nonzero value fills it in. A
     * diagonal matrix cannot store the result, so it throws an exception
     * unless its only element is on the diagonal. Subtracting zero leaves
     * storage unchanged.
     *
     * @param   value
     *      The value to subtract from each element.
     * @since   4.1.0
     */
    public default void decrementAll(
        final double value)
    {
        this.incrementAll(-value);
    }

    /**
     * Defines the functionality for a consumer of matrix elements, which are a
     * row index, a column index and a value. Typically this interface is used
     * in conjunction with the Matrix forEachEntry method.
     *
     * @since   4.1.0
     */
    @FunctionalInterface
    public interface RowColumnValueConsumer
    {

        /**
         * Consumes one element of the matrix.
         *
         * @param   rowIndex
         *      The row index. Cannot be negative.
         * @param   columnIndex
         *      The column index. Cannot be negative.
         * @param   value
         *      The value in the matrix at that row and column.
         */
        public void consume(
            final int rowIndex,
            final int columnIndex,
            final double value);

    }

    /**
     * Defines the functionality for a transform of matrix elements, which are
     * a row index, a column index and a value, to a new value. Typically this
     * interface is used in conjunction with the Matrix transformEntriesEquals
     * method.
     *
     * @since   4.1.0
     */
    @FunctionalInterface
    public interface RowColumnValueTransform
    {

        /**
         * Transforms one element of the matrix to a new value.
         *
         * @param   rowIndex
         *      The row index. Cannot be negative.
         * @param   columnIndex
         *      The column index. Cannot be negative.
         * @param   value
         *      The value in the matrix for that row and column.
         * @return
         *      The new value for that row and column.
         */
        public double transform(
            final int rowIndex,
            final int columnIndex,
            final double value);

    }

}
