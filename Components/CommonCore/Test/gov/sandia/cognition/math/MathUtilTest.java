/*
 * File:                MathUtilTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright November 13, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.math;

import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.VectorUtil;
import java.util.Arrays;
import java.util.Random;
import junit.framework.TestCase;
import static org.junit.Assert.assertThrows;


/**
 * This class implements JUnit tests for the following classes:
 *
 *     MathUtil
 *
 * @author Justin Basilico
 * @since  2.0
 */
public class MathUtilTest
    extends TestCase
{

    /**
     * Random number generator
     */
    public Random RANDOM = new Random(1);

    /**
     * Tolerance
     */
    public double TOLERANCE = 1e-5;

    /**
     * Constructor
     * @param testName
     * Name
     */
    public MathUtilTest(
        String testName)
    {
        super(testName);
    }

    /**
     * Test of log2 method, of class gov.sandia.cognition.math.MathUtil.
     */
    public void testLog2()
    {
        assertEquals(0.0, MathUtil.log2(1.0));
        assertEquals(1.0, MathUtil.log2(2.0));
        assertEquals(2.0, MathUtil.log2(4.0));
    }

    /**
     * Test of log method, of class MathUtil.
     */
    public void testLog()
    {
        assertEquals(0.0, MathUtil.log(1.0, 4.0));
        assertEquals(1.0, MathUtil.log(2.0, 2.0));
        assertEquals(2.0, MathUtil.log(4.0, 2.0));
        assertEquals(0.5, MathUtil.log(2.0, 4.0));
    }

    /**
     * Test of log method for arrays, of class MathUtil.
     */
    public void testLogArray()
    {
        assertEquals(0, MathUtil.log(new double[0]).length);

        double[] values = {1.0, Math.E, 0.25, 0.0, -1.0,
            Double.POSITIVE_INFINITY, Double.NaN};
        double[] valuesCopy = values.clone();
        double[] expected = {0.0, 1.0, -2.0 * Math.log(2.0),
            Double.NEGATIVE_INFINITY, Double.NaN, Double.POSITIVE_INFINITY,
            Double.NaN};
        double[] result = MathUtil.log(values);
        assertEquals(expected.length, result.length);
        for (int i = 0; i < expected.length; i++)
        {
            assertEquals(expected[i], result[i], 1e-15);
        }
        assertTrue(Arrays.equals(valuesCopy, values));
    }

    /**
     * Test of logEquals method, of class MathUtil.
     */
    public void testLogEquals()
    {
        MathUtil.logEquals(new double[0]);

        double[] values = {1.0, 0.25, 0.0, -1.0};
        double[] expected = MathUtil.log(values);
        MathUtil.logEquals(values);
        assertTrue(Arrays.equals(expected, values));
        assertEquals(0.0, values[0]);
        assertEquals(Double.NEGATIVE_INFINITY, values[2]);
    }

    /**
     * Test of binomialCoefficient method, of class BinomialDistribution.
     */
    public void testBinomialCoefficient()
    {
        System.out.println( "binomialCoefficient" );

        assertEquals( 3, MathUtil.binomialCoefficient( 3, 2 ) );
        assertEquals( 6, MathUtil.binomialCoefficient( 4, 2 ) );
        assertEquals( 4, MathUtil.binomialCoefficient( 4, 3 ) );

        assertEquals( 1, MathUtil.binomialCoefficient( 1, 0 ) );

        assertThrows(Exception.class,
            () -> MathUtil.binomialCoefficient( 4, 5 ));

    }

    /**
     * Test of logFactorial method, of class BinomialDistribution.
     */
    public void testLogFactorial()
    {
        System.out.println( "logFactorial" );

        assertEquals( Math.log( 6 ), MathUtil.logFactorial( 3 ), TOLERANCE );
        assertEquals( Math.log( 720 ), MathUtil.logFactorial( 6 ), TOLERANCE );
        assertEquals( Math.log( 3628800 ), MathUtil.logFactorial( 10 ), TOLERANCE );
    }

    /**
     * Test of evaluate method, of class gov.sandia.cognition.learning.util.function.cost.StudentTTest.LogGammaFunction.
     */
    public void testLogGammaEvaluate()
    {
        System.out.println( "GammaDistribution.GammaFunction.LogGammaFunction.evaluate" );

        assertEquals( 2.252713, MathUtil.logGammaFunction( 0.1 ), TOLERANCE );
        assertEquals( 1.524064, MathUtil.logGammaFunction( 0.2 ), TOLERANCE );
        assertEquals( 1.095798, MathUtil.logGammaFunction( 0.3 ), TOLERANCE );
        assertEquals( 0.796678, MathUtil.logGammaFunction( 0.4 ), TOLERANCE );
        assertEquals( 0.572365, MathUtil.logGammaFunction( 0.5 ), TOLERANCE );
        assertEquals( 0.398234, MathUtil.logGammaFunction( 0.6 ), TOLERANCE );
        assertEquals( 0.260867, MathUtil.logGammaFunction( 0.7 ), TOLERANCE );
        assertEquals( 0.152060, MathUtil.logGammaFunction( 0.8 ), TOLERANCE );
        assertEquals( 0.066376, MathUtil.logGammaFunction( 0.9 ), TOLERANCE );
        assertEquals( 0.000000, MathUtil.logGammaFunction( 1.0 ), TOLERANCE );
        assertEquals( 12.801827, MathUtil.logGammaFunction( 10.0 ), TOLERANCE );

        assertThrows(Exception.class, () -> MathUtil.logGammaFunction( 0.0 ));

    }

    /**
     * Test of evaluate method, of class gov.sandia.cognition.learning.util.statistics.Statistics.GammaFunction.Incomplete.
     */
    public void testGammaFunctionIncompleteEvaluate()
    {
        System.out.println( "GammaDistribution.GammaFunction.Incomplete.evaluate" );

        // These were checked using octave's gammainc() function...
        // however, we use evaluate(a,x), octave uses gammainc(x,a)
        // so just remember to switch the arguments when checking
        assertEquals( 0.8275517596, MathUtil.lowerIncompleteGammaFunction( 0.1, 0.1 ), TOLERANCE );
        assertEquals( 0.9414024459, MathUtil.lowerIncompleteGammaFunction( 0.1, 0.5 ), TOLERANCE );
        assertEquals( 0.9943261760, MathUtil.lowerIncompleteGammaFunction( 0.1, 2.0 ), TOLERANCE );

        assertEquals( 0.0951625820, MathUtil.lowerIncompleteGammaFunction( 1.0, 0.1 ), TOLERANCE );
        assertEquals( 0.1987480431, MathUtil.lowerIncompleteGammaFunction( 1.5, 0.5 ), TOLERANCE );
        assertEquals( 0.5939941503, MathUtil.lowerIncompleteGammaFunction( 2.0, 2.0 ), TOLERANCE );

    }

    /**
     * Beta function evaluate
     */
    public void testBetaFunctionEvaluate()
    {
        System.out.println( "BetaFunction.evaluate" );

        // These values come from octave's beta() function
        assertEquals( Math.log(1.0), MathUtil.logBetaFunction( 1, 1 ), TOLERANCE );
        assertEquals( Math.log(0.5), MathUtil.logBetaFunction( 2, 1 ), TOLERANCE );
        assertEquals( Math.log(0.5), MathUtil.logBetaFunction( 1, 2 ), TOLERANCE );

        assertEquals( Math.log(0.0095238095), MathUtil.logBetaFunction( 3, 5 ), TOLERANCE );
        assertEquals( Math.log(0.0095238095), MathUtil.logBetaFunction( 5, 3 ), TOLERANCE );

    }

    /**
     * Test of function method, of class gov.sandia.cognition.learning.util.function.cost.StudentTTest.BetaFunction.Incomplete.
     */
    public void testBetaFunctionIncompleteFunction()
    {
        System.out.println( "BetaFunction.Incomplete.evaluate" );

        assertEquals( 0.0, MathUtil.regularizedIncompleteBetaFunction( RANDOM.nextDouble(), RANDOM.nextDouble(), 0.0 ) );
        assertEquals( 1.0, MathUtil.regularizedIncompleteBetaFunction( RANDOM.nextDouble(), RANDOM.nextDouble(), 1.0 ) );

        assertEquals( 0.133975, MathUtil.regularizedIncompleteBetaFunction( 1.0, 0.5, 0.25 ), TOLERANCE );
        assertEquals( 0.292893, MathUtil.regularizedIncompleteBetaFunction( 1.0, 0.5, 0.50 ), TOLERANCE );
        assertEquals( 0.500000, MathUtil.regularizedIncompleteBetaFunction( 1.0, 0.5, 0.75 ), TOLERANCE );

        assertEquals( 0.000977, MathUtil.regularizedIncompleteBetaFunction( 5.0, 1.0, 0.25 ), TOLERANCE );
        assertEquals( 0.590490, MathUtil.regularizedIncompleteBetaFunction( 5.0, 1.0, 0.90 ), TOLERANCE );

        assertEquals( 0.018535, MathUtil.regularizedIncompleteBetaFunction( 4.0, 8.0, 0.10 ), TOLERANCE );
        assertEquals( 0.886719, MathUtil.regularizedIncompleteBetaFunction( 4.0, 8.0, 0.50 ), TOLERANCE );
        assertEquals( 0.999999, MathUtil.regularizedIncompleteBetaFunction( 4.0, 8.0, 0.90 ), TOLERANCE );

        assertThrows(Exception.class,
            () -> MathUtil.regularizedIncompleteBetaFunction(
                RANDOM.nextDouble(), RANDOM.nextDouble(), -1.0 ));

        assertThrows(Exception.class,
            () -> MathUtil.regularizedIncompleteBetaFunction(
                RANDOM.nextDouble(), RANDOM.nextDouble(), 1.01 ));

    }

    /**
     * MathUtil.logMultinomialBetaFunction
     */
    public void testLogMultinomialBetaFunction()
    {
        System.out.println( "logMultinomialBetaFunction" );

        Vector a = VectorFactory.getDefault().copyValues(1.0, 2.0, 3.0 );
        assertEquals( -4.094344562222101, MathUtil.logMultinomialBetaFunction(a), TOLERANCE );
        a = VectorFactory.getDefault().copyValues(1.0, 2.0, 3.0, 4.0 );
        assertEquals( -10.316920830293707, MathUtil.logMultinomialBetaFunction(a), TOLERANCE );
        a = VectorFactory.getDefault().copyValues(4.0, 2.0, 3.0, 4.0 );
        assertEquals( -15.710548376647242, MathUtil.logMultinomialBetaFunction(a), TOLERANCE );

        a = VectorFactory.getDefault().copyValues(1.0, 0.0, 3.0 );
        try
        {
            MathUtil.logMultinomialBetaFunction(a);
            fail( "a must be positive!" );
        }
        catch (Exception e)
        {
            System.out.println( "Good: " + e );
        }

    }
    
    /**
     * Test of checkedAdd method, of class MathUtil
     */
    public void testCheckedAdd()
    {
        System.out.println("checkedAdd");
        
        final int a1 = Integer.MAX_VALUE;
        final int b1 = -3;
        int result1 = MathUtil.checkedAdd(a1, b1);
        assertEquals(result1, 2147483644);

        final int a2 = Integer.MIN_VALUE;
        final int b2 = 4;
        int result2 = MathUtil.checkedAdd(a2, b2);
        assertEquals(result2, -2147483644);         
         
        final int a3 = Integer.MAX_VALUE;
        final int b3 = 1;
        try
        {
            final int result3 = MathUtil.checkedAdd(a3, b3);
            fail("An ArithmeticException should have been thrown!");
        }
        catch (ArithmeticException e)
        {
            System.out.println("Good: " + e);
        }
        catch (Exception e)
        {
            fail("An ArithmeticException should have been thrown!");
        }
        
        final int a4 = Integer.MIN_VALUE;
        final int b4 = -1;
        try
        {
            final int result4 = MathUtil.checkedAdd(a4, b4);
            fail("An ArithmeticException should have been thrown!");
        }
        catch (ArithmeticException e)
        {
            System.out.println("Good: " + e);
        }
        catch (Exception e)
        {
            fail("An ArithmeticException should have been thrown!");
        }
    }
    
    public void testCheckedMultiply()
    {
        System.out.println("checkedMultiply");
        
        final int a1 = 3;
        final int b1 = 4;
        int result1 = MathUtil.checkedMultiply(a1, b1);
        assertEquals(result1, 12);
        
        final int a2 = -5;
        final int b2 = 6;
        int result2 = MathUtil.checkedMultiply(a2, b2);
        assertEquals(result2, -30);
        
        final int a3 = -7;
        final int b3 = -8;
        int result3 = MathUtil.checkedMultiply(a3, b3);
        assertEquals(result3, 56);
        
        final int a4 = Integer.MAX_VALUE;
        final int b4 = 2;
        try
        {
            final int result4 = MathUtil.checkedMultiply(a4, b4);
            fail("An ArithmeticException should have been thrown!");
        }
        catch (ArithmeticException e)
        {
            System.out.println("Good: " + e);
        }
        catch (Exception e)
        {
            fail("An ArithmeticException should have been thrown!");
        }   
        
        final int a5 = Integer.MIN_VALUE;
        final int b5 = 2;
        try
        {
            final int result5 = MathUtil.checkedMultiply(a5, b5);
            fail("An ArithmeticException should have been thrown!");
        }
        catch (ArithmeticException e)
        {
            System.out.println("Good: " + e);
        }
        catch (Exception e)
        {
            fail("An ArithmeticException should have been thrown!");
        } 
    }
    
    /**
     * Gets the good values that the object can take.
     *
     * @return
     *      The good values the object can take.
     */
    protected double[] getGoodValues()
    {
        return new double[] { 1.0, 0.0, 0.1, 3.14, Math.PI, Math.E, 10.0,
            Double.POSITIVE_INFINITY,
            Double.MIN_VALUE, this.randomDouble(),
            this.randomDouble(), this.randomDouble(), this.randomDouble(),
            this.RANDOM.nextGaussian(), this.RANDOM.nextGaussian(),
            this.RANDOM.nextGaussian(), this.RANDOM.nextGaussian(),
            -1.0, -0.1, -3.14, -10.0, -Math.PI, -Math.E,
            Double.MAX_VALUE, -Double.MAX_VALUE, Double.MIN_NORMAL,
            Double.NEGATIVE_INFINITY,
            -Double.MIN_VALUE, -RANDOM.nextDouble(), -this.randomDouble()};
    }
    
    /**
     * Creates a random double in the range of the test.
     *
     * @return
     *      A random double for the test.
     */
    protected double randomDouble()
    {
        return (this.RANDOM.nextDouble() - 0.5) * 100000.0;
    }
    
    public void testLog1Plus()
    {
        for (double value : getGoodValues())
        {
            assertEquals(Math.log1p(value), MathUtil.log1Plus(value), 0.0);
        }
    }
    
    public void testExpMinus1Plus()
    {
        for (double value : getGoodValues())
        {
            assertEquals(Math.expm1(value), MathUtil.expMinus1Plus(value), 0.0);
        }
    }
    
    public void testLog1MinusExp()
    {
        System.out.println("testLog1MinusExp");
        for (double x : getGoodValues())
        {
            double expected = Math.log(1 - Math.exp(x));
            double actual = MathUtil.log1MinusExp(x);
            System.out.println("x = " + x + " " + expected + " " + actual + " " + -MathUtil.expMinus1Plus(x));
            
            if (x < 0.0 && !Double.isInfinite(x) && Double.isInfinite(expected))
            {
                // For overflows for expected just make sure actual isn't overflowed.
                assertTrue(!Double.isInfinite(actual));
            }
            else
            {
                assertEquals(expected, actual, TOLERANCE);
            }
        }
    }
    
    public void testLog1PlusExp()
    {
        System.out.println("testLog1PlusExp");
        for (double x : getGoodValues())
        {
            double expected = Math.log(1 + Math.exp(x));
            double actual = MathUtil.log1PlusExp(x);
            System.out.println("x = " + x + " " + expected + " " + actual);
            
            if (x > 0.0 && !Double.isInfinite(x) && Double.isInfinite(expected))
            {
                // For overflows for expected just make sure actual isn't overflowed.
                assertTrue(!Double.isInfinite(actual));
            }
            else
            {
                assertEquals(expected, actual, TOLERANCE);
            }
        }
    }
        
    /**
     * Test of logSumExp method, of class MathUtil.
     */
    public void testLogSumExp()
    {
        final double nan = Double.NaN;
        final double negative = Double.NEGATIVE_INFINITY;
        final double positive = Double.POSITIVE_INFINITY;

        assertEquals(negative, MathUtil.logSumExp(new double[0]));
        assertEquals(12.34, MathUtil.logSumExp(new double[] {12.34}));

        // Matches the definition and does not modify the input.
        double[] values = {1.0, -2.0, 0.0, 3.0};
        double[] valuesCopy = values.clone();
        assertEquals(Math.log(
            Math.exp(1.0) + Math.exp(-2.0) + 1.0 + Math.exp(3.0)),
            MathUtil.logSumExp(values), 1e-10);
        assertTrue(Arrays.equals(valuesCopy, values));

        // Large values do not overflow or underflow.
        assertEquals(10000.0 + Math.log(3.0), MathUtil.logSumExp(
            new double[] {10000.0, 10000.0, 10000.0}), 1e-10);
        assertEquals(-10000.0 + Math.log(2.0), MathUtil.logSumExp(
            new double[] {-10000.0, -10000.0}), 1e-10);

        // Small terms are not lost when the largest value is zero.
        assertEquals(Math.exp(-40.0),
            MathUtil.logSumExp(new double[] {-40.0, 0.0}), 1e-30);

        // Infinities and NaN.
        assertEquals(2.0, MathUtil.logSumExp(new double[] {negative, 2.0}));
        assertEquals(negative,
            MathUtil.logSumExp(new double[] {negative, negative}));
        assertEquals(positive,
            MathUtil.logSumExp(new double[] {1.0, positive, positive}));
        assertEquals(nan, MathUtil.logSumExp(new double[] {nan, 1.0}));
        assertEquals(nan, MathUtil.logSumExp(new double[] {1.0, nan}));
        assertEquals(nan, MathUtil.logSumExp(new double[] {positive, nan}));

        // Matches adding two values in the log domain.
        for (int i = 0; i < 10; i++)
        {
            final double x = RANDOM.nextGaussian() * 10.0;
            final double y = RANDOM.nextGaussian() * 10.0;
            assertEquals(LogMath.add(x, y),
                MathUtil.logSumExp(new double[] {x, y}), 1e-10);
        }
    }

    /**
     * Test of softmax method, of class MathUtil.
     */
    public void testSoftmax()
    {
        double[] input = {1.0, -2.0, 0.0, 3.0};
        double[] inputCopy = input.clone();
        double[] result = MathUtil.softmax(input);
        assertNotSame(input, result);
        assertTrue(Arrays.equals(inputCopy, input));

        // Matches the definition, e^x_i / sum_j e^x_j.
        double sum = Math.exp(1.0) + Math.exp(-2.0) + 1.0 + Math.exp(3.0);
        assertEquals(input.length, result.length);
        for (int i = 0; i < input.length; i++)
        {
            assertEquals(Math.exp(input[i]) / sum, result[i], 1e-10);
        }

        assertEquals(0, MathUtil.softmax(new double[0]).length);
    }

    /**
     * Test of softmaxEquals method, of class MathUtil.
     */
    public void testSoftmaxEquals()
    {
        final double nan = Double.NaN;
        final double negative = Double.NEGATIVE_INFINITY;
        final double positive = Double.POSITIVE_INFINITY;

        // Each input is followed by its expected output.
        final double[][][] cases = {
            {{}, {}},
            {{12.34}, {1.0}},
            {{0.0, 0.0}, {0.5, 0.5}},
            // Large values do not overflow and small ones underflow to zero.
            {{10000.0, 0.0, 10000.0}, {0.5, 0.0, 0.5}},
            {{-10000.0, -10000.0}, {0.5, 0.5}},
            {{negative, 2.0}, {0.0, 1.0}},
            {{nan, 1.0}, {nan, nan}},
            {{1.0, nan}, {nan, nan}},
            {{positive, 1.0}, {nan, nan}},
            {{negative, negative}, {nan, nan}}
        };
        for (double[][] item : cases)
        {
            MathUtil.softmaxEquals(item[0]);
            assertTrue(Arrays.equals(item[1], item[0]));
        }

        // Matches the vector version.
        Vector vector = VectorFactory.getDenseDefault().createUniformRandom(
            10, -5.0, 5.0, RANDOM);
        double[] values = vector.toArray();
        MathUtil.softmaxEquals(values);
        assertTrue(VectorUtil.softmax(vector).equals(
            VectorFactory.getDenseDefault().copyArray(values), 1e-10));
    }

    /**
     * Test of equals method of class MathUtil.
     */
    public void testEquals()
    {
        assertTrue(MathUtil.equals(0.0, 0.0));
        assertFalse(MathUtil.equals(0.0, 1.0));
        assertFalse(MathUtil.equals(0.0, -1.1));
        assertTrue(MathUtil.equals(Double.NaN, Double.NaN));
        assertTrue(MathUtil.equals(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY));
        assertTrue(MathUtil.equals(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY));
        
        assertFalse(MathUtil.equals(0.0, Double.NaN));
        assertFalse(MathUtil.equals(0.0, Double.POSITIVE_INFINITY));
        assertFalse(MathUtil.equals(0.0, Double.NEGATIVE_INFINITY));
        assertFalse(MathUtil.equals(Double.NaN, 0.0));
        assertFalse(MathUtil.equals(Double.POSITIVE_INFINITY, 0.0));
        assertFalse(MathUtil.equals(Double.NEGATIVE_INFINITY, 0.0));
        
        double v = this.RANDOM.nextGaussian();
        assertTrue(MathUtil.equals(v, v));
        assertFalse(MathUtil.equals(v, Double.NaN));
        assertFalse(MathUtil.equals(v, Double.POSITIVE_INFINITY));
        assertFalse(MathUtil.equals(v, Double.NEGATIVE_INFINITY));
        assertFalse(MathUtil.equals(Double.NaN, v));
        assertFalse(MathUtil.equals(Double.POSITIVE_INFINITY, v));
        assertFalse(MathUtil.equals(Double.NEGATIVE_INFINITY, v));
        
        for (double x : this.getGoodValues())
        {
            assertTrue(MathUtil.equals(x, x));
        }
    }
    
    /**
     * Test of equals(double, double, double) method of class MathUtil.
     */
    public void testEqualsWithEffectiveZero()
    {
        assertTrue(MathUtil.equals(1.0, 1.1, 0.2));
        
        double eps = 1e-5;
        assertTrue(MathUtil.equals(0.0, 0.0, eps));
        assertFalse(MathUtil.equals(0.0, 1.0, eps));
        assertFalse(MathUtil.equals(0.0, -1.1, eps));
        assertTrue(MathUtil.equals(Double.NaN, Double.NaN, eps));
        assertTrue(MathUtil.equals(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, eps));
        assertTrue(MathUtil.equals(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, eps));
        
        assertFalse(MathUtil.equals(0.0, Double.NaN, eps));
        assertFalse(MathUtil.equals(0.0, Double.POSITIVE_INFINITY, eps));
        assertFalse(MathUtil.equals(0.0, Double.NEGATIVE_INFINITY, eps));
        assertFalse(MathUtil.equals(Double.NaN, 0.0, eps));
        assertFalse(MathUtil.equals(Double.POSITIVE_INFINITY, 0.0, eps));
        assertFalse(MathUtil.equals(Double.NEGATIVE_INFINITY, 0.0, eps));
        
        double v = this.RANDOM.nextGaussian();
        assertTrue(MathUtil.equals(v, v, eps));
        assertFalse(MathUtil.equals(v, Double.NaN, eps));
        assertFalse(MathUtil.equals(v, Double.POSITIVE_INFINITY, eps));
        assertFalse(MathUtil.equals(v, Double.NEGATIVE_INFINITY, eps));
        assertFalse(MathUtil.equals(Double.NaN, v, eps));
        assertFalse(MathUtil.equals(Double.POSITIVE_INFINITY, v, eps));
        assertFalse(MathUtil.equals(Double.NEGATIVE_INFINITY, v, eps));
        
        assertTrue(MathUtil.equals(v, v + eps / 2.0, eps));
        assertTrue(MathUtil.equals(v, v + eps / 2.0, eps));
        assertFalse(MathUtil.equals(v, v + eps * 2.0, eps));
        assertFalse(MathUtil.equals(v, v + eps * 2.0, eps));
        
        for (double x : this.getGoodValues())
        {
            assertTrue(MathUtil.equals(x, x, eps));
        }
    }

    /**
     * Test of sum method, of class MathUtil.
     */
    public void testSum()
    {
        assertEquals(0.0, MathUtil.sum(new double[0]));
        assertEquals(-2.5, MathUtil.sum(new double[] {-2.5}));

        final double[] values = {1.0, -2.0, 4.5};
        assertEquals(3.5, MathUtil.sum(values));
        assertTrue(Arrays.equals(new double[] {1.0, -2.0, 4.5}, values));

        assertEquals(Double.POSITIVE_INFINITY,
            MathUtil.sum(new double[] {1.0, Double.POSITIVE_INFINITY}));
        assertEquals(Double.NaN, MathUtil.sum(new double[] {1.0, Double.NaN}));
        assertEquals(Double.NaN, MathUtil.sum(new double[]
            {Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}));
    }

    /**
     * Test of divideOrZero method, of class MathUtil.
     */
    public void testDivideOrZero()
    {
        assertEquals(2.5, MathUtil.divideOrZero(5.0, 2.0));
        assertEquals(-2.5, MathUtil.divideOrZero(5.0, -2.0));
        assertEquals(0.0, MathUtil.divideOrZero(0.0, 2.0));

        assertEquals(0.0, MathUtil.divideOrZero(0.0, 0.0));
        assertEquals(0.0, MathUtil.divideOrZero(5.0, 0.0));
        assertEquals(0.0, MathUtil.divideOrZero(-5.0, -0.0));
        assertEquals(0.0, MathUtil.divideOrZero(Double.NaN, 0.0));

        // Only a denominator of zero is special.
        assertEquals(5.0 / Double.MIN_NORMAL,
            MathUtil.divideOrZero(5.0, Double.MIN_NORMAL));
        assertEquals(Double.NaN, MathUtil.divideOrZero(Double.NaN, 2.0));
        assertEquals(Double.NaN, MathUtil.divideOrZero(5.0, Double.NaN));
    }

    /**
     * Tests that the incomplete gamma and beta functions give NaN for NaN.
     */
    public void testIncompleteFunctionsNaN()
    {
        final double nan = Double.NaN;
        assertEquals(nan, MathUtil.lowerIncompleteGammaFunction(nan, 2.0));
        assertEquals(nan, MathUtil.lowerIncompleteGammaFunction(2.0, nan));
        assertEquals(nan,
            MathUtil.regularizedIncompleteBetaFunction(nan, 3.0, 0.5));
        assertEquals(nan,
            MathUtil.regularizedIncompleteBetaFunction(2.0, nan, 0.5));
        assertEquals(nan,
            MathUtil.regularizedIncompleteBetaFunction(2.0, 3.0, nan));
    }

    /**
     * Tests the incomplete gamma and beta functions with large parameters,
     * which take more steps. The expected values were computed separately with
     * 50 digits.
     */
    public void testIncompleteFunctionsLargeParameters()
    {
        final double epsilon = 1.0e-4;
        assertEquals(0.461482425709,
            MathUtil.lowerIncompleteGammaFunction(1.0e4, 9990.0), epsilon);
        assertEquals(0.541137462893,
            MathUtil.lowerIncompleteGammaFunction(1.0e4, 10010.0), epsilon);
        assertEquals(0.443951018719,
            MathUtil.lowerIncompleteGammaFunction(5.0e5, 499900.0), epsilon);
        assertEquals(0.556413917478,
            MathUtil.lowerIncompleteGammaFunction(5.0e5, 500100.0), epsilon);
        assertEquals(0.611350047857, MathUtil.regularizedIncompleteBetaFunction(
            1.0e4, 1.0e4, 0.501), epsilon);
        assertEquals(0.158655253931, MathUtil.regularizedIncompleteBetaFunction(
            5.0e5, 5.0e5, 0.4995), epsilon);
    }

    /**
     * Tests that the parts of the incomplete gamma function stop with an
     * exception when they take too many steps.
     */
    public void testIncompleteGammaNotConverged()
    {
        assertThrows(OperationNotConvergedException.class,
            () -> MathUtil.incompleteGammaContinuedFraction(2.5, -3.0));

        // This is far larger than the values that lowerIncompleteGammaFunction
        // uses the series for.
        assertThrows(OperationNotConvergedException.class,
            () -> MathUtil.incompleteGammaSeriesExpansion(1.0e13, 1.0e13));
    }

}
