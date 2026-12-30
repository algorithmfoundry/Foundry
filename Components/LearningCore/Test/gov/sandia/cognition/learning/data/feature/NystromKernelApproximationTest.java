/*
 * File:            NystromKernelApproximationTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.data.feature;

import gov.sandia.cognition.learning.algorithm.pca.KernelPrincipalComponentsAnalysis;
import gov.sandia.cognition.learning.algorithm.regression.LinearRegression;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.kernel.LinearKernel;
import gov.sandia.cognition.learning.function.kernel.RadialBasisKernel;
import gov.sandia.cognition.learning.function.scalar.LinearDiscriminantWithBias;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.testutil.CloneChecker;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link NystromKernelApproximation}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class NystromKernelApproximationTest
    extends Object
{

    /** Random number generator. */
    protected Random random = new Random(1);

    /** The kernel to approximate. */
    protected RadialBasisKernel kernel = new RadialBasisKernel(1.5);

    /**
     * Creates a new test.
     */
    public NystromKernelApproximationTest()
    {
        super();
    }

    /**
     * Creates random vectors.
     *
     * @param   count
     *      The number of vectors.
     * @param   dimensionality
     *      The dimensionality of each vector.
     * @return
     *      The vectors.
     */
    protected ArrayList<Vector> createData(
        final int count,
        final int dimensionality)
    {
        final ArrayList<Vector> result = new ArrayList<>();
        for (int i = 0; i < count; i++)
        {
            result.add(VectorFactory.getDefault().createGaussianRandom(
                dimensionality, this.random));
        }
        return result;
    }

    /**
     * Computes the average difference between dot products and the kernel.
     *
     * @param   function
     *      The function that approximates the kernel.
     * @param   data
     *      The data to compare all pairs of.
     * @return
     *      The mean absolute error.
     */
    protected double computeError(
        final KernelPrincipalComponentsAnalysis.Function<Vector> function,
        final List<Vector> data)
    {
        double total = 0.0;
        for (final Vector x : data)
        {
            for (final Vector y : data)
            {
                total += Math.abs(this.kernel.evaluate(x, y)
                    - function.evaluate(x).dotProduct(function.evaluate(y)));
            }
        }
        return total / data.size() / data.size();
    }

    /**
     * Test of constants of class NystromKernelApproximation.
     */
    @Test
    public void testConstants()
    {
        assertEquals(100, NystromKernelApproximation.DEFAULT_LANDMARK_COUNT);
    }

    /**
     * Test of constructors of class NystromKernelApproximation.
     */
    @Test
    public void testConstructors()
    {
        NystromKernelApproximation<Vector> instance =
            new NystromKernelApproximation<>();
        assertNull(instance.getKernel());
        assertEquals(NystromKernelApproximation.DEFAULT_LANDMARK_COUNT,
            instance.getLandmarkCount());
        assertNotNull(instance.getRandom());

        instance = new NystromKernelApproximation<>(this.kernel, 7);
        assertSame(this.kernel, instance.getKernel());
        assertEquals(7, instance.getLandmarkCount());
        assertNotNull(instance.getRandom());

        instance =
            new NystromKernelApproximation<>(this.kernel, 8, this.random);
        assertSame(this.kernel, instance.getKernel());
        assertEquals(8, instance.getLandmarkCount());
        assertSame(this.random, instance.getRandom());
    }

    /**
     * Test of clone method, of class NystromKernelApproximation.
     */
    @Test
    public void testClone()
    {
        CloneChecker.check(new NystromKernelApproximation<Vector>(
            this.kernel, 7, this.random));
    }

    /**
     * Test of learn method, of class NystromKernelApproximation, against the
     * definition of the approximation: K_xz * K_zz^-1 * K_zy.
     */
    @Test
    public void testLearn()
    {
        final int landmarkCount = 6;
        final ArrayList<Vector> data = this.createData(30, 3);
        final KernelPrincipalComponentsAnalysis.Function<Vector> result =
            new NystromKernelApproximation<Vector>(
                this.kernel, landmarkCount, this.random).learn(data);
        assertEquals(landmarkCount, result.getOutputDimensionality());

        // The landmarks are different examples from the data.
        final List<? extends Vector> landmarks = result.getData();
        assertEquals(landmarkCount, landmarks.size());
        assertTrue(data.containsAll(landmarks));
        for (int i = 0; i < landmarkCount; i++)
        {
            for (int j = 0; j < i; j++)
            {
                assertNotSame(landmarks.get(i), landmarks.get(j));
            }
        }

        final Matrix landmarkKernel = MatrixFactory.getDenseDefault()
            .createMatrix(landmarkCount, landmarkCount);
        for (int i = 0; i < landmarkCount; i++)
        {
            for (int j = 0; j < landmarkCount; j++)
            {
                landmarkKernel.set(i, j, this.kernel.evaluate(
                    landmarks.get(i), landmarks.get(j)));
            }
        }
        final Matrix inverse = landmarkKernel.inverse();

        // Include data that it wasn't learned from.
        data.addAll(this.createData(5, 3));
        for (final Vector x : data)
        {
            for (final Vector y : data)
            {
                final Vector kernelX =
                    VectorFactory.getDefault().createVector(landmarkCount);
                final Vector kernelY = kernelX.clone();
                for (int i = 0; i < landmarkCount; i++)
                {
                    kernelX.set(i, this.kernel.evaluate(x, landmarks.get(i)));
                    kernelY.set(i, this.kernel.evaluate(y, landmarks.get(i)));
                }
                assertEquals(kernelX.times(inverse).dotProduct(kernelY),
                    result.evaluate(x).dotProduct(result.evaluate(y)), 1e-8);
            }
        }

        // It is exact between landmarks.
        assertEquals(0.0,
            this.computeError(result, new ArrayList<>(landmarks)), 1e-10);
    }

    /**
     * Test that more landmarks give a better approximation, which is exact when
     * all of the data is used.
     */
    @Test
    public void testLearnMoreLandmarks()
    {
        final ArrayList<Vector> data = this.createData(60, 2);
        double lastError = Double.POSITIVE_INFINITY;
        for (final int landmarkCount : new int[] {1, 5, 20})
        {
            final double error = this.computeError(
                new NystromKernelApproximation<Vector>(
                    this.kernel, landmarkCount, this.random).learn(data), data);
            assertTrue(error < lastError);
            lastError = error;
        }
        assertEquals(0.0, lastError, 0.01);

        // More landmarks than data.
        final KernelPrincipalComponentsAnalysis.Function<Vector> all =
            new NystromKernelApproximation<Vector>(
                this.kernel, 1000, this.random).learn(data);
        assertEquals(data.size(), all.getData().size());
        assertEquals(0.0, this.computeError(all, data), 1e-7);
    }

    /**
     * Test of learn method, of class NystromKernelApproximation, when landmarks
     * add nothing new.
     */
    @Test
    public void testLearnRepeatedLandmarks()
    {
        final Vector first = VectorFactory.getDefault().copyValues(1.0, 2.0);
        final Vector second = VectorFactory.getDefault().copyValues(-1.0, 0.0);
        final List<Vector> data =
            Arrays.asList(first, second, first, second, second);
        final KernelPrincipalComponentsAnalysis.Function<Vector> repeated =
            new NystromKernelApproximation<Vector>(
                this.kernel, 5, this.random).learn(data);
        assertEquals(2, repeated.getOutputDimensionality());
        assertEquals(0.0, this.computeError(repeated, data), 1e-12);

        // A linear kernel only needs as many as there are dimensions.
        final ArrayList<Vector> random = this.createData(10, 3);
        final KernelPrincipalComponentsAnalysis.Function<Vector> linear =
            new NystromKernelApproximation<Vector>(
                new LinearKernel(), 10, this.random).learn(random);
        assertEquals(3, linear.getOutputDimensionality());
    }

    /**
     * Test of learn method, of class NystromKernelApproximation, with no data.
     */
    @Test
    public void testLearnEmpty()
    {
        final NystromKernelApproximation<Vector> instance =
            new NystromKernelApproximation<>(this.kernel, 5, this.random);
        assertThrows(IllegalArgumentException.class,
            () -> instance.learn(null));
        assertThrows(IllegalArgumentException.class,
            () -> instance.learn(Collections.<Vector>emptyList()));
    }

    /**
     * Test of learning a nonlinear function with a linear learner.
     */
    @Test
    public void testLinearLearner()
    {
        final ArrayList<InputOutputPair<Vector, Double>> data =
            new ArrayList<>();
        final ArrayList<Vector> inputs = this.createData(300, 1);
        final KernelPrincipalComponentsAnalysis.Function<Vector> features =
            new NystromKernelApproximation<Vector>(
                this.kernel, 20, this.random).learn(inputs);
        for (final Vector input : inputs)
        {
            data.add(DefaultInputOutputPair.create(
                input, Math.sin(2.0 * input.get(0))));
        }

        final LinearDiscriminantWithBias learned = new LinearRegression().learn(
            DatasetUtil.transformInputs(data, features));
        for (final InputOutputPair<Vector, Double> example : data)
        {
            assertEquals(example.getOutput(), learned.evaluateAsDouble(
                features.evaluate(example.getInput())), 0.05);
        }
    }

    /**
     * Test of get and setLandmarkCount methods, of class
     * NystromKernelApproximation.
     */
    @Test
    public void testGetSetLandmarkCount()
    {
        final NystromKernelApproximation<Vector> instance =
            new NystromKernelApproximation<>();
        PropertyChecker.checkGetSet(instance::getLandmarkCount,
            instance::setLandmarkCount,
            NystromKernelApproximation.DEFAULT_LANDMARK_COUNT,
            Arrays.asList(1, 5000),
            Arrays.asList(0, -1));
    }

    /**
     * Test of get and setRandom methods, of class NystromKernelApproximation.
     */
    @Test
    public void testGetSetRandom()
    {
        final NystromKernelApproximation<Vector> instance =
            new NystromKernelApproximation<>(this.kernel, 5, this.random);
        PropertyChecker.checkGetSetSame(instance::getRandom,
            instance::setRandom, this.random, Arrays.asList(new Random(2)));
    }

}
