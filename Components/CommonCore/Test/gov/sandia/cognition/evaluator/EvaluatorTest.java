/*
 * File:            EvaluatorTest.java
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.evaluator;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

/** Unit tests for {@link Evaluator}. */
public class EvaluatorTest
    extends Object
{

    /** Checks lambda compatibility and state across calls. */
    @Test
    public void testEvaluateAll()
    {
        final StringBuilder history = new StringBuilder();
        final Evaluator<Number, String> evaluator = (
            final Number value) -> history.append(value).toString();
        assertEquals(Arrays.asList("3", "31", "313"),
            evaluator.evaluateAll(Arrays.asList(3, 1, 3)));
        assertTrue(evaluator.evaluateAll(Collections.emptyList()).isEmpty());
        assertEquals("3132", evaluator.evaluate(2));

        final Object value = new Object();
        final IdentityEvaluator<Object> identity = IdentityEvaluator.create();
        assertEquals(Arrays.asList(value, null),
            identity.evaluateAll(Arrays.asList(value, null)));
    }

    /** Rejects a null collection. */
    @Test(expected = IllegalArgumentException.class)
    public void testEvaluateAllNull()
    {
        IdentityEvaluator.create().evaluateAll(null);
    }

}
