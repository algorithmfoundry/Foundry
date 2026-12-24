/*
 * File:            BurrowsDeltaCategorizerTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.delta;

import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.data.ValueDiscriminantPair;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector3;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link BurrowsDeltaCategorizer}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class BurrowsDeltaCategorizerTest
    extends Object
{

    /** The tolerance for comparing values. */
    private static final double EPSILON = 1.0e-8;

    /**
     * Creates a new test.
     */
    public BurrowsDeltaCategorizerTest()
    {
        super();
    }

    /**
     * Test of learn method, of class BurrowsDeltaCategorizer.Learner. The
     * standard deviations are the unbiased ones.
     */
    @Test
    public void testLearn()
    {
        final BurrowsDeltaCategorizer<String> instance =
            new BurrowsDeltaCategorizer.Learner<String>().learn(
                this.createData());
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")),
            instance.getCategories());
        assertEquals(3, instance.getFeatureStddev().size());
        assertEquals(Math.sqrt(8.0 / 3.0),
            instance.getFeatureStddev().get(0), EPSILON);
        assertEquals(Math.sqrt(20.0 / 3.0),
            instance.getFeatureStddev().get(1), EPSILON);
    }

    /**
     * Test of evaluate method, of class BurrowsDeltaCategorizer.
     */
    @Test
    public void testEvaluate()
    {
        final BurrowsDeltaCategorizer<String> instance =
            new BurrowsDeltaCategorizer.Learner<String>().learn(
                this.createData());
        for (final InputOutputPair<Vector, String> example : this.createData())
        {
            assertEquals(example.getOutput(),
                instance.evaluate(example.getInput()));
        }
        assertEquals("a", instance.evaluate(new Vector3(1.0, 1.0, 5.0)));
        assertEquals("b", instance.evaluate(new Vector3(2.5, 9.0, 5.0)));
        assertEquals("c", instance.evaluate(new Vector3(6.0, 1.5, 5.0)));
    }

    /**
     * Test of evaluateWithDiscriminant method, of class
     * BurrowsDeltaCategorizer. The discriminant is the sum of the absolute
     * differences to the closest example, in standard deviations.
     */
    @Test
    public void testEvaluateWithDiscriminant()
    {
        final BurrowsDeltaCategorizer<String> instance =
            new BurrowsDeltaCategorizer.Learner<String>().learn(
                this.createData());
        final ValueDiscriminantPair<String, Double> result =
            instance.evaluateWithDiscriminant(new Vector3(1.5, 1.0, 5.0));
        assertEquals("a", result.getValue());
        assertEquals(0.5 / Math.sqrt(8.0 / 3.0) + 1.0 / Math.sqrt(20.0 / 3.0),
            result.getDiscriminant(), EPSILON);
    }

    /**
     * Tests that a feature that is constant in the training data has almost no
     * effect.
     */
    @Test
    public void testEvaluateConstantFeature()
    {
        final BurrowsDeltaCategorizer<String> instance =
            new BurrowsDeltaCategorizer.Learner<String>().learn(
                this.createData());
        assertEquals(
            instance.evaluateWithDiscriminant(
                new Vector3(1.5, 1.0, 5.0)).getDiscriminant(),
            instance.evaluateWithDiscriminant(
                new Vector3(1.5, 1.0, 9.0)).getDiscriminant(), EPSILON);
    }

    /**
     * Tests that learning again with the same learner doesn't change what it
     * learned before.
     */
    @Test
    public void testLearnTwice()
    {
        final BurrowsDeltaCategorizer.Learner<String> learner =
            new BurrowsDeltaCategorizer.Learner<>();
        final BurrowsDeltaCategorizer<String> first =
            learner.learn(this.createData());
        final Vector input = new Vector3(1.0, 1.0, 5.0);
        final double expected =
            first.evaluateWithDiscriminant(input).getDiscriminant();
        assertEquals("a", first.evaluate(input));

        final ArrayList<InputOutputPair<Vector, String>> otherData =
            new ArrayList<>();
        otherData.add(DefaultInputOutputPair.create(
            new Vector3(1.0, 1.0, 5.0), "x"));
        otherData.add(DefaultInputOutputPair.create(
            new Vector3(7.0, 2.0, 1.0), "y"));
        final BurrowsDeltaCategorizer<String> second = learner.learn(otherData);
        assertEquals("x", second.evaluate(input));

        assertEquals("a", first.evaluate(input));
        assertEquals(expected,
            first.evaluateWithDiscriminant(input).getDiscriminant(), 0.0);
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")),
            first.getCategories());
    }

    /**
     * Creates a small data set whose last feature is constant.
     *
     * @return
     *      The data.
     */
    private ArrayList<InputOutputPair<Vector, String>> createData()
    {
        final ArrayList<InputOutputPair<Vector, String>> result =
            new ArrayList<>();
        result.add(DefaultInputOutputPair.create(
            new Vector3(1.0, 0.0, 5.0), "a"));
        result.add(DefaultInputOutputPair.create(
            new Vector3(3.0, 4.0, 5.0), "b"));
        result.add(DefaultInputOutputPair.create(
            new Vector3(5.0, 2.0, 5.0), "c"));
        result.add(DefaultInputOutputPair.create(
            new Vector3(3.0, 6.0, 5.0), "b"));
        return result;
    }

}
