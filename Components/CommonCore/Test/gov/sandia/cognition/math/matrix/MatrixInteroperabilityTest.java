/*
 * File:            MatrixInteroperabilityTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 * 
 * Copyright 2015 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix;

import gov.sandia.cognition.collection.ArrayUtil;
import gov.sandia.cognition.collection.CollectionUtil;
import static gov.sandia.cognition.math.matrix.MatrixInteroperabilityTest.assertEquals;
import gov.sandia.cognition.math.matrix.mtj.DenseMatrixFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.DiagonalMatrixFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.SparseMatrixFactoryMTJ;
import gov.sandia.cognition.math.matrix.custom.CustomDenseMatrixFactory;
import gov.sandia.cognition.math.matrix.custom.CustomDiagonalMatrixFactory;
import gov.sandia.cognition.math.matrix.custom.CustomSparseMatrixFactory;
import gov.sandia.cognition.math.matrix.custom.ParallelSparseMatrix;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import junit.framework.TestCase;
import static junit.framework.TestCase.assertTrue;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for the interoperability of different {@link Matrix} 
 * implementations.
 * 
 * @author  Justin Basilico
 * @since   3.4.3
 */
public class MatrixInteroperabilityTest
{
    protected List<List<List<Matrix>>> groups;
    protected List<MatrixFactory<?>> factories;
    protected Random random = new Random(22233);
    protected double epsilon = 1e-10;
    
    public MatrixInteroperabilityTest()
    {
        super();
    }
    
    
    public static List<MatrixFactory<?>> getFactories()
    {
        List<MatrixFactory<?>> factories = new LinkedList<>();
        factories.add(new DenseMatrixFactoryMTJ());
        factories.add(new SparseMatrixFactoryMTJ());
        factories.add(new CustomDenseMatrixFactory());
        factories.add(new CustomSparseMatrixFactory());
        return factories;
    }
    @Before
    public void setUp()
    {
        this.groups = new LinkedList<>();
        
        this.factories = getFactories();
        
        for (int i = 0; i < 10; i++)
        {
            // General-purpose ones.
            int m = 1 + random.nextInt(10);
            int n = 1 + random.nextInt(10);
            for (MatrixFactory<?> f : this.factories)
            {
                Matrix a = f.createUniformRandom(m, n, -10, 10, random);
                Matrix b = f.createUniformRandom(m, n, -10, 10, random);
                List<Matrix> as = new ArrayList<>();
                as.add(a);
                List<Matrix> bs = new ArrayList<>();
                bs.add(b);
                
                for (MatrixFactory<?> g : this.factories)
                {
                    as.add(g.copyMatrix(a));
                    bs.add(g.copyMatrix(b));
                }
                
                groups.add(CollectionUtil.createArrayList(as, bs));
            }
        }
    }
    
    /**
     * Tests the cloneDense and cloneSparse methods.
     */
    @Test
    public void testCloneDenseAndCloneSparse()
    {
        final double[][][] examples =
        {
            {{0.0, 0.0}, {0.0, 0.0}, {0.0, 0.0}},
            {{1.0, 2.0, 3.0}, {4.0, 5.0, 6.0}},
            {{0.0, Double.NaN, 0.0}, {0.0, 0.0, 0.0}, {-1.0, 0.0, 2.0}}
        };
        final double[][] mask =
            {{0.0, 1.0, 0.0}, {0.0, 0.0, 0.0}, {1.0, 1.0, 0.0}};
        final Matrix denseMask = new CustomDenseMatrixFactory().copyArray(mask);
        for (final MatrixFactory<?> factory : getFactories())
        {
            this.checkCloneDenseAndCloneSparse(factory.createMatrix(0, 0));
            for (final double[][] values : examples)
            {
                this.checkCloneDenseAndCloneSparse(factory.copyArray(values));
            }

            // Multiply some of the elements by zero, which sparse matrices
            // may then store as zeros.
            final Matrix matrix = factory.copyArray(new double[][]
                {{1.0, 2.0, 3.0}, {4.0, 5.0, 6.0}, {7.0, 8.0, 9.0}});
            matrix.dotTimesEquals(denseMask);
            this.checkCloneDenseAndCloneSparse(matrix);
        }

        // Diagonal matrices are sparse, but can only change on the diagonal.
        for (final MatrixFactory<?> factory : Arrays.asList(
            new DiagonalMatrixFactoryMTJ(), new CustomDiagonalMatrixFactory()))
        {
            final Matrix diagonal = factory.createMatrix(3, 3);
            diagonal.set(0, 0, 2.0);
            diagonal.set(2, 2, -1.0);
            this.checkCloneDenseAndCloneSparse(diagonal);
        }

        // A parallel matrix stays parallel, without its stored zeros.
        final Matrix parallel = new ParallelSparseMatrix(3, 3, 2);
        parallel.set(0, 0, 1.0);
        parallel.set(0, 1, 2.0);
        parallel.set(2, 2, 3.0);
        parallel.dotTimesEquals(denseMask);
        this.checkCloneDenseAndCloneSparse(parallel);
        assertTrue(parallel.cloneSparse() instanceof ParallelSparseMatrix);
    }

