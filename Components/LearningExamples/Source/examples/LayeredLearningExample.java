/*
 * File:            LayeredLearningExample.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package examples;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.algorithm.CompositeBatchLearnerPair;
import gov.sandia.cognition.learning.algorithm.InputOutputTransformedBatchLearner;
import gov.sandia.cognition.learning.algorithm.nearest.KNearestNeighborExhaustive;
import gov.sandia.cognition.learning.algorithm.pca.ThinSingularValueDecomposition;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.data.feature.VectorStandardizer;
import gov.sandia.cognition.learning.function.distance.EuclideanDistanceMetric;
import gov.sandia.cognition.learning.performance.MeanAbsoluteErrorEvaluator;
import gov.sandia.cognition.math.NumberAverager;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * This example demonstrates how to put unsupervised learning algorithms in
 * front of a supervised one, so that it learns from the features they produce.
 * The layers become part of the learner, and the function it learns is given
 * the original inputs.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class LayeredLearningExample
{

    /**
     * The main method where execution begins.
     *
     * @param   arguments
     *      The command-line arguments (ignored).
     */
    public static void main(
        final String... arguments)
    {
        // Lets make up some data from the sensors on an engine. Each sensor
        // is a noisy measurement of how hard the engine is working, on its own
        // scale. We want to predict how much fuel it uses.
        final Random random = new Random(1);
        final List<InputOutputPair<Vector, Double>> train =
            createData(100, random);
        final List<InputOutputPair<Vector, Double>> test =
            createData(1000, random);
        final MeanAbsoluteErrorEvaluator<Vector> error =
            new MeanAbsoluteErrorEvaluator<>();

        // First use a supervised learner on its own.
        final KNearestNeighborExhaustive.Learner<Vector, Double> learner =
            new KNearestNeighborExhaustive.Learner<>(
                5, EuclideanDistanceMetric.INSTANCE, NumberAverager.INSTANCE);
        System.out.println("Mean absolute error on the sensors: "
            + error.evaluatePerformance(learner.learn(train), test));

        // Now make two layers that learn features. The first standardizes the
        // sensors, so that they are on the same scale. The second is trained
        // on the output of the first, and uses principal components analysis
        // to combine the sensors into one feature, which averages out the
        // noise. For more layers, use a pair as one of the learners in another
        // pair.
        final CompositeBatchLearnerPair<Vector, Vector, Vector> featureLearner =
            CompositeBatchLearnerPair.create(
                new VectorStandardizer.Learner(),
                new ThinSingularValueDecomposition(1));

        // Put them in front of the supervised learner. A transform that does
        // not need to be learned can be used here too, by passing its
        // evaluator instead of a learner.
        final Evaluator<Vector, Double> predictor =
            InputOutputTransformedBatchLearner.createInputTransformed(
                featureLearner, learner).learn(train);
        System.out.println("Mean absolute error on the learned features: "
            + error.evaluatePerformance(predictor, test));

        // The result has all of the layers in it, so it takes the original
        // inputs.
        final InputOutputPair<Vector, Double> example = test.get(0);
        System.out.println("Predicted: "
            + predictor.evaluate(example.getInput())
            + " Actual: " + example.getOutput());
    }

    /**
     * Creates random data for predicting the fuel used by an engine.
     *
     * @param   count
     *      The number of examples to create.
     * @param   random
     *      The random number generator.
     * @return
     *      The random data.
     */
    public static List<InputOutputPair<Vector, Double>> createData(
        final int count,
        final Random random)
    {
        final double[] scales = {1.0, 5.0, 20.0, 100.0, 1000.0, 5000.0};
        final List<InputOutputPair<Vector, Double>> result =
            new ArrayList<>(count);
        for (int i = 0; i < count; i++)
        {
            final double load = random.nextDouble();
            final Vector sensors =
                VectorFactory.getDefault().createVector(scales.length);
            for (int j = 0; j < scales.length; j++)
            {
                sensors.set(j,
                    scales[j] * (load + 0.2 * random.nextGaussian()));
            }
            result.add(DefaultInputOutputPair.create(sensors, 10.0 * load));
        }
        return result;
    }

}
