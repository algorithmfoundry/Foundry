/*
 * File:                MultivariateLinearRegressionTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Jun 22, 2011, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.learning.algorithm.regression;

import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.DefaultWeightedInputOutputPair;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.VectorFactory;
import java.util.ArrayList;
import java.util.LinkedList;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminantWithBias;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.statistics.Distribution;
import gov.sandia.cognition.statistics.distribution.IndependentVectorDistribution;
import gov.sandia.cognition.statistics.distribution.UniformDistribution;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import org.junit.Test;
import static gov.sandia.cognition.testutil.AssertUtil.*;
import static org.junit.Assert.*;

/**
 * Tests for class MultivariateLinearRegressionTest.
 * @author krdixon
 */
public class MultivariateLinearRegressionTest
{

    /**
     * Random number generator to use for a fixed random seed.
     */
    public final Random RANDOM = new Random( 1 );

    /**
     * Default tolerance of the regression tests, {@value}.
     */
    public final double TOLERANCE = 1e-5;

    /**
     * Default number of samples to test against, {@value}.
     */
    public final int NUM_SAMPLES = 1000;


    /**
     * Default Constructor
     */
    public MultivariateLinearRegressionTest()
    {
    }

    /**
     * Tests the constructors of class MultivariateLinearRegressionTest.
     */
    @Test
    public void testConstructors()
    {
        System.out.println( "Constructors" );
        MultivariateLinearRegression instance = new MultivariateLinearRegression();
        assertTrue( instance.getUsePseudoInverse() );
    }

    /**
     * Tests the clone method of class MultivariateLinearRegressionTest.
     */
    @Test
    public void testClone()
    {
        System.out.println( "Clone" );
        MultivariateLinearRegression instance = new MultivariateLinearRegression();
        instance.setUsePseudoInverse(false);
        MultivariateLinearRegression clone = instance.clone();
        assertNotSame( instance, clone );
        assertEquals( instance.getUsePseudoInverse(), clone.getUsePseudoInverse() );
    }

    /**
     * Test of learn method, of class MultivariateLinearRegression.
     */
    @Test
    public void testLearn()
    {
        System.out.println("learn");
        int M = RANDOM.nextInt( 5 ) + 1;
        int N = RANDOM.nextInt( 5 ) + 1;

        double r = 1.0;
        Matrix A = MatrixFactory.getDefault().createUniformRandom( M, N, -r, r, RANDOM );
        Vector bias = VectorFactory.getDefault().createUniformRandom( M, -r, r, RANDOM);
        MultivariateDiscriminantWithBias f = new MultivariateDiscriminantWithBias( A, bias );

        int num = RANDOM.nextInt( 100 ) + (M*N);
        final Distribution<Vector> inputs = new IndependentVectorDistribution(
            N, new UniformDistribution(-r, r));
        Collection<InputOutputPair<Vector, Vector>> dataset =
            DatasetUtil.createInputOutputPairs(
                inputs.sample(RANDOM, num), f);

        MultivariateLinearRegression learner =
            new MultivariateLinearRegression();
        learner.setUsePseudoInverse(true);
        MultivariateDiscriminantWithBias fhat = learner.learn( dataset );
        System.out.println( "fhat: " + fhat.convertToVector() );
        System.out.println( "f:    " + f.convertToVector() );
        assertTrue( A.equals( fhat.getDiscriminant(), 1e-5 ) );

        learner.setUsePseudoInverse(false);
        fhat = learner.learn( dataset );
        Vector p1 = fhat.convertToVector();
        assertTrue( A.equals( fhat.getDiscriminant(), 1e-5 ) );
        System.out.println( "p1: " + p1.norm2() );
        
        learner.setRegularization(0.1);
        fhat = learner.learn( dataset );
        Vector p2 = fhat.convertToVector();
        System.out.println( "p2: " + p2.norm2() );
        assertTrue( p1.norm2() > p2.norm2() );

        learner.setRegularization(1.0);
        fhat = learner.learn( dataset );
        Vector p3 = fhat.convertToVector();
        System.out.println( "p3: " + p3.norm2() );
        assertTrue( p2.norm2() > p3.norm2() );
        
        
    }

