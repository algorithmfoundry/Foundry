/*
 * File:            VectorIntersectionIterator.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2015 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix;

import gov.sandia.cognition.util.ArgumentChecker;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Implements an iterator that returns all entries that are non-zero in both
 * given vectors. Assumes both vectors' iterators yield entries in strictly
 * ascending index order. Zero entries (including explicit stored zeros) are
 * skipped; use stored-entry iteration instead when sparse products must visit
 * stored zeros.
 * <p>
 * For efficiency, the {@link TwoVectorEntry} instance returned by
 * {@link #next()} is reused across calls and mutated in place on each
 * subsequent call to {@link #next()} or {@link #remove()}. Callers should not
 * retain a reference to the returned entry across iterations.
 * <p>
 * Calling {@link #remove()} sets the values at the current index in both
 * underlying vectors to {@code 0.0} (which may leave explicit zero entries in
 * sparse vector implementations).
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class VectorIntersectionIterator
    extends Object
    implements Iterator<TwoVectorEntry>
{

    /** The iterator for the first vector. */
    protected final Iterator<VectorEntry> firstIterator;

    /** The iterator for the second vector. */
    protected final Iterator<VectorEntry> secondIterator;

    /** The internal entry data structure reused across calls to next(). */
    protected final TwoVectorEntry internalEntry;

    /** The current entry for the first iterator. */
    protected VectorEntry firstEntry;

    /** The current entry for the second iterator. */
    protected VectorEntry secondEntry;

    /**
     * Creates a new {@link VectorIntersectionIterator}.
     *
     * @param   first
     *      The first vector. Must not be null.
     * @param   second
     *      The second vector. Must not be null and must have the same
     *      dimensionality as {@code first}.
     * @throws  DimensionalityMismatchException
     *      If the two vectors do not have the same dimensionality.
     */
    public VectorIntersectionIterator(
        final Vector first,
        final Vector second)
    {
        ArgumentChecker.assertIsNotNull("first", first);
        ArgumentChecker.assertIsNotNull("second", second);
        first.assertSameDimensionality(second);
        this.firstIterator = first.iterator();
        this.secondIterator = second.iterator();
        this.internalEntry = new DefaultTwoVectorEntry(first, second, -1);
        this.firstEntry = VectorUtil.nextNonZeroOrNull(this.firstIterator);
        this.secondEntry = VectorUtil.nextNonZeroOrNull(this.secondIterator);
    }

    @Override
    public boolean hasNext()
    {
        // Try to find the first matching non-zero index in the two. Advance
        // the lowest index until the match is found. If an iterator runs out,
        // its entry will be null.
        while (this.firstEntry != null && this.secondEntry != null)
        {
            final int firstIndex = this.firstEntry.getIndex();
            final int secondIndex = this.secondEntry.getIndex();

            if (firstIndex < secondIndex)
            {
                // First iterator is behind; advance it to catch up.
                this.firstEntry =
                    VectorUtil.nextNonZeroOrNull(this.firstIterator);
            }
            else if (firstIndex > secondIndex)
            {
                // Second iterator is behind; advance it to catch up.
                this.secondEntry =
                    VectorUtil.nextNonZeroOrNull(this.secondIterator);
            }
            else
            {
                // Found a match.
                return true;
            }
        }

        // No match found.
        return false;
    }

    @Override
    public TwoVectorEntry next()
    {
        // Use hasNext to advance the entries to the next matching index.
        if (!this.hasNext())
        {
            // Mark the internal entry invalid before throwing.
            this.internalEntry.setIndex(-1);
            throw new NoSuchElementException();
        }

        // Update the state of the internal entry.
        this.internalEntry.setIndex(this.firstEntry.getIndex());

        // Advance both internal iterators beyond the current match.
        this.firstEntry = VectorUtil.nextNonZeroOrNull(this.firstIterator);
        this.secondEntry = VectorUtil.nextNonZeroOrNull(this.secondIterator);

        return this.internalEntry;
    }

    @Override
    public void remove()
    {
        if (this.internalEntry.getIndex() < 0)
        {
            // Indicates next() has not been called, was exhausted, or remove()
            // was already called for the current entry.
            throw new IllegalStateException("No current entry to remove.");
        }

        this.internalEntry.setFirstValue(0.0);
        this.internalEntry.setSecondValue(0.0);
        this.internalEntry.setIndex(-1);
    }

}
