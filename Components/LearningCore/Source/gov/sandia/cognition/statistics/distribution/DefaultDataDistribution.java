/*
 * File:                DefaultDataDistribution.java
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

package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.collection.AbstractMutableDoubleMap;
import gov.sandia.cognition.collection.ReadOnlyMapView;
import gov.sandia.cognition.factory.Factory;
import gov.sandia.cognition.learning.algorithm.AbstractBatchAndIncrementalLearner;
import gov.sandia.cognition.math.MathUtil;
import gov.sandia.cognition.math.MutableDouble;
import gov.sandia.cognition.statistics.AbstractDataDistribution;
import gov.sandia.cognition.statistics.DataDistribution;
import gov.sandia.cognition.statistics.DistributionEstimator;
import gov.sandia.cognition.statistics.DistributionWeightedEstimator;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import gov.sandia.cognition.util.ArgumentChecker;
import gov.sandia.cognition.util.WeightedValue;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * A default implementation of {@code ScalarDataDistribution} that uses a
 * backing map. It keeps the total of the values as they change, so change them
 * with methods such as {@code set} and {@code increment}, or by setting the
 * value of an entry. The sets and map from {@code entrySet}, {@code keySet}
 * and {@code asMap} cannot be used to add or remove keys.
 * 
 * @param <KeyType>
 * Type of Key in the distribution
 * @author  Justin Basilico
 * @since   3.1.2
 * @see     DefaultCountDistribution
 * @see     LogDataDistribution
 */
