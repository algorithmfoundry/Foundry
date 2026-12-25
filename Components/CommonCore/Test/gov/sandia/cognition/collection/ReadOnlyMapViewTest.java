/*
 * File:            ReadOnlyMapViewTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.collection;

import gov.sandia.cognition.math.MutableDouble;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link ReadOnlyMapView}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class ReadOnlyMapViewTest
    extends Object
{

    /**
     * Creates a new test.
     */
    public ReadOnlyMapViewTest()
    {
        super();
    }

    /**
     * Creates a map with values a: 1, b: 2.
     *
     * @return
     *      The map.
     */
    protected Map<String, MutableDouble> createMap()
    {
        final Map<String, MutableDouble> result = new LinkedHashMap<>();
        result.put("a", new MutableDouble(1.0));
        result.put("b", new MutableDouble(2.0));
        return result;
    }

    /**
     * Tests that the constructor checks its arguments.
     */
    @Test
    public void testConstructors()
    {
        assertThrows(IllegalArgumentException.class,
            () -> new ReadOnlyMapView<String, MutableDouble, Double>(
                null, MutableDouble::doubleValue));
        assertThrows(IllegalArgumentException.class,
            () -> new ReadOnlyMapView<String, MutableDouble, Double>(
                this.createMap(), null));
    }

    /**
     * Tests reading from the view.
     */
    @Test
    public void testRead()
    {
        final Map<String, MutableDouble> map = this.createMap();
        final Map<String, Double> instance =
            new ReadOnlyMapView<>(map, MutableDouble::doubleValue);
        final Map<String, Double> expected = new LinkedHashMap<>();
        expected.put("a", 1.0);
        expected.put("b", 2.0);
        assertEquals(expected, instance);
        assertEquals(expected.hashCode(), instance.hashCode());
        assertEquals("{a=1.0, b=2.0}", instance.toString());
        assertEquals(1.0, instance.get("a"), 0.0);
        assertTrue(instance.containsKey("a"));
        assertTrue(instance.containsValue(2.0));
        assertFalse(instance.containsKey("c"));
        assertNull(instance.get("c"));

        // The view follows later changes to the map.
        map.get("a").value = 3.0;
        map.put("c", null);
        assertEquals(3.0, instance.get("a"), 0.0);
        assertEquals(3, instance.size());
        assertTrue(instance.containsKey("c"));
        assertNull(instance.get("c"));
        assertTrue(instance.containsValue(null));

        assertTrue(new ReadOnlyMapView<>(
            Collections.<String, MutableDouble>emptyMap(),
            MutableDouble::doubleValue).isEmpty());
    }

    /**
     * Tests that the view cannot be used to change the map.
     */
    @Test
    public void testReadOnly()
    {
        final Map<String, MutableDouble> map = this.createMap();
        final Map<String, MutableDouble> instance =
            new ReadOnlyMapView<>(map, MutableDouble::clone);
        assertThrows(UnsupportedOperationException.class,
            () -> instance.put("a", new MutableDouble(3.0)));
        assertThrows(UnsupportedOperationException.class,
            () -> instance.remove("a"));
        assertThrows(UnsupportedOperationException.class, instance::clear);
        assertThrows(UnsupportedOperationException.class,
            () -> instance.keySet().remove("a"));
        assertThrows(UnsupportedOperationException.class,
            () -> instance.values().clear());
        assertThrows(UnsupportedOperationException.class,
            () -> instance.entrySet().iterator().next().setValue(
                new MutableDouble(3.0)));

        // Converting to copies protects the values as well.
        instance.get("a").value = 3.0;
        for (MutableDouble value : instance.values())
        {
            value.value = 3.0;
        }
        assertEquals(this.createMap(), map);
    }

}
