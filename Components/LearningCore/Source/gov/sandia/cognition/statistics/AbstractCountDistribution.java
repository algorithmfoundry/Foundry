/*
 * File:            AbstractDataCounter.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2015 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.statistics;

import gov.sandia.cognition.collection.AbstractMutableLongMap;
import gov.sandia.cognition.collection.LongMap;
import gov.sandia.cognition.collection.ScalarMap;
import gov.sandia.cognition.math.MathUtil;
import gov.sandia.cognition.math.MutableLong;
import gov.sandia.cognition.math.matrix.DefaultInfiniteVector;
import gov.sandia.cognition.math.matrix.InfiniteVector;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * An abstract implementation of the {@code CountDistribution} interface.
 *
 * @param   <KeyType>
 *      The type of the key in the map.
 * @author  Justin Basilico
 * @since   4.1.0
 */
public abstract class AbstractCountDistribution<KeyType>
    extends AbstractMutableLongMap<KeyType>
    implements CountDistribution<KeyType>
{

    /**
     * Creates a new {@code AbstractCountDistribution}.
     *
     * @param map
     *      Map that stores the data.
     */
    public AbstractCountDistribution(
        final Map<KeyType, MutableLong> map)
    {
        super(map);
    }

    @Override
    @SuppressWarnings("unchecked")
    public AbstractCountDistribution<KeyType> clone()
    {
        return (AbstractCountDistribution<KeyType>) super.clone();
    }

    @Override
    public int getDomainSize()
    {
        return this.map.size();
    }

    @Override
    public double getEntropy()
    {
        double entropy = 0.0;
        final long total = this.getTotal();
        final double denom = (total != 0.0) ? total : 1.0;
        for (final LongMap.Entry<KeyType> entry : this.entrySet())
        {
            double p = entry.getValue() / denom;
            if (p != 0.0)
            {
                entropy -= p * MathUtil.log2(p);
            }
        }
        return entropy;
    }

    @Override
    public double getLogFraction(
        final KeyType key)
    {
        final long total = this.getTotal();
        return (total != 0) ? (Math.log(this.get(key)) - Math.log(total))
            : Double.NEGATIVE_INFINITY;
    }

    @Override
    public double getFraction(
        final KeyType key)
    {
        final long total = this.getTotal();
        return (total != 0) ? ((double) this.get(key) / total) : 0.0;
    }

    /**
     * {@inheritDoc}
     *
     * Each key is sampled in proportion to its count, so keys with a count of
     * zero are never sampled.
     *
     * @return
     *      A key sampled in proportion to its count, or null if the total
     *      count is zero.
     */
    @Override
    public KeyType sample(
        final Random random)
    {
        final long total = this.getTotal();
        if (total <= 0)
        {
            // There is nothing to sample.
            return null;
        }

        // Pick a position in [0, total) and find the key whose counts cover
        // it. Rounding can only reach the total itself for totals above
        // 2^53, so the minimum keeps the position in range.
        long position = Math.min(
            (long) (random.nextDouble() * total), total - 1);
        for (LongMap.Entry<KeyType> entry : this.entrySet())
        {
            final long count = entry.getValue();
            if (position < count)
            {
                return entry.getKey();
            }
            position -= count;
        }

        // Not reached, since the counts add up to the total.
        return null;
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
     * Each key is sampled in proportion to its count. If the total count is
     * zero, null is added for each sample, as {@link #sample(Random)} returns.
     */
    @Override
    public void sampleInto(
        final Random random,
        final int sampleCount,
        final Collection<? super KeyType> output)
    {
        if (this.getTotal() <= 0)
        {
            // There is nothing to sample.
            for (int i = 0; i < sampleCount; i++)
            {
                output.add(null);
            }
        }
        else
        {
            // Sample from the cumulative counts.
            final int size = this.getDomainSize();
            final double[] cumulativeCounts = new double[size];
            final ArrayList<KeyType> domain = new ArrayList<>(size);
            long cumulativeSum = 0;
            int index = 0;
            for (LongMap.Entry<KeyType> entry : this.entrySet())
            {
                domain.add(entry.getKey());
                cumulativeSum += entry.getValue();
                cumulativeCounts[index] = cumulativeSum;
                index++;
            }

            ProbabilityMassFunctionUtil.sampleMultipleInto(
                cumulativeCounts, domain, random, sampleCount, output);
        }
    }


    @Override
    public InfiniteVector<KeyType> toInfiniteVector()
    {
        final DefaultInfiniteVector<KeyType> result =
            new DefaultInfiniteVector<>(this.size());

        for (LongMap.Entry<KeyType> entry : this.entrySet())
        {
            result.set(entry.getKey(), entry.getValue());
        }

        return result;
    }

    /**
     * {@inheritDoc}
     *
     * Each value is rounded to the nearest count, and values that are not
     * positive leave no count.
     */
    @Override
    public void fromInfiniteVector(
        final InfiniteVector<? extends KeyType> vector)
    {
        this.clear();

        for (ScalarMap.Entry<? extends KeyType> entry : vector.entrySet())
        {
            this.set(entry.getKey(), Math.round(entry.getValue()));
        }
    }

    @Override
    public long getMaxValue()
    {
        if (this.getTotal() <= 0)
        {
            return 0;
        }
        else
        {
            return super.getMaxValue();
        }
    }

    @Override
    public long getMinValue()
    {
        if (this.getTotal() <= 0)
        {
            return 0;
        }
        else
        {
            return super.getMinValue();
        }
    }

    @Override
    public Set<KeyType> getDomain()
    {
        return this.keySet();
    }

}
