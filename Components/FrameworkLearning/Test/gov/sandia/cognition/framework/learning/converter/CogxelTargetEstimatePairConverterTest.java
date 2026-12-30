/*
 * File:            CogxelTargetEstimatePairConverterTest.java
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
import gov.sandia.cognition.learning.data.DefaultTargetEstimatePair;
import gov.sandia.cognition.learning.data.TargetEstimatePair;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link CogxelTargetEstimatePairConverter}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class CogxelTargetEstimatePairConverterTest
    extends Object
{

    /** The label for the target. */
    protected SemanticLabel targetLabel = new DefaultSemanticLabel("target");

    /** The label for the estimate. */
    protected SemanticLabel estimateLabel =
        new DefaultSemanticLabel("estimate");

    /** The map that the converters use. */
    protected SemanticIdentifierMap map = new DefaultSemanticIdentifierMap();

    /**
     * Creates a new test.
     */
    public CogxelTargetEstimatePairConverterTest()
    {
        super();
    }

    /**
     * Creates a converter for a pair of numbers.
     *
     * @return
     *      The converter.
     */
    protected CogxelTargetEstimatePairConverter<Double, Double> createInstance()
    {
        return new CogxelTargetEstimatePairConverter<>(
            new CogxelDoubleConverter(this.targetLabel),
            new CogxelDoubleConverter(this.estimateLabel), this.map);
    }

    /**
     * Test of constructors, of class CogxelTargetEstimatePairConverter.
     */
    @Test
    public void testConstructors()
    {
        CogxelTargetEstimatePairConverter<Double, Double> instance =
            new CogxelTargetEstimatePairConverter<>();
        assertNull(instance.getTargetConverter());
        assertNull(instance.getEstimateConverter());
        assertNull(instance.getSemanticIdentifierMap());

        final CogxelDoubleConverter target =
            new CogxelDoubleConverter(this.targetLabel);
        final CogxelDoubleConverter estimate =
            new CogxelDoubleConverter(this.estimateLabel);
        instance = new CogxelTargetEstimatePairConverter<>(target, estimate);
        assertSame(target, instance.getTargetConverter());
        assertSame(estimate, instance.getEstimateConverter());
        assertNull(instance.getSemanticIdentifierMap());

        instance = new CogxelTargetEstimatePairConverter<>(
            target, estimate, this.map);
        assertSame(target, instance.getTargetConverter());
        assertSame(estimate, instance.getEstimateConverter());
        assertSame(this.map, instance.getSemanticIdentifierMap());
        assertSame(this.map, target.getSemanticIdentifierMap());
        assertSame(this.map, estimate.getSemanticIdentifierMap());
    }

    /**
     * Test of toCogxels and fromCogxels methods, of class
     * CogxelTargetEstimatePairConverter.
     */
    @Test
    public void testToAndFromCogxels()
    {
        final CogxelTargetEstimatePairConverter<Double, Double> instance =
            this.createInstance();
        final CogxelState cogxels = new CogxelStateLite();
        instance.toCogxels(DefaultTargetEstimatePair.create(3.0, -4.0),
            cogxels);
        assertEquals(3.0, cogxels.getCogxelActivation(
            this.map.findIdentifier(this.targetLabel)), 0.0);
        assertEquals(-4.0, cogxels.getCogxelActivation(
            this.map.findIdentifier(this.estimateLabel)), 0.0);

        final TargetEstimatePair<Double, Double> result =
            instance.fromCogxels(cogxels);
        assertEquals(3.0, result.getTarget(), 0.0);
        assertEquals(-4.0, result.getEstimate(), 0.0);
    }

    /**
     * Test of setTargetConverter and setEstimateConverter methods, of class
     * CogxelTargetEstimatePairConverter.
     */
    @Test
    public void testSetConverters()
    {
        final CogxelTargetEstimatePairConverter<Double, Double> instance =
            this.createInstance();
        final CogxelDoubleConverter target =
            new CogxelDoubleConverter(new DefaultSemanticLabel("other target"));
        final CogxelDoubleConverter estimate = new CogxelDoubleConverter(
            new DefaultSemanticLabel("other estimate"));
        instance.setTargetConverter(target);
        instance.setEstimateConverter(estimate);
        assertSame(target, instance.getTargetConverter());
        assertSame(estimate, instance.getEstimateConverter());
        // They are given the map to use.
        assertSame(this.map, target.getSemanticIdentifierMap());
        assertSame(this.map, estimate.getSemanticIdentifierMap());
    }

    /**
     * Test of equals, hashCode and clone methods, of class
     * CogxelTargetEstimatePairConverter.
     */
    @Test
    public void testEquals()
    {
        final CogxelDoubleConverter target =
            new CogxelDoubleConverter(this.targetLabel);
        final CogxelDoubleConverter estimate =
            new CogxelDoubleConverter(this.estimateLabel);
        final CogxelTargetEstimatePairConverter<Double, Double> instance =
            this.createInstance();
        assertEquals(instance, this.createInstance());
        assertEquals(instance.hashCode(), this.createInstance().hashCode());
        assertNotSame(instance, instance.clone());
        assertEquals(instance, instance.clone());
        assertNotEquals(instance,
            new CogxelTargetEstimatePairConverter<>(estimate, target));
        assertNotEquals(instance,
            new CogxelTargetEstimatePairConverter<>(target, null));
        assertNotEquals(instance, null);

        // The same parts, but it makes a different kind of pair.
        final CogxelInputOutputPairConverter<Double, Double> other =
            new CogxelInputOutputPairConverter<>(target, estimate);
        assertNotEquals(instance, other);
        assertNotEquals(other, instance);
    }

}
