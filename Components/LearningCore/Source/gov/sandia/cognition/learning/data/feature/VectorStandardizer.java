/*
 * File:            VectorStandardizer.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.data.feature;

import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationType;
import gov.sandia.cognition.evaluator.ReversibleEvaluator;
import gov.sandia.cognition.learning.algorithm.BatchLearner;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.VectorInputEvaluator;
import gov.sandia.cognition.math.matrix.VectorOutputEvaluator;
import gov.sandia.cognition.math.matrix.VectorUtil;
import gov.sandia.cognition.math.matrix.Vectorizable;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import gov.sandia.cognition.util.ArgumentChecker;
import gov.sandia.cognition.util.ObjectUtil;
import java.util.Collection;

/**
 * Standardizes each element of a vector by subtracting its mean and dividing
 * by its standard deviation. When these are learned from data, each element
 * has zero mean and unit variance over that data. This is also known as
 * z-score or standard distribution normalization, or as feature scaling. It
 * is defined as:
 * <BR><BR>
 *    f(x)_i = (x_i - mean_i) / standardDeviation_i
 * <BR><BR>
 * Each element is treated separately. To also remove the correlations between
 * elements, use {@link MultivariateDecorrelator}.
 * <BR><BR>
 * Note that subtracting the mean turns zeros into other values, so the result
 * is dense unless both the input and the mean are sparse. To only divide by the
 * standard deviation, which keeps sparse vectors sparse, use a sparse vector of
 * zeros as the mean.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 * @see     StandardDistributionNormalizer
 * @see     MultivariateDecorrelator
 */
