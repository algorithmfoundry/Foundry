/*
 * File:                MultiCategoryAdaBoostTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry Learning Core
 * 
 * Copyright March 24, 2011, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 */

package gov.sandia.cognition.learning.algorithm.ensemble;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.algorithm.BatchLearner;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.function.categorization.BinaryCategorizer;
import gov.sandia.cognition.learning.function.categorization.LinearBinaryCategorizer;
import gov.sandia.cognition.math.matrix.Vectorizable;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import java.util.ArrayList;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.performance.MeanZeroOneErrorEvaluator;
import gov.sandia.cognition.testutil.PropertyChecker;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class MultiCategoryAdaBoost.
 *
 * @author  Justin Basilico
 * @since   3.2.0
 */
public class MultiCategoryAdaBoostTest
{
    /**
     * Creates a new test.
     */
    public MultiCategoryAdaBoostTest()
    {
    }

    /**
     * Test of constructors of class MultiCategoryAdaBoost.
     */
    @Test
    public void testConstructors()
    {
        BinaryCategorizerSelector<Vectorizable> weakLearner = null;
        int maxIterations = MultiCategoryAdaBoost.DEFAULT_MAX_ITERATIONS;
        MultiCategoryAdaBoost<Vectorizable, Boolean> instance =
            new MultiCategoryAdaBoost<Vectorizable, Boolean>();
        assertSame(weakLearner, instance.getWeakLearner());
        assertEquals(maxIterations, instance.getMaxIterations());

        weakLearner = new BinaryCategorizerSelector<Vectorizable>();
        maxIterations = 2;
        instance = new MultiCategoryAdaBoost<Vectorizable, Boolean>(
            weakLearner, maxIterations);
        assertSame(weakLearner, instance.getWeakLearner());
        assertEquals(maxIterations, instance.getMaxIterations());
    }

    /**
     * Test of learn method, of class MultiCategoryAdaBoost.
     */
    @Test
    public void testLearn()
    {

        Vector2[] positives = new Vector2[]
        {
            new Vector2(2.00, 3.00),
            new Vector2(2.00, 4.00),
            new Vector2(3.00, 2.00),
            new Vector2(4.25, 3.75),
            new Vector2(4.00, 7.00),
            new Vector2(7.00, 4.00)
        };

        Vector2[] negatives = new Vector2[]
        {
            new Vector2(1.00, 1.00),
            new Vector2(1.00, 3.00),
            new Vector2(0.25, 4.00),
            new Vector2(2.00, 1.00),
            new Vector2(5.00, -3.00)
        };


        ArrayList<InputOutputPair<Vector2, Boolean>> examples =
            new ArrayList<InputOutputPair<Vector2, Boolean>>();
        for (Vector2 example : positives)
        {
            examples.add(new DefaultInputOutputPair<Vector2, Boolean>(example,
                true));
        }

        for (Vector2 example : negatives)
        {
            examples.add(new DefaultInputOutputPair<Vector2, Boolean>(example,
                false));
        }

        BinaryCategorizerSelector<Vectorizable> weakLearner =
            new BinaryCategorizerSelector<Vectorizable>();
        for (int i = 0; i < 8; i++)
        {
            double value = (double) i;
            weakLearner.getCategorizers().add(
                new LinearBinaryCategorizer(new Vector2(1.0, 0.0), -value));
            weakLearner.getCategorizers().add(
                new LinearBinaryCategorizer(new Vector2(0.0, 1.0), -value));
        }

        // This loop ensures that all of the learners are "weak". This means
        // none of them is 100% accurate.
        for (BinaryCategorizer<? super Vectorizable> categorizer :
            weakLearner.getCategorizers())
        {
            final double error = MeanZeroOneErrorEvaluator.compute(
                DatasetUtil.createTargetEstimatePairs(examples, categorizer));
            assertTrue(error > 0.0);
        }

        int maxIterations = 10;
        MultiCategoryAdaBoost<Vectorizable, Boolean> instance = new MultiCategoryAdaBoost<Vectorizable, Boolean>(
            weakLearner, maxIterations);

        WeightedVotingCategorizerEnsemble<Vectorizable, Boolean, ?> learned = instance.learn(
            examples);
        assertNotNull(learned);
        assertSame(learned, instance.getResult());

        for (Vector2 example : positives)
        {
            assertTrue(learned.evaluate(example));
        }

        for (Vector2 example : negatives)
        {
            assertFalse(learned.evaluate(example));
        }

        examples = new ArrayList<InputOutputPair<Vector2, Boolean>>();
        learned = instance.learn(examples);
        assertNull(learned);

        learned = instance.learn(null);
        assertNull(learned);

    }
    
    /**
     * Tests that learning stops when a weak learner makes no errors.
     */
    @Test
    public void testLearnPerfectMember()
    {
        final ArrayList<InputOutputPair<Vector2, Boolean>> examples =
            new ArrayList<>();
        examples.add(
            new DefaultInputOutputPair<>(new Vector2(-1.0, 1.0), false));
        examples.add(
            new DefaultInputOutputPair<>(new Vector2(1.0, 1.0), true));
        examples.add(
            new DefaultInputOutputPair<>(new Vector2(2.0, -1.0), true));

        // The first categorizer makes an error and the second makes none.
        final LinearBinaryCategorizer imperfect =
            new LinearBinaryCategorizer(new Vector2(0.0, -1.0), 0.0);
        final LinearBinaryCategorizer perfect =
            new LinearBinaryCategorizer(new Vector2(1.0, 0.0), 0.0);
        final BinaryCategorizerSelector<Vectorizable> weakLearner =
            new BinaryCategorizerSelector<>();
        weakLearner.getCategorizers().add(imperfect);
        weakLearner.getCategorizers().add(perfect);
        final MultiCategoryAdaBoost<Vectorizable, Boolean> instance =
            new MultiCategoryAdaBoost<>(weakLearner, 10);

        final WeightedVotingCategorizerEnsemble<Vectorizable, Boolean, ?>
            learned = instance.learn(examples);
        assertEquals(1, instance.getIteration());
        assertEquals(1, learned.getMembers().size());
        assertSame(perfect, learned.getMembers().get(0).getValue());
        assertEquals(-Math.log(Double.MIN_VALUE),
            learned.getMembers().get(0).getWeight(), 0.0);
        for (InputOutputPair<Vector2, Boolean> example : examples)
        {
            assertEquals(example.getOutput(),
                learned.evaluate(example.getInput()));
            assertEquals(1.0, learned.evaluateWithDiscriminant(
                example.getInput()).getWeight(), 0.0);
        }
    }

