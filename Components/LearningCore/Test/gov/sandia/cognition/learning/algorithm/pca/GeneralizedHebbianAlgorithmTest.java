/*
 * File:                GeneralizedHebbianAlgorithmTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright October 8, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.learning.algorithm.pca;

import gov.sandia.cognition.learning.test.PropertyChecker;
import java.util.Arrays;
import java.util.Collections;

/**
 *
 * @author Kevin R. Dixon
 */
//public class GeneralizedHebbianAlgorithmTest extends TestCase
public class GeneralizedHebbianAlgorithmTest
    extends PrincipalComponentsAnalysisTestHarness
{

    public GeneralizedHebbianAlgorithmTest(
        String testName )
    {
        super( testName );
    }

    public GeneralizedHebbianAlgorithm createPCAInstance()
    {
        return new GeneralizedHebbianAlgorithm( OUTPUT_DIM, 1e-1, 1000, 1e-5 );
    }

    /**
     * Test of stop method, of class gov.sandia.cognition.learning.hebbian.GeneralizedHebbianAlgorithm.
     */
    public void testStop()
    {
        System.out.println( "stop" );

        GeneralizedHebbianAlgorithm instance = this.createPCAInstance();

        instance.stop();

        assertFalse( instance.getKeepGoing() );

    }

    /**
     * Test of isResultValid method, of class gov.sandia.cognition.learning.hebbian.GeneralizedHebbianAlgorithm.
     */
    public void testIsResultValid()
    {
        System.out.println( "isResultValid" );

        GeneralizedHebbianAlgorithm instance = this.createPCAInstance();
        assertEquals( instance.isResultValid(), (instance.getResult() != null) );
    }

    /**
     * Test of getLearningRate method, of class gov.sandia.cognition.learning.hebbian.GeneralizedHebbianAlgorithm.
     */
    public void testGetLearningRate()
    {
        System.out.println( "getLearningRate" );

        double a = random.nextDouble();
        GeneralizedHebbianAlgorithm instance =
            new GeneralizedHebbianAlgorithm( 10, a, 100, 1e-10 );
        assertEquals( a, instance.getLearningRate() );

    }

    /**
     * Test of setLearningRate method, of class gov.sandia.cognition.learning.hebbian.GeneralizedHebbianAlgorithm.
     */
    public void testSetLearningRate()
    {
        System.out.println( "setLearningRate" );
        double a = random.nextDouble();
        GeneralizedHebbianAlgorithm instance =
            new GeneralizedHebbianAlgorithm( 10, a, 100, 1e-10 );
        PropertyChecker.checkGetSet(instance::getLearningRate,
            instance::setLearningRate,
            a,
            Arrays.asList(0.5 * a, 1.0),
            Arrays.asList(0.0, 1.0 + random.nextDouble()));
    }

    /**
     * Test of getNumComponents method, of class gov.sandia.cognition.learning.hebbian.GeneralizedHebbianAlgorithm.
     */
    public void testGetNumComponents()
    {
        System.out.println( "getNumComponents" );

        int M = random.nextInt( 100 ) + 1;
        GeneralizedHebbianAlgorithm instance =
            new GeneralizedHebbianAlgorithm( M, random.nextDouble(), 100, 1e-10 );
        assertEquals( M, instance.getNumComponents() );

    }

    /**
     * Test of setNumComponents method, of class gov.sandia.cognition.learning.hebbian.GeneralizedHebbianAlgorithm.
     */
    public void testSetNumComponents()
    {
        System.out.println( "setNumComponents" );
        int M = random.nextInt( 100 ) + 1;
        GeneralizedHebbianAlgorithm instance =
            new GeneralizedHebbianAlgorithm( M, random.nextDouble(), 100, 1e-10 );
        PropertyChecker.checkGetSet(instance::getNumComponents,
            instance::setNumComponents,
            M,
            Arrays.asList(instance.getNumComponents() + 1),
            Arrays.asList(0));
    }

    /**
     * Test of getMinChange method, of class gov.sandia.cognition.learning.hebbian.GeneralizedHebbianAlgorithm.
     */
    public void testGetMinChange()
    {
        System.out.println( "getMinChange" );

        double minChange = random.nextDouble();
        GeneralizedHebbianAlgorithm instance =
            new GeneralizedHebbianAlgorithm( OUTPUT_DIM, random.nextDouble(), 1, minChange );

        assertEquals( minChange, instance.getMinChange() );

    }

    /**
     * Test of setMinChange method, of class gov.sandia.cognition.learning.hebbian.GeneralizedHebbianAlgorithm.
     */
    public void testSetMinChange()
    {
        System.out.println( "setMinChange" );
        double minChange = random.nextDouble();
        GeneralizedHebbianAlgorithm instance =
            new GeneralizedHebbianAlgorithm( OUTPUT_DIM, random.nextDouble(), 1, minChange );
        PropertyChecker.checkGetSet(instance::getMinChange,
            instance::setMinChange,
            minChange,
            Arrays.asList(minChange * 2.0, 0.0),
            Arrays.asList(-1.0));
    }

    /** Without a dimensionality the learner cannot initialize. */
    public void testLearnEmpty()
    {
        assertNull(this.createPCAInstance().learn(Collections.emptyList()));
    }

}
