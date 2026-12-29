/*
 * File:                KernelUtilTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry Learning Core
 * 
 * Copyright April 07, 2011, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 */

package gov.sandia.cognition.learning.function.kernel;

import java.util.Random;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.Vectorizable;
import gov.sandia.cognition.math.matrix.mtj.SparseVector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.learning.algorithm.svm.SequentialMinimalOptimization;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.categorization.DefaultKernelBinaryCategorizer;
import gov.sandia.cognition.learning.function.categorization.KernelBinaryCategorizer;
import gov.sandia.cognition.learning.function.categorization.LinearBinaryCategorizer;
import gov.sandia.cognition.statistics.Distribution;
import gov.sandia.cognition.statistics.distribution.IndependentVectorDistribution;
import gov.sandia.cognition.statistics.distribution.UniformDistribution;
import gov.sandia.cognition.util.DefaultWeightedValue;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class KernelUtil.
 *
 * @author  Justin Basilico
 * @since   3.3.0
 */
public class KernelUtilTest
{
    protected Random random = new Random(211);
    
    /**
     * Creates a new test.
     */
    public KernelUtilTest()
    {
    }

    /**
     * Test of norm2 method, of class KernelUtil.
     */
    @Test
    public void testNorm2()
    {
        int d = this.random.nextInt(20) + 1;
        VectorFactory<?> vf = VectorFactory.getDenseDefault();
        Vector w = vf.createVector(d);

        DefaultKernelBinaryCategorizer<Vectorizable> f =
            new DefaultKernelBinaryCategorizer<Vectorizable>(new LinearKernel());
        f.setBias(this.random.nextGaussian());

        int count = this.random.nextInt(5) + 1;
        for (int i = 0; i < count; i++)
        {
            Vector x = vf.createUniformRandom(d, -10, +10, random);
            double a = random.nextGaussian();
            w.plusEquals(x.scale(a));
            f.add(x, a);

            assertEquals(x.norm2(), KernelUtil.norm2(x, new LinearKernel()), 1e-10);
        }

        assertEquals(w.norm2(), KernelUtil.norm2(f), 1e-10);
    }


    /**
     * Test of norm2Squared method, of class KernelUtil.
     */
    @Test
    public void testNorm2Squared()
    {
        int d = this.random.nextInt(20) + 1;
        VectorFactory<?> vf = VectorFactory.getDenseDefault();
        Vector w = vf.createVector(d);

        DefaultKernelBinaryCategorizer<Vectorizable> f =
            new DefaultKernelBinaryCategorizer<Vectorizable>(new LinearKernel());
        f.setBias(this.random.nextGaussian());

        int count = this.random.nextInt(5) + 1;
        for (int i = 0; i < count; i++)
        {
            Vector x = vf.createUniformRandom(d, -10, +10, random);
            double a = random.nextGaussian();
            w.plusEquals(x.scale(a));
            f.add(x, a);

            assertEquals(x.norm2Squared(), KernelUtil.norm2Squared(x, new LinearKernel()), 1e-10);
        }

        assertEquals(w.norm2Squared(), KernelUtil.norm2Squared(f), 1e-10);
    }

    /**
     * Test of scaleEquals method, of class KernelUtil.
     */
    @Test
    public void testScaleEquals()
    {
        int d = this.random.nextInt(20) + 1;
        VectorFactory<?> vf = VectorFactory.getDenseDefault();
        Vector w = vf.createVector(d);

        DefaultKernelBinaryCategorizer<Vectorizable> f =
            new DefaultKernelBinaryCategorizer<Vectorizable>(new LinearKernel());
        final double bias = this.random.nextGaussian();
        f.setBias(bias);

        int count = this.random.nextInt(5) + 1;
        for (int i = 0; i < count; i++)
        {
            Vector x = vf.createUniformRandom(d, -10, +10, random);
            double a = random.nextGaussian();
            w.plusEquals(x.scale(a));
            f.add(x, a);
        }

        double scale = random.nextGaussian();
        KernelUtil.scaleEquals(f, scale);
        w.scaleEquals(scale);

        // The weights are scaled, but not the bias.
        assertEquals(bias, f.getBias(), 0.0);
        final Vector input = vf.createUniformRandom(d, -10, +10, random);
        assertEquals(w.dotProduct(input) + bias, f.evaluateAsDouble(input),
            1e-10);
        assertEquals(w.norm2Squared(), KernelUtil.norm2Squared(f), 1e-10);
    }

