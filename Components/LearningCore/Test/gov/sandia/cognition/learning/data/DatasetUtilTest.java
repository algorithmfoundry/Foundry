/*
 * File:                DatasetUtilTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright September 19, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.learning.data;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.math.matrix.DimensionalityMismatchException;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.Vector;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import gov.sandia.cognition.util.DefaultPair;
import java.util.Collection;
import java.util.LinkedList;
import java.util.Random;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import gov.sandia.cognition.math.matrix.mtj.Vector3;
import gov.sandia.cognition.statistics.DataDistribution;
import gov.sandia.cognition.statistics.Distribution;
import gov.sandia.cognition.statistics.distribution.IndependentVectorDistribution;
import gov.sandia.cognition.statistics.distribution.UniformDistribution;
import java.util.List;
import java.util.Map;
import java.util.Set;
import junit.framework.TestCase;
import static org.junit.Assert.assertThrows;

/**
 *
 * @author Kevin R. Dixon
 */
public class DatasetUtilTest
    extends TestCase
{

    /** The random number generator for the tests. */
    protected Random random = new Random(1);

    /**
     * 
     * @param testName
     */
    public DatasetUtilTest(
        String testName )
    {
        super( testName );
    }

    /**
     * Test of appendBias method, of class gov.sandia.cognition.learning.util.data.DatasetUtil.
     */
    public void testAppendBias()
    {
        System.out.println( "appendBias" );

        int M = (int) (random.nextDouble() * 5) + 2;
        int num = (int) (random.nextDouble() * 10000) + 1000;

        final Distribution<Vector> distribution =
            new IndependentVectorDistribution(
                M, new UniformDistribution(-1.0, 1.0));
        ArrayList<Vector> dataset = distribution.sample(random, num);

        ArrayList<Vector> result = DatasetUtil.appendBias( dataset );
        assertEquals( dataset.size(), result.size() );
        for (int n = 0; n < num; n++)
        {
            assertEquals( M + 1, result.get( n ).getDimensionality() );
            assertEquals( dataset.get( n ), result.get( n ).subVector( 0, M - 1 ) );
            assertEquals( 1.0, result.get( n ).getElement( M ) );
        }

    }

    /**
     * Test of decoupleVectorPairDataset method, of class gov.sandia.cognition.learning.util.data.DatasetUtil.
     */
    public void testDecoupleVectorPairDataset()
    {
        System.out.println( "decoupleVectorPairDataset" );

        int M = (int) (random.nextDouble() * 5) + 2;
        int num = (int) (random.nextDouble() * 10000) + 1000;

        ArrayList<WeightedInputOutputPair<Vector, Vector>> dataset =
            new ArrayList<WeightedInputOutputPair<Vector, Vector>>( num );
        for (int n = 0; n < num; n++)
        {
            Vector input = VectorFactory.getDefault().createUniformRandom( M, -1, 1, random );
            Vector output = VectorFactory.getDefault().createUniformRandom( M, -1, 1, random );
            dataset.add( new DefaultWeightedInputOutputPair<Vector, Vector>(
                input, output, random.nextDouble() ) );
        }

        ArrayList<ArrayList<InputOutputPair<Double, Double>>> result =
            DatasetUtil.decoupleVectorPairDataset( dataset );
        assertEquals( M, result.size() );
        for (int i = 0; i < M; i++)
        {
            assertEquals( dataset.size(), result.get( i ).size() );
            for (int n = 0; n < num; n++)
            {
                assertEquals( dataset.get( n ).getInput().getElement( i ), result.get( i ).get( n ).getInput() );
                assertEquals( dataset.get( n ).getOutput().getElement( i ), result.get( i ).get( n ).getOutput() );
            }
        }

        // All of the inputs and outputs must be the same size.
        final Vector v2 = new Vector2();
        final Vector v3 = new Vector3();
        assertThrows(DimensionalityMismatchException.class, () ->
            DatasetUtil.decoupleVectorPairDataset(Arrays.asList(
                DefaultInputOutputPair.create(v2, v2),
                DefaultInputOutputPair.create(v3, v2))));
        assertThrows(DimensionalityMismatchException.class, () ->
            DatasetUtil.decoupleVectorPairDataset(Arrays.asList(
                DefaultInputOutputPair.create(v2, v3))));
    }

    /**
     * Test of decoupleVectorDataset method, of class gov.sandia.cognition.learning.util.data.DatasetUtil.
     */
    public void testDecoupleVectorDataset()
    {
        System.out.println( "decoupleVectorDataset" );

        int M = (int) (random.nextDouble() * 5) + 2;
        int num = (int) (random.nextDouble() * 10000) + 1000;

        final Distribution<Vector> distribution =
            new IndependentVectorDistribution(
                M, new UniformDistribution(-1.0, 1.0));
        ArrayList<Vector> dataset = distribution.sample(random, num);

        ArrayList<ArrayList<Double>> result =
            DatasetUtil.decoupleVectorDataset( dataset );
        assertEquals( M, result.size() );
        for (int i = 0; i < M; i++)
        {
            assertEquals( dataset.size(), result.get( i ).size() );
            for (int n = 0; n < num; n++)
            {
                assertEquals( dataset.get( n ).getElement( i ), result.get( i ).get( n ) );
            }
        }

        assertThrows(DimensionalityMismatchException.class, () ->
            DatasetUtil.decoupleVectorDataset(
                Arrays.<Vector>asList(new Vector2(), new Vector3())));
    }

    /**
     * Test of splitDatasets method, of class gov.sandia.cognition.learning.util.data.DatasetUtil.
     */
    public void testSplitDatasets()
    {
        System.out.println( "splitDatasets" );

        Collection<InputOutputPair<Double, Boolean>> data =
            new LinkedList<InputOutputPair<Double, Boolean>>();
        LinkedList<Double> nt = new LinkedList<Double>();
        LinkedList<Double> nf = new LinkedList<Double>();
        int num = random.nextInt( 1000 ) + 100;

        for (int i = 0; i < num; i++)
        {
            boolean c = random.nextBoolean();
            double v = random.nextDouble();
            if (c == true)
            {
                nt.add( v );
            }
            else
            {
                nf.add( v );
            }
            data.add( new DefaultInputOutputPair<Double, Boolean>( v, c ) );
        }

        DefaultPair<LinkedList<Double>, LinkedList<Double>> result = DatasetUtil.splitDatasets( data );
        assertEquals( nt.size(), result.getFirst().size() );
        assertEquals( nf.size(), result.getSecond().size() );
        for (int i = 0; i < nt.size(); i++)
        {
            assertEquals( nt.get( i ), result.getFirst().get( i ) );
        }
        for (int i = 0; i < nf.size(); i++)
        {
            assertEquals( nf.get( i ), result.getSecond().get( i ) );
        }
    }

    /**
     * Test of splitOnOutput method, of class DatasetUtil.
     */
    public void testSplitOnOutput()
    {
        Collection<InputOutputPair<Double, Boolean>> data =
            new LinkedList<InputOutputPair<Double, Boolean>>();
        LinkedList<Double> nt = new LinkedList<Double>();
        LinkedList<Double> nf = new LinkedList<Double>();
        int num = random.nextInt( 1000 ) + 100;

        for (int i = 0; i < num; i++)
        {
            boolean c = random.nextBoolean();
            double v = random.nextDouble();
            if (c == true)
            {
                nt.add( v );
            }
            else
            {
                nf.add( v );
            }
            data.add( new DefaultInputOutputPair<Double, Boolean>( v, c ) );
        }

        Map<Boolean, List<Double>> map = DatasetUtil.splitOnOutput(data);
        assertEquals(nt.size(), map.get(true).size());
        assertEquals(nf.size(), map.get(false).size());
        for (int i = 0; i < nt.size(); i++)
        {
            assertEquals( nt.get( i ), map.get(true).get( i ) );
        }
        for (int i = 0; i < nf.size(); i++)
        {
            assertEquals( nf.get( i ), map.get(false).get( i ) );
        }
    }

    /**
     * Test of computeOuterProductDataMatrix method, of class gov.sandia.cognition.learning.util.data.DatasetUtil.
     */
    public void testComputeOuterProductDataMatrix()
    {
        System.out.println( "computeOuterProductDataMatrix" );

        int num = 10;
        int M = 3;
        double r = 1;
        Matrix X = MatrixFactory.getDefault().createMatrix( M, num );
        ArrayList<Vector> data = new ArrayList<Vector>( num );
        for (int i = 0; i < num; i++)
        {
            Vector x = VectorFactory.getDefault().createUniformRandom( M, -r, r, random );
            data.add( x );
            X.setColumn( i, x );
        }

        Matrix XXt = X.times( X.transpose() );

        Matrix XXthat = DatasetUtil.computeOuterProductDataMatrix( data );
        if (XXt.equals( XXthat, 1e-5 ) == false)
        {
            assertEquals( XXt, XXthat );
        }
    }

    /**
     * Test of computeOutputMean method, of class DatasetUtil.
     */
    public void testComputeOutputMean()
    {
        Collection<InputOutputPair<Object, Double>> data = null;
        assertEquals( 0.0, DatasetUtil.computeOutputMean( data ) );

        data = new LinkedList<InputOutputPair<Object, Double>>();
        assertEquals( 0.0, DatasetUtil.computeOutputMean( data ) );

        data.add( new DefaultInputOutputPair<Object, Double>( null, 4.0 ) );
        assertEquals( 4.0, DatasetUtil.computeOutputMean( data ) );

        data.add( new DefaultInputOutputPair<Object, Double>( null, 4.0 ) );
        assertEquals( 4.0, DatasetUtil.computeOutputMean( data ) );

        data.add( new DefaultInputOutputPair<Object, Double>( null, 2.0 ) );
        data.add( new DefaultInputOutputPair<Object, Double>( null, 2.0 ) );
        assertEquals( 3.0, DatasetUtil.computeOutputMean( data ) );

        data.add( new DefaultInputOutputPair<Object, Double>( null, 0.0 ) );
        assertEquals( 2.4, DatasetUtil.computeOutputMean( data ), 0.001 );


        data.add( new DefaultInputOutputPair<Object, Double>( null, -10.0 ) );
        assertEquals( 0.333, DatasetUtil.computeOutputMean( data ), 0.001 );
    }

    /**
     * Test of computeVariance method, of class DatasetUtil.
     */
    public void testComputeOutputVariance()
    {
        Collection<InputOutputPair<Object, Double>> data = null;
        assertEquals( 0.0, DatasetUtil.computeOutputVariance( data ) );

        data = new LinkedList<InputOutputPair<Object, Double>>();
        assertEquals( 0.0, DatasetUtil.computeOutputVariance( data ) );

        data.add( new DefaultInputOutputPair<Object, Double>( null, 4.0 ) );
        assertEquals( 0.0, DatasetUtil.computeOutputVariance( data ) );

        data.add( new DefaultInputOutputPair<Object, Double>( null, 4.0 ) );
        assertEquals( 0.0, DatasetUtil.computeOutputVariance( data ) );

        data.add( new DefaultInputOutputPair<Object, Double>( null, 2.0 ) );
        data.add( new DefaultInputOutputPair<Object, Double>( null, 2.0 ) );
        assertEquals( 1.0, DatasetUtil.computeOutputVariance( data ) );

        data.add( new DefaultInputOutputPair<Object, Double>( null, 0.0 ) );
        assertEquals( 2.24, DatasetUtil.computeOutputVariance( data ), 0.001 );


        data.add( new DefaultInputOutputPair<Object, Double>( null, -10.0 ) );
        assertEquals( 23.222, DatasetUtil.computeOutputVariance( data ), 0.001 );
    }

    /**
     * Test of findUniqueOutputs method, of class DatasetUtil.
     */
    public void testFindUniqueOutputs()
    {
        Collection<InputOutputPair<Object, String>> data = null;
        Set<String> result = DatasetUtil.findUniqueOutputs(data);
        assertTrue(result.isEmpty());

        data = new LinkedList<InputOutputPair<Object, String>>();
        result = DatasetUtil.findUniqueOutputs(data);
        assertTrue(result.isEmpty());

        data.add(new DefaultInputOutputPair<Object, String>(null, "one"));
        result = DatasetUtil.findUniqueOutputs(data);
        assertEquals(1, result.size());
        assertTrue(result.contains("one"));

        data.add(new DefaultInputOutputPair<Object, String>(null, "one"));
        result = DatasetUtil.findUniqueOutputs(data);
        assertEquals(1, result.size());
        assertTrue(result.contains("one"));

        data.add(new DefaultInputOutputPair<Object, String>(null, "two"));
        result = DatasetUtil.findUniqueOutputs(data);
        assertEquals(2, result.size());
        assertEquals("one", result.toArray()[0]);
        assertEquals("two", result.toArray()[1]);
        

        data.add(new DefaultInputOutputPair<Object, String>(null, "another"));
        data.add(new DefaultInputOutputPair<Object, String>(null, "another"));
        data.add(new DefaultInputOutputPair<Object, String>(null, "another"));
        result = DatasetUtil.findUniqueOutputs(data);
        assertEquals(3, result.size());
        assertEquals("one", result.toArray()[0]);
        assertEquals("two", result.toArray()[1]);
        assertEquals("another", result.toArray()[2]);
        
        data.add(new DefaultInputOutputPair<Object, String>(null, "two"));
        data.add(new DefaultInputOutputPair<Object, String>(null, "another"));
        data.add(new DefaultInputOutputPair<Object, String>(null, "one"));
        result = DatasetUtil.findUniqueOutputs(data);
        assertEquals(3, result.size());
        assertEquals("one", result.toArray()[0]);
        assertEquals("two", result.toArray()[1]);
        assertEquals("another", result.toArray()[2]);
    }


    /**
     * Test of countOutputValues method, of class DatasetUtil.
     */
    public void testCountOutputValues()
    {
        Collection<InputOutputPair<Object, String>> data = null;
        DataDistribution<String> result = DatasetUtil.countOutputValues(data);
        assertTrue(result.isEmpty());

        data = new LinkedList<InputOutputPair<Object, String>>();
        result = DatasetUtil.countOutputValues(data);
        assertTrue(result.isEmpty());

        data.add(new DefaultInputOutputPair<Object, String>(null, "one"));
        result = DatasetUtil.countOutputValues(data);
        assertEquals(1, result.getDomainSize());
        assertEquals(1.0, result.getTotal());
        assertEquals(1.0, result.get("one"));

        data.add(new DefaultInputOutputPair<Object, String>(null, "one"));
        result = DatasetUtil.countOutputValues(data);
        assertEquals(1, result.getDomainSize());
        assertEquals(2.0, result.getTotal());
        assertEquals(2.0, result.get("one"));

        data.add(new DefaultInputOutputPair<Object, String>(null, "two"));
        result = DatasetUtil.countOutputValues(data);
        assertEquals(2, result.getDomainSize());
        assertEquals(3.0, result.getTotal());
        assertEquals(2.0, result.get("one"));
        assertEquals(1.0, result.get("two"));


        data.add(new DefaultInputOutputPair<Object, String>(null, "another"));
        data.add(new DefaultInputOutputPair<Object, String>(null, "another"));
        data.add(new DefaultInputOutputPair<Object, String>(null, "another"));
        result = DatasetUtil.countOutputValues(data);
        assertEquals(3, result.getDomainSize());
        assertEquals(6.0, result.getTotal());
        assertEquals(2.0, result.get("one"));
        assertEquals(1.0, result.get("two"));
        assertEquals(3.0, result.get("another"));

        data.add(new DefaultInputOutputPair<Object, String>(null, "two"));
        data.add(new DefaultInputOutputPair<Object, String>(null, "another"));
        data.add(new DefaultInputOutputPair<Object, String>(null, "one"));
        result = DatasetUtil.countOutputValues(data);
        assertEquals(3, result.getDomainSize());
        assertEquals(9.0, result.getTotal());
        assertEquals(3.0, result.get("one"));
        assertEquals(2.0, result.get("two"));
        assertEquals(4.0, result.get("another"));
    }

    /**
     * Test of inputsList method, of class DatasetUtil.
     */
    public void testInputsList()
    {
        String a = "something";
        String b = "b";
        String c = "";

        ArrayList<InputOutputPair<String, String>> data = new ArrayList<InputOutputPair<String, String>>();
        data.add(new DefaultInputOutputPair<String, String>(a, "output"));
        data.add(new DefaultInputOutputPair<String, String>(b, "output"));
        data.add(new DefaultInputOutputPair<String, String>(c, "output"));

        List<String> inputs = DatasetUtil.inputsList(data);
        assertEquals(3, inputs.size());
        assertSame(a, inputs.get(0));
        assertSame(b, inputs.get(1));
        assertSame(c, inputs.get(2));
    }

    /**
     * Test of outputsList method, of class DatasetUtil.
     */
    public void testOutputsList()
    {
        String a = "something";
        String b = "b";
        String c = "";

        ArrayList<InputOutputPair<String, String>> data = new ArrayList<InputOutputPair<String, String>>();
        data.add(new DefaultInputOutputPair<String, String>("input", a));
        data.add(new DefaultInputOutputPair<String, String>("input", b));
        data.add(new DefaultInputOutputPair<String, String>("input", c));

        List<String> outputs = DatasetUtil.outputsList(data);
        assertEquals(3, outputs.size());
        assertSame(a, outputs.get(0));
        assertSame(b, outputs.get(1));
        assertSame(c, outputs.get(2));
    }

    /**
     * Test of getInputDimensionality method of class DatasetUtil.
     */
    public void testGetInputDimensionality()
    {
        ArrayList<InputOutputPair<Vector, Object>> data =
            new ArrayList<InputOutputPair<Vector, Object>>();
        assertEquals(-1, DatasetUtil.getInputDimensionality(data));

        data.add(null);
        assertEquals(-1, DatasetUtil.getInputDimensionality(data));

        data.add(new DefaultInputOutputPair<Vector, Object>(null, null));
        assertEquals(-1, DatasetUtil.getInputDimensionality(data));

        data.add(new DefaultInputOutputPair<Vector, Object>(new Vector3(), null));
        assertEquals(3, DatasetUtil.getInputDimensionality(data));

        data.add(new DefaultInputOutputPair<Vector, Object>(new Vector2(), null));
        assertEquals(3, DatasetUtil.getInputDimensionality(data));
    }

    /**
     * Test of assertInputDimensionalitiesAllEqual method of class DatasetUtil.
     */
    public void testAssertInputDimensionalitiesAreEqual()
    {
        LinkedList<InputOutputPair<Vector, Object>> data =
            new LinkedList<InputOutputPair<Vector, Object>>();

        DatasetUtil.assertInputDimensionalitiesAllEqual(data);

        data.add(null);
        DatasetUtil.assertInputDimensionalitiesAllEqual(data);

        data.add(new DefaultInputOutputPair<Vector, Object>(null, null));
        DatasetUtil.assertInputDimensionalitiesAllEqual(data);

        data.add(new DefaultInputOutputPair<Vector, Object>(new Vector3(), null));
        DatasetUtil.assertInputDimensionalitiesAllEqual(data);

        data.add(new DefaultInputOutputPair<Vector, Object>(new Vector3(), null));
        DatasetUtil.assertInputDimensionalitiesAllEqual(data);

        data.add(new DefaultInputOutputPair<Vector, Object>(new Vector2(), null));

        assertThrows(DimensionalityMismatchException.class,
            () -> DatasetUtil.assertInputDimensionalitiesAllEqual(data));

        data.clear();
        data.add(new DefaultInputOutputPair<Vector, Object>(new Vector2(), null));
        DatasetUtil.assertInputDimensionalitiesAllEqual(data);

        data.add(new DefaultInputOutputPair<Vector, Object>(new Vector2(), null));
        DatasetUtil.assertInputDimensionalitiesAllEqual(data);
        DatasetUtil.assertInputDimensionalitiesAllEqual(data, 2);

        assertThrows(DimensionalityMismatchException.class,
            () -> DatasetUtil.assertInputDimensionalitiesAllEqual(data, 3));

    }


    /**
     * Test of sumWeights method, of class DatasetUtil.
     */
    public void testSumWeights()
    {
        ArrayList<InputOutputPair<String, String>> data = new ArrayList<InputOutputPair<String, String>>();

        assertEquals(0.0, DatasetUtil.sumWeights(data), 0.0);

        data.add(new DefaultInputOutputPair<String, String>("input1", "a"));
        assertEquals(0.0, DatasetUtil.sumWeights(data), 1.0);

        data.add(new DefaultInputOutputPair<String, String>("input2", "b"));
        assertEquals(0.0, DatasetUtil.sumWeights(data), 2.0);

        data.add(new DefaultWeightedInputOutputPair<String, String>("input3", "c", 0.7));

        assertEquals(0.0, DatasetUtil.sumWeights(data), 2.7);
    }

    /** Tests distinct target and estimate types and mixed weights. */
    public void testCreateTargetEstimatePairs()
    {
        final Object target = new Object();
        final List<InputOutputPair<String, Object>> data = Arrays.asList(
            DefaultInputOutputPair.create("abc", target),
            DefaultWeightedInputOutputPair.create("", null, 0.25));
        final List<WeightedTargetEstimatePair<Object, Integer>> pairs =
            DatasetUtil.createTargetEstimatePairs(data, String::length);
        assertEquals(2, pairs.size());
        assertSame(target, pairs.get(0).getTarget());
        assertEquals(Integer.valueOf(3), pairs.get(0).getEstimate());
        assertEquals(1.0, pairs.get(0).getWeight(), 0.0);
        assertNull(pairs.get(1).getTarget());
        assertEquals(Integer.valueOf(0), pairs.get(1).getEstimate());
        assertEquals(0.25, pairs.get(1).getWeight(), 0.0);
        assertTrue(DatasetUtil.createTargetEstimatePairs(
            Collections.emptyList(), String::length).isEmpty());
    }

    /** Tests pairing inputs with the outputs of a function. */
    public void testCreateInputOutputPairs()
    {
        final List<String> inputs = Arrays.asList("b", null, "a", "b");
        final StringBuilder history = new StringBuilder();
        final Evaluator<Object, String> record = (
            final Object value) -> history.append(value).toString();
        final List<InputOutputPair<String, String>> pairs =
            DatasetUtil.createInputOutputPairs(inputs, record);
        assertEquals(4, pairs.size());
        for (int i = 0; i < inputs.size(); i++)
        {
            assertSame(inputs.get(i), pairs.get(i).getInput());
        }

        // The inputs were evaluated once each, in order.
        assertEquals(Arrays.asList("b", "bnull", "bnulla", "bnullab"),
            DatasetUtil.outputsList(pairs));

        assertTrue(DatasetUtil.createInputOutputPairs(
            Collections.<String>emptyList(), record).isEmpty());
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.createInputOutputPairs(null, record));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.createInputOutputPairs(inputs, null));
    }

    /** Tests input conversion with an unchanged label. */
    public void testTransformInputs()
    {
        final Object label = new Object();
        final InputOutputPair<String, Object> original =
            DefaultWeightedInputOutputPair.create("abc", label, 1.0);
        final InputOutputPair<Integer, Object> pair =
            DatasetUtil.transformInputs(Collections.singleton(original),
                String::length).get(0);
        assertNotSame(original, pair);
        assertSame(label, pair.getOutput());
        assertEquals(Integer.valueOf(3), pair.getInput());
        assertTrue(pair instanceof WeightedInputOutputPair);
        assertEquals("abc", original.getInput());
    }

    /** Tests output conversion with an unchanged input. */
    public void testTransformOutputs()
    {
        final Object input = new Object();
        final InputOutputPair<Object, Integer> pair =
            DatasetUtil.transformOutputs(Collections.singleton(
                DefaultInputOutputPair.create(input, "ab")),
                String::length).get(0);
        assertSame(input, pair.getInput());
        assertEquals(Integer.valueOf(2), pair.getOutput());
        assertFalse(pair instanceof WeightedInputOutputPair);
    }

    /** Checks evaluation order and mixed weights. */
    public void testTransformInputsAndOutputs()
    {
        final List<InputOutputPair<String, String>> data = Arrays.asList(
            DefaultInputOutputPair.create("a", "b"),
            DefaultWeightedInputOutputPair.create("c", "d", 0.0));
        final StringBuilder history = new StringBuilder();
        final Evaluator<String, String> record = (
            final String value) -> history.append(value).toString();
        final List<InputOutputPair<String, String>> pairs =
            DatasetUtil.transformInputsAndOutputs(data, record, record);
        assertEquals(2, pairs.size());
        assertEquals("a", pairs.get(0).getInput());
        assertEquals("ab", pairs.get(0).getOutput());
        assertEquals("abc", pairs.get(1).getInput());
        assertEquals("abcd", pairs.get(1).getOutput());
        assertFalse(pairs.get(0) instanceof WeightedInputOutputPair);
        assertEquals(0.0, DatasetUtil.getWeight(pairs.get(1)), 0.0);
        assertTrue(DatasetUtil.transformInputsAndOutputs(
            Collections.emptyList(), record, record).isEmpty());
    }

    /** Checks required arguments even when there are no examples. */
    public void testMissingEvaluatorsAndData()
    {
        final List<InputOutputPair<String, String>> data =
            Collections.emptyList();
        final Evaluator<String, Integer> length = String::length;
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.createTargetEstimatePairs(null, length));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.createTargetEstimatePairs(data, null));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformInputs(null, length));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformInputs(data, null));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformOutputs(null, length));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformOutputs(data, null));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformInputsAndOutputs(null, length, length));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformInputsAndOutputs(data, null, length));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformInputsAndOutputs(data, length, null));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformWeightedInputs(null, length));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformWeightedInputs(data, null));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformWeightedOutputs(null, length));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformWeightedOutputs(data, null));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformWeightedInputsAndOutputs(
                null, length, length));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformWeightedInputsAndOutputs(
                data, null, length));
        assertThrows(IllegalArgumentException.class, () ->
            DatasetUtil.transformWeightedInputsAndOutputs(
                data, length, null));
    }

    /** Checks the typed result and implicit unit weight. */
    public void testTransformWeightedInputs()
    {
        final Object label = new Object();
        final List<WeightedInputOutputPair<Integer, Object>> pairs =
            DatasetUtil.transformWeightedInputs(Collections.singleton(
                DefaultInputOutputPair.create("abc", label)), String::length);
        assertEquals(Integer.valueOf(3), pairs.get(0).getInput());
        assertSame(label, pairs.get(0).getOutput());
        assertEquals(1.0, pairs.get(0).getWeight(), 0.0);
    }

    /** Checks that an explicit weight survives output conversion. */
    public void testTransformWeightedOutputs()
    {
        final Object input = new Object();
        final WeightedInputOutputPair<Object, Integer> pair =
            DatasetUtil.transformWeightedOutputs(Collections.singleton(
                DefaultWeightedInputOutputPair.create(input, "ab", 0.25)),
                String::length).get(0);
        assertSame(input, pair.getInput());
        assertEquals(Integer.valueOf(2), pair.getOutput());
        assertEquals(0.25, pair.getWeight(), 0.0);
    }

    /** Checks mixed examples through both result types. */
    public void testTransformWeightedInputsAndOutputs()
    {
        final List<InputOutputPair<String, String>> data = Arrays.asList(
            DefaultInputOutputPair.create("a", "bc"),
            DefaultWeightedInputOutputPair.create("def", "", 0.0));
        final List<WeightedInputOutputPair<Integer, Integer>> pairs =
            DatasetUtil.transformWeightedInputsAndOutputs(
                data, String::length, String::length);
        assertEquals(2, pairs.size());
        assertEquals(1.0, pairs.get(0).getWeight(), 0.0);
        assertEquals(0.0, pairs.get(1).getWeight(), 0.0);

        final List<InputOutputPair<Integer, Integer>> general =
            DatasetUtil.transformInputsAndOutputs(
                data, String::length, String::length);
        assertFalse(general.get(0) instanceof WeightedInputOutputPair);
        assertTrue(general.get(1) instanceof WeightedInputOutputPair);
        for (int i = 0; i < pairs.size(); i++)
        {
            assertEquals(general.get(i).getInput(), pairs.get(i).getInput());
            assertEquals(general.get(i).getOutput(), pairs.get(i).getOutput());
            assertEquals(DatasetUtil.getWeight(general.get(i)),
                pairs.get(i).getWeight(), 0.0);
        }
    }

    /**
     * Test of assertIsAllFinite method, of class DatasetUtil.
     */
    public void testAssertIsAllFinite()
    {
        DatasetUtil.assertIsAllFinite(createDataset(0.0, 0.0, 0.0));
        DatasetUtil.assertIsAllFinite(createDataset(
            Double.MAX_VALUE, -Double.MAX_VALUE, 0.0));

        assertNotAllFinite(
            "data example 1 input element 2 must be finite (was NaN).",
            createDataset(Double.NaN, 0.0, 0.0));
        assertNotAllFinite("data example 1 output must be finite (was NaN).",
            createDataset(0.0, Double.NaN, 0.0));
        assertNotAllFinite(
            "data example 1 weight must be finite (was Infinity).",
            createDataset(0.0, 0.0, Double.POSITIVE_INFINITY));

        // Vector outputs and number inputs are checked too.
        assertNotAllFinite(
            "data example 0 output element 1 must be finite (was -Infinity).",
            Collections.singleton(DefaultInputOutputPair.create(
                1.0, new Vector2(1.0, Double.NEGATIVE_INFINITY))));
        assertNotAllFinite("data example 0 input must be finite (was NaN).",
            Collections.singleton(DefaultInputOutputPair.create(
                Double.NaN, true)));
    }

    /**
     * Test of assertHasNoNaN method, of class DatasetUtil.
     */
    public void testAssertHasNoNaN()
    {
        DatasetUtil.assertHasNoNaN(createDataset(0.0, 0.0, 0.0));
        DatasetUtil.assertHasNoNaN(createDataset(Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY));

        assertHasNaN("data example 1 input element 2 cannot be NaN.",
            createDataset(Double.NaN, 0.0, 0.0));
        assertHasNaN("data example 1 output cannot be NaN.",
            createDataset(0.0, Double.NaN, 0.0));
        assertHasNaN("data example 1 weight cannot be NaN.",
            createDataset(0.0, 0.0, Double.NaN));
        assertHasNaN("data example 0 output element 1 cannot be NaN.",
            Collections.singleton(DefaultInputOutputPair.create(
                1.0, new Vector2(1.0, Double.NaN))));
    }

    /**
     * Tests that the checks for NaN and infinity ignore inputs and outputs
     * that aren't numbers or vectors, and allow no data, but not null data.
     */
    public void testAssertFiniteOtherData()
    {
        final List<InputOutputPair<String, Boolean>> data = Arrays.asList(
            DefaultInputOutputPair.create("NaN", true),
            DefaultInputOutputPair.create(null, null));
        DatasetUtil.assertIsAllFinite(data);
        DatasetUtil.assertHasNoNaN(data);
        DatasetUtil.assertIsAllFinite(Collections.emptyList());
        DatasetUtil.assertHasNoNaN(Collections.emptyList());
        assertNotAllFinite("data cannot be null.", null);
        assertHasNaN("data cannot be null.", null);
    }

    /**
     * Creates a dataset where the second of its three examples has the given
     * values.
     *
     * @param   inputElement
     *      The last element of the input.
     * @param   output
     *      The output.
     * @param   weight
     *      The weight.
     * @return
     *      The dataset.
     */
    private static List<InputOutputPair<Vector, Double>> createDataset(
        final double inputElement,
        final double output,
        final double weight)
    {
        return Arrays.asList(
            DefaultInputOutputPair.create(new Vector3(1.0, 2.0, 3.0), 4.0),
            DefaultWeightedInputOutputPair.create(
                new Vector3(5.0, 0.0, inputElement), output, weight),
            DefaultInputOutputPair.create(new Vector3(6.0, 7.0, 8.0), 9.0));
    }

    /**
     * Asserts that assertIsAllFinite fails with the given message.
     *
     * @param   message
     *      The expected message.
     * @param   data
     *      The dataset.
     */
    private static void assertNotAllFinite(
        final String message,
        final Iterable<? extends InputOutputPair<?, ?>> data)
    {
        assertEquals(message, assertThrows(IllegalArgumentException.class,
            () -> DatasetUtil.assertIsAllFinite(data)).getMessage());
    }

    /**
     * Asserts that assertHasNoNaN fails with the given message.
     *
     * @param   message
     *      The expected message.
     * @param   data
     *      The dataset.
     */
    private static void assertHasNaN(
        final String message,
        final Iterable<? extends InputOutputPair<?, ?>> data)
    {
        assertEquals(message, assertThrows(IllegalArgumentException.class,
            () -> DatasetUtil.assertHasNoNaN(data)).getMessage());
    }

}
