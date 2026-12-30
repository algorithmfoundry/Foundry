/*
 * File:            CloneCheckerTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.testutil;

import gov.sandia.cognition.time.DefaultDuration;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import gov.sandia.cognition.util.ObjectUtil;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link CloneChecker}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class CloneCheckerTest
{
    /**
     * Test of check method, of class CloneChecker, on correct clones.
     */
    @Test
    public void testCheck()
    {
        CloneChecker.check(new Example(null));
        // Fields with only null and immutable values.
        final Example empty = new Example(null);
        empty.values = null;
        empty.parts = null;
        empty.partMap = null;
        CloneChecker.check(empty);
    }

    /**
     * Tests that check finds fields that are shared, even when they are private
     * or inherited or their getter returns a copy.
     */
    @Test
    public void testCheckShared()
    {
        assertFails("Example.values is shared",
            (original, clone) -> clone.values = original.values);
        assertFails("Example.parts is shared",
            (original, clone) -> clone.parts = original.parts);
        assertFails("Base.hidden is shared",
            (original, clone) -> clone.shareHidden(original));
    }

    /**
     * Tests that check finds values that differ.
     */
    @Test
    public void testCheckDifferent()
    {
        assertFails("Example.count was 3 but the clone has 4",
            (original, clone) -> clone.count = 4);
        assertFails("Example.name was a but the clone has null",
            (original, clone) -> clone.name = null);
        assertFails("Example.values[1] was NaN but the clone has 7.0",
            (original, clone) -> clone.values[1] = 7.0);
        assertFails("Example.values",
            (original, clone) -> clone.values = new double[1]);
        assertFails("Example.parts[1].size was 2 but the clone has 7",
            (original, clone) -> clone.parts.get(1).size = 7);
        assertFails("Example.parts had 2 elements but the clone has 1",
            (original, clone) -> clone.parts.remove(1));
        assertFails("Example.partMap",
            (original, clone) -> clone.partMap.get("x").size = 7);
        assertFails("Example.partMap",
            (original, clone) -> clone.partMap.clear());
    }

    /**
     * Tests that check compares the state of a Random.
     */
    @Test
    public void testCheckRandom()
    {
        final Example instance = new Example(
            (original, clone) -> clone.random = new Random(1));
        instance.random = new Random(1);
        CloneChecker.check(instance);
        instance.random.nextDouble();
        assertThrows(AssertionError.class, () -> CloneChecker.check(instance));
    }

    /**
     * Tests that check handles objects that refer back to themselves.
     */
    @Test
    public void testCheckCycle()
    {
        final Example instance = new Example((original, clone) ->
        {
            clone.next = new Part(8);
            clone.next.next = clone.next;
        });
        instance.next = new Part(8);
        instance.next.next = instance.next;
        CloneChecker.check(instance);
        instance.next.size = 9;
        assertThrows(AssertionError.class, () -> CloneChecker.check(instance));
    }

    /**
     * Tests that a failure lists every field that is wrong.
     */
    @Test
    public void testCheckListsAll()
    {
        final AssertionError error = assertFails("Example.count",
            (original, clone) ->
            {
                clone.count = 4;
                clone.name = "b";
            });
        assertTrue(error.getMessage().contains("Example.name"));
    }

    /**
     * Test of shares method, of class CloneChecker.
     */
    @Test
    public void testShares()
    {
        final Example instance =
            new Example((original, clone) -> clone.values = original.values);
        new CloneChecker(instance).shares("values").check();
        assertThrows(AssertionError.class, () -> new CloneChecker(instance)
            .shares("values", "parts").check());
        assertThrows(AssertionError.class, () -> new CloneChecker(instance)
            .shares("values", "missing").check());
    }

    /**
     * Test of resets method, of class CloneChecker.
     */
    @Test
    public void testResets()
    {
        final Example instance =
            new Example((original, clone) -> clone.values = null);
        new CloneChecker(instance).resets("values").check();
        assertThrows(AssertionError.class, () -> new CloneChecker(instance)
            .resets("values", "count").check());
        assertThrows(AssertionError.class, () -> new CloneChecker(instance)
            .resets("values", "missing").check());

        // An object with no way to compare it counts as different.
        final Example lock =
            new Example((original, clone) -> clone.lock = new Object());
        lock.lock = new Object();
        new CloneChecker(lock).resets("lock").check();
        assertThrows(AssertionError.class, () -> CloneChecker.check(lock));
    }

    /**
     * Test of immutable method, of class CloneChecker.
     */
    @Test
    public void testImmutable()
    {
        final Example instance = new Example(null);
        for (final Object value : new Object[]
            {
                1, 2L, 'a', "b", BigInteger.ONE, Double.class,
                TimeUnit.DAYS, DefaultDuration.DAY
            })
        {
            instance.lock = value;
            CloneChecker.check(instance);
        }

        // This is a Number that can change.
        instance.lock = new AtomicInteger(1);
        assertThrows(AssertionError.class, () -> CloneChecker.check(instance));

        instance.lock = new Part(1);
        assertThrows(AssertionError.class, () -> CloneChecker.check(instance));
        new CloneChecker(instance).immutable(Part.class).check();
        instance.lock = new Part(1) { };
        assertThrows(AssertionError.class, () -> new CloneChecker(instance)
            .immutable(Part.class).check());
        // A copy is fine too.
        final Example copied = new Example(
            (original, clone) -> clone.lock = new Part(1));
        copied.lock = new Part(1);
        new CloneChecker(copied).immutable(Part.class).check();
    }

    /**
     * Asserts that a clone with a mistake in it fails the check.
     *
     * @param   message
     *      What the failure must say.
     * @param   mistake
     *      Makes the mistake, given the original and the clone.
     * @return
     *      The failure.
     */
    private static AssertionError assertFails(
        final String message,
        final BiConsumer<Example, Example> mistake)
    {
        final AssertionError error = assertThrows(AssertionError.class,
            () -> CloneChecker.check(new Example(mistake)));
        assertTrue(error.getMessage(), error.getMessage().contains(message));
        return error;
    }

    /** A class with a private field whose getter hides if it is shared. */
    private static class Base
        extends AbstractCloneableSerializable
    {
        /** The private field. */
        private int[] hidden = {1, 2};

        @Override
        public Base clone()
        {
            final Base clone = (Base) super.clone();
            clone.hidden = this.getHidden();
            return clone;
        }

        /**
         * Gets a copy of the private field.
         *
         * @return
         *      The copy.
         */
        public int[] getHidden()
        {
            return this.hidden.clone();
        }

        /**
         * Shares the private field of another object.
         *
         * @param   other
         *      The other object.
         */
        public void shareHidden(
            final Base other)
        {
            this.hidden = other.hidden;
        }

    }

    /** A class with different types of fields to clone. */
    private static class Example
        extends Base
    {
        /** Makes a mistake in the clone of an original. May be null. */
        private transient BiConsumer<Example, Example> mistake;

        /** A primitive. */
        private int count = 3;

        /** An immutable object. */
        private String name = "a";

        /** An array. */
        private double[] values = {1.0, Double.NaN};

        /** A list of objects with no equals method. */
        private List<Part> parts =
            new ArrayList<>(Arrays.asList(new Part(1), new Part(2)));

        /** A map to objects with no equals method. */
        private Map<String, Part> partMap = new HashMap<>();

        /** An object that may refer back to itself. */
        private Part next;

        /** A random number generator. */
        private Random random;

        /** An object with nothing to compare. */
        private transient Object lock;

        /**
         * Creates a new {@code Example}.
         *
         * @param   mistake
         *      The mistake to make in the clone. May be null.
         */
        Example(
            final BiConsumer<Example, Example> mistake)
        {
            super();

            this.mistake = mistake;
            this.partMap.put("x", new Part(5));
        }

        @Override
        public Example clone()
        {
            final Example clone = (Example) super.clone();
            clone.values = this.values == null ? null
                : this.values.clone();
            clone.parts = ObjectUtil.cloneSmartElementsAsArrayList(this.parts);
            if (this.partMap != null)
            {
                clone.partMap = new HashMap<>();
                for (final Map.Entry<String, Part> entry
                    : this.partMap.entrySet())
                {
                    clone.partMap.put(entry.getKey(),
                        new Part(entry.getValue().size));
                }
            }
            if (this.mistake != null)
            {
                this.mistake.accept(this, clone);
            }
            return clone;
        }
    }

    /** An object with no equals method. */
    private static class Part
        extends AbstractCloneableSerializable
    {
        /** A value. */
        private int size;

        /** Another part. May be null. */
        private Part next;

        /**
         * Creates a new {@code Part}.
         *
         * @param   size
         *      The value.
         */
        Part(
            final int size)
        {
            super();

            this.size = size;
        }
    }

}
