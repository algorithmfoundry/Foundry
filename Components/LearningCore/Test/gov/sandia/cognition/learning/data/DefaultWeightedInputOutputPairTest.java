/*
 * File:                DefaultWeightedInputOutputPairTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright October 5, 2006, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.learning.data;

import gov.sandia.cognition.testutil.EqualsChecker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import junit.framework.TestCase;
import static org.junit.Assert.assertThrows;


/**
 *
 * @author jdbasil
 */
public class DefaultWeightedInputOutputPairTest extends TestCase
{

    /** The random number generator for the tests. */
    protected Random random = new Random(1);
    
    public DefaultWeightedInputOutputPairTest(String testName)
    {
        super(testName);
    }

    public void testConstants()
    {
        assertEquals(1.0, DefaultWeightedInputOutputPair.DEFAULT_WEIGHT);
    }
    
    public void testConstructors()
    {
        WeightedInputOutputPair<Object, Object> instance = 
            new DefaultWeightedInputOutputPair<Object, Object>();
        assertNull(instance.getInput());
        assertNull(instance.getOutput());
        assertEquals(DefaultWeightedInputOutputPair.DEFAULT_WEIGHT, instance.getWeight());
        
        Object input = new Object();
        Object output = new Object();
        double weight = this.random.nextDouble();
        instance = new DefaultWeightedInputOutputPair<Object, Object>(input, output, weight);
        assertSame(input, instance.getInput());
        assertSame(output, instance.getOutput());
        assertEquals(weight, instance.getWeight());
        
        weight = this.random.nextDouble();
        instance = new DefaultWeightedInputOutputPair<Object, Object>(instance, weight);
        assertSame(input, instance.getInput());
        assertSame(output, instance.getOutput());
        assertEquals(weight, instance.getWeight());
    }

    public void testCreate()
    {
        System.out.println( "Create" );

        Double input = 1.0;
        Integer output = 2;
        double weight = 3.1415;
        WeightedInputOutputPair<Double, Integer> instance = DefaultWeightedInputOutputPair.create(input,output,weight);
        assertSame( input, instance.getInput() );
        assertSame( output, instance.getOutput() );
        assertEquals( weight, instance.getWeight() );
    }

    /**
     * Test of getWeight method, of class gov.sandia.isrc.learning.util.data.WeightedInputOutputPair.
     */
    public void testGetWeight()
    {
        double weight = this.random.nextDouble();
        WeightedInputOutputPair<Object, Object> instance = 
            new DefaultWeightedInputOutputPair<Object, Object>(null, null, weight);
        
        assertEquals(weight, instance.getWeight());
    }

    /**
     * Test of setWeight method, of class gov.sandia.isrc.learning.util.data.WeightedInputOutputPair.
     */
    public void testSetWeight()
    {
        double weight = this.random.nextDouble();
        DefaultWeightedInputOutputPair<Object, Object> instance =
            new DefaultWeightedInputOutputPair<Object, Object>(null, null, weight);
        
        assertEquals(weight, instance.getWeight());
        
        double newWeight = this.random.nextDouble();
        
        instance.setWeight(newWeight);
        assertEquals(newWeight, instance.getWeight());
    }

    public void testMergeCollections()
    {
        System.out.println( "mergeCollections" );

        List<Double> inputs = Arrays.asList( 1.0, 2.0, 3.0 );
        List<Integer> outputs = Arrays.asList( 0, 1, 2 );
        List<Double> weights = Arrays.asList( 10.0, 11.0, 12.0 );

        ArrayList<DefaultWeightedInputOutputPair<Double,Integer>> pairs =
            DefaultWeightedInputOutputPair.mergeCollections(inputs, outputs,weights);
        assertEquals( inputs.size(), pairs.size() );
        for( int i = 0; i < pairs.size(); i++ )
        {
            assertSame( inputs.get(i), pairs.get(i).getInput() );
            assertSame( outputs.get(i), pairs.get(i).getOutput() );
            assertEquals( weights.get(i), pairs.get(i).getWeight() );
        }

        weights = new ArrayList<Double>(1);
        try
        {
            DefaultWeightedInputOutputPair.mergeCollections(inputs, outputs,weights);
            fail( "Not the same size!" );
        }
        catch (Exception e)
        {
            System.out.println( "Good: " + e );
        }

    }

    /** Checks each length independently before merging. */
    public void testMismatchedLengths()
    {
        assertThrows(IllegalArgumentException.class, () ->
            DefaultWeightedInputOutputPair.mergeCollections(
                Arrays.asList(1), Arrays.asList(2), Arrays.asList(3, 4)));
        assertThrows(IllegalArgumentException.class, () ->
            DefaultWeightedInputOutputPair.mergeCollections(
                Arrays.asList(1), Arrays.asList(2, 3), Arrays.asList(4)));
    }

    /**
     * Test of equals and hashCode methods, of class
     * DefaultWeightedInputOutputPair.
     */
    public void testEquals()
    {
        new EqualsChecker()
            .addGroup(new DefaultWeightedInputOutputPair<>("a", "b", 1.0),
                new DefaultWeightedInputOutputPair<>("a", "b", 1.0))
            .addGroup(new DefaultWeightedInputOutputPair<>("a", "b", 2.0))
            .addGroup(new DefaultWeightedInputOutputPair<>("a", "c", 1.0))
            .addGroup(new DefaultWeightedInputOutputPair<>("c", "b", 1.0))
            // A NaN weight is only equal to another NaN weight.
            .addGroup(
                new DefaultWeightedInputOutputPair<>("a", "b", Double.NaN),
                new DefaultWeightedInputOutputPair<>("a", "b", Double.NaN))
            .check();
    }
}
