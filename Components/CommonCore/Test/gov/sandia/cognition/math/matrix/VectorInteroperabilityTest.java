/*
 * File:            VectorInteroperabilityTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 * 
 * Copyright 2015 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix;

import gov.sandia.cognition.collection.CollectionUtil;
import gov.sandia.cognition.math.matrix.mtj.DenseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.SparseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.custom.CustomDenseVectorFactory;
import gov.sandia.cognition.math.matrix.custom.CustomSparseVectorFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import junit.framework.TestCase;
import static junit.framework.TestCase.assertFalse;
import static junit.framework.TestCase.assertTrue;
import static junit.framework.TestCase.fail;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for the interoperability of different {@link Vector} 
 * implementations.
 * 
 * @author  Justin Basilico
 * @since   3.4.3
 */
public class VectorInteroperabilityTest
{
    protected List<List<List<Vector>>> groups;
    protected Random random = new Random(22223);
    protected double epsilon = 1e-10;
    
    public VectorInteroperabilityTest()
    {
        super();
    }
    
    public static List<VectorFactory<?>> getFactories()
    {
        List<VectorFactory<?>> factories = new LinkedList<>();
        factories.add(new DenseVectorFactoryMTJ());
        factories.add(new SparseVectorFactoryMTJ());
        factories.add(new CustomDenseVectorFactory());
        factories.add(new CustomSparseVectorFactory());
        // Add new factories above here.
        
        return factories;
    }
    
    @Before
    public void setUp()
    {
        this.groups = new LinkedList<>();
        List<VectorFactory<?>> factories = getFactories();
        
        for (int i = 0; i < 10; i++)
        {
            // General-purpose ones.
            int d = 1 + random.nextInt(10);
            for (VectorFactory<?> f : factories)
            {
                Vector a = f.createUniformRandom(d, -10, 10, random);
                Vector b = f.createUniformRandom(d, -10, 10, random);
                List<Vector> as = new ArrayList<>();
                as.add(a);
                List<Vector> bs = new ArrayList<>();
                bs.add(b);
                
                for (VectorFactory<?> g : factories)
                {
                    as.add(g.copyVector(a));
                    bs.add(g.copyVector(b));
                }
                
                groups.add(CollectionUtil.createArrayList(as, bs));
            }
        }
    }
    
    @Test
    public void testEquals()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            boolean expected = as.get(0).equals(bs.get(0));
            
