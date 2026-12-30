/*
 * File:            GraphUtilTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.graph;

import java.util.ArrayList;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link GraphUtil}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class GraphUtilTest
    extends Object
{

    /**
     * Creates a new test.
     */
    public GraphUtilTest()
    {
        super();
    }

    /**
     * Adds a node with no edges, a self loop and a repeated edge.
     *
     * @param   graph
     *      The graph to add them to.
     */
    private static void fill(
        final DirectedNodeEdgeGraph<String> graph)
    {
        graph.addNode("alone");
        graph.addEdge("a", "b");
        graph.addEdge("c", "a");
        graph.addEdge("b", "b");
        graph.addEdge("a", "b");
    }

    /**
     * Checks that a graph has the same nodes and edges as another.
     *
     * @param   expected
     *      The expected graph.
     * @param   actual
     *      The graph to check.
     */
    private static void assertSameGraph(
        final DirectedNodeEdgeGraph<String> expected,
        final DirectedNodeEdgeGraph<String> actual)
    {
        assertEquals(new ArrayList<>(expected.getNodes()),
            new ArrayList<>(actual.getNodes()));
        assertEquals(expected.getNumEdges(), actual.getNumEdges());
        for (int i = 0; i < expected.getNumEdges(); i++)
        {
            assertEquals(expected.getEdgeEndpointIds(i),
                actual.getEdgeEndpointIds(i));
        }
    }

    /**
     * Test of deepCopy method, of class GraphUtil.
     */
    @Test
    public void testDeepCopy()
    {
        assertNull(GraphUtil.deepCopy(null));

        final DirectedNodeEdgeGraph<String> graph = new DenseMemoryGraph<>();
        assertSameGraph(graph, GraphUtil.deepCopy(graph));

        fill(graph);
        final DirectedNodeEdgeGraph<String> copy = GraphUtil.deepCopy(graph);
        assertNotSame(graph, copy);
        assertFalse(copy instanceof DirectedWeightedNodeEdgeGraph);
        assertSameGraph(graph, copy);

        // Changing the copy leaves the original alone.
        copy.addEdge("b", "new");
        assertEquals(5, copy.getNumEdges());
        assertEquals(4, graph.getNumEdges());
        assertFalse(graph.containsNode("new"));
    }

    /**
     * Test of deepCopy method, of class GraphUtil, with a weighted graph given
     * as a plain one.
     */
    @Test
    public void testDeepCopyWeighted()
    {
        final WeightedDenseMemoryGraph<String> graph =
            new WeightedDenseMemoryGraph<>();
        graph.addNode("alone");
        graph.addEdge("a", "b", 2.0);
        graph.addEdge("c", "a", -3.0);
        graph.addEdge("b", "b", 0.5);

        final DirectedNodeEdgeGraph<String> plain = graph;
        final DirectedNodeEdgeGraph<String> copy = GraphUtil.deepCopy(plain);
        assertTrue(copy instanceof DirectedWeightedNodeEdgeGraph);
        assertSameGraph(graph, copy);
        for (final String node : Arrays.asList("alone", "a", "b", "c"))
        {
            assertEquals(graph.getSuccessorsWithWeights(node),
                ((DirectedWeightedNodeEdgeGraph<String>) copy)
                    .getSuccessorsWithWeights(node));
        }
    }

}