    /**
     * Test of createLinearCategorizer method, of class KernelUtil.
     */
    @Test
    public void testCreateLinearCategorizer()
    {
        final DefaultKernelBinaryCategorizer<Vector> target =
            new DefaultKernelBinaryCategorizer<>(new LinearKernel());
        target.setBias(0.5);

        // With no examples it only has the bias.
        LinearBinaryCategorizer result =
            KernelUtil.createLinearCategorizer(target);
        assertNull(result.getWeights());
        assertEquals(0.5, result.getBias(), 0.0);

        // An example with no weight is ignored, whatever its values.
        target.add(new Vector2(Double.NaN, 1.0), 0.0);
        result = KernelUtil.createLinearCategorizer(target);
        assertNull(result.getWeights());

        final Vector first = new Vector2(1.0, 0.0);
        target.add(first, 2.0);
        target.add(new Vector2(3.0, 1.0), -1.0);
        result = KernelUtil.createLinearCategorizer(target);
        assertEquals(new Vector2(-1.0, -1.0), result.getWeights());
        assertEquals(0.5, result.getBias(), 0.0);

        // The examples are not changed.
        assertEquals(new Vector2(1.0, 0.0), first);
        assertEquals(3, target.getExampleCount());
    }

    /**
     * Test of createLinearCategorizer method, of class KernelUtil, with sparse
     * examples.
     */
    @Test
    public void testCreateLinearCategorizerSparse()
    {
        final int d = 100;
        final VectorFactory<?> factory = VectorFactory.getSparseDefault();
        final DefaultKernelBinaryCategorizer<Vector> target =
            new DefaultKernelBinaryCategorizer<>(new LinearKernel());
        for (int i = 0; i < 5; i++)
        {
            final Vector example = factory.createVector(d);
            example.setElement(10 * i, this.random.nextGaussian());
            example.setElement(99, this.random.nextGaussian());
            target.add(example, this.random.nextGaussian());
        }

        final LinearBinaryCategorizer result =
            KernelUtil.createLinearCategorizer(target);
        assertEquals(6, ((SparseVector) result.getWeights()).getEntryCount());
        final Vector input = VectorFactory.getDenseDefault()
            .createUniformRandom(d, -1.0, 1.0, this.random);
        assertEquals(target.evaluateAsDouble(input),
            result.evaluateAsDouble(input), 1e-10);
    }

    /**
     * Test of createLinearCategorizer method, of class KernelUtil, on a
     * learned support vector machine.
     */
    @Test
    public void testCreateLinearCategorizerLearned()
    {
        final Distribution<Vector> inputs = new IndependentVectorDistribution(
            3, new UniformDistribution(-1.0, 1.0));
        final List<InputOutputPair<Vector, Boolean>> data =
            DatasetUtil.createInputOutputPairs(inputs.sample(this.random, 50),
                new LinearBinaryCategorizer(inputs.sample(this.random), 0.2));
        final KernelBinaryCategorizer<Vector, DefaultWeightedValue<Vector>>
            learned = new SequentialMinimalOptimization<Vector>(
                new LinearKernel(), this.random).learn(data);

        final LinearBinaryCategorizer result =
            KernelUtil.createLinearCategorizer(learned);
        assertTrue(learned.getExamples().size() > 1);
        for (Vector input : inputs.sample(this.random, 100))
        {
            assertEquals(learned.evaluateAsDouble(input),
                result.evaluateAsDouble(input), 1e-10);
        }
    }

    /**
     * Test of createLinearCategorizer method, of class KernelUtil, with
     * kernels that are not linear.
     */
    @Test
    public void testCreateLinearCategorizerOtherKernel()
    {
        assertThrows(IllegalArgumentException.class,
            () -> KernelUtil.createLinearCategorizer(
                new DefaultKernelBinaryCategorizer<Vector>(
                    new PolynomialKernel(2, 1.0))));
        assertThrows(IllegalArgumentException.class,
            () -> KernelUtil.createLinearCategorizer(
                new DefaultKernelBinaryCategorizer<Vector>()));
    }

}