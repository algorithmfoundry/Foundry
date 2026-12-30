/*
 * File:            EqualsChecker.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.testutil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

/**
 * Checks the equals and hashCode methods of some objects. Each group has
 * objects that should all be equal to each other and not equal to the objects
 * in any other group. For example:
 * <pre>
 * new EqualsChecker()
 *     .addGroup(DefaultPair.create("a", "b"), DefaultPair.create("a", "b"))
 *     .addGroup(DefaultPair.create("b", "a"))
 *     .check();
 * </pre>
 * It checks that the objects are equal in both directions, that equal objects
 * have the same hash code and that no object is equal to null or to an object
 * of an unrelated class. Put at least two different objects in a group, since
 * an object is nearly always equal to itself.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class EqualsChecker
    extends Object
{
    /** The groups of equal objects. */
    protected final List<List<Object>> groups;

    /**
     * Creates a new {@code EqualsChecker}.
     */
    public EqualsChecker()
    {
        super();

        this.groups = new ArrayList<>();
    }

    /**
     * Adds a group of objects that should be equal to each other and not to
     * the objects in any other group.
     *
     * @param   equalObjects
     *      The objects. Cannot contain null.
     * @return
     *      This checker.
     */
    public EqualsChecker addGroup(
        final Object... equalObjects)
    {
        this.groups.add(Arrays.asList(equalObjects));
        return this;
    }

    /**
     * Checks all of the objects against each other.
     */
    public void check()
    {
        for (final List<Object> group : this.groups)
        {
            for (final Object first : group)
            {
                assertFalse(first + " equals null", first.equals(null));
                assertFalse(first + " equals an unrelated object",
                    first.equals(new Object()));

                for (final List<Object> otherGroup : this.groups)
                {
                    for (final Object second : otherGroup)
                    {
                        checkPair(first, second, group == otherGroup);
                    }
                }
            }
        }
    }

    /**
     * Checks one object against another. The opposite direction is checked when
     * they are given in the other order.
     *
     * @param   first
     *      The first object.
     * @param   second
     *      The second object. May be the same object.
     * @param   expected
     *      True if they should be equal.
     */
    private static void checkPair(
        final Object first,
        final Object second,
        final boolean expected)
    {
        assertEquals(first + " equals " + second, expected,
            first.equals(second));
        if (expected)
        {
            assertEquals("hash codes of " + first + " and " + second,
                first.hashCode(), second.hashCode());
        }
    }

}
