/*
 * File:                KMeansClustererTest.java
 * Authors:             Justin Basilico
 * Authors:             Jeff Piersol
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright April 4, 2016, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.learning.algorithm.clustering;

import gov.sandia.cognition.learning.algorithm.clustering.cluster.CentroidCluster;
import gov.sandia.cognition.learning.algorithm.clustering.cluster.ClusterCreator;
import gov.sandia.cognition.learning.algorithm.clustering.cluster.MiniBatchCentroidCluster;
import gov.sandia.cognition.learning.function.distance.EuclideanDistanceMetric;
import gov.sandia.cognition.learning.algorithm.clustering.cluster.VectorMeanMiniBatchCentroidClusterCreator;
import gov.sandia.cognition.learning.algorithm.clustering.divergence.CentroidClusterDivergenceFunction;
import gov.sandia.cognition.learning.algorithm.clustering.initializer.FixedClusterInitializer;
import gov.sandia.cognition.learning.algorithm.clustering.initializer.GreedyClusterInitializer;
import gov.sandia.cognition.learning.function.distance.CosineDistanceMetric;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.testutil.CloneChecker;
import gov.sandia.cognition.util.NamedValue;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Random;
import junit.framework.TestCase;
import static org.junit.Assert.assertThrows;

/**
 * This class implements JUnit tests for the following classes:
 *
 * MiniBatchKMeansClusterer
 *
 * @author Justin Basilico
 * @author Jeff Piersol
 * @since 4.0.0
 */
