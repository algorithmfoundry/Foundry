/*
 * File:            LogDataDistribution.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2015 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.collection.AbstractScalarMap;
import gov.sandia.cognition.collection.CollectionUtil;
import gov.sandia.cognition.collection.ReadOnlyMapView;
import gov.sandia.cognition.collection.ScalarMap;
import gov.sandia.cognition.factory.Factory;
import gov.sandia.cognition.learning.algorithm.AbstractBatchAndIncrementalLearner;
import gov.sandia.cognition.math.LogMath;
import gov.sandia.cognition.math.UnsignedLogNumber;
import gov.sandia.cognition.math.matrix.DefaultInfiniteVector;
import gov.sandia.cognition.math.matrix.InfiniteVector;
import gov.sandia.cognition.statistics.DataDistribution;
import gov.sandia.cognition.statistics.DistributionEstimator;
import gov.sandia.cognition.statistics.DistributionWeightedEstimator;
import gov.sandia.cognition.statistics.ProbabilityMassFunctionUtil;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import gov.sandia.cognition.util.ArgumentChecker;
import gov.sandia.cognition.util.WeightedValue;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * A {@link DataDistribution} that stores the logarithm of each value, so that
 * it can hold values too large or too small for a {@code double}, such as
 * likelihoods. Values can be given directly, through the {@link ScalarMap}
 * methods, or as logarithms, through {@link #setLog}, {@link #incrementLog}
 * and {@link #decrementLog}, which stay in log space. Fractions, entropy,
 * the minimum and maximum, and sampling are all computed from the
 * logarithms, so they stay accurate even when the values themselves would
 * overflow or underflow.
 * <p>
 * As in {@link DefaultDataDistribution}, values cannot go below zero, and a
 * key whose value is set to zero stays in the domain.
 *
 * @param   <KeyType>
 *      The type of the values in the distribution, for example
 *      {@code String}.
 * @author  Justin Basilico
 * @since   4.1.0
 * @see     DefaultCountDistribution
 * @see     DefaultDataDistribution
 */
