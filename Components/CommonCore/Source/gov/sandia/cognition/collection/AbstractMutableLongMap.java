/*
 * File:            AbstractMutableLongMap.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2015 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.collection;

import gov.sandia.cognition.math.MutableLong;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;


/**
 * A partial implementation of the {@link LongMap} interface using a
 * {@link MutableLong} value.
 *
 * @param   <KeyType>
 *      The type of the key in the map.
 * @author  Justin Basilico
 * @since   4.1.0
 */
public abstract class AbstractMutableLongMap<KeyType>
    extends AbstractLongMap<KeyType>
{

    /**
     * Map backing that performs the storage.
     */
    protected Map<KeyType, MutableLong> map;

    /**
     * Creates a new instance of {@link AbstractMutableLongMap}.
     *
     * @param   map
     *      The backing map that the data is stored in.
     */
    public AbstractMutableLongMap(
        final Map<KeyType, MutableLong> map)
    {
        super();

        this.map = map;
    }

    @Override
    public AbstractMutableLongMap<KeyType> clone()
    {
        @SuppressWarnings("unchecked")
        final AbstractMutableLongMap<KeyType> clone =
            (AbstractMutableLongMap<KeyType>) super.clone();
        // NOTE: there is the potential for a problem if this.map isn't a
        // LinkedHashMap!
        clone.map = new LinkedHashMap<>(this.size());
        clone.incrementAll(this);
        return clone;
    }

    @Override
    public Map<KeyType, Long> asMap()
    {
        return new ReadOnlyMapView<>(this.map, MutableLong::longValue);
    }

    /**
     * Removes entries from the map with value of 0.
     */
    public void compact()
    {
        this.map.values().removeIf(value -> value.value == 0);
    }

    @Override
    public long get(
        final KeyType key)
    {
        final MutableLong entry = this.map.get(key);
        if (entry == null)
        {
            return 0;
        }
        else
        {
            return entry.value;
        }
    }

    @Override
    public void set(
        final KeyType key,
        final long value)
    {
        final MutableLong entry = this.map.get(key);
        if (entry == null)
        {
            // Only allocate an entry for a nonzero value.
            if (value != 0)
            {
                this.map.put(key, new MutableLong(value));
            }
        }
        else
        {
            // Note: Setting a value to 0 keeps its entry, so that a key
            // that goes to 0 and back does not reallocate. Call compact() to
            // remove such entries.
            entry.value = value;
        }
    }

    @Override
    public long increment(
        final KeyType key,
        final long value)
    {
        final MutableLong entry = this.map.get(key);
        long newValue;
        if (entry == null)
        {
            if (value != 0)
            {
                // Put directly rather than calling set, to avoid another
                // lookup.
                this.map.put(key, new MutableLong(value));
            }
            newValue = value;
        }
        else
        {
            entry.value += value;
            newValue = entry.value;
        }
        return newValue;
    }

    @Override
    public void clear()
    {
        this.map.clear();
    }

    @Override
    public Set<? extends LongMap.Entry<KeyType>> entrySet()
    {
        return new SimpleEntrySet<>(this);
    }

    @Override
    public Set<KeyType> keySet()
    {
        return Collections.unmodifiableSet(this.map.keySet());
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

    /**
     * The set of entries of an {@link AbstractMutableLongMap}. Setting the
     * value of an entry calls {@code set} on the map, so subclasses that
     * keep other state, such as a total, stay consistent. Entries cannot be
     * removed.
     *
     * @param   <KeyType>
     *      The type of the key in the map.
     */
    protected static class SimpleEntrySet<KeyType>
        extends AbstractSet<SimpleEntry<KeyType>>
    {

        /** The map that the entries are from. */
        protected AbstractMutableLongMap<KeyType> owner;

        /**
         * Creates a new {@link SimpleEntrySet}.
         *
         * @param   owner
         *      The map that the entries are from.
         */
        public SimpleEntrySet(
            final AbstractMutableLongMap<KeyType> owner)
        {
            super();

            this.owner = owner;
        }

        @Override
        public Iterator<SimpleEntry<KeyType>> iterator()
        {
            final Iterator<Map.Entry<KeyType, MutableLong>> delegate =
                this.owner.map.entrySet().iterator();
            return new Iterator<SimpleEntry<KeyType>>()
            {

                @Override
                public boolean hasNext()
                {
                    return delegate.hasNext();
                }

                @Override
                public SimpleEntry<KeyType> next()
                {
                    final Map.Entry<KeyType, MutableLong> entry =
                        delegate.next();
                    return new SimpleEntry<>(SimpleEntrySet.this.owner,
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
     * An entry of an {@link AbstractMutableLongMap}.
     *
     * @param   <KeyType>
     *      The type of the key in the map.
     */
    protected static class SimpleEntry<KeyType>
        extends Object
        implements LongMap.Entry<KeyType>
    {

        /** The map that the entry is from. */
        protected AbstractMutableLongMap<KeyType> owner;

        /** The key of the entry. */
        protected KeyType key;

        /** The value of the entry, as stored in the map. */
        protected MutableLong value;

        /**
         * Creates a new {@link SimpleEntry}.
         *
         * @param   owner
         *      The map that the entry is from.
         * @param   key
         *      The key of the entry.
         * @param   value
         *      The value of the entry, as stored in the map.
         */
        public SimpleEntry(
            final AbstractMutableLongMap<KeyType> owner,
            final KeyType key,
            final MutableLong value)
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
        public long getValue()
        {
            return this.value.value;
        }

        @Override
        public void setValue(
            final long value)
        {
            this.owner.set(this.key, value);
        }

    }

}
