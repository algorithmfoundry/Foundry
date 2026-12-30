/*
 * File:            NodeTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.graph.inference;

import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link Node} and the {@link Message} objects it holds.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class NodeTest
    extends Object
{

    /**
     * Creates a new test.
     */
    public NodeTest()
    {
        super();
    }

    /**
     * Creates node 7 with two labels and messages from nodes 1 and 2.
     *
     * @return
     *      The node.
     */
    private static Node<String> createInstance()
    {
        final Node<String> result = new Node<>(7, Arrays.asList("x", "y"));
        result.link(1, true);
        result.link(2, true);
        return result;
    }

    /**
     * Test of link method, of class Node.
     */
    @Test
    public void testLink()
    {
        final Node<String> instance = createInstance();
        assertEquals(7, instance.getId());
        assertEquals(1, instance.getMessageFromSource(1).getSourceNode());
        assertEquals(2, instance.getMessageFromSource(2).getSourceNode());

        assertThrows(IllegalArgumentException.class, () ->
            instance.link(2, true));
        // It is only an error when the edges must be unique.
        instance.link(2, false);
    }

    /**
     * Test of getMessageFromSource method, of class Node, for a source that was
     * never linked.
     */
    @Test
    public void testGetMessageFromSourceUnknown()
    {
        final Node<String> instance = createInstance();
        assertThrows(IllegalArgumentException.class, () ->
            instance.getMessageFromSource(3));
    }

    /**
     * Test of update method, of class Node, and the sums of its messages.
     */
    @Test
    public void testUpdate()
    {
        final Node<String> instance = createInstance();
        instance.resetToOne();
        final Message first = instance.getMessageFromSource(1);
        final Message second = instance.getMessageFromSource(2);
        assertEquals(1.0, first.getValue(0), 0.0);
        assertEquals(1.0, second.getValue(1), 0.0);

        first.setTempValue(0, 1.0);
        first.setTempValue(1, 3.0);
        second.setTempValue(0, 2.0);
        second.setTempValue(1, 2.0);
        // New values are not used until the update.
        assertEquals(1.0, first.getValue(1), 0.0);
        instance.normalizeMessagesForSumProductAlgorithm();
        // The largest change is from 1 to 1/4.
        assertEquals(0.75, instance.update(), 1e-12);
        assertEquals(0.25, first.getValue(0), 1e-12);
        assertEquals(0.75, first.getValue(1), 1e-12);
        assertEquals(0.5, second.getValue(0), 1e-12);

        assertEquals(Math.log(0.25) + Math.log(0.5),
            instance.getLogMessageSum(0), 1e-12);
        assertEquals(Math.log(0.75), instance.getLogMessageSum(1, 2), 1e-12);
        assertEquals(0.0, instance.update(), 0.0);
    }

    /**
     * Test of toString method, of class Node.
     */
    @Test
    public void testToString()
    {
        final String result = createInstance().toString();
        assertTrue(result.contains("Node 7"));
        assertTrue(result.contains("Source 1"));
        assertTrue(result.contains("Source 2"));
    }

}
