/*
 * File:                GraphMetricsTest.java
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
import java.util.Random;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for the GraphMetrics class
 *
 * @author jdwendt
 */
public class GraphMetricsTest
{

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Test basic functionality for all metrics
     */
    @Test
    public void basicTest()
    {
        DirectedNodeEdgeGraph<String> g = new DenseMemoryGraph<>(7, 10);
        g.addEdge("a", "b");
        g.addEdge("a", "c");
        g.addEdge("a", "d");
        g.addEdge("b", "c");
        g.addEdge("b", "d");
        g.addEdge("c", "d");
        g.addEdge("d", "e");
        g.addEdge("e", "f");
        g.addEdge("e", "g");
        g.addEdge("f", "g");
        g.addEdge("g", "g");

        GraphMetrics<String> metrics = new GraphMetrics<>(g);
        assertEquals(7, metrics.numNodes());
        assertEquals(11, metrics.numEdges());
        assertEquals(3, metrics.degree("a"));
        assertEquals(3, metrics.degree("b"));
        assertEquals(3, metrics.degree("c"));
        assertEquals(4, metrics.degree("d"));
        assertEquals(3, metrics.degree("e"));
        assertEquals(2, metrics.degree("f"));
        assertEquals(4, metrics.degree("g"));

        assertEquals(3, metrics.numSuccessors("a"));
        assertEquals(2, metrics.numSuccessors("b"));
        assertEquals(1, metrics.numSuccessors("c"));
        assertEquals(1, metrics.numSuccessors("d"));
        assertEquals(2, metrics.numSuccessors("e"));
        assertEquals(1, metrics.numSuccessors("f"));
        assertEquals(1, metrics.numSuccessors("g"));

        assertFalse(metrics.successors("a").contains("a"));
        assertTrue(metrics.successors("a").contains("b"));
        assertTrue(metrics.successors("a").contains("c"));
        assertTrue(metrics.successors("a").contains("d"));
        assertFalse(metrics.successors("a").contains("e"));
        assertFalse(metrics.successors("a").contains("f"));
        assertFalse(metrics.successors("a").contains("g"));
        assertFalse(metrics.successors("b").contains("a"));
        assertFalse(metrics.successors("b").contains("b"));
        assertTrue(metrics.successors("b").contains("c"));
        assertTrue(metrics.successors("b").contains("d"));
        assertFalse(metrics.successors("b").contains("e"));
        assertFalse(metrics.successors("b").contains("f"));
        assertFalse(metrics.successors("b").contains("g"));
        assertFalse(metrics.successors("c").contains("a"));
        assertFalse(metrics.successors("c").contains("b"));
        assertFalse(metrics.successors("c").contains("c"));
        assertTrue(metrics.successors("c").contains("d"));
        assertFalse(metrics.successors("c").contains("e"));
        assertFalse(metrics.successors("c").contains("f"));
        assertFalse(metrics.successors("c").contains("g"));
        assertFalse(metrics.successors("d").contains("a"));
        assertFalse(metrics.successors("d").contains("b"));
        assertFalse(metrics.successors("d").contains("c"));
        assertFalse(metrics.successors("d").contains("d"));
        assertTrue(metrics.successors("d").contains("e"));
        assertFalse(metrics.successors("d").contains("f"));
        assertFalse(metrics.successors("d").contains("g"));
        assertFalse(metrics.successors("e").contains("a"));
        assertFalse(metrics.successors("e").contains("b"));
        assertFalse(metrics.successors("e").contains("c"));
        assertFalse(metrics.successors("e").contains("d"));
        assertFalse(metrics.successors("e").contains("e"));
        assertTrue(metrics.successors("e").contains("f"));
        assertTrue(metrics.successors("e").contains("g"));
        assertFalse(metrics.successors("f").contains("a"));
        assertFalse(metrics.successors("f").contains("b"));
        assertFalse(metrics.successors("f").contains("c"));
        assertFalse(metrics.successors("f").contains("d"));
        assertFalse(metrics.successors("f").contains("e"));
        assertFalse(metrics.successors("f").contains("f"));
        assertTrue(metrics.successors("f").contains("g"));
        assertFalse(metrics.successors("g").contains("a"));
        assertFalse(metrics.successors("g").contains("b"));
        assertFalse(metrics.successors("g").contains("c"));
        assertFalse(metrics.successors("g").contains("d"));
        assertFalse(metrics.successors("g").contains("e"));
        assertFalse(metrics.successors("g").contains("f"));
        assertTrue(metrics.successors("g").contains("g"));

        assertEquals(3, metrics.numNeighbors("a"));
        assertEquals(3, metrics.numNeighbors("b"));
        assertEquals(3, metrics.numNeighbors("c"));
        assertEquals(4, metrics.numNeighbors("d"));
        assertEquals(3, metrics.numNeighbors("e"));
        assertEquals(2, metrics.numNeighbors("f"));
        // NOTE: One of its degree count is due to a self loop (where both ends are the same node
        assertEquals(3, metrics.numNeighbors("g"));

        assertFalse(metrics.neighbors("a").contains("a"));
        assertTrue(metrics.neighbors("a").contains("b"));
        assertTrue(metrics.neighbors("a").contains("c"));
        assertTrue(metrics.neighbors("a").contains("d"));
        assertFalse(metrics.neighbors("a").contains("e"));
        assertFalse(metrics.neighbors("a").contains("f"));
        assertFalse(metrics.neighbors("a").contains("g"));
        assertTrue(metrics.neighbors("b").contains("a"));
        assertFalse(metrics.neighbors("b").contains("b"));
        assertTrue(metrics.neighbors("b").contains("c"));
        assertTrue(metrics.neighbors("b").contains("d"));
        assertFalse(metrics.neighbors("b").contains("e"));
        assertFalse(metrics.neighbors("b").contains("f"));
        assertFalse(metrics.neighbors("b").contains("g"));
        assertTrue(metrics.neighbors("c").contains("a"));
        assertTrue(metrics.neighbors("c").contains("b"));
        assertFalse(metrics.neighbors("c").contains("c"));
        assertTrue(metrics.neighbors("c").contains("d"));
        assertFalse(metrics.neighbors("c").contains("e"));
        assertFalse(metrics.neighbors("c").contains("f"));
        assertFalse(metrics.neighbors("c").contains("g"));
        assertTrue(metrics.neighbors("d").contains("a"));
        assertTrue(metrics.neighbors("d").contains("b"));
        assertTrue(metrics.neighbors("d").contains("c"));
        assertFalse(metrics.neighbors("d").contains("d"));
        assertTrue(metrics.neighbors("d").contains("e"));
        assertFalse(metrics.neighbors("d").contains("f"));
        assertFalse(metrics.neighbors("d").contains("g"));
        assertFalse(metrics.neighbors("e").contains("a"));
        assertFalse(metrics.neighbors("e").contains("b"));
        assertFalse(metrics.neighbors("e").contains("c"));
        assertTrue(metrics.neighbors("e").contains("d"));
        assertFalse(metrics.neighbors("e").contains("e"));
        assertTrue(metrics.neighbors("e").contains("f"));
        assertTrue(metrics.neighbors("e").contains("g"));
        assertFalse(metrics.neighbors("f").contains("a"));
        assertFalse(metrics.neighbors("f").contains("b"));
        assertFalse(metrics.neighbors("f").contains("c"));
        assertFalse(metrics.neighbors("f").contains("d"));
        assertTrue(metrics.neighbors("f").contains("e"));
        assertFalse(metrics.neighbors("f").contains("f"));
        assertTrue(metrics.neighbors("f").contains("g"));
        assertFalse(metrics.neighbors("g").contains("a"));
        assertFalse(metrics.neighbors("g").contains("b"));
        assertFalse(metrics.neighbors("g").contains("c"));
        assertFalse(metrics.neighbors("g").contains("d"));
        assertTrue(metrics.neighbors("g").contains("e"));
        assertTrue(metrics.neighbors("g").contains("f"));
        // It's a neighbor to itself due to its self-loop
        assertTrue(metrics.neighbors("g").contains("g"));

        assertEquals(3, metrics.numNodeTriangles("a"));
        assertEquals(3, metrics.numNodeTriangles("b"));
        assertEquals(3, metrics.numNodeTriangles("c"));
        assertEquals(3, metrics.numNodeTriangles("d"));
        assertEquals(1, metrics.numNodeTriangles("e"));
        assertEquals(1, metrics.numNodeTriangles("f"));
        assertEquals(1, metrics.numNodeTriangles("g"));

        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("a"), "b", "c"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("a"), "b", "d"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("a"), "d", "c"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("b"), "a", "c"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("b"), "a", "d"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("b"), "d", "c"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("c"), "a", "d"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("c"), "a", "b"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("c"), "b", "d"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("d"), "a", "c"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("d"), "a", "b"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("d"), "b", "c"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("e"), "f", "g"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("f"), "e", "g"));
        assertTrue(
            triangleEndpoints(metrics.getNodeTriangleEndpoints("g"), "f", "e"));

        // a->b
        assertEquals(2.0 / 4.0, metrics.getEdgeJaccardSimilarity(0), 1e-6);
        assertEquals(1.0, metrics.getPerEdgeTriangleDensity(0), 1e-6);
        triangleEdgeEndpoints(metrics.getEdgeTriangleOtherEndpointNames(0),
            new String[]
            {
                "c", "d"
            });
        // a->c
        assertEquals(2.0 / 4.0, metrics.getEdgeJaccardSimilarity(1), 1e-6);
        assertEquals(1.0, metrics.getPerEdgeTriangleDensity(1), 1e-6);
        triangleEdgeEndpoints(metrics.getEdgeTriangleOtherEndpointNames(1),
            new String[]
            {
                "b", "d"
            });
        // a->d
        assertEquals(2.0 / 5.0, metrics.getEdgeJaccardSimilarity(2), 1e-6);
        assertEquals(4.0 / 5.0, metrics.getPerEdgeTriangleDensity(2), 1e-6);
        triangleEdgeEndpoints(metrics.getEdgeTriangleOtherEndpointNames(2),
            new String[]
            {
                "b", "c"
            });
        // b->c
        assertEquals(2.0 / 4.0, metrics.getEdgeJaccardSimilarity(3), 1e-6);
        assertEquals(1.0, metrics.getPerEdgeTriangleDensity(3), 1e-6);
        triangleEdgeEndpoints(metrics.getEdgeTriangleOtherEndpointNames(3),
            new String[]
            {
                "a", "d"
            });
        // b->d
        assertEquals(2.0 / 5.0, metrics.getEdgeJaccardSimilarity(4), 1e-6);
        assertEquals(4.0 / 5.0, metrics.getPerEdgeTriangleDensity(4), 1e-6);
        triangleEdgeEndpoints(metrics.getEdgeTriangleOtherEndpointNames(4),
            new String[]
            {
                "a", "c"
            });
        // c->d
        assertEquals(2.0 / 5.0, metrics.getEdgeJaccardSimilarity(5), 1e-6);
        assertEquals(4.0 / 5.0, metrics.getPerEdgeTriangleDensity(5), 1e-6);
        triangleEdgeEndpoints(metrics.getEdgeTriangleOtherEndpointNames(5),
            new String[]
            {
                "a", "b"
            });
        // d->e
        assertEquals(0.0 / 7.0, metrics.getEdgeJaccardSimilarity(6), 1e-6);
        assertEquals(0.0, metrics.getPerEdgeTriangleDensity(6), 1e-6);
        triangleEdgeEndpoints(metrics.getEdgeTriangleOtherEndpointNames(6),
            new String[]
            {
            });
        // e->f
        assertEquals(1.0 / 4.0, metrics.getEdgeJaccardSimilarity(7), 1e-6);
        assertEquals(2.0 / 3.0, metrics.getPerEdgeTriangleDensity(7), 1e-6);
        triangleEdgeEndpoints(metrics.getEdgeTriangleOtherEndpointNames(7),
            new String[]
            {
                "g"
            });
        // e->g
        assertEquals(2.0 / 4.0, metrics.getEdgeJaccardSimilarity(8), 1e-6);
        assertEquals(2.0 / 5.0, metrics.getPerEdgeTriangleDensity(8), 1e-6);
        triangleEdgeEndpoints(metrics.getEdgeTriangleOtherEndpointNames(8),
            new String[]
            {
                "f"
            });
        // f->g
        assertEquals(2.0 / 3.0, metrics.getEdgeJaccardSimilarity(9), 1e-6);
        assertEquals(1.0 / 2.0, metrics.getPerEdgeTriangleDensity(9), 1e-6);
        triangleEdgeEndpoints(metrics.getEdgeTriangleOtherEndpointNames(9),
            new String[]
            {
                "e"
            });
        // g->g
        assertEquals(3.0 / 3.0, metrics.getEdgeJaccardSimilarity(10), 1e-6);
        assertEquals(0.0, metrics.getPerEdgeTriangleDensity(10), 1e-6);
        triangleEdgeEndpoints(metrics.getEdgeTriangleOtherEndpointNames(10),
            new String[]
            {
            });

        assertEquals(3, metrics.getPerNodeEccentricity("a"));
        assertEquals(3, metrics.getPerNodeEccentricity("b"));
        assertEquals(3, metrics.getPerNodeEccentricity("c"));
        assertEquals(2, metrics.getPerNodeEccentricity("d"));
        assertEquals(2, metrics.getPerNodeEccentricity("e"));
        assertEquals(3, metrics.getPerNodeEccentricity("f"));
        assertEquals(3, metrics.getPerNodeEccentricity("g"));
        assertEquals(2, metrics.getRadius());
        assertEquals(3, metrics.getDiameter());
        assertTrue(metrics.isWcc());
    }

    private static void triangleEdgeEndpoints(Set<String> otherEndpoints,
        String[] correct)
    {
        assertEquals(correct.length, otherEndpoints.size());
        for (String s : correct)
        {
            assertTrue(otherEndpoints.contains(s));
        }
    }

    /**
     * Private helper that tests the triangle endpoints contain the input
     * vertices (order independently)
     *
     * @param triangles The set of triangle endpoints found
     * @param v1 One of the two endpoints to needed
     * @param v2 The other of the two endpoints needed
     * @return True if one of the two orderings of v1, v2 are in the input set
     */
    private static boolean triangleEndpoints(Set<Pair<String, String>> triangles,
        String v1,
        String v2)
    {
        return triangles.contains(new DefaultKeyValuePair<>(v1, v2))
            || triangles.contains(new DefaultKeyValuePair<>(v2, v1));
    }

    /**
     * Some specific tests for degree assortativity
     */
    @Test
    public void testDegreeAssortativity()
    {
        DirectedNodeEdgeGraph<String> g = new DenseMemoryGraph<>();
        for (int i = 0; i < 100; ++i)
        {
            for (int j = i + 1; j < 10; ++j)
            {
                g.addEdge("a" + i, "a" + j);
            }
        }
        GraphMetrics<String> metrics = new GraphMetrics<>(g);
        assertEquals(1.0, metrics.degreeAssortativity(), 1e-6);
        g.addEdge("a0", "a0");
        metrics = new GraphMetrics<>(g);
        assertTrue(metrics.degreeAssortativity() > 0);

        g = new DenseMemoryGraph<>();
        for (int i = 0; i < 100; ++i)
        {
            g.addEdge("a", "b" + i);
        }
        metrics = new GraphMetrics<>(g);
        assertEquals(-1.0, metrics.degreeAssortativity(), 1e-6);
        g.addEdge("b0", "b1");
        metrics = new GraphMetrics<>(g);
        assertEquals(-0.98, metrics.degreeAssortativity(), 1e-2);

        // This example from the "Scope" section of https://reference.wolfram.com/language/ref/GraphAssortativity.html
        g = new DenseMemoryGraph<>();
        g.addEdge("2", "1");
        g.addEdge("3", "1");
        g.addEdge("6", "1");
        g.addEdge("5", "1");
        g.addEdge("3", "6");
        g.addEdge("4", "6");
        g.addEdge("4", "5");
        metrics = new GraphMetrics<>(g);
        assertEquals(-5.0 / 9.0, metrics.degreeAssortativity(), 1e-6);
    }

    /**
     * Some corner-cases for triangle tests (no pun intended)
     */
    @Test
    public void testTriangleCornerCases()
    {
        // First test -- even though there are three different edges, they only
        // pass through two nodes.  By definition, a triangle requires three
        // nodes.
        DirectedNodeEdgeGraph<String> g = new DenseMemoryGraph<>();
        g.addEdge("a", "b");
        g.addEdge("b", "b");
        g.addEdge("b", "a");
        GraphMetrics<String> m = new GraphMetrics<>(g);
        assertEquals(0, m.numNodeTriangles("a"));
        assertEquals(0, m.numNodeTriangles("b"));
        assertEquals(0, m.numEdgeTriangles(0));
        assertEquals(0, m.numEdgeTriangles(1));
        assertEquals(0, m.numEdgeTriangles(2));

        // Second test -- even though there are many distinct edge-sets that
        // allow paths through these three nodes, we consider the triangle
        // the same here.
        g = new DenseMemoryGraph<>();
        g.addEdge("a", "b");
        g.addEdge("a", "b");
        g.addEdge("b", "c");
        g.addEdge("a", "c");
        g.addEdge("c", "a");
        g.addEdge("b", "a");
        m = new GraphMetrics<>(g);
        assertEquals(1, m.numNodeTriangles("a"));
        assertEquals(1, m.numNodeTriangles("b"));
        assertEquals(1, m.numNodeTriangles("c"));
        assertEquals(1, m.numEdgeTriangles(0));
        assertEquals(1, m.numEdgeTriangles(1));
        assertEquals(1, m.numEdgeTriangles(2));
        assertEquals(1, m.numEdgeTriangles(3));
        assertEquals(1, m.numEdgeTriangles(4));
        assertEquals(1, m.numEdgeTriangles(5));
    }

    /**
     * Tests eccentricity against the distances from each node, on random
     * graphs that include self loops, repeated edges and unconnected nodes.
     */
    @Test
    public void testEccentricityRandom()
    {
        final Random random = new Random(1);
        for (int trial = 0; trial < 2000; trial++)
        {
            final int n = 1 + random.nextInt(8);
            final DirectedNodeEdgeGraph<Integer> graph =
                new DenseMemoryGraph<>();
            for (int i = 0; i < n; i++)
            {
                graph.addNode(i);
            }
            for (int k = random.nextInt(2 * n); k > 0; k--)
            {
                graph.addEdge(random.nextInt(n), random.nextInt(n));
            }

            final GraphMetrics<Integer> metrics = new GraphMetrics<>(graph);
            boolean connected = true;
            int radius = Integer.MAX_VALUE;
            int diameter = 0;
            for (int i = 0; i < n; i++)
            {
                int eccentricity = 0;
                for (final int distance : metrics.computeAllDistancesForNode(i))
                {
                    if (distance == Integer.MAX_VALUE)
                    {
                        connected = false;
                    }
                    else
                    {
                        eccentricity = Math.max(eccentricity, distance);
                    }
                }
                assertEquals(eccentricity,
                    metrics.getPerNodeEccentricityById(i));
                radius = Math.min(radius, eccentricity);
                diameter = Math.max(diameter, eccentricity);
            }
            assertEquals(connected, metrics.isWcc());
            assertEquals(connected ? radius : Integer.MAX_VALUE,
                metrics.getRadius());
            assertEquals(connected ? diameter : Integer.MAX_VALUE,
                metrics.getDiameter());
        }
    }

    /**
     * Tests the eccentricity of a leaf whose neighbor doesn't need its own
     * search, since the searches from other nodes settle it.
     */
    @Test
    public void testEccentricityLeaf()
    {
        final DirectedNodeEdgeGraph<Integer> graph = new DenseMemoryGraph<>();
        for (int i = 0; i < 6; i++)
        {
            graph.addNode(i);
        }
        graph.addEdge(0, 2);
        graph.addEdge(0, 4);
        graph.addEdge(0, 5);
        graph.addEdge(1, 4);
        graph.addEdge(1, 5);
        graph.addEdge(2, 3);
        final GraphMetrics<Integer> metrics = new GraphMetrics<>(graph);
        assertEquals(4, metrics.getPerNodeEccentricityById(3));
        assertEquals(4, metrics.getDiameter());
        assertEquals(2, metrics.getRadius());
    }

    /**
     * Tests graphs that are too small to have a node with two neighbors.
     */
    @Test
    public void testSmallGraphs()
    {
        final DirectedNodeEdgeGraph<String> graph = new DenseMemoryGraph<>();
        final GraphMetrics<String> metrics = new GraphMetrics<>(graph);
        // An empty graph has no component, so it is not a single one.
        assertFalse(metrics.isWcc());
        assertEquals(Integer.MAX_VALUE, metrics.getRadius());
        assertEquals(Integer.MAX_VALUE, metrics.getDiameter());

        graph.addNode("a");
        metrics.clear();
        assertTrue(metrics.isWcc());
        assertEquals(0, metrics.getRadius());
        assertEquals(0, metrics.getDiameter());
        assertEquals(0.0, metrics.getPerNodeBetweennessCentrality("a"), 0.0);

        graph.addNode("b");
        metrics.clear();
        assertFalse(metrics.isWcc());
        assertEquals(Integer.MAX_VALUE, metrics.getRadius());
        assertEquals(Integer.MAX_VALUE, metrics.getDiameter());

        graph.addEdge("a", "b");
        metrics.clear();
        assertTrue(metrics.isWcc());
        assertEquals(1, metrics.getRadius());
        assertEquals(1, metrics.getDiameter());
        assertEquals(0.0, metrics.getPerNodeBetweennessCentrality("a"), 0.0);
        assertEquals(0.0, metrics.getPerEdgeTriangleDensity(0), 0.0);

        graph.addEdge("c", "d");
        metrics.clear();
        assertFalse(metrics.isWcc());
        assertEquals(1, metrics.getPerNodeEccentricity("c"));
        assertEquals(Integer.MAX_VALUE, metrics.getDiameter());
    }

    /**
     * Tests that clear forgets the betweenness.
     */
    @Test
    public void testClearBetweenness()
    {
        final DirectedNodeEdgeGraph<String> graph = new DenseMemoryGraph<>();
        graph.addEdge("a", "b");
        graph.addEdge("b", "c");
        final GraphMetrics<String> metrics = new GraphMetrics<>(graph);
        // The only path between two other nodes goes through b.
        assertEquals(1.0, metrics.getPerNodeBetweennessCentrality("b"), 0.0);

        // Now nothing has to go through b.
        graph.addEdge("a", "c");
        metrics.clear();
        assertEquals(0.0, metrics.getPerNodeBetweennessCentrality("b"), 0.0);
    }

    @Test
    public void testEccentricityFurther()
    {
        // Test for a disconnected graph
        DirectedNodeEdgeGraph<String> g = new DenseMemoryGraph<>();
        g.addEdge("a", "b");
        g.addEdge("b", "c");
        g.addEdge("c", "d");
        g.addEdge("d", "e");
        g.addEdge("e", "f");
        g.addEdge("f", "g");
        g.addEdge("h", "i");
        g.addNode("j");
        g.addEdge("k", "l");
        g.addEdge("k", "m");
        g.addEdge("n", "o");
        g.addEdge("n", "p");
        g.addEdge("o", "p");
        GraphMetrics<String> m = new GraphMetrics<>(g);
        assertEquals(6, m.getPerNodeEccentricity("a"));
        assertEquals(5, m.getPerNodeEccentricity("b"));
        assertEquals(4, m.getPerNodeEccentricity("c"));
        assertEquals(3, m.getPerNodeEccentricity("d"));
        assertEquals(4, m.getPerNodeEccentricity("e"));
        assertEquals(5, m.getPerNodeEccentricity("f"));
        assertEquals(6, m.getPerNodeEccentricity("g"));
        assertEquals(1, m.getPerNodeEccentricity("h"));
        assertEquals(1, m.getPerNodeEccentricity("i"));
        assertEquals(0, m.getPerNodeEccentricity("j"));
        assertEquals(0, m.getPerNodeEccentricity("j"));
        assertEquals(1, m.getPerNodeEccentricity("k"));
        assertEquals(2, m.getPerNodeEccentricity("l"));
        assertEquals(2, m.getPerNodeEccentricity("m"));
        assertEquals(1, m.getPerNodeEccentricity("n"));
        assertEquals(1, m.getPerNodeEccentricity("o"));
        assertEquals(1, m.getPerNodeEccentricity("p"));
        assertEquals(Integer.MAX_VALUE, m.getRadius());
        assertEquals(Integer.MAX_VALUE, m.getDiameter());
        assertFalse(m.isWcc());
    }

    @Test
    public void testBetweennessCentrality()
    {
        // Graph and answers from http://support.sas.com/documentation/cdl/en/procgralg/68145/HTML/default/viewer.htm#procgralg_optgraph_examples04.htm
        DirectedNodeEdgeGraph<String> graph = new DenseMemoryGraph<>();
        graph.addEdge("A", "B");
        graph.addEdge("A", "C");
        graph.addEdge("A", "D");
        graph.addEdge("B", "C");
        graph.addEdge("B", "D");
        graph.addEdge("B", "E");
        graph.addEdge("C", "D");
        graph.addEdge("C", "F");
        graph.addEdge("C", "H");
        graph.addEdge("D", "E");
        graph.addEdge("D", "F");
        graph.addEdge("D", "G");
        graph.addEdge("E", "F");
        graph.addEdge("E", "G");
        graph.addEdge("F", "G");
        graph.addEdge("F", "H");
        graph.addEdge("H", "I");
        graph.addEdge("I", "J");

        GraphMetrics<String> m = new GraphMetrics<>(graph);
        assertEquals(0.23148, m.getPerNodeBetweennessCentrality("C"), 1e-5);
        assertEquals(0.23148, m.getPerNodeBetweennessCentrality("F"), 1e-5);
        assertEquals(0.10185, m.getPerNodeBetweennessCentrality("D"), 1e-5);
        assertEquals(0.38889, m.getPerNodeBetweennessCentrality("H"), 1e-5);
        assertEquals(0.02315, m.getPerNodeBetweennessCentrality("B"), 1e-5);
        assertEquals(0.02315, m.getPerNodeBetweennessCentrality("E"), 1e-5);
        assertEquals(0.00000, m.getPerNodeBetweennessCentrality("A"), 1e-5);
        assertEquals(0.00000, m.getPerNodeBetweennessCentrality("G"), 1e-5);
        assertEquals(0.22222, m.getPerNodeBetweennessCentrality("I"), 1e-5);
        assertEquals(0.00000, m.getPerNodeBetweennessCentrality("J"), 1e-5);
    }

    /**
     * Creates a graph with random edges, including self loops.
     *
     * @param   random
     *      The random number generator to use.
     * @param   numNodes
     *      The number of nodes.
     * @param   edgeProbability
     *      The probability of an edge between each pair of nodes.
     * @return
     *      The graph, whose nodes are named by their identifiers.
     */
    private static DirectedNodeEdgeGraph<String> createRandomGraph(
        final Random random,
        final int numNodes,
        final double edgeProbability)
    {
        final DirectedNodeEdgeGraph<String> result = new DenseMemoryGraph<>();
        for (int i = 0; i < numNodes; i++)
        {
            result.addNode("" + i);
        }
        for (int i = 0; i < numNodes; i++)
        {
            for (int j = i; j < numNodes; j++)
            {
                if (random.nextDouble() < edgeProbability)
                {
                    result.addEdge("" + i, "" + j);
                }
            }
        }
        return result;
    }

    /**
     * Finds which nodes have an edge between them, in either direction.
     *
     * @param   graph
     *      The graph.
     * @return
     *      True for each pair of different nodes that have an edge.
     */
    private static boolean[][] createAdjacency(
        final DirectedNodeEdgeGraph<String> graph)
    {
        final int n = graph.getNumNodes();
        final boolean[][] result = new boolean[n][n];
        for (int i = 0; i < graph.getNumEdges(); i++)
        {
            final Pair<Integer, Integer> edge = graph.getEdgeEndpointIds(i);
            final int first = edge.getFirst();
            final int second = edge.getSecond();
            if (first != second)
            {
                result[first][second] = true;
                result[second][first] = true;
            }
        }
        return result;
    }

    /**
     * Tests the triangle counts against looking at every set of three nodes.
     */
    @Test
    public void testTrianglesRandom()
    {
        for (int trial = 0; trial < 50; trial++)
        {
            final DirectedNodeEdgeGraph<String> graph =
                createRandomGraph(this.random, 9, 0.4);
            final boolean[][] adjacent = createAdjacency(graph);
            final int n = graph.getNumNodes();

            final GraphMetrics<String> nodeMetrics = new GraphMetrics<>(graph);
            for (int i = 0; i < n; i++)
            {
                int expected = 0;
                for (int j = 0; j < n; j++)
                {
                    for (int k = j + 1; k < n; k++)
                    {
                        if (adjacent[i][j] && adjacent[j][k] && adjacent[i][k])
                        {
                            expected++;
                        }
                    }
                }
                assertEquals(expected, nodeMetrics.numNodeTriangles(i));
            }

            // This asks for the edges first, on metrics with nothing computed.
            final GraphMetrics<String> edgeMetrics = new GraphMetrics<>(graph);
            for (int i = 0; i < graph.getNumEdges(); i++)
            {
                final Pair<Integer, Integer> edge = graph.getEdgeEndpointIds(i);
                final Set<Integer> expected = new HashSet<>();
                for (int k = 0; k < n; k++)
                {
                    if (adjacent[edge.getFirst()][edge.getSecond()]
                        && adjacent[edge.getFirst()][k]
                        && adjacent[edge.getSecond()][k])
                    {
                        expected.add(k);
                    }
                }
                assertEquals(expected,
                    edgeMetrics.getEdgeTriangleOtherEndpointIds(i));
                assertEquals(expected.size(), edgeMetrics.numEdgeTriangles(i));
            }
        }
    }

    /**
     * Tests the distances between nodes against the shortest paths from the
     * Floyd-Warshall algorithm.
     */
    @Test
    public void testComputeAllDistancesForNodeRandom()
    {
        for (int trial = 0; trial < 50; trial++)
        {
            final DirectedNodeEdgeGraph<String> graph =
                createRandomGraph(this.random, 10, 0.2);
            final boolean[][] adjacent = createAdjacency(graph);
            final int n = graph.getNumNodes();
            // Longer than any path, but adding two of them can't overflow.
            final int unreachable = 1000;
            final int[][] expected = new int[n][n];
            for (int i = 0; i < n; i++)
            {
                Arrays.fill(expected[i], unreachable);
                expected[i][i] = 0;
                for (int j = 0; j < n; j++)
                {
                    if (adjacent[i][j])
                    {
                        expected[i][j] = 1;
                    }
                }
            }
            for (int k = 0; k < n; k++)
            {
                for (int i = 0; i < n; i++)
                {
                    for (int j = 0; j < n; j++)
                    {
                        expected[i][j] = Math.min(expected[i][j],
                            expected[i][k] + expected[k][j]);
                    }
                }
            }

            final GraphMetrics<String> metrics = new GraphMetrics<>(graph);
            for (int i = 0; i < n; i++)
            {
                final int[] actual = metrics.computeAllDistancesForNode(i);
                for (int j = 0; j < n; j++)
                {
                    assertEquals(expected[i][j] >= unreachable
                        ? Integer.MAX_VALUE : expected[i][j], actual[j]);
                }
            }
        }
    }

    /**
     * Tests that asking about a node by its name and identifier give the same
     * answer, and that each metric can be the first one asked for.
     */
    @Test
    public void testNamesAndIds()
    {
        final DirectedNodeEdgeGraph<String> graph = new DenseMemoryGraph<>();
        graph.addEdge("a", "b");
        graph.addEdge("b", "c");
        graph.addEdge("c", "a");
        graph.addEdge("c", "d");
        final int c = graph.getNodeId("c");
        final Set<Integer> successors = new HashSet<>(Arrays.asList(
            graph.getNodeId("a"), graph.getNodeId("d")));
        final Set<Integer> neighbors = new HashSet<>(successors);
        neighbors.add(graph.getNodeId("b"));

        assertEquals(successors, new GraphMetrics<>(graph).successorIds("c"));
        assertEquals(successors, new GraphMetrics<>(graph).successorIds(c));
        assertEquals(neighbors, new GraphMetrics<>(graph).neighborIds("c"));
        assertEquals(neighbors, new GraphMetrics<>(graph).neighborIds(c));
        assertEquals(1, new GraphMetrics<>(graph)
            .getNodeTriangleEndpointIds("c").size());
        assertEquals(
            new GraphMetrics<>(graph).getNodeTriangleEndpointIds(c),
            new GraphMetrics<>(graph).getNodeTriangleEndpointIds("c"));
        assertEquals(1,
            new GraphMetrics<>(graph).getPerNodeEccentricity("c"));
        assertEquals(1,
            new GraphMetrics<>(graph).getPerNodeEccentricityById(c));
        assertEquals(1, new GraphMetrics<>(graph).getRadius());
        assertEquals(2, new GraphMetrics<>(graph).getDiameter());
        assertTrue(new GraphMetrics<>(graph).isWcc());
        assertEquals(
            new GraphMetrics<>(graph).getPerNodeBetweennessCentrality("c"),
            new GraphMetrics<>(graph).getPerNodeBetweennessCentralityById(c),
            0.0);
        // The edge from a to b has 1 triangle, and both nodes have degree 2.
        assertEquals(1.0,
            new GraphMetrics<>(graph).getPerEdgeTriangleDensity(0), 0.0);
    }

    /**
     * Test of clear method, of class GraphMetrics, after adding to the graph.
     */
    @Test
    public void testClear()
    {
        final DirectedNodeEdgeGraph<String> graph = new DenseMemoryGraph<>();
        graph.addEdge("a", "b");
        graph.addEdge("b", "c");
        graph.addEdge("c", "d");
        final GraphMetrics<String> metrics = new GraphMetrics<>(graph);
        assertEquals(1, metrics.degree("a"));
        assertEquals(1, metrics.numNeighbors("a"));
        assertEquals(1, metrics.numSuccessors("a"));
        assertEquals(0, metrics.numNodeTriangles("a"));
        assertEquals(0, metrics.numEdgeTriangles(0));
        assertEquals(0.0, metrics.getEdgeJaccardSimilarity(0), 0.0);
        assertEquals(0.0, metrics.getPerEdgeTriangleDensity(0), 0.0);
        assertEquals(-0.5, metrics.degreeAssortativity(), 1e-12);
        assertEquals(3, metrics.getPerNodeEccentricity("a"));
        assertEquals(3, metrics.getDiameter());
        assertEquals(2, metrics.getRadius());
        assertTrue(metrics.isWcc());

        // The first edge is still the one from a to b.
        graph.addEdge("a", "c");
        graph.addNode("alone");
        metrics.clear();
        assertEquals(2, metrics.degree("a"));
        assertEquals(2, metrics.numNeighbors("a"));
        assertEquals(2, metrics.numSuccessors("a"));
        assertEquals(1, metrics.numNodeTriangles("a"));
        assertEquals(1, metrics.numEdgeTriangles(0));
        assertEquals(1.0 / 3.0, metrics.getEdgeJaccardSimilarity(0), 1e-12);
        assertEquals(1.0, metrics.getPerEdgeTriangleDensity(0), 0.0);
        assertEquals(new GraphMetrics<>(graph).degreeAssortativity(),
            metrics.degreeAssortativity(), 0.0);
        assertEquals(2, metrics.getPerNodeEccentricity("a"));
        assertEquals(Integer.MAX_VALUE, metrics.getDiameter());
        assertEquals(Integer.MAX_VALUE, metrics.getRadius());
        assertFalse(metrics.isWcc());
    }

}
