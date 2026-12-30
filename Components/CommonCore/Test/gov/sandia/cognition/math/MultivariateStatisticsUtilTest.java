/*
 * File:                MultivariateStatisticsUtilTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright June 16, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 * See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.math;

import gov.sandia.cognition.collection.CollectionUtil;
import gov.sandia.cognition.math.matrix.DimensionalityMismatchException;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.testutil.AssertUtil;
import gov.sandia.cognition.util.DefaultWeightedValue;
import gov.sandia.cognition.util.Pair;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Random;
import junit.framework.TestCase;
import static org.junit.Assert.assertThrows;

/**
 * Unit tests for class MultivariateStatisticsUtil.
 *
 * @author  Justin Basilico
 * @since   3.0
 */
public class MultivariateStatisticsUtilTest
    extends TestCase
{

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Tolerance
     */
    final static double EPS = 1e-5;

    
    /**
     * Creates a new test.
     *
     * @param   testName The test name.
     */
    public MultivariateStatisticsUtilTest(
        String testName)
    {
        super(testName);
    }


    /**
     * Test of constructors of class MultivariateStatisticsUtil.
     */
    public void testConstructors()
    {
        System.out.println( "Constructors" );

        MultivariateStatisticsUtil su = new MultivariateStatisticsUtil();
        assertNotNull( su );
    }


    /**
     * Test of computeMean method, of class gov.sandia.cognition.learning.util.statistics.UnivariateStatisticsUtil.
     */
    public void testComputeMeanVector()
    {

        System.out.println( "Vector.computeMean" );
        LinkedList<Vector> data = null;
        try
        {
            MultivariateStatisticsUtil.computeMean( data );
            fail( "Should have thrown null-pointer exception" );
        }
        catch (Exception e)
        {
            System.out.println( "Good: " + e );
        }

        data = new LinkedList<Vector>();
        Vector m1 = MultivariateStatisticsUtil.computeMean( data );
        assertNull( m1 );

        int num = 10;
        int M = 3;
        double r = 1;
        Vector v1 = VectorFactory.getDefault().createUniformRandom( M, -r, r, random );
        data.add( v1 );
        assertEquals( v1, MultivariateStatisticsUtil.computeMean( data ) );
        for (int i = 0; i < num; i++)
        {
            data.add( VectorFactory.getDefault().createUniformRandom( M, -r, r, random ) );
        }

        RingAccumulator<Vector> expected = new RingAccumulator<Vector>( data );
        if (expected.getMean().equals( MultivariateStatisticsUtil.computeMean( data ), 1e-5 ) == false)
        {
            assertEquals( expected.getMean(), MultivariateStatisticsUtil.computeMean( data ) );
        }

    }

    /**
     * Test of computeMeanAndPopulationVariance and
     * computeMeanAndSampleVariance methods, of class
     * MultivariateStatisticsUtil.
     */
    public void testComputeMeanAndPopulationAndSampleVariance()
    {
        final ArrayList<Vector> data = new ArrayList<>();
        assertNull(MultivariateStatisticsUtil
            .computeMeanAndPopulationVariance(data));
        assertNull(MultivariateStatisticsUtil
            .computeMeanAndSampleVariance(data));

        // One example has no variance.
        final VectorFactory<?> factory = VectorFactory.getDefault();
        final Vector first = factory.copyValues(1.0, 0.1, -3.0);
        data.add(first);
        Pair<Vector, Vector> population = MultivariateStatisticsUtil
            .computeMeanAndPopulationVariance(data);
        Pair<Vector, Vector> sample = MultivariateStatisticsUtil
            .computeMeanAndSampleVariance(data);
        assertEquals(first, population.getFirst());
        assertEquals(first, sample.getFirst());
        assertEquals(factory.createVector(3), population.getSecond());
        assertEquals(factory.createVector(3), sample.getSecond());

        // The means divide by 3, the population variances by 3 and the sample
        // variances by 2.
        data.add(factory.copyValues(2.0, 0.1, 0.0));
        data.add(factory.copyValues(6.0, 0.1, 3.0));
        population = MultivariateStatisticsUtil
            .computeMeanAndPopulationVariance(data);
        sample = MultivariateStatisticsUtil.computeMeanAndSampleVariance(data);
        final Vector mean = factory.copyValues(3.0, 0.1, 0.0);
        assertTrue(mean.equals(population.getFirst(), 1e-12));
        assertTrue(mean.equals(sample.getFirst(), 1e-12));
        assertTrue(factory.copyValues(14.0 / 3.0, 0.0, 6.0).equals(
            population.getSecond(), 1e-12));
        assertTrue(factory.copyValues(7.0, 0.0, 9.0).equals(
            sample.getSecond(), 1e-12));

        // The second element is constant, so it has no round-off.
        assertEquals(0.0, population.getSecond().get(1));
        assertEquals(0.0, sample.getSecond().get(1));

        // The input isn't modified.
        assertEquals(factory.copyValues(1.0, 0.1, -3.0), first);

        // Vectors of different sizes are refused.
        data.add(factory.copyValues(1.0, 2.0));
        assertThrows(DimensionalityMismatchException.class,
            () -> MultivariateStatisticsUtil
                .computeMeanAndPopulationVariance(data));
        assertThrows(DimensionalityMismatchException.class,
            () -> MultivariateStatisticsUtil
                .computeMeanAndSampleVariance(data));
    }

    /**
     * Tests the means and variances against computing each element
     * separately, for dense and sparse vectors and for values far from zero.
     */
    public void testComputeMeanAndPopulationAndSampleVarianceRandom()
    {
        final int count = 100;
        final int dimensionality = 5;
        for (final double offset : new double[] {0.0, 1e8})
        {
            final ArrayList<Vector> dense = new ArrayList<>();
            final ArrayList<Vector> sparse = new ArrayList<>();
            for (int i = 0; i < count; i++)
            {
                final Vector vector = VectorFactory.getDenseDefault()
                    .createVector(dimensionality);
                for (int j = 0; j < dimensionality; j++)
                {
                    if (this.random.nextBoolean())
                    {
                        vector.set(j, offset + this.random.nextGaussian());
                    }
                }
                dense.add(vector);
                sparse.add(VectorFactory.getSparseDefault().copyVector(vector));
            }

            final Pair<Vector, Vector> population = MultivariateStatisticsUtil
                .computeMeanAndPopulationVariance(dense);
            final Pair<Vector, Vector> sample = MultivariateStatisticsUtil
                .computeMeanAndSampleVariance(dense);
            final Pair<Vector, Vector> sparseSample =
                MultivariateStatisticsUtil.computeMeanAndSampleVariance(sparse);
            assertEquals(sample.getFirst(), population.getFirst());
            assertEquals(sample.getFirst(), sparseSample.getFirst());
            assertEquals(sample.getSecond(), sparseSample.getSecond());
            for (int j = 0; j < dimensionality; j++)
            {
                final ArrayList<Double> values = new ArrayList<>();
                for (final Vector vector : dense)
                {
                    values.add(vector.get(j));
                }
                final Pair<Double, Double> expected =
                    UnivariateStatisticsUtil.computeMeanAndVariance(values);
                final double mean = expected.getFirst();
                final double variance = expected.getSecond();
                assertEquals(mean, sample.getFirst().get(j),
                    1e-12 * (1.0 + offset));
                assertEquals(variance, sample.getSecond().get(j),
                    1e-12 * variance);
                assertEquals(variance * (count - 1) / count,
                    population.getSecond().get(j), 1e-12 * variance);
            }
        }
    }

    /**
     * Test of computeVariance method, of class gov.sandia.cognition.learning.util.statistics.UnivariateStatisticsUtil.
     */
    public void testComputeVarianceVector()
    {
        System.out.println( "Vector.computeVariance" );

        int num = random.nextInt(100) + 10;
        int M = 3;
        double r = 1;
        LinkedList<Vector> data = new LinkedList<Vector>();
        assertNull( MultivariateStatisticsUtil.computeVariance(data) );
        data.add( VectorFactory.getDefault().createUniformRandom( M, -r, r, random ) );
        Matrix C0 = MultivariateStatisticsUtil.computeVariance(data);
        for( int i = 0; i < C0.getNumRows(); i++ )
        {
            for( int j = 0; j < C0.getNumColumns(); j++ )
            {
                assertEquals( 0.0, C0.getElement(i,j) );
            }
        }

        for (int i = 0; i < num; i++)
        {
            data.add( VectorFactory.getDefault().createUniformRandom( M, -r, r, random ) );
        }

        Matrix estimated = MultivariateStatisticsUtil.computeVariance( data );
        assertNotNull( estimated );

    }

    public void testComputeMeanAndCovariance()
    {
        System.out.println( "computeMeanAndCovariance" );

        final int N = 10;
        final int dim = 3;
        ArrayList<Vector> data = new ArrayList<Vector>( N );
        for( int n = 0; n < N; n++ )
        {
            data.add( VectorFactory.getDefault().createUniformRandom(
                dim, -1.0, 1.0, random ) );
        }

        Vector mean = MultivariateStatisticsUtil.computeMean(data);
        Matrix C = MultivariateStatisticsUtil.computeVariance(data);

        Pair<Vector,Matrix> result =
            MultivariateStatisticsUtil.computeMeanAndCovariance(data);
        assertEquals( mean, result.getFirst() );
        assertTrue( C.equals( result.getSecond(), EPS ) );

        while( data.size() > 1 )
        {
            data.remove(0);
        }

        result = MultivariateStatisticsUtil.computeMeanAndCovariance(data);
        assertEquals( CollectionUtil.getFirst(data), result.getFirst() );
        C = result.getSecond();
        for( int i = 0; i < C.getNumRows(); i++ )
        {
            for( int j = 0; j < C.getNumColumns(); j++ )
            {
                assertEquals( 0.0, C.getElement(i, j) );
            }
        }

        data.remove(0);
        assertNull( MultivariateStatisticsUtil.computeMeanAndCovariance(data) );

    }

    public void testWeightedComputeMeanAndCovariance()
    {
        System.out.println( "computeWeightedMeanAndCovariance" );

        final int N = 10;
        final int dim = 3;
        ArrayList<DefaultWeightedValue<? extends Vector>> data =
            new ArrayList<DefaultWeightedValue<? extends Vector>>( N );
        RingAccumulator<Vector> sum = new RingAccumulator<Vector>();
        double weightSum = 0.0;
        for( int n = 0; n < N; n++ )
        {
            double weight = random.nextDouble();
            Vector x = VectorFactory.getDefault().createUniformRandom(
                dim, -1.0, 1.0, random);
            sum.accumulate( x.scale( weight ) );
            weightSum += weight;
            data.add( new DefaultWeightedValue<Vector>( x, weight ) );
        }

        Vector mean = sum.scaleSum( 1.0/weightSum );
        RingAccumulator<Matrix> Csum = new RingAccumulator<Matrix>();
        for( int n = 0; n < N; n++ )
        {
            double weight = data.get(n).getWeight();
            Vector x = data.get(n).getValue();
            Vector delta = x.minus( mean );
            Csum.accumulate( delta.scale(weight).outerProduct(delta) );
        }
        Matrix C = Csum.scaleSum(1.0/weightSum);

        Pair<Vector,Matrix> result =
            MultivariateStatisticsUtil.computeWeightedMeanAndCovariance(data);
        assertEquals( mean, result.getFirst() );
        System.out.println( "C = \n" + C );
        System.out.println( "Chat = \n" + result.getSecond() );
        assertTrue( C.equals( result.getSecond(), EPS ));

        while( data.size() > 1 )
        {
            data.remove(0);
        }

        result = MultivariateStatisticsUtil.computeWeightedMeanAndCovariance(data);
        if( !CollectionUtil.getFirst(data).getValue().equals( result.getFirst(), EPS ) )
        {
            assertEquals( CollectionUtil.getFirst(data).getValue(), result.getFirst() );
        }
        C = result.getSecond();
        for( int i = 0; i < C.getNumRows(); i++ )
        {
            for( int j = 0; j < C.getNumColumns(); j++ )
            {
                assertEquals( 0.0, C.getElement(i, j) );
            }
        }

        data.remove(0);
        assertNull( MultivariateStatisticsUtil.computeWeightedMeanAndCovariance(data) );

    }

    /**
     * Tests computeMeanAndPopulationCovariance and
     * computeMeanAndSampleCovariance.
     */
    public void testComputeMeanAndPopulationAndSampleCovariance()
    {
        final ArrayList<Vector> data = new ArrayList<>();
        assertNull(MultivariateStatisticsUtil
            .computeMeanAndPopulationCovariance(data));
        assertNull(MultivariateStatisticsUtil
            .computeMeanAndSampleCovariance(data));

        // A single vector has no covariance.
        final Vector first = VectorFactory.getDefault().copyValues(1.0, 0.0);
        final Matrix zeros = MatrixFactory.getDefault().createMatrix(2, 2);
        data.add(first);
        Pair<Vector, Matrix> population = MultivariateStatisticsUtil
            .computeMeanAndPopulationCovariance(data);
        Pair<Vector, Matrix> sample = MultivariateStatisticsUtil
            .computeMeanAndSampleCovariance(data);
        assertEquals(first, population.getFirst());
        assertEquals(zeros, population.getSecond());
        assertEquals(first, sample.getFirst());
        assertEquals(zeros, sample.getSecond());

        data.add(VectorFactory.getDefault().copyValues(3.0, 4.0));
        population = MultivariateStatisticsUtil
            .computeMeanAndPopulationCovariance(data);
        sample = MultivariateStatisticsUtil
            .computeMeanAndSampleCovariance(data);
        final Vector mean = VectorFactory.getDefault().copyValues(2.0, 2.0);
        final Matrix expected = MatrixFactory.getDefault().copyArray(
            new double[][] {{1.0, 2.0}, {2.0, 4.0}});
        AssertUtil.assertEquals(mean, population.getFirst(), 1e-14);
        AssertUtil.assertEquals(expected, population.getSecond(), 1e-14);
        AssertUtil.assertEquals(mean, sample.getFirst(), 1e-14);
        AssertUtil.assertEquals(expected.scale(2.0), sample.getSecond(), 1e-14);

        // Each of them only reads the data once.
        assertEquals(population.getSecond(), MultivariateStatisticsUtil
            .computeMeanAndPopulationCovariance(readOnce(data)).getSecond());
        assertEquals(sample.getSecond(), MultivariateStatisticsUtil
            .computeMeanAndSampleCovariance(readOnce(data)).getSecond());
        assertEquals(
            VectorFactory.getDefault().copyValues(1.0, 4.0),
            MultivariateStatisticsUtil.computeMeanAndPopulationVariance(
                readOnce(data)).getSecond());
        assertEquals(
            VectorFactory.getDefault().copyValues(2.0, 8.0),
            MultivariateStatisticsUtil.computeMeanAndSampleVariance(
                readOnce(data)).getSecond());
    }

    /**
     * Creates an iterable that can only be read once.
     *
     * @param   <T>
     *      The type of value.
     * @param   data
     *      The data to read.
     * @return
     *      The iterable.
     */
    private static <T> Iterable<T> readOnce(
        final Iterable<T> data)
    {
        final Iterator<T> iterator = data.iterator();
        return () -> iterator;
    }

}
