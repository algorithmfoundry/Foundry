package gov.sandia.cognition.testutil;

import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for class AssertUtil.
 */
public class AssertUtilTest
{

    /**
     * Test of assertEquals method, of class AssertUtil.
     */
    @Test
    public void testAssertEquals()
    {
        final Vector expected = new Vector2(1.0, 2.0);
        final Vector actual = new Vector2(1.0, 2.1);
        AssertUtil.assertEquals(expected, expected.clone(), 0.0);
        AssertUtil.assertEquals(expected, actual, 0.2);
        AssertUtil.assertEquals((Vector) null, null, 0.2);

        final AssertionError error = assertThrows(AssertionError.class,
            () -> AssertUtil.assertEquals(expected, actual, 0.05));
        assertTrue(error.getMessage().contains(expected.toString()));
        assertTrue(error.getMessage().contains(actual.toString()));
        assertThrows(AssertionError.class,
            () -> AssertUtil.assertEquals(expected, null, 0.2));
        assertThrows(AssertionError.class,
            () -> AssertUtil.assertEquals(null, actual, 0.2));
    }

}
