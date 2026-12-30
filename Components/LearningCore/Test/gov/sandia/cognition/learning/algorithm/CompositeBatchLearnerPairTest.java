/*
 * File:            CompositeBatchLearnerPairTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 * 
 * Copyright 2011 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm;

import java.util.Arrays;
import gov.sandia.cognition.learning.algorithm.baseline.ConstantLearner;
import gov.sandia.cognition.data.convert.vector.UniqueBooleanVectorEncoder;
import gov.sandia.cognition.evaluator.CompositeEvaluatorPair;
import gov.sandia.cognition.evaluator.CompositeEvaluatorTriple;
import gov.sandia.cognition.learning.algorithm.nearest.KNearestNeighborExhaustive;
import gov.sandia.cognition.learning.algorithm.pca.GeneralizedHebbianAlgorithm;
import gov.sandia.cognition.learning.algorithm.pca.PrincipalComponentsAnalysis;
import gov.sandia.cognition.learning.algorithm.pca.ThinSingularValueDecomposition;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.data.feature.VectorStandardizer;
import gov.sandia.cognition.learning.function.distance.EuclideanDistanceMetric;
import gov.sandia.cognition.math.NumberAverager;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.VectorEntry;
import gov.sandia.cognition.learning.algorithm.InputOutputTransformedBatchLearnerTest.UniqueStringEncoderLearner;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.statistics.DataDistribution;
import gov.sandia.cognition.statistics.distribution.DefaultDataDistribution;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.junit.Test;
import static gov.sandia.cognition.testutil.AssertUtil.*;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@code CompositeBatchLearnerPair}.
 * 
 * @author  Justin Basilico
 * @since   3.3.3
 */
