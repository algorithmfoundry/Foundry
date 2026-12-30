/*
 * File:                GraphWalkerTest.java
 * Authors:             Jeremy D. Wendt
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright 2016, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. 
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.graph;

import gov.sandia.cognition.collection.DoubleArrayList;
import java.util.Map;
import java.util.Random;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for the GraphWalker class
 *
 * @author jdwendt
 */
public class GraphWalkerTest
{

    @Test
    public void basicTest()
    {
        DirectedNodeEdgeGraph<String> g = new DenseMemoryGraph<>();
        g.addEdge("a", "b");
        Random r = new Random(1);

        GraphWalker.RandomWalker<String> undirected
            = new GraphWalker.RandomWalker<>(false, r);
        GraphWalker<String> walker = new GraphWalker<>(g, undirected);
        assertEquals("b", walker.getEndNode("a", 1));
        assertEquals("b", walker.getEndNode("a", 3));
        assertEquals("a", walker.getEndNode("a", 2));
        assertEquals("b", walker.getEndNode("b", 2));
        assertEquals("a", walker.getEndNode("b", 3));
        GraphWalker.RandomWalker<String> directed
            = new GraphWalker.RandomWalker<>(true, r);
        walker = new GraphWalker<>(g, directed);
        assertEquals("b", walker.getEndNode("a", 1));
        assertEquals("b", walker.getEndNode("a", 3));
        assertEquals("b", walker.getEndNode("a", 2));
        assertEquals("b", walker.getEndNode("b", 2));
        assertEquals("b", walker.getEndNode("b", 3));

        g.addEdge("a", "c");
        g.addEdge("b", "d");
        walker = new GraphWalker<>(g, directed);
        Map<String, Integer> endNodes = walker.getEndNodes("a", 3, 1000);
        assertEquals(2, endNodes.size());
        assertTrue(endNodes.containsKey("c"));
        assertTrue(endNodes.containsKey("d"));
        // They should split 50/50 over time, but there will be some mess in the randomness
        assertTrue(endNodes.get("c") > 475);
        assertTrue(endNodes.get("d") > 475);

        // This one is more complicated, but you can work out the probabilities
        walker = new GraphWalker<>(g, undirected);
        endNodes = walker.getEndNodes("a", 2, 1000);
        assertEquals(2, endNodes.size());
        assertTrue(endNodes.containsKey("a"));
        assertTrue(endNodes.containsKey("d"));
        assertTrue(endNodes.get("a") > 720);
        assertTrue(endNodes.get("d") > 220);
    }

    /**
     * Test of probablisticSelect method, of class GraphWalker.
     */
    @Test
    public void testProbablisticSelect()
    {
        final DoubleArrayList weights = new DoubleArrayList();
        weights.add(0.0);
        weights.add(1.0);
        weights.add(3.0);

        final Random r = new Random(1);
        final int[] counts = new int[3];
        for (int i = 0; i < 1000; i++)
        {
            counts[GraphWalker.probablisticSelect(weights, r)]++;
        }
        assertEquals(0, counts[0]);
        assertEquals(250, counts[1], 50);
        assertEquals(750, counts[2], 50);

        // A weight of zero is not selected for the smallest random number.
        final Random smallest = new Random(1)
        {
            @Override
            public double nextDouble()
            {
                return 0.0;
            }
        };
        assertEquals(1, GraphWalker.probablisticSelect(weights, smallest));

        // With no positive weight there is nothing to select.
        assertThrows(IllegalArgumentException.class,
            () -> GraphWalker.probablisticSelect(DoubleArrayList.zeros(2), r));
    }
}
