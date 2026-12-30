/*
 * File:            DefaultDocumentTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.text.document;

import gov.sandia.cognition.testutil.CloneChecker;
import java.net.URI;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class DefaultDocument.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class DefaultDocumentTest
{

    /**
     * Test of clone method, of class DefaultDocument.
     */
    @Test
    public void testClone()
    {
        final DefaultDocument instance = new DefaultDocument();
        instance.setTitle("title");
        instance.setBody("body");
        CloneChecker.check(instance);

        ((DefaultDocument) instance.clone()).setTitle("other");
        assertEquals("title", instance.getTitleField().getText());
    }

    /**
     * Tests adding, getting and removing fields.
     */
    @Test
    public void testFields()
    {
        final DefaultDocument instance = new DefaultDocument();
        assertFalse(instance.hasField("custom"));
        assertNull(instance.getField("custom"));

        final Field field = new DefaultTextField("custom", "text");
        instance.addField(field);
        assertTrue(instance.hasField("custom"));
        assertSame(field, instance.getField("custom"));
        assertTrue(instance.getFields().contains(field));

        instance.removeField("custom");
        assertFalse(instance.hasField("custom"));
        assertNull(instance.getField("custom"));
    }

    /**
     * Tests the fields that have their own methods.
     */
    @Test
    public void testNamedFields()
    {
        final DefaultDocument instance = new DefaultDocument();
        assertNull(instance.getTitleField());
        assertNull(instance.getAuthorField());
        assertNull(instance.getBodyField());
        assertNull(instance.getLastModifiedDateField());

        instance.setTitle("a title");
        instance.setAuthor("an author");
        instance.setBody("a body");
        instance.setLastModifiedDate(1000L);
        instance.setAccessedDate(2000L);
        assertEquals("a title", instance.getTitleField().getText());
        assertEquals("an author", instance.getAuthorField().getText());
        assertEquals("a body", instance.getBodyField().getText());
        assertEquals(new Date(1000L), ((DefaultDateField)
            instance.getLastModifiedDateField()).getDate());
        assertEquals(new Date(2000L), ((DefaultDateField)
            instance.getAccessedDateField()).getDate());
    }

    /**
     * Test of getReference and getReferenceURI methods, of class
     * DefaultDocument.
     */
    @Test
    public void testGetReference()
    {
        final DefaultDocument instance = new DefaultDocument();
        assertNull(instance.getReference());
        assertNull(instance.getReferenceURI());

        final URI uri = URI.create("http://example.com/document");
        final DocumentReference reference = new DocumentReference()
        {
            @Override
            public URI toURI()
            {
                return uri;
            }

            @Override
            public FileReference getFileReference()
            {
                return null;
            }
        };
        instance.setReference(reference);
        assertSame(reference, instance.getReference());
        assertEquals(uri, instance.getReferenceURI());
    }

}
