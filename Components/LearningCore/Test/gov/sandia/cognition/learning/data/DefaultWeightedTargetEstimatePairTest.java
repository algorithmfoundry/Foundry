/*
 * File:            DefaultWeightedTargetEstimatePairTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.data;

import gov.sandia.cognition.testutil.CloneChecker;
import gov.sandia.cognition.testutil.EqualsChecker;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefaultWeightedTargetEstimatePair}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class DefaultWeightedTargetEstimatePairTest
    extends Object
{

    /**
     * Creates a new test.
     */
    public DefaultWeightedTargetEstimatePairTest()
    {
        super();
    }

    /**
     * Checks the parts of a pair.
     *
     * @param   target
     *      The expected target.
     * @param   estimate
     *      The expected estimate.
     * @param   weight
     *      The expected weight.
     * @param   actual
     *      The pair to check.
     */
    protected void assertParts(
        final String target,
        final Integer estimate,
        final double weight,
        final DefaultWeightedTargetEstimatePair<String, Integer> actual)
    {
        assertEquals(target, actual.getTarget());
        assertEquals(estimate, actual.getEstimate());
        assertEquals(weight, actual.getWeight(), 0.0);
    }

    /**
     * Test of constructors and create methods, of class
     * DefaultWeightedTargetEstimatePair.
     */
    @Test
    public void testConstructors()
    {
        this.assertParts(null, null, 1.0,
            new DefaultWeightedTargetEstimatePair<>());
        final DefaultWeightedTargetEstimatePair<String, Integer> instance =
            new DefaultWeightedTargetEstimatePair<>("a", 2, 3.5);
        this.assertParts("a", 2, 3.5, instance);
        this.assertParts("a", 2, 3.5,
            new DefaultWeightedTargetEstimatePair<>(instance));

        this.assertParts(null, null, 1.0,
            DefaultWeightedTargetEstimatePair.create());
        this.assertParts("a", 2, 1.0,
            DefaultWeightedTargetEstimatePair.create("a", 2));
        this.assertParts("a", 2, 3.5,
            DefaultWeightedTargetEstimatePair.create("a", 2, 3.5));
    }

    /**
     * Test of clone method, of class DefaultWeightedTargetEstimatePair.
     */
    @Test
    public void testClone()
    {
        CloneChecker.check(
            new DefaultWeightedTargetEstimatePair<>("a", 2, 3.5));
    }

    /**
     * Test of getWeight and setWeight methods, of class
     * DefaultWeightedTargetEstimatePair.
     */
    @Test
    public void testSetWeight()
    {
        final DefaultWeightedTargetEstimatePair<String, Integer> instance =
            new DefaultWeightedTargetEstimatePair<>();
        PropertyChecker.checkGetSet(instance::getWeight, instance::setWeight,
            1.0, Arrays.asList(0.0, 2.5));
    }

    /**
     * Test of equals and hashCode methods, of class
     * DefaultWeightedTargetEstimatePair.
     */
    @Test
    public void testEquals()
    {
        new EqualsChecker()
            .addGroup(new DefaultWeightedTargetEstimatePair<>("a", "b", 1.0),
                new DefaultWeightedTargetEstimatePair<>("a", "b", 1.0))
            .addGroup(new DefaultWeightedTargetEstimatePair<>("a", "b", 2.0))
            .addGroup(new DefaultWeightedTargetEstimatePair<>("a", "c", 1.0))
            .addGroup(new DefaultWeightedTargetEstimatePair<>("c", "b", 1.0))
            // A NaN weight is only equal to another NaN weight.
            .addGroup(
                new DefaultWeightedTargetEstimatePair<>("a", "b", Double.NaN),
                new DefaultWeightedTargetEstimatePair<>("a", "b", Double.NaN))
            .check();
    }
}
