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
import gov.sandia.cognition.testutil.AssertUtil;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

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

    /**
     * Tests that adding and removing members gives the same centroids as
     * creating a cluster from the members.
     */
    @Test
    public void testAddAndRemoveClusterMember()
    {
        final VectorFactory<?> factory = VectorFactory.getDefault();
        final Vector first = factory.copyValues(3.0, 4.0);
        final Vector second = factory.copyValues(0.0, 2.0);
        final Vector third = factory.copyValues(-1.0, 0.0);
        final NormalizedCentroidClusterCreator instance =
            new NormalizedCentroidClusterCreator();
        final NormalizedCentroidCluster<Vectorizable> cluster =
            instance.createCluster();
        assertNull(cluster.getCentroid());
        assertNull(cluster.getNormalizedCentroid());
        assertTrue(cluster.getMembers().isEmpty());

        instance.addClusterMember(cluster, first);
        this.assertCluster(cluster, first);
        instance.addClusterMember(cluster, second);
        this.assertCluster(cluster, first, second);
        instance.addClusterMember(cluster, third);
        this.assertCluster(cluster, first, second, third);

        assertTrue(instance.removeClusterMember(cluster, second));
        this.assertCluster(cluster, first, third);
        // It isn't a member any more, so nothing changes.
        assertFalse(instance.removeClusterMember(cluster, second));
        this.assertCluster(cluster, first, third);

        assertTrue(instance.removeClusterMember(cluster, first));
        this.assertCluster(cluster, third);
        assertTrue(instance.removeClusterMember(cluster, third));
        assertNull(cluster.getCentroid());
        assertNull(cluster.getNormalizedCentroid());
        assertTrue(cluster.getMembers().isEmpty());

        // The members are never changed.
        assertEquals(factory.copyValues(3.0, 4.0), first);
        assertEquals(factory.copyValues(0.0, 2.0), second);
        assertEquals(factory.copyValues(-1.0, 0.0), third);
    }

    /**
     * Checks a cluster against one created from its expected members.
     *
     * @param   actual
     *      The cluster to check.
     * @param   members
     *      The expected members.
     */
    private void assertCluster(
        final NormalizedCentroidCluster<Vectorizable> actual,
        final Vectorizable... members)
    {
        final NormalizedCentroidCluster<Vectorizable> expected =
            new NormalizedCentroidClusterCreator().createCluster(
                Arrays.asList(members));
        assertEquals(Arrays.asList(members),
            new ArrayList<>(actual.getMembers()));
        AssertUtil.assertEquals(expected.getCentroid().convertToVector(),
            actual.getCentroid().convertToVector(), 1e-10);
        AssertUtil.assertEquals(
            expected.getNormalizedCentroid().convertToVector(),
            actual.getNormalizedCentroid().convertToVector(), 1e-10);
    }

}
