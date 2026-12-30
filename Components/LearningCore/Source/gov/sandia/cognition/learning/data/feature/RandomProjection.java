/*
 * File:            RandomProjection.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.data.feature;

import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationReferences;
import gov.sandia.cognition.annotation.PublicationType;
import gov.sandia.cognition.learning.algorithm.BatchLearner;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.function.vector.MultivariateDiscriminant;
import gov.sandia.cognition.math.matrix.Matrix;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.Vectorizable;
import gov.sandia.cognition.util.AbstractRandomized;
import gov.sandia.cognition.util.ArgumentChecker;
import java.util.Collection;
import java.util.Random;

/**
 * Creates random linear projections of vectors, usually to a much lower
 * dimensionality. A projection multiplies the input by a random matrix, which
 * approximately keeps the distances between vectors, as the
 * Johnson-Lindenstrauss theorem shows. It is much cheaper than principal
 * components analysis because the matrix does not depend on the data, only on
 * its dimensionality. It is defined as:
 * <BR><BR>
 *    f(x) = R * x, where R_ij ~ N(0, 1 / outputDimensionality)
 * <BR><BR>
 * With this scale, the expected squared length of f(x) is the squared length
 * of x. The error gets smaller as the output dimensionality grows.
 * <BR><BR>
 * To create random nonlinear features, use the projection as the discriminant
 * of a {@code GeneralizedLinearModel}, which applies a function such as
 * {@code TanHFunction} to its outputs.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 * @see     RandomSubspace
 * @see     FeatureHashing
 */
@PublicationReferences(
    references={
        @PublicationReference(
            title="Random projection in dimensionality reduction: Applications to image and text data",
            author={"Ella Bingham", "Heikki Mannila"},
            year=2001,
            type=PublicationType.Conference,
            publication="Proceedings of the ACM SIGKDD International Conference on Knowledge Discovery and Data Mining (KDD)",
            pages={245, 250},
            url="https://doi.org/10.1145/502512.502546",
            notes="Describes the method and compares it with others, such as principal components analysis."),
        @PublicationReference(
            title="An Elementary Proof of a Theorem of Johnson and Lindenstrauss",
            author={"Sanjoy Dasgupta", "Anupam Gupta"},
            year=2003,
            type=PublicationType.Journal,
            publication="Random Structures and Algorithms",
            pages={60, 65},
            url="https://doi.org/10.1002/rsa.10073",
            notes="Proves that projecting to a random subspace approximately keeps distances.")
    })
public class RandomProjection
    extends AbstractRandomized
    implements BatchLearner<Collection<? extends Vectorizable>, MultivariateDiscriminant>
{

    /** The default output dimensionality is {@value}. */
    public static final int DEFAULT_OUTPUT_DIMENSIONALITY = 100;

    /** The dimensionality to project to. */
    protected int outputDimensionality;

    /**
     * Creates a new {@link RandomProjection} with the default output
     * dimensionality.
     */
    public RandomProjection()
    {
        this(DEFAULT_OUTPUT_DIMENSIONALITY);
    }

    /**
     * Creates a new {@link RandomProjection} with the given output
     * dimensionality.
     *
     * @param   outputDimensionality
     *      The dimensionality to project to. Must be positive.
     */
    public RandomProjection(
        final int outputDimensionality)
    {
        this(outputDimensionality, new Random());
    }

    /**
     * Creates a new {@link RandomProjection} with the given parameters.
     *
     * @param   outputDimensionality
     *      The dimensionality to project to. Must be positive.
     * @param   random
     *      The random number generator to use.
     */
    public RandomProjection(
        final int outputDimensionality,
        final Random random)
    {
        super(random);

        this.setOutputDimensionality(outputDimensionality);
    }

    /**
     * Creates a random projection for the given data. Only the dimensionality
     * of the data is used.
     *
     * @param   data
     *      The data to create a projection for. All of the vectors must have
     *      the same dimensionality.
     * @return
     *      A new random projection, or null if there are no vectors to get the
     *      dimensionality from.
     */
    @Override
    public MultivariateDiscriminant learn(
        final Collection<? extends Vectorizable> data)
    {
        final int inputDimensionality = DatasetUtil.getDimensionality(data);
        if (inputDimensionality < 0)
        {
            return null;
        }

        return this.createProjection(inputDimensionality);
    }

    /**
     * Creates a random projection for vectors of the given dimensionality.
     *
     * @param   inputDimensionality
     *      The dimensionality of the vectors to project. Cannot be negative.
     * @return
     *      A new random projection. Each call creates a different one.
     */
    public MultivariateDiscriminant createProjection(
        final int inputDimensionality)
    {
        ArgumentChecker.assertIsNonNegative(
            "inputDimensionality", inputDimensionality);

        final Matrix projection =
            MatrixFactory.getDenseDefault().createGaussianRandom(
                this.outputDimensionality, inputDimensionality, this.random);
        projection.scaleEquals(1.0 / Math.sqrt(this.outputDimensionality));
        return new MultivariateDiscriminant(projection);
    }

    /**
     * Gets the output dimensionality, which is the size of the vectors that
     * the inputs are projected to.
     *
     * @return
     *      The dimensionality to project to. Must be positive.
     */
    public int getOutputDimensionality()
    {
        return this.outputDimensionality;
    }

    /**
     * Sets the output dimensionality, which is the size of the vectors that
     * the inputs are projected to.
     *
     * @param   outputDimensionality
     *      The dimensionality to project to. Must be positive.
     */
    public void setOutputDimensionality(
        final int outputDimensionality)
    {
        ArgumentChecker.assertIsPositive(
            "outputDimensionality", outputDimensionality);
        this.outputDimensionality = outputDimensionality;
    }

}
