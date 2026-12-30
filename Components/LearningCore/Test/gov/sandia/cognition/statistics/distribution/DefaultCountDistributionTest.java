/*
 * File:            DefaultCountDistributionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2015 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.math.matrix.DefaultInfiniteVector;
import gov.sandia.cognition.math.matrix.InfiniteVector;
import gov.sandia.cognition.statistics.CountDistribution;
import gov.sandia.cognition.testutil.CloneChecker;
import gov.sandia.cognition.testutil.PropertyChecker;
import gov.sandia.cognition.testutil.RandomUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link DefaultCountDistribution}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class DefaultCountDistributionTest
    extends Object
{

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public DefaultCountDistributionTest()
    {
        super();
    }

    /**
     * Creates an empty distribution.
     *
     * @return
     *      An empty distribution.
     */
    public DefaultCountDistribution<String> createEmpty()
    {
        return new DefaultCountDistribution<>();
    }

    /**
     * Creates an example distribution with counts a: 2, b: 1, c: 1.
     *
     * @return
     *      The example distribution.
     */
    public DefaultCountDistribution<String> createExample()
    {
        return new DefaultCountDistribution<>(
            Arrays.asList("a", "b", "a", "c"));
    }

    /**
     * Test of constructors of class DefaultCountDistribution.
     */
    @Test
    public void testConstructors()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertTrue(instance.isEmpty());

        instance = new DefaultCountDistribution<>(11);
        assertTrue(instance.isEmpty());

        instance = new DefaultCountDistribution<>(
            Arrays.asList("a", "b", "a", "c"));
        assertEquals(2, instance.get("a"));
        assertEquals(1, instance.get("b"));
        assertEquals(1, instance.get("c"));
        assertEquals(4, instance.getTotal());

        instance = new DefaultCountDistribution<>(instance);
        assertEquals(2, instance.get("a"));
        assertEquals(1, instance.get("b"));
        assertEquals(1, instance.get("c"));
        assertEquals(4, instance.getTotal());
    }
    /**
     * Test of clone method, of class DefaultCountDistribution.
     */
    @Test
    public void testClone()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        CloneChecker.check(instance);
        DefaultCountDistribution<String> clone = instance.clone();
        assertNotSame(clone, instance.clone());

        assertTrue(instance.isEmpty());
        assertTrue(clone.isEmpty());
        clone.increment("a");
        assertTrue(instance.isEmpty());
        assertEquals(1, clone.getTotal());

        // The clone has its own counts and total.
        instance = this.createExample();
        CloneChecker.check(instance);
        clone = instance.clone();
        assertEquals(4, clone.getTotal());
        assertEquals(2, clone.get("a"));
        clone.increment("a");
        clone.decrement("b");
        assertEquals(4, clone.getTotal());
        assertEquals(3, clone.get("a"));
        assertEquals(4, instance.getTotal());
        assertEquals(2, instance.get("a"));
        assertEquals(1, instance.get("b"));
    }

    /**
     * Test of increment method, of class DefaultCountDistribution.
     */
    @Test
    public void testIncrement()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertEquals(0, instance.getTotal());

        assertEquals(1, instance.increment("a"));
        assertEquals(2, instance.increment("a"));
        assertEquals(7, instance.increment("a", 5));
        assertEquals(7, instance.get("a"));
        assertEquals(7, instance.getTotal());
        assertEquals(1, instance.increment("b"));
        assertEquals(1, instance.get("b"));
        assertEquals(8, instance.getTotal());
        assertEquals(1, instance.increment("c", 1));
        assertEquals(4, instance.increment("c", 3));
        assertEquals(4, instance.get("c"));
        assertEquals(12, instance.getTotal());
        assertEquals(2, instance.increment("c", -2));
        assertEquals(2, instance.get("c"));
        assertEquals(10, instance.getTotal());
        assertEquals(2, instance.increment("c", 0));
        assertEquals(2, instance.get("c"));
        assertEquals(10, instance.getTotal());

        assertEquals(0, instance.increment("d", -2));
        assertEquals(0, instance.get("d"));
        assertEquals(10, instance.getTotal());

        assertEquals(3, instance.getDomain().size());
    }

    /**
     * Test of decrement method, of class DefaultCountDistribution.
     */
    @Test
    public void testDecrement()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertEquals(0, instance.getTotal());

        assertEquals(1, instance.increment("a"));
        assertEquals(2, instance.increment("a"));
        assertEquals(7, instance.increment("a", 5));
        assertEquals(7, instance.get("a"));
        assertEquals(7, instance.getTotal());
        assertEquals(1, instance.increment("b"));
        assertEquals(1, instance.get("b"));
        assertEquals(8, instance.getTotal());
        assertEquals(1, instance.increment("c", 1));
        assertEquals(4, instance.decrement("c", -3));
        assertEquals(4, instance.get("c"));
        assertEquals(12, instance.getTotal());
        assertEquals(2, instance.decrement("c", 2));
        assertEquals(2, instance.get("c"));
        assertEquals(10, instance.getTotal());
        assertEquals(2, instance.decrement("c", 0));
        assertEquals(2, instance.get("c"));
        assertEquals(10, instance.getTotal());

        assertEquals(0, instance.decrement("d", 2));
        assertEquals(0, instance.get("d"));
        assertEquals(10, instance.getTotal());

        assertEquals(3, instance.getDomain().size());
    }


    /**
     * Test of asMap method, of class DefaultCountDistribution.
     */
    @Test
    public void testAsMap()
    {
        DefaultCountDistribution<String> instance = this.createEmpty();
        assertTrue(instance.asMap().isEmpty());

        instance = this.createExample();
        Map<String, ? extends Number> result = instance.asMap();
        assertEquals(3, result.size());
        assertEquals(2, result.get("a").longValue());
        assertEquals(1, result.get("b").longValue());
        assertEquals(1, result.get("c").longValue());
        assertTrue(result.containsKey("a"));
        assertFalse(result.containsKey("d"));
        assertNull(result.get("d"));
        assertEquals("{a=2, b=1, c=1}", result.toString());
    }

    /**
     * Tests getTopValueKeys and getBottomValueKeys.
     */
    @Test
    public void testGetTopAndBottomValueKeys()
    {
        assertTrue(this.createEmpty().getTopValueKeys(3).isEmpty());
        assertTrue(this.createEmpty().getBottomValueKeys(3).isEmpty());

        final DefaultCountDistribution<String> instance =
            this.createExample();
        instance.increment("d", 5);
        assertEquals(Arrays.asList("d", "a", "b"),
            instance.getTopValueKeys(3));
        assertEquals(Arrays.asList("b", "c", "a"),
            instance.getBottomValueKeys(3));
        assertEquals(4, instance.getTopValueKeys(10).size());
        assertTrue(instance.getTopValueKeys(0).isEmpty());

        // These counts are the same when converted to a double.
        final long large = 1L << 53;
        instance.set("b", large);
        instance.set("c", large + 1);
        assertEquals(Arrays.asList("c", "b"), instance.getTopValueKeys(2));
    }

    /**
     * Tests that the map, keys and entries cannot be used to make changes
     * that would leave the total wrong.
     */
    @Test
    public void testViewsKeepTotal()
    {
        final DefaultCountDistribution<String> instance = this.createExample();
        final Map<String, ? extends Number> map = instance.asMap();
        assertThrows(UnsupportedOperationException.class,
            () -> map.put("a", null));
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
        assertEquals(4, instance.getTotal());

        // The views follow later changes.
        final Set<String> keys = instance.keySet();
        instance.increment("d");
        assertEquals(4, map.size());
        assertTrue(map.containsKey("d"));
        assertTrue(keys.contains("d"));
    }

    /**
     * Test of entrySet method, of class DefaultCountDistribution.
     */
    @Test
    public void testEntrySet()
    {
        DefaultCountDistribution<String> instance = this.createEmpty();
        assertTrue(instance.entrySet().isEmpty());

        instance = this.createExample();
        assertEquals(3, instance.entrySet().size());

        // Setting the value of an entry keeps the total in step.
        for (CountDistribution.Entry<String> entry : instance.entrySet())
        {
            entry.setValue(entry.getValue() * 10);
        }
        assertEquals(20, instance.get("a"));
        assertEquals(10, instance.get("b"));
        assertEquals(10, instance.get("c"));
        assertEquals(40, instance.getTotal());

        for (CountDistribution.Entry<String> entry : instance.entrySet())
        {
            entry.setValue(-1);
        }
        assertEquals(3, instance.size());
        assertEquals(0, instance.get("a"));
        assertEquals(0, instance.getTotal());
    }

    /**
     * Test of keySet method, of class DefaultCountDistribution.
     */
    @Test
    public void testKeySet()
    {
        DefaultCountDistribution<String> instance = this.createEmpty();
        assertTrue(instance.keySet().isEmpty());

        instance = this.createExample();
        Set<String> result = instance.keySet();
        assertEquals(3, result.size());
        assertTrue(result.containsAll(Arrays.asList("a", "b", "c")));
    }

    /**
     * Test of containsKey method, of class DefaultCountDistribution.
     */
    @Test
    public void testContainsKey()
    {
        DefaultCountDistribution<String> instance = this.createEmpty();
        assertFalse(instance.containsKey("a"));
        assertFalse(instance.containsKey("b"));
        assertFalse(instance.containsKey("c"));
        assertFalse(instance.containsKey("d"));

        instance = this.createExample();
        assertTrue(instance.containsKey("a"));
        assertTrue(instance.containsKey("b"));
        assertTrue(instance.containsKey("c"));
        assertFalse(instance.containsKey("d"));
    }

    /**
     * Test of size method, of class DefaultCountDistribution.
     */
    @Test
    public void testSize()
    {
        DefaultCountDistribution<String> instance = this.createEmpty();
        assertEquals(0, instance.size());

        instance = this.createExample();
        assertEquals(3, instance.size());
    }

    /**
     * Test of compact method, of class DefaultCountDistribution.
     */
    @Test
    public void testCompact()
    {
        DefaultCountDistribution<String> instance = this.createEmpty();
        instance.compact();
        assertTrue(instance.isEmpty());

        instance.increment("a", 3);
        instance.increment("b");
        instance.compact();
        assertEquals(2, instance.getDomainSize());
        assertEquals(4, instance.getTotal());
        assertEquals(3, instance.get("a"));
        assertEquals(1, instance.get("b"));

        instance.decrement("a");
        instance.decrement("b");
        assertEquals(2, instance.getDomainSize());
        assertEquals(2, instance.getTotal());
        assertEquals(2, instance.get("a"));
        assertEquals(0, instance.get("b"));

        instance.compact();
        assertEquals(1, instance.getDomainSize());
        assertEquals(2, instance.getTotal());
        assertEquals(2, instance.get("a"));
        assertEquals(0, instance.get("b"));
    }

    /**
     * Test of setAll method, of class DefaultCountDistribution.
     */
    @Test
    public void testSetAll()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        instance.setAll(Arrays.asList("a", "b", "c"), 5);
        assertEquals(15, instance.getTotal());
        assertEquals(5, instance.get("a"));
        assertEquals(5, instance.get("b"));
        assertEquals(5, instance.get("c"));
        assertEquals(0, instance.get("d"));

        instance.setAll(this.createExample());
        assertEquals(this.createExample().asMap(), instance.asMap());
        assertEquals(4, instance.getTotal());
        instance.setAll(new DefaultCountDistribution<>(Arrays.asList("d")));
        assertEquals(4, instance.getDomainSize());
        assertEquals(5, instance.getTotal());
    }

    /**
     * Tests that a count or total that is too large for a long is an error
     * that leaves the distribution as it was.
     */
    @Test
    public void testOverflow()
    {
        final DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        instance.set("a", Long.MAX_VALUE - 1);
        assertEquals(Long.MAX_VALUE, instance.increment("a"));

        // The count is too large.
        assertThrows(ArithmeticException.class,
            () -> instance.increment("a"));
        // The counts fit, but the total is too large.
        assertThrows(ArithmeticException.class,
            () -> instance.increment("b"));
        assertThrows(ArithmeticException.class,
            () -> instance.set("b", 1));
        assertEquals(1, instance.getDomainSize());
        assertEquals(Long.MAX_VALUE, instance.get("a"));
        assertEquals(Long.MAX_VALUE, instance.getTotal());

        // Replacing or lowering a large count still works.
        instance.set("a", Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, instance.getTotal());
        instance.set("a", Long.MAX_VALUE - 2);
        instance.set("b", 1);
        assertThrows(ArithmeticException.class,
            () -> instance.set("b", 3));
        assertEquals(1, instance.get("b"));
        assertEquals(Long.MAX_VALUE - 1, instance.getTotal());
        assertEquals(0, instance.increment("a", Long.MIN_VALUE));
        assertEquals(1, instance.getTotal());
    }

    /**
     * Tests remove.
     */
    @Test
    public void testRemove()
    {
        final DefaultCountDistribution<String> instance =
            this.createExample();
        assertEquals(2, instance.remove("a"));
        assertFalse(instance.containsKey("a"));
        assertEquals(2, instance.getDomainSize());
        assertEquals(2, instance.getTotal());
        assertEquals(0.5, instance.getFraction("b"), 0.0);
        assertEquals(0, instance.remove("a"));
        assertEquals(2, instance.getTotal());

        // Other keys with a value of zero are kept.
        instance.set("b", 0);
        assertEquals(1, instance.remove("c"));
        assertTrue(instance.containsKey("b"));
        assertEquals(0, instance.getTotal());
        assertEquals(0, instance.remove("b"));
        assertTrue(instance.isEmpty());
    }

    /**
     * Test of incrementAll method, of class DefaultCountDistribution.
     */
    @Test
    public void testIncrementAll()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        instance.incrementAll(Arrays.asList());
        assertTrue(instance.isEmpty());

        instance.incrementAll(Arrays.asList("a", "b", "a", "c"));
        assertEquals(3, instance.getDomainSize());
        assertEquals(4, instance.getTotal());
        assertEquals(2, instance.get("a"));
        assertEquals(1, instance.get("b"));
        assertEquals(1, instance.get("c"));

        instance.incrementAll(
            new DefaultCountDistribution<>(Arrays.asList("a", "d", "c")));
        assertEquals(4, instance.getDomainSize());
        assertEquals(7, instance.getTotal());
        assertEquals(3, instance.get("a"));
        assertEquals(1, instance.get("b"));
        assertEquals(2, instance.get("c"));
        assertEquals(1, instance.get("d"));
    }


    /**
     * Test of decrementAll method, of class DefaultCountDistribution.
     */
    @Test
    public void testDecrementAll()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        instance.decrementAll(Arrays.asList());
        assertTrue(instance.isEmpty());

        instance.incrementAll(Arrays.asList("a", "b", "a", "c", "d"));
        instance.decrementAll(Arrays.asList("a", "c"));
        assertEquals(3, instance.getTotal());
        assertEquals(1, instance.get("a"));
        assertEquals(1, instance.get("b"));
        assertEquals(0, instance.get("c"));
        assertEquals(1, instance.get("d"));

        instance.decrementAll(
            new DefaultCountDistribution<>(Arrays.asList("d", "a")));
        assertEquals(1, instance.getTotal());
        assertEquals(0, instance.get("a"));
        assertEquals(1, instance.get("b"));
        assertEquals(0, instance.get("c"));
        assertEquals(0, instance.get("d"));
    }

    /**
     * Test of set method, of class DefaultCountDistribution.
     */
    @Test
    public void testSet()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertEquals(0, instance.getTotal());

        instance.set("a", 7);
        assertEquals(7, instance.get("a"));
        assertEquals(7, instance.getTotal());

        instance.set("b", 1);
        assertEquals(1, instance.get("b"));
        assertEquals(8, instance.getTotal());

        instance.set("c", 4);
        assertEquals(4, instance.get("c"));
        assertEquals(12, instance.getTotal());

        instance.set("c", 2);
        assertEquals(2, instance.get("c"));
        assertEquals(10, instance.getTotal());

        instance.set("d", 0);
        assertEquals(0, instance.get("d"));
        assertEquals(10, instance.getTotal());

        assertEquals(3, instance.getDomain().size());
    }

    /**
     * Test of getTotal method, of class DefaultCountDistribution.
     */
    @Test
    public void testGetTotal()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertEquals(0, instance.getTotal());

        instance.increment("a");
        assertEquals(1, instance.getTotal());

        instance.increment("a");
        assertEquals(2, instance.getTotal());

        instance.increment("b");
        assertEquals(3, instance.getTotal());

        instance.increment("c", 2);
        assertEquals(5, instance.getTotal());

        instance.decrement("b");
        assertEquals(4, instance.getTotal());

        instance.decrement("a", 2);
        assertEquals(2, instance.getTotal());

        instance.set("c", 0);
        assertEquals(0, instance.getTotal());
    }

    /**
     * Test of clear method, of class DefaultCountDistribution.
     */
    @Test
    public void testClear()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertTrue(instance.isEmpty());

        instance.increment("a", 2);
        assertFalse(instance.isEmpty());

        instance.clear();
        assertTrue(instance.isEmpty());
        assertEquals(0, instance.getTotal());
        assertEquals(0, instance.get("a"));

    }

    /**
     * Test of getEstimator method, of class DefaultCountDistribution.
     */
    @Test
    public void testGetEstimator()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertNotNull(instance.getEstimator());
        assertNotSame(instance.getEstimator(), instance.getEstimator());
        DefaultCountDistribution<String> estimated =
            instance.getEstimator().learn(Arrays.asList("a", "b", "a"));
        assertEquals(3, estimated.getTotal());
        assertEquals(2, estimated.get("a"));
        assertEquals(1, estimated.get("b"));
    }

    /**
     * Test of getProbabilityFunction method, of class DefaultCountDistribution.
     */
    @Test
    public void testGetProbabilityFunction()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertEquals(0.0, instance.getProbabilityFunction().getTotal(), 0.0);
        assertNotSame(instance.getProbabilityFunction(),
            instance.getProbabilityFunction());

        instance.incrementAll(Arrays.asList("a", "b", "b", "c"));
        assertEquals(0.25,
            instance.getProbabilityFunction().evaluate("a"), 0.0);
        assertEquals(0.5,
            instance.getProbabilityFunction().evaluate("b"), 0.0);
        assertEquals(0.25,
            instance.getProbabilityFunction().evaluate("c"), 0.0);
        assertEquals(0.0,
            instance.getProbabilityFunction().evaluate("d"), 0.0);
    }

    /**
     * Test of getMeanValue method, of class DefaultCountDistribution.
     */
    @Test
    public void testGetMeanValue()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertEquals(0.0, instance.getMeanValue(), 0.0);

        instance.increment("a", 2);
        instance.increment("b", 1);
        instance.increment("c", 2);
        instance.increment("d", 1);
        instance.set("e", 0);

        assertEquals(1.5, instance.getMeanValue(), 0.0);
    }

    @Test
    public void testGetDomain()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertTrue(instance.getDomain().isEmpty());
        assertFalse(instance.getDomain().contains("a"));
        assertFalse(instance.getDomain().contains("b"));
        assertFalse(instance.getDomain().contains("c"));

        instance.increment("a");
        assertEquals(1, instance.getDomain().size());
        assertTrue(instance.getDomain().contains("a"));
        assertFalse(instance.getDomain().contains("b"));
        assertFalse(instance.getDomain().contains("c"));

        instance.increment("a");
        assertEquals(1, instance.getDomain().size());
        assertTrue(instance.getDomain().contains("a"));
        assertFalse(instance.getDomain().contains("b"));
        assertFalse(instance.getDomain().contains("c"));

        instance.increment("b");
        assertEquals(2, instance.getDomain().size());
        assertTrue(instance.getDomain().contains("a"));
        assertTrue(instance.getDomain().contains("b"));
        assertFalse(instance.getDomain().contains("c"));

        instance.increment("c", 4);
        assertEquals(3, instance.getDomain().size());
        assertTrue(instance.getDomain().contains("a"));
        assertTrue(instance.getDomain().contains("b"));
        assertTrue(instance.getDomain().contains("c"));

        instance.decrement("a", 2);
        assertEquals(3, instance.getDomain().size());
        assertTrue(instance.getDomain().contains("a"));
        assertTrue(instance.getDomain().contains("b"));
        assertTrue(instance.getDomain().contains("c"));

        instance.decrement("c", 4);
        assertEquals(3, instance.getDomain().size());
        instance.compact();
        assertFalse(instance.getDomain().contains("a"));
        assertTrue(instance.getDomain().contains("b"));
        assertFalse(instance.getDomain().contains("c"));

        instance.decrement("b", 1);
        assertEquals(1, instance.getDomain().size());
        assertFalse(instance.getDomain().contains("a"));
        assertTrue(instance.getDomain().contains("b"));
        assertFalse(instance.getDomain().contains("c"));
        instance.compact();
        assertFalse(instance.getDomain().contains("a"));
        assertFalse(instance.getDomain().contains("b"));
        assertFalse(instance.getDomain().contains("c"));
    }

    /**
     * Test of getDomainSize method, of class DefaultCountDistribution.
     */
    @Test
    public void testGetDomainSize()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertEquals(0, instance.getDomainSize());

        instance.increment("a");
        assertEquals(1, instance.getDomainSize());

        instance.increment("a");
        assertEquals(1, instance.getDomainSize());

        instance.increment("b");
        assertEquals(2, instance.getDomainSize());

        instance.increment("c", 4);
        assertEquals(3, instance.getDomainSize());

        instance.decrement("a", 2);
        assertEquals(3, instance.getDomainSize());

        instance.decrement("c", 4);
        assertEquals(3, instance.getDomainSize());

        instance.decrement("b", 1);
        assertEquals(3, instance.getDomainSize());
        instance.compact();
        assertEquals(0, instance.getDomainSize());
    }

    /**
     * Test of isEmpty method, of class DefaultCountDistribution.
     */
    @Test
    public void testIsEmpty()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertTrue(instance.isEmpty());

        instance.increment("a");
        assertFalse(instance.isEmpty());

        instance.increment("a");
        assertFalse(instance.isEmpty());

        instance.increment("b");
        assertFalse(instance.isEmpty());

        instance.decrement("a", 2);
        assertFalse(instance.isEmpty());

        instance.decrement("b", 1);
        assertFalse(instance.isEmpty());

        instance.compact();
        assertTrue(instance.isEmpty());
    }

    @Test
    public void testGetFraction()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertEquals(0.0, instance.getFraction("a"), 0.0);
        assertEquals(0.0, instance.getFraction("b"), 0.0);
        assertEquals(0.0, instance.getFraction("c"), 0.0);
        assertEquals(0.0, instance.getFraction("d"), 0.0);

        instance.increment("a");
        assertEquals(1 / 1.0, instance.getFraction("a"), 0.0);

        instance.increment("a");
        assertEquals(2 / 2.0, instance.getFraction("a"), 0.0);

        instance.increment("b");
        assertEquals(2 / 3.0, instance.getFraction("a"), 0.0);
        assertEquals(1 / 3.0, instance.getFraction("b"), 0.0);

        instance.increment("c", 4);
        assertEquals(2 / 7.0, instance.getFraction("a"), 0.0);
        assertEquals(1 / 7.0, instance.getFraction("b"), 0.0);
        assertEquals(4 / 7.0, instance.getFraction("c"), 0.0);

        instance.increment("a", 2);
        assertEquals(4 / 9.0, instance.getFraction("a"), 0.0);
        assertEquals(1 / 9.0, instance.getFraction("b"), 0.0);
        assertEquals(4 / 9.0, instance.getFraction("c"), 0.0);

        instance.decrement("a");
        assertEquals(3 / 8.0, instance.getFraction("a"), 0.0);
        assertEquals(1 / 8.0, instance.getFraction("b"), 0.0);
        assertEquals(4 / 8.0, instance.getFraction("c"), 0.0);

        instance.decrement("c", 3);
        assertEquals(3 / 5.0, instance.getFraction("a"), 0.0);
        assertEquals(1 / 5.0, instance.getFraction("b"), 0.0);
        assertEquals(1 / 5.0, instance.getFraction("c"), 0.0);

        instance.decrement("b", 1);
        assertEquals(3 / 4.0, instance.getFraction("a"), 0.0);
        assertEquals(0 / 4.0, instance.getFraction("b"), 0.0);
        assertEquals(1 / 4.0, instance.getFraction("c"), 0.0);

        instance.increment("d");
        assertEquals(3 / 5.0, instance.getFraction("a"), 0.0);
        assertEquals(0 / 5.0, instance.getFraction("b"), 0.0);
        assertEquals(1 / 5.0, instance.getFraction("c"), 0.0);
        assertEquals(1 / 5.0, instance.getFraction("d"), 0.0);
    }


    /**
     * Test of getLogFraction method, of class DefaultCountDistribution.
     */
    @Test
    public void testGetLogFraction()
    {
        double epsilon = 1e-10;
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertEquals(Double.NEGATIVE_INFINITY,
            instance.getLogFraction("a"), 0.0);
        assertEquals(Double.NEGATIVE_INFINITY,
            instance.getLogFraction("b"), 0.0);
        assertEquals(Double.NEGATIVE_INFINITY,
            instance.getLogFraction("c"), 0.0);
        assertEquals(Double.NEGATIVE_INFINITY,
            instance.getLogFraction("d"), 0.0);

        instance.increment("a", 4);
        instance.increment("b");
        instance.increment("c", 4);
        assertEquals(Math.log(4 / 9.0), instance.getLogFraction("a"), epsilon);
        assertEquals(Math.log(1 / 9.0), instance.getLogFraction("b"), epsilon);
        assertEquals(Math.log(4 / 9.0), instance.getLogFraction("c"), epsilon);
        assertEquals(Double.NEGATIVE_INFINITY,
            instance.getLogFraction("d"), 0.0);
    }

    @Test
    public void testGetEntropy()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();

        assertEquals(0.0, instance.getEntropy(), 0.0);

        instance.increment("a");
        assertEquals(0.0, instance.getEntropy(), 0.0);

        instance.increment("a");
        assertEquals(0.0, instance.getEntropy(), 0.0);

        instance.increment("b");
        assertEquals(0.9183, instance.getEntropy(), 0.0001);

        instance.increment("c");
        assertEquals(1.5000, instance.getEntropy(), 0.0001);

        instance.increment("c", 4);
        assertEquals(1.2988, instance.getEntropy(), 0.0001);

        instance.increment("d", 1);
        assertEquals(1.6577, instance.getEntropy(), 0.0001);
    }

    @Test
    public void testGetMinValue()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();

        assertEquals(0, instance.getMinValue());

        instance.increment("a");
        assertEquals(1, instance.getMinValue());
        instance.increment("b");
        assertEquals(1, instance.getMinValue());
        instance.increment("b");
        assertEquals(1, instance.getMinValue());
        instance.increment("a", 3);
        assertEquals(2, instance.getMinValue());
    }

    @Test
    public void testGetMaxValue()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();

        assertEquals(0, instance.getMaxValue());

        instance.increment("a");
        assertEquals(1, instance.getMaxValue());
        instance.increment("b");
        assertEquals(1, instance.getMaxValue());
        instance.increment("b");
        assertEquals(2, instance.getMaxValue());
        instance.increment("c", 7);
        assertEquals(7, instance.getMaxValue());
    }

    @Test
    public void testGetMinValueKey()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertNull(instance.getMinValueKey());

        instance.increment("a");
        assertEquals("a", instance.getMinValueKey());
        instance.increment("b");
        // a should be the first value encountered.
        assertEquals("a", instance.getMinValueKey());
        instance.increment("b");
        assertEquals("a", instance.getMinValueKey());
        instance.increment("a", 3);
        assertEquals("b", instance.getMinValueKey());
    }

    @Test
    public void testGetMaxValueKey()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertNull(instance.getMaxValueKey());

        instance.increment("a");
        assertEquals("a", instance.getMaxValueKey());
        instance.increment("b");
        // a should be the first value encountered.
        assertEquals("a", instance.getMaxValueKey());
        instance.increment("b");
        assertEquals("b", instance.getMaxValueKey());
        instance.increment("c", 7);
        assertEquals("c", instance.getMaxValueKey());
    }

    @Test
    public void testGetMinValueKeys()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertTrue(instance.getMinValueKeys().isEmpty());

        instance.increment("a");
        assertEquals(1, instance.getMinValueKeys().size());
        assertTrue(instance.getMinValueKeys().contains("a"));
        instance.increment("b");
        instance.increment("c", 7);
        assertEquals(2, instance.getMinValueKeys().size());
        assertTrue(instance.getMinValueKeys().contains("a"));
        assertTrue(instance.getMinValueKeys().contains("b"));
        instance.increment("a");
        assertEquals(1, instance.getMinValueKeys().size());
        assertTrue(instance.getMinValueKeys().contains("b"));
    }

    @Test
    public void testGetMaxValueKeys()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertTrue(instance.getMaxValueKeys().isEmpty());

        instance.increment("a");
        assertEquals(1, instance.getMaxValueKeys().size());
        assertTrue(instance.getMaxValueKeys().contains("a"));
        instance.increment("b");
        assertEquals(2, instance.getMaxValueKeys().size());
        assertTrue(instance.getMaxValueKeys().contains("a"));
        assertTrue(instance.getMaxValueKeys().contains("b"));
        instance.increment("b");
        assertEquals(1, instance.getMaxValueKeys().size());
        assertTrue(instance.getMaxValueKeys().contains("b"));
        instance.increment("c", 7);
        assertEquals(1, instance.getMaxValueKeys().size());
        assertTrue(instance.getMaxValueKeys().contains("c"));
    }


    /**
     * Test of toInfiniteVector method, of class DefaultCountDistribution.
     */
    @Test
    public void testToInfiniteVector()
    {
        DefaultCountDistribution<String> instance = this.createEmpty();
        InfiniteVector<String> result = instance.toInfiniteVector();
        assertTrue(result.isEmpty());

        instance = this.createExample();
        result = instance.toInfiniteVector();
        assertEquals(4.0, result.sum(), 0.0);
        assertEquals(2.0, result.get("a"), 0.0);
        assertEquals(1.0, result.get("b"), 0.0);
        assertEquals(1.0, result.get("c"), 0.0);
    }

    /**
     * Test of fromInfiniteVector method, of class DefaultCountDistribution.
     */
    @Test
    public void testFromInfiniteVector()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();

        DefaultInfiniteVector<String> vector = new DefaultInfiniteVector<>();
        vector.set("a", 3);
        vector.set("c", 2);

        instance.fromInfiniteVector(vector);
        assertEquals(5, instance.getTotal());
        assertEquals(3, instance.get("a"));
        assertEquals(0, instance.get("b"));
        assertEquals(2, instance.get("c"));

        // Values are rounded to the nearest count, and values that are not
        // positive leave no count.
        vector = new DefaultInfiniteVector<>();
        vector.set("a", (0.7 + 0.1) * 10);
        vector.set("b", 1.4);
        vector.set("c", -2.0);
        vector.set("d", Double.NaN);
        instance.fromInfiniteVector(vector);
        assertEquals(8, instance.get("a"));
        assertEquals(1, instance.get("b"));
        assertEquals(0, instance.get("c"));
        assertEquals(0, instance.get("d"));
        assertEquals(9, instance.getTotal());
    }

    /**
     * Test of sample method, of class DefaultCountDistribution.
     */
    @Test
    public void testSample()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        assertNull(instance.sample(random));

        instance.increment("a");
        assertEquals("a", instance.sample(random));
        assertEquals(Arrays.asList("a", "a"), instance.sample(random, 2));

        instance.increment("a");
        instance.increment("b");
        instance.increment("c", 2);

        DefaultCountDistribution<String> samples =
            new DefaultCountDistribution<>();
        samples.incrementAll(instance.sample(random, 10000));
        assertEquals(0.4, samples.getFraction("a"), 0.01);
        assertEquals(0.2, samples.getFraction("b"), 0.01);
        assertEquals(0.4, samples.getFraction("c"), 0.01);

        // Keys with a count of zero are never sampled, even at the ends of
        // the range of the random number generator.
        instance = new DefaultCountDistribution<>();
        instance.increment("a");
        instance.decrement("a");
        assertNull(instance.sample(random));
        instance.increment("b", 3);
        instance.increment("c");
        instance.decrement("c");
        assertEquals("b", instance.sample(RandomUtil.createFixedDouble(0.0)));
        assertEquals("b", instance.sample(
            RandomUtil.createFixedDouble(Math.nextDown(1.0))));
        for (int i = 0; i < 100; i++)
        {
            assertEquals("b", instance.sample(random));
        }
    }

    /**
     * Test of sampleInto method, of class DefaultCountDistribution.
     */
    @Test
    public void testSampleInto()
    {
        DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();

        List<String> output = new LinkedList<>();
        instance.sampleInto(random, 2, output);
        assertEquals(2, output.size());
        assertNull(output.get(0));
        assertNull(output.get(1));

        instance.increment("a");
        instance.decrement("a");
        output.clear();
        instance.sampleInto(random, 1, output);
        assertEquals(1, output.size());
        assertNull(output.get(0));

        instance.increment("a");
        output.clear();
        instance.sampleInto(random, 2, output);
        assertEquals(Arrays.asList("a", "a"), output);

        instance.increment("a");
        instance.increment("b");
        instance.increment("c", 2);

        output.clear();
        instance.sampleInto(random, 10000, output);
        DefaultCountDistribution<String> samples =
            new DefaultCountDistribution<>(output);
        assertEquals(0.4, samples.getFraction("a"), 0.01);
        assertEquals(0.2, samples.getFraction("b"), 0.01);
        assertEquals(0.4, samples.getFraction("c"), 0.01);

        // Keys with a count of zero are never sampled.
        instance.decrement("b");
        output.clear();
        instance.sampleInto(random, 1000, output);
        samples = new DefaultCountDistribution<>(output);
        assertEquals(0, samples.get("b"));
        assertEquals(0.5, samples.getFraction("a"), 0.05);
        assertEquals(0.5, samples.getFraction("c"), 0.05);
    }

    @Test
    public void testEvaluatePMF()
    {
        CountDistribution.PMF<String> instance =
            new DefaultCountDistribution<String>().getProbabilityFunction();
        assertEquals(0.0, instance.evaluate("a"), 0.0);
        assertEquals(0.0, instance.evaluate("b"), 0.0);
        assertEquals(0.0, instance.evaluate("c"), 0.0);
        assertEquals(0.0, instance.evaluate("d"), 0.0);

        instance.increment("a");
        assertEquals(1 / 1.0, instance.evaluate("a"), 0.0);

        instance.increment("a");
        assertEquals(2 / 2.0, instance.evaluate("a"), 0.0);

        instance.increment("b");
        assertEquals(2 / 3.0, instance.evaluate("a"), 0.0);
        assertEquals(1 / 3.0, instance.evaluate("b"), 0.0);

        instance.increment("c", 4);
        assertEquals(2 / 7.0, instance.evaluate("a"), 0.0);
        assertEquals(1 / 7.0, instance.evaluate("b"), 0.0);
        assertEquals(4 / 7.0, instance.evaluate("c"), 0.0);

        instance.increment("a", 2);
        assertEquals(4 / 9.0, instance.evaluate("a"), 0.0);
        assertEquals(1 / 9.0, instance.evaluate("b"), 0.0);
        assertEquals(4 / 9.0, instance.evaluate("c"), 0.0);

        instance.decrement("a");
        assertEquals(3 / 8.0, instance.evaluate("a"), 0.0);
        assertEquals(1 / 8.0, instance.evaluate("b"), 0.0);
        assertEquals(4 / 8.0, instance.evaluate("c"), 0.0);

        instance.decrement("c", 3);
        assertEquals(3 / 5.0, instance.evaluate("a"), 0.0);
        assertEquals(1 / 5.0, instance.evaluate("b"), 0.0);
        assertEquals(1 / 5.0, instance.evaluate("c"), 0.0);

        instance.decrement("b", 1);
        assertEquals(3 / 4.0, instance.evaluate("a"), 0.0);
        assertEquals(0 / 4.0, instance.evaluate("b"), 0.0);
        assertEquals(1 / 4.0, instance.evaluate("c"), 0.0);

        instance.increment("d");
        assertEquals(3 / 5.0, instance.evaluate("a"), 0.0);
        assertEquals(0 / 5.0, instance.evaluate("b"), 0.0);
        assertEquals(1 / 5.0, instance.evaluate("c"), 0.0);
        assertEquals(1 / 5.0, instance.evaluate("d"), 0.0);
    }

    @Test
    public void testLogEvaluatePMF()
    {
        CountDistribution.PMF<String> instance =
            new DefaultCountDistribution<String>().getProbabilityFunction();
        assertEquals(Double.NEGATIVE_INFINITY, instance.logEvaluate("a"), 0.0);

        instance = this.createExample().getProbabilityFunction();
        instance.increment("d");
        instance.decrement("d");
        assertEquals(Math.log(0.5), instance.logEvaluate("a"), 1e-10);
        assertEquals(Math.log(0.25), instance.logEvaluate("b"), 1e-10);
        assertEquals(Math.log(0.25), instance.logEvaluate("c"), 1e-10);
        assertEquals(Double.NEGATIVE_INFINITY, instance.logEvaluate("d"), 0.0);
        assertEquals(Double.NEGATIVE_INFINITY, instance.logEvaluate("e"), 0.0);
        for (String key : instance.getDomain())
        {
            assertEquals(instance.evaluate(key),
                Math.exp(instance.logEvaluate(key)), 1e-10);
        }
    }

    @Test
    public void testLearnViaEstimator()
    {
        DefaultCountDistribution.Estimator<String> learner =
            new DefaultCountDistribution.Estimator<String>();
        ArrayList<String> data = new ArrayList<String>();

        DefaultCountDistribution<String> instance = learner.learn(data);
        assertEquals(0, instance.getTotal());
        assertEquals(0, instance.get("a"));
        assertEquals(0, instance.get("b"));
        assertEquals(0, instance.get("c"));
        assertEquals(0, instance.getDomain().size());
        assertFalse(instance.getDomain().contains("a"));

        data.add("a");
        instance = learner.learn(data);
        assertEquals(1, instance.getTotal());
        assertEquals(1, instance.get("a"));
        assertEquals(0, instance.get("b"));
        assertEquals(0, instance.get("c"));
        assertEquals(1, instance.getDomain().size());
        assertTrue(instance.getDomain().contains("a"));

        data.add("a");
        instance = learner.learn(data);
        assertEquals(2, instance.getTotal());
        assertEquals(2, instance.get("a"));
        assertEquals(0, instance.get("b"));
        assertEquals(0, instance.get("c"));
        assertEquals(1, instance.getDomain().size());
        assertTrue(instance.getDomain().contains("a"));

        data.add("b");
        instance = learner.learn(data);
        assertEquals(3, instance.getTotal());
        assertEquals(2, instance.get("a"));
        assertEquals(1, instance.get("b"));
        assertEquals(0, instance.get("c"));
        assertEquals(2, instance.getDomain().size());
        assertTrue(instance.getDomain().contains("a"));
        assertTrue(instance.getDomain().contains("b"));

        data.add("a");
        instance = learner.learn(data);
        assertEquals(4, instance.getTotal());
        assertEquals(3, instance.get("a"));
        assertEquals(1, instance.get("b"));
        assertEquals(0, instance.get("c"));
        assertEquals(2, instance.getDomain().size());
        assertTrue(instance.getDomain().contains("a"));
        assertTrue(instance.getDomain().contains("b"));
    }

    /**
     * Tests getMaxValueKey and getMinValueKey with a null key.
     */
    @Test
    public void testGetMaxAndMinValueKeyNull()
    {
        final DefaultCountDistribution<String> instance =
            new DefaultCountDistribution<>();
        instance.set(null, 7);
        instance.set("a", 3);
        assertNull(instance.getMaxValueKey());
        assertEquals("a", instance.getMinValueKey());

        instance.set(null, 2);
        assertEquals("a", instance.getMaxValueKey());
        assertNull(instance.getMinValueKey());
    }

    /**
     * Test of constructors of class DefaultCountDistribution.PMF.
     */
    @Test
    public void testPMFConstructors()
    {
        assertTrue(new DefaultCountDistribution.PMF<String>().isEmpty());
        assertTrue(new DefaultCountDistribution.PMF<String>(5).isEmpty());

        final DefaultCountDistribution.PMF<String> instance =
            new DefaultCountDistribution.PMF<>(
                Arrays.asList("a", "b", "a", "c"));
        assertEquals(4, instance.getTotal());
        assertEquals(0.5, instance.evaluate("a"), 0.0);
        assertEquals(0.25, instance.evaluate("b"), 0.0);
        assertEquals(0.0, instance.evaluate("d"), 0.0);
        assertSame(instance, instance.getProbabilityFunction());
    }

    /**
     * Tests class DefaultCountDistribution.DefaultFactory.
     */
    @Test
    public void testDefaultFactory()
    {
        final DefaultCountDistribution.DefaultFactory<String> instance =
            new DefaultCountDistribution.DefaultFactory<>();
        PropertyChecker.checkGetSet(instance::getInitialDomainCapacity,
            instance::setInitialDomainCapacity,
            DefaultCountDistribution.DEFAULT_INITIAL_CAPACITY,
            Arrays.asList(1, 20), Arrays.asList(0, -1));
        assertEquals(7, new DefaultCountDistribution.DefaultFactory<String>(7)
            .getInitialDomainCapacity());

        final DefaultCountDistribution<String> created = instance.create();
        assertTrue(created.isEmpty());
        assertNotSame(created, instance.create());
    }

}
