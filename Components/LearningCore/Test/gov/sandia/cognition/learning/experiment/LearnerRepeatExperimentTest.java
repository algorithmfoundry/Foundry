/*
 * File:                LearnerRepeatExperimentTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry Learning Core
 * 
 * Copyright March 14, 2011, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 */

package gov.sandia.cognition.learning.experiment;

import gov.sandia.cognition.learning.algorithm.baseline.ConstantLearner;
import gov.sandia.cognition.learning.data.DefaultPartitionedDataset;
import gov.sandia.cognition.learning.function.ConstantEvaluator;
import java.util.List;
import java.util.Random;
import gov.sandia.cognition.learning.algorithm.perceptron.Perceptron;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.performance.MeanZeroOneErrorEvaluator;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.statistics.method.ConfidenceInterval;
import gov.sandia.cognition.statistics.method.StudentTConfidence;
import gov.sandia.cognition.learning.algorithm.ensemble.BinaryBaggingLearner;
import gov.sandia.cognition.learning.data.PartitionedDataset;
import gov.sandia.cognition.learning.data.RandomDataPartitioner;
import gov.sandia.cognition.math.UnivariateStatisticsUtil;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for LearnerRepeatExperiment.
 *
 * @author  Justin Basilico
 * @since   3.1.1
 */
public class LearnerRepeatExperimentTest
{
    
    /** Random number generator. */
    protected Random random = new Random(211);
    
    /**
     * Creates a new test.
     */
    public LearnerRepeatExperimentTest()
    {
    }

    /**
     * Test of constructors of class LearnerRepeatExperiment.
     */
    @Test
    public void testConstructors()
    {
        int numTrials = LearnerRepeatExperiment.DEFAULT_NUM_TRIALS;
        LearnerRepeatExperiment
            <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, ? extends Boolean>, Double, ConfidenceInterval>
            instance = new LearnerRepeatExperiment<InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, ? extends Boolean>, Double, ConfidenceInterval>();
        assertEquals(numTrials, instance.getNumTrials());
        assertNull(instance.getPerformanceEvaluator());
        assertNull(instance.getSummarizer());

        numTrials = 211;
        MeanZeroOneErrorEvaluator<Vector, Boolean> measure = new MeanZeroOneErrorEvaluator<Vector, Boolean>();
        StudentTConfidence.Summary summarizer = new StudentTConfidence.Summary(0.95);
        instance = new LearnerRepeatExperiment
            <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, ? extends Boolean>, Double, ConfidenceInterval>(
            numTrials, measure, summarizer);
        assertEquals(numTrials, instance.getNumTrials());
        assertSame(measure, instance.getPerformanceEvaluator());
        assertSame(summarizer, instance.getSummarizer());
    }

    /**
     * Test of evaluatePerformance method, of class LearnerRepeatExperiment.
     */
    @Test
    public void testEvaluatePerformance()
    {
        int numTrials = 15;

        MeanZeroOneErrorEvaluator<Vector, Boolean> measure =
            new MeanZeroOneErrorEvaluator<Vector, Boolean>();
        StudentTConfidence.Summary summarizer = new StudentTConfidence.Summary(0.95);

        LearnerRepeatExperiment<InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, ? extends Boolean>, Double, ConfidenceInterval>
            instance = new LearnerRepeatExperiment<InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, ? extends Boolean>, Double, ConfidenceInterval>(
                numTrials, measure, summarizer);


        Vector2[] positives = new Vector2[]
        {
            new Vector2(1.00,  1.00),
            new Vector2(1.00,  3.00),
            new Vector2(0.25,  4.00),
            new Vector2(2.00,  1.00),
            new Vector2(5.00, -3.00)
        };

        Vector2[] negatives = new Vector2[]
        {
            new Vector2(2.00,  3.00),
            new Vector2(2.00,  4.00),
            new Vector2(3.00,  2.00),
            new Vector2(4.25,  3.75),
            new Vector2(4.00,  7.00),
            new Vector2(7.00,  4.00)
        };

        ArrayList<InputOutputPair<Vector, Boolean>> examples =
            new ArrayList<InputOutputPair<Vector, Boolean>>();
        examples.addAll(DefaultInputOutputPair.labelCollection(
            Arrays.asList(positives), true));
        examples.addAll(DefaultInputOutputPair.labelCollection(
            Arrays.asList(negatives), false));

        PartitionedDataset<InputOutputPair<Vector, Boolean>> dataset =
            RandomDataPartitioner.createPartition(
            examples, 0.5, random);

        BinaryBaggingLearner<Vector> learner = new BinaryBaggingLearner<Vector>(
            new Perceptron(), 10, random);

        ConfidenceInterval result = instance.evaluatePerformance(learner, dataset);
        assertSame(learner, instance.getLearner());
        assertNotNull(result);
        
        assertTrue(result.getCentralValue() > 0.0);
        assertEquals(UnivariateStatisticsUtil.computeMean(instance.getStatistics()),
            result.getCentralValue(), 1e-10);

        assertEquals(numTrials, instance.getNumTrials());
        assertEquals(numTrials, instance.getStatistics().size());
        assertSame(result, instance.getSummary());
    }