    /**
     * Tests that a member that makes no errors is added to the earlier ones,
     * for more than two categories.
     */
    @Test
    public void testLearnPerfectMemberLater()
    {
        final ArrayList<InputOutputPair<Integer, String>> examples =
            new ArrayList<>();
        examples.add(new DefaultInputOutputPair<>(0, "a"));
        examples.add(new DefaultInputOutputPair<>(1, "b"));
        examples.add(new DefaultInputOutputPair<>(2, "c"));

        // The first member is wrong for one example and the second is right
        // for all of them.
        final List<Evaluator<Integer, String>> members = Arrays.asList(
            input -> input == 0 ? "a" : "b",
            input -> examples.get(input).getOutput());
        final MultiCategoryAdaBoost<Integer, String> instance =
            new MultiCategoryAdaBoost<>(new SequenceLearner(members), 10);

        final WeightedVotingCategorizerEnsemble<Integer, String, ?> learned =
            instance.learn(examples);
        assertEquals(2, instance.getIteration());
        assertEquals(2, learned.getMembers().size());
        assertSame(members.get(0), learned.getMembers().get(0).getValue());
        assertEquals(
            Math.log(2.0), learned.getMembers().get(0).getWeight(), 1e-14);
        assertSame(members.get(1), learned.getMembers().get(1).getValue());
        for (InputOutputPair<Integer, String> example : examples)
        {
            assertEquals(example.getOutput(),
                learned.evaluate(example.getInput()));
        }
    }

    /**
     * Tests that a member that only looks like it makes no errors, because the
     * weight of an example was rounded down to zero, doesn't outvote the
     * earlier members.
     */
    @Test
    public void testLearnWeightRoundedToZero()
    {
        final ArrayList<InputOutputPair<Integer, String>> examples =
            new ArrayList<>();
        for (int i = 0; i < 8; i++)
        {
            examples.add(new DefaultInputOutputPair<>(i, "yes"));
        }

        // Each member is wrong for one example. Examples 0 and 7 are right for
        // so long that their weights become tiny. Then the member that is wrong
        // for 7 has such a small error rate that the weight of 0 rounds down to
        // zero, so the member that is wrong for 0 looks like it has no errors.
        final List<Evaluator<Integer, String>> members = new ArrayList<>();
        for (int i = 0; i < 1000; i++)
        {
            members.add(createMember(1 + i % 6));
        }
        members.add(createMember(7));
        members.add(createMember(0));
        final MultiCategoryAdaBoost<Integer, String> instance =
            new MultiCategoryAdaBoost<>(new SequenceLearner(members), 2000);

        final WeightedVotingCategorizerEnsemble<Integer, String, ?> learned =
            instance.learn(examples);
        assertEquals(1002, learned.getMembers().size());
        assertEquals(-Math.log(Double.MIN_VALUE),
            learned.getMembers().get(1001).getWeight(), 0.0);
        for (InputOutputPair<Integer, String> example : examples)
        {
            assertEquals("yes", learned.evaluate(example.getInput()));
        }
    }

    /**
     * Creates a member that gives "no" for one example and "yes" for the rest.
     *
     * @param   wrong
     *      The example to give "no" for.
     * @return
     *      The member.
     */
    private static Evaluator<Integer, String> createMember(
        final int wrong)
    {
        return input -> input == wrong ? "no" : "yes";
    }

    /**
     * Test of getWeakLearner method, of class MultiCategoryAdaBoost.
     */
    @Test
    public void testGetWeakLearner()
    {
        this.testSetWeakLearner();
    }

    /**
     * Test of setWeakLearner method, of class MultiCategoryAdaBoost.
     */
    @Test
    public void testSetWeakLearner()
    {
        MultiCategoryAdaBoost<Vectorizable, Boolean> instance =
            new MultiCategoryAdaBoost<Vectorizable, Boolean>();
        PropertyChecker.checkGetSetSame(instance::getWeakLearner,
            instance::setWeakLearner,
            null,
            Arrays.asList(
                new BinaryCategorizerSelector<Vectorizable>(), null,
                new BinaryCategorizerSelector<Vectorizable>()));
    }

    /**
     * A weak learner that ignores the data and gives fixed members in order.
     */
    private static class SequenceLearner
        extends AbstractCloneableSerializable
        implements BatchLearner<Object, Evaluator<Integer, String>>
    {

        /** The members that are left to give. */
        private final transient Iterator<Evaluator<Integer, String>> members;

        /**
         * Creates a new learner.
         *
         * @param   members
         *      The members to give.
         */
        private SequenceLearner(
            final List<Evaluator<Integer, String>> members)
        {
            super();

            this.members = members.iterator();
        }

        @Override
        public Evaluator<Integer, String> learn(
            final Object data)
        {
            return this.members.next();
        }

    }

}
