/*
 * File:            EqualsCheckerTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.testutil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.function.BiPredicate;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link EqualsChecker}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class EqualsCheckerTest
{
    /**
     * Test of check method, of class EqualsChecker, on correct objects.
     */
    @Test
    public void testCheck()
    {
        new EqualsChecker().check();
        new EqualsChecker()
            .addGroup("a", new String("a"))
            .addGroup("b")
            .addGroup(1, Integer.valueOf(1))
            .check();
        // Different classes can be equal.
        new EqualsChecker()
            .addGroup(new ArrayList<>(Arrays.asList(1, 2)),
                new LinkedList<>(Arrays.asList(1, 2)))
            .addGroup(new ArrayList<>(), new LinkedList<>())
            .check();
    }

    /**
     * Tests that check fails when the groups are wrong.
     */
    @Test
    public void testCheckWrongGroups()
    {
        assertFails(new EqualsChecker().addGroup("a", "b"));
        assertFails(new EqualsChecker().addGroup("a").addGroup("a"));
    }

    /**
     * Tests that check fails for each mistake an equals or hashCode method can
     * make.
     */
    @Test
    public void testCheckMistakes()
    {
        final BiPredicate<Example, Object> correct = (first, other) ->
            other instanceof Example && first.id == ((Example) other).id;
        new EqualsChecker()
            .addGroup(new Example(1, 5, correct), new Example(1, 5, correct))
            .addGroup(new Example(2, 5, correct))
            .check();

        // Different hash codes.
        assertFails(new EqualsChecker().addGroup(
            new Example(1, 5, correct), new Example(1, 6, correct)));
        // Equal to null.
        assertFails(new EqualsChecker().addGroup(new Example(1, 5,
            (first, other) -> other == null || first == other)));
        // Equal to an unrelated object.
        assertFails(new EqualsChecker().addGroup(new Example(1, 5,
            (first, other) -> other != null)));
        // Not equal to itself.
        assertFails(new EqualsChecker().addGroup(new Example(1, 5,
            (first, other) -> false)));
        // Only equal in one direction, in the same group and in different ones.
        final BiPredicate<Example, Object> oneWay = (first, other) ->
            other instanceof Example && first.id <= ((Example) other).id;
        assertFails(new EqualsChecker().addGroup(
            new Example(1, 5, oneWay), new Example(2, 5, oneWay)));
        assertFails(new EqualsChecker()
            .addGroup(new Example(2, 5, oneWay))
            .addGroup(new Example(1, 5, oneWay)));
    }

    /**
     * Asserts that a check fails.
     *
     * @param   checker
     *      The checker.
     */
    private static void assertFails(
        final EqualsChecker checker)
    {
        assertThrows(AssertionError.class, checker::check);
    }

    /** An object with a given equals method and hash code. */
    private static class Example
        extends Object
    {
        /** Identifies which objects are equal. */
        private final int id;

        /** The hash code. */
        private final int hash;

        /** The equals method. */
        private final BiPredicate<Example, Object> equals;

        /**
         * Creates a new {@code Example}.
         *
         * @param   id
         *      Identifies which objects are equal.
         * @param   hash
         *      The hash code.
         * @param   equals
         *      The equals method.
         */
        Example(
            final int id,
            final int hash,
            final BiPredicate<Example, Object> equals)
        {
            super();

            this.id = id;
            this.hash = hash;
            this.equals = equals;
        }

        @Override
        public boolean equals(
            final Object other)
        {
            return this.equals.test(this, other);
        }

        @Override
        public int hashCode()
        {
            return this.hash;
        }
    }

}