public class MiniBatchKMeansClustererTest
    extends TestCase
{

    /**
     * The distance metric used in tests.
     */
    protected EuclideanDistanceMetric metric = null;

    /**
     * The cluster creator used in tests.
     */
    protected ClusterCreator<MiniBatchCentroidCluster, Vector> creator = null;

    /**
     * The random number generator used in tests.
     */
    protected Random random = null;

    /**
     * The cluster initializer used in tests.
     */
    protected FixedClusterInitializer<MiniBatchCentroidCluster, Vector> initializer
        = null;

    /**
     * Creates a new instance of MiniBatchKMeansClustererTest.
     *
     * @param testName The test name.
     */
    public MiniBatchKMeansClustererTest(
        String testName)
    {
        super(testName);

        this.metric = EuclideanDistanceMetric.INSTANCE;
        this.creator = VectorMeanMiniBatchCentroidClusterCreator.INSTANCE;
        this.random = new Random(1);
        this.initializer = new GreedyClusterInitializer<>(
            CosineDistanceMetric.INSTANCE, creator, random);
    }

    /**
     * Creates a new clusterer to test.
     *
     * @return A new cluster to test.
     */
    public MiniBatchKMeansClusterer<Vector> createClusterer()
    {
        return new MiniBatchKMeansClusterer<>(
            0, 100, this.initializer, this.metric, this.creator,
            this.random);
    }

    /**
     * Tests the creation of a MiniBatchKMeansClusterer.
     */
    public void testCreation()
    {
        MiniBatchKMeansClusterer<Vector> kmeans
            = this.createClusterer();

        assertEquals(0, kmeans.getNumClusters());
        assertSame(this.initializer, kmeans.getInitializer());
        assertEquals(this.metric,
            ((CentroidClusterDivergenceFunction) kmeans.getDivergenceFunction()).getDivergenceFunction());
        assertSame(this.creator, kmeans.getCreator());

        kmeans.setNumRequestedClusters(1);
        assertEquals(1, kmeans.getNumRequestedClusters());
    }

    /**
     * Tests the clustering of a MiniBatchKMeansClusterer.
     */
    public void testClustering()
    {
        MiniBatchKMeansClusterer<Vector> kmeans
            = this.createClusterer();
        assertEquals(0, kmeans.getNumElements());

        ArrayList<Vector> elements = new ArrayList<>();
        Collection<MiniBatchCentroidCluster> clusters = null;
        ArrayList<CentroidCluster<Vector>> clustersList = null;

        Vector2 v1 = new Vector2(-2.0, 0.0);
        Vector2 v2 = new Vector2(-1.0, 2.0);
        Vector2 v3 = new Vector2(0.0, 3.0);
        Vector2 v4 = new Vector2(3.0, 1.0);
        Vector2 v5 = new Vector2(3.0, -1.0);

        kmeans.setNumRequestedClusters(0);
        clusters = kmeans.learn(elements);
        assertNotNull(clusters);
        assertEquals(0, clusters.size());

        kmeans.setNumRequestedClusters(1);
        clusters = kmeans.learn(elements);
        assertNotNull(clusters);
        assertEquals(0, clusters.size());

        // Add a vector to the list of elements.
        elements.add(v1);

        // Try giving no clusters to create with a non-empty list of elements.
        kmeans.setNumRequestedClusters(0);
        clusters = kmeans.learn(elements);
        assertNotNull(clusters);
        assertEquals(0, clusters.size());

        // Try creating one cluster from one element.
        kmeans.setNumRequestedClusters(1);
        clusters = kmeans.learn(elements);
        assertNotNull(clusters);
        assertEquals(1, clusters.size());

        // Try creating two clusters from one element. Should return non-null b/c of greedy initializer.
        kmeans.setNumRequestedClusters(2);
        clusters = kmeans.learn(elements);
        assertNotNull(clusters);
        assertEquals(1, clusters.size());

        // Add some more elements.
        elements.add(v2);
        elements.add(v3);
        elements.add(v4);
        elements.add(v5);

        // Use spherical k-means
        kmeans.setNumRequestedClusters(2);
        kmeans.setDivergenceFunction(new CentroidClusterDivergenceFunction<>(
            CosineDistanceMetric.INSTANCE));
        kmeans.setMinibatchSize(20);
        clusters = kmeans.learn(elements);
        assertNotNull(clusters);
        assertEquals(2, clusters.size());

//        clustersList = new ArrayList<CentroidCluster<Vector>>(clusters);
        int biggerClusterIdx = kmeans.getCluster(0).getMembers().size()
            >= kmeans.getCluster(1).getMembers().size() ? 0 : 1;
        int smallerClusterIdx = biggerClusterIdx == 1 ? 0 : 1;
        CentroidCluster<Vector> cluster1 = kmeans.getCluster(biggerClusterIdx);
        CentroidCluster<Vector> cluster2 = kmeans.getCluster(smallerClusterIdx);

        assertNotNull(cluster1);
        assertNotNull(cluster2);
        assertEquals(3, cluster1.getMembers().size());
        assertEquals(2, cluster2.getMembers().size());

        Vector centroid1 = cluster1.getCentroid();
        Vector centroid2 = cluster2.getCentroid();
        centroid1.unitVectorEquals(); // part of spherical k-means
        centroid2.unitVectorEquals();

        assertNotNull(centroid1);
        assertNotNull(centroid2);
        assertFalse(centroid1.equals(centroid2));

        assertEquals(-0.514, centroid1.get(0), 0.5);
        assertEquals(0.857, centroid1.get(1), 0.5);
        assertEquals(1, centroid2.get(0), 0.5);
        assertEquals(0, centroid2.get(1), 0.5);
        assertTrue(cluster1.getMembers().contains(v1));
        assertTrue(cluster1.getMembers().contains(v2));
        assertTrue(cluster1.getMembers().contains(v3));
        assertTrue(cluster2.getMembers().contains(v4));
        assertTrue(cluster2.getMembers().contains(v5));

        NamedValue<? extends Number> value = kmeans.getPerformance();
        assertNotNull(value);
        System.out.println("Value: " + value.getName() + " = "
            + value.getValue());

        assertThrows(IllegalArgumentException.class,
            () -> kmeans.setNumRequestedClusters(-1));
    }

    /**
     * Tests that clustering again with the same seed gives exactly the same
     * centroids, and the same members in the same order.
     */
    public void testRepeatable()
    {
        final ArrayList<Vector> elements = new ArrayList<>();
        for (int i = 0; i < 1000; i++)
        {
            elements.add(new Vector2(
                this.random.nextGaussian() + 3.0 * (i % 3),
                this.random.nextGaussian()));
        }

        final ArrayList<MiniBatchCentroidCluster> expected =
            this.learnWithSameSeed(elements);
        assertEquals(3, expected.size());

        // Repeat this since threads may finish in the same order by chance.
        for (int run = 0; run < 5; run++)
        {
            final ArrayList<MiniBatchCentroidCluster> actual =
                this.learnWithSameSeed(elements);
            assertEquals(expected.size(), actual.size());
            for (int i = 0; i < expected.size(); i++)
            {
                assertEquals(expected.get(i).getCentroid(),
                    actual.get(i).getCentroid());
                assertEquals(expected.get(i).getMembers(),
                    actual.get(i).getMembers());
            }
        }
    }

    /**
     * Clusters the given elements with a new clusterer that always uses the
     * same seed.
     *
     * @param elements The elements to cluster.
     * @return The clusters.
     */
    private ArrayList<MiniBatchCentroidCluster> learnWithSameSeed(
        final Collection<Vector> elements)
    {
        final MiniBatchKMeansClusterer<Vector> instance =
            new MiniBatchKMeansClusterer.Builder<Vector>(3)
                .withMaxIterations(10)
                .withMinibatchSize(500)
                .withRandom(new Random(1))
                .build();
        return new ArrayList<>(instance.learn(elements));
    }

    /**
     * Tests that the builder's default initializer uses the random number
     * generator and cluster creator given to the builder.
     */
    public void testBuilderDefaultInitializer()
    {
        final VectorMeanMiniBatchCentroidClusterCreator otherCreator =
            new VectorMeanMiniBatchCentroidClusterCreator();
        final MiniBatchKMeansClusterer.Builder<Vector> builder =
            new MiniBatchKMeansClusterer.Builder<Vector>(2)
                .withRandom(this.random)
                .withCreator(otherCreator);
        final MiniBatchKMeansClusterer<Vector> instance = builder.build();
        assertSame(this.random, instance.getRandom());
        assertSame(otherCreator, instance.getCreator());
        final GreedyClusterInitializer<?, ?> greedy =
            (GreedyClusterInitializer<?, ?>) instance.getInitializer();
        assertSame(this.random, greedy.getRandom());
        assertSame(otherCreator, greedy.getCreator());

        assertSame(this.initializer, builder.withInitializer(this.initializer)
            .build().getInitializer());
    }

    /**
     * Tests constructor of class MiniBatchCentroidCluster with no points.
     */
    public void testMiniBatchCentroidClusterEmpty()
    {
        assertThrows(IllegalArgumentException.class, () ->
            new MiniBatchCentroidCluster(Collections.<Vector>emptyList()));
    }

    /**
     * Test of clone method, of class MiniBatchKMeansClusterer.
     */
    public void testClone()
    {
        final MiniBatchKMeansClusterer<Vector> instance =
            new MiniBatchKMeansClusterer<>(2);
        instance.setRandom(new Random(1));
        CloneChecker.check(instance);
    }

    /**
     * Tests that the builder passes on each of its settings.
     */
    public void testBuilder()
    {
        final MiniBatchKMeansClusterer<Vector> defaults =
            new MiniBatchKMeansClusterer.Builder<Vector>(3).build();
        assertEquals(3, defaults.getNumRequestedClusters());
        assertEquals(MiniBatchKMeansClusterer.DEFAULT_MAX_ITERATIONS,
            defaults.getMaxIterations());
        assertEquals(0, defaults.getMinibatchSize());
        assertSame(this.creator, defaults.getCreator());
        assertTrue(
            defaults.getInitializer() instanceof GreedyClusterInitializer);

        final VectorMeanMiniBatchCentroidClusterCreator otherCreator =
            new VectorMeanMiniBatchCentroidClusterCreator();
        final MiniBatchKMeansClusterer<Vector> instance =
            new MiniBatchKMeansClusterer.Builder<Vector>(
                3, CosineDistanceMetric.INSTANCE)
                .withNumClusters(2)
                .withMaxIterations(50)
                .withMinibatchSize(4)
                .withInitializer(this.initializer)
                .withCreator(otherCreator)
                .withRandom(this.random)
                .build();
        assertEquals(2, instance.getNumRequestedClusters());
        assertEquals(50, instance.getMaxIterations());
        assertEquals(4, instance.getMinibatchSize());
        assertSame(this.initializer, instance.getInitializer());
        assertSame(otherCreator, instance.getCreator());
        assertSame(this.random, instance.getRandom());
        assertSame(CosineDistanceMetric.INSTANCE,
            ((CentroidClusterDivergenceFunction)
                instance.getDivergenceFunction()).getDivergenceFunction());
    }

    /**
     * Test of setStoppingCriterion method, of class MiniBatchKMeansClusterer.
     */
    public void testSetStoppingCriterion()
    {
        final MiniBatchKMeansClusterer<Vector> instance =
            this.createClusterer();
        assertEquals(0.01, instance.getStoppingCriterion());
        instance.setStoppingCriterion(0.5);
        assertEquals(0.5, instance.getStoppingCriterion());
    }

}
