/*
 * File:                AbstractScalarMap.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Incremental Learning Core
 * 
 * Copyright June 15, 2011, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 *
 */

package gov.sandia.cognition.collection;

import gov.sandia.cognition.util.AbstractCloneableSerializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Partial implementation of ScalarMap
 * 
 * @param <KeyType>
 *      The type of the key in the Map.
 * @param <NumberType> 
 *      the type of Number in the Map.
 * @author  Justin Basilico
 * @since   3.2.1
 */
public abstract class AbstractScalarMap<KeyType,NumberType extends Number>
    extends AbstractCloneableSerializable
    implements ScalarMap<KeyType>
{

    /**
     * Map backing that performs the storage.
     */
    protected Map<KeyType,NumberType> map;    
    
    /** 
     * Creates a new instance of AbstractScalarMap 
     * @param   map
     *      The backing map that the data is stored in.
     */
    public AbstractScalarMap(
        final Map<KeyType,NumberType> map )
    {
        super();
        this.map = map;
    }
    
    @Override
    public AbstractScalarMap<KeyType,NumberType> clone()
    {
        @SuppressWarnings("unchecked")
        AbstractScalarMap<KeyType,NumberType> clone =
            (AbstractScalarMap<KeyType,NumberType>) super.clone();
        clone.map = new LinkedHashMap<KeyType, NumberType>( this.size() );
        clone.setAll(this);
        return clone;
    }    
    
    @Override
    public Map<KeyType,NumberType> asMap()
    {
        return this.map;
    }

    @Override
    public void setAll(
        final Iterable<? extends KeyType> keys,
        final double value)
    {
        for (KeyType key : keys)
        {
            this.set(key, value);
        }
    }

    @Override
    public void setAll(
        final ScalarMap<? extends KeyType> other)
    {
        for (Entry<? extends KeyType> entry : other.entrySet())
        {
            this.set(entry.getKey(), entry.getValue());
        }
    }
    
    @Override
    public double increment(
        final KeyType key)
    {
        return this.increment(key, 1.0);
    }

    @Override
    public double increment(
        final KeyType key,
        final double value)
    {
        final double newValue = this.get(key) + value;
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
        final ScalarMap<? extends KeyType> other)
    {
        for (Entry<? extends KeyType> entry : other.entrySet())
        {
            this.increment(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public double decrement(
        final KeyType key)
    {
        return this.decrement(key, 1.0);
    }

    @Override
    public double decrement(
        final KeyType key,
        final double value)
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
        final ScalarMap<? extends KeyType> other)
    {
        for (Entry<? extends KeyType> entry : other.entrySet())
        {
            this.decrement(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public double getMaxValue()
    {
        double maxValue = Double.NEGATIVE_INFINITY;

        for (Entry<KeyType> entry : this.entrySet())
        {
            final double value = entry.getValue();
            if (value > maxValue)
            {
                maxValue = value;
            }
        }

        return maxValue;
    }

    @Override
    public double getMinValue()
    {
        double minValue = Double.POSITIVE_INFINITY;

        for (Entry<KeyType> entry : this.entrySet())
        {
            final double value = entry.getValue();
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
        return this.map.isEmpty();
    }

    @Override
    public KeyType getMaxValueKey()
    {
        double maxValue = Double.NEGATIVE_INFINITY;
        KeyType maxKey = null;
        // The key can be null, so it doesn't show if there is one yet.
        boolean found = false;

        for (Entry<KeyType> entry : this.entrySet())
        {
            final KeyType key = entry.getKey();
            final double value = entry.getValue();
            // A value of NaN is ignored.
            if (   !Double.isNaN(value)
                && (!found || value > maxValue))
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
        double maxValue = Double.NEGATIVE_INFINITY;
        final LinkedHashSet<KeyType> maxKeys = new LinkedHashSet<KeyType>();

        for (Entry<KeyType> entry : this.entrySet())
        {
            final KeyType key = entry.getKey();
            final double value = entry.getValue();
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
        double minValue = Double.POSITIVE_INFINITY;
        KeyType minKey = null;
        // The key can be null, so it doesn't show if there is one yet.
        boolean found = false;

        for (Entry<KeyType> entry : this.entrySet())
        {
            final KeyType key = entry.getKey();
            final double value = entry.getValue();
            // A value of NaN is ignored.
            if (   !Double.isNaN(value)
                && (!found || value < minValue))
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
        double minValue = Double.POSITIVE_INFINITY;
        final LinkedHashSet<KeyType> minKeys = new LinkedHashSet<KeyType>();

        for (Entry<KeyType> entry : this.entrySet())
        {
            final KeyType key = entry.getKey();
            final double value = entry.getValue();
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
        // Subtracting from zero reverses the order but keeps NaN last, and
        // makes 0.0 and -0.0 equal.
        return this.findFirstKeys(k,
            Comparator.comparingDouble(entry -> 0.0 - entry.getValue()));
    }

    @Override
    public List<KeyType> getBottomValueKeys(
        final int k)
    {
        // Adding to zero makes 0.0 and -0.0 equal. NaN is last.
        return this.findFirstKeys(k,
            Comparator.comparingDouble(entry -> 0.0 + entry.getValue()));
    }

    /**
     * Finds the keys of the first k entries in the order of the given
     * comparator, leaving out the ones whose value is NaN.
     *
     * @param   k
     *      The maximum number of keys. Cannot be negative.
     * @param   comparator
     *      The comparator for the entries. Must put NaN values last.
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
            if (!Double.isNaN(entry.getValue()))
            {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    @Override
    public void clear()
    {
        this.map.clear();
    }

    @Override
    public Set<KeyType> keySet()
    {
        return this.map.keySet();
    }

    @Override
    public boolean containsKey(
        final KeyType key)
    {
        return this.map.containsKey(key);
    }

    @Override
    public int size()
    {
        return this.map.size();
    }

}
