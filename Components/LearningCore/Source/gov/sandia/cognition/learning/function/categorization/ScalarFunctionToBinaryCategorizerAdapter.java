/*
 * File:                ScalarFunctionToBinaryCategorizer.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright April 07, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 * See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.learning.function.categorization;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.algorithm.AbstractBatchLearnerContainer;
import gov.sandia.cognition.learning.algorithm.BatchLearner;
import gov.sandia.cognition.learning.algorithm.SupervisedBatchLearner;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.util.ObjectUtil;
import java.util.Collection;

/**
 * Adapts a scalar function to be a categorizer using a threshold.
 * 
 * @param <InputType> Input to the discriminant function.
 * @author  Justin Basilico
 * @since   3.0
 */
public class ScalarFunctionToBinaryCategorizerAdapter<InputType>
    extends AbstractThresholdBinaryCategorizer<InputType>
{

    /** The scalar evaluator. */
    protected Evaluator<? super InputType, Double> evaluator;

    /**
     * Creates a new {@code ScalarFunctionToBinaryCategorizerAdapter}.
     */
    public ScalarFunctionToBinaryCategorizerAdapter()
    {
        this(null);
    }

    /**
     * Creates a new {@code ScalarFunctionToBinaryCategorizerAdapter} with the
     * given evaluator and a default threshold of 0.0.
     *
     * @param   evaluator
     *      The scalar function to adapt.
     */
    public ScalarFunctionToBinaryCategorizerAdapter(
        final Evaluator<? super InputType, Double> evaluator)
    {
        this(evaluator, DEFAULT_THRESHOLD);
    }

    /**
     * Creates a new {@code ScalarFunctionToBinaryCategorizerAdapter} with the
     * given evaluator and threshold.
     *
     * @param   evaluator
     *      The scalar function to adapt.
     * @param   threshold
     *      The threshold to use.
     */
    public ScalarFunctionToBinaryCategorizerAdapter(
        final Evaluator<? super InputType, Double> evaluator,
        final double threshold)
    {
        super(threshold);

        this.setEvaluator(evaluator);
    }

    @Override
    @SuppressWarnings("unchecked")
    public ScalarFunctionToBinaryCategorizerAdapter<InputType> clone()
    {
        ScalarFunctionToBinaryCategorizerAdapter<InputType> clone =
            (ScalarFunctionToBinaryCategorizerAdapter<InputType>) super.clone();

        clone.setEvaluator( ObjectUtil.cloneSmart(this.getEvaluator()) );
        return clone;
    }

    @Override
    protected double evaluateWithoutThreshold(
        InputType input)
    {
        return this.getEvaluator().evaluate(input);
    }

    /**
     * Gets the scalar function that the adapter wraps.
     *
     * @return
     *      The scalar function.
     */
    public Evaluator<? super InputType, Double> getEvaluator()
    {
        return this.evaluator;
    }

    /**
     * Sets the scalar function that the adapter wraps.
     *
     * @param   evaluator
     *      The scalar function.
     */
    public void setEvaluator(
        final Evaluator<? super InputType, Double> evaluator)
    {
        this.evaluator = evaluator;
    }

    /**
     * A learner for the adapter. It lets a learning algorithm that produces a
     * scalar function, such as logistic regression, be used as a learner for
     * a binary categorizer. The scalar function is trained to give 1.0 for
     * true and 0.0 for false.
     *
     * @param   <InputType>
     *      The type of the input data for the learner.
     * @since   4.1.0
     */
    public static class Learner<InputType>
        extends AbstractBatchLearnerContainer<BatchLearner<? super Collection<? extends InputOutputPair<? extends InputType, Double>>, ? extends Evaluator<? super InputType, Double>>>
        implements SupervisedBatchLearner<InputType, Boolean, ScalarFunctionToBinaryCategorizerAdapter<InputType>>
    {

        /**
         * The default threshold is {@value}, which is halfway between the
         * values for true and false.
         */
        public static final double DEFAULT_THRESHOLD = 0.5;

        /** The threshold to give the learned categorizers. */
        protected double threshold;

        /**
         * Creates a new learner adapter with no internal learner and the
         * default threshold.
         */
        public Learner()
        {
            this(null);
        }

        /**
         * Creates a new learner adapter with the given internal learner and
         * the default threshold.
         *
         * @param   learner
         *      The scalar function learner to adapt.
         */
        public Learner(
            final BatchLearner<? super Collection<? extends InputOutputPair<? extends InputType, Double>>, ? extends Evaluator<? super InputType, Double>> learner)
        {
            this(learner, DEFAULT_THRESHOLD);
        }

        /**
         * Creates a new learner adapter with the given internal learner and
         * threshold.
         *
         * @param   learner
         *      The scalar function learner to adapt.
         * @param   threshold
         *      The threshold to give the learned categorizers.
         */
        public Learner(
            final BatchLearner<? super Collection<? extends InputOutputPair<? extends InputType, Double>>, ? extends Evaluator<? super InputType, Double>> learner,
            final double threshold)
        {
            super(learner);

            this.setThreshold(threshold);
        }

        @Override
        public ScalarFunctionToBinaryCategorizerAdapter<InputType> learn(
            final Collection<? extends InputOutputPair<? extends InputType, Boolean>> data)
        {
            // Convert the outputs to numbers. This keeps any example weights.
            final Collection<InputOutputPair<InputType, Double>> scalarData =
                DatasetUtil.transformOutputs(data, (
                    final Boolean output) -> output ? 1.0 : 0.0);

            final Evaluator<? super InputType, Double> learned =
                this.getLearner().learn(scalarData);

            // Learners return null when they cannot learn from the data.
            return learned == null ? null
                : new ScalarFunctionToBinaryCategorizerAdapter<InputType>(
                    learned, this.getThreshold());
        }

        /**
         * Gets the threshold to give the learned categorizers. A function
         * value greater than or equal to it means true.
         *
         * @return
         *      The threshold.
         */
        public double getThreshold()
        {
            return this.threshold;
        }

        /**
         * Sets the threshold to give the learned categorizers. A function
         * value greater than or equal to it means true.
         *
         * @param   threshold
         *      The threshold.
         */
        public void setThreshold(
            final double threshold)
        {
            this.threshold = threshold;
        }

    }

}
