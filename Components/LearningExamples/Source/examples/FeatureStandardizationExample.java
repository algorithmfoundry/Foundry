/*
 * File:            FeatureStandardizationExample.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package examples;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.algorithm.InputOutputTransformedBatchLearner;
import gov.sandia.cognition.learning.algorithm.nearest.KNearestNeighborExhaustive;
import gov.sandia.cognition.learning.algorithm.regression.LinearRegression;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.data.feature.VectorStandardizer;
import gov.sandia.cognition.learning.function.distance.EuclideanDistanceMetric;
import gov.sandia.cognition.learning.function.scalar.LinearDiscriminantWithBias;
import gov.sandia.cognition.learning.performance.MeanAbsoluteErrorEvaluator;
import gov.sandia.cognition.math.NumberAverager;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.Vectorizable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * This example demonstrates how to standardize (normalize) features so that
 * they all have zero mean and unit variance, and how to make that part of a
 * supervised learning algorithm.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class FeatureStandardizationExample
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
        // Lets make up some data about houses with two features on very
        // different scales: the number of rooms and the distance to the sea in
        // meters. The price only depends on the number of rooms.
        final Random random = new Random(1);
        final List<InputOutputPair<Vectorizable, Double>> train =
            createData(200, random);
        final List<InputOutputPair<Vectorizable, Double>> test =
            createData(200, random);

        // Version 1:
        // Standardize the inputs directly. First learn the mean and standard
        // deviation of each feature, then apply them to a vector.
        final List<Vectorizable> inputs = new ArrayList<>();
        for (InputOutputPair<Vectorizable, Double> example : train)
        {
            inputs.add(example.getInput());
        }
        final VectorStandardizer standardizer =
            new VectorStandardizer.Learner().learn(inputs);
        System.out.println("Mean: " + standardizer.getMean());
        System.out.println("Standard deviation: "
            + standardizer.getStandardDeviation());

        final Vectorizable input = inputs.get(0);
        final Vector standardized = standardizer.evaluate(input);
        System.out.println("Input: " + input);
        System.out.println("Standardized: " + standardized);

        // It can also be reversed to get back to the original values.
        System.out.println("Reversed: "
            + standardizer.reverse().evaluate(standardized));

        // Version 2:
        // Now lets use it with a learning algorithm. Nearest neighbor uses the
        // distance between inputs, so on the original data the distance to the
        // sea drowns out the number of rooms.
        final KNearestNeighborExhaustive.Learner<Vectorizable, Double> learner =
            new KNearestNeighborExhaustive.Learner<>(
                5, EuclideanDistanceMetric.INSTANCE, NumberAverager.INSTANCE);
        final MeanAbsoluteErrorEvaluator<Vectorizable> error =
            new MeanAbsoluteErrorEvaluator<>();
        System.out.println("Mean absolute error without standardizing: "
            + error.evaluatePerformance(learner.learn(train), test));

        // Wrapping the learner learns the standardizer from the training
        // inputs and then the predictor from the standardized inputs. The
        // result applies both, so it is given the original inputs. To
        // standardize vector outputs too, use the create method with a
        // standardizer for each.
        final Evaluator<? super Vectorizable, Double> predictor =
            InputOutputTransformedBatchLearner.createInputTransformed(
                new VectorStandardizer.Learner(), learner).learn(train);
        System.out.println("Mean absolute error with standardizing: "
            + error.evaluatePerformance(predictor, test));

        // Version 3:
        // For a linear function, standardizing can be made part of its weights
        // and bias. Here the regularization treats both features the same
        // because they are standardized, but the result is still a function of
        // the original features. This also works for logistic regression.
        final LinearRegression regression = new LinearRegression(1.0, false);
        final LinearDiscriminantWithBias function = regression
            .learn(DatasetUtil.transformInputs(train, standardizer))
            .unstandardize(standardizer);
        System.out.println("Price for each room and meter from the sea: "
            + function.getWeightVector());
        System.out.println("Mean absolute error of linear regression: "
            + error.evaluatePerformance(function, test));
    }

    /**
     * Creates random data for predicting the price of a house.
     *
     * @param   count
     *      The number of examples to create.
     * @param   random
     *      The random number generator.
     * @return
     *      The random data.
     */
    public static List<InputOutputPair<Vectorizable, Double>> createData(
        final int count,
        final Random random)
    {
        final List<InputOutputPair<Vectorizable, Double>> result =
            new ArrayList<>(count);
        for (int i = 0; i < count; i++)
        {
            final double rooms = 1 + random.nextInt(8);
            final double distance = 10000.0 * random.nextDouble();
            final double price = 100.0 * rooms + random.nextGaussian();
            final Vectorizable input =
                VectorFactory.getDefault().copyValues(rooms, distance);
            result.add(DefaultInputOutputPair.create(input, price));
        }
        return result;
    }

}
