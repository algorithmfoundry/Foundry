/*
 * File:            CosineDeltaCategorizerTest.java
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
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.math.matrix.mtj.Vector3;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link CosineDeltaCategorizer}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class CosineDeltaCategorizerTest
    extends Object
{

    /** The tolerance for comparing values. */
    private static final double EPSILON = 1.0e-8;

    /**
     * Creates a new test.
     */
    public CosineDeltaCategorizerTest()
    {
        super();
    }

    /**
     * Test of learn method, of class CosineDeltaCategorizer.Learner. The
     * standard deviations are the unbiased ones.
     */
    @Test
    public void testLearn()
    {
        final CosineDeltaCategorizer<String> instance =
            new CosineDeltaCategorizer.Learner<String>().learn(
                this.createData());
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")),
            instance.getCategories());
        assertEquals(Arrays.asList(3.0, 3.0, 5.0),
            instance.getFeatureMeans());
        assertEquals(3, instance.getFeatureStddev().size());
        assertEquals(Math.sqrt(8.0 / 3.0),
            instance.getFeatureStddev().get(0), EPSILON);
        assertEquals(Math.sqrt(20.0 / 3.0),
            instance.getFeatureStddev().get(1), EPSILON);
    }

    /**
     * Test of evaluate method, of class CosineDeltaCategorizer.
     */
    @Test
    public void testEvaluate()
    {
        final CosineDeltaCategorizer<String> instance =
            new CosineDeltaCategorizer.Learner<String>().learn(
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
     * CosineDeltaCategorizer. The discriminant is the angle to the closest
     * example, after standardizing the features.
     */
    @Test
    public void testEvaluateWithDiscriminant()
    {
        final CosineDeltaCategorizer<String> instance =
            new CosineDeltaCategorizer.Learner<String>().learn(
                this.createData());
        final Vector scale = new Vector2(
            1.0 / Math.sqrt(8.0 / 3.0), 1.0 / Math.sqrt(20.0 / 3.0));
        final Vector input = new Vector2(1.5 - 3.0, 1.0 - 3.0).dotTimes(scale);
        final Vector closest =
            new Vector2(1.0 - 3.0, 0.0 - 3.0).dotTimes(scale);

        final ValueDiscriminantPair<String, Double> result =
            instance.evaluateWithDiscriminant(new Vector3(1.5, 1.0, 5.0));
        assertEquals("a", result.getValue());
        assertEquals(input.angle(closest), result.getDiscriminant(), EPSILON);

        // Inputs in the same direction from the mean have no angle between
        // them.
        final ArrayList<InputOutputPair<Vector, String>> data =
            new ArrayList<>();
        data.add(DefaultInputOutputPair.create(new Vector2(1.0, 1.0), "a"));
        data.add(DefaultInputOutputPair.create(new Vector2(3.0, 3.0), "b"));
        final CosineDeltaCategorizer<String> line =
            new CosineDeltaCategorizer.Learner<String>().learn(data);
        assertEquals("b", line.evaluate(new Vector2(9.0, 9.0)));
        assertEquals(0.0, line.evaluateWithDiscriminant(
            new Vector2(9.0, 9.0)).getDiscriminant(), 1.0e-7);
    }

    /**
     * Tests an input that is equal to the mean, which has no direction. It
     * counts as at a right angle to every example.
     */
    @Test
    public void testEvaluateMean()
    {
        final CosineDeltaCategorizer<String> instance =
            new CosineDeltaCategorizer.Learner<String>().learn(
                this.createData());
        final ValueDiscriminantPair<String, Double> result =
            instance.evaluateWithDiscriminant(new Vector3(3.0, 3.0, 5.0));
        assertEquals("a", result.getValue());
        assertEquals(0.5 * Math.PI, result.getDiscriminant(), EPSILON);
    }

    /**
     * Tests learning from one example, which is then equal to the mean.
     */
    @Test
    public void testLearnOneExample()
    {
        final CosineDeltaCategorizer<String> instance =
            new CosineDeltaCategorizer.Learner<String>().learn(
                this.createData().subList(0, 1));
        assertEquals("a", instance.evaluate(new Vector3(1.0, 0.0, 5.0)));
        assertEquals("a", instance.evaluate(new Vector3(4.0, 2.0, 1.0)));
    }

    /**
     * Tests that learning again with the same learner doesn't change what it
     * learned before.
     */
    @Test
    public void testLearnTwice()
    {
        final CosineDeltaCategorizer.Learner<String> learner =
            new CosineDeltaCategorizer.Learner<>();
        final CosineDeltaCategorizer<String> first =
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
        final CosineDeltaCategorizer<String> second = learner.learn(otherData);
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
