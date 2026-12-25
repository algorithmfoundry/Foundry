
/*
 * File:                AbstractLogNumberMap.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Incremental Learning Core
 *
 * Copyright July 11, 2012, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. Export
 * of this program may require a license from the United States Government.
 *
 */
package gov.sandia.cognition.collection;

import gov.sandia.cognition.math.LogNumber;
import gov.sandia.cognition.math.matrix.InfiniteVector;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A partial implementation of a ScalarMap with a LogNumber value, which can
 * hold positive and negative values that are too small or too large for a
 * double. Values can be given directly, or as a LogNumber through
 * {@link #setLog}, {@link #incrementLog} and {@link #decrementLog}. Changes and
 * comparisons are done with the logarithms, so they do not lose such values.
 * @param <KeyType>
 * Type of key in the Map
 * @author Kevin R. Dixon
 * @since  3.4.2
 */
public class AbstractLogNumberMap<KeyType>
    extends AbstractScalarMap<KeyType,LogNumber>
{

    /** 
     * Creates a new instance of AbstractLogNumberMap
     * @param   map
     *      The backing map that the data is stored in.
     */
    public AbstractLogNumberMap(
        final Map<KeyType, LogNumber> map )
    {
        super( map );
    }
 
    @Override
    public AbstractLogNumberMap<KeyType> clone()
    {
        return (AbstractLogNumberMap<KeyType>) super.clone();
    }

    @Override
    public double get(
        KeyType key)
    {
        final LogNumber value = this.map.get(key);
        if( value == null )
        {
            return 0.0;
        }
        else
        {
            return value.doubleValue();
        }
    }

    /**
     * Gets the LogNumber at the given key. It is the one stored in the map, so
     * changing it changes the map.
     * @param key
     * Key to get from the Map
     * @return
     * Gets the LogNumber from the Map, null if no entry at the given key.
     */
    public LogNumber getLog(
        KeyType key )
    {
        return this.map.get(key);
    }
    

    @Override
    public void set(
        KeyType key,
        double value)
    {
        this.setLog(key, LogNumber.createFromValue(value));
    }

    /**
     * Sets the LogNumber at the given key. As for the other values, a zero is
     * only stored if the key is already in the map.
     * @param key
     * Key to set into the Map
     * @param logValue
     * The value to set, which is copied into the Map
     */
    public void setLog(
        KeyType key,
        LogNumber logValue )
    {
        final LogNumber entry = this.map.get(key);
        if( entry != null )
        {
            entry.setNegative( logValue.isNegative() );
            entry.setLogValue( logValue.getLogValue() );
        }
        else if( !logValue.isZero() )
        {
            this.map.put( key, logValue.clone() );
        }
    }

    @Override
    public void setAll(
        final ScalarMap<? extends KeyType> other)
    {
        for (ScalarMap.Entry<? extends KeyType> entry : other.entrySet())
        {
            this.setLog(entry.getKey(), getLog(entry));
        }
    }

    @Override
    public double increment(
        final KeyType key,
        final double value)
    {
        this.incrementLog(key, LogNumber.createFromValue(value));
        return this.get(key);
    }

    /**
     * Adds a LogNumber to the value of the given key.
     *
     * @param   key
     *      The key.
     * @param   logValue
     *      The value to add, which can be negative. It is not changed.
     * @since   4.1.0
     */
    public void incrementLog(
        final KeyType key,
        final LogNumber logValue)
    {
        final LogNumber entry = this.map.get(key);
        if (entry == null)
        {
            this.setLog(key, logValue);
        }
        else
        {
            entry.plusEquals(logValue);
        }
    }

    @Override
    public void incrementAll(
        final ScalarMap<? extends KeyType> other)
    {
        for (ScalarMap.Entry<? extends KeyType> entry : other.entrySet())
        {
            this.incrementLog(entry.getKey(), getLog(entry));
        }
    }

    /**
     * Subtracts a LogNumber from the value of the given key.
     *
     * @param   key
     *      The key.
     * @param   logValue
     *      The value to subtract, which can be negative. It is not changed.
     * @since   4.1.0
     */
    public void decrementLog(
        final KeyType key,
        final LogNumber logValue)
    {
        this.incrementLog(key, logValue.negative());
    }

    @Override
    public void decrementAll(
        final ScalarMap<? extends KeyType> other)
    {
        for (ScalarMap.Entry<? extends KeyType> entry : other.entrySet())
        {
            this.decrementLog(entry.getKey(), getLog(entry));
        }
    }

    /**
     * Gets the value of an entry of any scalar map as a LogNumber.
     *
     * @param   entry
     *      The entry.
     * @return
     *      The value of the entry.
     */
    private static LogNumber getLog(
        final ScalarMap.Entry<?> entry)
    {
        return entry instanceof Entry ? ((Entry<?>) entry).getLog()
            : LogNumber.createFromValue(entry.getValue());
    }

    /**
     * Removes the entries with a value of zero from the map.
     *
     * @since   4.1.0
     */
    public void compact()
    {
        this.map.values().removeIf(LogNumber::isZero);
    }

    @Override
    public KeyType getMaxValueKey()
    {
        final List<KeyType> keys = this.getTopValueKeys(1);
        return keys.isEmpty() ? null : keys.get(0);
    }

    @Override
    public Set<KeyType> getMaxValueKeys()
    {
        return this.findEqualKeys(this.getTopValueKeys(1));
    }

    @Override
    public KeyType getMinValueKey()
    {
        final List<KeyType> keys = this.getBottomValueKeys(1);
        return keys.isEmpty() ? null : keys.get(0);
    }

    @Override
    public Set<KeyType> getMinValueKeys()
    {
        return this.findEqualKeys(this.getBottomValueKeys(1));
    }

    @Override
    public List<KeyType> getTopValueKeys(
        final int k)
    {
        return this.findFirstKeys(k, Comparator.reverseOrder());
    }

    @Override
    public List<KeyType> getBottomValueKeys(
        final int k)
    {
        return this.findFirstKeys(k, Comparator.naturalOrder());
    }

    /**
     * Finds the keys of the first k values in the given order, ignoring values
     * that are not a number.
     *
     * @param   k
     *      The maximum number of keys to get. Cannot be negative.
     * @param   order
     *      The order for the values.
     * @return
     *      A new list of the keys in order.
     */
    private List<KeyType> findFirstKeys(
        final int k,
        final Comparator<LogNumber> order)
    {
        // Put the values that are not a number last.
        final Comparator<Entry<KeyType>> comparator =
            Comparator.comparing(entry -> isNaN(entry.getLog()));
        final List<Entry<KeyType>> entries = CollectionUtil.findFirstK(
            this.entrySet(), k, comparator.thenComparing(Entry::getLog, order));
        final ArrayList<KeyType> result = new ArrayList<>(entries.size());
        for (Entry<KeyType> entry : entries)
        {
            if (!isNaN(entry.getLog()))
            {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    /**
     * Finds all the keys with the same value as the first of the given keys.
     *
     * @param   keys
     *      The keys, of which only the first is used.
     * @return
     *      A new set of the keys, which is empty if there are no given keys.
     */
    private Set<KeyType> findEqualKeys(
        final List<KeyType> keys)
    {
        final LinkedHashSet<KeyType> result = new LinkedHashSet<>();
        if (!keys.isEmpty())
        {
            final LogNumber value = this.map.get(keys.get(0));
            for (Entry<KeyType> entry : this.entrySet())
            {
                if (value.compareTo(entry.getLog()) == 0)
                {
                    result.add(entry.getKey());
                }
            }
        }
        return result;
    }

    /**
     * Determines if a value is not a number.
     *
     * @param   value
     *      The value.
     * @return
     *      True if the value is not a number.
     */
    private static boolean isNaN(
        final LogNumber value)
    {
        return Double.isNaN(value.getLogValue());
    }

    @Override
    public Set<Entry<KeyType>> entrySet()
    {
        return new SimpleEntrySet<KeyType>( this.map );
    }

    /**
     * Simple Entry Set for AbstractLogNumberMap
     * @param <KeyType>
     *      The type of the key in the map.
     */
    protected static class SimpleEntrySet<KeyType>
        extends AbstractSet<Entry<KeyType>>
    {

        /**
         * Backing map
         */
        protected Map<KeyType,LogNumber> map;

        /**
         * Creates a new instance of SimpleEntrySet
         * @param map
         * Backing map
         */
        public SimpleEntrySet(
            Map<KeyType, LogNumber> map)
        {
            this.map = map;
        }

        @Override
        public Iterator<Entry<KeyType>> iterator()
        {
            return new SimpleIterator<KeyType>( map.entrySet().iterator() );
        }

        @Override
        public int size()
        {
            return map.size();
        }

    }

    /**
     * Simple iterator for AbstractLogNumberMap
     * @param <KeyType>
     *      The type of the key in the map.
     */
    protected static class SimpleIterator<KeyType>
        implements Iterator<Entry<KeyType>>
    {

        /**
         * Iterator that does all the work
         */
        private Iterator<? extends Map.Entry<KeyType, LogNumber>> delegate;

        /**
         * Default constructor
         * @param delegate
         * Iterator that does all the work
         */
        public SimpleIterator(
            Iterator<? extends Map.Entry<KeyType, LogNumber>> delegate )
        {
            this.delegate = delegate;
        }

        @Override
        public boolean hasNext()
        {
            return this.delegate.hasNext();
        }

        @Override
        public Entry<KeyType> next()
        {
            Map.Entry<KeyType,LogNumber> entry = this.delegate.next();
            return new SimpleEntry<KeyType>(
                entry.getKey(), entry.getValue() );
        }

        @Override
        public void remove()
        {
            this.delegate.remove();
        }

    }

    /**
     * An entry of the map, which also gives its value as a LogNumber.
     *
     * @param   <KeyType>
     *      The type of the key in the map.
     * @since   4.1.0
     */
    public interface Entry<KeyType>
        extends ScalarMap.Entry<KeyType>, InfiniteVector.Entry<KeyType>
    {

        /**
         * Gets the value as a LogNumber. It is the one stored in the map, so
         * changing it changes the map.
         *
         * @return
         *      The value.
         */
        public LogNumber getLog();

    }

    /**
     * Entry for the AbstractLogNumberMap
     * @param <KeyType>
     *      The type of the key in the map.
     */
    protected static class SimpleEntry<KeyType>
        implements Entry<KeyType>
    {

        /**
         * Key associated with this entry
         */
        protected KeyType key;

        /**
         * Value associated with the entry
         */
        protected LogNumber value;

        /**
         * Creates a new instance of SimpleEntry
         * @param key
         * Key represented by the Entry
         * @param value
         * Value associated with the Entry
         */
        public SimpleEntry(
            final KeyType key,
            final LogNumber value )
        {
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
            return value.getValue();
        }

        @Override
        public LogNumber getLog()
        {
            return this.value;
        }

        @Override
        public void setValue(
            double value)
        {
            this.value.setValue(value);
        }

    }

}
