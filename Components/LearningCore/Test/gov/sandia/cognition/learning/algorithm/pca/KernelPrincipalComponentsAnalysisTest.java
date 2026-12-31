/*
 * File:                KernelPrincipalComponentsAnalysisTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry Learning Core
 * 
 * Copyright December 21, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 */

package gov.sandia.cognition.learning.algorithm.pca;

import gov.sandia.cognition.learning.function.kernel.Kernel;
import gov.sandia.cognition.learning.function.kernel.LinearKernel;
import gov.sandia.cognition.learning.function.kernel.PolynomialKernel;
import gov.sandia.cognition.learning.function.kernel.RadialBasisKernel;
import gov.sandia.cognition.math.MultivariateStatisticsUtil;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.Vectorizable;
import gov.sandia.cognition.math.matrix.decomposition.SingularValueDecomposition;
import gov.sandia.cognition.math.matrix.mtj.DenseMatrix;
import gov.sandia.cognition.math.matrix.mtj.DenseMatrixFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.math.matrix.mtj.decomposition.SingularValueDecompositionMTJ;
import gov.sandia.cognition.statistics.Distribution;
import gov.sandia.cognition.statistics.distribution.IndependentVectorDistribution;
import gov.sandia.cognition.statistics.distribution.UniformDistribution;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import junit.framework.TestCase;

/**
 * Unit tests for class KernelPrincipalComponentsAnalysis.
 *
 * @author  Justin Basilico
 * @since   3.1
 */
