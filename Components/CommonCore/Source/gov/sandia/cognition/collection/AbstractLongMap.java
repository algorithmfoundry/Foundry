/*
 * File:            AbstractLongMap.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2015 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.collection;

import gov.sandia.cognition.util.AbstractCloneableSerializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * An abstract implementation of the {@link LongMap} interface.
 *
 * @param   <KeyType>
 *      The type of the key in the map.
 * @author  Justin Basilico
 * @since   4.1.0
 */
public abstract class AbstractLongMap<KeyType>
    extends AbstractCloneableSerializable
    implements LongMap<KeyType>
{

    /**
     * Creates a new {@link AbstractLongMap}.
     */
    public AbstractLongMap()
    {
        super();
    }

    @Override
    public void setAll(
        final Iterable<? extends KeyType> keys,
        final long value)
    {
        for (KeyType key : keys)
        {
            this.set(key, value);
        }
    }

    @Override
    public void setAll(
        final LongMap<? extends KeyType> other)
    {
        for (Entry<? extends KeyType> entry : other.entrySet())
        {
            this.set(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public long increment(
        final KeyType key)
    {
        return this.increment(key, 1);
    }

    @Override
    public long increment(
        final KeyType key,
        final long value)
    {
        final long newValue = this.get(key) + value;
        this.set(key, newValue);
        return newValue;
    }

    @Override
    public void incrementAll(
        final Iterable<? extends KeyType> keys)
    {
        for (KeyType key : keys)
        {
            this.increment(key);
        }
    }

    @Override
    public void incrementAll(
        final LongMap<? extends KeyType> other)
    {
        for (Entry<? extends KeyType> entry : other.entrySet())
        {
            this.increment(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public long decrement(
        final KeyType key)
    {
        return this.decrement(key, 1);
    }

    @Override
    public long decrement(
        final KeyType key,
        final long value)
    {
        return this.increment(key, -value);
    }

    @Override
    public void decrementAll(
        final Iterable<? extends KeyType> keys)
    {
        for (KeyType key : keys)
        {
            this.decrement(key);
        }
    }

    @Override
    public void decrementAll(
        final LongMap<? extends KeyType> other)
    {
        for (Entry<? extends KeyType> entry : other.entrySet())
        {
            this.decrement(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public long getMaxValue()
    {
        long maxValue = Long.MIN_VALUE;

        for (Entry<KeyType> entry : this.entrySet())
        {
            final long value = entry.getValue();
            if (value > maxValue)
            {
                maxValue = value;
            }
        }

        return maxValue;
    }

    @Override
    public long getMinValue()
    {
        long minValue = Long.MAX_VALUE;

        for (Entry<KeyType> entry : this.entrySet())
        {
            final long value = entry.getValue();
            if (value < minValue)
            {
                minValue = value;
            }
        }

        return minValue;
    }

    @Override
    public boolean isEmpty()
    {
        return this.size() == 0;
    }

    @Override
    public KeyType getMaxValueKey()
    {
        long maxValue = Long.MIN_VALUE;
        KeyType maxKey = null;
        // The key can be null, so it doesn't show if there is one yet.
        boolean found = false;

        for (Entry<KeyType> entry : this.entrySet())
        {
            final KeyType key = entry.getKey();
            final long value = entry.getValue();
            if (!found || value > maxValue)
            {
                maxKey = key;
                maxValue = value;
                found = true;
            }
        }

        return maxKey;
    }

    @Override
    public Set<KeyType> getMaxValueKeys()
    {
        long maxValue = Long.MIN_VALUE;
        final LinkedHashSet<KeyType> maxKeys = new LinkedHashSet<>();

        for (Entry<KeyType> entry : this.entrySet())
        {
            final KeyType key = entry.getKey();
            final long value = entry.getValue();
            if (value > maxValue)
            {
                maxKeys.clear();
                maxValue = value;
                maxKeys.add(key);
            }
            else if (value == maxValue)
            {
                maxKeys.add(key);
            }
        }

        return maxKeys;
    }

    @Override
    public KeyType getMinValueKey()
    {
        long minValue = Long.MAX_VALUE;
        KeyType minKey = null;
        // The key can be null, so it doesn't show if there is one yet.
        boolean found = false;

        for (Entry<KeyType> entry : this.entrySet())
        {
            final KeyType key = entry.getKey();
            final long value = entry.getValue();
            if (!found || value < minValue)
            {
                minKey = key;
                minValue = value;
                found = true;
            }
        }

        return minKey;
    }

    @Override
    public Set<KeyType> getMinValueKeys()
    {
        long minValue = Long.MAX_VALUE;
        final LinkedHashSet<KeyType> minKeys = new LinkedHashSet<>();

        for (Entry<KeyType> entry : this.entrySet())
        {
            final KeyType key = entry.getKey();
            final long value = entry.getValue();
            if (value < minValue)
            {
                minKeys.clear();
                minValue = value;
                minKeys.add(key);
            }
            else if (value == minValue)
            {
                minKeys.add(key);
            }
        }

        return minKeys;
    }

    @Override
    public List<KeyType> getTopValueKeys(
        final int k)
    {
        return this.findFirstKeys(k, (first, second) ->
            Long.compare(second.getValue(), first.getValue()));
    }

    @Override
    public List<KeyType> getBottomValueKeys(
        final int k)
    {
        return this.findFirstKeys(k, (first, second) ->
            Long.compare(first.getValue(), second.getValue()));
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
        final Comparator<Entry<KeyType>> comparator)
    {
        final List<Entry<KeyType>> entries =
            CollectionUtil.findFirstK(this.entrySet(), k, comparator);
        final ArrayList<KeyType> result = new ArrayList<>(entries.size());
        for (Entry<KeyType> entry : entries)
        {
            result.add(entry.getKey());
        }
        return result;
    }

}
