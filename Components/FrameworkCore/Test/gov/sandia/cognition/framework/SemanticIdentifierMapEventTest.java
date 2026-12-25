/*
 * File:            SemanticIdentifierMapEventTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.framework;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link SemanticIdentifierMapEvent}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class SemanticIdentifierMapEventTest
{

    /** The map to test with. */
    private final DefaultSemanticIdentifierMap map =
        new DefaultSemanticIdentifierMap();

    /** The identifier to test with. */
    private final SemanticIdentifier identifier =
        this.map.addLabel(new DefaultSemanticLabel("a"));

    /** The event to test. */
    private final SemanticIdentifierMapEvent instance =
        new SemanticIdentifierMapEvent(this.map,
            SemanticIdentifierMapEventType.SemanticIdentifierAdded,
            this.identifier);

    /**
     * Creates a new test.
     */
    public SemanticIdentifierMapEventTest()
    {
        super();
    }

    /**
     * Test of constructors of class SemanticIdentifierMapEvent.
     */
    @Test
    public void testConstructors()
    {
        assertSame(this.map, this.instance.getSource());
        assertSame(this.map, this.instance.getMap());
        assertSame(SemanticIdentifierMapEventType.SemanticIdentifierAdded,
            this.instance.getEventType());
        assertSame(this.identifier, this.instance.getIdentifier());

        // Events must have a source.
        assertThrows(IllegalArgumentException.class, () ->
            new SemanticIdentifierMapEvent(null,
                SemanticIdentifierMapEventType.SemanticIdentifierAdded,
                this.identifier));
    }

    /**
     * Test of setMap method, of class SemanticIdentifierMapEvent.
     */
    @Test
    public void testSetMap()
    {
        final DefaultSemanticIdentifierMap other =
            new DefaultSemanticIdentifierMap();
        this.instance.setMap(other);
        assertSame(other, this.instance.getMap());
    }

    /**
     * Test of setEventType method, of class SemanticIdentifierMapEvent.
     */
    @Test
    public void testSetEventType()
    {
        this.instance.setEventType(null);
        assertNull(this.instance.getEventType());
    }

    /**
     * Test of setIdentifier method, of class SemanticIdentifierMapEvent.
     */
    @Test
    public void testSetIdentifier()
    {
        final SemanticIdentifier other =
            this.map.addLabel(new DefaultSemanticLabel("b"));
        this.instance.setIdentifier(other);
        assertSame(other, this.instance.getIdentifier());
    }

}
