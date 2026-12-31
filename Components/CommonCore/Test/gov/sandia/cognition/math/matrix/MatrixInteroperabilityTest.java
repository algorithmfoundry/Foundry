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
import gov.sandia.cognition.math.matrix.mtj.AbstractMTJMatrix;
import gov.sandia.cognition.math.matrix.mtj.AbstractSparseMatrix;
import gov.sandia.cognition.math.matrix.mtj.DenseMatrixFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.DenseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.DiagonalMatrixFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.SparseMatrixFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.SparseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.custom.CustomDenseMatrixFactory;
import gov.sandia.cognition.math.matrix.custom.CustomDenseVectorFactory;
import gov.sandia.cognition.math.matrix.custom.CustomDiagonalMatrixFactory;
import gov.sandia.cognition.math.matrix.custom.CustomSparseMatrixFactory;
import gov.sandia.cognition.math.matrix.custom.CustomSparseVectorFactory;
import gov.sandia.cognition.math.matrix.custom.ParallelSparseMatrix;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import junit.framework.TestCase;
import static junit.framework.TestCase.assertFalse;
import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertThrows;
import org.junit.Before;
import org.junit.Test;
import org.junit.function.ThrowingRunnable;

/**
 * Unit tests for the interoperability of different {@link Matrix} 
 * implementations.
 * 
 * @author  Justin Basilico
 * @since   3.4.3
 */
public class MatrixInteroperabilityTest
{
    /** The diagonals to test products with. */
    private static final double[][] DIAGONALS =
    {
        {2.0, 4.0, 0.5}, {2.0, 0.0, 0.5}, {Double.NaN, 1.0, 0.0},
        {0.0, 0.0, 0.0}
    };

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
     * Tests that operations on matrices and vectors whose sizes don't match
     * throw DimensionalityMismatchException, and leave the matrix unchanged.
     */
    @Test
    public void testDimensionalityMismatch()
    {
        final List<Matrix> matrices = new ArrayList<>();
        for (final MatrixFactory<?> factory : getFactories())
        {
            matrices.add(factory.createMatrix(3, 3, 1.0));
            matrices.add(factory.createMatrix(3, 2, 1.0));
            matrices.add(factory.createMatrix(2, 3, 1.0));
            matrices.add(factory.createMatrix(4, 4, 1.0));
        }
        matrices.add(SparseMatrixFactoryMTJ.INSTANCE.createWrapper(
            new no.uib.cipr.matrix.sparse.FlexCompColMatrix(3, 2)));
        matrices.add(new DiagonalMatrixFactoryMTJ().createIdentity(3, 3));
        matrices.add(new CustomDiagonalMatrixFactory().createIdentity(4, 4));

        for (final Matrix a : matrices)
        {
            final Matrix original = a.clone();
            for (final Matrix b : matrices)
            {
                if (!a.checkSameDimensions(b))
                {
                    assertMismatch(() -> a.plus(b));
                    assertMismatch(() -> a.plusEquals(b));
                    assertMismatch(() -> a.minus(b));
                    assertMismatch(() -> a.minusEquals(b));
                    assertMismatch(() -> a.dotTimes(b));
                    assertMismatch(() -> a.dotTimesEquals(b));
                    assertMismatch(() -> a.scaledPlus(2.0, b));
                    assertMismatch(() -> a.scaledPlusEquals(2.0, b));
                    assertMismatch(() -> a.scaledMinus(2.0, b));
                    assertMismatch(() -> a.scaledMinusEquals(2.0, b));
                }
                if (a.getNumColumns() != b.getNumRows())
                {
                    assertMismatch(() -> a.times(b));
                }
            }

            for (final VectorFactory<?> factory
                : VectorInteroperabilityTest.getFactories())
            {
                final Vector tooLong = factory.createVector(5, 1.0);
                final Vector tooShort = factory.createVector(1, 1.0);
                assertMismatch(() -> a.times(tooLong));
                assertMismatch(() -> a.times(tooShort));
                assertMismatch(() -> tooLong.times(a));
                assertMismatch(() -> tooShort.times(a));
            }
            assertEquals(original, a, 0.0);
        }
    }

    /**
     * Tests that solving with a right side of the wrong size throws
     * DimensionalityMismatchException.
     */
    @Test
    public void testSolveDimensionalityMismatch()
    {
        final List<MatrixFactory<?>> mtjFactories = Arrays.asList(
            new DenseMatrixFactoryMTJ(), new SparseMatrixFactoryMTJ(),
            new DiagonalMatrixFactoryMTJ());
        for (final MatrixFactory<?> factory : mtjFactories)
        {
            final Matrix a = factory.createIdentity(3, 3);
            for (final int size : new int[] {2, 4})
            {
                assertMismatch(() -> a.solve(
                    new DenseMatrixFactoryMTJ().createMatrix(size, 3)));
                assertMismatch(() -> a.solve(
                    new DenseVectorFactoryMTJ().createVector(size)));
                assertMismatch(() -> a.solve(
                    new SparseVectorFactoryMTJ().createVector(size)));
            }
        }

        // The right side needs as many elements as there are rows, not
        // columns. The sparse solver ignored the extra ones.
        final Matrix wide = new SparseMatrixFactoryMTJ().createIdentity(2, 3);
        assertMismatch(() -> wide.solve(
            new DenseVectorFactoryMTJ().createVector(3, 1.0)));
    }

