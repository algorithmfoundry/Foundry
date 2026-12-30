/*
 * File:            UniqueBooleanVectorEncoderLearnerTest.java
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.data.feature;

import gov.sandia.cognition.data.convert.number.DefaultBooleanToNumberConverter;
import gov.sandia.cognition.data.convert.vector.DataToVectorEncoder;
import gov.sandia.cognition.data.convert.vector.NumberConverterToVectorAdapter;
import gov.sandia.cognition.data.convert.vector.UniqueBooleanVectorEncoder;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.math.matrix.mtj.Vector3;
import gov.sandia.cognition.testutil.CloneChecker;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class UniqueBooleanVectorEncoderLearner.
 *
 * @since   4.1.0
 */
public class UniqueBooleanVectorEncoderLearnerTest
{

    /**
     * Creates a new test.
     */
    public UniqueBooleanVectorEncoderLearnerTest()
    {
        super();
    }

    /**
     * Creates a converter that uses 1 and 0.
     *
     * @return
     *      The converter.
     */
    private static DataToVectorEncoder<Boolean> createOneHotConverter()
    {
        return new NumberConverterToVectorAdapter<Boolean>(
            new DefaultBooleanToNumberConverter(1.0, 0.0, 0.0));
    }

    /**
     * Test of constructors, of class UniqueBooleanVectorEncoderLearner.
     */
    @Test
    public void testConstructors()
    {
        assertNotNull(new UniqueBooleanVectorEncoderLearner<String>()
            .getBooleanConverter());

        final DataToVectorEncoder<Boolean> converter = createOneHotConverter();
        assertSame(converter,
            new UniqueBooleanVectorEncoderLearner<String>(converter)
                .getBooleanConverter());
    }

    /**
     * Test of clone method, of class UniqueBooleanVectorEncoderLearner.
     */
    @Test
    public void testClone()
    {
        CloneChecker.check(new UniqueBooleanVectorEncoderLearner<String>());
    }

    /**
     * Test of learn method, of class UniqueBooleanVectorEncoderLearner.
     */
    @Test
    public void testLearn()
    {
        final UniqueBooleanVectorEncoder<String> encoder =
            new UniqueBooleanVectorEncoderLearner<String>().learn(
                Arrays.asList("red", "blue", "red", "green", "blue"));

        assertEquals(Arrays.asList("red", "blue", "green"),
            encoder.getValues());
        assertEquals(new Vector3(1.0, -1.0, -1.0), encoder.evaluate("red"));
        assertEquals(new Vector3(-1.0, 1.0, -1.0), encoder.evaluate("blue"));
        assertEquals(new Vector3(-1.0, -1.0, 1.0), encoder.evaluate("green"));

        // A value that wasn't in the data.
        assertEquals(new Vector3(-1.0, -1.0, -1.0), encoder.evaluate("pink"));
    }

    /**
     * Tests learning an encoder that uses 1 and 0.
     */
    @Test
    public void testLearnOneHot()
    {
        final UniqueBooleanVectorEncoderLearner<Integer> instance =
            new UniqueBooleanVectorEncoderLearner<>(createOneHotConverter());
        final UniqueBooleanVectorEncoder<Integer> encoder =
            instance.learn(Arrays.asList(7, 4, 7));

        assertEquals(new Vector2(1.0, 0.0), encoder.evaluate(7));
        assertEquals(new Vector2(0.0, 1.0), encoder.evaluate(4));
        assertEquals(new Vector2(0.0, 0.0), encoder.evaluate(5));

        // The encoder doesn't share the converter, which can be changed.
        assertNotSame(instance.getBooleanConverter(),
            encoder.getBooleanConverter());
    }

    /**
     * Tests learning from data that has nulls in it.
     */
    @Test
    public void testLearnNulls()
    {
        final UniqueBooleanVectorEncoder<String> encoder =
            new UniqueBooleanVectorEncoderLearner<String>().learn(
                Arrays.asList(null, "a", null, "b"));

        assertEquals(Arrays.asList("a", "b"), encoder.getValues());
        assertEquals(new Vector2(-1.0, 1.0), encoder.evaluate("b"));
        assertEquals(new Vector2(0.0, 0.0), encoder.evaluate(null));
    }

    /**
     * Tests learning from no data.
     */
    @Test
    public void testLearnEmpty()
    {
        final UniqueBooleanVectorEncoder<String> encoder =
            new UniqueBooleanVectorEncoderLearner<String>().learn(
                Collections.<String>emptyList());
        assertEquals(0, encoder.getOutputDimensionality());
        assertEquals(0, encoder.evaluate("a").getDimensionality());
    }

}
