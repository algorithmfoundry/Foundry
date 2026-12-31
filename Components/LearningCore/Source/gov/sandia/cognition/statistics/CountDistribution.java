/*
 * File:            CountDistribution.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2015 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.statistics;

import gov.sandia.cognition.collection.LongMap;
import gov.sandia.cognition.math.matrix.InfiniteVector;

/**
 * A discrete distribution of integer counts of how often each value occurs.
 * It works like a {@link DataDistribution}, but with {@code long} counts
 * rather than {@code double} weights. It does not extend
 * {@link DataDistribution}, because methods such as {@code get} and
 * {@code getTotal} return a {@code long} here, and because a count cannot
 * hold the fractional weights that a {@link DataDistribution} accepts.
 *
 * @param   <DataType>
 *      The type of the values counted, for example {@code String}.
 * @author  Justin Basilico
 * @since   4.1.0
 */
public interface CountDistribution<DataType>
    extends DiscreteDistribution<DataType>,
        EstimableDistribution<DataType, CountDistribution<DataType>>,
        LongMap<DataType>
{

    @Override
    public CountDistribution<DataType> clone();

    /**
     * Converts this count distribution to an infinite vector.
     *
     * @return
     *      A new {@code InfiniteVector} with the counts from this
     *      distribution.
     */
    public InfiniteVector<DataType> toInfiniteVector();

    /**
     * Replaces the entries in this count distribution with the entries in the
     * given infinite vector.
     *
     * @param   vector
     *      The infinite vector to use to populate this count distribution.
     */
    public void fromInfiniteVector(
        final InfiniteVector<? extends DataType> vector);

    /**
     * Computes the information-theoretic entropy of the vector in bits.
     *
     * @return
     *      Entropy in bits of the distribution.
     */
    public double getEntropy();

    /**
     * Gets the fraction of the counts represented by the given key.
     *
     * @param   key
     *      The key.
     * @return
     *      The fraction of the total count represented by the key, if it
     *      exists. Otherwise, 0.0.
     */
    public double getFraction(
        final DataType key);

    /**
     * Gets the natural logarithm of the fraction of the counts represented
     * by the given key.
     *
     * @param   key
     *      The key.
     * @return
     *      The natural logarithm of the fraction of the total count
     *      represented by the key. Negative infinity if the key has no
     *      count.
     */
    public double getLogFraction(
        final DataType key);

    /**
     * Gets the total (sum) of the counts in the distribution.
     *
     * @return
     *      The sum of the counts in the distribution.
     */
    public long getTotal();

    @Override
    public DistributionEstimator<DataType, ? extends CountDistribution<DataType>> getEstimator();

    @Override
    public CountDistribution.PMF<DataType> getProbabilityFunction();

    /**
     * Interface for the probability mass function (PMF) of a count
     * distribution.
     *
     * @param <KeyType>
     *      Type of data stored at the indices, the hash keys.
     */
    public static interface PMF<KeyType>
        extends CountDistribution<KeyType>,
        ProbabilityMassFunction<KeyType>
    {

        // Both parents have this method, so Java needs it declared here.
        @Override
        public double getEntropy();
    }

}
