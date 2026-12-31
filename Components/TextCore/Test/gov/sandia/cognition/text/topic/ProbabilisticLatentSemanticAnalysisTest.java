/*
 * File:                ProbabilisticLatentSemanticAnalysisTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright April 02, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 * See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.text.topic;

import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.MatrixFactoryContainer;
import gov.sandia.cognition.math.matrix.SparseVectorFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.mtj.SparseMatrixFactoryMTJ;
import gov.sandia.cognition.testutil.CloneChecker;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.Test;
import static gov.sandia.cognition.testutil.AssertUtil.*;
import static org.junit.Assert.*;

/**
 * Unit tests for class ProbabilisticLatentSemanticAnalysis.
 *
 * @author  Justin Basilico
 * @since   3.0
 */
public class ProbabilisticLatentSemanticAnalysisTest
{
    /**
     * Creates a new test.
     */
    public ProbabilisticLatentSemanticAnalysisTest()
    {
    }


    /**
     * Test of constructors of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testConstructors()
    {
        ProbabilisticLatentSemanticAnalysis instance =
            new ProbabilisticLatentSemanticAnalysis();
        assertEquals(ProbabilisticLatentSemanticAnalysis.DEFAULT_REQUESTED_RANK,
            instance.getRequestedRank());
        assertEquals(ProbabilisticLatentSemanticAnalysis.DEFAULT_MINIMUM_CHANGE,
            instance.getMinimumChange(), 0.0);
        assertEquals(ProbabilisticLatentSemanticAnalysis.DEFAULT_MAX_ITERATIONS,
            instance.getMaxIterations());
        assertNotNull(instance.getRandom());
        assertSame(VectorFactory.getDefault(), instance.getVectorFactory());
        assertSame(MatrixFactory.getDefault(), instance.getMatrixFactory());
        assertNull(instance.getResult());

        Random random = new Random(1);
        instance = new ProbabilisticLatentSemanticAnalysis(random);
        assertEquals(ProbabilisticLatentSemanticAnalysis.DEFAULT_REQUESTED_RANK,
            instance.getRequestedRank());
        assertEquals(ProbabilisticLatentSemanticAnalysis.DEFAULT_MINIMUM_CHANGE,
            instance.getMinimumChange(), 0.0);
        assertSame(random, instance.getRandom());

        int requestedRank = 7;
        instance = new ProbabilisticLatentSemanticAnalysis(requestedRank);
        assertEquals(requestedRank, instance.getRequestedRank());
        assertEquals(ProbabilisticLatentSemanticAnalysis.DEFAULT_MINIMUM_CHANGE,
            instance.getMinimumChange(), 0.0);
        assertNotNull(instance.getRandom());

        double minimumChange = 0.25;
        instance = new ProbabilisticLatentSemanticAnalysis(
            requestedRank, minimumChange, random);
        assertEquals(requestedRank, instance.getRequestedRank());
        assertEquals(minimumChange, instance.getMinimumChange(), 0.0);
        assertEquals(ProbabilisticLatentSemanticAnalysis.DEFAULT_MAX_ITERATIONS,
            instance.getMaxIterations());
        assertSame(random, instance.getRandom());
        assertSame(VectorFactory.getDefault(), instance.getVectorFactory());
        assertSame(MatrixFactory.getDefault(), instance.getMatrixFactory());
    }
    /**
     * Test of learn method, of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testLearn()
    {
        final Random random = new Random(211);
        
        double[][] data = new double[][] {
            { 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
            { 0, 0, 1, 1, 1, 1, 1, 0, 1, 0, 0, 0 },
            { 0, 1, 0, 1, 1, 0, 0, 1, 0, 0, 0, 0 },
            { 1, 0, 0, 0, 2, 0, 0, 1, 0, 0, 0, 0 },
            { 0, 0, 0, 1, 0, 1, 1, 0, 0, 0, 0, 0 },
            { 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0 },
            { 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0 },
            { 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1 },
            { 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1 }
        };
        // Note: See the comment at the end of the file for some MATLAB code
        // for this data.

        double EPSILON = 0.01;
        NumberFormat format = new DecimalFormat("0.00");
        ArrayList<Vector> documents = new ArrayList<Vector>(data.length);
        for (double[] d : data)
        {
            documents.add(VectorFactory.getDefault().copyArray(d));
        }

        ProbabilisticLatentSemanticAnalysis instance = new ProbabilisticLatentSemanticAnalysis(random);
        instance.addIterativeAlgorithmListener(new ProbabilisticLatentSemanticAnalysis.StatusPrinter());

        int rank = 2;
        instance.setRequestedRank(rank);
        ProbabilisticLatentSemanticAnalysis.Result result =
            instance.learn(documents);
        assertSame(result, instance.getResult());
        assertEquals(rank, result.latents.length);

        System.out.println("Result:");
        for (ProbabilisticLatentSemanticAnalysis.LatentData latent : result.latents)
        {
            System.out.println("    Latent " + latent.index);
            System.out.println("        p(z)   = " + format.format(latent.pLatent));
            System.out.println("        p(t|z) = " + latent.pTermGivenLatent.toString(format));
            System.out.println("        p(d|z) = " + latent.pDocumentGivenLatent.toString(format));
        }
        
        System.out.println("Transforms:");
        for (Vector document : documents)
        {
            Vector transformed = result.evaluate(document);
            assertEquals(1.0, transformed.sum(), 0.00001);
            System.out.println("    p(z|q) = " + transformed.toString(format));
        }

        Vector zeros = documents.get(0).clone();
        zeros.zero();
        Vector transformed = result.evaluate(zeros);
        assertEquals(0.0, transformed.sum(), 0.00001);
        System.out.println("    p(z|0) = " + transformed.toString(format));

        Vector ones = zeros.clone();
        Vector tens = zeros.clone();
        for (int i =0; i < ones.getDimensionality(); i++)
        {
            ones.setElement(i, 1.0);
            tens.setElement(i, 10.0);
        }
        
        Vector transformed1s = result.evaluate(ones);
        System.out.println("    p(z|1) = " + transformed1s.toString(format));

        Vector transformed10s = result.evaluate(tens);
        System.out.println("    p(z|10) = " + transformed10s.toString(format));
        assertEquals(transformed1s, transformed10s, 0.01);
    }

    /**
     * Test of getResult method, of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testGetResult()
    {
        final ProbabilisticLatentSemanticAnalysis instance =
            new ProbabilisticLatentSemanticAnalysis(2, 0.01, new Random(1));
        assertNull(instance.getResult());

        final List<Vector> data = Arrays.asList(
            VectorFactory.getDefault().copyValues(1.0, 1.0, 0.0),
            VectorFactory.getDefault().copyValues(0.0, 1.0, 1.0));
        final ProbabilisticLatentSemanticAnalysis.Result first =
            instance.learn(data);
        assertNotNull(first);
        assertSame(first, instance.getResult());

        // Learning again makes a new result.
        final ProbabilisticLatentSemanticAnalysis.Result second =
            instance.learn(data);
        assertNotSame(first, second);
        assertSame(second, instance.getResult());
    }

    /**
     * Test of getRandom method, of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testGetRandom()
    {
         this.testSetRandom();
    }


    /**
     * Test of setRandom method, of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testSetRandom()
    {
        ProbabilisticLatentSemanticAnalysis instance =
            new ProbabilisticLatentSemanticAnalysis();
        Random random = new Random(1);
        assertNotNull(instance.getRandom());
        PropertyChecker.checkGetSetSame(instance::getRandom,
            instance::setRandom,
            instance.getRandom(),
            Arrays.asList(random, new Random(1), null));
    }

    /**
     * Test of getVectorFactory method, of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testGetVectorFactory()
    {
        VectorFactory<? extends Vector> vectorFactory = VectorFactory.getDefault();
        ProbabilisticLatentSemanticAnalysis instance =
            new ProbabilisticLatentSemanticAnalysis();
        PropertyChecker.checkGetSetSame(instance::getVectorFactory,
            instance::setVectorFactory,
            vectorFactory,
            Arrays.asList(SparseVectorFactory.getDefault(), null));
    }

    /**
     * Test of getMatrixFactory method, of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testGetMatrixFactory()
    {
        MatrixFactory<? extends Matrix> matrixFactory = MatrixFactory.getDefault();
        ProbabilisticLatentSemanticAnalysis instance =
            new ProbabilisticLatentSemanticAnalysis();
        assertSame(matrixFactory, instance.getMatrixFactory());

        matrixFactory = new SparseMatrixFactoryMTJ();
        instance.setMatrixFactory(matrixFactory);
        assertSame(matrixFactory, instance.getMatrixFactory());
        final MatrixFactoryContainer container = instance;
        assertSame(matrixFactory, container.getMatrixFactory());

        matrixFactory = null;
        instance.setMatrixFactory(matrixFactory);
        assertSame(matrixFactory, instance.getMatrixFactory());
    }

    /**
     * Test of getRequestedRank method, of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testGetRequestedRank()
    {
        this.testSetRequestedRank();
    }

    /**
     * Test of setRequestedRank method, of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testSetRequestedRank()
    {
        int requestedRank = ProbabilisticLatentSemanticAnalysis.DEFAULT_REQUESTED_RANK;
        ProbabilisticLatentSemanticAnalysis instance =
            new ProbabilisticLatentSemanticAnalysis();
        assertEquals(requestedRank, instance.getRequestedRank());

        requestedRank++;
        instance.setRequestedRank(requestedRank);
        assertEquals(requestedRank, instance.getRequestedRank());

        assertThrows(IllegalArgumentException.class,
            () -> instance.setRequestedRank(0));
        assertEquals(requestedRank, instance.getRequestedRank());
    }


    /**
     * Test of clone method, of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testClone()
    {
        final ProbabilisticLatentSemanticAnalysis instance =
            new ProbabilisticLatentSemanticAnalysis();
        instance.setRandom(new Random(1));
        CloneChecker.check(instance);
    }

    /**
     * Test of getMinimumChange method, of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testGetMinimumChange()
    {
        this.testSetMinimumChange();
    }

    /**
     * Test of setMinimumChange method, of class ProbabilisticLatentSemanticAnalysis.
     */
    @Test
    public void testSetMinimumChange()
    {
        ProbabilisticLatentSemanticAnalysis instance =
            new ProbabilisticLatentSemanticAnalysis();
        PropertyChecker.checkGetSet(instance::getMinimumChange,
            instance::setMinimumChange,
            ProbabilisticLatentSemanticAnalysis.DEFAULT_MINIMUM_CHANGE,
            Arrays.asList(0.0, 2.4),
            Arrays.asList(-0.1));
    }
}
/*
 * Here is some helpful Octave/MATLAB code used for creating the unit test data:

D = [
1 0 0 1 0 0 0 0 0;
1 0 1 0 0 0 0 0 0;
1 1 0 0 0 0 0 0 0;
0 1 1 0 1 0 0 0 0;
0 1 1 2 0 0 0 0 0;
0 1 0 0 1 0 0 0 0;
0 1 0 0 1 0 0 0 0;
0 0 1 1 0 0 0 0 0;
0 1 0 0 0 0 0 0 1;
0 0 0 0 0 1 1 1 0;
0 0 0 0 0 0 1 1 1;
0 0 0 0 0 0 0 1 1];

 */