            for (Vector a1 : as)
            {
                for (Vector a2 : as)
                {
                    assertTrue("" + a1.getClass() + " -> " + a2.getClass(),
                        a1.clone().equals(a2.clone()));
                }
            }
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    TestCase.assertEquals(expected, a.clone().equals(b.clone()));
                }
            }
            
            for (Vector b1 : bs)
            {
                for (Vector b2 : bs)
                {
                    assertTrue(b1.clone().equals(b2.clone()));
                }
            }
        }
    }
    
    @Test
    public void testEqualsWithEffectiveZero()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            boolean expected = as.get(0).equals(bs.get(0), epsilon);
            
            for (Vector a1 : as)
            {
                for (Vector a2 : as)
                {
                    assertTrue(a1.clone().equals(a2.clone(), epsilon));
                }
            }
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    TestCase.assertEquals(expected, a.clone().equals(b.clone(), epsilon));
                }
            }
            
            for (Vector b1 : bs)
            {
                for (Vector b2 : bs)
                {
                    assertTrue(b1.clone().equals(b2.clone(), epsilon));
                }
            }
        }
    }
    
    @Test
    public void testPlus()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            Vector expected = as.get(0).plus(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone().plus(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testPlusEquals()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            Vector expected = as.get(0).clone();
            expected.plusEquals(bs.get(0).clone());
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone();
                    actual.plusEquals(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testMinus()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            Vector expected = as.get(0).minus(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone().minus(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testMinusEquals()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            Vector expected = as.get(0).clone();
            expected.minusEquals(bs.get(0).clone());
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone();
                    actual.minusEquals(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testDotTimes()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            Vector expected = as.get(0).dotTimes(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone().dotTimes(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testDotTimesEquals()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            Vector expected = as.get(0).clone();
            expected.dotTimesEquals(bs.get(0).clone());
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone();
                    actual.dotTimesEquals(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    
    @Test
    public void testDotDivide()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            Vector expected = as.get(0).dotDivide(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone().dotDivide(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testDotDivideEquals()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            Vector expected = as.get(0).clone();
            expected.dotDivideEquals(bs.get(0).clone());
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone();
                    actual.dotDivideEquals(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    /**
     * Tests the cloneDense and cloneSparse methods.
     */
    @Test
    public void testCloneDenseAndCloneSparse()
    {
        final double[][] examples =
        {
            {},
            {0.0, 0.0, 0.0},
            {1.0, 2.0, 3.0},
            {0.0, -1.0, 0.0, Double.NaN, Double.POSITIVE_INFINITY, 4.0}
        };
        for (final VectorFactory<?> factory : getFactories())
        {
            for (final double[] values : examples)
            {
                this.checkCloneDenseAndCloneSparse(factory.copyArray(values));
            }

            // Multiply some of the elements by zero, which custom sparse
            // vectors then store as zeros.
            final Vector vector = factory.copyValues(1.0, 2.0, 3.0, 4.0);
            vector.dotTimesEquals(
                CustomDenseVectorFactory.INSTANCE.copyValues(
                    0.0, 1.0, 0.0, 1.0));
            this.checkCloneDenseAndCloneSparse(vector);

            final Vector allZeros = factory.copyValues(1.0, 2.0);
            allZeros.dotTimesEquals(
                CustomDenseVectorFactory.INSTANCE.createVector(2));
            this.checkCloneDenseAndCloneSparse(allZeros);
        }
    }

    /**
     * Checks the results of cloneDense and cloneSparse on a vector.
     *
     * @param   vector
     *      The vector to clone.
     */
    protected void checkCloneDenseAndCloneSparse(
        final Vector vector)
    {
        final Vector original = vector.clone();
        final int entryCount = vector.getEntryCount();
        final Vector dense = vector.cloneDense();
        final Vector sparse = vector.cloneSparse();
        TestCase.assertFalse(dense.isSparse());
        assertTrue(sparse.isSparse());
        TestCase.assertEquals(vector.countNonZeros(), sparse.getEntryCount());
        for (final Vector clone : Arrays.asList(dense, sparse))
        {
            assertTrue(vector.equals(clone, 0.0));

            // The result comes from the same package.
            TestCase.assertEquals(vector.getClass().getPackage(),
                clone.getClass().getPackage());

            // It is a copy, so changing it doesn't change the original.
            TestCase.assertNotSame(vector, clone);
            for (int i = 0; i < clone.getDimensionality(); i++)
            {
                clone.set(i, 10.0 + i);
                TestCase.assertEquals(10.0 + i, clone.get(i));
            }
            assertTrue(original.equals(vector, 0.0));
            TestCase.assertEquals(entryCount, vector.getEntryCount());
        }
    }

    /**
     * Tests that isZero looks at the size of each element, whatever its sign.
     */
    @Test
    public void testIsZero()
    {
        for (final VectorFactory<?> factory : getFactories())
        {
            final Vector vector = factory.createVector(3);
            assertTrue(vector.isZero());
            assertTrue(vector.isZero(0.0));

            for (final double value : new double[] {2.0, -2.0})
            {
                vector.set(1, value);
                assertFalse(vector.isZero());
                assertFalse(vector.isZero(1.9));
                assertTrue(vector.isZero(2.0));
            }

            vector.set(1, 0.0);
            assertTrue(vector.isZero());
        }
    }

    /**
     * Tests that a NaN isn't taken for a zero, and that the infinity norm
     * with one is NaN.
     */
    @Test
    public void testNaN()
    {
        for (final VectorFactory<?> factory : getFactories())
        {
            final Vector vector = factory.createVector(3);
            vector.set(1, Double.NaN);
            assertFalse(vector.isZero());
            assertFalse(vector.isZero(2.0));
            TestCase.assertEquals(Double.NaN, vector.normInfinity());
            vector.set(2, 5.0);
            TestCase.assertEquals(Double.NaN, vector.normInfinity());
        }
    }

    /**
     * Tests isAllFinite and hasNaN with a bad element in each position.
     */
    @Test
    public void testIsAllFiniteAndHasNaN()
    {
        for (final VectorFactory<?> factory : getFactories())
        {
            assertTrue(factory.createVector(0).isAllFinite());
            assertFalse(factory.createVector(0).hasNaN());
            assertTrue(factory.createVector(3).isAllFinite());
            assertFalse(factory.createVector(3).hasNaN());

            for (int i = 0; i < 3; i++)
            {
                final Vector vector = factory.copyValues(
                    Double.MAX_VALUE, 0.0, -Double.MAX_VALUE);
                assertTrue(vector.isAllFinite());
                assertFalse(vector.hasNaN());
                vector.set(i, Double.POSITIVE_INFINITY);
                assertFalse(vector.isAllFinite());
                assertFalse(vector.hasNaN());
                vector.set(i, Double.NEGATIVE_INFINITY);
                assertFalse(vector.isAllFinite());
                assertFalse(vector.hasNaN());
                vector.set(i, Double.NaN);
                assertFalse(vector.isAllFinite());
                assertTrue(vector.hasNaN());
            }

            // The infinities add up to NaN, but neither of them is one.
            final Vector infinities = factory.copyValues(
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY);
            assertFalse(infinities.isAllFinite());
            assertFalse(infinities.hasNaN());
        }
    }

    /**
     * Tests that the cosine with a zero vector is zero, even when the squared
     * norm of the other vector overflows.
     */
    @Test
    public void testCosineWithZero()
    {
        for (final VectorFactory<?> factory : getFactories())
        {
            final Vector zero = factory.createVector(2);
            TestCase.assertEquals(0.0, zero.cosine(zero));
            for (final double value : new double[] {-3.0, 1e200})
            {
                final Vector vector = factory.copyValues(value, 0.0);
                TestCase.assertEquals(0.0, zero.cosine(vector));
                TestCase.assertEquals(0.0, vector.cosine(zero));
            }
        }
    }

    /**
     * Tests that the minimum and maximum ignore NaN.
     */
    @Test
    public void testMinAndMaxIgnoreNaN()
    {
        for (final VectorFactory<?> factory : getFactories())
        {
            final Vector vector = factory.copyValues(
                Double.NaN, 3.0, -2.0, Double.NaN);
            TestCase.assertEquals(-2.0, vector.getMinValue());
            TestCase.assertEquals(3.0, vector.getMaxValue());

            final Vector onlyNaN = factory.copyValues(Double.NaN, Double.NaN);
            TestCase.assertEquals(
                Double.POSITIVE_INFINITY, onlyNaN.getMinValue());
            TestCase.assertEquals(
                Double.NEGATIVE_INFINITY, onlyNaN.getMaxValue());
        }
    }

    /**
     * Tests scaling by zero, which gives NaN for NaN and infinities, and
     * leaves nothing stored for other elements of an MTJ sparse vector.
     */
    @Test
    public void testScaleByZero()
    {
        for (final VectorFactory<?> factory : getFactories())
        {
            final Vector vector = factory.copyValues(Double.NaN, 2.0, 0.0,
                Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY);
            final Vector scaled = vector.scale(0.0);
            assertTrue(factory.copyValues(
                Double.NaN, 0.0, 0.0, Double.NaN, Double.NaN).equals(scaled));
            if (factory instanceof SparseVectorFactoryMTJ)
            {
                TestCase.assertEquals(3, scaled.getEntryCount());
            }

            final Vector finite = factory.copyValues(0.0, 2.0, -3.0);
            finite.scaleEquals(0.0);
            assertTrue(finite.isZero());
            if (factory instanceof SparseVectorFactoryMTJ)
            {
                TestCase.assertEquals(0, finite.getEntryCount());
            }

            // Elements can still be set afterwards.
            finite.set(2, 4.0);
            finite.set(0, 1.0);
            assertTrue(factory.copyValues(1.0, 0.0, 4.0).equals(finite));

            final Vector infinite =
                factory.copyValues(Double.POSITIVE_INFINITY, 1.0);
            final Vector expected = factory.copyValues(Double.NaN, 0.0);
            assertTrue(expected.equals(infinite.unitVector()));
            assertTrue(expected.equals(VectorUtil.divideBySum(infinite)));
        }
    }

    /**
     * Tests that setting elements that are not stored to zero, or adding zero
     * to them, does not store them in a sparse vector.
     */
    @Test
    public void testSetZeroNotStored()
    {
        for (final VectorFactory<?> factory : getFactories())
        {
            final Vector vector = factory.copyValues(0.0, 2.0, 0.0, 0.0);
            final int entryCount = vector.isSparse() ? 1 : 4;
            vector.set(0, 0.0);
            org.junit.Assert.assertEquals(
                entryCount, vector.getEntryCount());
            vector.increment(0, 0.0);
            org.junit.Assert.assertEquals(
                entryCount, vector.getEntryCount());

            vector.transformEquals((double value) -> 2.0 * value);
            org.junit.Assert.assertEquals(
                entryCount, vector.getEntryCount());
            vector.transformEquals((int index, double value) -> 2.0 * value);
            org.junit.Assert.assertEquals(
                entryCount, vector.getEntryCount());
            assertTrue(vector.equals(
                factory.copyValues(0.0, 8.0, 0.0, 0.0), 0.0));

            // A stored element can still be set to zero, and others added.
            vector.set(1, 0.0);
            vector.set(3, 5.0);
            assertTrue(vector.equals(
                factory.copyValues(0.0, 0.0, 0.0, 5.0), 0.0));
        }
    }

    /**
     * Tests dividing by zeros, NaN and infinities. The zeros of a sparse
     * vector stay zero when it is divided by a dense one.
     */
    @Test
    public void testDotDivideSpecialValues()
    {
        final double[] values = {0.0, 0.0, 6.0, -6.0, Double.NaN,
            Double.POSITIVE_INFINITY, 0.0, 0.0};
        final double[][] divisors =
        {
            {1.0, -2.0, 3.0, 4.0, 5.0, 6.0, Double.POSITIVE_INFINITY, 7.0},
            {1.0, 0.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0},
            {1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, Double.NaN},
            {1.0, 2.0, 0.0, Double.NaN, 0.0, 0.0, 3.0, 4.0},
            {0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0}
        };
        for (final double[] divisor : divisors)
        {
            for (final VectorFactory<?> factory : getFactories())
            {
                for (final VectorFactory<?> otherFactory : getFactories())
                {
                    final Vector vector = factory.copyArray(values);
                    final Vector other = otherFactory.copyArray(divisor);
                    final boolean zerosStayZero =
                        vector.isSparse() && !other.isSparse();
                    final Vector actual = vector.dotDivide(other);
                    int nonZeros = 0;
                    for (int i = 0; i < values.length; i++)
                    {
                        final double expected =
                            values[i] == 0.0 && zerosStayZero
                            ? 0.0 : values[i] / divisor[i];
                        org.junit.Assert.assertEquals(
                            expected, actual.get(i), 0.0);
                        if (expected != 0.0)
                        {
                            nonZeros++;
                        }
                    }

                    // The result stores no zeros if it is sparse.
                    if (actual.isSparse())
                    {
                        org.junit.Assert.assertEquals(
                            nonZeros, actual.getEntryCount());
                    }

                    // The arguments are not changed.
                    assertTrue(vector.equals(
                        factory.copyArray(values), 0.0));
                    assertTrue(other.equals(
                        otherFactory.copyArray(divisor), 0.0));
                }
            }
        }
    }

    @Test
    public void testScaledPlus()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            double scale = this.random.nextGaussian();
            
            Vector expected = as.get(0).scaledPlus(scale, bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone().scaledPlus(scale, b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testScaledPlusEquals()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            double scale = this.random.nextGaussian();
            
            Vector expected = as.get(0).clone();
            expected.scaledPlusEquals(scale, bs.get(0).clone());
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone();
                    actual.scaledPlusEquals(scale, b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testScaledMinus()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            double scale = this.random.nextGaussian();
            
            Vector expected = as.get(0).scaledMinus(scale, bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone().scaledMinus(scale, b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testScaledMinusEquals()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            double scale = this.random.nextGaussian();
            
            Vector expected = as.get(0).clone();
            expected.scaledMinusEquals(scale, bs.get(0).clone());
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone();
                    actual.scaledMinusEquals(scale, b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testDot()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            double expected = as.get(0).dot(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    double actual = a.clone().dot(b.clone());
                    TestCase.assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testDotProduct()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            double expected = as.get(0).dotProduct(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    double actual = a.clone().dotProduct(b.clone());
                    TestCase.assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testAngle()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            double expected = as.get(0).angle(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    double actual = a.clone().angle(b.clone());
                    TestCase.assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testCosine()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            double expected = as.get(0).cosine(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    double actual = a.clone().cosine(b.clone());
                    TestCase.assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testEuclideanDistance()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            double expected = as.get(0).euclideanDistance(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    double actual = a.clone().euclideanDistance(b.clone());
                    TestCase.assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testEuclideanDistanceSquared()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            double expected = as.get(0).euclideanDistanceSquared(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    double actual = a.clone().euclideanDistanceSquared(b.clone());
                    TestCase.assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testOuterProduct()
    {

        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            Matrix expected = as.get(0).outerProduct(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Matrix actual = a.clone().outerProduct(b.clone());
                    MatrixInteroperabilityTest.assertEquals(
                        expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testStack()
    {
        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            List<Vector> bs = group.get(1);
            
            Vector expected = as.get(0).stack(bs.get(0));
            
            for (Vector a : as)
            {
                for (Vector b : bs)
                {
                    Vector actual = a.clone().stack(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testTimesMatrix()
    {
        for (List<List<Vector>> group : groups)
        {
            List<Vector> as = group.get(0);
            
            final Vector a1 = as.get(0);
            
            for (MatrixFactory<?> f : MatrixInteroperabilityTest.getFactories())
            {
                int n = 1 + random.nextInt(10);
                Matrix m1 = f.createUniformRandom(a1.getDimensionality(), n, -10, 10, random);
                Vector expected = a1.times(m1);
                
                for (MatrixFactory<?> g : MatrixInteroperabilityTest.getFactories())
                {
                    Matrix m = g.copyMatrix(m1);
                    Vector actual = a1.clone().times(m);
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    public static void assertEquals(
        final Vector expected,
        final Vector actual,
        final double effectiveZero)
    {
        TestCase.assertEquals(0.0, expected.minus(actual).norm2(), effectiveZero);
    }
    
}
