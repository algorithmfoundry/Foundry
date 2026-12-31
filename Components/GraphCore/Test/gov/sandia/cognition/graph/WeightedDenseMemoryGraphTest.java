/*
 * File:                WeightedDenseMemoryGraphTest.java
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

import gov.sandia.cognition.util.DefaultKeyValuePair;
import gov.sandia.cognition.util.Pair;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 *
 * @author jdwendt
 */
public class WeightedDenseMemoryGraphTest
{

    private static void testContains(Collection<Pair<Integer, Double>> coll,
        int[] vals,
        double[] weights)
    {
        assertEquals(vals.length, coll.size());
        for (int i = 0; i < vals.length; ++i)
        {
            boolean found = false;
            for (Pair<Integer, Double> pair : coll)
            {
                found |= (pair.getFirst() == vals[i]) && (pair.getSecond()
                    == weights[i]);
            }
            assertTrue(found);
        }
    }

    @Test
    public void basicTest()
    {
        WeightedDenseMemoryGraph<Integer> graph
            = new WeightedDenseMemoryGraph<>(6, 8);
        graph.addEdge(0, 1);
        graph.addEdge(0, 2, 0.5);
        graph.addEdge(1, 0, 2.0);
        graph.addEdge(1, 2, 3.0);
        graph.addEdge(1, 3, 1.0);
        graph.addEdge(1, 4);
        graph.addEdge(3, 4, 0.0);
        graph.addEdge(4, 0, 0.2);
        graph.addNode(5);

        assertEquals(6, graph.getNumNodes());
        assertEquals(8, graph.getNumEdges());
        assertTrue(graph.containsNode(0));
        assertTrue(graph.containsNode(1));
        assertTrue(graph.containsNode(2));
        assertTrue(graph.containsNode(3));
        assertTrue(graph.containsNode(4));
        assertTrue(graph.containsNode(5));
        assertFalse(graph.containsNode(6));
        testContains(graph.getSuccessorsWithWeights(0), new int[]
        {
            1, 2
        }, new double[]
        {
            1, 0.5
        });
        testContains(graph.getSuccessorsWithWeights(1), new int[]
        {
            0, 2, 3, 4
        }, new double[]
        {
            2,
            3, 1, 1
        });
        testContains(graph.getSuccessorsWithWeights(2), new int[]
        {
        }, new double[]
        {
        });
        testContains(graph.getSuccessorsWithWeights(3), new int[]
        {
            4
        }, new double[]
        {
            0
        });
        testContains(graph.getSuccessorsWithWeights(4), new int[]
        {
            0
        }, new double[]
        {
            0.2
        });
        testContains(graph.getSuccessorsWithWeights(5), new int[]
        {
        }, new double[]
        {
        });

        Iterator<Integer> nodes = graph.getNodes().iterator();
        for (int i = 0; i < graph.getNumNodes(); ++i)
        {
            for (Pair<Integer, Double> successor
                : graph.getSuccessorsWithWeights(i))
            {
                assertTrue(graph.getSuccessors(i).contains(successor.getFirst()));
            }
            assertEquals(graph.getNode(i).intValue(), graph.getNodeId(
                graph.getNode(i)));
            assertEquals(graph.getNode(i), nodes.next());
        }
        assertFalse(nodes.hasNext());

        int lastStartNodeId = -1;
        for (int i = 0; i < graph.getNumEdges(); ++i)
        {
            Pair<Integer, Integer> edge = graph.getEdgeEndpointIds(i);
            if (edge.getFirst() != lastStartNodeId)
            {
                assertEquals(graph.getFirstEdgeFrom(edge.getFirst()), i);
                lastStartNodeId = edge.getFirst();
            }
            Pair<Integer, Double> successor = new DefaultKeyValuePair<>(
                edge.getSecond(), graph.getEdgeWeight(i));
            assertTrue(graph.getSuccessorsWithWeights(edge.getFirst()).contains(
                successor));
        }

        graph.clear();
        assertEquals(0, graph.getNumNodes());
        assertEquals(0, graph.getNumEdges());
    }

    /**
     * Tests that a graph is the same after it is written and read.
     */
    @Test
    public void testSerialization()
        throws Exception
    {
        final WeightedDenseMemoryGraph<String> graph =
            new WeightedDenseMemoryGraph<>();
        graph.addNode("alone");
        graph.addEdge("a", "b", 2.0);
        graph.addEdge("b", "c", 0.5);
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes))
        {
            out.writeObject(graph);
        }
        final WeightedDenseMemoryGraph<?> result;
        try (ObjectInputStream in = new ObjectInputStream(
            new ByteArrayInputStream(bytes.toByteArray())))
        {
            result = (WeightedDenseMemoryGraph<?>) in.readObject();
        }

        assertEquals(new ArrayList<>(graph.getNodes()),
            new ArrayList<>(result.getNodes()));
        assertEquals(graph.getNumEdges(), result.getNumEdges());
        for (int i = 0; i < graph.getNumEdges(); i++)
        {
            assertEquals(graph.getEdgeEndpointIds(i).getFirst(),
                result.getEdgeEndpointIds(i).getFirst());
            assertEquals(graph.getEdgeEndpointIds(i).getSecond(),
                result.getEdgeEndpointIds(i).getSecond());
            assertEquals(graph.getEdgeWeight(i), result.getEdgeWeight(i), 0.0);
        }
    }

    /**
     * Test that sorting the edges gives the same order each time, including
     * for edges between the same two nodes, and keeps weights with their edges.
     */
    @Test
    public void testSortIsRepeatable()
    {
        int numNodes = 10;
        int numEdges = 500;
        WeightedDenseMemoryGraph<Integer> graph
            = createGraphWithParallelEdges(numNodes, numEdges);
        WeightedDenseMemoryGraph<Integer> other
            = createGraphWithParallelEdges(numNodes, numEdges);
        int previous = -1;
        for (int i = 0; i < numEdges; ++i)
        {
            Pair<Integer, Integer> edge = graph.getEdgeEndpointIds(i);
            int current = edge.getFirst() * numNodes + edge.getSecond();
            assertTrue(previous <= current);
            previous = current;

            // The weight tells which edge this was before sorting.
            int added = (int) graph.getEdgeWeight(i);
            assertEquals(added % numNodes, (int) edge.getFirst());
            assertEquals(added % 7, (int) edge.getSecond());

            assertEquals(edge, other.getEdgeEndpointIds(i));
            assertEquals(graph.getEdgeWeight(i), other.getEdgeWeight(i), 0.0);
        }
    }

    /**
     * Creates a graph with many edges between the same nodes, where the weight
     * of each edge is the order it was added in.
     *
     * @param numNodes The number of nodes.
     * @param numEdges The number of edges.
     * @return A new graph.
     */
    private static WeightedDenseMemoryGraph<Integer> createGraphWithParallelEdges(
        final int numNodes,
        final int numEdges)
    {
        WeightedDenseMemoryGraph<Integer> graph
            = new WeightedDenseMemoryGraph<>(numNodes, numEdges);
        for (int i = 0; i < numNodes; ++i)
        {
            graph.addNode(i);
        }
        for (int i = 0; i < numEdges; ++i)
        {
            graph.addEdge(i % numNodes, i % 7, i);
        }
        return graph;
    }

}
