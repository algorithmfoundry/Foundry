/*
 * File:                CostSpeedupEnergyFunctionTest.java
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

package gov.sandia.cognition.graph.inference;

import gov.sandia.cognition.graph.DenseMemoryGraph;
import gov.sandia.cognition.graph.DirectedNodeEdgeGraph;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;
import org.junit.Test;

/**
 *
 * @author jdwendt
 */
public class CostSpeedupEnergyFunctionTest
{

    @Test
    public void basicTest()
    {
        DenseMemoryGraph<Integer> graph = new DenseMemoryGraph<>(3, 2);
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        GraphWrappingEnergyFunction.PotentialHandler<Integer, Integer> handler
            = new GraphWrappingEnergyFunction.PotentialHandler<Integer, Integer>()
            {

                private final double[][] pairwisePotentials0 =
                {
                    {
                        1, 2
                    },
                    {
                        4, 1
                    }
                };

                private final double[][] pairwisePotentials1 =
                {
                    {
                        1, 3
                    },
                    {
                        3, 1
                    }
                };

                @Override
                public double getPairwisePotential(
                    DirectedNodeEdgeGraph<Integer> graph,
                    int edgeId,
                    Integer ilabel,
                    Integer jlabel)
                {
                    if (edgeId == 0)
                    {
                        return pairwisePotentials0[ilabel][jlabel];
                    }
                    else if (edgeId == 1)
                    {
                        return pairwisePotentials1[ilabel][jlabel];
                    }
                    throw new RuntimeException("Input edge id: " + edgeId
                        + " does not exist in the graph");
                    }

                    @Override
                    public double getUnaryPotential(
                        DirectedNodeEdgeGraph<Integer> graph,
                        int i,
                        Integer label,
                        Integer assignedLabel)
                    {
                        return 1.0;
                        }

                        @Override
                        public List<Integer> getPossibleLabels(
                            DirectedNodeEdgeGraph<Integer> graph,
                            int nodeId)
                        {
                            List<Integer> ret = new ArrayList<>();
                            ret.add(0);
                            ret.add(1);
                            return ret;
                            }

            };
        GraphWrappingEnergyFunction<Integer, Integer> fn
            = new GraphWrappingEnergyFunction<>(graph, handler);
        EnergyFunctionSolver<Integer> bp = new SumProductBeliefPropagation<>();
        bp.init(new CostSpeedupEnergyFunction<>(fn));
        assertTrue(bp.solve());
        InferenceHelper.testExactResults(graph, fn, bp, new double[]
        {
            0.375, 0.625, 0.625, 0.375, 0.4375, 0.5625
        }, false);
    }

    /**
     * Tests that costs are kept until clearStoredCosts is called.
     */
    @Test
    public void testClearStoredCosts()
    {
        final DenseMemoryGraph<String> graph = new DenseMemoryGraph<>(2, 1);
        graph.addEdge("a", "b");
        final double[] scale = {1.0};
        final GraphWrappingEnergyFunction<Integer, String> wrapped =
            new GraphWrappingEnergyFunction<>(graph,
                new GraphWrappingEnergyFunction
                    .PotentialHandler<Integer, String>()
        {
            @Override
            public double getPairwisePotential(
                final DirectedNodeEdgeGraph<String> graph,
                final int edgeId,
                final Integer ilabel,
                final Integer jlabel)
            {
                return scale[0] * (1 + 2 * ilabel + jlabel);
            }

            @Override
            public double getUnaryPotential(
                final DirectedNodeEdgeGraph<String> graph,
                final int i,
                final Integer label,
                final Integer assignedLabel)
            {
                return label.equals(assignedLabel) ? 100.0
                    : scale[0] * (1 + label);
            }

            @Override
            public List<Integer> getPossibleLabels(
                final DirectedNodeEdgeGraph<String> graph,
                final int nodeId)
            {
                return Arrays.asList(0, 1);
            }
        });
        final CostSpeedupEnergyFunction<Integer, String> instance =
            new CostSpeedupEnergyFunction<>(wrapped);

        assertEquals(1, instance.numEdges());
        assertEquals(2, instance.numNodes());
        assertEquals(wrapped.getEdge(0), instance.getEdge(0));
        assertEquals(-Math.log(2.0), instance.getUnaryCost(0, 1), 1e-12);
        assertEquals(-Math.log(3.0), instance.getPairwiseCost(0, 1, 0), 1e-12);
        assertEquals(-Math.log(2.0), instance.getPairwiseCost(0, 0, 1), 1e-12);

        // The potentials change right away, but the costs are stored.
        scale[0] = 5.0;
        assertEquals(10.0, instance.getUnaryPotential(0, 1), 0.0);
        assertEquals(15.0, instance.getPairwisePotential(0, 1, 0), 0.0);
        assertEquals(-Math.log(2.0), instance.getUnaryCost(0, 1), 1e-12);
        assertEquals(-Math.log(3.0), instance.getPairwiseCost(0, 1, 0), 1e-12);

        instance.clearStoredCosts();
        assertEquals(-Math.log(10.0), instance.getUnaryCost(0, 1), 1e-12);
        assertEquals(-Math.log(15.0), instance.getPairwiseCost(0, 1, 0), 1e-12);

        // A label is set on the function it wraps.
        instance.setLabel("b", 1);
        assertEquals(100.0,
            wrapped.getUnaryPotential(graph.getNodeId("b"), 1), 0.0);

        // Costs for a label the node can't have.
        assertThrows(RuntimeException.class, () ->
            instance.getUnaryCost(0, 2));
    }

}
