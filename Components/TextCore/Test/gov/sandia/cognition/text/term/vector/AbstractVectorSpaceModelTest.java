/*
 * File:            AbstractVectorSpaceModelTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.text.term.vector;

import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.Vectorizable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractVectorSpaceModel}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class AbstractVectorSpaceModelTest
    extends Object
{

    /**
     * A model that only keeps the vectors it is given.
     */
    private static class ListModel
        extends AbstractVectorSpaceModel
    {

        /** The vectors in the model. */
        private final List<Vector> vectors = new ArrayList<>();

        @Override
        public void add(
            final Vector document)
        {
            this.vectors.add(document);
        }

        @Override
        public boolean remove(
            final Vector document)
        {
            return this.vectors.remove(document);
        }

        @Override
        public int getDocumentCount()
        {
            return this.vectors.size();
        }

    }

    /** The first document. */
    protected Vectorizable first =
        VectorFactory.getDefault().copyValues(1.0, 2.0);

    /** The second document. */
    protected Vectorizable second =
        VectorFactory.getDefault().copyValues(0.0, 3.0);

    /**
     * Creates a new test.
     */
    public AbstractVectorSpaceModelTest()
    {
        super();
    }

    /**
     * Test of add and remove methods, of class AbstractVectorSpaceModel.
     */
    @Test
    public void testAddAndRemove()
    {
        final ListModel instance = new ListModel();
        instance.add(this.first);
        assertEquals(1, instance.getDocumentCount());
        assertFalse(instance.remove(this.second));
        assertTrue(instance.remove(this.first));
        assertEquals(0, instance.getDocumentCount());
    }

    /**
     * Test of addAll and removeAll methods, of class AbstractVectorSpaceModel.
     */
    @Test
    public void testAddAllAndRemoveAll()
    {
        final ListModel instance = new ListModel();
        instance.addAll(Arrays.asList(this.first, this.second, this.first));
        assertEquals(3, instance.getDocumentCount());

        // It is true if any of them were removed, whichever comes last.
        assertTrue(instance.removeAll(Arrays.asList(this.second, this.second)));
        assertEquals(2, instance.getDocumentCount());
        assertFalse(instance.removeAll(Arrays.asList(this.second)));
        assertTrue(instance.removeAll(Arrays.asList(this.first, this.first)));
        assertEquals(0, instance.getDocumentCount());
    }

}
