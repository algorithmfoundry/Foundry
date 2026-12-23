/*
 * File:            NormalizedCentroidClusterCreatorTest.java
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.clustering.cluster;

import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.Vectorizable;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/** Unit tests for {@link NormalizedCentroidClusterCreator}. */
public class NormalizedCentroidClusterCreatorTest
    extends Object
{

    /** A zero first member must not become the accumulator. */
    @Test
    public void testCreateCluster()
    {
        final VectorFactory<?> factory = VectorFactory.getDefault();
        final Vector zero = factory.createVector(2);
        final Vector other = factory.copyValues(0.0, 4.0);
        final NormalizedCentroidCluster<Vectorizable> cluster =
            new NormalizedCentroidClusterCreator().createCluster(
                Arrays.asList(zero, other));
        assertEquals(factory.createVector(2), zero);
        assertEquals(factory.copyValues(0.0, 2.0), cluster.getCentroid());
        assertEquals(factory.copyValues(0.0, 0.5),
            cluster.getNormalizedCentroid());
    }

}
