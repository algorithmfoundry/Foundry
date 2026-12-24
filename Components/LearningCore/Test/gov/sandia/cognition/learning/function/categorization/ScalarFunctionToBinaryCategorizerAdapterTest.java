/*
 * File:                ScalarFunctionToBinaryCategorizerAdapterTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Jul 1, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.learning.function.categorization;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.algorithm.baseline.WeightedMeanLearner;
import gov.sandia.cognition.learning.algorithm.regression.LogisticRegression;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.DefaultWeightedInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for ScalarFunctionToBinaryCategorizerAdapterTest.
 *
 * @author krdixon
 */
public class ScalarFunctionToBinaryCategorizerAdapterTest
    extends ThresholdBinaryCategorizerTestHarness<String>
{

    /**
     * Tests for class ScalarFunctionToBinaryCategorizerAdapterTest.
     * @param testName Name of the test.
     */
    public ScalarFunctionToBinaryCategorizerAdapterTest(
        String testName)
    {
        super(testName);
    }


    /**
     * Maps string length onto a double
     */
    public static class StringLengthEvaluator
        extends AbstractCloneableSerializable
        implements Evaluator<String,Double>
    {

        public Double evaluate(
            String input)
        {
            return new Double( input.length() );
        }
        
    }

    @Override
    public ScalarFunctionToBinaryCategorizerAdapter<String> createInstance()
    {
        return new ScalarFunctionToBinaryCategorizerAdapter<String>(
            new StringLengthEvaluator(), RANDOM.nextGaussian() );
    }

    @Override
    public String createRandomInput()
    {
        String retval = "a";
        while( RANDOM.nextDouble() > 0.1 )
        {
            retval += String.valueOf(RANDOM.nextInt(255));
        }
        return retval;
    }



    /**
     * Tests the constructors of class ScalarFunctionToBinaryCategorizerAdapterTest.
     */
    public void testConstructors()
    {
        System.out.println( "Constructors" );

        ScalarFunctionToBinaryCategorizerAdapter<String> f = new ScalarFunctionToBinaryCategorizerAdapter<String>();
        assertNotNull( f );
        assertNull( f.getEvaluator() );
        assertEquals( ScalarFunctionToBinaryCategorizerAdapter.DEFAULT_THRESHOLD, f.getThreshold() );

        StringLengthEvaluator e = new StringLengthEvaluator();
        f = new ScalarFunctionToBinaryCategorizerAdapter<String>( e );
        assertNotNull( f );
        assertSame( e, f.getEvaluator() );
        assertEquals( ScalarFunctionToBinaryCategorizerAdapter.DEFAULT_THRESHOLD, f.getThreshold() );

        double t = RANDOM.nextGaussian();
        f = new ScalarFunctionToBinaryCategorizerAdapter<String>( e, t );
        assertNotNull( f );
        assertSame( e, f.getEvaluator() );
        assertEquals( t, f.getThreshold() );
    }


    /**
     * Clone local
     */
    public void testCloneLocal()
    {
        System.out.println( "Clone local" );

        ScalarFunctionToBinaryCategorizerAdapter<String> instance = this.createInstance();
        ScalarFunctionToBinaryCategorizerAdapter<String> clone = instance.clone();
        assertNotNull( clone );
        assertNotSame( instance, clone );
        assertNotSame( instance.getEvaluator(), clone.getEvaluator() );

    }


    /**
     * Test of evaluateWithoutThreshold method, of class ScalarFunctionToBinaryCategorizerAdapter.
     */
    public void testEvaluateWithoutThreshold()
    {
        System.out.println("evaluateWithoutThreshold");
        ScalarFunctionToBinaryCategorizerAdapter<String> instance = this.createInstance();
        assertEquals( 5.0, instance.evaluateWithoutThreshold("Kevin") );
    }

    /**
     * Test of getEvaluator method, of class ScalarFunctionToBinaryCategorizerAdapter.
     */
    public void testGetEvaluator()
    {
        System.out.println("getEvaluator");
        ScalarFunctionToBinaryCategorizerAdapter<?> instance = this.createInstance();
        assertNotNull( instance.getEvaluator() );
    }

    /**
     * Test of setEvaluator method, of class ScalarFunctionToBinaryCategorizerAdapter.
     */
    public void testSetEvaluator()
    {
        System.out.println("setEvaluator");
        ScalarFunctionToBinaryCategorizerAdapter<String> instance = this.createInstance();
        Evaluator<? super String,Double> f = instance.getEvaluator();
        assertNotNull( f );
        instance.setEvaluator(null);
        assertNull( instance.getEvaluator() );
        instance.setEvaluator(f);
        assertSame( f, instance.getEvaluator() );
    }

    /**
     * Test of the constructors, setters and clone of the Learner class.
     */
    public void testLearnerProperties()
    {
        assertEquals(0.5, ScalarFunctionToBinaryCategorizerAdapter.Learner.DEFAULT_THRESHOLD);

        ScalarFunctionToBinaryCategorizerAdapter.Learner<Vector2> instance =
            new ScalarFunctionToBinaryCategorizerAdapter.Learner<>();
        assertNull(instance.getLearner());
        assertEquals(0.5, instance.getThreshold());

        final LogisticRegression learner = new LogisticRegression(0.1);
        instance = new ScalarFunctionToBinaryCategorizerAdapter.Learner<>(learner);
        assertSame(learner, instance.getLearner());
        assertEquals(0.5, instance.getThreshold());

        instance = new ScalarFunctionToBinaryCategorizerAdapter.Learner<>(
            learner, 0.7);
        assertSame(learner, instance.getLearner());
        assertEquals(0.7, instance.getThreshold());

        final ScalarFunctionToBinaryCategorizerAdapter.Learner<?> clone =
            (ScalarFunctionToBinaryCategorizerAdapter.Learner<?>) instance.clone();
        assertNotSame(instance.getLearner(), clone.getLearner());
        assertEquals(0.7, clone.getThreshold());

        instance.setThreshold(0.2);
        assertEquals(0.2, instance.getThreshold());
        assertEquals(0.7, clone.getThreshold());
    }

    /**
     * Test of learn method of the Learner class with logistic regression.
     */
    public void testLearnerLearn()
    {
        final List<InputOutputPair<Vector2, Boolean>> data = new ArrayList<>();
        final ScalarFunctionToBinaryCategorizerAdapter.Learner<Vector2> instance =
            new ScalarFunctionToBinaryCategorizerAdapter.Learner<>(
                new LogisticRegression(0.1));

        // Logistic regression cannot learn from no data.
        assertNull(instance.learn(data));

        data.add(DefaultInputOutputPair.create(new Vector2(1.0, 2.0), true));
        data.add(DefaultInputOutputPair.create(new Vector2(2.0, 1.0), true));
        data.add(DefaultInputOutputPair.create(new Vector2(-1.0, -2.0), false));
        data.add(DefaultInputOutputPair.create(new Vector2(-2.0, -1.0), false));

        final ScalarFunctionToBinaryCategorizerAdapter<Vector2> result =
            instance.learn(data);
        assertEquals(0.5, result.getThreshold());
        for (final InputOutputPair<Vector2, Boolean> example : data)
        {
            assertEquals(example.getOutput(),
                result.evaluate(example.getInput()));
            assertEquals(
                result.getEvaluator().evaluate(example.getInput()) - 0.5,
                result.evaluateAsDouble(example.getInput()));
        }
    }

    /**
     * Test that the Learner class passes on example weights.
     */
    public void testLearnerWeights()
    {
        final List<InputOutputPair<String, Boolean>> data = new ArrayList<>();
        data.add(DefaultWeightedInputOutputPair.create("a", true, 3.0));
        data.add(DefaultWeightedInputOutputPair.create("b", false, 1.0));

        // The weighted mean of the outputs is 0.75.
        final ScalarFunctionToBinaryCategorizerAdapter<String> result =
            new ScalarFunctionToBinaryCategorizerAdapter.Learner<String>(
                new WeightedMeanLearner(), 0.7).learn(data);
        assertEquals(0.75, result.getEvaluator().evaluate("c"), 1e-12);
        assertEquals(0.05, result.evaluateAsDouble("c"), 1e-12);
        assertTrue(result.evaluate("c"));
    }

}
