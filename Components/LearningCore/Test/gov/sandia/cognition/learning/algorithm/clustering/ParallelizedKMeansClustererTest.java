/*
 * File:                ParallelizedKMeansClustererTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Oct 7, 2008, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. 
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */
package gov.sandia.cognition.learning.algorithm.clustering;

import gov.sandia.cognition.learning.algorithm.clustering.cluster.CentroidCluster;
import gov.sandia.cognition.learning.algorithm.clustering.cluster.VectorMeanCentroidClusterCreator;
import gov.sandia.cognition.learning.algorithm.clustering.divergence.CentroidClusterDivergenceFunction;
import gov.sandia.cognition.learning.algorithm.clustering.initializer.FixedClusterInitializer;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * JUnit tests for class ParallelizedKMeansClustererTest
 * @author Kevin R. Dixon
 */
public class ParallelizedKMeansClustererTest
    extends KMeansClustererTest
{

    /**
     * Entry point for JUnit tests for class ParallelizedKMeansClustererTest
     * @param testName name of this test
     */
    public ParallelizedKMeansClustererTest(
        String testName)
    {
        super(testName);
    }

    @Override
    public ParallelizedKMeansClusterer<Vector, CentroidCluster<Vector>> createClusterer()
    {
        return new ParallelizedKMeansClusterer<Vector, CentroidCluster<Vector>>(
            0, 100, null, this.initializer, this.clusterMetric, this.creator);        
    }

    public void testConstructors()
    {
        System.out.println( "Constructors" );

        ParallelizedKMeansClusterer<?,?> instance = new ParallelizedKMeansClusterer<Vector, CentroidCluster<Vector>>();
        assertEquals( ParallelizedKMeansClusterer.DEFAULT_NUM_REQUESTED_CLUSTERS, instance.getNumRequestedClusters() );
        assertEquals( ParallelizedKMeansClusterer.DEFAULT_MAX_ITERATIONS, instance.getMaxIterations() );
    }

    /**
     * Test of clone method, of class ParallelizedKMeansClusterer.
     */
    public void testClone()
    {
        System.out.println( "clone" );
        ParallelizedKMeansClusterer<?,?> instance = this.createClusterer();
        ParallelizedKMeansClusterer<?,?> clone = instance.clone();
        
        assertNotNull( clone );
        assertNotSame( instance, clone );
        
        assertSame( instance.getClusters(), clone.getClusters() );
        assertEquals( instance.getNumClusters(), clone.getNumClusters() );
        for( int i = 0; i < clone.getNumClusters(); i++ )
        {
            assertSame( instance.getCluster( i ), clone.getCluster( i ) );
        }
        
    }

    /**
     * Test of getThreadPool method, of class ParallelizedKMeansClusterer.
     */
    @SuppressWarnings("unchecked")
    public void testGetThreadPool()
    {
        System.out.println( "getThreadPool" );
        ParallelizedKMeansClusterer<Vector, CentroidCluster<Vector>> instance = this.createClusterer();
        assertNotNull( instance.getThreadPool() );
        
        instance.setData( new LinkedList<Vector>() );
        instance.initializeAlgorithm();
        
        assertNotNull( instance.getThreadPool() );
    }

    /**
     * Test of setThreadPool method, of class ParallelizedKMeansClusterer.
     */
    @SuppressWarnings("unchecked")
    public void testSetThreadPool()
    {
        System.out.println( "setThreadPool" );
        ParallelizedKMeansClusterer<Vector, CentroidCluster<Vector>> instance = this.createClusterer();
        assertNotNull( instance.getThreadPool() );
        
        instance.setData( new LinkedList<Vector>() );
        instance.initializeAlgorithm();
        
        ThreadPoolExecutor pool = instance.getThreadPool();
        assertNotNull( pool );
        
        instance.setThreadPool( null );
        assertNotNull( instance.getThreadPool() );
        instance.setThreadPool( pool );
        assertSame( pool, instance.getThreadPool() );
        
    }

    /**
     * Tests that the clusters are the same as from KMeansClusterer when some
     * of them are empty.
     */
    public void testLearnMatchesKMeansWithEmptyClusters()
    {
        final ParallelizedKMeansClusterer<Vector, CentroidCluster<Vector>> instance =
            this.createClusterer();
        for (int trial = 0; trial < 20; trial++)
        {
            final ArrayList<Vector> data = this.createUniformData(200);

            // Points go to the first of two equal clusters, so the second one
            // is empty from the first iteration on.
            final FixedClusterInitializer<CentroidCluster<Vector>, Vector> start = (
                final int numClusters,
                final Collection<? extends Vector> elements) ->
            {
                final ArrayList<CentroidCluster<Vector>> result =
                    new ArrayList<>();
                for (int i = 0; i < numClusters; i++)
                {
                    result.add(new CentroidCluster<>(data.get(i / 2)));
                }
                return result;
            };

            final KMeansClusterer<Vector, CentroidCluster<Vector>> expected =
                new KMeansClusterer<>(8, 1000, start, this.clusterMetric,
                    this.creator);
            instance.setNumRequestedClusters(8);
            instance.setMaxIterations(1000);
            instance.setInitializer(start);
            expected.learn(data);
            instance.learn(data);

            assertTrue(expected.getIteration() > 2);
            assertEquals(expected.getIteration(), instance.getIteration());
            assertTrue(Arrays.equals(
                expected.getAssignments(), instance.getAssignments()));
            assertNull(instance.getCluster(1));
            for (int i = 0; i < 8; i++)
            {
                final CentroidCluster<Vector> cluster = expected.getCluster(i);
                if (cluster == null)
                {
                    assertNull(instance.getCluster(i));
                }
                else
                {
                    assertEquals(cluster.getCentroid(),
                        instance.getCluster(i).getCentroid());
                }
            }
        }
    }

    /**
     * Tests that an exception from the divergence function reaches the caller.
     */
    public void testLearnDivergenceFailure()
    {
        final IllegalStateException failure = new IllegalStateException();
        final ParallelizedKMeansClusterer<Vector, CentroidCluster<Vector>> instance =
            this.createClusterer();
        instance.setDivergenceFunction(
            new CentroidClusterDivergenceFunction<Vector>(this.metric)
        {
            @Override
            public double evaluate(
                final CentroidCluster<Vector> cluster,
                final Vector other)
            {
                throw failure;
            }
        });
        this.assertLearnFails(instance, failure);
    }

    /**
     * Tests that an exception from the cluster creator reaches the caller.
     */
    public void testLearnCreatorFailure()
    {
        final IllegalStateException failure = new IllegalStateException();
        final ParallelizedKMeansClusterer<Vector, CentroidCluster<Vector>> instance =
            this.createClusterer();
        instance.setCreator(new VectorMeanCentroidClusterCreator()
        {
            @Override
            public CentroidCluster<Vector> createCluster(
                final Collection<? extends Vector> members)
            {
                throw failure;
            }
        });
        this.assertLearnFails(instance, failure);
    }

    /**
     * Asserts that learning throws an exception that is caused by the given
     * one.
     *
     * @param   instance
     *      The clusterer.
     * @param   failure
     *      The expected cause.
     */
    private void assertLearnFails(
        final ParallelizedKMeansClusterer<Vector, CentroidCluster<Vector>> instance,
        final Exception failure)
    {
        instance.setNumRequestedClusters(2);
        Throwable cause = null;
        try
        {
            instance.learn(this.createUniformData(20));
        }
        catch (RuntimeException e)
        {
            cause = e;
            while (cause.getCause() != null)
            {
                cause = cause.getCause();
            }
        }
        finally
        {
            assertSame(failure, cause);
        }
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

}