@PublicationReference(
    author="Wikipedia",
    title="Standard score",
    type=PublicationType.WebPage,
    year=2026,
    url="https://en.wikipedia.org/wiki/Standard_score"
)
public class VectorStandardizer
    extends AbstractCloneableSerializable
    implements ReversibleEvaluator<Vectorizable, Vector, VectorStandardizer>,
        VectorInputEvaluator<Vectorizable, Vector>,
        VectorOutputEvaluator<Vectorizable, Vector>
{

    /** The mean of each element. */
    protected Vector mean;

    /** The standard deviation of each element. */
    protected Vector standardDeviation;

    /**
     * Creates a new {@link VectorStandardizer} with no mean or standard
     * deviation. Both must be set before it is used.
     */
    public VectorStandardizer()
    {
        super();
    }

    /**
     * Creates a new {@link VectorStandardizer} with the given mean and
     * standard deviation.
     *
     * @param   mean
     *      The mean of each element. Cannot be null.
     * @param   standardDeviation
     *      The standard deviation of each element. Cannot be null. Must have
     *      the same dimensionality as the mean and all elements must be
     *      positive and finite.
     */
    public VectorStandardizer(
        final Vector mean,
        final Vector standardDeviation)
    {
        super();

        this.setMean(mean);
        this.setStandardDeviation(standardDeviation);
        mean.assertSameDimensionality(standardDeviation);
    }

    @Override
    public VectorStandardizer clone()
    {
        final VectorStandardizer clone = (VectorStandardizer) super.clone();
        clone.mean = ObjectUtil.cloneSafe(this.mean);
        clone.standardDeviation = ObjectUtil.cloneSafe(this.standardDeviation);
        return clone;
    }

    @Override
    public Vector evaluate(
        final Vectorizable input)
    {
        final Vector vector = input.convertToVector();
        this.mean.assertSameDimensionality(vector);

        final Vector result = vector.minus(this.mean);
        result.dotDivideEquals(this.standardDeviation);
        return result;
    }

    /**
     * Creates the reverse of this standardizer, which maps standardized
     * vectors back to their original scale. It is also a standardizer because
     * the reverse can be written in the same form:
     * <BR><BR>
     *    x_i = (y_i - (-mean_i / standardDeviation_i))
     *        / (1 / standardDeviation_i)
     *
     * @return
     *      A new standardizer that reverses this one.
     */
    @Override
    public VectorStandardizer reverse()
    {
        final Vector reverseMean = this.mean.negative();
        reverseMean.dotDivideEquals(this.standardDeviation);
        final Vector reverseStandardDeviation =
            this.standardDeviation.transform((double value) -> 1.0 / value);
        return new VectorStandardizer(reverseMean, reverseStandardDeviation);
    }

    @Override
    public int getInputDimensionality()
    {
        return VectorUtil.safeGetDimensionality(this.mean);
    }

    @Override
    public int getOutputDimensionality()
    {
        return this.getInputDimensionality();
    }

    /**
     * Gets the mean of each element, which is subtracted from the input.
     *
     * @return
     *      The mean of each element.
     */
    public Vector getMean()
    {
        return this.mean;
    }

    /**
     * Sets the mean of each element, which is subtracted from the input.
     *
     * @param   mean
     *      The mean of each element. Cannot be null.
     */
    public void setMean(
        final Vector mean)
    {
        ArgumentChecker.assertIsNotNull("mean", mean);
        this.mean = mean;
    }

    /**
     * Gets the standard deviation of each element, which the difference from
     * the mean is divided by.
     *
     * @return
     *      The standard deviation of each element.
     */
    public Vector getStandardDeviation()
    {
        return this.standardDeviation;
    }

    /**
     * Sets the standard deviation of each element, which the difference from
     * the mean is divided by.
     *
     * @param   standardDeviation
     *      The standard deviation of each element. Cannot be null. All
     *      elements must be positive and finite.
     */
    public void setStandardDeviation(
        final Vector standardDeviation)
    {
        ArgumentChecker.assertIsInRangeExclusive("standardDeviation",
            standardDeviation, 0.0, Double.POSITIVE_INFINITY);
        this.standardDeviation = standardDeviation;
    }

    /**
     * Learns a {@link VectorStandardizer} from the mean and standard deviation
     * of each element in the given data. The variance is computed by dividing
     * by the number of examples. An element that has the same value in all of
     * the examples is given a standard deviation of one, so it becomes zero.
     *
     * @since   4.1.0
     */
    @PublicationReference(
        author="Wikipedia",
        title="Algorithms for calculating variance",
        type=PublicationType.WebPage,
        year=2026,
        url="https://en.wikipedia.org/wiki/Algorithms_for_calculating_variance",
        notes="Welford's online algorithm"
    )
    public static class Learner
        extends AbstractCloneableSerializable
        implements BatchLearner<Collection<? extends Vectorizable>, VectorStandardizer>
    {

        /**
         * Creates a new {@link Learner}.
         */
        public Learner()
        {
            super();
        }

        /**
         * Learns a standardizer from the given data.
         *
         * @param   data
         *      The vectors to learn from. Cannot be null or empty. All of them
         *      must have the same dimensionality and only finite values.
         * @return
         *      A new standardizer for the given data.
         */
        @Override
        public VectorStandardizer learn(
            final Collection<? extends Vectorizable> data)
        {
            ArgumentChecker.assertIsNotEmpty("data", data);

            final int dimensionality = DatasetUtil.getDimensionality(data);
            final VectorFactory<?> vectorFactory =
                VectorFactory.getDenseDefault();
            final Vector mean = vectorFactory.createVector(dimensionality);
            final Vector variance = vectorFactory.createVector(dimensionality);
            final Vector difference =
                vectorFactory.createVector(dimensionality);

            // Update the mean and the sum of squared differences from it one
            // example at a time. The difference is exactly zero for an element
            // that is always the same, so there is no round-off in its
            // variance.
            long count = 0;
            for (final Vectorizable example : data)
            {
                final Vector vector = example.convertToVector();
                mean.assertSameDimensionality(vector);

                count++;
                difference.zero();
                difference.plusEquals(vector);
                difference.minusEquals(mean);
                mean.scaledPlusEquals(1.0 / count, difference);
                difference.dotTimesEquals(difference);
                variance.scaledPlusEquals((count - 1.0) / count, difference);
            }
            variance.scaleEquals(1.0 / count);

            // Turn the variances into standard deviations, leaving the scale
            // of constant elements alone.
            variance.transformEquals(
                (double value) -> value == 0.0 ? 1.0 : Math.sqrt(value));

            return new VectorStandardizer(mean, variance);
        }

    }

}
