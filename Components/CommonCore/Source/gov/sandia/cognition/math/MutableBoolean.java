/*
 * File:            MutableBoolean.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math;

import gov.sandia.cognition.util.AbstractCloneableSerializable;

/**
 * A mutable object containing a boolean. It is meant to be used for cases where
 * you may want to use a java.lang.Boolean but its value will be updated, such
 * as for a result that is set inside of a lambda.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 * @see     MutableInteger
 */
public class MutableBoolean
    extends AbstractCloneableSerializable
    implements Comparable<MutableBoolean>
{

    /** The value. Note: This is public just for performance reasons when
     *  people don't want to do the getter/setter for overhead reasons. */
    public boolean value;

    /**
     * Creates a {@code MutableBoolean} with an initial value of false.
     */
    public MutableBoolean()
    {
        this(false);
    }

    /**
     * Creates a {@code MutableBoolean} with the given value.
     *
     * @param   value
     *      The value to store in the object.
     */
    public MutableBoolean(
        final boolean value)
    {
        super();

        this.value = value;
    }

    /**
     * Creates a copy of a {@code MutableBoolean}.
     *
     * @param   other
     *      The other value.
     */
    public MutableBoolean(
        final MutableBoolean other)
    {
        this(other.value);
    }

    @Override
    public MutableBoolean clone()
    {
        return (MutableBoolean) super.clone();
    }

    @Override
    public boolean equals(
        final Object other)
    {
        return other instanceof MutableBoolean
            && this.equals(((MutableBoolean) other).value);
    }

    /**
     * Determines if this MutableBoolean's value is equal to a given boolean.
     *
     * @param   other
     *      A boolean.
     * @return
     *      True if the two values are equal and false otherwise.
     */
    public boolean equals(
        final boolean other)
    {
        return this.value == other;
    }

    @Override
    public int compareTo(
        final MutableBoolean other)
    {
        return Boolean.compare(this.value, other.value);
    }

    @Override
    public int hashCode()
    {
        return Boolean.hashCode(this.value);
    }

    @Override
    public String toString()
    {
        return Boolean.toString(this.value);
    }

    /**
     * Gets the value.
     *
     * @return
     *      The value.
     */
    public boolean getValue()
    {
        return this.value;
    }

    /**
     * Sets the value.
     *
     * @param   value
     *      The value.
     */
    public void setValue(
        final boolean value)
    {
        this.value = value;
    }

}
