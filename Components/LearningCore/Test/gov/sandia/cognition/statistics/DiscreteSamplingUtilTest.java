/*
 * File:                DiscreteSamplingUtilTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright June 16, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government. Export
 * of this program may require a license from the United States Government.
 * See CopyrightHistory.txt for complete details.
 */

package gov.sandia.cognition.statistics;

import gov.sandia.cognition.math.matrix.VectorFactory;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import junit.framework.TestCase;
import static org.junit.Assert.assertThrows;

/**
 * Unit tests for class {@code DiscreteSamplingUtil}.
 *
 * @author  Justin Basilico
 * @since   3.1
 */
public class DiscreteSamplingUtilTest
    extends TestCase
{
    protected Random random = new Random(211);

    /**
     * Creates a new test.
     *
     * @param   testName The test name.
     */
    public DiscreteSamplingUtilTest(
        String testName)
    {
        super(testName);
    }

    /**
     * Test of sampleIndexFromProbabilities method, of class DiscreteSamplingUtil.
     */
    public void testSampleIndexFromProbabilities()
    {
        double[] probabilities = {0.1, 0.7, 0.2};

        int[] counts = new int[3];
        for (int i = 0; i < 100; i++)
        {
            int index =
                DiscreteSamplingUtil.sampleIndexFromProbabilities(random, probabilities);
            assertTrue(index >= 0 && index < 3);
            counts[index]++;
        }

        assertTrue(counts[0] > 0);
        assertTrue(counts[1] > 0);
        assertTrue(counts[2] > 0);
        assertTrue(counts[0] < counts[1]);
        assertTrue(counts[1] > counts[2]);
        assertTrue(counts[0] < counts[1]);

        counts = new int[3];
        for (int i = 0; i < 100; i++)
        {
            int index =
                DiscreteSamplingUtil.sampleIndexFromProbabilities(random,
                    VectorFactory.getDefault().copyArray(probabilities));
            assertTrue(index >= 0 && index < 3);
            counts[index]++;
        }

        assertTrue(counts[0] > 0);
        assertTrue(counts[1] > 0);
        assertTrue(counts[2] > 0);
        assertTrue(counts[0] < counts[1]);
        assertTrue(counts[1] > counts[2]);
        assertTrue(counts[0] < counts[1]);

    }

    /**
     * Test of sampleIndexFromProportions method, of class DiscreteSamplingUtil.
     */
    public void testSampleIndexFromProportions()
    {
        double[] proportions = {0.5, 3.6, 1.1};

        int[] counts = new int[3];
        for (int i = 0; i < 100; i++)
        {
            int index =
                DiscreteSamplingUtil.sampleIndexFromProportions(random, proportions);
            assertTrue(index >= 0 && index < 3);
            counts[index]++;
        }

        assertTrue(counts[0] > 0);
        assertTrue(counts[1] > 0);
        assertTrue(counts[2] > 0);
        assertTrue(counts[0] < counts[1]);
        assertTrue(counts[1] > counts[2]);
        assertTrue(counts[0] < counts[1]);

        counts = new int[3];
        double sum = 0.5 + 3.6 + 1.1;
        for (int i = 0; i < 100; i++)
        {
            int index =
                DiscreteSamplingUtil.sampleIndexFromProportions(random, proportions, sum);
            assertTrue(index >= 0 && index < 3);
            counts[index]++;
        }
        
        assertTrue(counts[0] > 0);
        assertTrue(counts[1] > 0);
        assertTrue(counts[2] > 0);
        assertTrue(counts[0] < counts[1]);
        assertTrue(counts[1] > counts[2]);
        assertTrue(counts[0] < counts[1]);

    }

    /**
     * Tests that the proportion-based sampling methods reject inputs where
     * there is nothing to sample: all-zero proportions, empty arrays, and a
     * NaN sum. Previously all-zero proportions silently returned index 0.
     */
    public void testSampleFromZeroProportions()
    {
        final double[] zeros = {0.0, 0.0, 0.0};
        final double[] empty = {};

        assertThrows(IllegalArgumentException.class,
            () -> DiscreteSamplingUtil.sampleIndexFromProportions(random,
                zeros));

        assertThrows(IllegalArgumentException.class,
            () -> DiscreteSamplingUtil.sampleIndexFromProportions(random,
                zeros, 0.0));

        assertThrows(IllegalArgumentException.class,
            () -> DiscreteSamplingUtil.sampleIndexFromProportions(random, zeros,
                Double.NaN));

        assertThrows(IllegalArgumentException.class,
            () -> DiscreteSamplingUtil.sampleIndexFromProportions(random,
                empty));

        for (int sampleSize : new int[] {1, 5})
        {
            assertThrows(IllegalArgumentException.class,
                () -> DiscreteSamplingUtil.sampleIndicesFromProportions(random,
                    zeros,
                    sampleSize));
        }

        // The cumulative version of all zeros is also all zeros.
        assertThrows(IllegalArgumentException.class,
            () -> DiscreteSamplingUtil.sampleIndexFromCumulativeProportions(
                random,
                zeros));

        assertThrows(IllegalArgumentException.class,
            () -> DiscreteSamplingUtil.sampleIndexFromCumulativeProportions(
                random,
                empty));

        assertThrows(IllegalArgumentException.class,
            () -> DiscreteSamplingUtil.sampleIndicesFromCumulativeProportions(
                random,
                zeros, 5));
    }

    /**
     * Tests that when only one proportion is non-zero, sampling always picks
     * it, so the zero-sum check does not reject valid inputs that are mostly
     * zeros.
     */
    public void testSampleFromSingleNonZeroProportion()
    {
        final double[] proportions = {0.0, 0.0, 2.5};
        final double[] cumulative = {0.0, 0.0, 2.5};
        for (int i = 0; i < 100; i++)
        {
            assertEquals(2, DiscreteSamplingUtil.sampleIndexFromProportions(
                random, proportions));
            assertEquals(2, DiscreteSamplingUtil.sampleIndexFromProportions(
                random, proportions, 2.5));
            assertEquals(2, DiscreteSamplingUtil.sampleIndexFromCumulativeProportions(
                random, cumulative));
        }

        for (int index : DiscreteSamplingUtil.sampleIndicesFromProportions(
            random, proportions, 10))
        {
            assertEquals(2, index);
        }
    }

    /**
     * Test of sampleIndicesFromProportions method, of class DiscreteSamplingUtil.
     */
    public void testSampleIndicesFromProportions()
    {
        double[] proportions = {0.5, 3.6, 1.1};

        int[] counts = new int[3];
        int[] samples =
                DiscreteSamplingUtil.sampleIndicesFromProportions(random, proportions, 100);
        for (int i = 0; i < samples.length; i++)
        {
            int index = samples[i];
            assertTrue(index >= 0 && index < 3);
            counts[index]++;
        }

        assertTrue(counts[0] > 0);
        assertTrue(counts[1] > 0);
        assertTrue(counts[2] > 0);
        assertTrue(counts[0] < counts[1]);
        assertTrue(counts[1] > counts[2]);
        assertTrue(counts[0] < counts[1]);

    }

    /**
     * Test of sampleIndexFromCumulativeProportions method, of class DiscreteSamplingUtil.
     */
    public void testSampleIndexFromCumulativeProportions()
    {
        double[] cumulativeProportions = {0.5, 4.1, 5.2};

        int[] counts = new int[3];
        for (int i = 0; i < 100; i++)
        {
            int index =
                DiscreteSamplingUtil.sampleIndexFromCumulativeProportions(random,
                    cumulativeProportions);
            assertTrue(index >= 0 && index < 3);
            counts[index]++;
        }

        assertTrue(counts[0] > 0);
        assertTrue(counts[1] > 0);
        assertTrue(counts[2] > 0);
        assertTrue(counts[0] < counts[1]);
        assertTrue(counts[1] > counts[2]);
        assertTrue(counts[0] < counts[1]);
    }

    /**
     * Tests that proportions of zero are never sampled, even when the random
     * value lands exactly on a cumulative proportion.
     */
    public void testSampleIndexFromCumulativeProportionsZeros()
    {
        final double[] cumulativeProportions =
            {0.0, 0.0, 1.0, 1.0, 1.0, 3.0, 4.0, 4.0};
        final double[] values =
            {0.0, 0.125, 0.25, 0.5, 0.75, Math.nextDown(1.0)};
        final int[] expected = {2, 2, 5, 5, 6, 6};
        for (int i = 0; i < values.length; i++)
        {
            final double value = values[i];
            final Random fixed = new Random(1)
            {
                @Override
                public double nextDouble()
                {
                    return value;
                }
            };
            assertEquals(expected[i],
                DiscreteSamplingUtil.sampleIndexFromCumulativeProportions(
                    fixed, cumulativeProportions));
        }
    }

    /**
     * Test of sampleIndicesFromCumulativeProportions method, of class DiscreteSamplingUtil.
     */
    public void testSampleIndicesFromCumulativeProportions()
    {
        double[] cumulativeProportions = {0.5, 4.1, 4.1, 4.1, 5.2, 5.2};

        int[] counts = new int[cumulativeProportions.length];
        int[] samples = DiscreteSamplingUtil.sampleIndicesFromCumulativeProportions(
            random, cumulativeProportions, 100);
        for (int i = 0; i < samples.length; i++)
        {
            int index = samples[i];
            assertTrue(index >= 0 && index < cumulativeProportions.length);
            counts[index]++;
        }

        assertTrue(counts[0] > 0);
        assertTrue(counts[1] > 0);
        assertTrue(counts[2] == 0);
        assertTrue(counts[3] == 0);
        assertTrue(counts[4] > 0);
        assertTrue(counts[5] == 0);
        assertTrue(counts[0] < counts[1]);
        assertTrue(counts[1] > counts[2]);
        assertTrue(counts[0] < counts[1]);
    }

    /**
     * Test of sampleWithReplacement method, of class DiscreteSamplingUtil.
     */
    public void testSampleWithReplacement()
    {
        List<String> data = new ArrayList<String>();
        data.add("a");
        data.add("b");
        data.add("c");

        List<String> result =
            DiscreteSamplingUtil.sampleWithReplacement(random, data, 1);
        assertEquals(1, result.size());
        assertTrue(result.contains("a") || result.contains("b") || result.contains("c"));

        result = DiscreteSamplingUtil.sampleWithReplacement(random, data, 2);
        assertEquals(2, result.size());
        assertTrue(result.contains("a") || result.contains("b") || result.contains("c"));


        result = DiscreteSamplingUtil.sampleWithoutReplacement(random, data, 3);
        assertEquals(3, result.size());
        assertTrue(result.contains("a") || result.contains("b") || result.contains("c"));


        result = DiscreteSamplingUtil.sampleWithReplacement(random, data, 4);
        assertEquals(4, result.size());
        assertTrue(result.contains("a") || result.contains("b") || result.contains("c"));

        result = DiscreteSamplingUtil.sampleWithReplacement(random, data, 100);
        assertEquals(100, result.size());
        assertTrue(result.contains("a") && result.contains("b") && result.contains("c"));
        
        result = DiscreteSamplingUtil.sampleWithReplacement(random, data, 0);
        assertEquals(0, result.size());
    }


    /**
     * Test of sampleWithReplacementInto method, of class DiscreteSamplingUtil.
     */
    public void testSampleWithReplacementInto()
    {
        List<String> data = new ArrayList<String>();
        data.add("a");
        data.add("b");
        data.add("c");

        Collection<Object> result = new LinkedList<Object>();

        result.clear();
        DiscreteSamplingUtil.sampleWithReplacementInto(random, data, 1, result);
        assertEquals(1, result.size());
        assertTrue(result.contains("a") || result.contains("b") || result.contains("c"));

        result.clear();
        DiscreteSamplingUtil.sampleWithReplacementInto(random, data, 2, result);
        assertEquals(2, result.size());
        assertTrue(result.contains("a") || result.contains("b") || result.contains("c"));


        result.clear();
        DiscreteSamplingUtil.sampleWithReplacementInto(random, data, 3, result);
        assertEquals(3, result.size());
        assertTrue(result.contains("a") || result.contains("b") || result.contains("c"));


        result.clear();
        DiscreteSamplingUtil.sampleWithReplacementInto(random, data, 4, result);
        assertEquals(4, result.size());
        assertTrue(result.contains("a") || result.contains("b") || result.contains("c"));

        result.clear();
        DiscreteSamplingUtil.sampleWithReplacementInto(random, data, 100, result);
        assertEquals(100, result.size());
        assertTrue(result.contains("a") && result.contains("b") && result.contains("c"));

        result.clear();
        DiscreteSamplingUtil.sampleWithReplacementInto(random, data, 0, result);
        assertEquals(0, result.size());

        // This tests that it doesn't remove stuff.
        result.clear();
        result.add("d");
        result.add("e");
        DiscreteSamplingUtil.sampleWithReplacementInto(random, data, 1, result);
        assertEquals(3, result.size());
        assertTrue(result.contains("d"));
        assertTrue(result.contains("e"));
        assertTrue(result.contains("a") || result.contains("b") || result.contains("c"));
    }

    /**
     * Test of sampleWithoutReplacement method, of class DiscreteSamplingUtil.
     */
    public void testSampleWithoutReplacement()
    {
        List<String> data = new ArrayList<String>();
        data.add("a");
        data.add("b");
        data.add("c");

        List<String> result =
            DiscreteSamplingUtil.sampleWithoutReplacement(random, data, 1);
        assertEquals(1, result.size());
        assertTrue(result.contains("a") || result.contains("b") || result.contains("c"));

        result = DiscreteSamplingUtil.sampleWithoutReplacement(random, data, 2);
        assertEquals(2, result.size());
        
        int unique = 0;
        if (result.contains("a")) unique++;
        if (result.contains("b")) unique++;
        if (result.contains("c")) unique++;
        assertEquals(2, unique);


        result = DiscreteSamplingUtil.sampleWithoutReplacement(random, data, 3);
        assertEquals(3, result.size());
        assertTrue(result.contains("a") && result.contains("b") && result.contains("c"));

        assertThrows(IllegalArgumentException.class,
            () -> DiscreteSamplingUtil.sampleWithoutReplacement(random, data,
                4));

        assertThrows(IllegalArgumentException.class,
            () -> DiscreteSamplingUtil.sampleWithoutReplacement(random, data,
                0));

        assertThrows(IllegalArgumentException.class,
            () -> DiscreteSamplingUtil.sampleWithoutReplacement(random, data,
                -1));
    }

    /**
     * Tests that an index with a proportion of zero is never sampled, for the
     * smallest and largest random numbers.
     */
    public void testSampleNeverZeroProportion()
    {
        // The smallest random number is zero.
        final Random smallest = createConstantRandom(0.0);
        final double[] zeroFirst = {0.0, 1.0};
        assertEquals(1, DiscreteSamplingUtil.sampleIndexFromProbabilities(
            smallest, zeroFirst));
        assertEquals(1, DiscreteSamplingUtil.sampleIndexFromProbabilities(
            smallest, VectorFactory.getDefault().copyArray(zeroFirst)));
        assertEquals(1, DiscreteSamplingUtil.sampleIndexFromProportions(
            smallest, zeroFirst));
        assertEquals(1, DiscreteSamplingUtil.sampleIndicesFromProportions(
            smallest, zeroFirst, 1)[0]);
        assertEquals(1, DiscreteSamplingUtil.sampleIndicesFromProportions(
            smallest, zeroFirst, 2)[0]);

        // Subtracting 1/6 six times from the largest random number leaves a
        // tiny bit more than zero because of rounding.
        final Random largest = createConstantRandom(Math.nextDown(1.0));
        final double sixth = 1.0 / 6.0;
        final double[] zeroLast =
            {sixth, sixth, sixth, sixth, sixth, sixth, 0.0};
        assertEquals(5, DiscreteSamplingUtil.sampleIndexFromProbabilities(
            largest, zeroLast));
        assertEquals(5, DiscreteSamplingUtil.sampleIndexFromProbabilities(
            largest, VectorFactory.getDefault().copyArray(zeroLast)));
        assertEquals(5, DiscreteSamplingUtil.sampleIndexFromProportions(
            largest, zeroLast));
    }

    /**
     * Creates a random number generator that always gives the same value.
     *
     * @param   value
     *      The value for nextDouble to give.
     * @return
     *      The random number generator.
     */
    private static Random createConstantRandom(
        final double value)
    {
        return new Random(1)
        {
            @Override
            public double nextDouble()
            {
                return value;
            }
        };
    }
}
