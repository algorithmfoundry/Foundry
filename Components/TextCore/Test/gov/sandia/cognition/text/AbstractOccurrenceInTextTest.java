/*
 * File:                AbstractOccurrenceInTextTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright March 16, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 * See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.text;

import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Justin Basilico
 */
public class AbstractOccurrenceInTextTest
{

    public AbstractOccurrenceInTextTest()
    {
    }

    /**
     * Test of constructors of class AbstractOccurrenceInText.
     */
    @Test
    public void testConstructors()
    {
        int start = 0;
        int length = 0;
        AbstractOccurrenceInText<?> instance = new DummyOccurrenceInText();
        assertEquals(start, instance.getStart());
        assertEquals(length, instance.getLength());

        start = 1;
        length = 2;
        instance = new DummyOccurrenceInText(start, length);
        assertEquals(start, instance.getStart());
        assertEquals(length, instance.getLength());
    }

    /**
     * Test of getStart method, of class AbstractOccurrenceInText.
     */
    @Test
    public void testGetStart()
    {
        this.testSetStart();
    }

    /**
     * Test of setStart method, of class AbstractOccurrenceInText.
     */
    @Test
    public void testSetStart()
    {
        AbstractOccurrenceInText<?> instance = new DummyOccurrenceInText();
        PropertyChecker.checkGetSet(instance::getStart, instance::setStart,
            0,
            Arrays.asList(1, 2, 1),
            Arrays.asList(-1));
    }

    /**
     * Test of getLength method, of class AbstractOccurrenceInText.
     */
    @Test
    public void testGetLength()
    {
        this.testSetLength();
    }

    /**
     * Test of setLength method, of class AbstractOccurrenceInText.
     */
    @Test
    public void testSetLength()
    {
        AbstractOccurrenceInText<?> instance = new DummyOccurrenceInText();
        PropertyChecker.checkGetSet(instance::getLength, instance::setLength,
            0,
            Arrays.asList(1, 2, 1),
            Arrays.asList(-1));
    }

    class DummyOccurrenceInText
        extends AbstractOccurrenceInText<Object>
    {
        public DummyOccurrenceInText()
        {
            super();
        }

        public DummyOccurrenceInText(
            final int start,
            final int length)
        {
            super(start, length);
        }

        public Object getData()
        {
            throw new UnsupportedOperationException("Not supported yet.");
        }

    }

}