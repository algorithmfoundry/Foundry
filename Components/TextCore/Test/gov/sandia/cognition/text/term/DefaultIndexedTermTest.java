/*
 * File:                DefaultIndexedTermTest.java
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

import gov.sandia.cognition.testutil.CloneChecker;
import gov.sandia.cognition.testutil.EqualsChecker;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class DefaultIndexedTerm.
 *
 * @author  Justin Basilico
 * @since   3.0
 */
public class DefaultIndexedTermTest
{

    public DefaultIndexedTermTest()
    {
    }

    /**
     * Test of constructors of class DefaultIndexedTerm.
     */
    @Test
    public void testConstructors()
    {
        int index = -1;
        DefaultTerm term = null;
        DefaultIndexedTerm instance = new DefaultIndexedTerm();
        assertEquals(index, instance.getIndex());
        assertSame(term, instance.getTerm());

        index = 4;
        term = new DefaultTerm();
        instance = new DefaultIndexedTerm(index, term);
        assertEquals(index, instance.getIndex());
        assertSame(term, instance.getTerm());
    }

    /**
     * Test of clone method, of class DefaultIndexedTerm.
     */
    @Test
    public void testClone()
    {
        int index = 3;
        Term term = null;
        DefaultIndexedTerm instance = new DefaultIndexedTerm(index, term);
        CloneChecker.check(instance);
        DefaultIndexedTerm clone = instance.clone();
        assertEquals(index, clone.getIndex());
        assertEquals(term, clone.getTerm());

        term = new DefaultTerm("test");
        instance.setTerm(term);
        CloneChecker.check(instance);
        clone = instance.clone();
        assertEquals(index, clone.getIndex());
        assertEquals(term, clone.getTerm());
        assertNotSame(term, clone.getTerm());
    }

    /**
     * Test of equals method, of class DefaultIndexedTerm.
     */
    @Test
    public void testEquals()
    {
        new EqualsChecker()
            .addGroup(new DefaultIndexedTerm(), new DefaultIndexedTerm())
            .addGroup(new DefaultIndexedTerm(2, new DefaultTerm("test")),
                new DefaultIndexedTerm(2, new DefaultTerm("test")))
            .addGroup(new DefaultIndexedTerm(1, new DefaultTerm("test")))
            .addGroup(new DefaultIndexedTerm(2, new DefaultTerm("no")))
            .check();
    }

    /**
     * Test of asTerm method, of class DefaultIndexedTerm.
     */
    @Test
    public void testAsTerm()
    {
        DefaultTerm term = new DefaultTerm();
        DefaultIndexedTerm instance = new DefaultIndexedTerm(0, term);
        assertSame(term, instance.asTerm());
    }

    /**
     * Test of getTerm method, of class DefaultIndexedTerm.
     */
    @Test
    public void testGetTerm()
    {
        this.testSetTerm();
    }

    /**
     * Test of setTerm method, of class DefaultIndexedTerm.
     */
    @Test
    public void testSetTerm()
    {
        DefaultIndexedTerm instance = new DefaultIndexedTerm();
        PropertyChecker.checkGetSetSame(instance::getTerm, instance::setTerm,
            null,
            Arrays.asList(new DefaultTerm(), null));
    }

    /**
     * Test of getIndex method, of class DefaultIndexedTerm.
     */
    @Test
    public void testGetIndex()
    {
        this.testSetIndex();
    }

    /**
     * Test of setIndex method, of class DefaultIndexedTerm.
     */
    @Test
    public void testSetIndex()
    {
        DefaultIndexedTerm instance = new DefaultIndexedTerm();
        PropertyChecker.checkGetSet(instance::getIndex, instance::setIndex,
            -1,
            Arrays.asList(4, 0));
    }


    /**
     * Test of toString method, of class DefaultIndexedTerm.
     */
    @Test
    public void testToString()
    {
        assertEquals("(-1, null)", new DefaultIndexedTerm().toString());
        assertEquals("(2, yes)", new DefaultIndexedTerm(2, new DefaultTerm("yes")).toString());
    }

}