/*
 * File:                DefaultTermOccurrenceTest.java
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

package gov.sandia.cognition.text.term;

import gov.sandia.cognition.testutil.EqualsChecker;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class DefualtTermOccurrence.
 *
 * @author  Justin Basilico
 * @since   3.0
 */
public class DefaultTermOccurrenceTest
{

    public DefaultTermOccurrenceTest()
    {
    }

    /**
     * Test of constructors of class DefaultTermOccurrence.
     */
    @Test
    public void testConstructors()
    {
        int start = DefaultTermOccurrence.DEFAULT_START;
        int length = DefaultTermOccurrence.DEFAULT_LENGTH;
        DefaultTerm term = null;
        DefaultTermOccurrence instance = new DefaultTermOccurrence();
        assertEquals(start, instance.getStart());
        assertEquals(length, instance.getLength());
        assertSame(term, instance.getTerm());

        start = 4;
        length = 7;
        term = new DefaultTerm();
        instance = new DefaultTermOccurrence(term, start, length);
        assertEquals(start, instance.getStart());
        assertEquals(length, instance.getLength());
        assertSame(term, instance.getTerm());
    }

    /**
     * Test of asTerm method, of class DefaultTermOccurrence.
     */
    @Test
    public void testAsTerm()
    {
        DefaultTerm term = new DefaultTerm();
        DefaultTermOccurrence instance = new DefaultTermOccurrence();
        instance.setTerm(term);
        assertSame(term, instance.asTerm());
    }

    /**
     * Test of getData method, of class DefaultTermOccurrence.
     */
    @Test
    public void testGetData()
    {
        DefaultTerm term = new DefaultTerm();
        DefaultTermOccurrence instance = new DefaultTermOccurrence();
        instance.setTerm(term);
        assertSame(term, instance.getData());
    }

    /**
     * Test of getTerm method, of class DefaultTermOccurrence.
     */
    @Test
    public void testGetTerm()
    {
        this.testSetTerm();
    }

    /**
     * Test of setTerm method, of class DefaultTermOccurrence.
     */
    @Test
    public void testSetTerm()
    {
        DefaultTermOccurrence instance = new DefaultTermOccurrence();
        PropertyChecker.checkGetSetSame(instance::getTerm, instance::setTerm,
            null,
            Arrays.asList(new DefaultTerm(), null));
    }


    /**
     * Test of equals method, of class DefaultTermOccurrence.
     */
    @Test
    public void testEquals()
    {
        new EqualsChecker()
            .addGroup(new DefaultTermOccurrence(), new DefaultTermOccurrence())
            .addGroup(new DefaultTermOccurrence(new DefaultTerm("test"), 0, 1),
                new DefaultTermOccurrence(new DefaultTerm("test"), 0, 1))
            .addGroup(new DefaultTermOccurrence(new DefaultTerm("no"), 0, 1))
            .addGroup(new DefaultTermOccurrence(new DefaultTerm("test"), 1, 1))
            .addGroup(new DefaultTermOccurrence(new DefaultTerm("test"), 0, 0))
            .check();
    }


}