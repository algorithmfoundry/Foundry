/*
 * File:            PropertyCheckerTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link PropertyChecker}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class PropertyCheckerTest
{
    /** Good values to check. */
    private static final List<Double> GOOD = Arrays.asList(2.0, 0.5);

    /** Bad values to check. */
    private static final List<Double> BAD = Arrays.asList(-1.0, -0.1);

    /** The value of the property to check. */
    private double value = 1.0;

    /**
     * Test of checkGetSet method, of class PropertyChecker.
     */
    @Test
    public void testCheckGetSet()
    {
        this.check(this::setValue, 1.0);
        assertEquals(0.5, this.value, 0.0);
    }

    /**
     * Tests that checkGetSet handles other types, null and empty lists.
     */
    @Test
    public void testCheckGetSetOtherTypes()
    {
        final String[] name = { null };
        PropertyChecker.checkGetSet(() -> name[0], v -> name[0] = v, null,
            Arrays.asList("a", null, "b"), Collections.emptyList());
        assertEquals("b", name[0]);
    }

    /**
     * Test of checkGetSet method, of class PropertyChecker, without bad values.
     */
    @Test
    public void testCheckGetSetNoBadValues()
    {
        PropertyChecker.checkGetSet(
            () -> this.value, this::setValue, 1.0, GOOD);
        assertEquals(0.5, this.value, 0.0);
        assertThrows(AssertionError.class, () -> PropertyChecker.checkGetSet(
            () -> this.value, v -> this.checkValue(v), 0.5, GOOD));
    }

    /**
     * Test of checkGetSetSame method, of class PropertyChecker.
     */
    @Test
    public void testCheckGetSetSame()
    {
        final List<?>[] list = { null };
        final List<List<String>> values =
            Arrays.asList(new ArrayList<>(), null, new ArrayList<>());
        PropertyChecker.checkGetSetSame(
            () -> list[0], v -> list[0] = v, null, values);
        assertSame(values.get(2), list[0]);

        // The wrong initial value, though it is equal.
        assertThrows(AssertionError.class,
            () -> PropertyChecker.checkGetSetSame(
                () -> list[0], v -> list[0] = v, new ArrayList<>(), values));

        // Sets an equal copy.
        list[0] = null;
        assertThrows(AssertionError.class,
            () -> PropertyChecker.checkGetSetSame(
                () -> list[0],
                v -> list[0] = v == null ? null : new ArrayList<>(v),
                null, values));
    }

    /**
     * Tests that checkGetSet fails for properties that don't work.
     */
    @Test
    public void testCheckGetSetBroken()
    {
        // The wrong initial value.
        this.assertFails(this::setValue, 3.0);

        // Doesn't set the value.
        this.assertFails(v -> this.checkValue(v), 1.0);

        // Only refuses to go down.
        this.assertFails(v -> this.value = Math.max(this.value, v), 1.0);

        // Accepts bad values.
        this.assertFails(v -> this.value = v, 1.0);

        // Ignores bad values.
        this.assertFails(v -> this.value = v < 0.0 ? this.value : v, 1.0);

        // Sets bad values before rejecting them.
        this.assertFails(v ->
        {
            this.value = v;
            this.checkValue(v);
        }, 1.0);

        // Rejects bad values with the wrong exception.
        this.assertFails(v ->
        {
            if (v < 0.0)
            {
                throw new IllegalStateException();
            }
            this.value = v;
        }, 1.0);
    }

    /**
     * Asserts that the check fails.
     *
     * @param   setter
     *      The setter to check.
     * @param   expectedInitialValue
     *      The initial value to expect.
     */
    private void assertFails(
        final Consumer<Double> setter,
        final double expectedInitialValue)
    {
        this.value = 1.0;
        assertThrows(AssertionError.class,
            () -> this.check(setter, expectedInitialValue));
    }

    /**
     * Checks the value property using the given setter.
     *
     * @param   setter
     *      The setter to check.
     * @param   expectedInitialValue
     *      The initial value to expect.
     */
    private void check(
        final Consumer<Double> setter,
        final double expectedInitialValue)
    {
        PropertyChecker.checkGetSet(() -> this.value, setter,
            expectedInitialValue, GOOD, BAD);
    }

    /**
     * Sets the value, which cannot be negative.
     *
     * @param   value
     *      The value.
     */
    private void setValue(
        final double value)
    {
        this.checkValue(value);
        this.value = value;
    }

    /**
     * Checks that a value is not negative.
     *
     * @param   value
     *      The value.
     */
    private void checkValue(
        final double value)
    {
        if (value < 0.0)
        {
            throw new IllegalArgumentException("value cannot be negative");
        }
    }

}