    /**
     * Test of getLearner method, of class LearnerRepeatExperiment.
     */
    @Test
    public void testGetLearner()
    {
        final LearnerRepeatExperiment<InputOutputPair<Vector, Boolean>,
            Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance = new LearnerRepeatExperiment<>(2,
                new MeanZeroOneErrorEvaluator<Vector, Boolean>(),
                new StudentTConfidence.Summary(0.95));
        assertNull(instance.getLearner());

        final List<InputOutputPair<Vector, Boolean>> examples = Arrays.asList(
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), true),
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), true),
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), false));
        final ConstantLearner<Evaluator<? super Vector, Boolean>> learner =
            new ConstantLearner<>(new ConstantEvaluator<Boolean>(true));
        instance.evaluatePerformance(
            learner, new DefaultPartitionedDataset<>(examples, examples));
        assertSame(learner, instance.getLearner());
    }

    /**
     * Test of getStatistics method, of class LearnerRepeatExperiment.
     */
    @Test
    public void testGetStatistics()
    {
        final LearnerRepeatExperiment<InputOutputPair<Vector, Boolean>,
            Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance = new LearnerRepeatExperiment<>(2,
                new MeanZeroOneErrorEvaluator<Vector, Boolean>(),
                new StudentTConfidence.Summary(0.95));
        assertNull(instance.getStatistics());

        // Always answering true is only wrong for one of the three examples.
        final List<InputOutputPair<Vector, Boolean>> examples = Arrays.asList(
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), true),
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), true),
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), false));
        final ConstantLearner<Evaluator<? super Vector, Boolean>> learner =
            new ConstantLearner<>(new ConstantEvaluator<Boolean>(true));
        instance.evaluatePerformance(
            learner, new DefaultPartitionedDataset<>(examples, examples));
        assertEquals(
            Arrays.asList(1.0 / 3.0, 1.0 / 3.0), instance.getStatistics());
    }

    /**
     * Test of getSummary method, of class LearnerRepeatExperiment.
     */
    @Test
    public void testGetSummary()
    {
        final LearnerRepeatExperiment<InputOutputPair<Vector, Boolean>,
            Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance = new LearnerRepeatExperiment<>(2,
                new MeanZeroOneErrorEvaluator<Vector, Boolean>(),
                new StudentTConfidence.Summary(0.95));
        assertNull(instance.getSummary());

        final List<InputOutputPair<Vector, Boolean>> examples = Arrays.asList(
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), true),
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), true),
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), false));
        final ConstantLearner<Evaluator<? super Vector, Boolean>> learner =
            new ConstantLearner<>(new ConstantEvaluator<Boolean>(true));
        final ConfidenceInterval result = instance.evaluatePerformance(
            learner, new DefaultPartitionedDataset<>(examples, examples));
        assertSame(result, instance.getSummary());
        assertEquals(1.0 / 3.0, result.getCentralValue(), 1e-10);
    }

    /**
     * Test of getPerformanceEvaluator method, of class LearnerRepeatExperiment.
     */
    @Test
    public void testGetPerformanceEvaluator()
    {
        this.testSetPerformanceEvaluator();
    }

    /**
     * Test of setPerformanceEvaluator method, of class LearnerRepeatExperiment.
     */
    @Test
    public void testSetPerformanceEvaluator()
    {
        LearnerRepeatExperiment<InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, ? extends Boolean>, Double, ConfidenceInterval>
            instance = new LearnerRepeatExperiment<InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, ? extends Boolean>, Double, ConfidenceInterval>();
        assertNull(instance.getPerformanceEvaluator());

        MeanZeroOneErrorEvaluator<Vector, Boolean> measure = new MeanZeroOneErrorEvaluator<Vector, Boolean>();
        instance.setPerformanceEvaluator(measure);
        assertSame(measure, instance.getPerformanceEvaluator());

        instance.setPerformanceEvaluator(null);
        assertNull(instance.getPerformanceEvaluator());
    }

    /**
     * Test of getSummarizer method, of class LearnerRepeatExperiment.
     */
    @Test
    public void testGetSummarizer()
    {
        this.testSetSummarizer();
    }

    /**
     * Test of setSummarizer method, of class LearnerRepeatExperiment.
     */
    @Test
    public void testSetSummarizer()
    {
        LearnerRepeatExperiment
            <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance = new LearnerRepeatExperiment<InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>();
        assertNull(instance.getSummarizer());

        StudentTConfidence.Summary summarizer = new StudentTConfidence.Summary(0.95);
        instance.setSummarizer(summarizer);
        assertSame(summarizer, instance.getSummarizer());

        instance.setSummarizer(null);
        assertNull(instance.getSummarizer());
    }

    /**
     * Test of getNumTrials method, of class LearnerRepeatExperiment.
     */
    @Test
    public void testGetNumTrials()
    {
        this.testSetNumTrials();
    }

    /**
     * Test of setNumTrials method, of class LearnerRepeatExperiment.
     */
    @Test
    public void testSetNumTrials()
    {
        LearnerRepeatExperiment
            <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance = new LearnerRepeatExperiment<>();
        PropertyChecker.checkGetSet(instance::getNumTrials,
            instance::setNumTrials,
            LearnerRepeatExperiment.DEFAULT_NUM_TRIALS,
            Arrays.asList(1, 2, 7),
            Arrays.asList(0, -1, -2, -(1 + random.nextInt(1000))));
    }

}