/*
 * File:            CountingEvaluatorTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.testutil;

import java.util.Arrays;
import java.util.Collections;
import java.util.stream.IntStream;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link CountingEvaluator}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class CountingEvaluatorTest
{
    /**
     * Test of evaluate, getEvaluateCount and resetCounts methods, of class
     * CountingEvaluator.
     */
    @Test
    public void testEvaluate()
    {
        final CountingEvaluator<String, Integer> instance =
            new CountingEvaluator<>(String::length);
        assertEquals(0, instance.getEvaluateCount());
        assertEquals(3, (int) instance.evaluate("abc"));
        assertEquals(1, instance.getEvaluateCount());
        assertEquals(Arrays.asList(1, 2),
            instance.evaluateAll(Arrays.asList("a", "bc")));
        assertEquals(3, instance.getEvaluateCount());

        instance.resetCounts();
        assertEquals(0, instance.getEvaluateCount());
        assertEquals(Collections.emptyList(),
            instance.evaluateAll(Collections.emptyList()));
        assertEquals(0, instance.getEvaluateCount());
    }

    /**
     * Test of evaluate method, of class CountingEvaluator, when the evaluator
     * throws an exception. The call still counts.
     */
    @Test
    public void testEvaluateException()
    {
        final CountingEvaluator<String, Integer> instance =
            new CountingEvaluator<>(Integer::parseInt);
        assertThrows(NumberFormatException.class,
            () -> instance.evaluate("a"));
        assertEquals(1, instance.getEvaluateCount());
    }

    /**
     * Test of evaluate method, of class CountingEvaluator, from several
     * threads.
     */
    @Test
    public void testEvaluateParallel()
    {
        final CountingEvaluator<Integer, Integer> instance =
            new CountingEvaluator<>(value -> value);
        IntStream.range(0, 100000).parallel().forEach(instance::evaluate);
        assertEquals(100000, instance.getEvaluateCount());
    }

}
