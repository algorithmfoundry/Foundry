/*
 * File:            AbstractDataDistributionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.statistics;

import gov.sandia.cognition.math.matrix.DefaultInfiniteVector;
import gov.sandia.cognition.math.matrix.InfiniteVector;
import gov.sandia.cognition.statistics.distribution.DefaultDataDistribution;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractDataDistribution}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class AbstractDataDistributionTest
    extends Object
{

    /**
     * Creates a new test.
     */
    public AbstractDataDistributionTest()
    {
        super();
    }

    /**
     * Test of toInfiniteVector method, of class AbstractDataDistribution.
     */
    @Test
    public void testToInfiniteVector()
    {
        final AbstractDataDistribution<String> instance =
            new DefaultDataDistribution<>();
        assertEquals(0, instance.toInfiniteVector().size());

        instance.increment("a", 2.0);
        instance.increment("b");
        final InfiniteVector<String> result = instance.toInfiniteVector();
        assertEquals(2, result.size());
        assertEquals(2.0, result.get("a"), 0.0);
        assertEquals(1.0, result.get("b"), 0.0);

        // The vector has its own values.
        result.set("a", 5.0);
        assertEquals(2.0, instance.get("a"), 0.0);
    }

    /**
     * Test of fromInfiniteVector method, of class AbstractDataDistribution.
     */
    @Test
    public void testFromInfiniteVector()
    {
        final AbstractDataDistribution<String> instance =
            new DefaultDataDistribution<>();
        instance.increment("old", 7.0);

        final InfiniteVector<String> vector = new DefaultInfiniteVector<>();
        vector.set("a", 2.0);
        vector.set("b", 1.0);
        instance.fromInfiniteVector(vector);
        assertEquals(2, instance.size());
        assertEquals(2.0, instance.get("a"), 0.0);
        assertEquals(1.0, instance.get("b"), 0.0);
        assertEquals(0.0, instance.get("old"), 0.0);
        assertEquals(3.0, instance.getTotal(), 0.0);
    }

}