    /**
     * Tests adding and subtracting different types of diagonal matrices, which
     * can only change on the diagonal.
     */
    @Test
    public void testPlusAndMinusEqualsDiagonal()
    {
        final List<? extends MatrixFactory<?>> diagonalFactories =
            Arrays.asList(new DiagonalMatrixFactoryMTJ(),
                new CustomDiagonalMatrixFactory());
        for (final MatrixFactory<?> f : diagonalFactories)
        {
            for (final MatrixFactory<?> g : diagonalFactories)
            {
                final Matrix a = f.createIdentity(3, 3);
                final Matrix b = g.createMatrix(3, 3);
                b.setElement(0, 0, 2.0);
                b.setElement(2, 2, -4.0);

                a.plusEquals(b);
                assertEquals(new CustomDenseMatrixFactory().copyArray(
                    new double[][] {{3, 0, 0}, {0, 1, 0}, {0, 0, -3}}), a, 0.0);
                a.minusEquals(b);
                assertEquals(f.createIdentity(3, 3), a, 0.0);
                a.scaledPlusEquals(0.5, b);
                assertEquals(new CustomDenseMatrixFactory().copyArray(
                    new double[][] {{2, 0, 0}, {0, 1, 0}, {0, 0, -1}}), a, 0.0);
            }
        }
    }

    /**
     * Checks the results of cloneDense and cloneSparse on a matrix.
     *
     * @param   matrix
     *      The matrix to clone.
     */
    protected void checkCloneDenseAndCloneSparse(
        final Matrix matrix)
    {
        final Matrix original = matrix.clone();
        final Matrix dense = matrix.cloneDense();
        final Matrix sparse = matrix.cloneSparse();
        TestCase.assertFalse(dense.isSparse());
        assertTrue(sparse.isSparse());

        int nonZeros = 0;
        for (final double[] row : matrix.toArray())
        {
            nonZeros += ArrayUtil.countNonZeros(row);
        }
        TestCase.assertEquals(nonZeros, sparse.getEntryCount());

        for (final Matrix clone : Arrays.asList(dense, sparse))
        {
            assertTrue(matrix.equals(clone, 0.0));

            // The result comes from the same package.
            TestCase.assertEquals(matrix.getClass().getPackage(),
                clone.getClass().getPackage());

            // It is a copy, so changing it doesn't change the original.
            TestCase.assertNotSame(matrix, clone);
            for (int i = 0; i < clone.getNumRows(); i++)
            {
                for (int j = 0; j < clone.getNumColumns(); j++)
                {
                    clone.set(i, j, 10.0 + i + j);
                    TestCase.assertEquals(10.0 + i + j, clone.get(i, j));
                }
            }
            assertTrue(original.equals(matrix, 0.0));
        }
    }

    @Test
    public void testEquals()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            boolean expected = as.get(0).equals(bs.get(0));
            