    /**
     * Tests that both ways to solve regularize every coefficient, including
     * the bias, for each output.
     */
    @Test
    public void testRegularizedSolve()
    {
        final VectorFactory<?> factory = VectorFactory.getDefault();
        final List<InputOutputPair<Vector, Vector>> data = new ArrayList<>();
        data.add(new DefaultInputOutputPair<Vector, Vector>(
            factory.copyValues(-1.0), factory.copyValues(0.0, 0.0)));
        data.add(new DefaultInputOutputPair<Vector, Vector>(
            factory.copyValues(0.0), factory.copyValues(1.0, -2.0)));
        data.add(new DefaultInputOutputPair<Vector, Vector>(
            factory.copyValues(1.0), factory.copyValues(2.0, -4.0)));

        final MultivariateLinearRegression learner =
            new MultivariateLinearRegression();
        learner.setRegularization(1.0);
        for (final boolean usePseudoInverse : new boolean[] {true, false})
        {
            learner.setUsePseudoInverse(usePseudoInverse);
            final MultivariateDiscriminantWithBias model = learner.learn(data);
            assertEquals(
                factory.copyValues(2.0 / 3.0, -4.0 / 3.0),
                model.getDiscriminant().getColumn(0), 1e-12);
            assertEquals(
                factory.copyValues(0.75, -1.5), model.getBias(), 1e-12);
        }
    }

    /**
     * weighted learn
     */
    @Test
    public void testWeightedLearn()
    {
        System.out.println( "weightedLearn" );

        int M = RANDOM.nextInt( 5 ) + 1;
        int N = RANDOM.nextInt( 5 ) + 1;

        double r = 1.0;
        Matrix A = MatrixFactory.getDefault().createUniformRandom( M, N, -r, r, RANDOM );
        MultivariateDiscriminant f = new MultivariateDiscriminant( A );

        int num = RANDOM.nextInt(100) + (M*N);
        Collection<InputOutputPair<Vector,Vector>> dataset =
            new LinkedList<InputOutputPair<Vector,Vector>>();
        for( int i = 0; i < num; i++ )
        {
            double weight = RANDOM.nextDouble();
            Vector input = VectorFactory.getDefault().createUniformRandom( N, -r, r, RANDOM );
            Vector output = f.evaluate( input );
            dataset.add( DefaultWeightedInputOutputPair.create( input, output, weight ) );
        }

        MultivariateLinearRegression learner = new MultivariateLinearRegression();
        MultivariateDiscriminant fhat = learner.learn( dataset );
        assertTrue( A.equals( fhat.getDiscriminant(), 1e-5 ) );
    }

    /**
     * Tests that an example with a weight counts the same as repeating it that
     * many times.
     */
    @Test
    public void testWeightSameAsRepeating()
    {
        final List<InputOutputPair<Vector, Vector>> weighted = new ArrayList<>();
        final List<InputOutputPair<Vector, Vector>> repeated = new ArrayList<>();
        for (int i = 0; i < 20; i++)
        {
            final Vector input = VectorFactory.getDefault()
                .createUniformRandom(3, -1.0, 1.0, RANDOM);
            final Vector output = VectorFactory.getDefault()
                .createUniformRandom(2, -1.0, 1.0, RANDOM);
            final int weight = i % 5;
            weighted.add(DefaultWeightedInputOutputPair.create(
                input, output, (double) weight));
            for (int j = 0; j < weight; j++)
            {
                repeated.add(DefaultInputOutputPair.create(input, output));
            }
        }

        final MultivariateLinearRegression instance =
            new MultivariateLinearRegression();
        assertEquals(
            instance.learn(repeated).convertToVector(),
            instance.learn(weighted).convertToVector(), 1e-10);

        instance.setUsePseudoInverse(false);
        for (final double regularization : new double[] {0.0, 2.0})
        {
            instance.setRegularization(regularization);
            assertEquals(
                instance.learn(repeated).convertToVector(),
                instance.learn(weighted).convertToVector(), 1e-10);
        }
    }

}