public class CompositeBatchLearnerPairTest
    extends Object
{

    /**
     * Creates a new test.
     */
    public CompositeBatchLearnerPairTest()
    {
        super();
    }

    /**
     * Test of constructors of class CompositeBatchLearnerPair.
     */
    @Test
    public void testConstructors()
    {
        BatchLearner<? super Collection<? extends String>, ? extends Evaluator<? super String, ? extends Vector>> firstLearner = null;
        BatchLearner<? super Collection<? extends Vector>, ? extends Evaluator<? super Vector, ? extends Double>> secondLearner = null;

        CompositeBatchLearnerPair<String, Vector, Double> instance =
            new CompositeBatchLearnerPair<String, Vector, Double>();
        assertSame(firstLearner, instance.getFirstLearner());
        assertSame(secondLearner, instance.getSecondLearner());

        firstLearner = new UniqueStringEncoderLearner();
        secondLearner = new MostFrequentFeatureLearner();
        instance = new CompositeBatchLearnerPair<String, Vector, Double>(
            firstLearner, secondLearner);
        assertSame(firstLearner, instance.getFirstLearner());
        assertSame(secondLearner, instance.getSecondLearner());
    }
    
    /**
     * Test of clone method, of class CompositeBatchLearnerPair.
     */
    @Test
    public void testClone()
    {
        final CompositeBatchLearnerPair<String, Vector, Double> instance =
            CompositeBatchLearnerPair.create(
                new UniqueStringEncoderLearner(),
                new MostFrequentFeatureLearner());
        final CompositeBatchLearnerPair<String, Vector, Double> clone =
            instance.clone();
        assertNotSame(instance, clone);
        assertNotNull(clone.getFirstLearner());
        assertNotNull(clone.getSecondLearner());
        assertNotSame(instance.getFirstLearner(), clone.getFirstLearner());
        assertNotSame(instance.getSecondLearner(), clone.getSecondLearner());

        // Empty pairs can be cloned too.
        assertNull(new CompositeBatchLearnerPair<String, Vector, Double>()
            .clone().getFirstLearner());
    }

    /**
     * Test of learn method, of class CompositeBatchLearnerPair.
     */
    @Test
    public void testLearn()
    {
        UniqueStringEncoderLearner firstLearner = new UniqueStringEncoderLearner();
        MostFrequentFeatureLearner secondLearner = new MostFrequentFeatureLearner();

        CompositeBatchLearnerPair<String, Vector, Double> instance =
            CompositeBatchLearnerPair.create(firstLearner, secondLearner);

        Collection<String> data = Arrays.asList("a", "b", "c", "b", "b", "b", "a");
        CompositeEvaluatorPair<String, Vector, Double> result =
            instance.learn(data);
        assertTrue(result.getFirst() instanceof UniqueBooleanVectorEncoder);
        assertTrue(result.getSecond() instanceof VectorIndexEvaluator);

        assertEquals(-1.0, result.evaluate("a"), 0.0);
        assertEquals(1.0, result.evaluate("b"), 0.0);
        assertEquals(-1.0, result.evaluate("c"), 0.0);

        assertNotSame(result, instance.learn(data));
        assertNotNull(instance.learn(data));
    }

    /**
     * Tests using a pair of feature learners as the input learner for a
     * supervised learner.
     */
    @Test
    public void testLearnLayeredFeatures()
    {
        final List<InputOutputPair<Vector, Double>> data = new ArrayList<>();
        final List<Vector> inputs = new ArrayList<>();
        for (int i = 0; i < 20; i++)
        {
            final Vector input = VectorFactory.getDefault().copyValues(
                i, -1000.0 * i, 3.0 + i % 2);
            inputs.add(input);
            data.add(DefaultInputOutputPair.create(input, 2.0 * i));
        }

        for (final PrincipalComponentsAnalysis reducer
            : new PrincipalComponentsAnalysis[] {
                new ThinSingularValueDecomposition(1),
                new GeneralizedHebbianAlgorithm(1, 0.01, 100, 0.01)})
        {
            final CompositeBatchLearnerPair<Vector, Vector, Vector> features =
                CompositeBatchLearnerPair.create(
                    new VectorStandardizer.Learner(), reducer);
            final CompositeEvaluatorTriple<Vector, Vector, Double, Double> result =
                InputOutputTransformedBatchLearner.createInputTransformed(
                    features,
                    new KNearestNeighborExhaustive.Learner<Vector, Double>(1,
                        EuclideanDistanceMetric.INSTANCE,
                        NumberAverager.INSTANCE)).learn(data);

            // The features are the same as learning each layer by hand.
            final VectorStandardizer standardizer =
                new VectorStandardizer.Learner().learn(inputs);
            final List<Vector> standardized = new ArrayList<>();
            for (Vector input : inputs)
            {
                standardized.add(standardizer.evaluate(input));
            }
            final Evaluator<Vector, Vector> expected =
                reducer.learn(standardized);
            for (int i = 0; i < inputs.size(); i++)
            {
                final Vector reduced =
                    result.getFirst().evaluate(inputs.get(i));
                assertEquals(1, reduced.getDimensionality());
                assertEquals(
                    expected.evaluate(standardized.get(i)), reduced, 1e-10);
                assertEquals(2.0 * i, result.evaluate(inputs.get(i)), 0.0);
            }
        }
    }

    /**
     * Test of getFirst method, of class CompositeBatchLearnerPair.
     */
    @Test
    public void testGetFirst()
    {
        BatchLearner<? super Collection<? extends String>, ? extends Evaluator<? super String, ? extends Vector>> firstLearner = null;

        CompositeBatchLearnerPair<String, Vector, Double> instance = new CompositeBatchLearnerPair<String, Vector, Double>();
        assertSame(firstLearner, instance.getFirst());

        firstLearner = new UniqueStringEncoderLearner();
        instance.setFirstLearner(firstLearner);
        assertSame(firstLearner, instance.getFirst());
    }

    /**
     * Test of getSecond method, of class CompositeBatchLearnerPair.
     */
    @Test
    public void testGetSecond()
    {
        BatchLearner<? super Collection<? extends Vector>, ? extends Evaluator<? super Vector, ? extends Double>> secondLearner = null;
        CompositeBatchLearnerPair<String, Vector, Double> instance = new CompositeBatchLearnerPair<String, Vector, Double>();
        assertSame(secondLearner, instance.getSecond());

        secondLearner = new MostFrequentFeatureLearner();
        instance.setSecondLearner(secondLearner);
        assertSame(secondLearner, instance.getSecond());
    }

    /**
     * Test of getFirstLearner method, of class CompositeBatchLearnerPair.
     */
    @Test
    public void testGetFirstLearner()
    {
        this.testSetFirstLearner();;
    }

    /**
     * Test of setFirstLearner method, of class CompositeBatchLearnerPair.
     */
    @Test
    public void testSetFirstLearner()
    {
        BatchLearner<? super Collection<? extends String>, ? extends Evaluator<? super String, ? extends Vector>> firstLearner = null;

        CompositeBatchLearnerPair<String, Vector, Double> instance = new CompositeBatchLearnerPair<String, Vector, Double>();
        assertSame(firstLearner, instance.getFirstLearner());

        firstLearner = new UniqueStringEncoderLearner();
        instance.setFirstLearner(firstLearner);
        assertSame(firstLearner, instance.getFirstLearner());
    }

    /**
     * Test of getSecondLearner method, of class CompositeBatchLearnerPair.
     */
    @Test
    public void testGetSecondLearner()
    {
        this.testSetSecondLearner();
    }

    /**
     * Test of setSecondLearner method, of class CompositeBatchLearnerPair.
     */
    @Test
    public void testSetSecondLearner()
    {
        BatchLearner<? super Collection<? extends Vector>, ? extends Evaluator<? super Vector, ? extends Double>> secondLearner = null;
        CompositeBatchLearnerPair<String, Vector, Double> instance = new CompositeBatchLearnerPair<String, Vector, Double>();
        assertSame(secondLearner, instance.getSecondLearner());

        secondLearner = new MostFrequentFeatureLearner();
        instance.setSecondLearner(secondLearner);
        assertSame(secondLearner, instance.getSecondLearner());
    }

    /**
     * Test of create method, of class CompositeBatchLearnerPair.
     */
    @Test
    public void testCreate()
    {
        UniqueStringEncoderLearner firstLearner = new UniqueStringEncoderLearner();
        MostFrequentFeatureLearner secondLearner = new MostFrequentFeatureLearner();

        CompositeBatchLearnerPair<String, Vector, Double> instance =
            CompositeBatchLearnerPair.create(firstLearner, secondLearner);
        assertSame(firstLearner, instance.getFirstLearner());
        assertSame(secondLearner, instance.getSecondLearner());
    }

    /**
     * Test of createInputTransformed method, of class CompositeBatchLearnerPair.
     */
    @Test
    public void testCreateInputTransformed()
    {
        UniqueBooleanVectorEncoder<String> inputTransform = new UniqueBooleanVectorEncoder<String>(null, null);
        MostFrequentFeatureLearner learner = new MostFrequentFeatureLearner();

        CompositeBatchLearnerPair<String, Vector, Double> instance =
            CompositeBatchLearnerPair.createInputTransformed(inputTransform, learner);
        assertSame(inputTransform, ((ConstantLearner<?>) instance.getFirstLearner()).getValue());
        assertSame(learner, instance.getSecondLearner());
    }

    /**
     * Test of testCreateOutputTransformed method, of class CompositeBatchLearnerPair.
     */
    @Test
    public void testCreateOutputTransformed()
    {
        UniqueStringEncoderLearner learner = new UniqueStringEncoderLearner();
        VectorIndexEvaluator outputTransform = new VectorIndexEvaluator(3);

        CompositeBatchLearnerPair<String, Vector, Double> instance =
            CompositeBatchLearnerPair.createOutputTransformed(learner, outputTransform);
        assertSame(learner, instance.getFirstLearner());
        assertSame(outputTransform, ((ConstantLearner<?>) instance.getSecondLearner()).getValue());
    }

    public static class VectorIndexEvaluator
        extends AbstractCloneableSerializable
        implements Evaluator<Vector, Double>
    {
        protected int index;
        public VectorIndexEvaluator(
            final int index)
        {
            super();

            this.index = index;
        }

        @Override
        public Double evaluate(
            final Vector input)
        {
            return input.getElement(this.index);
        }
        
    }

    public static class MostFrequentFeatureLearner
        extends AbstractCloneableSerializable
        implements BatchLearner<Collection<? extends Vector>, VectorIndexEvaluator>
    {

        public MostFrequentFeatureLearner()
        {
            super();
        }

        @Override
        public VectorIndexEvaluator learn(
            final Collection<? extends Vector> data)
        {
            final DataDistribution<Integer> featureCounts =
                new DefaultDataDistribution<Integer>();

            for (Vector input : data)
            {
                for (VectorEntry entry : input)
                {
                    if (entry.getValue() > 0.0)
                    {
                        featureCounts.increment(entry.getIndex());
                    }
                }
            }

            return new VectorIndexEvaluator(featureCounts.getMaxValueKey());
        }

    }
}