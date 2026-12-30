/*
 * File:                ContinuousDensityHiddenMarkovModelTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright Jan 19, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 *
 */

package gov.sandia.cognition.learning.algorithm.hmm;

import gov.sandia.cognition.math.MathUtil;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.mtj.DenseMatrix;
import gov.sandia.cognition.math.matrix.mtj.decomposition.EigenDecompositionRightMTJ;
import gov.sandia.cognition.statistics.ComputableDistribution;
import gov.sandia.cognition.statistics.MultivariateDistributionTestHarness;
import gov.sandia.cognition.statistics.distribution.BinomialDistribution;
import gov.sandia.cognition.statistics.distribution.DefaultDataDistribution;
import gov.sandia.cognition.statistics.distribution.MultivariateGaussian;
import gov.sandia.cognition.statistics.distribution.UnivariateGaussian;
import gov.sandia.cognition.testutil.AssertUtil;
import gov.sandia.cognition.testutil.RandomUtil;
import gov.sandia.cognition.util.WeightedValue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import static org.junit.Assert.assertThrows;

/**
 * Unit tests for ContinuousDensityHiddenMarkovModelTest.
 *
 * @author krdixon
 */
public class HiddenMarkovModelTest
    extends MultivariateDistributionTestHarness<Vector>
{

    /** Observations for the model from createForwardModel. */
    private static final List<Double> OUTLIERS =
        Arrays.asList(0.0, 100.0, 0.0, 60.0, 0.0);

    /** Every sequence of states for the outliers. */
    private static final List<List<Integer>> ALL_STATES = createAllStates();

    /**
     * Num states
     */
    public static int DEFAULT_NUM_STATES = 3;

    /**
     * observation dim
     */
    public static int DEFAULT_OBSERVATION_DIM = 1;

    /**
     * Tests for class ContinuousDensityHiddenMarkovModelTest.
     * @param testName Name of the test.
     */
    public HiddenMarkovModelTest(
        String testName)
    {
        super(testName);
    }

    /**
     * Creates static CDHMM
     * @return
     * CDHMM
     */
    public static HiddenMarkovModel<Vector> staticCreateInstance()
    {
        int k = DEFAULT_NUM_STATES;
        int dim = DEFAULT_OBSERVATION_DIM;

        ArrayList<MultivariateGaussian.PDF> pdfs =
            new ArrayList<MultivariateGaussian.PDF>( k );

        Matrix C = MatrixFactory.getDefault().createIdentity(dim, dim).scale(
            0.1);
        for( int i = 0; i < k; i++ )
        {
            pdfs.add( new MultivariateGaussian.PDF(
                VectorFactory.getDefault().createVector( dim, i ), C.clone() ) );
        }

        Matrix A = MatrixFactory.getDefault().createMatrix(k, k);
        A.setElement(0, 0, 0.5);
        A.setElement(1, 0, 0.2 );
        A.setElement(2, 0, 0.3 );

        A.setElement(0, 1, 0.3 );
        A.setElement(1, 1, 0.5 );
        A.setElement(2, 1, 0.2 );

        A.setElement(0, 2, 0.3 );
        A.setElement(1, 2, 0.2 );
        A.setElement(2, 2, 0.5 );

        Vector pi = VectorFactory.getDefault().copyValues( 0.5, 0.25, 0.25 );

        return new HiddenMarkovModel<Vector>( pi, A, pdfs );

    }

    /**
     * Creates an instance.
     * @return
     * CDHMM
     */
    public HiddenMarkovModel<Vector> createInstance()
    {
        return staticCreateInstance();
    }


    /**
     * Tests the constructors of class ContinuousDensityHiddenMarkovModelTest.
     */
    @SuppressWarnings("unchecked")
    public void testConstructors()
    {
        System.out.println( "Constructors" );

        HiddenMarkovModel<Vector> hmm =
            new HiddenMarkovModel<Vector>();
        assertEquals( HiddenMarkovModel.DEFAULT_NUM_STATES, hmm.getNumStates() );
        assertNull( hmm.getEmissionFunctions() );

        int k = RANDOM.nextInt(10) + 10;
        hmm = new HiddenMarkovModel<Vector>( k );
        assertEquals( k, hmm.getNumStates() );
        assertNull( hmm.getEmissionFunctions() );

        HiddenMarkovModel<Vector> hmm2 = this.createInstance();

        hmm = new HiddenMarkovModel<Vector>(
            hmm2.getInitialProbability(),
            hmm2.getTransitionProbability(),
            hmm2.getEmissionFunctions() );

        assertSame( hmm2.getInitialProbability(), hmm.getInitialProbability() );
        assertSame( hmm2.getTransitionProbability(), hmm.getTransitionProbability() );
        assertSame( hmm2.getEmissionFunctions(), hmm.getEmissionFunctions() );        

    }

    /**
     * Test of computeObservationLikelihoods method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testComputeObservationLikelihoods()
    {
        System.out.println("computeObservationLikelihoods");
        HiddenMarkovModel<Vector> instance = this.createInstance();
        Vector observation = VectorFactory.getDefault().copyValues(1.0);
        Vector result = instance.computeObservationLikelihoods(observation);
        Vector expected = VectorFactory.getDefault().copyValues(
            0.008500366602520341, 1.26156626101008, 0.008500366602520341 );

        System.out.println( "Observation: " + observation );
        System.out.println( "Result: " + result );
        System.out.println( "Expected: " + expected );

        AssertUtil.assertEquals( expected, result, TOLERANCE );

    }

    /**
     * Test of computeForwardProbabilities method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testKnownValues()
    {
        System.out.println("computeForwardProbabilities");
        HiddenMarkovModel<Vector> instance = this.createInstance();
        ArrayList<Vector> observations = instance.sample(RANDOM, 10);
        ArrayList<Vector> b = instance.computeObservationLikelihoods(observations);
        boolean normalize = true;
        ArrayList<WeightedValue<Vector>> normalizedAlphas =
            instance.computeForwardProbabilities(b,normalize);
        double logLikelihood1 = 0.0;
        for( WeightedValue<Vector> a : normalizedAlphas )
        {
            logLikelihood1 -= Math.log(a.getWeight());
            System.out.println( a.getWeight() + ": " + a.getValue() );
            assertEquals( 1.0, a.getValue().norm1(), TOLERANCE );
        }

        normalize = false;
        ArrayList<WeightedValue<Vector>> unnormalizedAlphas =
            instance.computeForwardProbabilities(b,normalize);
        double logLikelihood2 = Math.log(
            unnormalizedAlphas.get(observations.size()-1).getValue().norm1() );
        assertEquals( logLikelihood1, logLikelihood2, TOLERANCE );

    }

    /**
     * Test of computeBackwardProbabilities method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testComputeBackwardProbabilities_ArrayList()
    {
        System.out.println("computeBackwardProbabilities");
        HiddenMarkovModel<Vector> instance = this.createInstance();
        ArrayList<Vector> observations = instance.sample(RANDOM, 10);
        ArrayList<Vector> bs = instance.computeObservationLikelihoods(observations);
        boolean normalize = true;
        ArrayList<WeightedValue<Vector>> alphas =
            instance.computeForwardProbabilities(bs, normalize);
        ArrayList<WeightedValue<Vector>> normalizedBetas =
            instance.computeBackwardProbabilities(bs, alphas);
        double logLikelihood1 = 0.0;
        for( WeightedValue<Vector> b : normalizedBetas )
        {
            logLikelihood1 -= Math.log(b.getWeight());
            System.out.println( b.getWeight() + ": " + b.getValue() );
//            assertEquals( 1.0, b.getValue().norm1(), TOLERANCE );
        }

        normalize = false;
        alphas = instance.computeForwardProbabilities(bs, normalize);
        ArrayList<WeightedValue<Vector>> unnormalizedBetas =
            instance.computeBackwardProbabilities(bs, alphas);
        Vector beta0 = unnormalizedBetas.get(0).getValue();
        double logLikelihood2 = Math.log(beta0.norm1());
//        assertEquals( logLikelihood1, logLikelihood2, TOLERANCE );

    }

    /**
     * Test of createUniformInitialProbability method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testCreateUniformInitialProbability()
    {
        System.out.println("createUniformInitialProbability");
        int numStates = RANDOM.nextInt(10) + 1;
        Vector result =
            HiddenMarkovModel.createUniformInitialProbability(numStates);
        double p = 1.0/numStates;
        assertEquals( numStates, result.getDimensionality() );
        for( int i = 0; i < numStates; i++ )
        {
            assertEquals( p, result.getElement(i) );
        }
        
    }

    /**
     * Test of createUniformTransitionProbability method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testCreateUniformTransitionProbability()
    {
        System.out.println("createUniformTransitionProbability");
        int numStates = RANDOM.nextInt(10) + 1;
        double p = 1.0/numStates;
        Matrix result =
            HiddenMarkovModel.createUniformTransitionProbability(numStates);
        assertEquals( numStates, result.getNumRows() );
        assertEquals( numStates, result.getNumColumns() );

        for( int j = 0; j < numStates; j++ )
        {
            for( int i = 0; i < numStates; i++ )
            {
                assertEquals( p, result.getElement(i, j) );
            }
        }

    }
 
    /**
     * Test of getNumStates method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testGetNumStates()
    {
        System.out.println("getNumStates");
        HiddenMarkovModel<Vector> instance = this.createInstance();
        assertEquals( DEFAULT_NUM_STATES, instance.getNumStates() );
    }

    /**
     * Test of toString method, of class ContinuousDensityHiddenMarkovModel.
     */
    @Override
    public void testToString()
    {
        System.out.println("toString");
        HiddenMarkovModel<Vector> instance = this.createInstance();
        String s = instance.toString();
        System.out.println( "toSring: " + s );
        assertNotNull( s );
    }

    /**
     * Test of getInitialProbability method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testGetInitialProbability()
    {
        System.out.println("getInitialProbability");
        HiddenMarkovModel<Vector> instance = this.createInstance();
        assertEquals( 1.0, instance.getInitialProbability().norm1(), TOLERANCE );
    }

    /**
     * Test of setInitialProbability method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testSetInitialProbability()
    {
        System.out.println("setInitialProbability");
        HiddenMarkovModel<Vector> instance = this.createInstance();

        Vector p = instance.getInitialProbability().clone();
        instance.setInitialProbability(p);
        assertSame( p, instance.getInitialProbability() );

        Vector p2 = p.scale(2.0);
        Vector p2clone = p2.clone();
        instance.setInitialProbability(p2);
        assertEquals( 1.0, instance.getInitialProbability().norm1() );
        assertFalse( p2.equals( p2clone ) );
        assertEquals( p2, p2clone.scale(1.0/p2clone.norm1() ) );

        p.setElement(0, -1.0);
        assertThrows( Exception.class,
            () -> instance.setInitialProbability(p) );

        assertThrows( Exception.class,
            () -> instance.setInitialProbability(null) );

    }

    /**
     * Test of getTransitionProbability method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testGetTransitionProbability()
    {
        System.out.println("getTransitionProbability");
        HiddenMarkovModel<Vector> instance = this.createInstance();
        for( int j = 0; j < instance.getNumStates(); j++ )
        {
            assertEquals( 1.0, instance.getTransitionProbability().getColumn(j).norm1(), TOLERANCE );
        }
    }

    /**
     * Test of setTransitionProbability method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testSetTransitionProbability()
    {
        System.out.println("setTransitionProbability");
        HiddenMarkovModel<Vector> instance = this.createInstance();

        Matrix A = instance.getTransitionProbability();
        Matrix A2 = A.scale(2.0);
        Matrix A2clone = A2.clone();
        instance.setTransitionProbability(A2);
        for( int j = 0; j < instance.getNumStates(); j++ )
        {
            Vector Aj = instance.getTransitionProbability().getColumn(j);
            Vector A2clonej = A2clone.getColumn(j);
            assertFalse( Aj.equals(A2clonej) );
            assertEquals( Aj, A2clonej.scale(1.0/A2clonej.norm1() ) );
        }

        A2.setElement(0, 0, -1.0);
        assertThrows( Exception.class,
            () -> instance.setTransitionProbability(A2) );

        assertThrows( Exception.class,
            () -> instance.setTransitionProbability(null) );

    }

    /**
     * Test of getEmissionFunctions method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testGetEmissionFunctions()
    {
        System.out.println("getEmissionFunctions");
        HiddenMarkovModel<Vector> instance = this.createInstance();
        assertEquals( instance.getNumStates(), instance.getEmissionFunctions().size() );
    }

    /**
     * Test of setEmissionFunctions method, of class ContinuousDensityHiddenMarkovModel.
     */
    public void testSetEmissionFunctions()
    {
        System.out.println("setEmissionFunctions");
        HiddenMarkovModel<Vector> instance = this.createInstance();
        Collection<? extends ComputableDistribution<Vector>> emissionFunctions =
            instance.getEmissionFunctions();
        assertNotNull( emissionFunctions );
        instance.setEmissionFunctions(null);
        assertNull( instance.getEmissionFunctions() );
        instance.setEmissionFunctions(emissionFunctions);
        assertSame( emissionFunctions, instance.getEmissionFunctions() );
    }

    /**
     * Tests getSteadyStateDistribution
     */
    public void testGetSteadyStateDistribution()
    {
        System.out.println( "getSteadyStateDistribution" );

        HiddenMarkovModel<Vector> instance = this.createInstance();

        Vector phat = instance.getSteadyStateDistribution();

        EigenDecompositionRightMTJ evd = EigenDecompositionRightMTJ.create(
            (DenseMatrix) instance.getTransitionProbability() );

        Vector p = evd.getEigenVectorsRealPart().getColumn(0);
        // We do the manual sum (instead of norm1) in case the EVD found
        // the negative of the eigenvector.
        double sum = 0.0;
        for( int i = 0; i < p.getDimensionality(); i++ )
        {
            sum += p.getElement(i);
        }
        p.scaleEquals( 1.0/sum );

        System.out.println( "P: " + p );
        System.out.println( "Phat: " + phat );
        AssertUtil.assertEquals( p, phat, TOLERANCE );

    }

    /*
    @Override
    public void testGetMean()
    {
        System.out.println( "getMean" );
        
        int temp = NUM_SAMPLES;
        NUM_SAMPLES = 10000;
        double tt = TOLERANCE;
        TOLERANCE = 1e-2;
        HiddenMarkovModel<Vector> instance = this.createInstance();
        Collection<Vector> samples = instance.sample(RANDOM, NUM_SAMPLES);
        Vector sampleMean = MultivariateStatisticsUtil.computeMean(samples);
        Vector result = instance.getMean();
        if( !result.equals( sampleMean, TOLERANCE ) )
        {
            assertEquals( result, sampleMean );
        }

        HiddenMarkovModel<Double> hmm2 = new HiddenMarkovModel<Double>();
        int k = hmm2.getNumStates();
        ArrayList<UnivariateGaussian.PDF> pdfs =
            new ArrayList<UnivariateGaussian.PDF>( k );
        for( int i = 0; i < k; i++ )
        {
            UnivariateGaussian.PDF f = new UnivariateGaussian.PDF(
                RANDOM.nextGaussian(), RANDOM.nextDouble() );
            pdfs.add( f );
        }
        hmm2.setEmissionFunctions(pdfs);

        Collection<Double> samples2 = hmm2.sample(RANDOM, NUM_SAMPLES );
        Double sampleMean2 = UnivariateStatisticsUtil.computeMean(samples2);
        Double result2 = hmm2.getMean();
        assertEquals( result2, sampleMean2, TOLERANCE );

        TOLERANCE = tt;
        NUM_SAMPLES = temp;

        HiddenMarkovModel<String> hmm3 = new HiddenMarkovModel<String>();
        k = hmm3.getNumStates();
        ArrayList<DefaultDataDistribution.PMF<String>> sf =
            new ArrayList<DefaultDataDistribution.PMF<String>>( k );
        for( int i = 0; i < k; i++ )
        {
            DefaultDataDistribution.PMF<String> f = new DefaultDataDistribution.PMF<String>();
            f.add( "a" );
            sf.add( f );
        }
        hmm3.setEmissionFunctions(sf);
        assertThrows( Exception.class, () -> hmm3.getMean() );

    }
     */
    
    /**
     * viterbi
     */
    public void testViterbi()
    {
        System.out.println( "viterbi" );

        HiddenMarkovModel<Vector> instance = this.createInstance();
        Collection<Vector> samples = instance.sample(RANDOM, 10);
        ArrayList<Integer> states = instance.viterbi(samples);
        assertEquals( samples.size(), states.size() );
        for( Integer state : states )
        {
            System.out.print( state + "->" );
            assertTrue( 0 <= state );
            assertTrue( state < instance.getNumStates() );
        }

        System.out.println( " Done" );

        double all = instance.computeObservationLogLikelihood(samples);
        double ml = instance.computeObservationLogLikelihood(samples, states);
        System.out.println( "All sequences: " + all );
        System.out.println( "ML  sequence:  " + ml );
        assertTrue( ml <= all );
        assertEquals( -13.051414871301235, ml, TOLERANCE );

    }

    /**
     * createRandom
     */
    public void testCreateRandom()
    {
        System.out.println( "createRandom" );

        Collection<String> data = Arrays.asList( "a", "b", "c", "d", "a" );
        DefaultDataDistribution.WeightedEstimator<String> learner =
            new DefaultDataDistribution.WeightedEstimator<String>();
        HiddenMarkovModel<String> hmm = HiddenMarkovModel.createRandom(
            5, learner, data, RANDOM );
        System.out.println( "HMM:\n" + hmm );


        BinomialDistribution distribution =
            new BinomialDistribution( 10, RANDOM.nextDouble() );
        HiddenMarkovModel<Number> hmm2 = HiddenMarkovModel.createRandom(
            4, distribution, RANDOM );
        System.out.println( "HMM2:\n" + hmm2 );

    }

    /**
     * Tests constructor and computeObservationLogLikelihood of class
     * HiddenMarkovModel with sizes that do not match.
     */
    public void testWrongSizes()
    {
        final HiddenMarkovModel<Vector> hmm = this.createInstance();
        final int k = hmm.getNumStates();
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            new HiddenMarkovModel<Vector>(hmm.getInitialProbability(),
                hmm.getTransitionProbability(),
                new ArrayList<>(hmm.getEmissionFunctions())
                    .subList(0, k - 1)));
        assertEquals("emissionFunctions must have size " + k + " (was "
            + (k - 1) + ").", error.getMessage());
        error = assertThrows(IllegalArgumentException.class, () ->
            hmm.computeObservationLogLikelihood(
                hmm.sample(RANDOM, 3), Arrays.asList(0, 0)));
        assertEquals("observations and states must have the same size"
            + " (3 != 2).", error.getMessage());
    }

    /**
     * Tests that sampling works for the smallest and largest random numbers,
     * and never picks a state with a probability of zero.
     */
    public void testSampleExtremeRandom()
    {
        // The first state is impossible.
        final HiddenMarkovModel<String> zeroFirst = createStringModel(
            VectorFactory.getDefault().copyValues(0.0, 1.0),
            MatrixFactory.getDefault().copyArray(
                new double[][] {{0.0, 0.0}, {1.0, 1.0}}));
        assertEquals(Arrays.asList("1", "1", "1"),
            zeroFirst.sample(RandomUtil.createFixedDouble(0.0), 3));

        // Subtracting the probabilities of nine equally likely states from the
        // largest random number leaves a tiny bit more than zero because of
        // rounding.
        final int k = 9;
        final HiddenMarkovModel<String> uniform = createStringModel(
            VectorFactory.getDefault().createVector(k, 1.0 / k),
            MatrixFactory.getDefault().createMatrix(k, k, 1.0 / k));
        assertEquals(Arrays.asList("8", "8", "8"),
            uniform.sample(
                RandomUtil.createFixedDouble(Math.nextDown(1.0)), 3));
    }

    /**
     * Tests computeObservationLogLikelihood with observations that no state
     * could give.
     */
    public void testImpossibleObservationLogLikelihood()
    {
        final HiddenMarkovModel<String> instance = createStringModel(
            VectorFactory.getDefault().createVector(2, 0.5),
            MatrixFactory.getDefault().createMatrix(2, 2, 0.5));
        assertEquals(2.0 * Math.log(0.5), instance
            .computeObservationLogLikelihood(Arrays.asList("0", "1")), 1e-14);
        assertEquals(Double.NEGATIVE_INFINITY, instance
            .computeObservationLogLikelihood(Arrays.asList("0", "x")));
        assertEquals(Double.NEGATIVE_INFINITY, instance
            .computeObservationLogLikelihood(Arrays.asList("x", "0")));
        assertEquals(Double.NEGATIVE_INFINITY, instance
            .computeObservationLogLikelihood(Arrays.asList("0", "x", "1")));
    }

    /**
     * Tests computeObservationLogLikelihood with observations whose
     * likelihoods are too small for a double.
     */
    public void testOutlierLogLikelihood()
    {
        // The two states are the same, so this is the same as one Gaussian.
        final HiddenMarkovModel<Double> same = createGaussianModel(
            VectorFactory.getDefault().createVector(2, 0.5),
            MatrixFactory.getDefault().createMatrix(2, 2, 0.5), 0.0, 0.0);
        for (double outlier : new double[] {38.0, 39.0, 1000.0})
        {
            assertEquals(-outlier * outlier / 2.0 - Math.log(2.0 * Math.PI),
                same.computeObservationLogLikelihood(
                    Arrays.asList(outlier, 0.0)), 1e-9);
        }

        // Add up the likelihood of every sequence of states.
        final HiddenMarkovModel<Double> forward = createForwardModel();
        final double[] logLikelihoods = new double[ALL_STATES.size()];
        for (int i = 0; i < logLikelihoods.length; i++)
        {
            logLikelihoods[i] = forward.computeObservationLogLikelihood(
                OUTLIERS, ALL_STATES.get(i));
        }
        assertEquals(MathUtil.logSumExp(logLikelihoods),
            forward.computeObservationLogLikelihood(OUTLIERS), 1e-9);
    }

    /**
     * Tests that the log likelihood of several sequences is the sum of the log
     * likelihoods of each one.
     */
    public void testComputeMultipleObservationLogLikelihood()
    {
        final HiddenMarkovModel<Vector> instance = this.createInstance();
        final List<List<Vector>> sequences = new ArrayList<>();
        double expected = 0.0;
        for (int length = 1; length <= 5; length++)
        {
            final List<Vector> sequence = instance.sample(RANDOM, length);
            sequences.add(sequence);
            expected += instance.computeObservationLogLikelihood(sequence);
        }
        assertEquals(expected,
            instance.computeMultipleObservationLogLikelihood(sequences),
            1e-10);
    }

    /**
     * Tests that viterbi finds the most likely sequence of states when there
     * are observations whose likelihoods are too small for a double.
     */
    public void testOutlierViterbi()
    {
        final HiddenMarkovModel<Double> forward = createForwardModel();
        List<Integer> expected = null;
        double best = Double.NEGATIVE_INFINITY;
        for (List<Integer> states : ALL_STATES)
        {
            final double logLikelihood =
                forward.computeObservationLogLikelihood(OUTLIERS, states);
            if (logLikelihood > best)
            {
                best = logLikelihood;
                expected = states;
            }
        }
        assertEquals(expected, forward.viterbi(OUTLIERS));
        assertEquals(expected,
            new ParallelHiddenMarkovModel<>(forward).viterbi(OUTLIERS));

        final HiddenMarkovModel<Double> uniform = createGaussianModel(
            VectorFactory.getDefault().createVector(2, 0.5),
            MatrixFactory.getDefault().createMatrix(2, 2, 0.5), 0.0, 5.0);
        assertEquals(Arrays.asList(0, 1, 1),
            uniform.viterbi(Arrays.asList(0.0, 60.0, 5.0)));

        // No answer is right for an impossible sequence, but it gives one.
        assertEquals(3, createStringModel(
            VectorFactory.getDefault().createVector(2, 0.5),
            MatrixFactory.getDefault().createMatrix(2, 2, 0.5))
            .viterbi(Arrays.asList("0", "x", "1")).size());
    }

    /**
     * Tests stateBeliefs with an observation whose likelihoods are too small
     * for a double.
     */
    public void testOutlierStateBeliefs()
    {
        final HiddenMarkovModel<Double> instance = createGaussianModel(
            VectorFactory.getDefault().createVector(2, 0.5),
            MatrixFactory.getDefault().createMatrix(2, 2, 0.5), 0.0, 1.0);

        // The log of the ratio of the likelihoods is x - 0.5.
        final List<Double> observations = Arrays.asList(0.0, 60.0, -60.0, 1.0);
        final ArrayList<Vector> beliefs = instance.stateBeliefs(observations);
        assertEquals(observations.size(), beliefs.size());
        for (int i = 0; i < beliefs.size(); i++)
        {
            final double expected =
                1.0 / (1.0 + Math.exp(0.5 - observations.get(i)));
            assertEquals(1.0 - expected, beliefs.get(i).getElement(0), 1e-14);
            assertEquals(expected, beliefs.get(i).getElement(1), 1e-14);
        }
    }

    /**
     * Creates a model with two states that can never go back to the first one,
     * so the states that look impossible have to be remembered.
     *
     * @return
     *      The model.
     */
    private static HiddenMarkovModel<Double> createForwardModel()
    {
        return createGaussianModel(
            VectorFactory.getDefault().copyValues(0.75, 0.25),
            MatrixFactory.getDefault().copyArray(
                new double[][] {{0.5, 0.0}, {0.5, 1.0}}), 0.0, 100.0);
    }

    /**
     * Creates every sequence of two states with the same length as the
     * outliers.
     *
     * @return
     *      The sequences.
     */
    private static List<List<Integer>> createAllStates()
    {
        final List<List<Integer>> result = new ArrayList<>();
        for (int i = 0; i < (1 << OUTLIERS.size()); i++)
        {
            final List<Integer> states = new ArrayList<>();
            for (int n = 0; n < OUTLIERS.size(); n++)
            {
                states.add((i >> n) & 1);
            }
            result.add(states);
        }
        return result;
    }

    /**
     * Creates a model where each state emits a Gaussian with a variance of 1.
     *
     * @param   initialProbability
     *      The initial probability of each state.
     * @param   transitionProbability
     *      The transition probabilities.
     * @param   means
     *      The mean for each state.
     * @return
     *      The model.
     */
    private static HiddenMarkovModel<Double> createGaussianModel(
        final Vector initialProbability,
        final Matrix transitionProbability,
        final double... means)
    {
        final ArrayList<UnivariateGaussian> emissions = new ArrayList<>();
        for (double mean : means)
        {
            emissions.add(new UnivariateGaussian(mean, 1.0));
        }
        return new HiddenMarkovModel<>(
            initialProbability, transitionProbability, emissions);
    }

    /**
     * Creates a model where each state only emits its own index.
     *
     * @param   initialProbability
     *      The initial probability of each state.
     * @param   transitionProbability
     *      The transition probabilities.
     * @return
     *      The model.
     */
    private static HiddenMarkovModel<String> createStringModel(
        final Vector initialProbability,
        final Matrix transitionProbability)
    {
        final ArrayList<DefaultDataDistribution<String>> emissions =
            new ArrayList<>();
        for (int i = 0; i < initialProbability.getDimensionality(); i++)
        {
            emissions.add(new DefaultDataDistribution<>(
                Arrays.asList(String.valueOf(i))));
        }
        return new HiddenMarkovModel<>(
            initialProbability, transitionProbability, emissions);
    }
}
