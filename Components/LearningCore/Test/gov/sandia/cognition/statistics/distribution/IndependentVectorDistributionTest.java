/*
 * File:            IndependentVectorDistributionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.statistics.MultivariateDistributionTestHarness;
import gov.sandia.cognition.statistics.UnivariateDistribution;
import gov.sandia.cognition.util.ObjectUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import static org.junit.Assert.assertThrows;

/**
 * Unit tests for class {@link IndependentVectorDistribution}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class IndependentVectorDistributionTest
    extends MultivariateDistributionTestHarness<Vector>
{

    /**
     * Creates a new test.
     *
     * @param   testName
     *      The test name.
     */
    public IndependentVectorDistributionTest(
        final String testName)
    {
        super(testName);
    }

    @Override
    public IndependentVectorDistribution createInstance()
    {
        return new IndependentVectorDistribution(Arrays.asList(
            new UniformDistribution(-1.0, 1.0),
            new UnivariateGaussian(5.0, 2.0),
            new PoissonDistribution(3.0)));
    }

    @Override
    public void testConstructors()
    {
        IndependentVectorDistribution instance =
            new IndependentVectorDistribution();
        assertEquals(0, instance.getInputDimensionality());
        assertTrue(instance.getDistributions().isEmpty());
        assertEquals(0, instance.sample(RANDOM).getDimensionality());
        assertSame(VectorFactory.getDefault(), instance.getVectorFactory());

        final UniformDistribution uniform = new UniformDistribution();
        instance = new IndependentVectorDistribution(4, uniform);
        assertEquals(4, instance.getInputDimensionality());
        for (final UnivariateDistribution<?> distribution
            : instance.getDistributions())
        {
            assertSame(uniform, distribution);
        }

        final List<UnivariateDistribution<?>> distributions =
            Arrays.asList(uniform, new PoissonDistribution());
        instance = new IndependentVectorDistribution(distributions);
        assertEquals(2, instance.getInputDimensionality());
        assertSame(distributions, instance.getDistributions());
        assertSame(VectorFactory.getDefault(), instance.getVectorFactory());

        final VectorFactory<?> sparse = VectorFactory.getSparseDefault();
        instance = new IndependentVectorDistribution(distributions, sparse);
        assertSame(distributions, instance.getDistributions());
        assertSame(sparse, instance.getVectorFactory());

        final IndependentVectorDistribution copy =
            new IndependentVectorDistribution(instance);
        assertEquals(2, copy.getInputDimensionality());
        assertNotSame(uniform, copy.getDistributions().get(0));
        assertSame(sparse, copy.getVectorFactory());
        assertEquals(instance.sample(new Random(2), 10),
            copy.sample(new Random(2), 10));

        assertThrows(IllegalArgumentException.class,
            () -> new IndependentVectorDistribution(-1, uniform));
        assertThrows(IllegalArgumentException.class,
            () -> new IndependentVectorDistribution(1, null));
        assertThrows(IllegalArgumentException.class,
            () -> new IndependentVectorDistribution(
                (List<UnivariateDistribution<?>>) null));
        assertThrows(IllegalArgumentException.class,
            () -> new IndependentVectorDistribution(distributions, null));
    }

    /**
     * Checks samples against sampling each element in order.
     */
    @Override
    public void testKnownValues()
    {
        final List<Vector> samples =
            this.createInstance().sample(new Random(2), 100);
        final Random random = new Random(2);
        final UniformDistribution uniform = new UniformDistribution(-1.0, 1.0);
        final UnivariateGaussian gaussian = new UnivariateGaussian(5.0, 2.0);
        final PoissonDistribution poisson = new PoissonDistribution(3.0);
        final List<Vector> expected = new ArrayList<>();
        for (int i = 0; i < 100; i++)
        {
            expected.add(VectorFactory.getDefault().copyValues(
                uniform.sample(random),
                gaussian.sample(random),
                poisson.sample(random).doubleValue()));
        }
        assertEquals(expected, samples);
    }

    /**
     * Checks that samples are the same as those from a vector factory.
     */
    public void testSampleLikeVectorFactory()
    {
        final VectorFactory<?> factory = VectorFactory.getDefault();
        final Random random = new Random(2);
        final List<Vector> uniform = new ArrayList<>();
        for (int i = 0; i < 100; i++)
        {
            uniform.add(factory.createUniformRandom(7, -0.3, 1.7, random));
        }
        assertEquals(uniform, new IndependentVectorDistribution(
            7, new UniformDistribution(-0.3, 1.7)).sample(new Random(2), 100));

        random.setSeed(2);
        final List<Vector> gaussian = new ArrayList<>();
        for (int i = 0; i < 100; i++)
        {
            gaussian.add(factory.createGaussianRandom(7, random));
        }
        assertEquals(gaussian, new IndependentVectorDistribution(
            7, new UnivariateGaussian()).sample(new Random(2), 100));
    }

    @Override
    public void testClone()
    {
        super.testClone();

        final UniformDistribution uniform = new UniformDistribution(0.0, 1.0);
        final IndependentVectorDistribution instance =
            new IndependentVectorDistribution(3, uniform);
        final IndependentVectorDistribution clone = instance.clone();
        final IndependentVectorDistribution deepCopy =
            ObjectUtil.deepCopy(instance);
        final Vector expected = instance.sample(new Random(2));

        // Changing the original doesn't change its copies.
        uniform.setMaxSupport(10.0);
        assertFalse(expected.equals(instance.sample(new Random(2))));
        assertEquals(expected, clone.sample(new Random(2)));
        assertEquals(expected, deepCopy.sample(new Random(2)));
    }

    /**
     * Test of setDistributions method, of class IndependentVectorDistribution.
     */
    public void testSetDistributions()
    {
        final IndependentVectorDistribution instance = this.createInstance();
        final List<UniformDistribution> distributions =
            Arrays.asList(new UniformDistribution(2.0, 3.0));
        instance.setDistributions(distributions);
        assertSame(distributions, instance.getDistributions());
        assertEquals(1, instance.getInputDimensionality());

        assertThrows(IllegalArgumentException.class,
            () -> instance.setDistributions(null));
        assertSame(distributions, instance.getDistributions());
    }

    /**
     * Test of setVectorFactory method, of class IndependentVectorDistribution.
     */
    public void testSetVectorFactory()
    {
        final IndependentVectorDistribution instance =
            new IndependentVectorDistribution(
                1000, new PoissonDistribution(0.01));
        final Vector dense = instance.sample(new Random(2));

        final VectorFactory<?> sparse = VectorFactory.getSparseDefault();
        instance.setVectorFactory(sparse);
        assertSame(sparse, instance.getVectorFactory());
        assertSame(sparse, instance.clone().getVectorFactory());

        // The type of vector doesn't change the values, and zeros aren't
        // stored in a sparse one.
        final Vector sample = instance.sample(new Random(2));
        assertEquals(dense, sample);
        assertTrue(sample.countNonZeros() > 0);
        assertEquals(sample.countNonZeros(), sample.getEntryCount());

        assertThrows(IllegalArgumentException.class,
            () -> instance.setVectorFactory(null));
        assertSame(sparse, instance.getVectorFactory());
    }

}
