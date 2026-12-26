/*
 * File:                OptimizedKMeansClustererTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright March 16, 2006, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 *
 */

package gov.sandia.cognition.learning.algorithm.clustering;

import gov.sandia.cognition.learning.algorithm.clustering.cluster.CentroidCluster;
import gov.sandia.cognition.learning.algorithm.clustering.initializer.FixedClusterInitializer;
import gov.sandia.cognition.learning.function.distance.EuclideanDistanceMetric;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.Vectorizable;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import static org.junit.Assert.assertThrows;

/**
 * This class implements JUnit tests for the following classes:
 *
 *     OptimizedKMeansClusterer
 *
 * @author Justin Basilico
 * @since 1.0
 */
public class OptimizedKMeansClustererTest
    extends KMeansClustererTest
{

    /**
     * Creates a new instance of OptimizedKMeansClustererTest.
     *
     * @param  testName The test name.
     */
    public OptimizedKMeansClustererTest(
        String testName)
    {
        super(testName);
    }

    /**
     * {@inheritDoc}
     *
     * @return {@inheritDoc}
     */
    public 
    @Override
    OptimizedKMeansClusterer<Vector> createClusterer()
    {
        return new OptimizedKMeansClusterer<Vector>(
            0, 1000, this.initializer, this.metric, this.creator);
    }

    /**
     * Tests the creation of an OptimizedKMeansClusterer.
     */
    public 
    @Override
    void testCreation()
    {
        OptimizedKMeansClusterer<Vector> kmeans = this.createClusterer();

        assertEquals(0, kmeans.getNumClusters());
        assertSame(this.initializer, kmeans.getInitializer());
        assertSame(this.metric, kmeans.getMetric());
        assertSame(this.creator, kmeans.getCreator());

        kmeans.setNumRequestedClusters(1);
        assertEquals(1, kmeans.getNumRequestedClusters());
    }

    /**
     * Test of clone method, of class OptimizedKMeansClusterer.
     */
    public void testClone()
    {
        final OptimizedKMeansClusterer<Vector> instance =
            this.createClusterer();
        instance.setNumRequestedClusters(2);
        final ArrayList<Vector> data = this.createUniformData(20);
        instance.learn(data);

        final OptimizedKMeansClusterer<Vector> clone = instance.clone();
        assertNotSame(instance, clone);
        assertEquals(2, clone.getNumRequestedClusters());
        assertNotNull(clone.getMetric());
        assertNotNull(clone.getDivergenceFunction());
        assertNotSame(instance.getDivergenceFunction(),
            clone.getDivergenceFunction());
        assertNull(clone.getClusters());

        // The clone has to be able to learn without changing the original.
        final ArrayList<CentroidCluster<Vector>> clusters =
            instance.getResult();
        assertEquals(2, clone.learn(data).size());
        assertSame(clusters, instance.getResult());
    }

    /**
     * Tests that the bounds only save work: the clusters must be the ones that
     * the standard algorithm finds from the same start. The clusters overlap,
     * so that many points change cluster after the first iteration.
     */
    public void testLearnMatchesKMeans()
    {
        for (int trial = 0; trial < 20; trial++)
        {
            final ArrayList<Vector> data = this.createUniformData(200);
            this.assertMatchesKMeans(data, data.subList(0, 8));
        }
    }

    /**
     * Tests that the clusters match the standard algorithm when some of the
     * clusters are empty.
     */
    public void testLearnMatchesKMeansWithEmptyClusters()
    {
        for (int trial = 0; trial < 20; trial++)
        {
            final ArrayList<Vector> data = this.createUniformData(200);

            // Points go to the first of two equal clusters, so the second one
            // is empty from the first iteration on.
            final ArrayList<Vector> centroids =
                new ArrayList<>(data.subList(0, 6));
            centroids.add(1, centroids.get(0));
            centroids.add(4, centroids.get(3));
            this.assertMatchesKMeans(data, centroids);
        }
    }

    /**
     * Tests that the bounds avoid most of the distance computations of the
     * standard algorithm, which computes one for each point and cluster in
     * every iteration.
     */
    public void testLearnAvoidsDistances()
    {
        final int numClusters = 8;
        final int[] count = new int[1];
        final EuclideanDistanceMetric countingMetric =
            new EuclideanDistanceMetric()
        {
            @Override
            public double evaluate(
                final Vectorizable first,
                final Vectorizable second)
            {
                count[0]++;
                return super.evaluate(first, second);
            }
        };

        int standardCount = 0;
        for (int trial = 0; trial < 20; trial++)
        {
            final ArrayList<Vector> data = this.createUniformData(1000);
            final OptimizedKMeansClusterer<Vector> instance =
                new OptimizedKMeansClusterer<>(numClusters, 1000,
                    this.createInitializer(data.subList(0, numClusters)),
                    countingMetric, this.creator);
            instance.learn(data);
            standardCount +=
                instance.getIteration() * data.size() * numClusters;
        }

        // It is about 0.09, or 0.20 if the upper bounds aren't updated when
        // the distance to the assigned cluster is computed.
        final double fraction = (double) count[0] / standardCount;
        assertTrue("" + fraction, fraction < 0.15);
    }

    /**
     * Creates points drawn uniformly from the unit square.
     *
     * @param   count
     *      The number of points to create.
     * @return
     *      The points.
     */
    private ArrayList<Vector> createUniformData(
        final int count)
    {
        final ArrayList<Vector> result = new ArrayList<>(count);
        for (int i = 0; i < count; i++)
        {
            result.add(new Vector2(
                this.random.nextDouble(), this.random.nextDouble()));
        }
        return result;
    }

    /**
     * Creates an initializer that starts from the given centroids.
     *
     * @param   centroids
     *      The initial centroids.
     * @return
     *      The initializer.
     */
    private FixedClusterInitializer<CentroidCluster<Vector>, Vector> createInitializer(
        final List<Vector> centroids)
    {
        return (
            final int numClusters,
            final Collection<? extends Vector> elements) ->
        {
            final ArrayList<CentroidCluster<Vector>> result =
                new ArrayList<>();
            for (final Vector centroid : centroids)
            {
                result.add(new CentroidCluster<>(centroid));
            }
            return result;
        };
    }

    /**
     * Asserts that the optimized algorithm finds the same clusters as the
     * standard one, in the same number of iterations.
     *
     * @param   data
     *      The data to cluster.
     * @param   centroids
     *      The initial centroids.
     */
    private void assertMatchesKMeans(
        final ArrayList<Vector> data,
        final List<Vector> centroids)
    {
        final FixedClusterInitializer<CentroidCluster<Vector>, Vector> start =
            this.createInitializer(centroids);
        final KMeansClusterer<Vector, CentroidCluster<Vector>> expected =
            new KMeansClusterer<>(centroids.size(), 1000, start,
                this.clusterMetric, this.creator);
        final OptimizedKMeansClusterer<Vector> actual =
            new OptimizedKMeansClusterer<>(centroids.size(), 1000, start,
                this.metric, this.creator);
        expected.learn(data);
        actual.learn(data);

        assertTrue(expected.getIteration() > 2);
        assertEquals(expected.getIteration(), actual.getIteration());
        assertTrue(Arrays.equals(
            expected.getAssignments(), actual.getAssignments()));
        for (int i = 0; i < centroids.size(); i++)
        {
            final CentroidCluster<Vector> expectedCluster =
                expected.getCluster(i);
            if (expectedCluster == null)
            {
                assertNull(actual.getCluster(i));
            }
            else
            {
                assertEquals(expectedCluster.getCentroid(),
                    actual.getClusterCentroid(i));
            }
        }
    }

    /**
     * Tests the constructor of class OptimizedKMeansClusterer with no metric.
     */
    public void testConstructorNullMetric()
    {
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            new OptimizedKMeansClusterer<Vector>(2, 10, null, null, null));
        assertEquals("metric cannot be null.", error.getMessage());
    }
}
