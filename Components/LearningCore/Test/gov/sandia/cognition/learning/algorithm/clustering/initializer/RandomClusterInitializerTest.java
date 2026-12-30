/*
 * File:            RandomClusterInitializerTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.clustering.initializer;

import gov.sandia.cognition.learning.algorithm.clustering.cluster.DefaultCluster;
import gov.sandia.cognition.learning.algorithm.clustering.cluster.DefaultClusterCreator;
import gov.sandia.cognition.testutil.CloneChecker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link RandomClusterInitializer}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class RandomClusterInitializerTest
    extends Object
{

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public RandomClusterInitializerTest()
    {
        super();
    }

    /**
     * Creates an instance to test.
     *
     * @param   random
     *      The random number generator to use.
     * @return
     *      A new instance.
     */
    protected RandomClusterInitializer<DefaultCluster<String>, String>
        createInstance(
            final Random random)
    {
        return new RandomClusterInitializer<>(
            new DefaultClusterCreator<String>(), random);
    }

    /**
     * Test of clone method, of class RandomClusterInitializer.
     */
    @Test
    public void testClone()
    {
        CloneChecker.check(this.createInstance(this.random));
    }

    /**
     * Test of initializeClusters method, of class RandomClusterInitializer.
     */
    @Test
    public void testInitializeClusters()
    {
        final List<String> elements = Arrays.asList("a", "b", "c", "d");
        final RandomClusterInitializer<DefaultCluster<String>, String>
            instance = this.createInstance(this.random);
        assertSame(this.random, instance.getRandom());
        assertTrue(instance.initializeClusters(0, elements).isEmpty());

        // It samples with replacement, so there can be more clusters than
        // elements. This is enough of them to have every element.
        final Set<String> used = new HashSet<>();
        final ArrayList<DefaultCluster<String>> clusters =
            instance.initializeClusters(100, elements);
        assertEquals(100, clusters.size());
        for (final DefaultCluster<String> cluster : clusters)
        {
            assertEquals(1, cluster.getMembers().size());
            used.addAll(cluster.getMembers());
        }
        assertEquals(new HashSet<>(elements), used);
    }

    /**
     * Tests that elements that aren't in a list give the same clusters as ones
     * that are.
     */
    @Test
    public void testInitializeClustersNotList()
    {
        final List<String> elements = Arrays.asList("a", "b", "c", "d");
        final ArrayList<DefaultCluster<String>> expected = this.createInstance(
            new Random(2)).initializeClusters(5, elements);
        final ArrayList<DefaultCluster<String>> actual = this.createInstance(
            new Random(2)).initializeClusters(5,
                new LinkedHashSet<>(elements));
        assertEquals(5, actual.size());
        for (int i = 0; i < 5; i++)
        {
            assertEquals(new ArrayList<>(expected.get(i).getMembers()),
                new ArrayList<>(actual.get(i).getMembers()));
        }
    }

}
