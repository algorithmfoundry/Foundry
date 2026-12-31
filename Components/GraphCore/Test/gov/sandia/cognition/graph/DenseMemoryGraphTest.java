/*
 * File:                DenseMemoryGraphTest.java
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

import gov.sandia.cognition.util.Pair;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collection;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 *
 * @author jdwendt
 */
public class DenseMemoryGraphTest
{

    private static void testContains(Collection<Integer> coll,
        int[] vals)
    {
        assertEquals(vals.length, coll.size());
        for (int val : vals)
        {
            assertTrue(coll.contains(val));
        }
    }

    private static void testIn(int i,
        int[] vals)
    {
        boolean found = false;
        for (int val : vals)
        {
            found |= (i == val);
        }
        assertTrue(found);
    }

    @Test
    public void basicTest()
    {
        DenseMemoryGraph<Integer> graph = new DenseMemoryGraph<>(6, 8);
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(1, 0);
        graph.addEdge(1, 2);
        graph.addEdge(1, 3);
        graph.addEdge(1, 4);
        graph.addEdge(3, 4);
        graph.addEdge(4, 0);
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

        Collection<Integer> nodes = graph.getNodes();
        assertEquals(nodes.size(), graph.getNumNodes());
        for (Integer node : nodes)
        {
            assertTrue(graph.containsNode(node));
        }
        for (int i = 0; i < graph.getNumNodes(); ++i)
        {
            assertEquals(i, graph.getNodeId(graph.getNode(i)));
        }
        assertThrows(UnsupportedOperationException.class, () -> nodes.add(-1));

        for (int i = 0; i < graph.getNumEdges(); ++i)
        {
            Pair<Integer, Integer> edge = graph.getEdgeEndpointIds(i);
            switch (edge.getFirst())
            {
                case 0:
                    testIn(edge.getSecond(), new int[]
                    {
                        1, 2
                    });
                    break;
                case 1:
                    testIn(edge.getSecond(), new int[]
                    {
                        0, 2, 3, 4
                    });
                    break;
                case 3:
                    testIn(edge.getSecond(), new int[]
                    {
                        4
                    });
                    break;
                case 4:
                    testIn(edge.getSecond(), new int[]
                    {
                        0
                    });
                    break;
                default:
                    assertTrue(false);
            }
        }

        testContains(graph.getSuccessors(0), new int[]
        {
            1, 2
        });
        testContains(graph.getSuccessors(1), new int[]
        {
            0, 2, 3, 4
        });
        testContains(graph.getSuccessors(2), new int[]
        {
        });
        testContains(graph.getSuccessors(3), new int[]
        {
            4
        });
        testContains(graph.getSuccessors(4), new int[]
        {
            0
        });
        testContains(graph.getSuccessors(5), new int[]
        {
        });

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
        final DenseMemoryGraph<String> graph = new DenseMemoryGraph<>();
        graph.addNode("alone");
        graph.addEdge("a", "b");
        graph.addEdge("b", "c");
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes))
        {
            out.writeObject(graph);
        }
        final DenseMemoryGraph<?> result;
        try (ObjectInputStream in = new ObjectInputStream(
            new ByteArrayInputStream(bytes.toByteArray())))
        {
            result = (DenseMemoryGraph<?>) in.readObject();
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
        }
    }

}
