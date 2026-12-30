/*
 * File:            UniqueBooleanVectorEncoderLearner.java
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.data.feature;

import gov.sandia.cognition.data.convert.number.DefaultBooleanToNumberConverter;
import gov.sandia.cognition.data.convert.vector.DataToVectorEncoder;
import gov.sandia.cognition.data.convert.vector.NumberConverterToVectorAdapter;
import gov.sandia.cognition.data.convert.vector.UniqueBooleanVectorEncoder;
import gov.sandia.cognition.learning.algorithm.BatchLearner;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import gov.sandia.cognition.util.ObjectUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;

/**
 * Learns how to encode categorical data, such as colors or names, as vectors by
 * finding the unique values in the data. The encoder it creates has an element
 * for each unique value, in the order that they first appear. By default, the
 * element for the value being encoded is +1 and the others are -1. To use 1 and
 * 0 instead, which is known as a one-hot encoding, give it a different boolean
 * converter:
 * <pre>
 *     new UniqueBooleanVectorEncoderLearner&lt;String&gt;(
 *         new NumberConverterToVectorAdapter&lt;Boolean&gt;(
 *             new DefaultBooleanToNumberConverter(1.0, 0.0, 0.0)))
 * </pre>
 * A value that is not in the data is encoded as false for every element. Nulls
 * in the data are ignored, since the encoder has its own encoding for null.
 *
 * @param   <InputType>
 *      The type of values to encode. It must implement equals and hashCode.
 * @since   4.1.0
 * @see     UniqueBooleanVectorEncoder
 */
public class UniqueBooleanVectorEncoderLearner<InputType>
    extends AbstractCloneableSerializable
    implements BatchLearner<Collection<? extends InputType>, UniqueBooleanVectorEncoder<InputType>>
{

    /** Encodes whether the input equals each of the unique values. */
    protected DataToVectorEncoder<Boolean> booleanConverter;

    /**
     * Creates a new {@code UniqueBooleanVectorEncoderLearner} that encodes true
     * as +1, false as -1 and null as 0.
     */
    public UniqueBooleanVectorEncoderLearner()
    {
        this(new NumberConverterToVectorAdapter<Boolean>(
            new DefaultBooleanToNumberConverter()));
    }

    /**
     * Creates a new {@code UniqueBooleanVectorEncoderLearner}.
     *
     * @param   booleanConverter
     *      Encodes whether the input equals each of the unique values.
     */
    public UniqueBooleanVectorEncoderLearner(
        final DataToVectorEncoder<Boolean> booleanConverter)
    {
        super();

        this.setBooleanConverter(booleanConverter);
    }

    @Override
    public UniqueBooleanVectorEncoderLearner<InputType> clone()
    {
        @SuppressWarnings("unchecked")
        final UniqueBooleanVectorEncoderLearner<InputType> clone =
            (UniqueBooleanVectorEncoderLearner<InputType>) super.clone();
        clone.booleanConverter = ObjectUtil.cloneSmart(this.booleanConverter);
        return clone;
    }

    /**
     * Creates an encoder for the unique values in the given data.
     *
     * @param   data
     *      The values to encode. Nulls are ignored.
     * @return
     *      A new encoder, which has its own copy of the boolean converter.
     */
    @Override
    public UniqueBooleanVectorEncoder<InputType> learn(
        final Collection<? extends InputType> data)
    {
        final LinkedHashSet<InputType> values = new LinkedHashSet<>(data);
        values.remove(null);
        return new UniqueBooleanVectorEncoder<InputType>(
            new ArrayList<>(values),
            ObjectUtil.cloneSmart(this.booleanConverter));
    }

    /**
     * Gets the converter that encodes whether the input equals each of the
     * unique values.
     *
     * @return
     *      The boolean converter.
     */
    public DataToVectorEncoder<Boolean> getBooleanConverter()
    {
        return this.booleanConverter;
    }

    /**
     * Sets the converter that encodes whether the input equals each of the
     * unique values.
     *
     * @param   booleanConverter
     *      The boolean converter.
     */
    public void setBooleanConverter(
        final DataToVectorEncoder<Boolean> booleanConverter)
    {
        this.booleanConverter = booleanConverter;
    }

}
