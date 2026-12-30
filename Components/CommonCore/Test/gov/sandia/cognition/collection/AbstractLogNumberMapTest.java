/*
 * File:            AbstractLogNumberMapTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.collection;

import gov.sandia.cognition.math.LogNumber;
import gov.sandia.cognition.testutil.CloneChecker;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractLogNumberMap}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class AbstractLogNumberMapTest
{

    /** The tolerance for comparing values. */
    private static final double EPSILON = 1e-10;

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public AbstractLogNumberMapTest()
    {
        super();
    }

    /**
     * Creates an empty map.
     *
     * @return
     *      A new, empty map.
     */
    private static AbstractLogNumberMap<String> createMap()
    {
        return new AbstractLogNumberMap<>(new LinkedHashMap<>());
    }

    /**
     * Creates a map where the values of "a", "b" and "c" are exp(-2000),
     * exp(-1000) and -exp(-1500), which are all zero as a double.
     *
     * @return
     *      A new map of tiny values.
     */
    private static AbstractLogNumberMap<String> createTinyMap()
    {
        final AbstractLogNumberMap<String> result = createMap();
        result.setLog("a", LogNumber.createFromLogValue(-2000.0));
        result.setLog("b", LogNumber.createFromLogValue(-1000.0));
        result.setLog("c", LogNumber.createFromLogValue(true, -1500.0));
        return result;
    }

    /**
     * Asserts that the value of a key has the given sign and logarithm.
     *
     * @param   negative
     *      The expected sign.
     * @param   logValue
     *      The expected logarithm.
     * @param   map
     *      The map.
     * @param   key
     *      The key.
     */
    private static void assertLogEquals(
        final boolean negative,
        final double logValue,
        final AbstractLogNumberMap<String> map,
        final String key)
    {
        assertEquals(negative, map.getLog(key).isNegative());
        assertEquals(logValue, map.getLog(key).getLogValue(), EPSILON);
    }

    /**
     * Tests random changes against a map of doubles.
     */
    @Test
    public void testAgainstDoubles()
    {
        final String[] keys = {"a", "b", "c", "d", "e"};
        final AbstractLogNumberMap<String> instance = createMap();
        final Map<String, Double> expected = new LinkedHashMap<>();
        for (int i = 0; i < 2000; i++)
        {
            final String key = keys[this.random.nextInt(keys.length)];
            final double value = 10.0 * this.random.nextDouble() - 5.0;
            final double old = expected.getOrDefault(key, 0.0);
            switch (this.random.nextInt(3))
            {
                case 0:
                    instance.set(key, value);
                    expected.put(key, value);
                    break;
                case 1:
                    assertEquals(old + value,
                        instance.increment(key, value), EPSILON);
                    expected.put(key, old + value);
                    break;
                default:
                    assertEquals(old - value,
                        instance.decrement(key, value), EPSILON);
                    expected.put(key, old - value);
                    break;
            }

            assertEquals(expected.keySet(), instance.keySet());
            for (final Map.Entry<String, Double> entry : expected.entrySet())
            {
                assertEquals(entry.getValue(),
                    instance.get(entry.getKey()), EPSILON);
            }
            final double max = Collections.max(expected.values());
            final double min = Collections.min(expected.values());
            assertEquals(max, instance.getMaxValue(), EPSILON);
            assertEquals(min, instance.getMinValue(), EPSILON);
            assertEquals(max, expected.get(instance.getMaxValueKey()), EPSILON);
            assertEquals(min, expected.get(instance.getMinValueKey()), EPSILON);
        }
    }

    /**
     * Test of clone method, of class AbstractLogNumberMap.
     */
    @Test
    public void testClone()
    {
        final AbstractLogNumberMap<String> instance = createTinyMap();
        CloneChecker.check(instance);
        final AbstractLogNumberMap<String> clone = instance.clone();

        clone.set("a", 4.0);
        clone.set("d", 5.0);
        assertLogEquals(false, -2000.0, instance, "a");
        assertEquals(3, instance.size());
    }

    /**
     * Test of get and getLog methods, of class AbstractLogNumberMap.
     */
    @Test
    public void testGet()
    {
        final AbstractLogNumberMap<String> instance = createMap();
        assertEquals(0.0, instance.get("a"), 0.0);
        assertNull(instance.getLog("a"));

        instance.set("a", -4.0);
        assertEquals(-4.0, instance.get("a"), EPSILON);
        assertLogEquals(true, Math.log(4.0), instance, "a");
    }

    /**
     * Test of set method, of class AbstractLogNumberMap.
     */
    @Test
    public void testSet()
    {
        final AbstractLogNumberMap<String> instance = createMap();

        // Like the other maps, it only stores a zero for an existing key.
        instance.set("a", 0.0);
        assertTrue(instance.isEmpty());

        for (final double value : new double[] {5.0, -3.0, -2.0, 4.0, 0.0})
        {
            instance.set("a", value);
            assertEquals(value, instance.get("a"), EPSILON);
        }
        assertTrue(instance.containsKey("a"));
    }

    /**
     * Test of setLog method, of class AbstractLogNumberMap.
     */
    @Test
    public void testSetLog()
    {
        final AbstractLogNumberMap<String> instance = createMap();
        instance.setLog("a", new LogNumber());
        assertTrue(instance.isEmpty());

        // The value is copied, both for a new key and for an existing one.
        final LogNumber value = LogNumber.createFromLogValue(true, -1000.0);
        instance.setLog("a", value);
        instance.set("b", 1.0);
        instance.setLog("b", value);
        instance.set("a", 7.0);
        assertLogEquals(true, -1000.0, instance, "b");
        value.setValue(8.0);
        assertLogEquals(true, -1000.0, instance, "b");
        assertEquals(7.0, instance.get("a"), EPSILON);
    }

    /**
     * Test of setAll method, of class AbstractLogNumberMap.
     */
    @Test
    public void testSetAll()
    {
        final AbstractLogNumberMap<String> instance = createMap();
        instance.set("a", 3.0);
        instance.set("d", 4.0);
        instance.setAll(createTinyMap());
        assertLogEquals(false, -2000.0, instance, "a");
        assertLogEquals(false, -1000.0, instance, "b");
        assertLogEquals(true, -1500.0, instance, "c");
        assertEquals(4.0, instance.get("d"), EPSILON);

        // It also works with other kinds of maps.
        final AbstractMutableDoubleMap<String> other =
            new AbstractMutableDoubleMap<>(new LinkedHashMap<>());
        other.set("a", -6.0);
        instance.setAll(other);
        assertEquals(-6.0, instance.get("a"), EPSILON);
    }

    /**
     * Test of increment method, of class AbstractLogNumberMap.
     */
    @Test
    public void testIncrement()
    {
        final AbstractLogNumberMap<String> instance = createTinyMap();
        assertEquals(0.0, instance.increment("d", 0.0), 0.0);
        assertFalse(instance.containsKey("d"));
        assertEquals(1.0, instance.increment("d"), EPSILON);

        // Adding zero does not lose a tiny value.
        assertEquals(0.0, instance.increment("a", 0.0), 0.0);
        assertLogEquals(false, -2000.0, instance, "a");
    }

    /**
     * Test of incrementAll method, of class AbstractLogNumberMap.
     */
    @Test
    public void testIncrementAll()
    {
        final AbstractLogNumberMap<String> instance = createTinyMap();
        instance.incrementAll(instance);
        assertLogEquals(false, -2000.0 + Math.log(2.0), instance, "a");
        assertLogEquals(false, -1000.0 + Math.log(2.0), instance, "b");
        assertLogEquals(true, -1500.0 + Math.log(2.0), instance, "c");

        final AbstractMutableDoubleMap<String> other =
            new AbstractMutableDoubleMap<>(new LinkedHashMap<>());
        other.set("a", -6.0);
        instance.incrementAll(other);
        assertEquals(-6.0, instance.get("a"), EPSILON);

        instance.incrementAll(Arrays.asList("a", "e"));
        assertEquals(-5.0, instance.get("a"), EPSILON);
        assertEquals(1.0, instance.get("e"), EPSILON);
    }

    /**
     * Test of decrementAll method, of class AbstractLogNumberMap.
     */
    @Test
    public void testDecrementAll()
    {
        final AbstractLogNumberMap<String> instance = createMap();
        instance.decrementAll(createTinyMap());
        assertLogEquals(true, -2000.0, instance, "a");
        assertLogEquals(true, -1000.0, instance, "b");
        assertLogEquals(false, -1500.0, instance, "c");

        instance.decrementAll(instance);
        assertEquals(3, instance.size());
        for (final String key : instance.keySet())
        {
            assertTrue(instance.getLog(key).isZero());
        }
    }

    /**
     * Test of incrementLog method, of class AbstractLogNumberMap.
     */
    @Test
    public void testIncrementLog()
    {
        final AbstractLogNumberMap<String> instance = createMap();
        instance.incrementLog("a", new LogNumber());
        assertTrue(instance.isEmpty());

        // The value is copied.
        final LogNumber value = LogNumber.createFromLogValue(-1000.0);
        instance.incrementLog("a", value);
        instance.incrementLog("a", value);
        assertLogEquals(false, -1000.0 + Math.log(2.0), instance, "a");
        assertEquals(-1000.0, value.getLogValue(), 0.0);
    }

    /**
     * Test of decrementLog method, of class AbstractLogNumberMap.
     */
    @Test
    public void testDecrementLog()
    {
        final AbstractLogNumberMap<String> instance = createMap();
        final LogNumber value = LogNumber.createFromLogValue(-1000.0);
        instance.decrementLog("a", value);
        assertLogEquals(true, -1000.0, instance, "a");
        assertFalse(value.isNegative());

        instance.setLog("a", value);
        instance.decrementLog("a", value);
        assertTrue(instance.getLog("a").isZero());
    }

    /**
     * Test of compact method, of class AbstractLogNumberMap.
     */
    @Test
    public void testCompact()
    {
        final AbstractLogNumberMap<String> instance = createTinyMap();
        instance.set("d", 2.0);
        instance.set("d", 0.0);
        instance.compact();
        assertEquals(createTinyMap().asMap(), instance.asMap());
    }

    /**
     * Tests finding the keys of the largest and smallest values.
     */
    @Test
    public void testMaxAndMinValueKeys()
    {
        final AbstractLogNumberMap<String> instance = createMap();
        assertNull(instance.getMaxValueKey());
        assertNull(instance.getMinValueKey());
        assertTrue(instance.getMaxValueKeys().isEmpty());
        assertTrue(instance.getMinValueKeys().isEmpty());

        // The order is c, a, b.
        instance.setAll(createTinyMap());
        assertEquals("b", instance.getMaxValueKey());
        assertEquals("c", instance.getMinValueKey());
        assertEquals(Collections.singleton("b"), instance.getMaxValueKeys());
        assertEquals(Collections.singleton("c"), instance.getMinValueKeys());
        assertEquals(Arrays.asList("b", "a"), instance.getTopValueKeys(2));
        assertEquals(Arrays.asList("c", "a"), instance.getBottomValueKeys(2));

        // Values that are not a number are ignored.
        instance.set("n", Double.NaN);
        instance.setLog("d", instance.getLog("b"));
        instance.setLog("e", instance.getLog("c"));
        assertEquals("b", instance.getMaxValueKey());
        assertEquals("c", instance.getMinValueKey());
        assertEquals(new HashSet<>(Arrays.asList("b", "d")),
            instance.getMaxValueKeys());
        assertEquals(new HashSet<>(Arrays.asList("c", "e")),
            instance.getMinValueKeys());
        assertEquals(Arrays.asList("b", "d", "a", "c", "e"),
            instance.getTopValueKeys(10));
        assertEquals(Arrays.asList("c", "e", "a", "b", "d"),
            instance.getBottomValueKeys(10));

        instance.clear();
        instance.set("n", Double.NaN);
        assertNull(instance.getMaxValueKey());
        assertTrue(instance.getMinValueKeys().isEmpty());
    }

    /**
     * Test of entrySet method, of class AbstractLogNumberMap.
     */
    @Test
    public void testEntrySet()
    {
        final AbstractLogNumberMap<String> instance = createMap();
        instance.set("a", 1.0);
        instance.set("b", 2.0);
        final Iterator<? extends ScalarMap.Entry<String>> iterator =
            instance.entrySet().iterator();
        final ScalarMap.Entry<String> entry = iterator.next();
        assertEquals("a", entry.getKey());
        assertEquals(1.0, entry.getValue(), EPSILON);
        entry.setValue(-4.0);
        assertEquals(-4.0, entry.getValue(), EPSILON);
        assertEquals(-4.0, instance.get("a"), EPSILON);

        iterator.remove();
        assertEquals(Collections.singleton("b"), instance.keySet());
        assertTrue(iterator.hasNext());
        iterator.next();
        assertFalse(iterator.hasNext());
        assertEquals(1, instance.entrySet().size());
    }

}
