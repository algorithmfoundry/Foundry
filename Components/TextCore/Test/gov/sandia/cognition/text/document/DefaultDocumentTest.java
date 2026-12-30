/*
 * File:            DefaultDocumentTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.text.document;

import gov.sandia.cognition.testutil.CloneChecker;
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

}
