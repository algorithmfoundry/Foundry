/*
 * File:                GeneralConfidenceIntervalEvaluatorTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright October 30, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.statistics.method;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.Random;
import junit.framework.TestCase;

/**
 *
 * @author Kevin R. Dixon
 */
public class FieldConfidenceIntervalTest
    extends TestCase
{

    Random random = new Random( 1 );

    public FieldConfidenceIntervalTest(
        String testName)
    {
        super(testName);
    }
    
    public static class TestClass
    {
        
        private int i1;

        protected short s1;
        
        public byte b1;
        
        float f1;
        
        private double d1;
        
        protected Integer I1;

        public Double D1;
        
        String string1 = "This shouldn't be included";

        public TestClass(
            Random random )
        {
            this.i1 = random.nextInt( 1000 );
            this.s1 = (short) random.nextInt( 1000 );
            this.b1 = (byte) random.nextInt( 100 );
            this.f1 = random.nextFloat();
            this.d1 = random.nextDouble();
            this.I1 = random.nextInt( 1000 );
            this.D1 = random.nextDouble();
        }
        
    }
    
    /**
     * Test of computeConfidenceInterval method, of class gov.sandia.cognition.learning.util.statistics.GeneralConfidenceIntervalEvaluator.
     */
    public void testComputeConfidenceInterval()
    {
        System.out.println("computeConfidenceInterval");
        
        Collection<TestClass> data = new LinkedList<TestClass>();
        int N = 3;
        for( int i = 0; i < N; i++ )
        {
            data.add( new TestClass( random ) );
        }
        double confidence = random.nextDouble();

        ArrayList<FieldConfidenceInterval> fcis = 
            FieldConfidenceInterval.computeConfidenceInterval( 
                data, new StudentTConfidence(), confidence );
        
        for( FieldConfidenceInterval f : fcis )
        {
            System.out.println( f );
        }
        
        assertEquals( 7, fcis.size() );
        
    }

    /**
     * Tests checking the value of a field, including a private one.
     */
    public void testWithinInterval()
        throws NoSuchFieldException
    {
        TestClass value = new TestClass( random );
        Field field = TestClass.class.getDeclaredField( "d1" );
        value.d1 = 2.0;
        FieldConfidenceInterval instance = new FieldConfidenceInterval(
            field, new ConfidenceInterval( 2.0, 1.0, 3.0, 0.95, 10 ) );
        assertTrue( instance.withinInterval( value ) );
        value.d1 = 3.5;
        assertFalse( instance.withinInterval( value ) );

        // An object without the field is never within the interval.
        assertFalse( instance.withinInterval( "other" ) );

        assertTrue( instance.isMatch( field ) );
        assertTrue( instance.isMatch( "d1" ) );
        assertFalse( instance.isMatch( "i1" ) );
    }
    
}
