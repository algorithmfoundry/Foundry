/*
 * File:                SuccessiveOverrelaxationTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright March 13, 2008, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 * See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.learning.algorithm.svm;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.categorization.KernelBinaryCategorizer;
import gov.sandia.cognition.learning.function.kernel.LinearKernel;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.testutil.CloneChecker;
import java.util.ArrayList;
import java.util.Arrays;
import junit.framework.TestCase;
import static org.junit.Assert.assertThrows;

/**
 * Tests of SuccessiveOverrelaxation
 * @author  Justin Basilico
 * @since   2.1
 */
public class SuccessiveOverrelaxationTest
    extends TestCase
{
    /**
     * Creates a new test.
     *
     * @param   testName The test name.
     */
    public SuccessiveOverrelaxationTest(
        String testName)
    {
        super(testName);
    }

    /**
     * Tests of clone
     */
    public void testClone()
    {
        System.out.println( "Clone" );
        final SuccessiveOverrelaxation<Vector> instance = new SuccessiveOverrelaxation<Vector>(
            LinearKernel.getInstance());

        CloneChecker.check(instance);
        SuccessiveOverrelaxation<Vector> clone = (SuccessiveOverrelaxation<Vector>) instance.clone();
        assertSame( instance.getKernel(), clone.getKernel() );
    }


    public void testLearn()
    {
        final SuccessiveOverrelaxation<Vector> instance = new SuccessiveOverrelaxation<Vector>(
            LinearKernel.getInstance());
        
        Vector2[] positives = new Vector2[] {
            new Vector2(1.00, 1.00),
            new Vector2(1.00, 3.00),
            new Vector2(0.25, 4.00),
            new Vector2(2.00, 1.00),
            new Vector2(5.00, -3.00)
        };

        Vector2[] negatives = new Vector2[] {
            new Vector2(2.00, 3.00),
            new Vector2(2.00, 4.00),
            new Vector2(3.00, 2.00),
            new Vector2(4.25, 3.75),
            new Vector2(4.00, 7.00),
            new Vector2(7.00, 4.00)
        };

        ArrayList<InputOutputPair<Vector2, Boolean>> examples =
            new ArrayList<InputOutputPair<Vector2, Boolean>>();
        examples.addAll(DefaultInputOutputPair.labelCollection(
            Arrays.asList(positives), true));
        examples.addAll(DefaultInputOutputPair.labelCollection(
            Arrays.asList(negatives), false));
        
        Evaluator<? super Vector,Boolean> result = instance.learn(examples);
//System.out.println("Iteration: " + instance.getIteration());
//System.out.println("Change: " + instance.getTotalChange());
//for (WeightedValue<? extends Vector> example : result.getExamples())
//{
//    System.out.println("" + example.getWeight());
//}

        assertEquals(result, instance.getResult());
        assertTrue(instance.getTotalChange() < instance.getMinChange());
        
        // A 2D example that is linearly separable will have exactly 3 support
        // vectors.
        assertEquals(3, ((KernelBinaryCategorizer) result).getExamples().size());

        for (Vector2 example : positives)
        {
            assertTrue(result.evaluate(example));
        }

        for (Vector2 example : negatives)
        {
            assertFalse(result.evaluate(example));
        }
        
        instance.setMaxIterations(1000);
        result = instance.learn(examples);
        assertEquals(result, instance.getResult());


        for (Vector2 example : positives)
        {
            assertTrue(result.evaluate(example));
        }

        for (Vector2 example : negatives)
        {
            assertFalse(result.evaluate(example));
        }

        instance.setMaxIterations(instance.getIteration() / 2);
        result = instance.learn(examples);
        //assertTrue(instance.getErrorCount() > 0);

        examples = new ArrayList<InputOutputPair<Vector2, Boolean>>();
        result = instance.learn(examples);
        assertNull(result);

        result = instance.learn(null);
        assertNull(result);
    }

    /**
     * Tests setMaxWeight, setOverrelaxation and setMinChange of class
     * SuccessiveOverrelaxation with bad values.
     */
    public void testSettersBad()
    {
        final SuccessiveOverrelaxation<Vector> instance =
            new SuccessiveOverrelaxation<Vector>();
        for (final double bad : new double[] {-1.0, 0.0, Double.NaN})
        {
            assertThrows(IllegalArgumentException.class, () ->
                instance.setMaxWeight(bad));
        }
        for (final double bad : new double[] {0.0, 2.0, Double.NaN})
        {
            assertThrows(IllegalArgumentException.class, () ->
                instance.setOverrelaxation(bad));
        }
        instance.setMinChange(0.0);
        for (final double bad : new double[] {-0.1, Double.NaN})
        {
            assertThrows(IllegalArgumentException.class, () ->
                instance.setMinChange(bad));
        }
    }

    /**
     * Tests that each example has its own weight when the data repeats one,
     * whether it is the same object or an equal one.
     */
    public void testLearnRepeatedExample()
    {
        final InputOutputPair<Vector, Boolean> example =
            new DefaultInputOutputPair<>(new Vector2(1.0, 0.0), true);
        final InputOutputPair<Vector, Boolean> other =
            new DefaultInputOutputPair<>(new Vector2(2.0, 0.0), false);
        final InputOutputPair<Vector, Boolean> equal =
            new DefaultInputOutputPair<>(new Vector2(1.0, 0.0), true);
        for (final InputOutputPair<Vector, Boolean> repeated
            : Arrays.asList(example, equal))
        {
            final SuccessiveOverrelaxation<Vector> instance =
                new SuccessiveOverrelaxation<>();
            instance.setKernel(LinearKernel.getInstance());
            instance.setMaxIterations(1);
            // The weights reach this limit, so all of them stay above zero.
            instance.setMaxWeight(0.1);
            assertEquals(3, instance.learn(
                Arrays.asList(example, other, repeated)).getExamples().size());
        }
    }
}