public class KernelPrincipalComponentsAnalysisTest
    extends TestCase
{

    /**
     * Creates a new test.
     *
     * @param   testName The test name.
     */
    public KernelPrincipalComponentsAnalysisTest(
        String testName)
    {
        super(testName);
    }

    /** The random number generator for the tests. */
    Random random = new Random(4);

    public int INPUT_DIM = random.nextInt(3) + 3;

    public int OUTPUT_DIM = random.nextInt(2) + 1;


    /**
     * Test of constructors of class KernelPrincipalComponentsAnalysis.
     */
    public void testConstants()
    {
        assertTrue(KernelPrincipalComponentsAnalysis.DEFAULT_COMPONENT_COUNT > 0);
        assertTrue(KernelPrincipalComponentsAnalysis.DEFAULT_CENTER_DATA);
    }
    
    /**
     * Test of constructors of class KernelPrincipalComponentsAnalysis.
     */
    public void testConstructors()
    {
        Kernel<? super Vector> kernel = null;
        int componentCount = KernelPrincipalComponentsAnalysis.DEFAULT_COMPONENT_COUNT;
        boolean centerData = KernelPrincipalComponentsAnalysis.DEFAULT_CENTER_DATA;
        KernelPrincipalComponentsAnalysis<Vector> instance =
            new KernelPrincipalComponentsAnalysis<Vector>();
        assertSame(kernel, instance.getKernel());
        assertEquals(componentCount, instance.getComponentCount());

        kernel = new PolynomialKernel(4, 3.0);
        componentCount = random.nextInt(1000);
        instance =
            new KernelPrincipalComponentsAnalysis<Vector>(kernel, componentCount);
        assertSame(kernel, instance.getKernel());
        assertEquals(componentCount, instance.getComponentCount());
    }

    /**
     * Test of learn method, of class KernelPrincipalComponentsAnalysis.
     */
    public void testLearn()
    {
        System.out.println("PCA.learn");

        int num = random.nextInt(100) + 10;
        final double r1 = random.nextDouble();
        final double r2 = r1 / random.nextDouble();
        final Distribution<Vector> distribution =
            new IndependentVectorDistribution(
                INPUT_DIM, new UniformDistribution(r1, r2));
        ArrayList<Vector> data = distribution.sample(random, num);

        System.out.println("Data:");
        for (Vector item : data)
        {
            System.out.println(item.getElement(0) +" "+item.getElement(1));
        }

        Vector mean = MultivariateStatisticsUtil.computeMean(data);

        System.out.println("Mean: " + mean);
        DenseMatrix X = DenseMatrixFactoryMTJ.INSTANCE.createMatrix(INPUT_DIM,
            num);

        for (int n = 0; n < num; n++)
        {
            X.setColumn(n, data.get(n).minus(mean));
        }
        long startsvd = System.currentTimeMillis();
        SingularValueDecomposition svd = SingularValueDecompositionMTJ.create(X);
        long stopsvd = System.currentTimeMillis();

        long startpca = System.currentTimeMillis();
        PrincipalComponentsAnalysis pca =
            new ThinSingularValueDecomposition(OUTPUT_DIM);
        PrincipalComponentsAnalysisFunction fpca = pca.learn(data);
        long stoppca = System.currentTimeMillis();

        long startkpca = System.currentTimeMillis();
        LinearKernel kernel = new LinearKernel();
        KernelPrincipalComponentsAnalysis<Vector> instance =
            new KernelPrincipalComponentsAnalysis<Vector>(kernel, OUTPUT_DIM);

        KernelPrincipalComponentsAnalysis.Function<Vector> f = instance.learn(data);
        long stopkpca = System.currentTimeMillis();

        System.out.println("Uhat:\n"
            + f.getComponents().transpose());
        System.out.println("U:\n" + svd.getU());

        System.out.println("Time taken: SVD = " + (stopsvd - startsvd)
            + ", PCA = " + (stoppca - startpca)
            + ", KPCA = " + (stopkpca - startkpca));

        assertEquals(OUTPUT_DIM, instance.getComponentCount());
        assertEquals(instance.getComponentCount(), f.getOutputDimensionality());

        // The mean should project to zero.
        Vector zeros = VectorFactory.getDefault().createVector(OUTPUT_DIM);
        if (!zeros.equals(f.evaluate(mean), 1e-5))
        {
            assertEquals(zeros, f.evaluate(mean));
        }

        for (int i = 0; i < OUTPUT_DIM; i++)
        {
            Vector alphaI = f.getComponents().getRow(i);
            for (int j = 0; j < i; j++)
            {
                Vector alphaJ = f.getComponents().getRow(j);
                assertEquals( "Dot product between " + i + " and " + j + " is too large!", 0.0,
                    alphaI.dotProduct( alphaJ ), 1e-2 );
            }
            assertTrue(alphaI.norm2() > 0.0);
        }

    }

    /**
     * Test of the learn method on a pre-specified set of data.
     */
    public void testLearnLinearExample()
    {
        ArrayList<Vector> data = new ArrayList<Vector>();
        data.add(new Vector2(2.5, 2.4));
        data.add(new Vector2(0.5, 0.7));
        data.add(new Vector2(2.2, 2.9));
        data.add(new Vector2(1.9, 2.2));
        data.add(new Vector2(3.1, 3.0));
        data.add(new Vector2(2.3, 2.7));
        data.add(new Vector2(2, 1.6));
        data.add(new Vector2(1, 1.1));
        data.add(new Vector2(1.5, 1.6));
        data.add(new Vector2(1.1, 0.9));


        System.out.println("Data:");
        for (Vector item : data)
        {
            System.out.println(item.getElement(0) +" "+item.getElement(1));
        }
        System.out.println();
        
        KernelPrincipalComponentsAnalysis<Vector> kpca =
            new KernelPrincipalComponentsAnalysis<Vector>(new LinearKernel(), 2);
        KernelPrincipalComponentsAnalysis.Function<Vector> fkpca = kpca.learn(data);


        // The mean should project to zero.
        final Vector zeros = new Vector2();
        final Vector mean = MultivariateStatisticsUtil.computeMean(data);
        if (!zeros.equals(fkpca.evaluate(mean), 1e-5))
        {
            assertEquals(zeros, fkpca.evaluate(mean));
        }

        for (int i = 0; i < 2; i++)
        {
            Vector alphaI = fkpca.getComponents().getRow(i);
            for (int j = 0; j < i; j++)
            {
                Vector alphaJ = fkpca.getComponents().getRow(j);
                assertEquals( "Dot product between " + i + " and " + j + " is too large!", 0.0,
                    alphaI.dotProduct( alphaJ ), 1e-2 );
            }
            assertTrue(alphaI.norm2() > 0.0);
        }


        System.out.println("KPCA:");
        for (Vector v : data)
        {
            System.out.println(fkpca.evaluate(v));
        }

        ThinSingularValueDecomposition pca = new ThinSingularValueDecomposition(2);
        PrincipalComponentsAnalysisFunction fpca = pca.learn(data);
        System.out.println("PCA:");
        for (Vector v : data)
        {
            System.out.println(fpca.evaluate(v));
        }
    }

    /**
     * Test of the learn method using a toy example.
     */
    public void testLearnToyExample()
    {
        final Vector2[] clusters = new Vector2[]
        {
            new Vector2(-0.5, -0.2),
            new Vector2(0.0, 0.6),
            new Vector2(0.5, 0.0)
        };

        ArrayList<Vector> data = new ArrayList<Vector>();
        int clusterSize = 30;
        double noise = 0.1;
        for (Vector2 cluster : clusters)
        {
            for (int i = 0; i < clusterSize; i++)
            {
                data.add(VectorFactory.getDenseDefault().copyValues(
                    cluster.getX() + random.nextGaussian() * noise,
                    cluster.getY() + random.nextGaussian() * noise));
            }
        }


        System.out.println("Data:");
        for (Vector item : data)
        {
            System.out.println(item);
        }
        System.out.println();

        KernelPrincipalComponentsAnalysis<Vector> kpca =
            new KernelPrincipalComponentsAnalysis<Vector>(new LinearKernel(), 2);
        KernelPrincipalComponentsAnalysis.Function<Vector> fkpca = kpca.learn(data);


        // The mean should project to zero.
        final Vector zeros = new Vector2();
        final Vector mean = MultivariateStatisticsUtil.computeMean(data);
        if (!zeros.equals(fkpca.evaluate(mean), 1e-5))
        {
            assertEquals(zeros, fkpca.evaluate(mean));
        }

        for (int i = 0; i < 2; i++)
        {
            Vector alphaI = fkpca.getComponents().getRow(i);
            for (int j = 0; j < i; j++)
            {
                Vector alphaJ = fkpca.getComponents().getRow(j);
                assertEquals( "Dot product between " + i + " and " + j + " is too large!", 0.0,
                    alphaI.dotProduct( alphaJ ), 1e-2 );
            }
            assertTrue(alphaI.norm2() > 0.0);
        }

        System.out.println("KPCA:");
        for (Vector v : data)
        {
            System.out.println(fkpca.evaluate(v));
        }

        ThinSingularValueDecomposition pca = new ThinSingularValueDecomposition(2);
        PrincipalComponentsAnalysisFunction fpca = pca.learn(data);
        System.out.println("PCA:");
        for (Vector v : data)
        {
            System.out.println(fpca.evaluate(v));
        }
    }
 
    /**
     * Test of the learn method on data that is far from the origin. The
     * components should follow how the data varies, not where it is.
     */
    public void testLearnUncenteredData()
    {
        // The first element varies the most.
        final ArrayList<Vector> data = new ArrayList<>();
        data.add(new Vector2(-2.0, 10.0));
        data.add(new Vector2(2.0, 10.0));
        data.add(new Vector2(0.0, 9.0));
        data.add(new Vector2(0.0, 11.0));

        final KernelPrincipalComponentsAnalysis.Function<Vector> function =
            new KernelPrincipalComponentsAnalysis<Vector>(
                new LinearKernel(), 2).learn(data);
        assertEquals(2, function.getOutputDimensionality());
        for (final Vector item : data)
        {
            final Vector projected = function.evaluate(item);
            assertEquals(Math.abs(item.getElement(0)),
                Math.abs(projected.getElement(0)), 1e-10);
            assertEquals(Math.abs(item.getElement(1) - 10.0),
                Math.abs(projected.getElement(1)), 1e-10);
        }
    }

    /**
     * Test that a linear kernel gives the same projections as PCA computed
     * from an exact decomposition, including for new data, apart from their
     * signs.
     */
    public void testLearnSameAsPrincipalComponentsAnalysis()
    {
        for (int trial = 0; trial < 20; trial++)
        {
            final int dimensionality = 2 + random.nextInt(4);
            final int count = dimensionality + 2 + random.nextInt(20);
            final Vector offset = VectorFactory.getDefault()
                .createUniformRandom(dimensionality, -50.0, 50.0, random);
            final ArrayList<Vector> data = new ArrayList<>();
            for (int i = 0; i < count; i++)
            {
                data.add(VectorFactory.getDefault().createGaussianRandom(
                    dimensionality, random).plus(offset));
            }

            final Vector mean = MultivariateStatisticsUtil.computeMean(data);
            final DenseMatrix centered = DenseMatrixFactoryMTJ.INSTANCE
                .createMatrix(dimensionality, count);
            for (int i = 0; i < count; i++)
            {
                centered.setColumn(i, data.get(i).minus(mean));
            }
            final Matrix directions =
                SingularValueDecompositionMTJ.create(centered).getU();
            final KernelPrincipalComponentsAnalysis.Function<Vector> actual =
                new KernelPrincipalComponentsAnalysis<Vector>(
                    new LinearKernel(), dimensionality).learn(data);

            final ArrayList<Vector> inputs = new ArrayList<>(data);
            inputs.add(VectorFactory.getDefault().createGaussianRandom(
                dimensionality, random));
            for (final Vector item : inputs)
            {
                final Vector expected = item.minus(mean).times(directions);
                // Java 8 finds Math::abs ambiguous here.
                assertTrue(expected.transform(value -> Math.abs(value)).equals(
                    actual.evaluate(item).transform(value -> Math.abs(value)),
                    1e-8));
            }
        }
    }

    /**
     * Test that changing the list of data after learning does not change the
     * learned function.
     */
    public void testLearnCopiesList()
    {
        final ArrayList<Vector> data = new ArrayList<>();
        for (int i = 0; i < 5; i++)
        {
            data.add(VectorFactory.getDefault().createGaussianRandom(
                3, random));
        }
        final KernelPrincipalComponentsAnalysis.Function<Vector> function =
            new KernelPrincipalComponentsAnalysis<Vector>(
                new LinearKernel(), 2).learn(data);
        final Vector input =
            VectorFactory.getDefault().createGaussianRandom(3, random);
        final Vector expected = function.evaluate(input);

        data.set(0, input);
        assertEquals(expected, function.evaluate(input));
        data.clear();
        assertEquals(expected, function.evaluate(input));
    }

    /**
     * Test of the learn method for a nonlinear kernel. All of the components
     * together should keep the inner products in the centered kernel space.
     */
    public void testLearnKeepsCenteredInnerProducts()
    {
        final RadialBasisKernel kernel = new RadialBasisKernel(1.0);
        final int count = 12;
        final ArrayList<Vector> data = new ArrayList<>();
        for (int i = 0; i < count; i++)
        {
            data.add(VectorFactory.getDefault().createGaussianRandom(
                3, random));
        }
        final KernelPrincipalComponentsAnalysis.Function<Vector> function =
            new KernelPrincipalComponentsAnalysis<Vector>(
                kernel, count).learn(data);

        // Centering removes one direction.
        assertEquals(count - 1, function.getOutputDimensionality());

        for (final Vector x : data)
        {
            for (final Vector y : data)
            {
                double expected = kernel.evaluate(x, y);
                for (final Vector z : data)
                {
                    expected -= kernel.evaluate(x, z) / count;
                    expected -= kernel.evaluate(y, z) / count;
                    for (final Vector w : data)
                    {
                        expected += kernel.evaluate(z, w) / count / count;
                    }
                }
                assertEquals(expected, function.evaluate(x).dotProduct(
                    function.evaluate(y)), 1e-10);
            }
        }
    }

    /**
     * Test of the learn method when many eigenvalues are the same, which
     * happens when examples are equally similar to each other.
     */
    public void testLearnRepeatedEigenvalues()
    {
        // Repeated one-hot vectors.
        final int groupCount = 4;
        final ArrayList<Vector> data = new ArrayList<>();
        for (int i = 0; i < 3 * groupCount; i++)
        {
            final Vector item =
                VectorFactory.getDefault().createVector(groupCount);
            item.setElement(i % groupCount, 1.0);
            data.add(item);
        }

        for (final boolean centerData : new boolean[] {false, true})
        {
            final Kernel<Vectorizable> kernel = new RadialBasisKernel(1.0);
            final KernelPrincipalComponentsAnalysis.Function<Vector> function =
                new KernelPrincipalComponentsAnalysis<Vector>(
                    kernel, data.size(), centerData).learn(data);
            assertEquals(centerData ? groupCount - 1 : groupCount,
                function.getOutputDimensionality());

            // Centering doesn't change distances.
            for (final Vector x : data)
            {
                for (final Vector y : data)
                {
                    assertEquals(
                        2.0 - 2.0 * kernel.evaluate(x, y),
                        function.evaluate(x).euclideanDistanceSquared(
                            function.evaluate(y)), 1e-10);
                }
            }
        }
    }

    /**
     * Test of the learn method on data that doesn't vary, so it has no
     * components.
     */
    public void testLearnConstantData()
    {
        final Vector item = new Vector2(3.0, 0.1);
        final KernelPrincipalComponentsAnalysis.Function<Vector> function =
            new KernelPrincipalComponentsAnalysis<Vector>(
                new RadialBasisKernel(), 2).learn(
                    Arrays.asList(item, item, item));
        assertEquals(0, function.getOutputDimensionality());
        assertEquals(0, function.evaluate(item).getDimensionality());
    }

    /**
     * Test of getComponentCount method, of class KernelPrincipalComponentsAnalysis.
     */
    public void testGetComponentCount()
    {
        this.testSetComponentCount();
    }

    /**
     * Test of setComponentCount method, of class KernelPrincipalComponentsAnalysis.
     */
    public void testSetComponentCount()
    {
        KernelPrincipalComponentsAnalysis<String> instance =
            new KernelPrincipalComponentsAnalysis<String>();
        PropertyChecker.checkGetSet(instance::getComponentCount,
            instance::setComponentCount,
            KernelPrincipalComponentsAnalysis.DEFAULT_COMPONENT_COUNT,
            Arrays.asList(1, 5),
            Arrays.asList(0, -1));
    }

    /**
     * Test of isCenterData method, of class KernelPrincipalComponentsAnalysis.
     */
    public void testIsCenterData()
    {
        this.testSetCenterData();
    }

    /**
     * Test of setCenterData method, of class KernelPrincipalComponentsAnalysis.
     */
    public void testSetCenterData()
    {
        KernelPrincipalComponentsAnalysis<?> instance =
            new KernelPrincipalComponentsAnalysis<Vector>();
        PropertyChecker.checkGetSet(instance::isCenterData,
            instance::setCenterData,
            KernelPrincipalComponentsAnalysis.DEFAULT_CENTER_DATA,
            Arrays.asList(false, true, false));
    }

    

}
