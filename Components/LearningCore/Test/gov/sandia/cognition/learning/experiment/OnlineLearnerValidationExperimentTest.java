/*
 * File:                IncrementalLearnerValidationExperimentTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright June 10, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 *
 */

package gov.sandia.cognition.learning.experiment;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.algorithm.IncrementalLearner;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.ConstantEvaluator;
import gov.sandia.cognition.learning.performance.MeanZeroOneErrorEvaluator;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.statistics.method.ConfidenceInterval;
import gov.sandia.cognition.statistics.method.StudentTConfidence;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import junit.framework.TestCase;

/**
 * Unit tests for class IncrementalLearnerValidationExperiment.
 *
 * @author Justin Basilico
 * @since  3.0
 */
public class OnlineLearnerValidationExperimentTest
    extends TestCase
{
    /**
     * Creates a new test.
     *
     * @param   testName The test name.
     */
    public OnlineLearnerValidationExperimentTest(
        String testName)
    {
        super(testName);
    }

    /**
     * Test of constructors of class IncrementalLearnerValidationExperiment.
     */
    public void testConstructors()
    {
        OnlineLearnerValidationExperiment
            <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance = new OnlineLearnerValidationExperiment
                <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>();
        assertNull(instance.getPerformanceEvaluator());
        assertNull(instance.getSummarizer());

        MeanZeroOneErrorEvaluator<Vector, Boolean> measure = new MeanZeroOneErrorEvaluator<Vector, Boolean>();
        StudentTConfidence.Summary summarizer = new StudentTConfidence.Summary(0.95);
        instance = new OnlineLearnerValidationExperiment
            <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>(
            measure, summarizer);
        assertSame(measure, instance.getPerformanceEvaluator());
        assertSame(summarizer, instance.getSummarizer());
    }

    /**
     * Test of evaluatePerformance method, of class IncrementalLearnerValidationExperiment.
     */
    public void testEvaluatePerformance()
    {
        MeanZeroOneErrorEvaluator<Vector, Boolean> measure =
            new MeanZeroOneErrorEvaluator<Vector, Boolean>();
        StudentTConfidence.Summary summarizer = new StudentTConfidence.Summary(0.95);

        OnlineLearnerValidationExperiment
            <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance = new OnlineLearnerValidationExperiment
                <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>(
                measure, summarizer);


        Vector[] positives = new Vector[]
        {
            new Vector2(1.00,  1.00),
            new Vector2(1.00,  3.00),
            new Vector2(0.25,  4.00),
            new Vector2(2.00,  1.00),
            new Vector2(5.00, -3.00)
        };

        Vector[] negatives = new Vector[]
        {
            new Vector2(2.00,  3.00),
            new Vector2(2.00,  4.00),
            new Vector2(3.00,  2.00),
            new Vector2(4.25,  3.75),
            new Vector2(4.00,  7.00),
            new Vector2(7.00,  4.00)
        };

        ArrayList<DefaultInputOutputPair<Vector, Boolean>> examples =
            new ArrayList<DefaultInputOutputPair<Vector, Boolean>>();
        examples.addAll(DefaultInputOutputPair.labelCollection(
            Arrays.asList(positives), true));
        examples.addAll(DefaultInputOutputPair.labelCollection(
            Arrays.asList(negatives), false));

        DummyOnlineLearner<Vector, Boolean> learner =
            new DummyOnlineLearner<Vector, Boolean>(
                new ConstantEvaluator<Boolean>(false));

        ConfidenceInterval result = instance.evaluatePerformance(learner, examples);

        assertNotNull(result);
        assertEquals((double) positives.length / examples.size(), result.getCentralValue());

        assertEquals(examples.size(), instance.getNumTrials());
        assertEquals(examples.size(), instance.getStatistics().size());
        assertSame(result, instance.getSummary());

        assertEquals(examples.size(), learner.updateCallCount);
    }

    /**
     * Test of getPerformanceEvaluator method, of class IncrementalLearnerValidationExperiment.
     */
    public void testGetPerformanceEvaluator()
    {
        this.testSetPerformanceEvaluator();
    }

    /**
     * Test of setPerformanceEvaluator method, of class IncrementalLearnerValidationExperiment.
     */
    public void testSetPerformanceEvaluator()
    {
        OnlineLearnerValidationExperiment
            <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance = new OnlineLearnerValidationExperiment
                <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>();

        assertNull(instance.getPerformanceEvaluator());

        MeanZeroOneErrorEvaluator<Vector, Boolean> measure = new MeanZeroOneErrorEvaluator<Vector, Boolean>();
        instance.setPerformanceEvaluator(measure);
        assertSame(measure, instance.getPerformanceEvaluator());

        instance.setPerformanceEvaluator(null);
        assertNull(instance.getPerformanceEvaluator());
    }

    /**
     * Test of getSummarizer method, of class IncrementalLearnerValidationExperiment.
     */
    public void testGetSummarizer()
    {
        this.testSetSummarizer();
    }

    /**
     * Test of setSummarizer method, of class IncrementalLearnerValidationExperiment.
     */
    public void testSetSummarizer()
    {
        OnlineLearnerValidationExperiment
            <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance = new OnlineLearnerValidationExperiment
                <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>();

        assertNull(instance.getSummarizer());

        StudentTConfidence.Summary summarizer = new StudentTConfidence.Summary(0.95);
        instance.setSummarizer(summarizer);
        assertSame(summarizer, instance.getSummarizer());

        instance.setSummarizer(null);
        assertNull(instance.getSummarizer());
    }

    /**
     * Test of getNumTrials method, of class IncrementalLearnerValidationExperiment.
     */
    public void testGetNumTrials()
    {
        OnlineLearnerValidationExperiment
            <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance = new OnlineLearnerValidationExperiment
                <InputOutputPair<Vector, Boolean>, Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>();
                assertEquals(-1, instance.getNumTrials());
    }

    /**
     * Test of getStatistics method, of class IncrementalLearnerValidationExperiment.
     */
    public void testGetStatistics()
    {
        final OnlineLearnerValidationExperiment<
            InputOutputPair<Vector, Boolean>,
            Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance =
                new OnlineLearnerValidationExperiment<>(
                    new MeanZeroOneErrorEvaluator<Vector, Boolean>(),
                    new StudentTConfidence.Summary(0.95));
        assertNull(instance.getStatistics());

        // Always answering true is only wrong for the last example.
        final List<InputOutputPair<Vector, Boolean>> examples = Arrays.asList(
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), true),
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), true),
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), false));
        final DummyOnlineLearner<Vector, Boolean> learner =
            new DummyOnlineLearner<>(new ConstantEvaluator<Boolean>(true));
        instance.evaluatePerformance(learner, examples);
        assertEquals(Arrays.asList(0.0, 0.0, 1.0), instance.getStatistics());
    }

    /**
     * Test of getSummary method, of class IncrementalLearnerValidationExperiment.
     */
    public void testGetSummary()
    {
        final OnlineLearnerValidationExperiment<
            InputOutputPair<Vector, Boolean>,
            Evaluator<? super Vector, Boolean>, Double, ConfidenceInterval>
            instance =
                new OnlineLearnerValidationExperiment<>(
                    new MeanZeroOneErrorEvaluator<Vector, Boolean>(),
                    new StudentTConfidence.Summary(0.95));
        assertNull(instance.getSummary());

        final List<InputOutputPair<Vector, Boolean>> examples = Arrays.asList(
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), true),
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), true),
            new DefaultInputOutputPair<Vector, Boolean>(new Vector2(), false));
        final DummyOnlineLearner<Vector, Boolean> learner =
            new DummyOnlineLearner<>(new ConstantEvaluator<Boolean>(true));
        final ConfidenceInterval result =
            instance.evaluatePerformance(learner, examples);
        assertSame(result, instance.getSummary());
        assertEquals(1.0 / 3.0, result.getCentralValue(), 1e-10);
    }

    /**
     * A dummy test class of an online learner for the unit test.
     *
     * @param   <InputType>
     *      The input data type.
     * @param   <OutputType>
     *      The output data type.
     */
    private static class DummyOnlineLearner<InputType, OutputType>
        extends AbstractCloneableSerializable
        implements IncrementalLearner<Object, Evaluator<? super InputType, OutputType>>
    {
        /** The result that is returned by the online learner. */
        protected Evaluator<? super InputType, OutputType> evaluator;

        /** Counts the number of times update is called. */
        protected int updateCallCount;

        /**
         * Creates a new {@code DummyOnlineEvaluator}.
         *
         * @param   evaluator
         *      The evaluator to return.
         */
        public DummyOnlineLearner(
            final Evaluator<? super InputType, OutputType> evaluator)
        {
            super();
            this.evaluator = evaluator;
        }
        
        public Evaluator<? super InputType, OutputType> createInitialLearnedObject()
        {
            return evaluator;
        }

        public void update(
            Evaluator<? super InputType, OutputType> target,
            Object data)
        {
            this.updateCallCount++;
        }

        public void update(
            final Evaluator<? super InputType, OutputType> target,
            final Iterable<? extends Object> data)
        {
            throw new UnsupportedOperationException(
                "Update with an iterable should not be called.");
        }

    }

}
