/*
 * File:                DefaultInfiniteVectorTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Apr 26, 2011, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.math.matrix;

/**
 * Tests for class DefaultInfiniteVectorTest.
 * @author krdixon
 */
public class DefaultInfiniteVectorTest
    extends InfiniteVectorTestHarness<String>
{
    /**
     * Default Constructor
     */
    public DefaultInfiniteVectorTest(
        String name )
    {
        super( name );
    }

    @Override
    protected DefaultInfiniteVector<String> createZero()
    {
        return new DefaultInfiniteVector<>();
    }
    
    @Override
    protected DefaultInfiniteVector<String> createRandom()
    {
        String[] s2 = { "f", "e", "d", "c", "b" };
        DefaultInfiniteVector<String> v2 =
            new DefaultInfiniteVector<String>();
        for( String s : s2 )
        {
            v2.set( s, RANDOM.nextDouble() );
        }
        return v2;
    }

    protected DefaultInfiniteVector<String> createOther()
    {
        String[] s1 = { "a", "b", "c", "d" };
        DefaultInfiniteVector<String> v1 =
            new DefaultInfiniteVector<String>();
        for( String s : s1 )
        {
            v1.set( s, RANDOM.nextDouble() );
        }
        return v1;
    }

    @Override
    protected DefaultInfiniteVector<String> createRandom2()
    {
        return this.createOther();
    }

    /**
     * Constructor
     */
    public void testConstructors()
    {
        System.out.println( "Constructors" );

        DefaultInfiniteVector<String> instance = new DefaultInfiniteVector<String>();
    }

    @Override
    protected InfiniteVector<String> createVector(
        int numDim)
    {
        DefaultInfiniteVector<String> instance =
            new DefaultInfiniteVector<String>();
        for( int i = 0; i < numDim; i++ )
        {
            instance.set( Integer.toString(i), RANDOM.nextGaussian() );
        }
        return instance;
    }

    @Override
    protected InfiniteVector<String> createCopy(
        Vector vector)
    {
        DefaultInfiniteVector<String> instance =
            new DefaultInfiniteVector<String>();
        for( VectorEntry entry : vector )
        {
            instance.set( Integer.toString(entry.getIndex()), entry.getValue() );
        }
        return instance;
    }

    /**
     * Test of compact method, of class NumericMap.
     */
    public void testCompact()
    {
        System.out.println("compact");

        DefaultInfiniteVector<String> instance = this.createRandom();
        String i1 = "a";
        instance.set(i1, RANDOM.nextDouble());
        int s1 = instance.size();
        instance.set(i1,0.0);
        assertEquals( s1, instance.size() );
        instance.compact();
        assertTrue( instance.size() < s1 );
    }

    /**
     * Tests that a NaN isn't taken for a zero, and that the infinity norm
     * with one is NaN, but the minimum and maximum ignore it.
     */
    public void testNaN()
    {
        final DefaultInfiniteVector<String> instance =
            new DefaultInfiniteVector<>();
        instance.set("a", Double.NaN);
        assertFalse(instance.isZero());
        assertFalse(instance.isZero(2.0));
        assertEquals(Double.NaN, instance.normInfinity());
        assertEquals(Double.POSITIVE_INFINITY, instance.getMinValue());
        assertEquals(Double.NEGATIVE_INFINITY, instance.getMaxValue());

        instance.set("c", -3.0);
        assertEquals(Double.NaN, instance.normInfinity());
        assertEquals(-3.0, instance.getMinValue());
        assertEquals(-3.0, instance.getMaxValue());
    }

    /**
     * Test of isAllFinite and hasNaN methods, of class InfiniteVector.
     */
    public void testIsAllFiniteAndHasNaN()
    {
        final DefaultInfiniteVector<String> instance =
            new DefaultInfiniteVector<>();
        assertTrue(instance.isAllFinite());
        assertFalse(instance.hasNaN());

        instance.set("a", -3.0);
        assertTrue(instance.isAllFinite());
        assertFalse(instance.hasNaN());

        for (final double value : new double[]
            {Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
        {
            instance.set("b", value);
            assertFalse(instance.isAllFinite());
            assertFalse(instance.hasNaN());
        }

        instance.set("b", Double.NaN);
        assertFalse(instance.isAllFinite());
        assertTrue(instance.hasNaN());

        // A later finite entry doesn't hide it.
        instance.set("c", 5.0);
        assertFalse(instance.isAllFinite());
        assertTrue(instance.hasNaN());
    }

}
