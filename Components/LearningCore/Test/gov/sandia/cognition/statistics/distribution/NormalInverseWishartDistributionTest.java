/*
 * File:                NormalInverseWishartDistributionTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Mar 25, 2010, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.statistics.MultivariateClosedFormComputableDistributionTestHarness;
import gov.sandia.cognition.testutil.AssertUtil;
import gov.sandia.cognition.testutil.PropertyChecker;
import java.util.Arrays;

/**
 * Unit tests for NormalInverseWishartDistributionTest.
 *
 * @author krdixon
 */
public class NormalInverseWishartDistributionTest
    extends MultivariateClosedFormComputableDistributionTestHarness<Matrix>
{

    /**
     * Tests for class NormalInverseWishartDistributionTest.
     * @param testName Name of the test.
     */
    public NormalInverseWishartDistributionTest(
        String testName)
    {
        super(testName);
    }


    /**
     * Tests the constructors of class NormalInverseWishartDistributionTest.
     */
    public void testConstructors()
    {
        System.out.println( "Constructors" );

        NormalInverseWishartDistribution instance =
            new NormalInverseWishartDistribution();
        assertEquals( NormalInverseWishartDistribution.DEFAULT_DIMENSIONALITY, instance.getInputDimensionality() );
        assertEquals( NormalInverseWishartDistribution.DEFAULT_COVARIANCE_DIVISOR, instance.getCovarianceDivisor() );

        int dim = RANDOM.nextInt(10) + 2;
        double divisor = RANDOM.nextDouble();
        instance = new NormalInverseWishartDistribution( dim, divisor );
        assertEquals( dim, instance.getInputDimensionality() );
        assertEquals( divisor, instance.getCovarianceDivisor() );

        MultivariateGaussian g = instance.getGaussian();
        InverseWishartDistribution iw = instance.getInverseWishart();
        divisor = instance.getCovarianceDivisor();
        instance = new NormalInverseWishartDistribution( g, iw, divisor );
        assertSame( g, instance.getGaussian() );
        assertSame( iw, instance.getInverseWishart() );
        assertEquals( divisor, instance.getCovarianceDivisor() );

        NormalInverseWishartDistribution i2 =
            new NormalInverseWishartDistribution( instance );
        assertEquals( instance.convertToVector(), i2.convertToVector() );

    }
    
    @Override
    public void testProbabilityFunctionConstructors()
    {
        System.out.println( "PDF Constructor" );
        
        NormalInverseWishartDistribution.PDF instance =
            new NormalInverseWishartDistribution.PDF();
        assertEquals( NormalInverseWishartDistribution.DEFAULT_DIMENSIONALITY, instance.getInputDimensionality() );
        assertEquals( NormalInverseWishartDistribution.DEFAULT_COVARIANCE_DIVISOR, instance.getCovarianceDivisor() );

        int dim = RANDOM.nextInt(10) + 2;
        double divisor = RANDOM.nextDouble();
        instance = new NormalInverseWishartDistribution.PDF( dim, divisor );
        assertEquals( dim, instance.getInputDimensionality() );
        assertEquals( divisor, instance.getCovarianceDivisor() );

        MultivariateGaussian g = instance.getGaussian();
        InverseWishartDistribution iw = instance.getInverseWishart();
        divisor = instance.getCovarianceDivisor();
        instance = new NormalInverseWishartDistribution.PDF( g, iw, divisor );
        assertSame( g, instance.getGaussian() );
        assertSame( iw, instance.getInverseWishart() );
        assertEquals( divisor, instance.getCovarianceDivisor() );

        NormalInverseWishartDistribution.PDF i2 =
            new NormalInverseWishartDistribution.PDF( instance );
        assertEquals( instance.convertToVector(), i2.convertToVector() );
        
    }


    /**
     * Test of getGaussian method, of class NormalInverseWishartDistribution.
     */
    public void testGetGaussian()
    {
        System.out.println("getGaussian");
        NormalInverseWishartDistribution instance = this.createInstance();
        MultivariateGaussian g = instance.getGaussian();
        assertNotNull( g );
    }

    /**
     * Test of setGaussian method, of class NormalInverseWishartDistribution.
     */
    public void testSetGaussian()
    {
        System.out.println("setGaussian");
        NormalInverseWishartDistribution instance = this.createInstance();
        MultivariateGaussian g = instance.getGaussian();
        assertNotNull( g );
        instance.setGaussian(null);
        assertNull( instance.getGaussian() );
        instance.setGaussian(g);
        assertSame( g, instance.getGaussian() );
    }

    /**
     * Test of getInverseWishart method, of class NormalInverseWishartDistribution.
     */
    public void testGetInverseWishart()
    {
        System.out.println("getInverseWishart");
        NormalInverseWishartDistribution instance = this.createInstance();
        InverseWishartDistribution iw = instance.getInverseWishart();
        assertNotNull( iw );
    }

    /**
     * Test of setInverseWishart method, of class NormalInverseWishartDistribution.
     */
    public void testSetInverseWishart()
    {
        System.out.println("setInverseWishart");
        NormalInverseWishartDistribution instance = this.createInstance();
        InverseWishartDistribution iw = instance.getInverseWishart();
        assertNotNull( iw );
        instance.setInverseWishart(null);
        assertNull( instance.getInverseWishart() );
        instance.setInverseWishart(iw);
        assertSame( iw, instance.getInverseWishart() );
    }

    /**
     * Test of getCovarianceDivisor method, of class NormalInverseWishartDistribution.
     */
    public void testGetCovarianceDivisor()
    {
        System.out.println("getCovarianceDivisor");
        NormalInverseWishartDistribution instance = this.createInstance();
        assertTrue( instance.getCovarianceDivisor() > 0.0 );
    }

    /**
     * Test of setCovarianceDivisor method, of class NormalInverseWishartDistribution.
     */
    public void testSetCovarianceDivisor()
    {
        System.out.println("setCovarianceDivisor");
        NormalInverseWishartDistribution instance = this.createInstance();
        PropertyChecker.checkGetSet(instance::getCovarianceDivisor,
            instance::setCovarianceDivisor,
            instance.getCovarianceDivisor(),
            Arrays.asList(RANDOM.nextDouble()),
            Arrays.asList(0.0));
    }

    /**
     * Test of getInputDimensionality method, of class NormalInverseWishartDistribution.
     */
    public void testGetInputDimensionality()
    {
        System.out.println("getInputDimensionality");
        NormalInverseWishartDistribution instance = this.createInstance();
        assertEquals( instance.getGaussian().getInputDimensionality(), instance.getInputDimensionality() );
    }

    @Override
    public NormalInverseWishartDistribution createInstance()
    {
        return new NormalInverseWishartDistribution();
    }

    @Override
    public void testProbabilityFunctionKnownValues()
    {
        System.out.println( "PDF Known Values" );

        NormalInverseWishartDistribution.PDF pdf = this.createInstance().getProbabilityFunction();
        Matrix xmean = pdf.getMean();
        double pmean = pdf.evaluate(xmean);
        assertEquals( Math.exp( -1.0 ) / (16.0 * Math.PI * Math.PI), pmean,
            TOLERANCE );
    }

    /**
     * Tests that with one dimension the density is the one of the normal
     * inverse gamma distribution, whose shape is half of the degrees of freedom
     * and whose scale is half of the inverse scale.
     */
    public void testProbabilityFunctionOneDimension()
    {
        MatrixFactory<?> factory = MatrixFactory.getDefault();
        NormalInverseWishartDistribution.PDF instance =
            new NormalInverseWishartDistribution.PDF(
                new MultivariateGaussian(
                    VectorFactory.getDefault().copyValues( 1.0 ),
                    factory.createIdentity( 1, 1 ) ),
                new InverseWishartDistribution(
                    factory.createMatrix( 1, 1, 4.0 ), 6 ), 2.0 );
        NormalInverseGammaDistribution.PDF expected =
            new NormalInverseGammaDistribution.PDF( 1.0, 2.0, 3.0, 2.0 );
        for( double mean : new double[] { -1.0, 1.0, 2.5 } )
        {
            for( double variance : new double[] { 0.5, 1.0, 3.0 } )
            {
                Matrix input = factory.copyArray(
                    new double[][] { { mean, variance } } );
                assertEquals(
                    expected.logEvaluate( VectorFactory.getDefault()
                        .copyValues( mean, variance ) ),
                    instance.logEvaluate( input ), TOLERANCE );
            }
        }
    }

    /**
     * Tests that the covariance divisor scales the covariance of the mean and
     * that sampling doesn't change the density.
     */
    public void testProbabilityFunctionCovarianceDivisor()
    {
        NormalInverseWishartDistribution.PDF instance =
            new NormalInverseWishartDistribution.PDF( 2, 2.0 );
        Matrix input = MatrixFactory.getDefault().copyArray(
            new double[][] { { 0.0, 1.0, 0.0 }, { 0.0, 0.0, 1.0 } } );
        double expected = Math.exp( -1.0 ) / (8.0 * Math.PI * Math.PI);
        assertEquals( expected, instance.evaluate( input ), TOLERANCE );

        instance.sample( RANDOM );
        assertEquals( expected, instance.evaluate( input ), TOLERANCE );
    }

    @Override
    public void testKnownConvertToVector()
    {
        System.out.println( "Known convertToVector" );

        NormalInverseWishartDistribution instance = this.createInstance();
        final int d = instance.getInputDimensionality();
        Vector p = instance.convertToVector();
        assertEquals( 1+d + 1+d*d, p.getDimensionality() );
        assertEquals( instance.getCovarianceDivisor(), p.getElement(0) );
        assertEquals( instance.getGaussian().getMean(), p.subVector(1,d) );
        assertEquals( instance.getInverseWishart().getDegreesOfFreedom(), (int) p.getElement(d+1) );
    }

    @Override
    public void testKnownValues()
    {
        System.out.println( "Known values" );

        // The mean is the Gaussian's mean next to the inverse-Wishart's mean,
        // which is its inverse scale divided by (dof - d - 1).
        Vector mean = VectorFactory.getDefault().copyValues( 1.0, 2.0 );
        MultivariateGaussian gaussian = new MultivariateGaussian(
            mean, MatrixFactory.getDefault().createIdentity( 2, 2 ) );
        InverseWishartDistribution inverseWishart =
            new InverseWishartDistribution(
                MatrixFactory.getDefault().createIdentity( 2, 2 ).scale( 4.0 ),
                5 );
        NormalInverseWishartDistribution instance =
            new NormalInverseWishartDistribution(
                gaussian, inverseWishart, 3.0 );

        Matrix result = instance.getMean();
        assertEquals( 2, result.getNumRows() );
        assertEquals( 3, result.getNumColumns() );
        assertEquals( mean, result.getColumn( 0 ) );
        AssertUtil.assertEquals(
            MatrixFactory.getDefault().createIdentity( 2, 2 ).scale( 2.0 ),
            result.getSubMatrix( 0, 1, 1, 2 ), TOLERANCE );
    }

    @Override
    public void testGetMean()
    {
        double temp = TOLERANCE;
        TOLERANCE = 1.0;
        super.testGetMean();
        TOLERANCE = temp;
    }

}
