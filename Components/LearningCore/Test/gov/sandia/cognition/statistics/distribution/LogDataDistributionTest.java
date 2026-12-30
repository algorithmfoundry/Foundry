/*
 * File:            LogDataDistributionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.collection.ScalarMap;
import gov.sandia.cognition.math.LogMath;
import gov.sandia.cognition.math.UnsignedLogNumber;
import gov.sandia.cognition.math.matrix.DefaultInfiniteVector;
import gov.sandia.cognition.math.matrix.InfiniteVector;
import gov.sandia.cognition.statistics.DataDistribution;
import gov.sandia.cognition.util.DefaultWeightedValue;
import gov.sandia.cognition.util.WeightedValue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link LogDataDistribution}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class LogDataDistributionTest
    extends Object
{

    /** The tolerance for comparing values. */
    public static final double EPSILON = 1e-10;

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public LogDataDistributionTest()
    {
        super();
    }

    /**
     * Creates an example distribution with values a: 2, b: 1, c: 1.
     *
     * @return
     *      The example distribution.
     */
    protected LogDataDistribution<String> createExample()
    {
        return new LogDataDistribution<>(Arrays.asList("a", "b", "a", "c"));
    }

    /**
     * Creates a distribution whose values are far too small for a
     * {@code double}: a: e^-1000, b: e^-1001, c: e^-1002.
     *
     * @return
     *      The distribution of tiny values.
     */
    protected LogDataDistribution<String> createTiny()
    {
        final LogDataDistribution<String> result = new LogDataDistribution<>();
        result.setLog("a", -1000.0);
        result.setLog("b", -1001.0);
        result.setLog("c", -1002.0);
        return result;
    }

    /**
     * Creates a random number generator whose nextDouble always returns the
     * given value.
     *
     * @param   value
     *      The value for nextDouble to return.
     * @return
     *      The random number generator.
     */
    protected Random createFixedRandom(
        final double value)
    {
        return new Random(1)
        {
            @Override
            public double nextDouble()
            {
                return value;
            }
        };
    }

    /**
     * Tests the constants.
     */
    @Test
    public void testConstants()
    {
        assertEquals(10, LogDataDistribution.DEFAULT_INITIAL_CAPACITY);
    }

    /**
     * Tests the constructors.
     */
    @Test
    public void testConstructors()
    {
        LogDataDistribution<String> instance = new LogDataDistribution<>();
        assertTrue(instance.isEmpty());
        assertEquals(LogMath.LOG_0, instance.getLogTotal(), 0.0);

        instance = new LogDataDistribution<>(3);
        assertTrue(instance.isEmpty());
        assertEquals(0.0, instance.getTotal(), 0.0);

        instance = new LogDataDistribution<>(
            Arrays.asList("a", "b", "a", "c"));
        assertEquals(3, instance.size());
        assertEquals(2.0, instance.get("a"), EPSILON);
        assertEquals(1.0, instance.get("b"), EPSILON);
        assertEquals(4.0, instance.getTotal(), EPSILON);

        final DefaultDataDistribution<String> data =
            new DefaultDataDistribution<>();
        data.increment("a", 0.5);
        data.increment("b", 1.5);
        instance = new LogDataDistribution<>(data);
        assertEquals(2, instance.size());
        assertEquals(0.5, instance.get("a"), EPSILON);
        assertEquals(1.5, instance.get("b"), EPSILON);
        assertEquals(2.0, instance.getTotal(), EPSILON);

        // Copying another log data distribution keeps tiny values.
        instance = new LogDataDistribution<>(this.createTiny());
        assertEquals(3, instance.size());
        assertEquals(-1000.0, instance.getLog("a"), 0.0);
        assertEquals(-1001.0, instance.getLog("b"), 0.0);
        assertEquals(-1002.0, instance.getLog("c"), 0.0);
        assertEquals(this.createTiny().getLogTotal(), instance.getLogTotal(),
            EPSILON);
    }

    /**
     * Tests clone.
     */
    @Test
    public void testClone()
    {
        final LogDataDistribution<String> instance = this.createTiny();
        final LogDataDistribution<String> clone = instance.clone();
        assertNotSame(instance, clone);
        assertEquals(3, clone.size());
        assertEquals(-1000.0, clone.getLog("a"), 0.0);
        assertEquals(-1001.0, clone.getLog("b"), 0.0);
        assertEquals(-1002.0, clone.getLog("c"), 0.0);
        assertEquals(instance.getLogTotal(), clone.getLogTotal(), 0.0);

        // The clone has its own values and total.
        clone.setLog("a", -999.0);
        clone.setLog("d", -998.0);
        assertEquals(-1000.0, instance.getLog("a"), 0.0);
        assertFalse(instance.containsKey("d"));
        assertEquals(3, instance.size());
        assertEquals(4, clone.size());
        assertTrue(clone.getLogTotal() > instance.getLogTotal());

        final LogDataDistribution.PMF<String> pmf =
            instance.getProbabilityFunction();
        final LogDataDistribution.PMF<String> pmfClone = pmf.clone();
        assertNotSame(pmf, pmfClone);
        assertEquals(pmf.getLogTotal(), pmfClone.getLogTotal(), 0.0);
    }

    /**
     * Tests get and getLog.
     */
    @Test
    public void testGet()
    {
        final LogDataDistribution<String> instance = this.createExample();
        assertEquals(2.0, instance.get("a"), EPSILON);
        assertEquals(Math.log(2.0), instance.getLog("a"), EPSILON);
        assertEquals(1.0, instance.get("b"), EPSILON);
        assertEquals(0.0, instance.getLog("b"), EPSILON);
        assertEquals(0.0, instance.get("d"), 0.0);
        assertEquals(LogMath.LOG_0, instance.getLog("d"), 0.0);

        // Values that are too small for a double come back as zero, but
        // their logarithms are kept.
        final LogDataDistribution<String> tiny = this.createTiny();
        assertEquals(0.0, tiny.get("a"), 0.0);
        assertEquals(-1000.0, tiny.getLog("a"), 0.0);
    }

    /**
     * Tests set and setLog.
     */
    @Test
    public void testSet()
    {
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        instance.set("a", 3.0);
        assertEquals(3.0, instance.get("a"), EPSILON);
        assertEquals(3.0, instance.getTotal(), EPSILON);

        instance.set("b", 2.0);
        instance.set("a", 1.0);
        assertEquals(1.0, instance.get("a"), EPSILON);
        assertEquals(3.0, instance.getTotal(), EPSILON);

        // Zero, negative and NaN values set the value to zero, but keep the
        // key.
        instance.set("a", 0.0);
        assertTrue(instance.containsKey("a"));
        assertEquals(0.0, instance.get("a"), 0.0);
        assertEquals(2.0, instance.getTotal(), EPSILON);
        instance.set("b", -1.0);
        assertEquals(0.0, instance.get("b"), 0.0);
        assertEquals(0.0, instance.getTotal(), 0.0);
        instance.set("a", 4.0);
        instance.set("a", Double.NaN);
        assertEquals(0.0, instance.get("a"), 0.0);
        assertEquals(0.0, instance.getTotal(), 0.0);
        assertEquals(2, instance.size());

        // Setting a zero value for a new key adds nothing.
        instance.set("c", 0.0);
        instance.setLog("c", LogMath.LOG_0);
        instance.setLog("c", Double.NaN);
        assertFalse(instance.containsKey("c"));

        instance.setLog("c", -2000.0);
        instance.setLog("d", -2001.0);
        assertEquals(-2000.0, instance.getLog("c"), 0.0);
        assertEquals(LogMath.add(-2000.0, -2001.0), instance.getLogTotal(),
            EPSILON);
        instance.setLog("c", -1999.0);
        assertEquals(LogMath.add(-1999.0, -2001.0), instance.getLogTotal(),
            EPSILON);
    }

    /**
     * Tests increment and incrementLog.
     */
    @Test
    public void testIncrement()
    {
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        assertEquals(1.0, instance.increment("a"), EPSILON);
        assertEquals(3.0, instance.increment("a", 2.0), EPSILON);
        assertEquals(0.5, instance.increment("b", 0.5), EPSILON);
        assertEquals(3.5, instance.getTotal(), EPSILON);

        // Adding zero or NaN changes nothing.
        assertEquals(3.0, instance.increment("a", 0.0), EPSILON);
        assertEquals(3.0, instance.increment("a", Double.NaN), EPSILON);
        assertEquals(0.0, instance.increment("c", 0.0), 0.0);
        assertFalse(instance.containsKey("c"));
        assertEquals(3.5, instance.getTotal(), EPSILON);

        // A negative value subtracts.
        assertEquals(1.0, instance.increment("a", -2.0), EPSILON);
        assertEquals(1.5, instance.getTotal(), EPSILON);

        assertEquals(-1000.0, instance.incrementLog("d", -1000.0), 0.0);
        assertEquals(LogMath.add(-1000.0, -1000.0),
            instance.incrementLog("d", -1000.0), EPSILON);
        // The tiny values do not change the total as a double.
        assertEquals(Math.log(1.5), instance.getLogTotal(), EPSILON);
        assertEquals(-1000.0 + LogMath.LOG_2, instance.getLog("d"), EPSILON);
        assertEquals(LogMath.LOG_0,
            instance.incrementLog("e", LogMath.LOG_0), 0.0);
        assertEquals(LogMath.LOG_0,
            instance.incrementLog("e", Double.NaN), 0.0);
        assertFalse(instance.containsKey("e"));
    }

    /**
     * Tests decrement and decrementLog.
     */
    @Test
    public void testDecrement()
    {
        final LogDataDistribution<String> instance = this.createExample();
        assertEquals(1.0, instance.decrement("a"), EPSILON);
        assertEquals(3.0, instance.getTotal(), EPSILON);
        assertEquals(0.5, instance.decrement("b", 0.5), EPSILON);
        assertEquals(2.5, instance.getTotal(), EPSILON);

        // Values cannot go below zero.
        assertEquals(0.0, instance.decrement("c", 5.0), 0.0);
        assertTrue(instance.containsKey("c"));
        assertEquals(1.5, instance.getTotal(), EPSILON);
        assertEquals(0.0, instance.decrement("d"), 0.0);
        assertFalse(instance.containsKey("d"));

        // Subtracting zero or NaN changes nothing.
        assertEquals(0.0, instance.decrementLog("a", LogMath.LOG_0),
            EPSILON);
        assertEquals(0.0, instance.decrementLog("a", Double.NaN), EPSILON);
        assertEquals(LogMath.LOG_0, instance.decrementLog("a", 0.0), 0.0);
        assertEquals(0.5, instance.getTotal(), EPSILON);
    }

    /**
     * Tests that the total stays accurate when values of very different
     * sizes cancel.
     */
    @Test
    public void testDecrementCancellation()
    {
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        instance.setLog("a", 0.0);
        instance.setLog("b", -800.0);

        // The total of 1 + e^-800 rounds to 1, so subtracting 1 from it
        // would leave a total of zero while b remains.
        instance.decrement("a", 1.0);
        assertEquals(-800.0, instance.getLogTotal(), EPSILON);
        assertEquals(1.0, instance.getFraction("b"), EPSILON);
        assertEquals(0.0, instance.getFraction("a"), 0.0);

        instance.setLog("a", 0.0);
        instance.setLog("a", -900.0);
        assertEquals(LogMath.add(-800.0, -900.0), instance.getLogTotal(),
            EPSILON);
        instance.set("a", 0.0);
        assertEquals(-800.0, instance.getLogTotal(), EPSILON);

        instance.setLog("a", 0.0);
        for (LogDataDistribution.LogEntry<String> entry
            : instance.entrySet())
        {
            if (entry.getKey().equals("a"))
            {
                entry.setValue(0.0);
            }
        }
        assertEquals(-800.0, instance.getLogTotal(), EPSILON);
    }

    /**
     * Tests incrementAll and decrementAll.
     */
    @Test
    public void testIncrementAll()
    {
        final LogDataDistribution<String> instance = this.createExample();
        instance.incrementAll(Arrays.asList("a", "d"));
        assertEquals(3.0, instance.get("a"), EPSILON);
        assertEquals(1.0, instance.get("d"), EPSILON);
        assertEquals(6.0, instance.getTotal(), EPSILON);

        instance.incrementAll(this.createExample());
        assertEquals(5.0, instance.get("a"), EPSILON);
        assertEquals(10.0, instance.getTotal(), EPSILON);

        instance.decrementAll(Arrays.asList("a", "d"));
        assertEquals(4.0, instance.get("a"), EPSILON);
        assertEquals(0.0, instance.get("d"), EPSILON);
        assertEquals(8.0, instance.getTotal(), EPSILON);

        instance.decrementAll(this.createExample());
        assertEquals(2.0, instance.get("a"), EPSILON);
        assertEquals(1.0, instance.get("b"), EPSILON);
        assertEquals(4.0, instance.getTotal(), EPSILON);
    }

    /**
     * Tests clear.
     */
    @Test
    public void testClear()
    {
        final LogDataDistribution<String> instance = this.createExample();
        instance.clear();
        assertTrue(instance.isEmpty());
        assertEquals(LogMath.LOG_0, instance.getLogTotal(), 0.0);
        instance.increment("a");
        assertEquals(1.0, instance.getTotal(), EPSILON);
    }

    /**
     * Tests getTotal and getLogTotal.
     */
    @Test
    public void testGetTotal()
    {
        assertEquals(0.0, new LogDataDistribution<>().getTotal(), 0.0);
        assertEquals(4.0, this.createExample().getTotal(), EPSILON);
        assertEquals(Math.log(4.0), this.createExample().getLogTotal(),
            EPSILON);

        // A total too small for a double.
        final LogDataDistribution<String> tiny = this.createTiny();
        assertEquals(0.0, tiny.getTotal(), 0.0);
        final double expected = -1000.0 + Math.log(
            1.0 + Math.exp(-1.0) + Math.exp(-2.0));
        assertEquals(expected, tiny.getLogTotal(), EPSILON);
    }

    /**
     * Tests getFraction and getLogFraction.
     */
    @Test
    public void testGetFraction()
    {
        final LogDataDistribution<String> empty = new LogDataDistribution<>();
        assertEquals(0.0, empty.getFraction("a"), 0.0);
        assertEquals(LogMath.LOG_0, empty.getLogFraction("a"), 0.0);

        final LogDataDistribution<String> instance = this.createExample();
        assertEquals(0.5, instance.getFraction("a"), EPSILON);
        assertEquals(0.25, instance.getFraction("b"), EPSILON);
        assertEquals(Math.log(0.25), instance.getLogFraction("c"), EPSILON);
        assertEquals(0.0, instance.getFraction("d"), 0.0);
        assertEquals(LogMath.LOG_0, instance.getLogFraction("d"), 0.0);

        // A key whose value is zero has no fraction.
        instance.set("a", 0.0);
        assertEquals(0.0, instance.getFraction("a"), 0.0);
        assertEquals(0.5, instance.getFraction("b"), EPSILON);

        // Fractions of tiny values are the same as for values that fit.
        final LogDataDistribution<String> tiny = this.createTiny();
        final double total = 1.0 + Math.exp(-1.0) + Math.exp(-2.0);
        assertEquals(1.0 / total, tiny.getFraction("a"), EPSILON);
        assertEquals(Math.exp(-1.0) / total, tiny.getFraction("b"), EPSILON);
        assertEquals(-2.0 - Math.log(total), tiny.getLogFraction("c"),
            EPSILON);
    }

    /**
     * Tests getEntropy.
     */
    @Test
    public void testGetEntropy()
    {
        assertEquals(0.0, new LogDataDistribution<>().getEntropy(), 0.0);

        final LogDataDistribution<String> instance = this.createExample();
        final DefaultDataDistribution<String> expected =
            new DefaultDataDistribution<>(Arrays.asList("a", "b", "a", "c"));
        assertEquals(1.5, instance.getEntropy(), EPSILON);
        assertEquals(expected.getEntropy(), instance.getEntropy(), EPSILON);

        // A zero value adds nothing.
        instance.set("d", 1.0);
        instance.set("d", 0.0);
        assertEquals(1.5, instance.getEntropy(), EPSILON);

        // Shifting all the logarithms leaves the entropy the same.
        final LogDataDistribution<String> tiny = this.createTiny();
        final LogDataDistribution<String> shifted =
            new LogDataDistribution<>();
        shifted.setLog("a", 0.0);
        shifted.setLog("b", -1.0);
        shifted.setLog("c", -2.0);
        assertTrue(tiny.getEntropy() > 0.0);
        assertEquals(shifted.getEntropy(), tiny.getEntropy(), EPSILON);
    }

    /**
     * Tests getMaxValue and getMinValue.
     */
    @Test
    public void testGetMaxAndMinValue()
    {
        final LogDataDistribution<String> empty = new LogDataDistribution<>();
        assertEquals(0.0, empty.getMaxValue(), 0.0);
        assertEquals(0.0, empty.getMinValue(), 0.0);

        final LogDataDistribution<String> instance = this.createExample();
        assertEquals(2.0, instance.getMaxValue(), EPSILON);
        assertEquals(1.0, instance.getMinValue(), EPSILON);
        instance.set("c", 0.0);
        assertEquals(0.0, instance.getMinValue(), 0.0);
    }

    /**
     * Tests getMaxValueKey, getMaxValueKeys, getMinValueKey and
     * getMinValueKeys.
     */
    @Test
    public void testGetMaxAndMinValueKeys()
    {
        final LogDataDistribution<String> empty = new LogDataDistribution<>();
        assertNull(empty.getMaxValueKey());
        assertNull(empty.getMinValueKey());
        assertTrue(empty.getMaxValueKeys().isEmpty());
        assertTrue(empty.getMinValueKeys().isEmpty());

        final LogDataDistribution<String> instance = this.createExample();
        assertEquals("a", instance.getMaxValueKey());
        assertEquals(new LinkedHashSet<>(Arrays.asList("a")),
            instance.getMaxValueKeys());
        // b is the first of the tied minimum values.
        assertEquals("b", instance.getMinValueKey());
        assertEquals(new LinkedHashSet<>(Arrays.asList("b", "c")),
            instance.getMinValueKeys());

        // Tiny values all underflow to zero as doubles, but are compared by
        // their logarithms.
        final LogDataDistribution<String> tiny = this.createTiny();
        tiny.setLog("d", -1001.0);
        assertEquals("a", tiny.getMaxValueKey());
        assertEquals(new LinkedHashSet<>(Arrays.asList("a")),
            tiny.getMaxValueKeys());
        assertEquals("c", tiny.getMinValueKey());
        assertEquals(new LinkedHashSet<>(Arrays.asList("c")),
            tiny.getMinValueKeys());

        // Keys with a value of zero are the minimum.
        tiny.set("b", 0.0);
        tiny.set("c", 0.0);
        assertEquals("b", tiny.getMinValueKey());
        assertEquals(new LinkedHashSet<>(Arrays.asList("b", "c")),
            tiny.getMinValueKeys());
        tiny.set("a", 0.0);
        tiny.set("d", 0.0);
        assertEquals("a", tiny.getMaxValueKey());
        assertEquals(4, tiny.getMaxValueKeys().size());
    }

    /**
     * Tests getTopValueKeys and getBottomValueKeys.
     */
    @Test
    public void testGetTopAndBottomValueKeys()
    {
        assertTrue(new LogDataDistribution<>().getTopValueKeys(3).isEmpty());

        // Tiny values are compared by their logarithms, zeros are the
        // smallest, and ties stay in the order of the map.
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        instance.set("zero", 1.0);
        instance.set("zero", 0.0);
        instance.setLog("c", -1002.0);
        instance.setLog("a", -1000.0);
        instance.setLog("b", -1001.0);
        instance.setLog("d", -1001.0);
        assertEquals(Arrays.asList("a", "b", "d"),
            instance.getTopValueKeys(3));
        assertEquals(Arrays.asList("zero", "c", "b"),
            instance.getBottomValueKeys(3));
        assertEquals(5, instance.getTopValueKeys(10).size());
        assertTrue(instance.getTopValueKeys(0).isEmpty());
    }

    /**
     * Tests that changes using all the values of another log distribution
     * work for values that are too small for a double.
     */
    @Test
    public void testAllWithTinyValues()
    {
        final LogDataDistribution<String> other = new LogDataDistribution<>();
        other.setLog("a", -1000.0);
        other.setLog("b", -1001.0);

        // It does not depend on the declared type of the other map.
        final ScalarMap<String> map = other;
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        instance.incrementAll(map);
        assertEquals(-1000.0, instance.getLog("a"), EPSILON);
        assertEquals(-1001.0, instance.getLog("b"), EPSILON);
        assertEquals(other.getLogTotal(), instance.getLogTotal(), EPSILON);
        instance.incrementAll(map);
        assertEquals(-1000.0 + Math.log(2.0), instance.getLog("a"), EPSILON);
        assertEquals(other.getLogTotal() + Math.log(2.0),
            instance.getLogTotal(), EPSILON);

        instance.decrementAll(map);
        assertEquals(-1000.0, instance.getLog("a"), EPSILON);
        assertEquals(-1001.0, instance.getLog("b"), EPSILON);
        assertEquals(other.getLogTotal(), instance.getLogTotal(), EPSILON);

        // A large value does not hide the ones left after it is replaced.
        instance.set("a", 5.0);
        instance.set("c", 7.0);
        instance.setAll(map);
        assertEquals(-1000.0, instance.getLog("a"), EPSILON);
        assertEquals(-1001.0, instance.getLog("b"), EPSILON);
        assertEquals(Math.log(7.0), instance.getLogTotal(), EPSILON);
        instance.remove("c");
        assertEquals(other.getLogTotal(), instance.getLogTotal(), EPSILON);

        final DataDistribution<String> data = other;
        assertEquals(other.getLogTotal(),
            new LogDataDistribution<>(data).getLogTotal(), EPSILON);

        instance.decrementAll(instance);
        assertEquals(LogMath.LOG_0, instance.getLogTotal(), 0.0);
    }

    /**
     * Tests changes using all the values of a map that can have values that
     * are negative or zero.
     */
    @Test
    public void testAllWithScalarMap()
    {
        final DefaultInfiniteVector<String> other =
            new DefaultInfiniteVector<>();
        other.set("a", -1.0);
        other.set("b", 3.0);
        other.set("d", 0.5);

        LogDataDistribution<String> instance = this.createExample();
        instance.set("a", 2.0);
        instance.set("b", 1.0);
        instance.set("c", 1.0);
        instance.incrementAll(other);
        assertEquals(1.0, instance.get("a"), EPSILON);
        assertEquals(4.0, instance.get("b"), EPSILON);
        assertEquals(0.5, instance.get("d"), EPSILON);
        assertEquals(6.5, instance.getTotal(), EPSILON);

        instance.decrementAll(other);
        assertEquals(2.0, instance.get("a"), EPSILON);
        assertEquals(1.0, instance.get("b"), EPSILON);
        assertEquals(0.0, instance.get("d"), 0.0);
        assertEquals(4.0, instance.getTotal(), EPSILON);

        instance.setAll(other);
        assertEquals(0.0, instance.get("a"), 0.0);
        assertEquals(3.0, instance.get("b"), EPSILON);
        assertEquals(0.5, instance.get("d"), EPSILON);
        assertEquals(4.5, instance.getTotal(), EPSILON);
    }

    /**
     * Tests that setting a value to infinity again keeps the total infinite.
     */
    @Test
    public void testSetLogInfinityTwice()
    {
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        instance.setLog("a", Double.POSITIVE_INFINITY);
        instance.setLog("a", Double.POSITIVE_INFINITY);
        assertEquals(Double.POSITIVE_INFINITY, instance.getLogTotal(), 0.0);
        instance.setLog("a", 1.0);
        assertEquals(1.0, instance.getLogTotal(), 0.0);
    }

    /**
     * Tests remove.
     */
    @Test
    public void testRemove()
    {
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        instance.set("a", 5.0);
        instance.setLog("b", -1000.0);
        assertEquals(5.0, instance.remove("a"), EPSILON);
        assertFalse(instance.containsKey("a"));
        assertEquals(-1000.0, instance.getLogTotal(), 0.0);
        assertEquals(0.0, instance.remove("a"), 0.0);
        assertEquals(-1000.0, instance.getLogTotal(), 0.0);
        instance.remove("b");
        assertTrue(instance.isEmpty());
        assertEquals(LogMath.LOG_0, instance.getLogTotal(), 0.0);
    }

    /**
     * Tests compact.
     */
    @Test
    public void testCompact()
    {
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        instance.set("a", 1.0);
        instance.setLog("b", -1000.0);
        instance.set("c", 2.0);
        instance.set("a", 0.0);
        assertEquals(3, instance.getDomainSize());
        final double logTotal = instance.getLogTotal();
        instance.compact();
        assertFalse(instance.containsKey("a"));
        assertTrue(instance.containsKey("b"));
        assertEquals(2, instance.getDomainSize());
        assertEquals(logTotal, instance.getLogTotal(), 0.0);
    }

    /**
     * Tests getMeanValue.
     */
    @Test
    public void testGetMeanValue()
    {
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        assertEquals(0.0, instance.getMeanValue(), 0.0);
        instance.set("a", 1.0);
        instance.set("b", 5.0);
        assertEquals(3.0, instance.getMeanValue(), EPSILON);

        // Keys with a value of zero count.
        instance.set("a", 0.0);
        assertEquals(2.5, instance.getMeanValue(), EPSILON);
    }

    /**
     * Tests entrySet.
     */
    @Test
    public void testEntrySet()
    {
        assertTrue(new LogDataDistribution<>().entrySet().isEmpty());

        final LogDataDistribution<String> instance = this.createExample();
        assertEquals(3, instance.entrySet().size());
        final List<String> keys = new ArrayList<>();
        for (LogDataDistribution.LogEntry<String> entry
            : instance.entrySet())
        {
            keys.add(entry.getKey());
            assertEquals(instance.get(entry.getKey()), entry.getValue(),
                EPSILON);
            assertEquals(instance.getLog(entry.getKey()),
                entry.getLogValue(), 0.0);
        }
        assertEquals(Arrays.asList("a", "b", "c"), keys);

        // Setting the value of an entry keeps the total in step.
        for (ScalarMap.Entry<String> entry : instance.entrySet())
        {
            entry.setValue(entry.getValue() * 10.0);
        }
        assertEquals(20.0, instance.get("a"), EPSILON);
        assertEquals(40.0, instance.getTotal(), EPSILON);
        for (LogDataDistribution.LogEntry<String> entry
            : instance.entrySet())
        {
            entry.setLogValue(-1000.0);
        }
        assertEquals(-1000.0, instance.getLog("b"), 0.0);
        assertEquals(-1000.0 + Math.log(3.0), instance.getLogTotal(),
            EPSILON);
    }

    /**
     * Tests asMap.
     */
    @Test
    public void testAsMap()
    {
        assertTrue(new LogDataDistribution<>().asMap().isEmpty());

        final LogDataDistribution<String> tiny = this.createTiny();
        final Map<String, UnsignedLogNumber> result = tiny.asMap();
        assertEquals(3, result.size());
        assertEquals(-1000.0, result.get("a").getLogValue(), 0.0);
        assertTrue(result.containsKey("a"));
        assertFalse(result.containsKey("d"));
        assertNull(result.get("d"));
    }

    /**
     * Tests that the map, keys and entries cannot be used to make changes
     * that would leave the total wrong.
     */
    @Test
    public void testViewsKeepTotal()
    {
        final LogDataDistribution<String> instance = this.createExample();
        final Map<String, UnsignedLogNumber> map = instance.asMap();
        assertThrows(UnsupportedOperationException.class,
            () -> map.put("a", UnsignedLogNumber.createFromValue(9.0)));
        assertThrows(UnsupportedOperationException.class,
            () -> map.remove("a"));
        assertThrows(UnsupportedOperationException.class, map::clear);
        assertThrows(UnsupportedOperationException.class,
            () -> map.keySet().remove("a"));
        assertThrows(UnsupportedOperationException.class,
            () -> map.values().clear());
        assertThrows(UnsupportedOperationException.class,
            () -> instance.keySet().remove("a"));
        assertThrows(UnsupportedOperationException.class,
            () -> instance.getDomain().clear());
        assertThrows(UnsupportedOperationException.class,
            () -> instance.entrySet().clear());
        assertEquals(3, instance.size());

        // The numbers in the map are copies.
        map.get("a").setValue(100.0);
        for (UnsignedLogNumber value : map.values())
        {
            value.setValue(100.0);
        }
        assertEquals(2.0, instance.get("a"), EPSILON);
        assertEquals(4.0, instance.getTotal(), EPSILON);

        // The views follow later changes.
        final Set<String> keys = instance.keySet();
        instance.increment("d");
        assertEquals(4, map.size());
        assertTrue(map.containsKey("d"));
        assertTrue(keys.contains("d"));
    }

    /**
     * Tests getDomain and getDomainSize.
     */
    @Test
    public void testGetDomain()
    {
        final LogDataDistribution<String> instance = this.createExample();
        assertEquals(new LinkedHashSet<>(Arrays.asList("a", "b", "c")),
            instance.getDomain());
        assertEquals(3, instance.getDomainSize());
        instance.set("a", 0.0);
        assertEquals(3, instance.getDomainSize());
        assertEquals(0, new LogDataDistribution<>().getDomainSize());
    }

    /**
     * Tests sample.
     */
    @Test
    public void testSample()
    {
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        assertNull(instance.sample(this.random));
        instance.set("a", 1.0);
        instance.set("a", 0.0);
        assertNull(instance.sample(this.random));

        // Keys with a value of zero are never sampled, even at the ends of
        // the range of the random number generator.
        instance.set("b", 3.0);
        instance.set("c", 1.0);
        instance.set("c", 0.0);
        assertEquals("b", instance.sample(this.createFixedRandom(0.0)));
        assertEquals("b", instance.sample(
            this.createFixedRandom(Math.nextDown(1.0))));

        // Tiny values are sampled by their fractions.
        final LogDataDistribution<String> tiny = this.createTiny();
        final DefaultDataDistribution<String> samples =
            new DefaultDataDistribution<>();
        for (int i = 0; i < 10000; i++)
        {
            samples.increment(tiny.sample(this.random));
        }
        assertEquals(tiny.getFraction("a"), samples.getFraction("a"), 0.02);
        assertEquals(tiny.getFraction("b"), samples.getFraction("b"), 0.02);
        assertEquals(tiny.getFraction("c"), samples.getFraction("c"), 0.02);
        assertEquals("a", tiny.sample(this.createFixedRandom(0.0)));
        assertEquals("c", tiny.sample(
            this.createFixedRandom(Math.nextDown(1.0))));
    }

    /**
     * Tests sample with a count and sampleInto.
     */
    @Test
    public void testSampleInto()
    {
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        assertEquals(Arrays.asList(null, null),
            instance.sample(this.random, 2));

        final LogDataDistribution<String> tiny = this.createTiny();
        tiny.setLog("d", -999.0);
        tiny.set("d", 0.0);
        final List<String> output = tiny.sample(this.random, 10000);
        assertEquals(10000, output.size());
        final DefaultDataDistribution<String> samples =
            new DefaultDataDistribution<>(output);
        assertEquals(0.0, samples.get("d"), 0.0);
        assertEquals(tiny.getFraction("a"), samples.getFraction("a"), 0.02);
        assertEquals(tiny.getFraction("b"), samples.getFraction("b"), 0.02);
        assertEquals(tiny.getFraction("c"), samples.getFraction("c"), 0.02);
    }

    /**
     * Tests toInfiniteVector and fromInfiniteVector.
     */
    @Test
    public void testInfiniteVector()
    {
        final InfiniteVector<String> vector =
            this.createExample().toInfiniteVector();
        assertEquals(2.0, vector.get("a"), EPSILON);
        assertEquals(1.0, vector.get("c"), EPSILON);
        assertEquals(4.0, vector.sum(), EPSILON);

        final DefaultInfiniteVector<String> other =
            new DefaultInfiniteVector<>();
        other.set("x", 1.5);
        other.set("y", -1.0);
        final LogDataDistribution<String> instance = this.createExample();
        instance.fromInfiniteVector(other);
        assertFalse(instance.containsKey("a"));
        assertEquals(1.5, instance.get("x"), EPSILON);
        assertEquals(0.0, instance.get("y"), 0.0);
        assertEquals(1.5, instance.getTotal(), EPSILON);
    }

    /**
     * Tests the probability mass function.
     */
    @Test
    public void testPMF()
    {
        final LogDataDistribution<String> instance = this.createTiny();
        final LogDataDistribution.PMF<String> pmf =
            instance.getProbabilityFunction();
        assertNotSame(pmf, instance.getProbabilityFunction());
        assertSame(pmf, pmf.getProbabilityFunction());
        assertEquals(instance.getFraction("a"), pmf.evaluate("a"), 0.0);
        assertEquals(instance.getLogFraction("b"), pmf.logEvaluate("b"),
            0.0);
        assertEquals(0.0, pmf.evaluate("d"), 0.0);
        assertEquals(LogMath.LOG_0, pmf.logEvaluate("d"), 0.0);

        // The PMF is a copy.
        instance.setLog("a", 0.0);
        assertEquals(-1000.0, pmf.getLog("a"), 0.0);

        assertTrue(new LogDataDistribution.PMF<String>().isEmpty());
        assertTrue(new LogDataDistribution.PMF<String>(3).isEmpty());
        assertEquals(4.0, new LogDataDistribution.PMF<>(
            Arrays.asList("a", "b", "a", "c")).getTotal(), EPSILON);
        final DataDistribution<String> data =
            new DefaultDataDistribution<>(Arrays.asList("a", "a"));
        assertEquals(2.0, new LogDataDistribution.PMF<>(data).get("a"),
            EPSILON);
    }

    /**
     * Tests the estimators.
     */
    @Test
    public void testEstimators()
    {
        final LogDataDistribution.Estimator<String> estimator =
            this.createExample().getEstimator();
        LogDataDistribution.PMF<String> result =
            estimator.learn(Arrays.asList("a", "b", "a"));
        assertEquals(2.0, result.get("a"), EPSILON);
        assertEquals(1.0, result.get("b"), EPSILON);
        assertEquals(3.0, result.getTotal(), EPSILON);
        assertTrue(estimator.learn(new ArrayList<>()).isEmpty());

        final LogDataDistribution.WeightedEstimator<String> weighted =
            new LogDataDistribution.WeightedEstimator<>();
        final List<WeightedValue<String>> data = Arrays.asList(
            new DefaultWeightedValue<>("a", 0.5),
            new DefaultWeightedValue<>("b", 2.0),
            new DefaultWeightedValue<>("a", 1.0));
        result = weighted.learn(data);
        assertEquals(1.5, result.get("a"), EPSILON);
        assertEquals(2.0, result.get("b"), EPSILON);
        assertEquals(3.5, result.getTotal(), EPSILON);
    }

    /**
     * Tests the factory.
     */
    @Test
    public void testDefaultFactory()
    {
        LogDataDistribution.DefaultFactory<String> factory =
            new LogDataDistribution.DefaultFactory<>();
        assertEquals(LogDataDistribution.DEFAULT_INITIAL_CAPACITY,
            factory.getInitialDomainCapacity());
        assertTrue(factory.create().isEmpty());
        assertNotSame(factory.create(), factory.create());

        factory = new LogDataDistribution.DefaultFactory<>(3);
        assertEquals(3, factory.getInitialDomainCapacity());
        factory.setInitialDomainCapacity(5);
        assertEquals(5, factory.getInitialDomainCapacity());

        boolean exceptionThrown = false;
        try
        {
            factory.setInitialDomainCapacity(0);
        }
        catch (IllegalArgumentException e)
        {
            exceptionThrown = true;
        }
        finally
        {
            assertTrue(exceptionThrown);
        }
        assertEquals(5, factory.getInitialDomainCapacity());
    }

    /**
     * Tests getMaxValueKey and getMinValueKey with a null key.
     */
    @Test
    public void testGetMaxAndMinValueKeyNull()
    {
        final LogDataDistribution<String> instance =
            new LogDataDistribution<>();
        instance.set(null, 7.0);
        instance.set("a", 3.0);
        assertNull(instance.getMaxValueKey());
        assertEquals("a", instance.getMinValueKey());
        assertEquals(7.0, instance.getMaxValue(), 1e-14);

        instance.set(null, 2.0);
        assertEquals("a", instance.getMaxValueKey());
        assertNull(instance.getMinValueKey());
        assertEquals(2.0, instance.getMinValue(), 1e-14);
    }
}
