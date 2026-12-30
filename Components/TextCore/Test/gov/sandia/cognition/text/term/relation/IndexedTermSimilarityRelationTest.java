/*
 * File:                IndexedTermSimilarityRelationTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright March 18, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 * See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.text.term.relation;

import gov.sandia.cognition.testutil.EqualsChecker;
import gov.sandia.cognition.testutil.PropertyChecker;
import gov.sandia.cognition.text.term.DefaultIndexedTerm;
import gov.sandia.cognition.text.term.DefaultTerm;
import gov.sandia.cognition.text.term.IndexedTerm;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class IndexedTermSimilarityRelation.
 *
 * @author  Justin Basilico
 * @since   3.0
 */
public class IndexedTermSimilarityRelationTest
{
    /**
     * Creates a new test.
     */
    public IndexedTermSimilarityRelationTest()
    {
    }

    /**
     * Test of constructors of class IndexedTermSimilarityRelation.
     */
    @Test
    public void testConstructors()
    {
        IndexedTerm source = new DefaultIndexedTerm(8, new DefaultTerm("source"));
        IndexedTerm target = new DefaultIndexedTerm(7, new DefaultTerm("target"));
        double similarity = 3.4;
        IndexedTermSimilarityRelation instance =
            new IndexedTermSimilarityRelation(source, target, similarity);
        assertSame(source, instance.getSource());
        assertSame(target, instance.getTarget());
        assertEquals(similarity, instance.getSimilarity(), 0.0);
    }

    /**
     * Test of equals method, of class IndexedTermSimilarityRelation.
     */
    @Test
    public void testEquals()
    {
        IndexedTerm source = new DefaultIndexedTerm(8, new DefaultTerm("source"));
        IndexedTerm target = new DefaultIndexedTerm(7, new DefaultTerm("target"));
        double similarity = 3.4;
        new EqualsChecker()
            .addGroup(new IndexedTermSimilarityRelation(null, null, 0.0),
                new IndexedTermSimilarityRelation(null, null, 0.0),
                new IndexedTermSimilarityRelation(null, null, -0.0))
            .addGroup(
                new IndexedTermSimilarityRelation(source, target, similarity),
                new IndexedTermSimilarityRelation(source, target, similarity))
            .addGroup(new IndexedTermSimilarityRelation(source, target, 4.3))
            .addGroup(
                new IndexedTermSimilarityRelation(target, source, similarity))
            .addGroup(
                new IndexedTermSimilarityRelation(source, source, similarity))
            .check();
    }

    /**
     * Test of getSimilarity method, of class IndexedTermSimilarityRelation.
     */
    @Test
    public void testGetSimilarity()
    {
        this.testSetSimilarity();
    }

    /**
     * Test of setSimilarity method, of class IndexedTermSimilarityRelation.
     */
    @Test
    public void testSetSimilarity()
    {
        double similarity = 0.0;
        IndexedTermSimilarityRelation instance =
            new IndexedTermSimilarityRelation(null, null, similarity);
        PropertyChecker.checkGetSet(instance::getSimilarity,
            instance::setSimilarity,
            similarity,
            Arrays.asList(3.4, -4.3));
    }
}