public class DefaultDataDistribution<KeyType>
    extends AbstractDataDistribution<KeyType>
{

    /**
     * Default initial capacity, {@value}.
     */
    public static final int DEFAULT_INITIAL_CAPACITY = 10;

    /**
     * Total of the counts in the distribution
     */
    protected double total;

    /**
     * Default constructor
     */
    public DefaultDataDistribution()
    {
        this( DEFAULT_INITIAL_CAPACITY );
    }

    /**
     * Creates a new instance of DefaultDataDistribution
     * @param initialCapacity
     * Initial capacity of the Map
     */
    public DefaultDataDistribution(
        int initialCapacity)
    {
        this( new LinkedHashMap<KeyType, MutableDouble>( initialCapacity), 0.0 );
    }

    /**
     * Creates a new instance of DefaultDataDistribution
     * @param other
     * DataDistribution to copy
     */
    public DefaultDataDistribution(
        final DataDistribution<? extends KeyType> other)
    {
        this(new LinkedHashMap<KeyType, MutableDouble>(other.size()), 0.0);
        this.incrementAll(other);
    }

    /**
     * Creates a new instance of ScalarDataDistribution
     * @param data
     * Data to create the distribution
     */
    public DefaultDataDistribution(
        final Iterable<? extends KeyType> data )
    {
        this();
        this.incrementAll(data);
    }

    /**
     * Creates a new instance of
     * @param map
     * Backing Map that stores the data
     * @param total
     * Sum of all values in the Map
     */
    protected DefaultDataDistribution(
        final Map<KeyType, MutableDouble> map,
        final double total)
    {
        super( map );
        this.total = total;
    }

    @Override
    public DefaultDataDistribution<KeyType> clone()
    {
        DefaultDataDistribution<KeyType> clone =
            (DefaultDataDistribution<KeyType>) super.clone();
        
        // We have to manually reset "total" because super.super.clone
        // calls "incrementAll", which will, in turn, increment the total
        // So we'd end up with twice the total.
        clone.total = this.total;
        return clone;
    }

    @Override
    public double increment(
        KeyType key,
        final double value)
    {
        final MutableDouble entry = this.map.get(key);
        double newValue = 0.0;
        double delta;
        if( entry == null )
        {
            if( value > 0.0 )
            {
                // It's best to avoid this.set() here as it could mess up
                // our total tracker in some subclasses...
                // Also it's more efficient this way (avoid another get)
                this.map.put( key, new MutableDouble(value) );
                newValue = value;
                delta = value;
            }
            else
            {
                delta = 0.0;
            }
        }
        else
        {
            if( entry.value+value >= 0.0 )
            {
                delta = value;
                entry.value += value;
                newValue = entry.value;
            }
            else
            {
                delta = -entry.value;
                entry.value = 0.0;
            }
        }

        this.total += delta;
        return newValue;
    }

    @Override
    public void set(
        final KeyType key,
        final double value)
    {

        // I decided not to call super.set because it would result in me
        // having to perform an extra call to this.map.get
        final MutableDouble entry = this.map.get(key);
        if( entry == null )
        {
            // Only need to allocate if it's not null
            if( value > 0.0 )
            {
                this.map.put( key, new MutableDouble( value ) );
                this.total += value;
            }
        }
        else if( value > 0.0 )
        {
            this.total += value - entry.value;
            entry.value = value;
        }
        else
        {
            this.total -= entry.value;
            entry.value = 0.0;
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
        final MutableDouble removed = this.map.remove(key);
        if (removed == null)
        {
            return 0.0;
        }
        this.total -= removed.value;
        return removed.value;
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
    public Map<KeyType, MutableDouble> asMap()
    {
        return new ReadOnlyMapView<>(this.map, MutableDouble::clone);
    }

    @Override
    public Set<AbstractMutableDoubleMap.Entry<KeyType>> entrySet()
    {
        return new TotalEntrySet();
    }

    @Override
    public Set<KeyType> keySet()
    {
        return Collections.unmodifiableSet(super.keySet());
    }

    @Override
    public double getTotal()
    {
        return this.total;
    }
    
    @Override
    public void clear()
    {
        super.clear();
        this.total = 0.0;
    }

    @Override
    public DistributionEstimator<KeyType, ? extends DataDistribution<KeyType>> getEstimator()
    {
        return new DefaultDataDistribution.Estimator<KeyType>();
    }

    @Override
    public DataDistribution.PMF<KeyType> getProbabilityFunction()
    {
        return new DefaultDataDistribution.PMF<KeyType>(this);
    }

    /**
     * Gets the average value of all keys in the distribution, that is, the
     * total value divided by the number of keys (even zero-value keys)
     * @return
     * Average value of all keys in the distribution
     */
    public double getMeanValue()
    {
        return MathUtil.divideOrZero(this.getTotal(), this.getDomainSize());
    }

    /**
     * The set of entries of the distribution. Setting the value of an entry
     * updates the total. Entries cannot be removed.
     */
    protected class TotalEntrySet
        extends AbstractSet<AbstractMutableDoubleMap.Entry<KeyType>>
    {

        /**
         * Creates a new {@link TotalEntrySet}.
         */
        protected TotalEntrySet()
        {
            super();
        }

        @Override
        public Iterator<AbstractMutableDoubleMap.Entry<KeyType>> iterator()
        {
            final Iterator<Map.Entry<KeyType, MutableDouble>> delegate =
                DefaultDataDistribution.this.map.entrySet().iterator();
            return new Iterator<AbstractMutableDoubleMap.Entry<KeyType>>()
            {

                @Override
                public boolean hasNext()
                {
                    return delegate.hasNext();
                }

                @Override
                public AbstractMutableDoubleMap.Entry<KeyType> next()
                {
                    final Map.Entry<KeyType, MutableDouble> entry =
                        delegate.next();
                    return new TotalEntry(
                        entry.getKey(), entry.getValue());
                }

            };
        }

        @Override
        public int size()
        {
            return DefaultDataDistribution.this.size();
        }

    }

    /**
     * An entry of the distribution. Setting its value calls {@code set} on
     * the distribution, which updates the total.
     */
    protected class TotalEntry
        extends SimpleEntry<KeyType>
    {

        /**
         * Creates a new {@link TotalEntry}.
         *
         * @param   key
         *      The key of the entry.
         * @param   value
         *      The value of the entry, as stored in the distribution.
         */
        protected TotalEntry(
            final KeyType key,
            final MutableDouble value)
        {
            super(key, value);
        }

        @Override
        public void setValue(
            final double value)
        {
            DefaultDataDistribution.this.set(this.key, value);
        }

    }

    /**
     * PMF of the DefaultDataDistribution
     * @param <KeyType>
     * Type of Key in the distribution
     */
    public static class PMF<KeyType>
        extends DefaultDataDistribution<KeyType>
        implements DataDistribution.PMF<KeyType>
    {

        /**
         * Default constructor
         */
        public PMF()
        {
            super();
        }

        /**
         * Copy constructor
         * @param other
         * ScalarDataDistribution to copy
         */
        public PMF(
            final DataDistribution<KeyType> other)
        {
            super(other);
        }

        /**
         * Creates a new instance of DefaultDataDistribution
         * @param initialCapacity
         * Initial capacity of the Map
         */
        public PMF(
            int initialCapacity)
        {
            super( initialCapacity );
        }

        /**
         * Creates a new instance of ScalarDataDistribution
         * @param data
         * Data to create the distribution
         */
        public PMF(
            final Iterable<? extends KeyType> data )
        {
            super( data );
        }

        @Override
        public double logEvaluate(
            KeyType input)
        {
            return this.getLogFraction(input);
        }

        @Override
        public Double evaluate(
            KeyType input)
        {
            return this.getFraction(input);
        }

        @Override
        public DefaultDataDistribution.PMF<KeyType> getProbabilityFunction()
        {
            return this;
        }

    }

    /**
     * Estimator for a DefaultDataDistribution
     * @param <KeyType>
     * Type of Key in the distribution
     */
    public static class Estimator<KeyType>
        extends AbstractBatchAndIncrementalLearner<KeyType, DefaultDataDistribution.PMF<KeyType>>
        implements DistributionEstimator<KeyType, DefaultDataDistribution.PMF<KeyType>>
    {

        /**
         * Default constructor
         */
        public Estimator()
        {
            super();
        }

        @Override
        public DefaultDataDistribution.PMF<KeyType> createInitialLearnedObject()
        {
            return new DefaultDataDistribution.PMF<KeyType>();
        }

        @Override
        public void update(
            final DefaultDataDistribution.PMF<KeyType> target,
            final KeyType data)
        {
            target.increment(data, 1.0);
        }

    }

    /**
     * A weighted estimator for a DefaultDataDistribution
     * @param <KeyType>
     * Type of Key in the distribution
     */
    public static class WeightedEstimator<KeyType>
        extends AbstractBatchAndIncrementalLearner<WeightedValue<? extends KeyType>, DefaultDataDistribution.PMF<KeyType>>
        implements DistributionWeightedEstimator<KeyType,DefaultDataDistribution.PMF<KeyType>>
    {

        /**
         * Default constructor
         */
        public WeightedEstimator()
        {
            super();
        }

        @Override
        public DefaultDataDistribution.PMF<KeyType> createInitialLearnedObject()
        {
            return new DefaultDataDistribution.PMF<KeyType>();
        }

        @Override
        public void update(
            final DefaultDataDistribution.PMF<KeyType> target,
            final WeightedValue<? extends KeyType> data)
        {
            target.increment( data.getValue(), data.getWeight() );
        }
        
    }

    /**
     * A factory for {@code DefaultDataDistribution} objects using some given
     * initial capacity for them.
     *
     * @param   <DataType>
     *      The type of data for the factory.
     */
    public static class DefaultFactory<DataType>
        extends AbstractCloneableSerializable
        implements Factory<DefaultDataDistribution<DataType>>
    {

        /** The initial domain capacity. */
        protected int initialDomainCapacity;

        /**
         * Creates a new {@code DefaultFactory} with a default
         * initial domain capacity.
         */
        public DefaultFactory()
        {
            this(DEFAULT_INITIAL_CAPACITY);
        }

        /**
         * Creates a new {@code DefaultFactory} with a given
         * initial domain capacity.
         *
         * @param   initialDomainCapacity
         *      The initial capacity for the domain. Must be positive.
         */
        public DefaultFactory(
            final int initialDomainCapacity)
        {
            super();

            this.setInitialDomainCapacity(initialDomainCapacity);
        }

        @Override
        public DefaultDataDistribution<DataType> create()
        {
            // Create the histogram.
            return new DefaultDataDistribution<DataType>(
                this.getInitialDomainCapacity());
        }

        /**
         * Gets the initial domain capacity.
         *
         * @return
         *      The initial domain capacity. Must be positive.
         */
        public int getInitialDomainCapacity()
        {
            return this.initialDomainCapacity;
        }

        /**
         * Sets the initial domain capacity.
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