public class LogDataDistribution<KeyType>
    extends AbstractScalarMap<KeyType, UnsignedLogNumber>
    implements DataDistribution<KeyType>
{

    /** The default initial capacity is {@value}. */
    public static final int DEFAULT_INITIAL_CAPACITY = 10;

    /** The logarithm of the total of the values in the distribution. */
    protected double logTotal;

    /**
     * Creates a new, empty {@link LogDataDistribution}.
     */
    public LogDataDistribution()
    {
        this(DEFAULT_INITIAL_CAPACITY);
    }

    /**
     * Creates a new, empty {@link LogDataDistribution} with the given
     * capacity.
     *
     * @param   initialCapacity
     *      The initial capacity of the backing map. Cannot be negative.
     */
    public LogDataDistribution(
        final int initialCapacity)
    {
        this(new LinkedHashMap<>(initialCapacity), LogMath.LOG_0);
    }

    /**
     * Creates a new {@link LogDataDistribution} with the values of the given
     * data distribution.
     *
     * @param   other
     *      The data distribution to copy.
     */
    public LogDataDistribution(
        final DataDistribution<? extends KeyType> other)
    {
        this(new LinkedHashMap<>(other.getDomainSize()), LogMath.LOG_0);

        this.incrementAll(other);
    }

    /**
     * Creates a new {@link LogDataDistribution} that is a copy of the given
     * one. The logarithms are copied, so values outside the range of a
     * {@code double} are kept.
     *
     * @param   other
     *      The log data distribution to copy.
     */
    public LogDataDistribution(
        final LogDataDistribution<? extends KeyType> other)
    {
        this(new LinkedHashMap<>(other.getDomainSize()), LogMath.LOG_0);

        for (LogEntry<? extends KeyType> entry : other.entrySet())
        {
            this.incrementLog(entry.getKey(), entry.getLogValue());
        }
    }

    /**
     * Creates a new {@link LogDataDistribution} that is initialized by
     * counting the elements in the given iterable.
     *
     * @param   data
     *      The keys to count.
     */
    public LogDataDistribution(
        final Iterable<? extends KeyType> data)
    {
        this();

        this.incrementAll(data);
    }

    /**
     * Creates a new {@link LogDataDistribution} with the given backing map
     * and total.
     *
     * @param   map
     *      The backing map that stores the logarithms of the values.
     * @param   logTotal
     *      The logarithm of the sum of all the values in the map.
     */
    protected LogDataDistribution(
        final Map<KeyType, UnsignedLogNumber> map,
        final double logTotal)
    {
        super(map);

        this.logTotal = logTotal;
    }

    @Override
    @SuppressWarnings("unchecked")
    public LogDataDistribution<KeyType> clone()
    {
        // The clone of the map in the superclass goes through set, which
        // loses values outside the range of a double, so copy the
        // logarithms again.
        final LogDataDistribution<KeyType> clone =
            (LogDataDistribution<KeyType>) super.clone();
        clone.map = new LinkedHashMap<>(this.size());
        for (Map.Entry<KeyType, UnsignedLogNumber> entry
            : this.map.entrySet())
        {
            clone.map.put(entry.getKey(), entry.getValue().clone());
        }
        clone.logTotal = this.logTotal;
        return clone;
    }

    @Override
    public double get(
        final KeyType key)
    {
        return Math.exp(this.getLog(key));
    }

    /**
     * Gets the logarithm of the value associated with the given key.
     *
     * @param   key
     *      The key.
     * @return
     *      The logarithm of the value associated with the key. Negative
     *      infinity if the key has no value.
     */
    public double getLog(
        final KeyType key)
    {
        final UnsignedLogNumber value = this.map.get(key);
        return (value == null) ? LogMath.LOG_0 : value.getLogValue();
    }

    /**
     * {@inheritDoc}
     *
     * A value that is not positive, including NaN, sets the value to zero.
     */
    @Override
    public void set(
        final KeyType key,
        final double value)
    {
        this.setLog(key, (value > 0.0) ? Math.log(value) : LogMath.LOG_0);
    }

    /**
     * Sets the logarithm of the value associated with the given key. A NaN
     * sets the value to zero.
     *
     * @param   key
     *      The key.
     * @param   logValue
     *      The logarithm of the value to associate with the key.
     */
    public void setLog(
        final KeyType key,
        final double logValue)
    {
        final double newLogValue =
            (logValue > LogMath.LOG_0) ? logValue : LogMath.LOG_0;
        final double oldLogValue = this.replaceLog(key, newLogValue);
        this.updateLogTotal(oldLogValue, newLogValue);
    }

    /**
     * Replaces the logarithm of the value associated with the given key,
     * without updating the total.
     *
     * @param   key
     *      The key.
     * @param   logValue
     *      The logarithm of the new value. Cannot be NaN.
     * @return
     *      The logarithm of the old value.
     */
    private double replaceLog(
        final KeyType key,
        final double logValue)
    {
        final UnsignedLogNumber entry = this.map.get(key);
        if (entry == null)
        {
            // Only allocate an entry for a positive value.
            if (logValue > LogMath.LOG_0)
            {
                this.map.put(key,
                    UnsignedLogNumber.createFromLogValue(logValue));
            }
            return LogMath.LOG_0;
        }
        else
        {
            final double oldLogValue = entry.getLogValue();
            entry.setLogValue(logValue);
            return oldLogValue;
        }
    }

    @Override
    public void setAll(
        final ScalarMap<? extends KeyType> other)
    {
        for (ScalarMap.Entry<? extends KeyType> entry : other.entrySet())
        {
            this.replaceLog(entry.getKey(), getLogValue(entry));
        }

        // Values can decrease, so add up the total once at the end.
        this.recomputeLogTotal();
    }

    @Override
    public void incrementAll(
        final ScalarMap<? extends KeyType> other)
    {
        for (ScalarMap.Entry<? extends KeyType> entry : other.entrySet())
        {
            if (entry.getValue() < 0.0)
            {
                this.increment(entry.getKey(), entry.getValue());
            }
            else
            {
                this.incrementLog(entry.getKey(), getLogValue(entry));
            }
        }
    }

    @Override
    public void decrementAll(
        final ScalarMap<? extends KeyType> other)
    {
        for (ScalarMap.Entry<? extends KeyType> entry : other.entrySet())
        {
            if (entry.getValue() < 0.0)
            {
                this.decrement(entry.getKey(), entry.getValue());
            }
            else
            {
                this.replaceLog(entry.getKey(), subtractLog(
                    this.getLog(entry.getKey()), getLogValue(entry)));
            }
        }

        // Values can decrease, so add up the total once at the end.
        this.recomputeLogTotal();
    }

    /**
     * Gets the logarithm of the value of an entry. It does not convert the
     * value of a {@link LogEntry} to a {@code double}, which would lose
     * values that are too small or too large.
     *
     * @param   entry
     *      The entry.
     * @return
     *      The logarithm of the value. Negative infinity if the value is not
     *      positive.
     */
    private static double getLogValue(
        final ScalarMap.Entry<?> entry)
    {
        if (entry instanceof LogEntry)
        {
            return ((LogEntry<?>) entry).getLogValue();
        }
        final double value = entry.getValue();
        return (value > 0.0) ? Math.log(value) : LogMath.LOG_0;
    }

    /**
     * Subtracts an amount from a value, both given as logarithms, without
     * going below zero.
     *
     * @param   logValue
     *      The logarithm of the value to subtract from.
     * @param   logAmount
     *      The logarithm of the amount to subtract.
     * @return
     *      The logarithm of the result.
     */
    private static double subtractLog(
        final double logValue,
        final double logAmount)
    {
        if (!(logAmount > LogMath.LOG_0))
        {
            // Zero or NaN: there is nothing to subtract.
            return logValue;
        }
        return (logAmount >= logValue) ? LogMath.LOG_0
            : LogMath.subtract(logValue, logAmount);
    }

    /**
     * {@inheritDoc}
     *
     * Adding zero or NaN changes nothing, and a negative value can only
     * bring the value down to zero.
     */
    @Override
    public double increment(
        final KeyType key,
        final double value)
    {
        if (value > 0.0)
        {
            // Add the value.
            return Math.exp(this.incrementLog(key, Math.log(value)));
        }
        else if (value < 0.0)
        {
            // Subtract the value.
            return Math.exp(this.decrementLog(key, Math.log(-value)));
        }
        else
        {
            // Zero or NaN: there is nothing to add.
            return this.get(key);
        }
    }

    /**
     * Increments the value associated with the given key by an amount given
     * as a logarithm. Adding zero (negative infinity) or NaN changes
     * nothing.
     *
     * @param   key
     *      The key.
     * @param   logValue
     *      The logarithm of the amount to add to the value.
     * @return
     *      The logarithm of the new value associated with the key.
     */
    public double incrementLog(
        final KeyType key,
        final double logValue)
    {
        final UnsignedLogNumber entry = this.map.get(key);
        if (!(logValue > LogMath.LOG_0))
        {
            // Zero or NaN: there is nothing to add.
            return this.getLog(key);
        }
        else if (entry == null)
        {
            // Add a new entry.
            this.map.put(key, UnsignedLogNumber.createFromLogValue(logValue));
            this.logTotal = LogMath.add(this.logTotal, logValue);
            return logValue;
        }
        else
        {
            // Add to the existing entry.
            final double newLogValue =
                LogMath.add(entry.getLogValue(), logValue);
            entry.setLogValue(newLogValue);
            this.logTotal = LogMath.add(this.logTotal, logValue);
            return newLogValue;
        }
    }

    /**
     * Decrements the value associated with the given key by an amount given
     * as a logarithm. The value cannot go below zero. Subtracting zero
     * (negative infinity) or NaN changes nothing.
     *
     * @param   key
     *      The key.
     * @param   logValue
     *      The logarithm of the amount to subtract from the value.
     * @return
     *      The logarithm of the new value associated with the key.
     */
    public double decrementLog(
        final KeyType key,
        final double logValue)
    {
        final double newLogValue = subtractLog(this.getLog(key), logValue);
        this.setLog(key, newLogValue);
        return newLogValue;
    }

    /**
     * Updates the total after the value of one entry changes.
     *
     * @param   oldLogValue
     *      The logarithm of the old value of the entry.
     * @param   newLogValue
     *      The logarithm of the new value of the entry.
     */
    private void updateLogTotal(
        final double oldLogValue,
        final double newLogValue)
    {
        if (newLogValue > oldLogValue)
        {
            // Adding the increase to the total is accurate in log space.
            this.logTotal = LogMath.add(this.logTotal,
                LogMath.subtract(newLogValue, oldLogValue));
        }
        else if (newLogValue < oldLogValue)
        {
            // Subtracting from the total can cancel and lose the smaller
            // values entirely, so add up the values again.
            this.recomputeLogTotal();
        }
    }

    /**
     * Computes the total by adding up all of the values.
     */
    private void recomputeLogTotal()
    {
        this.logTotal = LogMath.LOG_0;
        for (UnsignedLogNumber value : this.map.values())
        {
            this.logTotal = LogMath.add(this.logTotal, value.getLogValue());
        }
    }

    /**
     * Removes the given key and its value.
     *
     * @param   key
     *      The key to remove.
     * @return
     *      The value that was removed, or zero if the key was not there.
     * @since   4.1.0
     */
    public double remove(
        final KeyType key)
    {
        final UnsignedLogNumber removed = this.map.remove(key);
        if (removed == null)
        {
            return 0.0;
        }
        this.updateLogTotal(removed.getLogValue(), LogMath.LOG_0);
        return removed.getValue();
    }

    /**
     * Removes the keys with a value of zero.
     *
     * @since   4.1.0
     */
    public void compact()
    {
        this.map.values().removeIf(
            value -> value.getLogValue() == LogMath.LOG_0);
    }

    /**
     * Gets the average value of all the keys in the distribution, that is,
     * the total divided by the number of keys, including keys with a value of
     * zero.
     *
     * @return
     *      The average value. Zero if the distribution is empty.
     * @since   4.1.0
     */
    public double getMeanValue()
    {
        return this.isEmpty() ? 0.0
            : Math.exp(this.logTotal - Math.log(this.size()));
    }

    @Override
    public void clear()
    {
        super.clear();
        this.logTotal = LogMath.LOG_0;
    }

    @Override
    public double getTotal()
    {
        return Math.exp(this.logTotal);
    }

    /**
     * Gets the logarithm of the total (sum) of the values in the
     * distribution.
     *
     * @return
     *      The logarithm of the sum of the values in the distribution.
     *      Negative infinity if the total is zero.
     */
    public double getLogTotal()
    {
        return this.logTotal;
    }

    @Override
    public double getFraction(
        final KeyType key)
    {
        return Math.exp(this.getLogFraction(key));
    }

    @Override
    public double getLogFraction(
        final KeyType key)
    {
        final double logValue = this.getLog(key);
        if (!(logValue > LogMath.LOG_0))
        {
            // A zero value has no fraction of the total, including when the
            // total is zero.
            return LogMath.LOG_0;
        }
        else
        {
            return logValue - this.logTotal;
        }
    }

    @Override
    public double getEntropy()
    {
        double result = 0.0;
        for (UnsignedLogNumber value : this.map.values())
        {
            final double logFraction = value.getLogValue() - this.logTotal;
            if (logFraction > LogMath.LOG_0)
            {
                result -= Math.exp(logFraction) * logFraction;
            }
            // else - A zero value adds nothing to the entropy.
        }

        // Convert the entropy to bits.
        return result / LogMath.LOG_2;
    }

    /**
     * {@inheritDoc}
     *
     * The value is compared by its logarithm, but returned as a
     * {@code double}, so it can overflow or underflow.
     *
     * @return
     *      The maximum value, or 0.0 if the distribution is empty.
     */
    @Override
    public double getMaxValue()
    {
        return this.isEmpty() ? 0.0 : this.get(this.getMaxValueKey());
    }

    /**
     * {@inheritDoc}
     *
     * The value is compared by its logarithm, but returned as a
     * {@code double}, so it can overflow or underflow.
     *
     * @return
     *      The minimum value, or 0.0 if the distribution is empty.
     */
    @Override
    public double getMinValue()
    {
        return this.isEmpty() ? 0.0 : this.get(this.getMinValueKey());
    }

    @Override
    public KeyType getMaxValueKey()
    {
        double maxLogValue = LogMath.LOG_0;
        KeyType result = null;
        // The key can be null, so it doesn't show if there is one yet.
        boolean found = false;
        for (Map.Entry<KeyType, UnsignedLogNumber> entry
            : this.map.entrySet())
        {
            final double logValue = entry.getValue().getLogValue();
            if (!found || logValue > maxLogValue)
            {
                result = entry.getKey();
                maxLogValue = logValue;
                found = true;
            }
        }
        return result;
    }

    @Override
    public Set<KeyType> getMaxValueKeys()
    {
        double maxLogValue = LogMath.LOG_0;
        final LinkedHashSet<KeyType> result = new LinkedHashSet<>();
        for (Map.Entry<KeyType, UnsignedLogNumber> entry
            : this.map.entrySet())
        {
            final double logValue = entry.getValue().getLogValue();
            if (logValue > maxLogValue)
            {
                // A new maximum.
                result.clear();
                maxLogValue = logValue;
                result.add(entry.getKey());
            }
            else if (logValue == maxLogValue)
            {
                // A tie with the maximum.
                result.add(entry.getKey());
            }
        }
        return result;
    }

    @Override
    public KeyType getMinValueKey()
    {
        double minLogValue = Double.POSITIVE_INFINITY;
        KeyType result = null;
        // The key can be null, so it doesn't show if there is one yet.
        boolean found = false;
        for (Map.Entry<KeyType, UnsignedLogNumber> entry
            : this.map.entrySet())
        {
            final double logValue = entry.getValue().getLogValue();
            if (!found || logValue < minLogValue)
            {
                result = entry.getKey();
                minLogValue = logValue;
                found = true;
            }
        }
        return result;
    }

    @Override
    public Set<KeyType> getMinValueKeys()
    {
        double minLogValue = Double.POSITIVE_INFINITY;
        final LinkedHashSet<KeyType> result = new LinkedHashSet<>();
        for (Map.Entry<KeyType, UnsignedLogNumber> entry
            : this.map.entrySet())
        {
            final double logValue = entry.getValue().getLogValue();
            if (logValue < minLogValue)
            {
                // A new minimum.
                result.clear();
                minLogValue = logValue;
                result.add(entry.getKey());
            }
            else if (logValue == minLogValue)
            {
                // A tie with the minimum.
                result.add(entry.getKey());
            }
        }
        return result;
    }

    @Override
    public List<KeyType> getTopValueKeys(
        final int k)
    {
        return this.findFirstKeys(k, (first, second) ->
            Double.compare(second.getLogValue(), first.getLogValue()));
    }

    @Override
    public List<KeyType> getBottomValueKeys(
        final int k)
    {
        return this.findFirstKeys(k, (first, second) ->
            Double.compare(first.getLogValue(), second.getLogValue()));
    }

    /**
     * Finds the keys of the first k entries in the order of the given
     * comparator.
     *
     * @param   k
     *      The maximum number of keys. Cannot be negative.
     * @param   comparator
     *      The comparator for the entries.
     * @return
     *      A new list of the keys, in order.
     */
    private List<KeyType> findFirstKeys(
        final int k,
        final Comparator<LogEntry<KeyType>> comparator)
    {
        final List<LogEntry<KeyType>> entries =
            CollectionUtil.findFirstK(this.entrySet(), k, comparator);
        final ArrayList<KeyType> result = new ArrayList<>(entries.size());
        for (LogEntry<KeyType> entry : entries)
        {
            result.add(entry.getKey());
        }
        return result;
    }

    @Override
    public Set<LogEntry<KeyType>> entrySet()
    {
        return new LogEntrySet<>(this);
    }

    /**
     * Gets a read-only view of this distribution as a {@code java.util.Map}.
     * It follows later changes to this distribution, but cannot be used to
     * change it. The numbers it returns are copies.
     *
     * @return
     *      A read-only {@code Map} view of this distribution.
     */
    @Override
    public Map<KeyType, UnsignedLogNumber> asMap()
    {
        return new ReadOnlyMapView<>(this.map, UnsignedLogNumber::clone);
    }

    @Override
    public Set<KeyType> keySet()
    {
        return Collections.unmodifiableSet(super.keySet());
    }

    @Override
    public Set<KeyType> getDomain()
    {
        return this.keySet();
    }

    @Override
    public int getDomainSize()
    {
        return this.size();
    }

    /**
     * {@inheritDoc}
     *
     * Each key is sampled in proportion to its value, so keys with a value
     * of zero are never sampled.
     *
     * @return
     *      A key sampled in proportion to its value, or null if the total is
     *      zero.
     */
    @Override
    public KeyType sample(
        final Random random)
    {
        double remaining = random.nextDouble();
        KeyType result = null;
        for (Map.Entry<KeyType, UnsignedLogNumber> entry
            : this.map.entrySet())
        {
            final double fraction =
                Math.exp(entry.getValue().getLogValue() - this.logTotal);
            if (fraction > 0.0)
            {
                result = entry.getKey();
                if (remaining < fraction)
                {
                    return result;
                }
                remaining -= fraction;
            }
            // else - Keys with a value of zero are never sampled.
        }

        // Rounding can leave a little of the remaining fraction after the
        // last key, so return the last key with a positive fraction, or null
        // if there is none.
        return result;
    }

    @Override
    public ArrayList<KeyType> sample(
        final Random random,
        final int numSamples)
    {
        final ArrayList<KeyType> result = new ArrayList<>(numSamples);
        this.sampleInto(random, numSamples, result);
        return result;
    }

    /**
     * {@inheritDoc}
     *
     * Each key is sampled in proportion to its value. If the total is zero,
     * null is added for each sample, as {@link #sample(Random)} returns.
     */
    @Override
    public void sampleInto(
        final Random random,
        final int sampleCount,
        final Collection<? super KeyType> output)
    {
        if (!(this.logTotal > LogMath.LOG_0))
        {
            // There is nothing to sample.
            for (int i = 0; i < sampleCount; i++)
            {
                output.add(null);
            }
        }
        else
        {
            // Sample from the cumulative fractions.
            final int size = this.size();
            final double[] cumulativeFractions = new double[size];
            final ArrayList<KeyType> domain = new ArrayList<>(size);
            double cumulativeSum = 0.0;
            int index = 0;
            for (Map.Entry<KeyType, UnsignedLogNumber> entry
                : this.map.entrySet())
            {
                domain.add(entry.getKey());
                cumulativeSum +=
                    Math.exp(entry.getValue().getLogValue() - this.logTotal);
                cumulativeFractions[index] = cumulativeSum;
                index++;
            }

            ProbabilityMassFunctionUtil.sampleMultipleInto(
                cumulativeFractions, domain, random, sampleCount, output);
        }
    }


    @Override
    public InfiniteVector<KeyType> toInfiniteVector()
    {
        final DefaultInfiniteVector<KeyType> result =
            new DefaultInfiniteVector<>(this.size());
        for (Map.Entry<KeyType, UnsignedLogNumber> entry
            : this.map.entrySet())
        {
            result.set(entry.getKey(), entry.getValue().getValue());
        }
        return result;
    }

    @Override
    public void fromInfiniteVector(
        final InfiniteVector<? extends KeyType> vector)
    {
        this.clear();
        for (ScalarMap.Entry<? extends KeyType> entry : vector.entrySet())
        {
            this.set(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public LogDataDistribution.Estimator<KeyType> getEstimator()
    {
        return new LogDataDistribution.Estimator<>();
    }

    @Override
    public LogDataDistribution.PMF<KeyType> getProbabilityFunction()
    {
        return new LogDataDistribution.PMF<>(this);
    }

    /**
     * An entry of a {@link LogDataDistribution}, which gives the logarithm
     * of its value as well as the value. Setting the value goes through the
     * distribution, so its total stays consistent.
     *
     * @param   <KeyType>
     *      The type of the key in the distribution.
     */
    public static class LogEntry<KeyType>
        extends Object
        implements ScalarMap.Entry<KeyType>
    {

        /** The distribution that the entry is from. */
        protected LogDataDistribution<KeyType> owner;

        /** The key of the entry. */
        protected KeyType key;

        /** The logarithm of the value, as stored in the distribution. */
        protected UnsignedLogNumber value;

        /**
         * Creates a new {@link LogEntry}.
         *
         * @param   owner
         *      The distribution that the entry is from.
         * @param   key
         *      The key of the entry.
         * @param   value
         *      The logarithm of the value, as stored in the distribution.
         */
        protected LogEntry(
            final LogDataDistribution<KeyType> owner,
            final KeyType key,
            final UnsignedLogNumber value)
        {
            super();

            this.owner = owner;
            this.key = key;
            this.value = value;
        }

        @Override
        public KeyType getKey()
        {
            return this.key;
        }

        @Override
        public double getValue()
        {
            return this.value.getValue();
        }

        @Override
        public void setValue(
            final double value)
        {
            this.owner.set(this.key, value);
        }

        /**
         * Gets the logarithm of the value of the entry.
         *
         * @return
         *      The logarithm of the value.
         */
        public double getLogValue()
        {
            return this.value.getLogValue();
        }

        /**
         * Sets the logarithm of the value of the entry.
         *
         * @param   logValue
         *      The logarithm of the value.
         */
        public void setLogValue(
            final double logValue)
        {
            this.owner.setLog(this.key, logValue);
        }

    }

    /**
     * The set of entries of a {@link LogDataDistribution}. Entries cannot be
     * removed.
     *
     * @param   <KeyType>
     *      The type of the key in the distribution.
     */
    protected static class LogEntrySet<KeyType>
        extends AbstractSet<LogEntry<KeyType>>
    {

        /** The distribution that the entries are from. */
        protected LogDataDistribution<KeyType> owner;

        /**
         * Creates a new {@link LogEntrySet}.
         *
         * @param   owner
         *      The distribution that the entries are from.
         */
        protected LogEntrySet(
            final LogDataDistribution<KeyType> owner)
        {
            super();

            this.owner = owner;
        }

        @Override
        public Iterator<LogEntry<KeyType>> iterator()
        {
            final Iterator<Map.Entry<KeyType, UnsignedLogNumber>> delegate =
                this.owner.map.entrySet().iterator();
            return new Iterator<LogEntry<KeyType>>()
            {

                @Override
                public boolean hasNext()
                {
                    return delegate.hasNext();
                }

                @Override
                public LogEntry<KeyType> next()
                {
                    final Map.Entry<KeyType, UnsignedLogNumber> entry =
                        delegate.next();
                    return new LogEntry<>(LogEntrySet.this.owner,
                        entry.getKey(), entry.getValue());
                }

            };
        }

        @Override
        public int size()
        {
            return this.owner.size();
        }

    }

    /**
     * The probability mass function of a {@link LogDataDistribution}.
     *
     * @param   <KeyType>
     *      The type of the key in the distribution.
     */
    public static class PMF<KeyType>
        extends LogDataDistribution<KeyType>
        implements DataDistribution.PMF<KeyType>
    {

        /**
         * Creates a new, empty {@link LogDataDistribution.PMF}.
         */
        public PMF()
        {
            super();
        }

        /**
         * Creates a new, empty {@link LogDataDistribution.PMF} with the
         * given capacity.
         *
         * @param   initialCapacity
         *      The initial capacity of the backing map. Cannot be negative.
         */
        public PMF(
            final int initialCapacity)
        {
            super(initialCapacity);
        }

        /**
         * Creates a new {@link LogDataDistribution.PMF} with the values of
         * the given data distribution.
         *
         * @param   other
         *      The data distribution to copy.
         */
        public PMF(
            final DataDistribution<? extends KeyType> other)
        {
            super(other);
        }

        /**
         * Creates a new {@link LogDataDistribution.PMF} that is a copy of
         * the given log data distribution.
         *
         * @param   other
         *      The log data distribution to copy.
         */
        public PMF(
            final LogDataDistribution<? extends KeyType> other)
        {
            super(other);
        }

        /**
         * Creates a new {@link LogDataDistribution.PMF} that is initialized
         * by counting the elements in the given iterable.
         *
         * @param   data
         *      The keys to count.
         */
        public PMF(
            final Iterable<? extends KeyType> data)
        {
            super(data);
        }

        @Override
        @SuppressWarnings("unchecked")
        public LogDataDistribution.PMF<KeyType> clone()
        {
            return (LogDataDistribution.PMF<KeyType>) super.clone();
        }

        @Override
        public Double evaluate(
            final KeyType input)
        {
            return this.getFraction(input);
        }

        @Override
        public double logEvaluate(
            final KeyType input)
        {
            return this.getLogFraction(input);
        }

        @Override
        public LogDataDistribution.PMF<KeyType> getProbabilityFunction()
        {
            return this;
        }

    }

    /**
     * An estimator for a {@link LogDataDistribution} that counts each value.
     *
     * @param   <KeyType>
     *      The type of the key in the distribution.
     */
    public static class Estimator<KeyType>
        extends AbstractBatchAndIncrementalLearner<KeyType, LogDataDistribution.PMF<KeyType>>
        implements DistributionEstimator<KeyType, LogDataDistribution.PMF<KeyType>>
    {

        /**
         * Creates a new {@link LogDataDistribution.Estimator}.
         */
        public Estimator()
        {
            super();
        }

        @Override
        public LogDataDistribution.PMF<KeyType> createInitialLearnedObject()
        {
            return new LogDataDistribution.PMF<>();
        }

        @Override
        public void update(
            final LogDataDistribution.PMF<KeyType> target,
            final KeyType data)
        {
            target.incrementLog(data, LogMath.LOG_1);
        }

    }

    /**
     * An estimator for a {@link LogDataDistribution} that adds the weight of
     * each value.
     *
     * @param   <KeyType>
     *      The type of the key in the distribution.
     */
    public static class WeightedEstimator<KeyType>
        extends AbstractBatchAndIncrementalLearner<WeightedValue<? extends KeyType>, LogDataDistribution.PMF<KeyType>>
        implements DistributionWeightedEstimator<KeyType, LogDataDistribution.PMF<KeyType>>
    {

        /**
         * Creates a new {@link LogDataDistribution.WeightedEstimator}.
         */
        public WeightedEstimator()
        {
            super();
        }

        @Override
        public LogDataDistribution.PMF<KeyType> createInitialLearnedObject()
        {
            return new LogDataDistribution.PMF<>();
        }

        @Override
        public void update(
            final LogDataDistribution.PMF<KeyType> target,
            final WeightedValue<? extends KeyType> data)
        {
            target.increment(data.getValue(), data.getWeight());
        }

    }

    /**
     * A factory for {@link LogDataDistribution} objects with a given initial
     * capacity.
     *
     * @param   <KeyType>
     *      The type of the key in the distributions.
     */
    public static class DefaultFactory<KeyType>
        extends AbstractCloneableSerializable
        implements Factory<LogDataDistribution<KeyType>>
    {

        /** The initial capacity of the domain of each distribution. */
        protected int initialDomainCapacity;

        /**
         * Creates a new {@link LogDataDistribution.DefaultFactory} with the
         * default initial domain capacity.
         */
        public DefaultFactory()
        {
            this(DEFAULT_INITIAL_CAPACITY);
        }

        /**
         * Creates a new {@link LogDataDistribution.DefaultFactory} with the
         * given initial domain capacity.
         *
         * @param   initialDomainCapacity
         *      The initial capacity of the domain. Must be positive.
         */
        public DefaultFactory(
            final int initialDomainCapacity)
        {
            super();

            this.setInitialDomainCapacity(initialDomainCapacity);
        }

        @Override
        public LogDataDistribution<KeyType> create()
        {
            return new LogDataDistribution<>(this.getInitialDomainCapacity());
        }

        /**
         * Gets the initial capacity of the domain of each distribution.
         *
         * @return
         *      The initial domain capacity. Must be positive.
         */
        public int getInitialDomainCapacity()
        {
            return this.initialDomainCapacity;
        }

        /**
         * Sets the initial capacity of the domain of each distribution.
         *
         * @param   initialDomainCapacity
         *      The initial domain capacity. Must be positive.
         */
        public void setInitialDomainCapacity(
            final int initialDomainCapacity)
        {
            ArgumentChecker.assertIsPositive("initialDomainCapacity",
                initialDomainCapacity);
            this.initialDomainCapacity = initialDomainCapacity;
        }

    }

}
