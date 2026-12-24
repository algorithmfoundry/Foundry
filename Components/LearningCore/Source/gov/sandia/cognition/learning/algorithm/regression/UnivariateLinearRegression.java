/*
 * File:            UnivariateLinearRegression.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 * 
 * Copyright 2011 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.regression;

import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationType;
import gov.sandia.cognition.learning.algorithm.AbstractBatchAndIncrementalLearner;
import gov.sandia.cognition.learning.algorithm.SupervisedBatchLearner;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.scalar.LinearFunction;
import gov.sandia.cognition.math.MathUtil;
import gov.sandia.cognition.statistics.AbstractSufficientStatistic;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import gov.sandia.cognition.util.ArgumentChecker;
import java.util.Collection;

/**
 * An implementation of simple univariate linear regression. It fits a function
 * of the form f(x) = mx + b to the given data. It supports learning from
 * weighted examples. The slope is zero if there are not at least two different
 * inputs. Use the static {@code learn} method for arrays of values and
 * {@link IncrementalEstimator} to learn from one example at a time.
 *
 * @author  Justin Basilico
 * @since   3.3.3
 */
public class UnivariateLinearRegression
    extends AbstractCloneableSerializable
    implements SupervisedBatchLearner<Double, Double, LinearFunction>
{

    /**
     * Creates a new {@code UnivariateLinearRegression}.
     */
    public UnivariateLinearRegression()
    {
        super();
    }

    @Override
    public LinearFunction learn(
        final Collection<? extends InputOutputPair<? extends Double, Double>> data)
    {
        final SufficientStatistic statistic = new SufficientStatistic();
        statistic.update(data);
        return statistic.create();
    }

    /**
     * Fits a linear function, f(x) = mx + b, to the given inputs and outputs.
     * Each pair of values has the same weight.
     *
     * @param   inputs
     *      The input values (x). Cannot be null.
     * @param   outputs
     *      The output values (y), in the same order as the inputs. Cannot be
     *      null and must have the same length as the inputs.
     * @return
     *      The linear function with the least squared error. The slope is zero
     *      if there are not at least two different inputs.
     * @since   4.1.0
     */
    public static LinearFunction learn(
        final double[] inputs,
        final double[] outputs)
    {
        ArgumentChecker.assertIsNotNull("inputs", inputs);
        ArgumentChecker.assertIsNotNull("outputs", outputs);
        if (inputs.length != outputs.length)
        {
            throw new IllegalArgumentException(
                "inputs and outputs must have the same length ("
                + inputs.length + " != " + outputs.length + ").");
        }

        final SufficientStatistic statistic = new SufficientStatistic();
        for (int i = 0; i < inputs.length; i++)
        {
            statistic.update(inputs[i], outputs[i]);
        }
        return statistic.create();
    }

    /**
     * Implements the sufficient statistic for univariate linear regression.
     * It keeps the weighted means of the inputs and outputs along with the
     * weighted sums of the products of their differences from those means,
     * which is all that is needed to create the linear function. Examples can
     * be added one at a time and statistics from separate parts of the data
     * can be combined. Each example counts by the absolute value of its
     * weight.
     *
     * @author  Justin Basilico
     * @since   4.1.0
     */
    @PublicationReference(
        author="Wikipedia",
        title="Algorithms for calculating variance",
        type=PublicationType.WebPage,
        year=2026,
        url="https://en.wikipedia.org/wiki/Algorithms_for_calculating_variance",
        notes="The weighted incremental and parallel algorithms, for both variance and covariance."
    )
    public static class SufficientStatistic
        extends AbstractSufficientStatistic<InputOutputPair<? extends Double, Double>, LinearFunction>
    {

        /** The sum of the absolute values of the weights. */
        protected double weightSum;

        /** The weighted mean of the inputs. */
        protected double inputMean;

        /** The weighted mean of the outputs. */
        protected double outputMean;

        /** The weighted sum of squared input differences from their mean. */
        protected double inputSumSquaredDifferences;

        /** The weighted sum of squared output differences from their mean. */
        protected double outputSumSquaredDifferences;

        /**
         * The weighted sum of the input difference from its mean times the
         * output difference from its mean.
         */
        protected double sumDifferenceProducts;

        /**
         * Creates a new, empty {@code SufficientStatistic}.
         */
        public SufficientStatistic()
        {
            super();
        }

        @Override
        public SufficientStatistic clone()
        {
            return (SufficientStatistic) super.clone();
        }

        @Override
        public LinearFunction create()
        {
            final LinearFunction result = new LinearFunction();
            this.create(result);
            return result;
        }

        @Override
        public void create(
            final LinearFunction function)
        {
            // Without two different inputs there is no slope to estimate, so
            // use the mean of the outputs.
            final double slope = MathUtil.divideOrZero(
                this.sumDifferenceProducts, this.inputSumSquaredDifferences);
            function.setSlope(slope);
            function.setOffset(this.outputMean - slope * this.inputMean);
        }

        @Override
        public void update(
            final InputOutputPair<? extends Double, Double> example)
        {
            this.update(example.getInput(), example.getOutput(),
                DatasetUtil.getWeight(example));
        }

        /**
         * Adds an example with a weight of one.
         *
         * @param   input
         *      The input value (x).
         * @param   output
         *      The output value (y).
         */
        public void update(
            final double input,
            final double output)
        {
            this.update(input, output, 1.0);
        }

        /**
         * Adds an example with the given weight.
         *
         * @param   input
         *      The input value (x).
         * @param   output
         *      The output value (y).
         * @param   weight
         *      The weight of the example. Its absolute value is used. If it is
         *      zero, the example only changes the count.
         */
        public void update(
            final double input,
            final double output,
            final double weight)
        {
            // One example is the same as a statistic that contains only it.
            this.combine(1, Math.abs(weight), input, output, 0.0, 0.0, 0.0);
        }

        /**
         * Combines this statistic with another one and returns the result as a
         * new statistic.
         *
         * @param   other
         *      The other statistic. It is not changed.
         * @return
         *      A new statistic, equivalent up to rounding to adding all of the
         *      examples from both to one statistic.
         */
        public SufficientStatistic plus(
            final SufficientStatistic other)
        {
            final SufficientStatistic result = this.clone();
            result.plusEquals(other);
            return result;
        }

        /**
         * Adds another statistic to this one, which is equivalent up to
         * rounding to adding all of its examples to this one.
         *
         * @param   other
         *      The other statistic. It is not changed.
         */
        public void plusEquals(
            final SufficientStatistic other)
        {
            this.combine(other.count, other.weightSum, other.inputMean,
                other.outputMean, other.inputSumSquaredDifferences,
                other.outputSumSquaredDifferences,
                other.sumDifferenceProducts);
        }

        /**
         * Combines the given values of another statistic into this one.
         *
         * @param   otherCount
         *      The number of examples in the other statistic.
         * @param   otherWeightSum
         *      The weight sum of the other statistic. Cannot be negative.
         * @param   otherInputMean
         *      The input mean of the other statistic.
         * @param   otherOutputMean
         *      The output mean of the other statistic.
         * @param   otherInputSumSquaredDifferences
         *      The input sum of squared differences of the other statistic.
         * @param   otherOutputSumSquaredDifferences
         *      The output sum of squared differences of the other statistic.
         * @param   otherSumDifferenceProducts
         *      The sum of difference products of the other statistic.
         */
        private void combine(
            final long otherCount,
            final double otherWeightSum,
            final double otherInputMean,
            final double otherOutputMean,
            final double otherInputSumSquaredDifferences,
            final double otherOutputSumSquaredDifferences,
            final double otherSumDifferenceProducts)
        {
            this.count += otherCount;

            if (otherWeightSum == 0.0)
            {
                // Avoids dividing by a weight sum of zero.
                return;
            }

            // Compute the fraction first so that it is exactly one when this
            // is empty. Then the mean is exactly the first input and further
            // equal inputs have no difference from it.
            final double newWeightSum = this.weightSum + otherWeightSum;
            final double fraction = otherWeightSum / newWeightSum;
            final double inputDelta = otherInputMean - this.inputMean;
            final double outputDelta = otherOutputMean - this.outputMean;

            // Account for the difference between the two sets of means.
            final double weightedInputDelta =
                this.weightSum * fraction * inputDelta;
            this.inputSumSquaredDifferences += otherInputSumSquaredDifferences
                + weightedInputDelta * inputDelta;
            this.outputSumSquaredDifferences += otherOutputSumSquaredDifferences
                + this.weightSum * fraction * outputDelta * outputDelta;
            this.sumDifferenceProducts += otherSumDifferenceProducts
                + weightedInputDelta * outputDelta;

            this.inputMean += fraction * inputDelta;
            this.outputMean += fraction * outputDelta;
            this.weightSum = newWeightSum;
        }

        /**
         * Gets the sum of the absolute values of the weights.
         *
         * @return
         *      The sum of the absolute values of the weights.
         */
        public double getWeightSum()
        {
            return this.weightSum;
        }

        /**
         * Gets the weighted mean of the inputs.
         *
         * @return
         *      The weighted mean of the inputs, or zero if there are none.
         */
        public double getInputMean()
        {
            return this.inputMean;
        }

        /**
         * Gets the weighted mean of the outputs.
         *
         * @return
         *      The weighted mean of the outputs, or zero if there are none.
         */
        public double getOutputMean()
        {
            return this.outputMean;
        }

        /**
         * Gets the weighted sum of squared input differences from their mean.
         *
         * @return
         *      The weighted sum of squared input differences from their mean.
         */
        public double getInputSumSquaredDifferences()
        {
            return this.inputSumSquaredDifferences;
        }

        /**
         * Gets the weighted sum of squared output differences from their mean.
         *
         * @return
         *      The weighted sum of squared output differences from their mean.
         */
        public double getOutputSumSquaredDifferences()
        {
            return this.outputSumSquaredDifferences;
        }

        /**
         * Gets the weighted correlation between the inputs and outputs.
         *
         * @return
         *      The correlation, between -1 and 1. It is 1 if the inputs or the
         *      outputs are all the same.
         */
        public double getCorrelation()
        {
            final double scale = Math.sqrt(this.inputSumSquaredDifferences)
                * Math.sqrt(this.outputSumSquaredDifferences);
            return scale <= 0.0 ? 1.0 : this.sumDifferenceProducts / scale;
        }

        /**
         * Gets the weighted sum of the input difference from its mean times
         * the output difference from its mean.
         *
         * @return
         *      The weighted sum of the products of the differences.
         */
        public double getSumDifferenceProducts()
        {
            return this.sumDifferenceProducts;
        }

    }

    /**
     * Implements an incremental learner for univariate linear regression. It
     * updates a {@link SufficientStatistic}, whose {@code create} method gives
     * the linear function for the examples so far. The result is the same as
     * using {@link UnivariateLinearRegression} on those examples.
     *
     * @author  Justin Basilico
     * @since   4.1.0
     */
    public static class IncrementalEstimator
        extends AbstractBatchAndIncrementalLearner<InputOutputPair<? extends Double, Double>, SufficientStatistic>
    {

        /**
         * Creates a new {@code IncrementalEstimator}.
         */
        public IncrementalEstimator()
        {
            super();
        }

        @Override
        public SufficientStatistic createInitialLearnedObject()
        {
            return new SufficientStatistic();
        }

        @Override
        public void update(
            final SufficientStatistic target,
            final InputOutputPair<? extends Double, Double> data)
        {
            target.update(data);
        }

    }

}
