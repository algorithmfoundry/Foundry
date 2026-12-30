/*
 * File:                SparseVector.java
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

import gov.sandia.cognition.collection.ArrayUtil;
import gov.sandia.cognition.math.MutableDouble;
import gov.sandia.cognition.math.matrix.SparseVectorFactory;
import gov.sandia.cognition.math.UnivariateScalarFunction;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorEntry;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;

/**
 * A vector that stores only some of its elements, the rest being zero, and
 * relies on MTJ's SparseVector. It may also store zeros, which compact()
 * removes. Adding a sparse vector in place stores no new zeros, but may keep
 * ones that were already stored. It has fast traversal by skipping the
 * elements it does not store, but has slow indexing.
 *
 * @author Kevin R. Dixon
 * @since  1.0
 */
public class SparseVector 
    extends AbstractMTJVector
{
    /**
     * Creates a new instance of SparseVector with no initial size.
     *
     * @param numDimensions Maximum number of entries in the SparseVector.
     */
    protected SparseVector(
        final int numDimensions)
    {
        this(numDimensions, 0);
    }
    
    /**
     * Creates a new instance of SparseVector with a specified initial size.
     * 
     * @param numDimensions Maximum number of entries in the SparseVector.
     * @param initialNonZeros Initial size of the SparseVector.
     */
    protected SparseVector(
        final int numDimensions,
        final int initialNonZeros)
    {
        this(new no.uib.cipr.matrix.sparse.SparseVector( 
            numDimensions, initialNonZeros));
    }
    
    /**
     * Creates a new copy of SparseVector.
     *
     * @param internalVector Internal MTJ-based vector to set into this.
     */
    protected SparseVector(
        final no.uib.cipr.matrix.sparse.SparseVector internalVector)
    {
        super(internalVector);
    }

    /**
     * Creates a new copy of SparseVector.
     *
     * @param vector Vector to copy into this, will not be modified.
     */
    protected SparseVector(
        final Vector vector)
    {
        this(vector.getDimensionality());
        
        for ( VectorEntry e : vector )
        {
            double value = e.getValue();
            if ( value != 0.0 )
            {
                this.setElement(e.getIndex(), value);
            }
        }
    }

    @Override
    public int getEntryCount()
    {
        return this.getInternalVector().getUsed();
    }
    
    /**
     * Gets the number of elements used inside the sparse vector, equals the
     * allocation size of the vector.
     *
     * @return The number of nonzero elements in the SparseVector.
     */
    @Deprecated
    public int getNumElementsUsed()
    {
        return this.getInternalVector().getUsed();
    }

    @Override
    public void set(
        final int index,
        final double value)
    {
        this.setElement(index, value);
    }

    @Override
    public void setElement(
        final int index,
        final double value)
    {
        // Only set a value in a SparseVector if it's different than what's
        // in there already!
        // (This is to prevent us from adding zeros into the SparseVector
        // unnecessarily)
        if (value == 0.0)
        {
            final double existing = this.getElement(index);
            if (existing != 0.0)
            {
                super.setElement(index, value);
            }
        }
        else
        {
            super.setElement(index, value);
        }
    }

    @Override
    public void increment(
        final int index,
        final double value)
    {
        // Do not store a zero for an element that is not already stored.
        if (value != 0.0 || this.getElement(index) != 0.0)
        {
            super.increment(index, value);
        }
    }
    
    @Override
    public Vector plus(
        final Vector other)
    {
        if (other.isSparse())
        {
            return super.plus(other);
        }
        else
        {
            // The sum with a dense vector is dense.
            final Vector result = this.cloneDense();
            result.plusEquals(other);
            return result;
        }
    }

    @Override
    public Vector minus(
        final Vector other)
    {
        if (other.isSparse())
        {
            return super.minus(other);
        }
        else
        {
            // The difference from a dense vector is dense.
            final Vector result = this.cloneDense();
            result.minusEquals(other);
            return result;
        }
    }

    @Override
    public Vector times(
        final AbstractMTJMatrix matrix)
    {
        if (matrix instanceof DenseMatrix)
        {
            // MTJ's general multiply looks up every element of this vector.
            // Instead, visit only the stored elements.
            this.assertDimensionalityEquals(matrix.getNumRows());
            final DenseVector result = new DenseVector(matrix.getNumColumns());
            timesInto(this.getInternalVector(),
                ((DenseMatrix) matrix).getInternalMatrix(), result.getArray());
            return result;
        }
        else if (matrix instanceof SparseRowMatrix)
        {
            // The product is the sum, over the stored elements x of this
            // vector, of x times the matching row.
            this.assertDimensionalityEquals(matrix.getNumRows());
            final no.uib.cipr.matrix.sparse.SparseVector sparse =
                this.getInternalVector();
            return new SparseVector(AbstractSparseMatrix.weightedSum(
                Arrays.copyOf(sparse.getRawData(), sparse.getUsed()),
                ((SparseRowMatrix) matrix).getInternalRowsStoredBy(sparse),
                matrix.getNumColumns()));
        }
        else if (matrix instanceof SparseColumnMatrix)
        {
            // Each element of the product is this vector times a column, over
            // the indices both store. They come in index order, so storing
            // only the nonzero ones adds each to the end.
            this.assertDimensionalityEquals(matrix.getNumRows());
            final no.uib.cipr.matrix.sparse.FlexCompColMatrix columns =
                ((SparseColumnMatrix) matrix).getInternalMatrix();
            final SparseVector result = new SparseVector(
                matrix.getNumColumns());
            for (int j = 0; j < matrix.getNumColumns(); j++)
            {
                final double value = intersectionDotProduct(
                    this.getInternalVector(), columns.getColumn(j));
                if (value != 0.0)
                {
                    result.getInternalVector().set(j, value);
                }
            }
            return result;
        }
        else if (matrix instanceof DiagonalMatrixMTJ)
        {
            // A diagonal matrix gives the same product from either side.
            return ((DiagonalMatrixMTJ) matrix).times(this);
        }
        else
        {
            return super.times(matrix);
        }
    }

    /**
     * Takes the dot product of two MTJ sparse vectors over the intersection
     * of their stored indices, so an element that only one of them stores
     * gives no term. (MTJ's
     * own dot product counts the elements the second vector does not store
     * as zeros, which turns a NaN in the first vector into a NaN product.)
     * It walks the vector with fewer stored elements and uses a galloping
     * search through the other, which costs about as much as a merge when
     * the two are alike, and far less when one stores many more elements.
     *
     * @param   first
     *      The first vector.
     * @param   second
     *      The second vector, with the same dimensionality.
     * @return
     *      The dot product of the stored elements.
     */
    protected static double intersectionDotProduct(
        final no.uib.cipr.matrix.sparse.SparseVector first,
        final no.uib.cipr.matrix.sparse.SparseVector second)
    {
        final boolean firstIsSmaller = first.getUsed() <= second.getUsed();
        final no.uib.cipr.matrix.sparse.SparseVector small =
            firstIsSmaller ? first : second;
        final no.uib.cipr.matrix.sparse.SparseVector large =
            firstIsSmaller ? second : first;
        final int[] smallIndices = small.getRawIndex();
        final double[] smallValues = small.getRawData();
        final int smallUsed = small.getUsed();
        final int[] largeIndices = large.getRawIndex();
        final double[] largeValues = large.getRawData();
        final int largeUsed = large.getUsed();
        double result = 0.0;
        int from = 0;
        for (int p = 0; p < smallUsed && from < largeUsed; p++)
        {
            final int position = ArrayUtil.gallopingSearch(
                largeIndices, from, largeUsed, smallIndices[p]);
            if (position >= 0)
            {
                result += smallValues[p] * largeValues[position];
                from = position + 1;
            }
            else
            {
                // Not stored in the large vector. Continue from where it
                // would go.
                from = -position - 1;
            }
        }
        return result;
    }

    /**
     * Creates the sum of an MTJ sparse vector and a scaled one: first +
     * scaleFactor * second. It merges their stored elements in index order
     * and stores only the nonzero sums.
     *
     * @param   first
     *      The first vector.
     * @param   scaleFactor
     *      The scale factor to multiply the second vector by.
     * @param   second
     *      The second vector, with the same dimensionality.
     * @param   secondStart
     *      The position of the first stored element of the second vector to
     *      add. The ones before it are left out.
     * @return
     *      A new sparse vector of the nonzero sums.
     */
    protected static no.uib.cipr.matrix.sparse.SparseVector createScaledSum(
        final no.uib.cipr.matrix.sparse.SparseVector first,
        final double scaleFactor,
        final no.uib.cipr.matrix.sparse.SparseVector second,
        final int secondStart)
    {
        final int[] firstIndices = first.getRawIndex();
        final double[] firstValues = first.getRawData();
        final int firstUsed = first.getUsed();
        final int[] secondIndices = second.getRawIndex();
        final double[] secondValues = second.getRawData();
        final int secondUsed = second.getUsed();

        // Shared indices leave zeros at the end, which wrapAndCompact removes.
        final int capacity = firstUsed + secondUsed - secondStart;
        final int[] indices = new int[capacity];
        final double[] values = new double[capacity];
        int p = 0;
        int q = secondStart;
        for (int r = 0; p < firstUsed || q < secondUsed; r++)
        {
            // A vector that has run out has no index left to be the lowest.
            final int firstIndex =
                p < firstUsed ? firstIndices[p] : Integer.MAX_VALUE;
            final int secondIndex =
                q < secondUsed ? secondIndices[q] : Integer.MAX_VALUE;
            indices[r] = Math.min(firstIndex, secondIndex);
            if (firstIndex <= secondIndex)
            {
                // The first vector stores this index.
                values[r] = firstValues[p];
                p++;
            }
            if (secondIndex <= firstIndex)
            {
                // The second vector stores this index, maybe as well.
                values[r] += scaleFactor * secondValues[q];
                q++;
            }
        }
        return wrapAndCompact(first.size(), indices, values);
    }

    /**
     * Wraps index and value arrays in an MTJ sparse vector without copying
     * them, removing any zero values, which stored zeros or cancellation can
     * leave.
     *
     * @param   size
     *      The dimensionality of the vector.
     * @param   indices
     *      The indices, distinct and in increasing order. The vector keeps
     *      this array.
     * @param   values
     *      The values, the same length as indices. The vector keeps this
     *      array.
     * @return
     *      The sparse vector of the nonzero values.
     */
    protected static no.uib.cipr.matrix.sparse.SparseVector wrapAndCompact(
        final int size,
        final int[] indices,
        final double[] values)
    {
        final no.uib.cipr.matrix.sparse.SparseVector result =
            new no.uib.cipr.matrix.sparse.SparseVector(
                size, indices, values, false);
        if (ArrayUtil.countNonZeros(values) < values.length)
        {
            result.compact();
        }
        return result;
    }

    /**
     * Adds a scaled MTJ sparse vector into an array: result[i] += scale times
     * element i, for each stored element i of the vector.
     *
     * @param   scale
     *      The scale to multiply the vector by.
     * @param   vector
     *      The sparse vector.
     * @param   result
     *      The array to add into. Its length must be at least the
     *      dimensionality of the vector.
     */
    protected static void scaledPlusInto(
        final double scale,
        final no.uib.cipr.matrix.sparse.SparseVector vector,
        final double[] result)
    {
        final int[] indices = vector.getRawIndex();
        final double[] values = vector.getRawData();
        final int used = vector.getUsed();
        for (int p = 0; p < used; p++)
        {
            result[indices[p]] += scale * values[p];
        }
    }

    /**
     * Multiplies an MTJ sparse vector by an MTJ dense matrix, visiting only
     * the stored elements of the vector.
     *
     * @param   vector
     *      The sparse vector. Its dimensionality must be the number of rows
     *      of the matrix.
     * @param   matrix
     *      The dense matrix.
     * @param   result
     *      The array to put the product in. Its length must be the number of
     *      columns of the matrix.
     */
    protected static void timesInto(
        final no.uib.cipr.matrix.sparse.SparseVector vector,
        final no.uib.cipr.matrix.DenseMatrix matrix,
        final double[] result)
    {
        final int[] indices = vector.getRawIndex();
        final double[] values = vector.getRawData();
        final int used = vector.getUsed();
        final double[] data = matrix.getData();
        final int rowCount = matrix.numRows();
        for (int j = 0; j < result.length; j++)
        {
            // The dense matrix stores its columns one after another.
            final int offset = j * rowCount;
            double sum = 0.0;
            for (int p = 0; p < used; p++)
            {
                sum += values[p] * data[offset + indices[p]];
            }
            result[j] = sum;
        }
    }

    @Override
    protected no.uib.cipr.matrix.sparse.SparseVector getInternalVector()
    {
        return (no.uib.cipr.matrix.sparse.SparseVector) 
            super.getInternalVector();
    }

    @Override
    protected void setInternalVector(
        final no.uib.cipr.matrix.Vector internalVector)
    {
        // Force it to be sparse.
        this.setInternalVector((no.uib.cipr.matrix.sparse.SparseVector) internalVector);
    }
    
    /**
     * Setter for the internal MTJ vector.
     *
     * @param internalVector Internal MTJ-based vector.
     */
    protected void setInternalVector(
        final no.uib.cipr.matrix.sparse.SparseVector internalVector)
    {
        super.setInternalVector(internalVector);
    }

    @Override
    public double dotProduct(
        final AbstractMTJVector other)
    {
        if (other instanceof SparseVector)
        {
            // MTJ's dot would count the elements the other vector does not
            // store as zeros, so a NaN here would meet one and give NaN, but
            // only in this order. Use the elements both store.
            this.assertSameDimensionality(other);
            return intersectionDotProduct(this.getInternalVector(),
                ((SparseVector) other).getInternalVector());
        }
        else
        {
            // MTJ's dot with a dense vector visits only the stored elements
            // of this one.
            return super.dotProduct(other);
        }
    }

    @Override
    public void scaleEquals(
        final double scaleFactor)
    {
        if (scaleFactor != 0.0)
        {
            super.scaleEquals(scaleFactor);
            return;
        }

        // MTJ would clear every element, but NaN and infinities times zero are
        // NaN. Multiply them all, then remove the zeros.
        final no.uib.cipr.matrix.sparse.SparseVector internal =
            this.getInternalVector();
        final double[] values = internal.getRawData();
        final int used = internal.getUsed();
        for (int i = 0; i < used; i++)
        {
            values[i] *= scaleFactor;
        }
        internal.compact();
    }

    @Override
    public void scaledPlusEquals(
        final double scaleFactor,
        final AbstractMTJVector other)
    {
        if (!(other instanceof SparseVector) || scaleFactor == 0.0)
        {
            // MTJ adds a dense vector, and leaves this one as it is when the
            // scale factor is zero.
            super.scaledPlusEquals(scaleFactor, other);
            return;
        }

        // Add in place up to the first index this vector does not store, then
        // merge the rest, since MTJ would shift the stored elements for each
        // new index. Keep the same MTJ vector, because a matrix row or column
        // can share it.
        this.assertSameDimensionality(other);
        final no.uib.cipr.matrix.sparse.SparseVector internal =
            this.getInternalVector();
        final no.uib.cipr.matrix.sparse.SparseVector otherInternal =
            ((SparseVector) other).getInternalVector();
        final double[] values = internal.getRawData();
        boolean hasZero = false;
        int from = 0;
        for (int p = 0; p < otherInternal.getUsed(); p++)
        {
            final int position = ArrayUtil.gallopingSearch(
                internal.getRawIndex(), from, internal.getUsed(),
                otherInternal.getRawIndex()[p]);
            if (position < 0)
            {
                // This vector does not store the index, so merge from here.
                internal.set(createScaledSum(
                    internal, scaleFactor, otherInternal, p));
                return;
            }
            values[position] += scaleFactor * otherInternal.getRawData()[p];
            hasZero |= values[position] == 0.0;
            from = position + 1;
        }
        if (hasZero)
        {
            internal.compact();
        }
        // else - Every sum is nonzero, so there is nothing to remove.
    }

    @Override
    public void dotTimesEquals(
        final Vector other)
    {
        if (!(other instanceof SparseVector))
        {
            // Multiply each stored element by the other vector's element.
            super.dotTimesEquals(other);
            return;
        }

        this.assertSameDimensionality(other);
        intersectionDotTimesEquals(this.getInternalVector(),
            ((SparseVector) other).getInternalVector());
    }

    /**
     * Multiplies each stored element of an MTJ sparse vector by the element of
     * another one, and removes the zeros. An element the other vector does not
     * store gives zero, even for NaN.
     *
     * @param   internal
     *      The vector to change.
     * @param   otherInternal
     *      The vector to multiply by, with the same dimensionality.
     */
    protected static void intersectionDotTimesEquals(
        final no.uib.cipr.matrix.sparse.SparseVector internal,
        final no.uib.cipr.matrix.sparse.SparseVector otherInternal)
    {
        final double[] values = internal.getRawData();
        int from = 0;
        for (int p = 0; p < internal.getUsed(); p++)
        {
            final int position = ArrayUtil.gallopingSearch(
                otherInternal.getRawIndex(), from, otherInternal.getUsed(),
                internal.getRawIndex()[p]);
            values[p] = position >= 0
                ? values[p] * otherInternal.getRawData()[position] : 0.0;
            from = position >= 0 ? position : -position - 1;
        }
        internal.compact();
    }

    @Override
    public double euclideanDistanceSquared(
        final Vector other )
    {
        if (other instanceof DenseVector)
        {
            // The difference would be a new dense vector, so walk the two
            // together instead.
            this.assertSameDimensionality(other);
            final double[] otherArray = ((DenseVector) other).getArray();
            final MutableDouble result = new MutableDouble();
            this.forEachElement((
                final int index,
                final double value) ->
            {
                final double difference = value - otherArray[index];
                result.value += difference * difference;
            });
            return result.value;
        }
        else
        {
            // The difference of two sparse vectors is sparse.
            return this.minus( other ).norm2Squared();
        }
    }

    @Override
    public SparseRowMatrix outerProduct(
        final AbstractMTJVector other)
    {  
        int numRows = this.getDimensionality();
        int numColumns = other.getDimensionality();
        SparseRowMatrix result = new SparseRowMatrix(numRows, numColumns);
        
        for ( VectorEntry e : this )
        {
            int i = e.getIndex();
            
            for ( VectorEntry o : other )
            {
                int j = o.getIndex();
                
                result.setElement(i, j, e.getValue() * o.getValue());
            }
        }
        
        return result;
    }

    @Override
    public int hashCode()
    {
        // AbstractVector.hashCode looks up every element, which is a binary
        // search for each. It skips the zeros, so walking only the stored
        // elements, in index order, gives the same hash code.
        final no.uib.cipr.matrix.sparse.SparseVector internal =
            this.getInternalVector();
        final int[] indices = internal.getRawIndex();
        final double[] values = internal.getRawData();
        final int used = internal.getUsed();
        int result = 7 + internal.size();
        for (int p = 0; p < used; p++)
        {
            final double value = values[p];
            if (value != 0.0)
            {
                // The same formula as AbstractVector.hashCode.
                result = (47 * result + indices[p]) ^ Double.hashCode(value);
            }
            // else - A stored zero, which AbstractVector.hashCode skips.
        }
        return result;
    }

    /**
     * Prints the SparseVector in "Index: Value" format.
     *
     * @return String containing the representation of the SparseVector
     */
    @Override
    public String toString()
    {
        final StringBuffer result = new StringBuffer();
        
        for ( VectorEntry e : this )
        {
            result.append("(" + e.getIndex() + "): " + e.getValue() + "\n");
        }
        
        return result.toString();
    }


    /**
     * Compacts the SparseVector, getting rid of any zero'ed elements.
     */
    public void compact()
    {
        this.getInternalVector().compact();
    }

    @Override
    public SparseVector stack(
        final Vector other)
    {
        int d1 = this.getDimensionality();
        int d2 = other.getDimensionality();
        
        SparseVector stacked = new SparseVector(d1 + d2);
        for ( VectorEntry e : this )
        {
            stacked.setElement(e.getIndex(), e.getValue());
        }
        
        for ( VectorEntry e : other )
        {
            stacked.setElement(d1 + e.getIndex(), e.getValue());
        }
        
        return stacked;
    }
    
    @Override
    public void transformNonZerosEquals(
        final UnivariateScalarFunction function)
    {
        final no.uib.cipr.matrix.sparse.SparseVector internal = this.getInternalVector();
        
        final double[] values = internal.getRawData();
        final int used = internal.getUsed();
        for (int i = 0; i < used; i++)
        {
            final double value = values[i];
            if (value != 0.0)
            {
                values[i] = function.evaluate(value);
            }
        }
    }

    @Override
    public void transformNonZerosEquals(
        final IndexValueTransform function)
    {
        final no.uib.cipr.matrix.sparse.SparseVector internal = this.getInternalVector();
        
        final int[] indices = internal.getRawIndex();
        final double[] values = internal.getRawData();
        final int used = internal.getUsed();
        for (int i = 0; i < used; i++)
        {
            final double value = values[i];
            if (value != 0.0)
            {
                values[i] = function.transform(indices[i], value);
            }
        }
    }
    
    @Override
    public void forEachElement(
        final IndexValueConsumer consumer)
    {
        // This is an optimized version of the method so that it doesn't end
        // up doing a d * log(nnz) cost to iterate, even though it is a dense
        // method.
        final no.uib.cipr.matrix.sparse.SparseVector internal = 
            this.getInternalVector();
        
        final int[] indices = internal.getRawIndex();
        final double[] values = internal.getRawData();
        final int used = internal.getUsed();
        final int dimensionality = internal.size();
        
        int i = 0;
        int index = 0;
        while (i < used && index < dimensionality)
        {
            final double value;
            if (index < indices[i])
            {
                // Index is for a missing (zero) value.
                value = 0.0;
            }
            else
            {
                // Get the value at the sparse index.
                value = values[i];
                i++;
            }
            
            consumer.consume(index, value);
            index++;
        }
        
        // Passed the last used element fill in the rest in zeros.
        while (index < dimensionality)
        {
            consumer.consume(index, 0.0);
            index++;
        }
    }

    @Override
    public void forEachEntry(
        final IndexValueConsumer consumer)
    {
        final no.uib.cipr.matrix.sparse.SparseVector internal = this.getInternalVector();
        
        final int[] indices = internal.getRawIndex();
        final double[] values = internal.getRawData();
        final int used = internal.getUsed();
        for (int i = 0; i < used; i++)
        {
            consumer.consume(indices[i], values[i]);
        }
    }
    
    @Override
    public void forEachNonZero(
        final IndexValueConsumer consumer)
    {
        final no.uib.cipr.matrix.sparse.SparseVector internal = this.getInternalVector();
        
        final int[] indices = internal.getRawIndex();
        final double[] values = internal.getRawData();
        final int used = internal.getUsed();
        for (int i = 0; i < used; i++)
        {
            final double value = values[i];
            if (value != 0.0)
            {
                consumer.consume(indices[i], value);
            }
        }
    }
    
    @Override
    public boolean isSparse()
    {
        return true;
    }
    
    @Override
    public double sum()
    {
        final no.uib.cipr.matrix.sparse.SparseVector internal =
            this.getInternalVector();
        final double[] values = internal.getRawData();
        final int used = internal.getUsed();
        double result = 0.0;
        for (int i = 0; i < used; i++)
        {
            result += values[i];
        }
        return result;
    }

    @Override
    public double getMinValue()
    {
        final no.uib.cipr.matrix.sparse.SparseVector internal =
            this.getInternalVector();
        final double[] values = internal.getRawData();
        final int used = internal.getUsed();

        // An unstored element contributes zero.
        double min = used < this.getDimensionality()
            ? 0.0 : Double.POSITIVE_INFINITY;
        for (int i = 0; i < used; i++)
        {
            final double value = values[i];
            if (value < min)
            {
                min = value;
            }
        }
        return min;
    }

    @Override
    public double getMaxValue()
    {
        final no.uib.cipr.matrix.sparse.SparseVector internal =
            this.getInternalVector();
        final double[] values = internal.getRawData();
        final int used = internal.getUsed();

        // An unstored element contributes zero.
        double max = used < this.getDimensionality()
            ? 0.0 : Double.NEGATIVE_INFINITY;
        for (int i = 0; i < used; i++)
        {
            final double value = values[i];
            if (value > max)
            {
                max = value;
            }
        }
        return max;
    }

    @Override
    public int countNonZeros()
    {
        final no.uib.cipr.matrix.sparse.SparseVector internal =
            this.getInternalVector();
        final double[] values = internal.getRawData();
        final int used = internal.getUsed();
        int result = 0;
        for (int i = 0; i < used; i++)
        {
            if (values[i] != 0.0)
            {
                result++;
            }
        }
        return result;
    }
    
    /**
     * This method provides custom serialization for the class since the MTJ
     * class does not implement Serializable.
     *
     * @param out The ObjectOutputStream to write this object to.
     * @throws java.io.IOException If there is an error with the stream.
     */
    private void writeObject(
        ObjectOutputStream out) 
        throws IOException 
    {

        // First compact the SparseVector
        this.compact();

        // Do the default stuff.
        out.defaultWriteObject();
        
        // Get all the data to write.
        int dimensionality = this.getDimensionality();
        int[] index = this.getInternalVector().getIndex();
        double[] data = this.getInternalVector().getData();
        
        // Manually serialize the super class.
        out.writeObject( dimensionality );
        out.writeObject( index );
        out.writeObject( data );
    }
    
    @Override
    public SparseVectorFactory<?> getVectorFactory()
    {
        return SparseVectorFactoryMTJ.INSTANCE;
    }
    
    /**
     * This method provides custom deserialization for the class since the MTJ
     * class does not implement Serializable.
     *
     * @param in The ObjectInputStream to read the object from.
     * @throws java.io.IOException If there is an error reading the object.
     * @throws java.lang.ClassNotFoundException If a class cannot be found.
     */
    private void readObject(
        ObjectInputStream in) 
        throws IOException, ClassNotFoundException 
    {
        // First do the default stuff.
        in.defaultReadObject();
        
        // Next read in the data.
        int dimensionality = (Integer) in.readObject();
        int[] index = (int[]) in.readObject();
        double[] data = (double[]) in.readObject();
        
        // Set the internal vector.
        boolean deepCopy = false;
        this.setInternalVector( 
            new no.uib.cipr.matrix.sparse.SparseVector(
                dimensionality, index, data, deepCopy));

        this.compact();
    }

    @Override
    public SparseVector subVector(
        final int minIndex,
        final int maxIndex)
    {
        int M = maxIndex - minIndex + 1;
        SparseVector subvector = new SparseVector( M );
        for( int i = 0; i < M; i++ )
        {
            double value = this.getElement(i + minIndex);
            if( value != 0.0 )
            {
                subvector.setElement( i, value );
            }
        }
        
        return subvector;
    }

}
