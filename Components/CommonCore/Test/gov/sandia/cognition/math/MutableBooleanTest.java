/*
 * File:            MutableBooleanTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class MutableBoolean.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class MutableBooleanTest
{

    /**
     * Tests the constructors of class MutableBoolean.
     */
    @Test
    public void testConstructors()
    {
        assertFalse(new MutableBoolean().getValue());
        assertTrue(new MutableBoolean(true).getValue());
        assertFalse(new MutableBoolean(false).getValue());
        assertTrue(new MutableBoolean(new MutableBoolean(true)).getValue());
    }

    /**
     * Test of clone method, of class MutableBoolean.
     */
    @Test
    public void testClone()
    {
        final MutableBoolean instance = new MutableBoolean(true);
        final MutableBoolean clone = instance.clone();
        assertNotSame(instance, clone);
        assertEquals(instance, clone);
        clone.setValue(false);
        assertTrue(instance.getValue());
    }

    /**
     * Test of equals and hashCode methods, of class MutableBoolean.
     */
    @Test
    public void testEqualsAndHashCode()
    {
        for (final boolean value : new boolean[] {true, false})
        {
            final MutableBoolean instance = new MutableBoolean(value);
            assertEquals(instance, new MutableBoolean(value));
            assertEquals(instance.hashCode(),
                new MutableBoolean(value).hashCode());
            assertNotEquals(instance, new MutableBoolean(!value));
            assertTrue(instance.equals(value));
            assertFalse(instance.equals(!value));
            assertFalse(instance.equals(null));
            assertFalse(instance.equals("true"));
        }
    }

    /**
     * Test of compareTo method, of class MutableBoolean.
     */
    @Test
    public void testCompareTo()
    {
        final MutableBoolean no = new MutableBoolean(false);
        final MutableBoolean yes = new MutableBoolean(true);
        assertTrue(no.compareTo(yes) < 0);
        assertTrue(yes.compareTo(no) > 0);
        assertEquals(0, yes.compareTo(new MutableBoolean(true)));
        assertEquals(0, no.compareTo(new MutableBoolean(false)));
    }

    /**
     * Test of toString method, of class MutableBoolean.
     */
    @Test
    public void testToString()
    {
        assertEquals("true", new MutableBoolean(true).toString());
        assertEquals("false", new MutableBoolean(false).toString());
    }

    /**
     * Test of getValue and setValue methods, of class MutableBoolean.
     */
    @Test
    public void testGetAndSetValue()
    {
        final MutableBoolean instance = new MutableBoolean();
        instance.setValue(true);
        assertTrue(instance.getValue());
        assertTrue(instance.value);
        instance.setValue(false);
        assertFalse(instance.getValue());
    }

}