            for (Matrix a1 : as)
            {
                for (Matrix a2 : as)
                {
                    assertTrue("" + a1.getClass() + " -> " + a2.getClass(),
                        a1.clone().equals(a2.clone()));
                }
            }
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    TestCase.assertEquals(expected, a.clone().equals(b.clone()));
                }
            }
            
            for (Matrix b1 : bs)
            {
                for (Matrix b2 : bs)
                {
                    assertTrue(b1.clone().equals(b2.clone()));
                }
            }
        }
    }
    
    @Test
    public void testEqualsWithEffectiveZero()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            boolean expected = as.get(0).equals(bs.get(0), epsilon);
            
            for (Matrix a1 : as)
            {
                for (Matrix a2 : as)
                {
                    assertTrue(a1.clone().equals(a2.clone(), epsilon));
                }
            }
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    TestCase.assertEquals(expected, a.clone().equals(b.clone(), epsilon));
                }
            }
            
            for (Matrix b1 : bs)
            {
                for (Matrix b2 : bs)
                {
                    assertTrue(b1.clone().equals(b2.clone(), epsilon));
                }
            }
        }
    }
    
    @Test
    public void testPlus()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            Matrix expected = as.get(0).plus(bs.get(0));
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone().plus(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testPlusEquals()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            Matrix expected = as.get(0).clone();
            expected.plusEquals(bs.get(0).clone());
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone();
                    actual.plusEquals(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testMinus()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            Matrix expected = as.get(0).minus(bs.get(0));
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone().minus(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testMinusEquals()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            Matrix expected = as.get(0).clone();
            expected.minusEquals(bs.get(0).clone());
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone();
                    actual.minusEquals(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testDotTimes()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            Matrix expected = as.get(0).dotTimes(bs.get(0));
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone().dotTimes(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testDotTimesEquals()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            Matrix expected = as.get(0).clone();
            expected.dotTimesEquals(bs.get(0).clone());
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone();
                    actual.dotTimesEquals(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    
    @Test
    public void testDotDivide()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            Matrix expected = as.get(0).dotDivide(bs.get(0));
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone().dotDivide(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testDotDivideEquals()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            Matrix expected = as.get(0).clone();
            expected.dotDivideEquals(bs.get(0).clone());
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone();
                    actual.dotDivideEquals(b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testScaledPlus()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            double scale = this.random.nextGaussian();
            
            Matrix expected = as.get(0).scaledPlus(scale, bs.get(0));
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone().scaledPlus(scale, b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testScaledPlusEquals()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            double scale = this.random.nextGaussian();
            
            Matrix expected = as.get(0).clone();
            expected.scaledPlusEquals(scale, bs.get(0).clone());
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone();
                    actual.scaledPlusEquals(scale, b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testScaledMinus()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            double scale = this.random.nextGaussian();
            
            Matrix expected = as.get(0).scaledMinus(scale, bs.get(0));
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone().scaledMinus(scale, b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    @Test
    public void testScaledMinusEquals()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);
            
            double scale = this.random.nextGaussian();
            
            Matrix expected = as.get(0).clone();
            expected.scaledMinusEquals(scale, bs.get(0).clone());
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone();
                    actual.scaledMinusEquals(scale, b.clone());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    
    @Test
    public void testTimes()
    {

        for (List<List<Matrix>> group : groups)
        {
            List<Matrix> as = group.get(0);
            List<Matrix> bs = group.get(1);

            Matrix expected = as.get(0).times(bs.get(0).transpose());
            
            for (Matrix a : as)
            {
                for (Matrix b : bs)
                {
                    Matrix actual = a.clone().times(b.clone().transpose());
                    assertEquals(expected, actual, epsilon);
                }
            }
        }
        
        // Non-square examples.
        for (int i = 0; i < 10; i++)
        {
            int m = 1 + random.nextInt(10);
            int n = 1 + random.nextInt(10);
            int o = 1 + random.nextInt(10);
            for (MatrixFactory<?> f : this.factories)
            {
                Matrix a = f.createUniformRandom(m, n, -10, 10, random);
                Matrix b = f.createUniformRandom(n, o, -10, 10, random);
                List<Matrix> as = new ArrayList<>();
                as.add(a);
                List<Matrix> bs = new ArrayList<>();
                bs.add(b);
                
                for (MatrixFactory<?> g : this.factories)
                {
                    as.add(g.copyMatrix(a));
                    bs.add(g.copyMatrix(b));
                }
                
                Matrix expected = a.times(b);
            
                for (Matrix a2 : as)
                {
                    for (Matrix b2 : bs)
                    {
                        Matrix actual = a2.clone().times(b2.clone());
                        assertEquals(expected, actual, epsilon);
                    }
                }
            }
        }
    }
    
    @Test
    public void testTimesVector()
    {
        for (List<List<Matrix>> group : groups)
        {
            Matrix a1 = group.get(0).get(0);
            
            for (VectorFactory<?> f : VectorInteroperabilityTest.getFactories())
            {
                Vector v1 = f.createUniformRandom(a1.getNumColumns(), -10, 10, random);
                Vector expected = a1.times(v1);
                
                for (VectorFactory<?> g : VectorInteroperabilityTest.getFactories())
                {
                    Vector v = g.copyVector(v1);
                    Vector actual = a1.clone().times(v);
                    VectorInteroperabilityTest.assertEquals(expected, actual, epsilon);
                }
            }
        }
    }
    
    /**
     * Tests that setting elements that are not stored to zero does not store
     * them in a sparse or diagonal matrix.
     */
    @Test
    public void testSetZeroNotStored()
    {
        final List<Matrix> matrices = new ArrayList<>();
        for (final MatrixFactory<?> factory : this.factories)
        {
            matrices.add(factory.createMatrix(3, 3));
        }
        matrices.add(SparseMatrixFactoryMTJ.INSTANCE.createWrapper(
            new no.uib.cipr.matrix.sparse.FlexCompRowMatrix(3, 3)));
        matrices.add(SparseMatrixFactoryMTJ.INSTANCE.createWrapper(
            new no.uib.cipr.matrix.sparse.FlexCompColMatrix(3, 3)));
        matrices.add(new DiagonalMatrixFactoryMTJ().createMatrix(3, 3));
        matrices.add(new CustomDiagonalMatrixFactory().createMatrix(3, 3));

        for (final Matrix matrix : matrices)
        {
            matrix.set(1, 1, 2.0);
            final int entryCount = matrix.getEntryCount();
            matrix.set(0, 1, 0.0);
            matrix.set(2, 2, 0.0);
            TestCase.assertEquals(entryCount, matrix.getEntryCount());
            TestCase.assertEquals(0.0, matrix.get(0, 1));
            TestCase.assertEquals(2.0, matrix.get(1, 1));

            // A stored element can still be changed and set to zero.
            matrix.set(1, 1, 3.0);
            TestCase.assertEquals(3.0, matrix.get(1, 1));
            matrix.set(1, 1, 0.0);
            assertTrue(matrix.isZero());
        }
    }

    public static void assertEquals(
        final Matrix expected,
        final Matrix actual,
        final double epsilon)
    {
        TestCase.assertEquals(0.0, expected.minus(actual).normFrobenius(), epsilon);
    }
}
