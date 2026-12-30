/*
 * File:                DBSCANClustererTest.java
 * Authors:             Quinn McNamara
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright August 16, 2016, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.learning.algorithm.clustering;

import gov.sandia.cognition.learning.algorithm.clustering.cluster.DefaultCluster;
import gov.sandia.cognition.learning.algorithm.clustering.cluster.DefaultClusterCreator;
import gov.sandia.cognition.learning.function.distance.CosineDistanceMetric;
import gov.sandia.cognition.learning.function.distance.EuclideanDistanceMetric;
import gov.sandia.cognition.learning.function.distance.EuclideanDistanceSquaredMetric;
import gov.sandia.cognition.math.Semimetric;
import gov.sandia.cognition.math.Semimetric;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Random;
import junit.framework.TestCase;
import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static junit.framework.TestCase.assertSame;
import static org.junit.Assert.assertThrows;

/**
 * This class implements JUnit tests for the following classes:
 *
 * DBSCANClusterer
 *
 * @author Quinn McNamara
 * @since 1.0
 */
public class DBSCANClustererTest
    extends TestCase
{

    /**
     * The distance metric used in tests.
     */
    protected EuclideanDistanceMetric metric = null;

    /**
     * The cluster creator used in tests.
     */
    protected DefaultClusterCreator<Vector> creator = null;

    /**
     * Creates a new instance of KMeansClustererTest.
     *
     * @param testName The test name.
     */
    public DBSCANClustererTest(
        String testName)
    {
        super(testName);

        this.metric = EuclideanDistanceMetric.INSTANCE;
        this.creator = new DefaultClusterCreator<Vector>();
    }

    /**
     * Creates a new clusterer to test.
     *
     * @return A new cluster to test.
     */
    public DBSCANClusterer<Vector, DefaultCluster<Vector>> createClusterer()
    {
        return new DBSCANClusterer<Vector, DefaultCluster<Vector>>(
            1.0, 1, this.metric, this.creator);
    }

    /**
     * Tests the creation of a spatial index
     *
     * If this test fails, contact Quinn McNamara.
     */
    public void testSpatialIndex()
    {
        DBSCANClusterer<Vector, DefaultCluster<Vector>> dbscan
            = this.createClusterer();
        ArrayList<Vector> elements = new ArrayList<Vector>();
        elements.add(new Vector2(1.0, 1.0));
        Collection<DefaultCluster<Vector>> clusters = dbscan.learn(elements);

        // We are using Euclidean distance and Vectors,
        // so the spatial index should be used.
        assertNotNull(dbscan.getSpatialIndex());
    }

    /**
     * Tests the creation of a KMeansClusterer.
     *
     * If this test fails, contact Quinn McNamara.
     */
    public void testCreation()
    {
        DBSCANClusterer<Vector, DefaultCluster<Vector>> dbscan
            = this.createClusterer();

        assertEquals(0, dbscan.getClusterCount());
        assertSame(this.creator, dbscan.getCreator());
    }

    /**
     * Tests the clustering of a KMeansClusterer.
     *
     * If this test fails, contact Quinn McNamara.
     */
    public void testClustering()
    {
        DBSCANClusterer<Vector, DefaultCluster<Vector>> dbscan
            = this.createClusterer();

        ArrayList<Vector> elements = new ArrayList<Vector>();
        Collection<DefaultCluster<Vector>> clusters = null;
        ArrayList<DefaultCluster<Vector>> clustersList = null;

        Vector2 v1 = new Vector2(1.0, 1.0);
        Vector2 v2 = new Vector2(1.0, 1.2);
        Vector2 v3 = new Vector2(-1.0, 4.0);
        Vector2 v4 = new Vector2(-1.0, 4.2);

        clusters = dbscan.learn(elements);
        assertNull(clusters);

        // Add a vector to the list of elements.
        elements.add(v1);

        // Should give a noise cluster and a cluster with the single point.
        clusters = dbscan.learn(elements);
        assertNotNull(clusters);
        assertEquals(2, clusters.size());

        // Add some more elements.
        elements.add(v2);
        elements.add(v3);
        elements.add(v4);

        // Should give two content clusters and one noise cluster
        clusters = dbscan.learn(elements);
        assertNotNull(clusters);
        assertEquals(3, clusters.size());

        DefaultCluster<Vector> cluster1 = dbscan.getCluster(0);
        DefaultCluster<Vector> cluster2 = dbscan.getCluster(1);
        DefaultCluster<Vector> cluster3 = dbscan.getCluster(1);

        // v1 and v2 should be clustered, v3 and v4 should be clustered
        assertNotNull(cluster1);
        assertNotNull(cluster2);
        assertNotNull(cluster3);
        assertEquals(0, cluster1.getMembers().size());
        assertEquals(2, cluster2.getMembers().size());
        assertEquals(2, cluster3.getMembers().size());
    }

    /**
     * Tests that noise goes in the first cluster, with a metric, which uses a
     * spatial index, and a semimetric, which can't. Learning again gives the
     * same answer.
     */
    public void testNoise()
    {
        final Vector east = new Vector2(1.0, 0.0);
        final Vector nearEast = new Vector2(1.0, 0.1);
        final Vector north = new Vector2(0.0, 1.0);
        final Vector nearNorth = new Vector2(0.1, 1.0);
        final Vector southWest = new Vector2(-1.0, -1.0);
        final ArrayList<Vector> elements = new ArrayList<Vector>(
            Arrays.asList(east, southWest, north, nearEast, nearNorth));

        final ArrayList<Semimetric<? super Vector>> metrics =
            new ArrayList<Semimetric<? super Vector>>();
        metrics.add(this.metric);
        metrics.add(CosineDistanceMetric.INSTANCE);
        for (final Semimetric<? super Vector> semimetric : metrics)
        {
            final DBSCANClusterer<Vector, DefaultCluster<Vector>> instance =
                new DBSCANClusterer<Vector, DefaultCluster<Vector>>(
                    0.2, 2, semimetric, this.creator);
            for (int i = 0; i < 2; i++)
            {
                assertEquals(3, instance.learn(elements).size());
                assertEquals(3, instance.getClusterCount());
                assertEquals(Arrays.asList(southWest),
                    instance.getCluster(0).getMembers());
                assertEquals(Arrays.asList(east, nearEast),
                    instance.getCluster(1).getMembers());
                assertEquals(Arrays.asList(north, nearNorth),
                    instance.getCluster(2).getMembers());
            }

            // Fewer points than before.
            instance.learn(Arrays.asList(southWest));
            assertEquals(1, instance.getClusterCount());
            assertEquals(Arrays.asList(southWest),
                instance.getCluster(0).getMembers());
        }
    }

    /**
     * Tests that a point on the border of a cluster is in it, whatever the
     * order of the points. Only the middle point here has enough neighbors to
     * start a cluster, so the others look like noise if they come first.
     */
    public void testBorderPoints()
    {
        final Vector left = new Vector2(0.0, 0.0);
        final Vector middle = new Vector2(0.9, 0.0);
        final Vector right = new Vector2(1.8, 0.0);
        final Vector far = new Vector2(9.0, 0.0);
        final ArrayList<Vector> elements = new ArrayList<Vector>(
            Arrays.asList(left, middle, right, far));
        final Random random = new Random(1);
        for (int i = 0; i < 50; i++)
        {
            Collections.shuffle(elements, random);
            final DBSCANClusterer<Vector, DefaultCluster<Vector>> instance =
                new DBSCANClusterer<Vector, DefaultCluster<Vector>>(
                    1.0, 3, this.metric, this.creator);
            assertEquals(2, instance.learn(elements).size());
            assertEquals(Arrays.asList(far),
                instance.getCluster(0).getMembers());
            assertEquals(3, instance.getCluster(1).getMembers().size());
            assertEquals(new HashSet<Vector>(
                Arrays.asList(left, middle, right)),
                new HashSet<Vector>(instance.getCluster(1).getMembers()));
        }
    }

    /**
     * Tests that every copy of a repeated point is kept, whether the point is
     * inside a cluster, on its border or noise.
     */
    public void testEqualPoints()
    {
        final Vector left = new Vector2(0.0, 0.0);
        final Vector middle = new Vector2(0.4, 0.0);
        final Vector right = new Vector2(0.8, 0.0);
        final Vector border = new Vector2(1.2, 0.0);
        final Vector far = new Vector2(9.0, 0.0);
        final ArrayList<Vector> elements = new ArrayList<Vector>(
            Arrays.asList(far, border, left, middle, middle.clone(), right,
                border.clone(), far.clone()));

        final ArrayList<Semimetric<? super Vector>> metrics =
            new ArrayList<Semimetric<? super Vector>>();
        metrics.add(this.metric);
        metrics.add(EuclideanDistanceSquaredMetric.INSTANCE);
        for (final Semimetric<? super Vector> semimetric : metrics)
        {
            final DBSCANClusterer<Vector, DefaultCluster<Vector>> instance =
                new DBSCANClusterer<Vector, DefaultCluster<Vector>>(
                    0.5, 4, semimetric, this.creator);
            assertEquals(2, instance.learn(elements).size());
            assertEquals(Arrays.asList(far, far),
                instance.getCluster(0).getMembers());

            final ArrayList<Vector> members = new ArrayList<Vector>(
                instance.getCluster(1).getMembers());
            assertEquals(6, members.size());
            assertEquals(2, Collections.frequency(members, middle));
            assertEquals(2, Collections.frequency(members, border));
            assertTrue(members.contains(left));
            assertTrue(members.contains(right));
        }
    }

    /**
     * Tests for NullPointerExceptions
     *
     * If this test fails, contact Quinn McNamara
     */
    public void testClusteringAvoidNulls()
    {
        DBSCANClusterer<Vector, DefaultCluster<Vector>> instance
            = this.createClusterer();

        ArrayList<Vector> data = new ArrayList<Vector>();

        Vector2 v1 = new Vector2(1.0, 1.0);
        Vector2 v2 = new Vector2(2.0, 2.0);
        data.add(v1.clone());
        data.add(v1.clone());
        data.add(v2.clone());
        data.add(v1.clone());
        data.add(v2.clone());
        data.add(v2.clone());

        Collection<DefaultCluster<Vector>> result = instance.learn(data);
    }

    /**
     * Tests setNeighborhoodRadius of class DBSCANClusterer with bad values.
     */
    public void testSetNeighborhoodRadiusBad()
    {
        final DBSCANClusterer<?, ?> instance = this.createClusterer();
        for (final double bad : new double[] {-0.1, 1.1, Double.NaN})
        {
            assertThrows(IllegalArgumentException.class, () ->
                instance.setNeighborhoodRadius(bad));
        }
    }

    /**
     * Tests the default settings.
     */
    public void testDefaults()
    {
        final DBSCANClusterer<Vector, DefaultCluster<Vector>> instance =
            new DBSCANClusterer<Vector, DefaultCluster<Vector>>(
                this.metric, this.creator);
        assertEquals(DBSCANClusterer.DEFAULT_EPS,
            instance.getNeighborhoodRadius());
        assertEquals((double) DBSCANClusterer.DEFAULT_MIN_SAMPLES,
            instance.getMinSamples());
        assertSame(this.metric, instance.getMetric());
    }

    /**
     * Tests that a point far from the others isn't in their clusters, which
     * come after the one for noise. This is done with a metric, which uses a
     * spatial index, and with a semimetric, which can't.
     */
    public void testClusteringWithNoise()
    {
        final Vector east = new Vector2(1.0, 0.0);
        final Vector nearEast = new Vector2(1.0, 0.1);
        final Vector north = new Vector2(0.0, 1.0);
        final Vector nearNorth = new Vector2(0.1, 1.0);
        final Vector southWest = new Vector2(-1.0, -1.0);
        final ArrayList<Vector> elements = new ArrayList<Vector>(
            Arrays.asList(east, southWest, north, nearEast, nearNorth));

        final ArrayList<Semimetric<? super Vector>> metrics =
            new ArrayList<Semimetric<? super Vector>>();
        metrics.add(this.metric);
        metrics.add(CosineDistanceMetric.INSTANCE);
        for (final Semimetric<? super Vector> semimetric : metrics)
        {
            final DBSCANClusterer<Vector, DefaultCluster<Vector>> instance =
                new DBSCANClusterer<Vector, DefaultCluster<Vector>>(
                    0.2, 2, semimetric, this.creator);
            final DBSCANClusterer<Vector, DefaultCluster<Vector>> clone =
                instance.clone();
            for (final DBSCANClusterer<Vector, DefaultCluster<Vector>> dbscan
                : Arrays.asList(instance, clone))
            {
                assertEquals(3, dbscan.learn(elements).size());
                assertEquals(Arrays.asList(east, nearEast),
                    new ArrayList<Vector>(dbscan.getCluster(1).getMembers()));
                assertEquals(Arrays.asList(north, nearNorth),
                    new ArrayList<Vector>(dbscan.getCluster(2).getMembers()));
                assertEquals(semimetric == this.metric,
                    dbscan.getSpatialIndex() != null);
            }
        }
    }

}
