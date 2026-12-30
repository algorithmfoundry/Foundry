/*
 * File:            CogxelWeightedInputOutputPairConverterTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.framework.learning.converter;

import gov.sandia.cognition.framework.CogxelState;
import gov.sandia.cognition.framework.DefaultSemanticIdentifierMap;
import gov.sandia.cognition.framework.DefaultSemanticLabel;
import gov.sandia.cognition.framework.SemanticIdentifierMap;
import gov.sandia.cognition.framework.SemanticLabel;
import gov.sandia.cognition.framework.lite.CogxelStateLite;
import gov.sandia.cognition.learning.data.DefaultWeightedInputOutputPair;
import gov.sandia.cognition.learning.data.WeightedInputOutputPair;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link CogxelWeightedInputOutputPairConverter}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class CogxelWeightedInputOutputPairConverterTest
    extends Object
{

    /** The label for the input. */
    protected SemanticLabel inputLabel = new DefaultSemanticLabel("input");

    /** The label for the output. */
    protected SemanticLabel outputLabel = new DefaultSemanticLabel("output");

    /** The label for the weight. */
    protected SemanticLabel weightLabel = new DefaultSemanticLabel("weight");

    /** The map that the converters use. */
    protected SemanticIdentifierMap map = new DefaultSemanticIdentifierMap();

    /**
     * Creates a new test.
     */
    public CogxelWeightedInputOutputPairConverterTest()
    {
        super();
    }

    /**
     * Creates a converter for a weighted pair of numbers.
     *
     * @return
     *      The converter.
     */
    protected CogxelWeightedInputOutputPairConverter<Double, Double>
        createInstance()
    {
        final CogxelWeightedInputOutputPairConverter<Double, Double> result =
            new CogxelWeightedInputOutputPairConverter<>(
                new CogxelDoubleConverter(this.inputLabel),
                new CogxelDoubleConverter(this.outputLabel),
                new CogxelDoubleConverter(this.weightLabel));
        result.setSemanticIdentifierMap(this.map);
        return result;
    }

    /**
     * Test of constructors, of class CogxelWeightedInputOutputPairConverter.
     */
    @Test
    public void testConstructors()
    {
        CogxelWeightedInputOutputPairConverter<Double, Double> instance =
            new CogxelWeightedInputOutputPairConverter<>();
        assertNull(instance.getPairConverter().getInputConverter());
        assertNull(instance.getPairConverter().getOutputConverter());
        assertNull(instance.getWeightConverter());
        assertNull(instance.getSemanticIdentifierMap());

        final CogxelDoubleConverter input =
            new CogxelDoubleConverter(this.inputLabel);
        final CogxelDoubleConverter output =
            new CogxelDoubleConverter(this.outputLabel);
        final CogxelDoubleConverter weight =
            new CogxelDoubleConverter(this.weightLabel);
        instance = new CogxelWeightedInputOutputPairConverter<>(
            input, output, weight);
        assertSame(input, instance.getPairConverter().getInputConverter());
        assertSame(output, instance.getPairConverter().getOutputConverter());
        assertSame(weight, instance.getWeightConverter());
    }

    /**
     * Test of clone method, of class CogxelWeightedInputOutputPairConverter.
     */
    @Test
    public void testClone()
    {
        final CogxelWeightedInputOutputPairConverter<Double, Double> instance =
            this.createInstance();
        final CogxelWeightedInputOutputPairConverter<Double, Double> clone =
            instance.clone();
        assertNotSame(instance.getPairConverter(), clone.getPairConverter());
        assertEquals(instance.getPairConverter(), clone.getPairConverter());
        assertNotSame(instance.getWeightConverter(),
            clone.getWeightConverter());
        assertEquals(instance.getWeightConverter(),
            clone.getWeightConverter());
    }

    /**
     * Test of toCogxels and fromCogxels methods, of class
     * CogxelWeightedInputOutputPairConverter.
     */
    @Test
    public void testToAndFromCogxels()
    {
        final CogxelWeightedInputOutputPairConverter<Double, Double> instance =
            this.createInstance();
        final CogxelState cogxels = new CogxelStateLite();
        instance.toCogxels(
            new DefaultWeightedInputOutputPair<>(3.0, -4.0, 0.5), cogxels);
        assertEquals(3.0, cogxels.getCogxelActivation(
            this.map.findIdentifier(this.inputLabel)), 0.0);
        assertEquals(-4.0, cogxels.getCogxelActivation(
            this.map.findIdentifier(this.outputLabel)), 0.0);
        assertEquals(0.5, cogxels.getCogxelActivation(
            this.map.findIdentifier(this.weightLabel)), 0.0);

        final WeightedInputOutputPair<Double, Double> result =
            instance.fromCogxels(cogxels);
        assertEquals(3.0, result.getInput(), 0.0);
        assertEquals(-4.0, result.getOutput(), 0.0);
        assertEquals(0.5, result.getWeight(), 0.0);
    }

    /**
     * Test of setSemanticIdentifierMap method, of class
     * CogxelWeightedInputOutputPairConverter.
     */
    @Test
    public void testSetSemanticIdentifierMap()
    {
        final CogxelWeightedInputOutputPairConverter<Double, Double> instance =
            this.createInstance();
        final SemanticIdentifierMap other = new DefaultSemanticIdentifierMap();
        instance.setSemanticIdentifierMap(other);
        assertSame(other, instance.getSemanticIdentifierMap());
        assertSame(other, instance.getPairConverter().getInputConverter()
            .getSemanticIdentifierMap());
        assertSame(other, instance.getPairConverter().getOutputConverter()
            .getSemanticIdentifierMap());
        assertSame(other,
            instance.getWeightConverter().getSemanticIdentifierMap());
    }

}
