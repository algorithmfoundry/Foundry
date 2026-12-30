/*
 * File:            AbstractMutableLongMapTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.collection;

import gov.sandia.cognition.testutil.CloneChecker;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractMutableLongMap}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class AbstractMutableLongMapTest
    extends Object
{

    /**
     * A map that adds nothing to the abstract class.
     */
    private static class SimpleLongMap
        extends AbstractMutableLongMap<String>
    {

        /**
         * Creates an empty map.
         */
        SimpleLongMap()
        {
            super(new LinkedHashMap<>());
        }

    }

    /**
     * Creates a new test.
     */
    public AbstractMutableLongMapTest()
    {
        super();
    }

    /**
     * Test of set and get methods, of class AbstractMutableLongMap.
     */
    @Test
    public void testSet()
    {
        final SimpleLongMap instance = new SimpleLongMap();
        assertEquals(0, instance.get("a"));
        // Zero does not need an entry.
        instance.set("a", 0);
        assertFalse(instance.containsKey("a"));

        // This is too large for a double to hold exactly.
        final long large = (1L << 60) + 1;
        instance.set("a", large);
        assertEquals(large, instance.get("a"));
        instance.set("a", -2);
        assertEquals(-2, instance.get("a"));

        // An entry that becomes zero stays until the map is compacted.
        instance.set("b", 3);
        instance.set("a", 0);
        assertEquals(2, instance.size());
        instance.compact();
        assertEquals(new HashSet<>(Arrays.asList("b")), instance.keySet());
    }

    /**
     * Test of increment and decrement methods, of class
     * AbstractMutableLongMap.
     */
    @Test
    public void testIncrement()
    {
        final SimpleLongMap instance = new SimpleLongMap();
        assertEquals(0, instance.increment("a", 0));
        assertFalse(instance.containsKey("a"));
        assertEquals(1, instance.increment("a"));
        assertEquals(5, instance.increment("a", 4));
        assertEquals(4, instance.decrement("a"));
        assertEquals(-3, instance.decrement("a", 7));
        assertEquals(-3, instance.get("a"));
        assertEquals(-1, instance.decrement("b"));
        assertEquals(-1, instance.get("b"));
    }

    /**
     * Test of clone and clear methods, of class AbstractMutableLongMap.
     */
    @Test
    public void testClone()
    {
        final SimpleLongMap instance = new SimpleLongMap();
        instance.set("a", 2);
        instance.set("b", -1);
        CloneChecker.check(instance);

        instance.clone().increment("a");
        assertEquals(2, instance.get("a"));
        instance.clone().clear();
        assertEquals(2, instance.size());
        instance.clear();
        assertTrue(instance.isEmpty());
    }

    /**
     * Test of entrySet method, of class AbstractMutableLongMap.
     */
    @Test
    public void testEntrySet()
    {
        final SimpleLongMap instance = new SimpleLongMap();
        instance.set("a", 2);
        instance.set("b", -1);
        assertEquals(2, instance.entrySet().size());
        for (final LongMap.Entry<String> entry : instance.entrySet())
        {
            assertEquals(instance.get(entry.getKey()), entry.getValue());
            entry.setValue(10 * entry.getValue());
        }
        assertEquals(20, instance.get("a"));
        assertEquals(-10, instance.get("b"));
    }

}
