/*
 * File:                DefaultWeightedPairTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright July 19, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 *
 */
package gov.sandia.cognition.util;

import java.util.Random;
/**
 *
 * @author Kevin R. Dixon
 */
public class DefaultWeightedPairTest extends DefaultPairTest
{
    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    public DefaultWeightedPairTest(String testName)
    {
        super(testName);
    }

    /**
     * Test of getWeight method, of class gov.sandia.cognition.util.DefaultWeightedPair.
     */
    public void testGetWeight()
    {
        System.out.println("getWeight");

        DefaultWeightedPair<Double, Double> instance = new DefaultWeightedPair<Double, Double>();
        assertNull(instance.getFirst());
        assertNull(instance.getSecond());
        assertEquals(0.0, instance.getWeight());

        double weight = this.random.nextDouble();
        instance = new DefaultWeightedPair<Double, Double>(this.random.nextDouble(), this.random.nextDouble(), weight);
        assertEquals(weight, instance.getWeight());

    }

    /**
     * Test of setWeight method, of class gov.sandia.cognition.util.DefaultWeightedPair.
     */
    public void testSetWeight()
    {
        System.out.println("setWeight");

        double weight = this.random.nextDouble();
        DefaultWeightedPair<Double, Double> instance = new DefaultWeightedPair<Double, Double>(this.random.nextDouble(), this.random.nextDouble(), weight);
        assertEquals(weight, instance.getWeight());

        double w2 = weight + 1.0;
        instance.setWeight(w2);
        assertEquals(w2, instance.getWeight());

    }

    /**
     * Test of equals method, of class DefaultWeightedPair.
     */
    public void testEqualsWithWeight()
    {
        final DefaultWeightedPair<String, String> instance =
            new DefaultWeightedPair<>("a", "b", 1.0);
        assertTrue(instance.equals(instance));
        assertTrue(instance.equals(instance.clone()));
        assertTrue(instance.equals(new DefaultWeightedPair<>("a", "b", 1.0)));
        assertFalse(instance.equals(new DefaultWeightedPair<>("a", "b", 2.0)));
        assertFalse(instance.equals(new DefaultWeightedPair<>("a", "c", 1.0)));
        assertFalse(instance.equals(new DefaultWeightedPair<>("c", "b", 1.0)));
        assertFalse(instance.equals((Object) null));
        assertFalse(instance.equals(new Object()));

        // A NaN weight is only equal to another NaN weight.
        final DefaultWeightedPair<String, String> nan =
            new DefaultWeightedPair<>("a", "b", Double.NaN);
        assertTrue(nan.equals(nan.clone()));
        assertFalse(nan.equals(instance));
        assertFalse(instance.equals(nan));

        final DefaultWeightedPair<String, String> empty =
            new DefaultWeightedPair<>();
        assertTrue(empty.equals(new DefaultWeightedPair<>()));
        assertFalse(empty.equals(instance));
        assertFalse(instance.equals(empty));
    }

    /**
     * Test that a weighted pair and a pair without a weight are never equal,
     * whichever one is asked.
     */
    public void testEqualsUnweightedPair()
    {
        final DefaultPair<String, String> pair = DefaultPair.create("a", "b");
        final DefaultPair<String, String> weighted = new DefaultWeightedPair<>(
            "a", "b", DefaultWeightedPair.DEFAULT_WEIGHT);
        assertFalse(weighted.equals(pair));
        assertFalse(pair.equals(weighted));
        assertFalse(weighted.equals((Object) pair));
        assertFalse(pair.equals((Object) weighted));
    }

    /**
     * Test of hashCode method, of class DefaultWeightedPair.
     */
    public void testHashCodeWithWeight()
    {
        final DefaultWeightedPair<String, String> instance =
            new DefaultWeightedPair<>("a", "b", 1.0);
        assertEquals(instance.hashCode(), instance.clone().hashCode());
        assertEquals(instance.hashCode(),
            new DefaultWeightedPair<>("a", "b", 1.0).hashCode());
        assertFalse(instance.hashCode()
            == new DefaultWeightedPair<>("a", "b", 2.0).hashCode());
        assertEquals(new DefaultWeightedPair<>().hashCode(),
            new DefaultWeightedPair<>().hashCode());
    }

}
