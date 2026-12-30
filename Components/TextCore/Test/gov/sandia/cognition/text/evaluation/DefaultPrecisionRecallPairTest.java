/*
 * File:                DefaultPrecisionRecallPairTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright February 19, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. Export
 * of this program may require a license from the United States Government.
 * See CopyrightHistory.txt for complete details.
 *
 */

package gov.sandia.cognition.text.evaluation;

import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class DefaultPrecisionRecallPair.
 *
 * @author  Justin Basilico
 * @since   3.0
 */
public class DefaultPrecisionRecallPairTest
{

    public DefaultPrecisionRecallPairTest()
    {
    }

    /**
     * Test of constructors of class DefaultPrecisionRecallPair.
     */
    @Test
    public void testConstructors()
    {
        double precision = DefaultPrecisionRecallPair.DEFAULT_PRECISION;
        double recall = DefaultPrecisionRecallPair.DEFAULT_RECALL;
        DefaultPrecisionRecallPair instance = new DefaultPrecisionRecallPair();
        assertEquals(precision, instance.getPrecision(), 0.0);
        assertEquals(recall, instance.getRecall(), 0.0);

        precision = 0.1;
        recall = 0.2;
        instance = new DefaultPrecisionRecallPair(precision, recall);
        assertEquals(precision, instance.getPrecision(), 0.0);
        assertEquals(recall, instance.getRecall(), 0.0);
    }

    /**
     * Test of getPrecision method, of class DefaultPrecisionRecallPair.
     */
    @Test
    public void testGetPrecision()
    {
        this.testSetPrecision();
    }

    /**
     * Test of setPrecision method, of class DefaultPrecisionRecallPair.
     */
    @Test
    public void testSetPrecision()
    {
        DefaultPrecisionRecallPair instance = new DefaultPrecisionRecallPair();
        PropertyChecker.checkGetSet(instance::getPrecision,
            instance::setPrecision,
            DefaultPrecisionRecallPair.DEFAULT_PRECISION,
            Arrays.asList(0.1),
            Arrays.asList(-0.1, 1.1));
    }

    /**
     * Test of getRecall method, of class DefaultPrecisionRecallPair.
     */
    @Test
    public void testGetRecall()
    {
        this.testSetRecall();
    }

    /**
     * Test of setRecall method, of class DefaultPrecisionRecallPair.
     */
    @Test
    public void testSetRecall()
    {
        DefaultPrecisionRecallPair instance = new DefaultPrecisionRecallPair();
        PropertyChecker.checkGetSet(instance::getRecall, instance::setRecall,
            DefaultPrecisionRecallPair.DEFAULT_RECALL,
            Arrays.asList(0.2),
            Arrays.asList(-0.1, 1.1));
    }

    /**
     * Test of getFirst method, of class DefaultPrecisionRecallPair.
     */
    @Test
    public void testGetFirst()
    {
        double precision = 0.1;
        DefaultPrecisionRecallPair instance = new DefaultPrecisionRecallPair();
        instance.setPrecision(precision);
        assertEquals(precision, instance.getFirst(), 0.0);
    }

    /**
     * Test of getSecond method, of class DefaultPrecisionRecallPair.
     */
    @Test
    public void testGetSecond()
    {
        double recall = 0.2;
        DefaultPrecisionRecallPair instance = new DefaultPrecisionRecallPair();
        instance.setRecall(recall);
        assertEquals(recall, instance.getSecond(), 0.0);
    }

    /**
     * Tests that NaN is not a precision or recall.
     */
    @Test
    public void testNaN()
    {
        final DefaultPrecisionRecallPair instance =
            new DefaultPrecisionRecallPair();
        assertThrows(IllegalArgumentException.class, () ->
            instance.setPrecision(Double.NaN));
        assertThrows(IllegalArgumentException.class, () ->
            instance.setRecall(Double.NaN));
    }
}
