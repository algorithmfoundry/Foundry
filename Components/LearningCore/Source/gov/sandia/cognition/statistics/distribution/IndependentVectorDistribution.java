/*
 * File:            IndependentVectorDistribution.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.VectorFactoryContainer;
import gov.sandia.cognition.statistics.AbstractDistribution;
import gov.sandia.cognition.statistics.UnivariateDistribution;
import gov.sandia.cognition.util.ArgumentChecker;
import gov.sandia.cognition.util.ObjectUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * A distribution over vectors whose elements are independent of each other.
 * Each element has its own univariate distribution. For example, this samples
 * 100 vectors of 5 elements, all uniform between -1 and 1:
 * <pre>
 * new IndependentVectorDistribution(5, new UniformDistribution(-1.0, 1.0))
 *     .sample(random, 100);
 * </pre>
 *
 * @author  Justin Basilico
 * @since   4.1.0
 * @see     MultivariateGaussian
 */
public class IndependentVectorDistribution
    extends AbstractDistribution<Vector>
    implements VectorFactoryContainer
{

    /** The distribution of each element, in order. */
    protected List<? extends UnivariateDistribution<?>> distributions;

    /** The factory used to create the sampled vectors. */
    protected VectorFactory<?> vectorFactory;

    /**
     * Creates a new {@link IndependentVectorDistribution} with no elements.
     */
    public IndependentVectorDistribution()
    {
        this(new ArrayList<>());
    }

    /**
     * Creates a new {@link IndependentVectorDistribution} that uses the same
     * distribution for every element. The elements share the given object, so
     * changing its parameters changes all of them.
     *
     * @param   dimensionality
     *      The number of elements. Cannot be negative.
     * @param   distribution
     *      The distribution of every element. Cannot be null.
     */
    public IndependentVectorDistribution(
        final int dimensionality,
        final UnivariateDistribution<?> distribution)
    {
        super();

        ArgumentChecker.assertIsNonNegative("dimensionality", dimensionality);
        ArgumentChecker.assertIsNotNull("distribution", distribution);
        this.setDistributions(
            Collections.nCopies(dimensionality, distribution));
        this.setVectorFactory(VectorFactory.getDefault());
    }

    /**
     * Creates a new {@link IndependentVectorDistribution}.
     *
     * @param   distributions
     *      The distribution of each element, in order. Cannot be null.
     */
    public IndependentVectorDistribution(
        final List<? extends UnivariateDistribution<?>> distributions)
    {
        this(distributions, VectorFactory.getDefault());
    }

    /**
     * Creates a new {@link IndependentVectorDistribution}.
     *
     * @param   distributions
     *      The distribution of each element, in order. Cannot be null.
     * @param   vectorFactory
     *      The factory used to create the sampled vectors. Cannot be null.
     */
    public IndependentVectorDistribution(
        final List<? extends UnivariateDistribution<?>> distributions,
        final VectorFactory<?> vectorFactory)
    {
        super();

        this.setDistributions(distributions);
        this.setVectorFactory(vectorFactory);
    }

    /**
     * Creates a new {@link IndependentVectorDistribution} that is a copy of
     * the given one.
     *
     * @param   other
     *      The distribution to copy.
     */
    public IndependentVectorDistribution(
        final IndependentVectorDistribution other)
    {
        this(ObjectUtil.cloneSmartElementsAsArrayList(
            other.getDistributions()), other.getVectorFactory());
    }

    /**
     * {@inheritDoc}
     *
     * The clone has its own copy of the distribution of each element, even
     * when they are shared in this one.
     */
    @Override
    public IndependentVectorDistribution clone()
    {
        final IndependentVectorDistribution clone =
            (IndependentVectorDistribution) super.clone();
        clone.distributions =
            ObjectUtil.cloneSmartElementsAsArrayList(this.distributions);
        return clone;
    }

    @Override
    public void sampleInto(
        final Random random,
        final int sampleCount,
        final Collection<? super Vector> output)
    {
        final int dimensionality = this.getInputDimensionality();
        for (int i = 0; i < sampleCount; i++)
        {
            final Vector sample =
                this.vectorFactory.createVector(dimensionality);
            int index = 0;
            for (final UnivariateDistribution<?> distribution
                : this.distributions)
            {
                sample.setElement(index,
                    distribution.sample(random).doubleValue());
                index++;
            }
            output.add(sample);
        }
    }

    /**
     * Gets the dimensionality of the vectors in the distribution.
     *
     * @return
     *      The number of elements.
     */
    public int getInputDimensionality()
    {
        return this.distributions.size();
    }

    /**
     * Gets the distribution of each element, in order.
     *
     * @return
     *      The distributions.
     */
    public List<? extends UnivariateDistribution<?>> getDistributions()
    {
        return this.distributions;
    }

    /**
     * Sets the distribution of each element, in order.
     *
     * @param   distributions
     *      The distributions. Cannot be null.
     */
    public void setDistributions(
        final List<? extends UnivariateDistribution<?>> distributions)
    {
        ArgumentChecker.assertIsNotNull("distributions", distributions);
        this.distributions = distributions;
    }

    @Override
    public VectorFactory<?> getVectorFactory()
    {
        return this.vectorFactory;
    }

    /**
     * Sets the factory used to create the sampled vectors.
     *
     * @param   vectorFactory
     *      The vector factory. Cannot be null.
     */
    public void setVectorFactory(
        final VectorFactory<?> vectorFactory)
    {
        ArgumentChecker.assertIsNotNull("vectorFactory", vectorFactory);
        this.vectorFactory = vectorFactory;
    }

}
