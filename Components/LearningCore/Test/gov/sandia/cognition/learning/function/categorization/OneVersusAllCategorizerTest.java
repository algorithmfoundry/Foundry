/*
 * File:            OneVersusAllCategorizerTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.function.categorization;

import gov.sandia.cognition.learning.algorithm.perceptron.Perceptron;
import gov.sandia.cognition.learning.algorithm.regression.LogisticRegression;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.DefaultWeightedInputOutputPair;
import gov.sandia.cognition.learning.data.DefaultWeightedValueDiscriminant;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.data.WeightedInputOutputPair;
import gov.sandia.cognition.math.matrix.Vectorizable;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link OneVersusAllCategorizer}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class OneVersusAllCategorizerTest
    extends Object
{

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public OneVersusAllCategorizerTest()
    {
        super();
    }

    /**
     * Creates a categorizer for a, b and c. The score for a is the first
     * element, for b it is the second, and for c it is always zero.
     *
     * @return
     *      A new categorizer.
     */
    protected OneVersusAllCategorizer<Vector2, String> createInstance()
    {
        final Map<String, DiscriminantBinaryCategorizer<? super Vector2>> binaryCategorizers =
            new LinkedHashMap<>();
        binaryCategorizers.put("a",
            new LinearBinaryCategorizer(new Vector2(1.0, 0.0), 0.0));
        binaryCategorizers.put("b",
            new LinearBinaryCategorizer(new Vector2(0.0, 1.0), 0.0));
        binaryCategorizers.put("c", new LinearBinaryCategorizer(null, 0.0));
        return new OneVersusAllCategorizer<>(
            new LinkedHashSet<>(Arrays.asList("a", "b", "c")),
            binaryCategorizers);
    }

    /**
     * Creates examples in clusters evenly spaced around the unit circle.
     *
     * @param   categoryCount
     *      The number of clusters, whose categories are numbered from 0.
     * @param   deviation
     *      The standard deviation of each cluster.
     * @return
     *      The examples.
     */
    protected List<InputOutputPair<Vector2, Integer>> createClusters(
        final int categoryCount,
        final double deviation)
    {
        final List<InputOutputPair<Vector2, Integer>> result =
            new ArrayList<>();
        for (int i = 0; i < 50 * categoryCount; i++)
        {
            final int category = i % categoryCount;
            final double angle = 2.0 * Math.PI * category / categoryCount;
            result.add(DefaultInputOutputPair.create(new Vector2(
                Math.cos(angle) + deviation * this.random.nextGaussian(),
                Math.sin(angle) + deviation * this.random.nextGaussian()),
                category));
        }
        return result;
    }

    /**
     * Test of constructors of class OneVersusAllCategorizer.
     */
    @Test
    public void testConstructors()
    {
        OneVersusAllCategorizer<Vector2, String> instance =
            new OneVersusAllCategorizer<>();
        assertTrue(instance.getCategories().isEmpty());
        assertTrue(instance.getBinaryCategorizers().isEmpty());

        final Set<String> categories = new LinkedHashSet<>();
        final Map<String, DiscriminantBinaryCategorizer<? super Vector2>> binaryCategorizers =
            new LinkedHashMap<>();
        instance = new OneVersusAllCategorizer<>(
            categories, binaryCategorizers);
        assertSame(categories, instance.getCategories());
        assertSame(binaryCategorizers, instance.getBinaryCategorizers());
    }

    /**
     * Test of clone method, of class OneVersusAllCategorizer.
     */
    @Test
    public void testClone()
    {
        final OneVersusAllCategorizer<Vector2, String> instance =
            this.createInstance();
        final OneVersusAllCategorizer<Vector2, String> clone = instance.clone();
        assertNotSame(instance, clone);
        assertEquals(instance.getCategories(), clone.getCategories());
        assertNotSame(instance.getCategories(), clone.getCategories());
        assertEquals(instance.getBinaryCategorizers().keySet(),
            clone.getBinaryCategorizers().keySet());

        // Changing the original does not change the clone.
        ((LinearBinaryCategorizer) instance.getBinaryCategorizers().get("a"))
            .getWeights().setElement(0, -1.0);
        final Vector2 input = new Vector2(3.0, 2.0);
        assertEquals("b", instance.evaluate(input));
        assertEquals("a", clone.evaluate(input));
        instance.getBinaryCategorizers().clear();
        assertEquals("a", clone.evaluate(input));
    }

    /**
     * Test of evaluate method, of class OneVersusAllCategorizer.
     */
    @Test
    public void testEvaluate()
    {
        final OneVersusAllCategorizer<Vector2, String> instance =
            this.createInstance();

        // More than one says yes.
        assertEquals("a", instance.evaluate(new Vector2(3.0, 2.0)));
        assertEquals("b", instance.evaluate(new Vector2(2.0, 3.0)));
        assertEquals("c", instance.evaluate(new Vector2(-2.0, -3.0)));

        // No categories.
        assertNull(new OneVersusAllCategorizer<Vector2, String>().evaluate(
            new Vector2()));
    }

    /**
     * Test of evaluateWithDiscriminant method, of class OneVersusAllCategorizer.
     */
    @Test
    public void testEvaluateWithDiscriminant()
    {
        final OneVersusAllCategorizer<Vector2, String> instance =
            this.createInstance();
        DefaultWeightedValueDiscriminant<String> result =
            instance.evaluateWithDiscriminant(new Vector2(2.0, 3.0));
        assertEquals("b", result.getValue());
        assertEquals(3.0, result.getDiscriminant(), 0.0);

        // The first category wins a tie.
        assertEquals("a", instance.evaluate(new Vector2(2.0, 2.0)));
        assertEquals("b", instance.evaluate(new Vector2(-1.0, 0.0)));

        // The highest score can be negative.
        instance.getBinaryCategorizers().remove("c");
        result = instance.evaluateWithDiscriminant(new Vector2(-3.0, -2.0));
        assertEquals("b", result.getValue());
        assertEquals(-2.0, result.getDiscriminant(), 0.0);

        // Scores that are NaN are ignored.
        instance.getBinaryCategorizers().put("a",
            new LinearBinaryCategorizer(null, Double.NaN));
        assertEquals("b", instance.evaluate(new Vector2(3.0, -2.0)));
        assertNull(instance.evaluateWithDiscriminant(
            new Vector2(Double.NaN, Double.NaN)));

        // Infinite scores are not ignored.
        instance.getBinaryCategorizers().put("a",
            new LinearBinaryCategorizer(null, Double.NEGATIVE_INFINITY));
        instance.getBinaryCategorizers().remove("b");
        assertEquals("a", instance.evaluate(new Vector2()));
    }

    /**
     * Test of getBinaryCategorizers method, of class OneVersusAllCategorizer.
     */
    @Test
    public void testGetBinaryCategorizers()
    {
        this.testSetBinaryCategorizers();
    }

    /**
     * Test of setBinaryCategorizers method, of class OneVersusAllCategorizer.
     */
    @Test
    public void testSetBinaryCategorizers()
    {
        final OneVersusAllCategorizer<Vector2, String> instance =
            this.createInstance();
        final Map<String, DiscriminantBinaryCategorizer<? super Vector2>> binaryCategorizers =
            new LinkedHashMap<>();
        instance.setBinaryCategorizers(binaryCategorizers);
        assertSame(binaryCategorizers, instance.getBinaryCategorizers());

        boolean exceptionThrown = false;
        try
        {
            instance.setBinaryCategorizers(null);
        }
        catch (IllegalArgumentException e)
        {
            exceptionThrown = true;
        }
        finally
        {
            assertTrue(exceptionThrown);
        }
        assertSame(binaryCategorizers, instance.getBinaryCategorizers());
    }

    /**
     * Test of the constructors of the Learner class.
     */
    @Test
    public void testLearnerConstructors()
    {
        OneVersusAllCategorizer.Learner<Vector2, String> instance =
            new OneVersusAllCategorizer.Learner<>();
        assertNull(instance.getLearner());

        final Perceptron learner = new Perceptron();
        instance = new OneVersusAllCategorizer.Learner<>(learner);
        assertSame(learner, instance.getLearner());
    }

    /**
     * Test of learn method of the Learner class with a perceptron.
     */
    @Test
    public void testLearnerPerceptron()
    {
        final OneVersusAllCategorizer.Learner<Vector2, Integer> instance =
            new OneVersusAllCategorizer.Learner<>(new Perceptron());
        for (int categoryCount = 2; categoryCount <= 5; categoryCount++)
        {
            final List<InputOutputPair<Vector2, Integer>> data =
                this.createClusters(categoryCount, 0.05);
            final OneVersusAllCategorizer<Vector2, Integer> result =
                instance.learn(data);
            assertEquals(DatasetUtil.findUniqueOutputs(data),
                result.getCategories());
            assertEquals(result.getCategories(),
                result.getBinaryCategorizers().keySet());
            for (final InputOutputPair<Vector2, Integer> example : data)
            {
                assertEquals(example.getOutput(),
                    result.evaluate(example.getInput()));
            }
        }
    }

    /**
     * Test of learn method of the Learner class with logistic regression,
     * compared with training each function by hand.
     */
    @Test
    public void testLearnerLogisticRegression()
    {
        final List<InputOutputPair<Vector2, Integer>> data =
            this.createClusters(4, 0.5);
        final OneVersusAllCategorizer<Vector2, Integer> result =
            new OneVersusAllCategorizer.Learner<Vector2, Integer>(
                new ScalarFunctionToBinaryCategorizerAdapter.Learner<>(
                    new LogisticRegression(0.1))).learn(data);

        final List<LogisticRegression.Function> functions = new ArrayList<>();
        for (int category = 0; category < 4; category++)
        {
            final List<InputOutputPair<Vector2, Double>> scalarData =
                new ArrayList<>();
            for (final InputOutputPair<Vector2, Integer> example : data)
            {
                scalarData.add(DefaultInputOutputPair.create(
                    example.getInput(),
                    example.getOutput() == category ? 1.0 : 0.0));
            }
            functions.add(new LogisticRegression(0.1).learn(scalarData));
        }

        for (final InputOutputPair<Vector2, Integer> example : data)
        {
            int expected = 0;
            for (int category = 1; category < 4; category++)
            {
                if (functions.get(category).evaluate(example.getInput())
                    > functions.get(expected).evaluate(example.getInput()))
                {
                    expected = category;
                }
            }
            assertEquals(expected,
                result.evaluate(example.getInput()).intValue());
        }
    }

    /**
     * Test of learn method of the Learner class with fewer than two
     * categories, where the binary learner is not used.
     */
    @Test
    public void testLearnerFewCategories()
    {
        final OneVersusAllCategorizer.Learner<Vector2, String> instance =
            new OneVersusAllCategorizer.Learner<>();
        final List<InputOutputPair<Vector2, String>> data = new ArrayList<>();

        OneVersusAllCategorizer<Vector2, String> result = instance.learn(data);
        assertTrue(result.getCategories().isEmpty());
        assertNull(result.evaluate(new Vector2()));

        data.add(DefaultInputOutputPair.create(new Vector2(1.0, 2.0), "a"));
        data.add(DefaultInputOutputPair.create(new Vector2(2.0, 1.0), "a"));
        result = instance.learn(data);
        assertEquals(1, result.getCategories().size());
        assertEquals("a", result.evaluate(new Vector2()));
        assertEquals(1.0, result.evaluateWithDiscriminant(
            new Vector2()).getDiscriminant(), 0.0);
    }

    /**
     * Test of the data that the Learner class gives to the binary learner,
     * including weights and a null category.
     */
    @Test
    public void testLearnerBinaryData()
    {
        final List<InputOutputPair<Vector2, String>> data = new ArrayList<>();
        data.add(DefaultWeightedInputOutputPair.create(
            new Vector2(1.0, 0.0), "a", 3.0));
        data.add(DefaultInputOutputPair.create(new Vector2(0.0, 1.0), null));
        data.add(DefaultWeightedInputOutputPair.create(
            new Vector2(1.0, 1.0), "a", 0.5));

        // Keep the data that the binary learner is given.
        final List<Collection<? extends InputOutputPair<? extends Vectorizable, Boolean>>> received =
            new ArrayList<>();
        final Perceptron recorder = new Perceptron()
        {
            @Override
            public LinearBinaryCategorizer learn(
                final Collection<? extends InputOutputPair<? extends Vectorizable, Boolean>> data)
            {
                received.add(data);
                return super.learn(data);
            }
        };

        final OneVersusAllCategorizer<Vector2, String> result =
            new OneVersusAllCategorizer.Learner<Vector2, String>(
                recorder).learn(data);
        assertEquals(new LinkedHashSet<>(Arrays.asList("a", null)),
            result.getCategories());

        assertEquals(2, received.size());
        assertEquals(Arrays.asList(true, false, true),
            DatasetUtil.outputsList(received.get(0)));
        assertEquals(Arrays.asList(false, true, false),
            DatasetUtil.outputsList(received.get(1)));
        for (final Collection<? extends InputOutputPair<? extends Vectorizable, Boolean>> binaryData
            : received)
        {
            int index = 0;
            for (final InputOutputPair<? extends Vectorizable, Boolean> example
                : binaryData)
            {
                final InputOutputPair<Vector2, String> original =
                    data.get(index);
                assertSame(original.getInput(), example.getInput());
                assertEquals(original instanceof WeightedInputOutputPair,
                    example instanceof WeightedInputOutputPair);
                assertEquals(DatasetUtil.getWeight(original),
                    DatasetUtil.getWeight(example), 0.0);
                index++;
            }
        }
    }

}
