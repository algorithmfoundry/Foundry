/*
 * File:            ReadOnlyMapView.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.collection;

import gov.sandia.cognition.util.ArgumentChecker;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * A read-only view of a map that converts each value when it is read. It
 * follows later changes to the map, but cannot be used to change it. When the
 * values are mutable, converting them to copies or to immutable values also
 * keeps callers from changing them.
 *
 * @param   <KeyType>
 *      The type of the keys.
 * @param   <InputType>
 *      The type of the values in the map, for example {@code MutableDouble}.
 * @param   <OutputType>
 *      The type of the values in the view, for example {@code Double}.
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class ReadOnlyMapView<KeyType, InputType, OutputType>
    extends AbstractMap<KeyType, OutputType>
{

    /** The map to view. */
    protected final Map<KeyType, InputType> map;

    /** The function that converts each value. */
    protected final Function<? super InputType, ? extends OutputType> converter;

    /**
     * Creates a new {@link ReadOnlyMapView}.
     *
     * @param   map
     *      The map to view. Cannot be null.
     * @param   converter
     *      The function that converts each value. It is not called for null
     *      values, which stay null. Cannot be null.
     */
    public ReadOnlyMapView(
        final Map<KeyType, InputType> map,
        final Function<? super InputType, ? extends OutputType> converter)
    {
        super();

        ArgumentChecker.assertIsNotNull("map", map);
        ArgumentChecker.assertIsNotNull("converter", converter);
        this.map = map;
        this.converter = converter;
    }

    @Override
    public boolean containsKey(
        final Object key)
    {
        return this.map.containsKey(key);
    }

    @Override
    public OutputType get(
        final Object key)
    {
        return this.convert(this.map.get(key));
    }

    @Override
    public Set<Map.Entry<KeyType, OutputType>> entrySet()
    {
        return new EntrySet();
    }

    /**
     * Converts a value from the map.
     *
     * @param   value
     *      The value from the map. May be null.
     * @return
     *      The converted value, or null if the value is null.
     */
    protected OutputType convert(
        final InputType value)
    {
        return (value == null) ? null : this.converter.apply(value);
    }

    /**
     * The set of entries of the view. Entries cannot be changed or removed.
     */
    protected class EntrySet
        extends AbstractSet<Map.Entry<KeyType, OutputType>>
    {

        /**
         * Creates a new {@link EntrySet}.
         */
        protected EntrySet()
        {
            super();
        }

        @Override
        public Iterator<Map.Entry<KeyType, OutputType>> iterator()
        {
            final Iterator<Map.Entry<KeyType, InputType>> delegate =
                ReadOnlyMapView.this.map.entrySet().iterator();
            return new Iterator<Map.Entry<KeyType, OutputType>>()
            {

                @Override
                public boolean hasNext()
                {
                    return delegate.hasNext();
                }

                @Override
                public Map.Entry<KeyType, OutputType> next()
                {
                    final Map.Entry<KeyType, InputType> entry =
                        delegate.next();
                    return new AbstractMap.SimpleImmutableEntry<>(
                        entry.getKey(),
                        ReadOnlyMapView.this.convert(entry.getValue()));
                }

            };
        }

        @Override
        public int size()
        {
            return ReadOnlyMapView.this.map.size();
        }

    }

}
