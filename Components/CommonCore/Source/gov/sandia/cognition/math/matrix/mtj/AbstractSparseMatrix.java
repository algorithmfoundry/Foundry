/*
 * File:                AbstractSparseMatrix.java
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

import gov.sandia.cognition.collection.ArrayUtil;
import gov.sandia.cognition.math.MathUtil;
import gov.sandia.cognition.math.OperationNotConvergedException;
import java.text.NumberFormat;
import java.util.function.DoubleFunction;
import java.util.Arrays;
import no.uib.cipr.matrix.sparse.QMR;

/**
 * Implements some generic operations that any sparse-matrix representation
 * must do.
 * <p>
 * Products with a sparse matrix or vector use its stored entries, including
 * any stored zeros, and never its entries that are not stored. A dense matrix
 * or vector stores every element. So a stored zero times NaN gives NaN, while
 * an entry that is not stored gives no term at all, whichever way the
 * matrices are stored. Results store only their nonzero entries. Use
 * compact() to remove stored zeros.
 *
 * @author Kevin R. Dixon
 * @since  1.0
 *
 */
public abstract class AbstractSparseMatrix
    extends AbstractMTJMatrix
{

    /**
     * Creates a new instance of AbstractSparseMatrix using the given MTJ matrix
     * @param internalMatrix
     *          internal MTJ matrix to base this on
     */
    protected AbstractSparseMatrix(
        no.uib.cipr.matrix.Matrix internalMatrix )
    {
        super( internalMatrix );
    }

    /**
     * Compact the memory used by the matrix, getting rid of any zero elements
     */
    public abstract void compact();

    /**
     * Multiplies sparse vectors the way a sparse matrix multiply needs:
     * result i is the sum, over the stored entries (k, a) of outer vector i,
     * of a times inner vector k. Only stored entries are visited, and only
     * nonzero sums are stored. For C = A * B with row vectors, the outer
     * vectors are the rows of A, the inner vectors are the rows of B, and the
     * results are the rows of C. With column vectors, the outer vectors are
     * the columns of B, the inner vectors are the columns of A, and the
     * results are the columns of C.
     *
     * @param   outer
     *      The vectors whose entries say which inner vectors to add up, and
     *      with what weights.
     * @param   inner
     *      The vectors to add up. Their dimensionality must be resultSize.
     * @param   resultSize
     *      The dimensionality of the result vectors.
     * @return
     *      One result vector for each outer vector.
     */
    protected static no.uib.cipr.matrix.sparse.SparseVector[]
        sparseVectorProducts(
        final no.uib.cipr.matrix.sparse.SparseVector[] outer,
        final no.uib.cipr.matrix.sparse.SparseVector[] inner,
        final int resultSize)
    {
        long innerEntries = 0;
        for (final no.uib.cipr.matrix.sparse.SparseVector vector : inner)
        {
            innerEntries += vector.getUsed();
        }

        // Each result is summed into an array as long as the result vector
        // when scanning that array costs no more than sorting: sorting the
        // indices the result uses and looking each value up again both take
        // about log2(work) steps for each of the work's inner entries. The
        // array is used only when it is no longer than the entries the inner
        // vectors store, so its memory follows the input, whatever the order
        // of the results. Otherwise the result sorts, so its time and memory
        // follow its work instead of its size.
        final no.uib.cipr.matrix.sparse.SparseVector[] result =
            new no.uib.cipr.matrix.sparse.SparseVector[outer.length];
        double[] sums = null;
        int[] buffer = null;
        for (int i = 0; i < outer.length; i++)
        {
            final long work = workOf(outer[i], inner);
            final int levels = Long.SIZE - Long.numberOfLeadingZeros(work);
            final long sortCost = work * levels;
            final long lookupCost = work * levels;
            if (sortCost + lookupCost >= resultSize
                && resultSize <= innerEntries)
            {
                if (sums == null)
                {
                    sums = new double[resultSize];
                }
                result[i] = accumulateInArray(outer[i], inner, sums);
            }
            else
            {
                if (buffer == null || buffer.length < work)
                {
                    buffer = new int[(int) work];
                }
                result[i] = accumulateBySorting(
                    outer[i], inner, resultSize, buffer);
            }
        }
        return result;
    }

    /**
     * Counts the inner entries one sparse product visits.
     *
     * @param   outer
     *      The vector whose entries say which inner vectors to add up.
     * @param   inner
     *      The vectors to add up.
     * @return
     *      The number of entries the chosen inner vectors store.
     */
    private static long workOf(
        final no.uib.cipr.matrix.sparse.SparseVector outer,
        final no.uib.cipr.matrix.sparse.SparseVector[] inner)
    {
        final int[] indices = outer.getRawIndex();
        long result = 0;
        for (int p = 0; p < outer.getUsed(); p++)
        {
            result += inner[indices[p]].getUsed();
        }
        return result;
    }

    /**
     * Adds up sparse vectors with weights: the result is the sum, over p, of
     * weights[p] times vectors[p], storing only nonzero sums.
     *
     * @param   weights
     *      The weights. They are not changed, and the result does not share
     *      this array.
     * @param   vectors
     *      The vectors to add up, one for each weight. Their dimensionality
     *      must be size.
     * @param   size
     *      The dimensionality of the result.
     * @return
     *      The weighted sum.
     */
    protected static no.uib.cipr.matrix.sparse.SparseVector weightedSum(
        final double[] weights,
        final no.uib.cipr.matrix.sparse.SparseVector[] vectors,
        final int size)
    {
        final int[] positions = ArrayUtil.createRange(weights.length);
        final no.uib.cipr.matrix.sparse.SparseVector outer =
            new no.uib.cipr.matrix.sparse.SparseVector(
                positions.length, positions, weights, false);
        return sparseVectorProducts(
            new no.uib.cipr.matrix.sparse.SparseVector[] { outer }, vectors,
            size)[0];
    }

    /**
     * Computes one sparse product, as sparseVectorProducts describes, by
     * summing into an array as long as the result vector.
     *
     * @param   outer
     *      The vector whose entries say which inner vectors to add up.
     * @param   inner
     *      The vectors to add up.
     * @param   sums
     *      The sums, all zero, as long as the result vector. They are zero
     *      again when this returns.
     * @return
     *      The result vector.
     */
    private static no.uib.cipr.matrix.sparse.SparseVector accumulateInArray(
        final no.uib.cipr.matrix.sparse.SparseVector outer,
        final no.uib.cipr.matrix.sparse.SparseVector[] inner,
        final double[] sums)
    {
        final int[] indices = outer.getRawIndex();
        final double[] values = outer.getRawData();
        for (int p = 0; p < outer.getUsed(); p++)
        {
            SparseVector.scaledPlusInto(values[p], inner[indices[p]], sums);
        }
        final no.uib.cipr.matrix.sparse.SparseVector result =
            SparseVectorFactoryMTJ.INSTANCE.copyArray(sums)
                .getInternalVector();
        Arrays.fill(sums, 0.0);
        return result;
    }

    /**
     * Computes one sparse product, as sparseVectorProducts describes, by
     * sorting the indices the result vector uses and adding the values in.
     *
     * @param   outer
     *      The vector whose entries say which inner vectors to add up.
     * @param   inner
     *      The vectors to add up.
     * @param   resultSize
     *      The dimensionality of the result vector.
     * @param   buffer
     *      Space for the indices the result uses, at least as long as the
     *      number of inner entries this result visits.
     * @return
     *      The result vector.
     */
    private static no.uib.cipr.matrix.sparse.SparseVector accumulateBySorting(
        final no.uib.cipr.matrix.sparse.SparseVector outer,
        final no.uib.cipr.matrix.sparse.SparseVector[] inner,
        final int resultSize,
        final int[] buffer)
    {
        final int[] outerIndices = outer.getRawIndex();
        final double[] outerValues = outer.getRawData();
        final int outerUsed = outer.getUsed();
        int count = 0;
        for (int p = 0; p < outerUsed; p++)
        {
            final no.uib.cipr.matrix.sparse.SparseVector vector =
                inner[outerIndices[p]];
            System.arraycopy(vector.getRawIndex(), 0, buffer, count,
                vector.getUsed());
            count += vector.getUsed();
        }

        // Sort the indices and remove the repeats.
        Arrays.sort(buffer, 0, count);
        int unique = 0;
        for (int t = 0; t < count; t++)
        {
            if (unique == 0 || buffer[t] != buffer[unique - 1])
            {
                buffer[unique] = buffer[t];
                unique++;
            }
        }
        final int[] resultIndices = Arrays.copyOf(buffer, unique);
        final double[] resultValues = new double[unique];
        for (int p = 0; p < outerUsed; p++)
        {
            final double weight = outerValues[p];
            final no.uib.cipr.matrix.sparse.SparseVector vector =
                inner[outerIndices[p]];
            final int[] indices = vector.getRawIndex();
            final double[] values = vector.getRawData();
            final int used = vector.getUsed();
            int from = 0;
            for (int q = 0; q < used; q++)
            {
                // A vector's indices increase, so each search can start after
                // the last one found.
                final int position = Arrays.binarySearch(
                    resultIndices, from, unique, indices[q]);
                resultValues[position] += weight * values[q];
                from = position + 1;
            }
        }

        return SparseVector.wrapAndCompact(
            resultSize, resultIndices, resultValues);
    }

    @Override
    public void transformEntriesEquals(
        final RowColumnValueTransform function)
    {
        // An MTJ entry changes its value in place, without searching for it.
        for (final no.uib.cipr.matrix.MatrixEntry entry
            : this.getInternalMatrix())
        {
            entry.set(function.transform(
                entry.row(), entry.column(), entry.get()));
        }
    }

    /**
     * Multiplies each row of this matrix by its own scale, visiting only the
     * stored entries, and then removes any stored zeros. This is what
     * multiplying by a diagonal matrix on the left does.
     *
     * @param   scales
     *      The scale for each row. Its length must be the number of rows.
     * @since   4.1.0
     */
    protected void scaleRowsEquals(
        final double[] scales)
    {
        this.transformEntriesEquals((
            final int rowIndex,
            final int columnIndex,
            final double value) ->
            value * scales[rowIndex]);
        this.compact();
    }

    /**
     * Multiplies each column of this matrix by its own scale, visiting only
     * the stored entries, and then removes any stored zeros. This is what
     * multiplying by a diagonal matrix on the right does.
     *
     * @param   scales
     *      The scale for each column. Its length must be the number of
     *      columns.
     * @since   4.1.0
     */
    protected void scaleColumnsEquals(
        final double[] scales)
    {
        this.transformEntriesEquals((
            final int rowIndex,
            final int columnIndex,
            final double value) ->
            value * scales[columnIndex]);
        this.compact();
    }

    /**
     * Copies every stored entry of one MTJ matrix into another, including
     * stored zeros, which MTJ's own copying leaves out.
     *
     * @param   source
     *      The matrix to copy from.
     * @param   target
     *      The empty matrix to copy into, with the same dimensions.
     */
    protected static void copyStoredEntries(
        final no.uib.cipr.matrix.Matrix source,
        final no.uib.cipr.matrix.Matrix target)
    {
        for (final no.uib.cipr.matrix.MatrixEntry entry : source)
        {
            target.set(entry.row(), entry.column(), entry.get());
        }
    }

    /**
     * Multiplies this sparse matrix by a vector. The product stores only its
     * nonzero elements. SparseRowMatrix and SparseColumnMatrix override this
     * with faster versions. This one uses MTJ's general multiply and then
     * removes the zeros it stores.
     *
     * @param   vector
     *      The vector to multiply by. Its dimensionality must be the number of
     *      columns of this matrix.
     * @return
     *      The product of this matrix and the vector.
     */
    @Override
    public SparseVector times(
        final AbstractMTJVector vector )
    {
        final SparseVector result = new SparseVector( this.getNumRows() );
        this.timesInto( vector, result );
        result.compact();
        return result;
    }

    /**
     * Checks whether the matrix with the given rows is symmetric, visiting
     * only the stored elements. The columns of a matrix can be given instead,
     * since a matrix is symmetric when its transpose is.
     *
     * @param   vectors
     *      The rows of a square matrix.
     * @param   effectiveZero
     *      The largest difference between two elements that count as equal.
     * @return
     *      True if each element equals its transposed one.
     */
    protected static boolean isSymmetric(
        final no.uib.cipr.matrix.sparse.SparseVector[] vectors,
        final double effectiveZero )
    {
        // Row j is only searched for columns i in increasing order, so each
        // search continues from the position where the last one stopped.
        final int[] positions = new int[vectors.length];
        for (int i = 0; i < vectors.length; i++)
        {
            final int[] indices = vectors[i].getRawIndex();
            final double[] values = vectors[i].getRawData();
            final int used = vectors[i].getUsed();
            for (int p = 0; p < used; p++)
            {
                final int j = indices[p];
                final int position = ArrayUtil.gallopingSearch(
                    vectors[j].getRawIndex(), positions[j],
                    vectors[j].getUsed(), i);
                final double other = position >= 0
                    ? vectors[j].getRawData()[position] : 0.0;
                if (!MathUtil.equals( values[p], other, effectiveZero ))
                {
                    return false;
                }
                positions[j] = position >= 0 ? position : -position - 1;
            }
        }

        // When neither of two elements is stored, both are zero.
        return true;
    }

    @Override
    public void setElement(
        int rowIndex,
        int columnIndex,
        double value )
    {
        // Do not store a zero for an element that is not already stored.
        if (value != 0.0 || this.getElement( rowIndex, columnIndex ) != 0.0)
        {
            super.setElement( rowIndex, columnIndex, value );
        }
    }

    @Override
    public void increment(
        final int row,
        final int column,
        final double value )
    {
        // Do not store a zero for an element that is not already stored.
        if (value != 0.0 || this.getElement( row, column ) != 0.0)
        {
            super.increment( row, column, value );
        }
    }

    /**
     * This sparse-vector solver performs iterative solving for "x" in the
     * equation: this*x = b, and the AbstractSparseMatrix "this" can be
     * unstructured (e.g., asymmetric, indefinite, etc.)
     * @param b {@inheritDoc}
     * @return  {@inheritDoc}
     */
    @Override
    public SparseVector solve(
        final AbstractMTJVector b )
    {
        b.assertDimensionalityEquals( this.getNumRows() );

        int M = this.getNumRows();
        int N = this.getNumColumns();

        AbstractSparseMatrix Asquare;
        int S = Math.max( M, N );
        if (M != N)
        {
            Asquare = new SparseMatrix( S, S );
            Asquare.setSubMatrix( 0, 0, this );
        }
        else
        {
            Asquare = this;
        }

        AbstractMTJVector bsquare;
        if (S != M)
        {
            bsquare = new SparseVector( S );
            for (int i = 0; i < M; i++)
            {
                bsquare.setElement( i, b.getElement( i ) );
            }
        }
        else
        {
            bsquare = b;
        }

        SparseVector xsquare = new SparseVector( Asquare.getNumColumns() );

        QMR sparseSolver = new QMR( xsquare.getInternalVector() );
        try
        {
            sparseSolver.solve( Asquare.getInternalMatrix(), bsquare.getInternalVector(), xsquare.getInternalVector() );
        }
        catch (Exception ex)
        {
            throw new OperationNotConvergedException(ex);
        }

        SparseVector x;
        if (S != N)
        {
            x = new SparseVector( N );
            for (int i = 0; i < N; i++)
            {
                x.setElement( i, xsquare.getElement( i ) );
            }
        }
        else
        {
            x = xsquare;
        }

        return x;
    }

    public DenseMatrix pseudoInverse(
        double effectiveZero )
    {
        DenseMatrix Ainternal = new DenseMatrix( this );
        return Ainternal.pseudoInverse( effectiveZero );
    }

    /**
     * Creates a string in the "(Row,Column): value" for the nonzero elements
     * @return String representing the sparse matrix
     */
    @Override
    public String toString()
    {
        return this.toString( String::valueOf );
    }

    public String toString(
        final NumberFormat format)
    {
        return this.toString( (DoubleFunction<String>) format::format );
    }

    /**
     * Creates a string in the "(Row,Column): value" form for the stored
     * entries.
     *
     * @param   formatter
     *      The function that formats a value.
     * @return
     *      The string.
     */
    private String toString(
        final DoubleFunction<String> formatter)
    {
        final StringBuilder result = new StringBuilder( 100 );
        this.forEachEntry( (
            final int rowIndex,
            final int columnIndex,
            final double value) ->
        {
            result.append( "(" ).append( rowIndex ).append( "," )
                .append( columnIndex ).append( "): " )
                .append( formatter.apply( value ) ).append( "\n" );
        } );

        if (result.length() == 0)
        {
            result.append( "No nonzero entries" );
        }

        return result.toString();
    }

    public SparseVector getColumn(
        int columnIndex )
    {
        int M = this.getNumRows();
        SparseVector columnVector = new SparseVector( M );
        for (int i = 0; i < M; i++)
        {
            double value = this.getElement( i, columnIndex );
            if (value != 0.0)
            {
                columnVector.setElement( i, value );
            }
        }
        return columnVector;
    }

    public SparseVector getRow(
        int rowIndex )
    {
        int N = this.getNumColumns();
        SparseVector rowVector = new SparseVector( N );
        for (int j = 0; j < N; j++)
        {
            double value = this.getElement( rowIndex, j );
            if (value != 0.0)
            {
                rowVector.setElement( j, value );
            }
        }
        return rowVector;
    }

    @Override
    public boolean isSparse()
    {
        return true;
    }

}
