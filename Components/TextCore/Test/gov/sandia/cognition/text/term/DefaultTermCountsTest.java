/*
 * File:            DefaultTermCountsTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.text.term;

import gov.sandia.cognition.testutil.CloneChecker;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link DefaultTermCounts}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class DefaultTermCountsTest
{
    /** A term to count. */
    private final Term a = new DefaultTerm("a");

    /** Another term to count. */
    private final Term b = new DefaultTerm("b");

    /**
     * Test of constructors of class DefaultTermCounts.
     */
    @Test
    public void testConstructors()
    {
        final DefaultTermCounts instance = new DefaultTermCounts();
        assertEquals(0, instance.getTotalCount());
        assertEquals(Collections.emptySet(), instance.getTerms());
        assertEquals(0, instance.getCount(this.a));
    }

    /**
     * Test of clone method, of class DefaultTermCounts.
     */
    @Test
    public void testClone()
    {
        final DefaultTermCounts instance = new DefaultTermCounts();
        instance.add(this.a, 2);
        CloneChecker.check(instance);

        instance.clone().add(this.a);
        assertEquals(2, instance.getCount(this.a));
        assertEquals(2, instance.getTotalCount());
    }

    /**
     * Test of add method, of class DefaultTermCounts.
     */
    @Test
    public void testAdd()
    {
        final DefaultTermCounts instance = new DefaultTermCounts();
        instance.add(this.a);
        instance.add(this.b, 3);
        instance.add(this.a, 2);
        assertEquals(3, instance.getCount(this.a));
        assertEquals(3, instance.getCount(this.b));
        assertEquals(6, instance.getTotalCount());
        assertEquals(new HashSet<>(Arrays.asList(this.a, this.b)),
            instance.getTerms());

        instance.add(new DefaultTerm("c"), 0);
        assertEquals(2, instance.getTerms().size());
        assertThrows(IllegalArgumentException.class,
            () -> instance.add(this.a, -1));
        assertEquals(6, instance.getTotalCount());
    }

}