    /**
     * Asserts that an operation throws DimensionalityMismatchException.
     *
     * @param   operation
     *      The operation to run.
     */
    private static void assertMismatch(
        final ThrowingRunnable operation)
    {
        assertThrows(DimensionalityMismatchException.class, operation);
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

    /**
     * Tests in-place sums for every pair of matrix types, with stored zeros,
     * an empty row and column, elements that cancel, and a matrix plus itself.
     */
    @Test
    public void testScaledPlusEqualsStoredEntries()
    {
        // The null entries are ones that a sparse matrix doesn't store. Those
        // of the second matrix come before, between and after the first's.
        final List<Matrix> firsts = createMatrices(new Double[][]
        {
            {null, 2.0, null, -1.0, null}, {null, null, null, null, null},
            {0.0, 4.0, null, 5.0, null}, {null, 1.0, null, -2.0, null}
        });
        final List<Matrix> seconds = createMatrices(new Double[][]
        {
            {3.0, -2.0, null, null, 7.0}, {1.0, null, null, 2.0, null},
            {null, 4.0, null, 5.0, null}, {null, null, null, 0.0, 6.0}
        });
        for (final Matrix first : firsts)
        {
            for (final Matrix second : seconds)
            {
                final Matrix original = second.clone();
                for (final double scale : new double[] {1.0, -1.0, 2.5, 0.0})
                {
                    final Matrix actual = first.clone();
                    actual.scaledPlusEquals(scale, second);
                    checkScaledSum(actual, first, scale, second);
                }

                final Matrix sum = first.clone();
                sum.plusEquals(second);
                checkScaledSum(sum, first, 1.0, second);
                final Matrix difference = first.clone();
                difference.minusEquals(second);
                checkScaledSum(difference, first, -1.0, second);
                assertEquals(original, second, 0.0);
            }

            final Matrix twice = first.clone();
            twice.plusEquals(twice);
            checkScaledSum(twice, first, 1.0, first);
            final Matrix zero = first.clone();
            zero.minusEquals(zero);
            checkScaledSum(zero, first, -1.0, first);
        }
    }

    /**
     * Tests that a sum of two MTJ sparse matrices stored the same way doesn't
     * store the elements that cancel.
     */
    @Test
    public void testSparsePlusEqualsEntryCount()
    {
        final Double[][] values = {{2.0, null, -1.0}, {null, 4.0, null}};
        final Double[][] others = {{-2.0, 3.0, null}, {null, null, null}};
        for (int i = 0; i < createMatrices(values).size(); i++)
        {
            final Matrix sum = createMatrices(values).get(i);
            if (sum instanceof AbstractSparseMatrix)
            {
                sum.plusEquals(createMatrices(others).get(i));
                TestCase.assertEquals(3, sum.getEntryCount());
            }
        }
    }

    /**
     * Tests that an MTJ sum scaled by zero doesn't change the matrix, even
     * when the other one has NaN.
     */
    @Test
    public void testScaledPlusEqualsZeroScale()
    {
        final Double[][] values = {{2.0, null}, {-1.0, 4.0}};
        final Double[][] others = {{Double.NaN, 3.0}, {null, Double.NaN}};
        for (final Matrix first : createMatrices(values))
        {
            for (final Matrix second : createMatrices(others))
            {
                if (first instanceof AbstractMTJMatrix
                    && second instanceof AbstractMTJMatrix)
                {
                    final Matrix actual = first.clone();
                    actual.scaledPlusEquals(0.0, second);
                    assertEquals(first, actual, 0.0);
                }
            }
        }
    }

    /**
     * Checks that a matrix is the sum of a matrix and a scaled one.
     *
     * @param   actual
     *      The sum to check.
     * @param   first
     *      The first matrix.
     * @param   scale
     *      The scale of the second matrix.
     * @param   second
     *      The second matrix.
     */
    private static void checkScaledSum(
        final Matrix actual,
        final Matrix first,
        final double scale,
        final Matrix second)
    {
        final String message = first.getClass() + " plus " + scale + " times "
            + second.getClass();
        for (int i = 0; i < actual.getNumRows(); i++)
        {
            for (int j = 0; j < actual.getNumColumns(); j++)
            {
                TestCase.assertEquals(message,
                    first.get(i, j) + scale * second.get(i, j),
                    actual.get(i, j), 0.0);
            }
        }
    }

    /**
     * Tests that every general type of matrix can copy every other type,
     * including diagonal ones.
     */
    @Test
    public void testCopyMatrix()
    {
        // The null entries are ones that a sparse matrix doesn't store.
        final List<Matrix> matrices = createMatrices(new Double[][]
        {
            {null, 2.0, null}, {null, null, null},
            {0.0, Double.NaN, -1.5}, {4.0, null, null}
        });
        matrices.addAll(createMatrices(new Double[2][3]));
        matrices.addAll(createDiagonals(4.0, 0.0, Double.NaN));
        for (final Matrix matrix : matrices)
        {
            for (final MatrixFactory<?> factory : getFactories())
            {
                final Matrix copy = factory.copyMatrix(matrix);
                final String message = matrix.getClass() + " to "
                    + copy.getClass();
                TestCase.assertEquals(message, factory.createMatrix(1, 1)
                    .getClass(), copy.getClass());
                TestCase.assertEquals(message,
                    Arrays.deepToString(matrix.toArray()),
                    Arrays.deepToString(copy.toArray()));
            }
        }
    }

    /**
     * Tests the forEach methods for every type of matrix, with stored zeros,
     * NaN, and empty rows and columns.
     */
    @Test
    public void testForEach()
    {
        // The null entries are ones that a sparse matrix doesn't store.
        final Double[][] values =
        {
            {null, null, null, null}, {null, 2.0, null, -1.5},
            {0.0, Double.NaN, null, 5.0}, {null, null, null, null},
            {7.0, 3.0, null, 0.0}, {null, null, null, null}
        };
        final List<Matrix> matrices = createMatrices(values);
        matrices.addAll(createMatrices(new Double[2][3]));
        matrices.addAll(createDiagonals(4.0, 0.0, Double.NaN));
        for (final Matrix matrix : matrices)
        {
            final List<String> elements = new ArrayList<>();
            final List<String> nonZeros = new ArrayList<>();
            for (int i = 0; i < matrix.getNumRows(); i++)
            {
                for (int j = 0; j < matrix.getNumColumns(); j++)
                {
                    final double value = matrix.get(i, j);
                    elements.add(i + "," + j + "=" + value);
                    if (value != 0.0)
                    {
                        nonZeros.add(i + "," + j + "=" + value);
                    }
                }
            }
            final List<String> elementsByColumn = new ArrayList<>();
            for (int j = 0; j < matrix.getNumColumns(); j++)
            {
                for (int i = 0; i < matrix.getNumRows(); i++)
                {
                    elementsByColumn.add(i + "," + j + "=" + matrix.get(i, j));
                }
            }
            final List<String> entries = new ArrayList<>();
            for (final MatrixEntry entry : matrix)
            {
                entries.add(entry.getRowIndex() + "," + entry.getColumnIndex()
                    + "=" + entry.getValue());
            }

            // The first three can use any order.
            final String message = matrix.getClass().toString();
            TestCase.assertEquals(message, sort(elements),
                sort(visit(matrix::forEachElement)));
            TestCase.assertEquals(message, sort(entries),
                sort(visit(matrix::forEachEntry)));
            TestCase.assertEquals(message, sort(nonZeros),
                sort(visit(matrix::forEachNonZero)));
            TestCase.assertEquals(message, elements,
                visit(matrix::forEachElementByRow));
            TestCase.assertEquals(message, elementsByColumn,
                visit(matrix::forEachElementByColumn));
        }

        // The MTJ sparse matrices keep the zeros that were set.
        for (final Matrix matrix : createMatrices(values))
        {
            if (matrix instanceof AbstractSparseMatrix)
            {
                TestCase.assertEquals(8, visit(matrix::forEachEntry).size());
            }
        }
    }

    /**
     * Tests isAllFinite and hasNaN for every type of matrix, with a bad
     * element in each position.
     */
    @Test
    public void testIsAllFiniteAndHasNaN()
    {
        final List<Matrix> matrices = createMatrices(new Double[][]
            {{null, Double.MAX_VALUE, 0.0}, {null, null, null}});
        matrices.addAll(createMatrices(new Double[2][3]));
        for (final Matrix matrix : matrices)
        {
            for (int i = 0; i < matrix.getNumRows(); i++)
            {
                for (int j = 0; j < matrix.getNumColumns(); j++)
                {
                    assertFindsNonFinite(matrix, i, j);
                }
            }
        }
        for (final Matrix matrix
            : createDiagonals(4.0, 0.0, -Double.MAX_VALUE))
        {
            for (int i = 0; i < matrix.getNumRows(); i++)
            {
                assertFindsNonFinite(matrix, i, i);
            }
        }
        for (final MatrixFactory<?> factory : getFactories())
        {
            assertTrue(factory.createMatrix(0, 3).isAllFinite());
            assertFalse(factory.createMatrix(3, 0).hasNaN());
        }
    }

    /**
     * Asserts that a matrix is finite until an element of it is set to NaN or
     * infinity.
     *
     * @param   original
     *      The finite matrix. It is not changed.
     * @param   i
     *      The row of the element to set.
     * @param   j
     *      The column of the element to set.
     */
    private static void assertFindsNonFinite(
        final Matrix original,
        final int i,
        final int j)
    {
        final String message = original.getClass().toString();
        final Matrix matrix = original.clone();
        assertTrue(message, matrix.isAllFinite());
        assertFalse(message, matrix.hasNaN());
        matrix.set(i, j, Double.POSITIVE_INFINITY);
        assertFalse(message, matrix.isAllFinite());
        assertFalse(message, matrix.hasNaN());
        matrix.set(i, j, Double.NEGATIVE_INFINITY);
        assertFalse(message, matrix.isAllFinite());
        assertFalse(message, matrix.hasNaN());
        matrix.set(i, j, Double.NaN);
        assertFalse(message, matrix.isAllFinite());
        assertTrue(message, matrix.hasNaN());
    }

    /**
     * Tests that the iterator of a matrix with no rows or no columns is empty.
     */
    @Test
    public void testIteratorEmpty()
    {
        for (final MatrixFactory<?> factory : getFactories())
        {
            assertFalse(factory.createMatrix(0, 3).iterator().hasNext());
            assertFalse(factory.createMatrix(3, 0).iterator().hasNext());
            assertFalse(factory.createMatrix(0, 0).iterator().hasNext());
        }
    }

    /**
     * Tests that the MTJ sparse matrices print their stored entries.
     */
    @Test
    public void testSparseToString()
    {
        final NumberFormat format = new DecimalFormat("0.00",
            DecimalFormatSymbols.getInstance(Locale.ROOT));
        for (final Matrix matrix
            : createMatrices(new Double[][] {{null, 2.0, 0.0, -1.5}}))
        {
            if (matrix instanceof AbstractSparseMatrix)
            {
                TestCase.assertEquals("(0,1): 2.0\n(0,2): 0.0\n(0,3): -1.5\n",
                    matrix.toString());
                TestCase.assertEquals(
                    "(0,1): 2.00\n(0,2): 0.00\n(0,3): -1.50\n",
                    matrix.toString(format));
            }
        }
        final Matrix empty = SparseMatrixFactoryMTJ.INSTANCE.createMatrix(2, 3);
        TestCase.assertEquals("No nonzero entries", empty.toString());
        TestCase.assertEquals("No nonzero entries", empty.toString(format));
    }

    /**
     * Tests transformEntriesEquals and transformNonZerosEquals for every type
     * of matrix, with stored zeros, NaN, and empty rows and columns.
     */
    @Test
    public void testTransformEquals()
    {
        // The null entries are ones that a sparse matrix doesn't store.
        final Double[][] values =
        {
            {null, null, null, null}, {null, 2.0, null, -1.5},
            {0.0, Double.NaN, null, 5.0}, {null, null, null, null},
            {7.0, 3.0, null, 0.0}, {null, null, null, null}
        };
        final List<Matrix> matrices = createMatrices(values);
        matrices.addAll(createMatrices(new Double[2][3]));
        matrices.addAll(createDiagonals(4.0, 0.0, Double.NaN));
        for (final Matrix matrix : matrices)
        {
            // Give each element a result that only it has. A NaN becomes a
            // number, which shows that it is passed to the function.
            final Matrix.RowColumnValueTransform function = (i, j, value) ->
                100.0 * i + 10.0 * j + (Double.isNaN(value) ? -3.0 : value);
            final Matrix entries = matrix.clone();
            final Matrix nonZeros = matrix.clone();
            final double[][] expectedEntries = matrix.toArray();
            final double[][] expectedNonZeros = matrix.toArray();
            for (final MatrixEntry entry : matrix)
            {
                final int i = entry.getRowIndex();
                final int j = entry.getColumnIndex();
                final double value = entry.getValue();
                expectedEntries[i][j] = function.transform(i, j, value);
                if (value != 0.0)
                {
                    expectedNonZeros[i][j] = function.transform(i, j, value);
                }
            }

            entries.transformEntriesEquals(function);
            nonZeros.transformNonZerosEquals(function);
            final String message = matrix.getClass().toString();
            TestCase.assertEquals(message, Arrays.deepToString(expectedEntries),
                Arrays.deepToString(entries.toArray()));
            TestCase.assertEquals(message,
                Arrays.deepToString(expectedNonZeros),
                Arrays.deepToString(nonZeros.toArray()));
        }
    }

    /**
     * Lists the elements that a traversal visits, in order.
     *
     * @param   traversal
     *      The method of a matrix that visits its elements.
     * @return
     *      The row, column and value of each element.
     */
    private static List<String> visit(
        final Consumer<Matrix.RowColumnValueConsumer> traversal)
    {
        final List<String> result = new ArrayList<>();
        traversal.accept((i, j, value) ->
            result.add(i + "," + j + "=" + value));
        return result;
    }

    /**
     * Sorts a copy of the given list.
     *
     * @param   list
     *      The list.
     * @return
     *      A sorted copy.
     */
    private static List<String> sort(
        final List<String> list)
    {
        final List<String> result = new ArrayList<>(list);
        Collections.sort(result);
        return result;
    }

    /**
     * Tests that every type of matrix with the same values has the same hash
     * code, whether or not it stores the zeros.
     */
    @Test
    public void testHashCodeStoredEntries()
    {
        // The null entries are ones that a sparse matrix doesn't store.
        checkHashCode(createMatrices(new Double[][]
        {
            {null, 2.0, null, -1.5}, {null, null, null, null},
            {0.0, Double.NaN, null, 5.0}, {7.0, null, -0.0, null},
            {null, 1.0, Double.POSITIVE_INFINITY, null}
        }));
        checkHashCode(createMatrices(new Double[2][3]));

        final List<Matrix> diagonals = createMatrices(new Double[][]
        {
            {4.0, null, null}, {null, 0.0, null}, {null, null, Double.NaN}
        });
        diagonals.addAll(createDiagonals(4.0, 0.0, Double.NaN));
        checkHashCode(diagonals);
    }

    /**
     * Checks that matrices with the same values have the same hash code.
     *
     * @param   matrices
     *      The matrices.
     */
    private static void checkHashCode(
        final List<Matrix> matrices)
    {
        final int expected = matrices.get(0).hashCode();
        for (final Matrix matrix : matrices)
        {
            TestCase.assertEquals(matrix.getClass().toString(), expected,
                matrix.hashCode());
        }
    }

    /**
     * Tests that moving the values of a matrix around changes its hash code,
     * which a plain sum over the elements would often miss.
     */
    @Test
    public void testHashCodePositions()
    {
        final Set<Integer> hashCodes = new HashSet<>();
        final Matrix matrix = DenseMatrixFactoryMTJ.INSTANCE.createMatrix(4, 5);
        int count = 0;
        for (int i = 0; i < 20; i++)
        {
            for (int j = 0; j < 20; j++)
            {
                if (i != j)
                {
                    matrix.zero();
                    matrix.set(i / 5, i % 5, 1.0);
                    matrix.set(j / 5, j % 5, 2.0);
                    hashCodes.add(matrix.hashCode());
                    count++;
                }
            }
        }
        TestCase.assertEquals(count, hashCodes.size());
    }

    /**
     * Tests isSymmetric for every type of matrix, with stored zeros, NaN and
     * elements that only one side of the diagonal stores.
     */
    @Test
    public void testIsSymmetricStoredEntries()
    {
        // The null entries are ones that a sparse matrix doesn't store.
        final Double[][] symmetric =
        {
            {1.0, null, 3.0, 0.0, null},
            {null, null, Double.NaN, null, 7.0},
            {3.0, Double.NaN, null, 5.0, null},
            {null, 0.0, 5.0, Double.NaN, -2.0},
            {null, 7.0, null, -2.0, null}
        };
        checkIsSymmetric(symmetric, 0.0, true);
        checkIsSymmetric(new Double[3][3], 0.0, true);

        // Change one element at a time, on either side of the diagonal.
        for (int i = 0; i < symmetric.length; i++)
        {
            for (int j = 0; j < symmetric.length; j++)
            {
                final Double original = symmetric[i][j];
                symmetric[i][j] = original == null ? 0.5 : original + 0.5;
                final boolean isSame = i == j || symmetric[i][j].isNaN();
                checkIsSymmetric(symmetric, 0.25, isSame);
                checkIsSymmetric(symmetric, 0.5, true);

                symmetric[i][j] = null;
                checkIsSymmetric(symmetric, 0.25,
                    i == j || original == null || original == 0.0);
                symmetric[i][j] = original;
            }
        }
    }

    /**
     * Checks isSymmetric for each general type of matrix.
     *
     * @param   values
     *      The values, with null for entries that aren't stored.
     * @param   effectiveZero
     *      The largest difference that counts as equal.
     * @param   expected
     *      The expected result.
     */
    private static void checkIsSymmetric(
        final Double[][] values,
        final double effectiveZero,
        final boolean expected)
    {
        for (final Matrix matrix : createMatrices(values))
        {
            TestCase.assertEquals(matrix.getClass().toString(), expected,
                matrix.isSymmetric(effectiveZero));
        }
    }

    /**
     * Tests dotTimesEquals for every pair of matrix types, including diagonal
     * ones, with stored zeros, empty rows and columns, and a matrix times
     * itself.
     */
    @Test
    public void testDotTimesEqualsStoredEntries()
    {
        // The null entries are ones that a sparse matrix doesn't store.
        final Double[][] first =
        {
            {2.0, null, -1.0, 3.0}, {null, null, null, null},
            {0.0, 4.0, null, 5.0}, {null, 1.0, null, -2.0}
        };
        final Double[][] second =
        {
            {3.0, 7.0, null, 0.0}, {1.0, 2.0, null, null},
            {5.0, -0.5, null, null}, {null, null, null, 6.0}
        };
        this.checkDotTimesEquals(first, second);
        this.checkDotTimesEquals(second, first);
        this.checkDotTimesEquals(
            new Double[][] {first[0], first[2]},
            new Double[][] {second[0], second[2]});
        this.checkDotTimesEquals(
            transpose(new Double[][] {first[0], first[2]}),
            transpose(new Double[][] {second[0], second[2]}));
    }

    /**
     * Checks dotTimesEquals for every type of matrix that can hold the values.
     *
     * @param   firstValues
     *      The values to change, with null for entries that aren't stored.
     * @param   secondValues
     *      The values to multiply by.
     */
    private void checkDotTimesEquals(
        final Double[][] firstValues,
        final Double[][] secondValues)
    {
        final List<Matrix> firsts = createMatrices(firstValues);
        final List<Matrix> seconds = createMatrices(secondValues);
        if (firstValues.length == firstValues[0].length)
        {
            firsts.addAll(createDiagonals(2.0, 0.0, -3.0, 4.0));
            seconds.addAll(createDiagonals(5.0, 1.0, 0.0, -1.0));
        }

        for (final Matrix first : firsts)
        {
            for (final Matrix second : seconds)
            {
                final Matrix original = second.clone();
                final Matrix actual = first.clone();
                actual.dotTimesEquals(second);
                checkProducts(actual, first, second);
                assertEquals(original, second, 0.0);
            }

            final Matrix square = first.clone();
            square.dotTimesEquals(square);
            checkProducts(square, first, first);
        }
    }

    /**
     * Checks an element-wise product of two matrices.
     *
     * @param   actual
     *      The product to check.
     * @param   first
     *      The first matrix.
     * @param   second
     *      The second matrix.
     */
    private static void checkProducts(
        final Matrix actual,
        final Matrix first,
        final Matrix second)
    {
        final String message = first.getClass() + " and " + second.getClass();
        for (int i = 0; i < actual.getNumRows(); i++)
        {
            for (int j = 0; j < actual.getNumColumns(); j++)
            {
                TestCase.assertEquals(message,
                    first.get(i, j) * second.get(i, j), actual.get(i, j), 0.0);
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

    /**
     * Tests that adding zero to an element that is not stored does not store
     * it in a sparse matrix, and that a stored element can cancel to zero.
     */
    @Test
    public void testIncrementZeroNotStored()
    {
        final Double[][] values = {{null, 2.0}, {null, null}};
        for (final Matrix matrix : createMatrices(values))
        {
            matrix.increment(0, 0, 0.0);
            matrix.decrement(1, 1, 0.0);
            TestCase.assertEquals(
                matrix.isSparse() ? 1 : 4, matrix.getEntryCount());
            matrix.increment(1, 0, 3.0);
            matrix.increment(0, 1, -2.0);
            TestCase.assertEquals(3.0, matrix.get(1, 0));
            TestCase.assertEquals(0.0, matrix.get(0, 1));
        }
    }

    /**
     * Tests that a NaN isn't taken for a zero, and isn't symmetric with
     * anything but another NaN.
     */
    @Test
    public void testNaN()
    {
        final Double[][] values =
        {
            {1.0, null, null}, {null, null, Double.NaN}, {null, 2.0, null}
        };
        for (final Matrix matrix : createMatrices(values))
        {
            assertFalse(matrix.isSymmetric());
            assertFalse(matrix.isSymmetric(5.0));
            assertFalse(matrix.transpose().isSymmetric());
            matrix.set(2, 1, Double.NaN);
            assertTrue(matrix.isSymmetric());
            matrix.set(2, 1, 0.0);
            assertFalse(matrix.isSymmetric());

            matrix.set(0, 0, 0.0);
            assertFalse(matrix.isZero());
            assertFalse(matrix.isZero(2.0));
        }

        for (final Matrix d : createDiagonals(4.0, Double.NaN, 0.0))
        {
            assertTrue(d.isSymmetric());
            assertFalse(d.isZero());
            assertFalse(d.isZero(5.0));
            for (final Matrix inverse : Arrays.asList(
                d.pseudoInverse(), d.pseudoInverse(1.0)))
            {
                TestCase.assertEquals(0.25, inverse.get(0, 0));
                TestCase.assertEquals(Double.NaN, inverse.get(1, 1));
                TestCase.assertEquals(0.0, inverse.get(2, 2));
            }
        }
    }

    /**
     * Tests that the Frobenius norm is infinite with any number of infinite
     * elements, unless an element is NaN.
     */
    @Test
    public void testNormFrobeniusInfinity()
    {
        final Double[][] values =
        {
            {1.0, Double.POSITIVE_INFINITY}, {null, null},
            {Double.NEGATIVE_INFINITY, 2.0}
        };
        for (final Matrix matrix : createMatrices(values))
        {
            TestCase.assertEquals(
                Double.POSITIVE_INFINITY, matrix.normFrobenius());
            TestCase.assertEquals(
                Double.POSITIVE_INFINITY, matrix.normFrobeniusSquared());

            matrix.set(0, 1, 3.0);
            TestCase.assertEquals(
                Double.POSITIVE_INFINITY, matrix.normFrobenius());

            matrix.set(0, 0, Double.NaN);
            TestCase.assertEquals(Double.NaN, matrix.normFrobenius());
            TestCase.assertEquals(Double.NaN, matrix.normFrobeniusSquared());
        }
    }

    /**
     * Tests that the custom singular value decomposition refuses a matrix with
     * NaN or infinite elements. LAPACK may never return for one.
     */
    @Test
    public void testCustomSVDNotFinite()
    {
        for (final double value : new double[]
            {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
        {
            final Matrix matrix =
                new CustomDenseMatrixFactory().createIdentity(3, 2);
            matrix.set(1, 0, value);
            assertThrows(IllegalStateException.class,
                () -> matrix.pseudoInverse());
        }
    }

    /**
     * Tests that equal infinities are symmetric and opposite ones aren't.
     */
    @Test
    public void testIsSymmetricInfinity()
    {
        final Double[][] values =
        {
            {null, Double.POSITIVE_INFINITY}, {Double.POSITIVE_INFINITY, null}
        };
        for (final Matrix matrix : createMatrices(values))
        {
            assertTrue(matrix.isSymmetric());
            assertTrue(matrix.isSymmetric(1.0));
            matrix.set(1, 0, Double.NEGATIVE_INFINITY);
            assertFalse(matrix.isSymmetric());
            matrix.set(1, 0, 3.0);
            assertFalse(matrix.isSymmetric(1.0));
        }
    }

    /**
     * Tests sums and differences of every type of diagonal matrix with every
     * other type of matrix, which a diagonal matrix can't hold.
     */
    @Test
    public void testPlusAndMinusDiagonal()
    {
        final Double[][] values =
        {
            {1.0, 3.0, null}, {null, -10.0, 5.0}, {-4.0, null, null}
        };
        final double[] diagonal = {2.0, 10.0, 0.0};
        for (final Matrix d : createDiagonals(diagonal))
        {
            final Matrix original = d.clone();
            final List<Matrix> matrices = createMatrices(values);
            matrices.addAll(createDiagonals(4.0, -10.0, 0.0));
            for (final Matrix matrix : matrices)
            {
                final Matrix other = matrix.clone();
                checkSum(d.plus(matrix), d, 1.0, matrix);
                checkSum(d.minus(matrix), d, -1.0, matrix);
                checkSum(d.scaledPlus(2.5, matrix), d, 2.5, matrix);
                checkSum(d.scaledMinus(2.5, matrix), d, -2.5, matrix);
                TestCase.assertEquals(original, d);
                TestCase.assertEquals(other, matrix);
            }

            for (final MatrixFactory<?> factory : getFactories())
            {
                // MTJ checks some sizes itself, with its own exceptions.
                final Matrix wide = factory.createMatrix(3, 4);
                assertThrows(RuntimeException.class,
                    () -> d.plus(wide));
                assertThrows(RuntimeException.class,
                    () -> d.minus(wide));
            }
        }
    }

    /**
     * Checks a scaled sum with a diagonal matrix. A sum with a dense matrix is
     * dense, and any other is sparse.
     *
     * @param   actual
     *      The sum to check.
     * @param   diagonal
     *      The diagonal matrix.
     * @param   scale
     *      The scale of the other matrix.
     * @param   other
     *      The other matrix.
     */
    private static void checkSum(
        final Matrix actual,
        final Matrix diagonal,
        final double scale,
        final Matrix other)
    {
        final String message = diagonal.getClass() + " and "
            + other.getClass() + " gave " + actual.getClass();
        TestCase.assertEquals(message, other.isSparse(), actual.isSparse());
        checkScaledSum(actual, diagonal, scale, other);
    }

    /**
     * Tests products of every type of matrix with a diagonal matrix from the
     * same package, in both orders, against {@link #multiplyStored}.
     */
    @Test
    public void testTimesDiagonal()
    {
        // The null entries are ones that a sparse matrix doesn't store. It
        // does store the zero.
        final Double[][] square =
        {
            {1.0, 3.0, null},
            {null, 10.0, 5.0},
            {0.0, null, Double.NaN}
        };
        final Double[][] wide =
        {
            {null, 3.0, null, 2.0},
            {null, null, null, null},
            {4.0, null, -5.0, 0.0}
        };

        for (final double[] diagonal : DIAGONALS)
        {
            final Double[][] diagonalValues = toDiagonalValues(diagonal);
            for (final Matrix d : createDiagonals(diagonal))
            {
                final Matrix originalD = d.clone();
                for (final Double[][] values : Arrays.asList(square, wide))
                {
                    for (final Matrix matrix : createMatrices(values))
                    {
                        if (!isSamePackage(d, matrix))
                        {
                            continue;
                        }
                        final Matrix original = matrix.clone();
                        checkProduct(multiplyStored(diagonalValues,
                            matrix.isSparse() ? values : fillWithZeros(values)),
                            d, matrix);
                        assertTrue(original.equals(matrix, 0.0));
                    }

                    final Double[][] transposed = transpose(values);
                    for (final Matrix matrix : createMatrices(transposed))
                    {
                        if (!isSamePackage(d, matrix))
                        {
                            continue;
                        }
                        final Matrix original = matrix.clone();
                        checkProduct(multiplyStored(matrix.isSparse()
                            ? transposed : fillWithZeros(transposed),
                            diagonalValues), matrix, d);
                        assertTrue(original.equals(matrix, 0.0));
                    }
                }

                for (final Matrix other : createDiagonals(4.0, 0.0, -1.0))
                {
                    if (isSamePackage(d, other))
                    {
                        checkProduct(multiplyStored(diagonalValues,
                            toDiagonalValues(4.0, 0.0, -1.0)), d, other);
                    }
                }
                assertTrue(originalD.equals(d, 0.0));

                try
                {
                    d.times(SparseMatrixFactoryMTJ.INSTANCE.createMatrix(4, 3));
                    TestCase.fail("Should have thrown an exception.");
                }
                catch (final DimensionalityMismatchException e)
                {
                    // Good.
                }
            }
        }
    }

    /**
     * Tests that diagonal matrices can be multiplied by any other matrix or
     * vector, in both orders, also from another package. The packages aren't
     * meant to be mixed, so this only checks the values.
     */
    @Test
    public void testTimesDiagonalMixed()
    {
        final Double[][] values =
        {
            {1.0, 3.0, null}, {null, 10.0, 5.0}, {-4.0, null, 2.0}
        };
        final double[] diagonal = {2.0, 0.0, 0.5};
        final Matrix expectedDiagonal =
            MatrixFactory.getDenseDefault().createDiagonal(
                VectorFactory.getDenseDefault().copyArray(diagonal));
        for (final Matrix d : createDiagonals(diagonal))
        {
            final List<Matrix> matrices = createMatrices(values);
            matrices.addAll(createDiagonals(4.0, 0.0, -1.0));
            for (final Matrix matrix : matrices)
            {
                final Matrix dense =
                    MatrixFactory.getDenseDefault().copyMatrix(matrix);
                assertTrue(expectedDiagonal.times(dense).equals(
                    d.times(matrix), this.epsilon));
                assertTrue(dense.times(expectedDiagonal).equals(
                    matrix.times(d), this.epsilon));
            }
            for (final VectorFactory<?> factory
                : VectorInteroperabilityTest.getFactories())
            {
                final Vector vector = factory.copyValues(0.0, 3.0, -2.0);
                final Vector product = factory.copyValues(0.0, 0.0, -1.0);
                assertTrue(product.equals(d.times(vector), this.epsilon));
                assertTrue(product.equals(vector.times(d), this.epsilon));
            }
        }
    }

    /**
     * Tests products of every type of vector with a diagonal matrix from the
     * same package, in both orders, against {@link #multiplyStored}.
     */
    @Test
    public void testTimesDiagonalAndVector()
    {
        final Double[][] row = {{null, 3.0, Double.NaN}};
        final List<VectorFactory<?>> vectorFactories = Arrays.asList(
            new DenseVectorFactoryMTJ(), new SparseVectorFactoryMTJ(),
            new CustomDenseVectorFactory(), new CustomSparseVectorFactory());
        for (final double[] diagonal : DIAGONALS)
        {
            final Double[][] diagonalValues = toDiagonalValues(diagonal);
            for (final Matrix d : createDiagonals(diagonal))
            {
                for (final VectorFactory<?> factory : vectorFactories)
                {
                    final Vector vector = factory.createVector(3);
                    vector.set(1, row[0][1]);
                    vector.set(2, row[0][2]);
                    final Vector original = vector.clone();
                    if (!isSamePackage(d, vector))
                    {
                        continue;
                    }

                    // A diagonal matrix gives the same product either way.
                    final double[] expected = multiplyStored(
                        vector.isSparse() ? row : fillWithZeros(row),
                        diagonalValues)[0];
                    for (final Vector product : Arrays.asList(
                        d.times(vector), vector.times(d)))
                    {
                        final String message = vector.getClass() + " and "
                            + d.getClass() + " gave " + product.getClass();
                        TestCase.assertEquals(message, vector.isSparse(),
                            product.isSparse());
                        assertTrue(message, VectorFactory.getDenseDefault()
                            .copyArray(expected).equals(product, 0.0));
                        if (product.isSparse())
                        {
                            TestCase.assertEquals(message,
                                ArrayUtil.countNonZeros(expected),
                                product.getEntryCount());
                        }
                        product.set(1, 100.0);
                    }
                    assertTrue(original.equals(vector, 0.0));
                }
            }
        }
    }

    /**
     * Determines whether two objects come from the same matrix package.
     *
     * @param   first
     *      The first object.
     * @param   second
     *      The second object.
     * @return
     *      True if their classes are in the same package.
     */
    private static boolean isSamePackage(
        final Object first,
        final Object second)
    {
        return first.getClass().getPackage().equals(
            second.getClass().getPackage());
    }

    /**
     * Checks a product with a diagonal matrix. It should be sparse when both
     * matrices are, and then store only the nonzero values. This changes the
     * product, to help show whether it shares data with the other matrices.
     *
     * @param   expected
     *      The expected values.
     * @param   left
     *      The matrix on the left.
     * @param   right
     *      The matrix on the right.
     */
    private static void checkProduct(
        final double[][] expected,
        final Matrix left,
        final Matrix right)
    {
        final Matrix product = left.times(right);
        final String message = left.getClass() + " times " + right.getClass()
            + " gave " + product.getClass() + " " + product;
        assertTrue(message, MatrixFactory.getDenseDefault().copyArray(expected)
            .equals(product, 0.0));
        if (left.isSparse() && right.isSparse())
        {
            assertTrue(message, product.isSparse());
        }

        // Diagonal matrices store their whole diagonal.
        final boolean isDiagonal = product instanceof DiagonalMatrix
            || product instanceof
                gov.sandia.cognition.math.matrix.custom.DiagonalMatrix;
        if (product.isSparse() && !isDiagonal)
        {
            int nonZeros = 0;
            for (final double[] row : expected)
            {
                nonZeros += ArrayUtil.countNonZeros(row);
            }
            TestCase.assertEquals(message, nonZeros, product.getEntryCount());
        }
        product.set(0, 0, 100.0);
    }

    /**
     * Multiplies two matrices straight from the definition, using only the
     * entries that both store.
     *
     * @param   left
     *      The values on the left, with null for entries that aren't stored.
     * @param   right
     *      The values on the right, with null for entries that aren't stored.
     * @return
     *      The product.
     */
    private static double[][] multiplyStored(
        final Double[][] left,
        final Double[][] right)
    {
        final double[][] result = new double[left.length][right[0].length];
        for (int i = 0; i < left.length; i++)
        {
            for (int j = 0; j < right[0].length; j++)
            {
                for (int k = 0; k < right.length; k++)
                {
                    if (left[i][k] != null && right[k][j] != null)
                    {
                        result[i][j] += left[i][k] * right[k][j];
                    }
                }
            }
        }
        return result;
    }

    /**
     * Creates a matrix of each general type with the given values.
     *
     * @param   values
     *      The values, with null for entries that a sparse matrix should not
     *      store.
     * @return
     *      The new matrices.
     */
    private static List<Matrix> createMatrices(
        final Double[][] values)
    {
        final List<Matrix> result = new ArrayList<>();
        for (final MatrixFactory<?> factory : getFactories())
        {
            result.add(factory.createMatrix(values.length, values[0].length));
        }
        result.add(SparseMatrixFactoryMTJ.INSTANCE.createWrapper(
            new no.uib.cipr.matrix.sparse.FlexCompColMatrix(
                values.length, values[0].length)));

        for (final Matrix matrix : result)
        {
            for (int i = 0; i < values.length; i++)
            {
                for (int j = 0; j < values[i].length; j++)
                {
                    if (values[i][j] != null)
                    {
                        // Setting an entry and then clearing it stores a zero.
                        matrix.set(i, j, 1.0);
                        matrix.set(i, j, values[i][j]);
                    }
                }
            }
        }
        return result;
    }

    /**
     * Creates each type of diagonal matrix.
     *
     * @param   diagonal
     *      The values on the diagonal.
     * @return
     *      The new matrices.
     */
    private static List<Matrix> createDiagonals(
        final double... diagonal)
    {
        final Vector vector = VectorFactory.getDenseDefault().copyArray(
            diagonal);
        return Arrays.<Matrix>asList(
            new DiagonalMatrixFactoryMTJ().createDiagonal(vector),
            new CustomDiagonalMatrixFactory().createDiagonal(vector));
    }

    /**
     * Creates the values of a diagonal matrix, which stores its whole diagonal
     * and nothing else.
     *
     * @param   diagonal
     *      The values on the diagonal.
     * @return
     *      The values, with null for entries that aren't stored.
     */
    private static Double[][] toDiagonalValues(
        final double... diagonal)
    {
        final Double[][] result = new Double[diagonal.length][diagonal.length];
        for (int i = 0; i < diagonal.length; i++)
        {
            result[i][i] = diagonal[i];
        }
        return result;
    }

    /**
     * Copies values with zeros in place of nulls, as a dense matrix stores
     * them.
     *
     * @param   values
     *      The values, with null for entries that aren't stored.
     * @return
     *      The new values.
     */
    private static Double[][] fillWithZeros(
        final Double[][] values)
    {
        final Double[][] result = new Double[values.length][values[0].length];
        for (int i = 0; i < values.length; i++)
        {
            for (int j = 0; j < values[i].length; j++)
            {
                result[i][j] = values[i][j] == null ? 0.0 : values[i][j];
            }
        }
        return result;
    }

    /**
     * Transposes values.
     *
     * @param   values
     *      The values.
     * @return
     *      The new values.
     */
    private static Double[][] transpose(
        final Double[][] values)
    {
        final Double[][] result = new Double[values[0].length][values.length];
        for (int i = 0; i < values.length; i++)
        {
            for (int j = 0; j < values[i].length; j++)
            {
                result[j][i] = values[i][j];
            }
        }
        return result;
    }

}
