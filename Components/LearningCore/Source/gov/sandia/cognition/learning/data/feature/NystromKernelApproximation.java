/*
 * File:            NystromKernelApproximation.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.data.feature;

import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationType;
import gov.sandia.cognition.collection.CollectionUtil;
import gov.sandia.cognition.learning.algorithm.BatchLearner;
import gov.sandia.cognition.learning.algorithm.pca.KernelPrincipalComponentsAnalysis;
import gov.sandia.cognition.learning.function.kernel.DefaultKernelContainer;
import gov.sandia.cognition.learning.function.kernel.Kernel;
import gov.sandia.cognition.statistics.DiscreteSamplingUtil;
import gov.sandia.cognition.util.ArgumentChecker;
import gov.sandia.cognition.util.ObjectUtil;
import gov.sandia.cognition.util.Randomized;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

/**
 * Implements the Nystrom method for approximating a kernel. It learns a
 * function that turns inputs into vectors whose dot products approximate the
 * kernel, so that a fast linear algorithm can be used in place of a kernel
 * one. For example, a linear learner on the vectors for a
 * {@code RadialBasisKernel} can learn nonlinear functions.
 * <BR><BR>
 * It picks a random sample of the data, called the landmarks, and compares
 * each input to them. It is defined as:
 * <BR><BR>
 *    f(x) = S^(-1/2) * U^T * [k(x, z_1), ..., k(x, z_m)]
 * <BR><BR>
 * where z_1 to z_m are the landmarks and U * S * U^T is the
 * eigendecomposition of their kernel matrix. The dot products are exact
 * between landmarks. This is the same as kernel principal components analysis
 * of the landmarks without centering, keeping all of the components.
 * <BR><BR>
 * Learning takes O(m^3) time and evaluating an input takes m kernel
 * evaluations plus O(m^2) time. More landmarks give a better approximation.
 *
 * @param   <DataType>
 *      The type of data to turn into vectors. It must match the input type of
 *      the kernel. For example, Vector.
 * @author  Justin Basilico
 * @since   4.1.0
 * @see     KernelPrincipalComponentsAnalysis
 */
@PublicationReference(
    title="Using the Nystrom Method to Speed Up Kernel Machines",
    author={"Christopher K. I. Williams", "Matthias Seeger"},
    year=2001,
    type=PublicationType.Conference,
    publication="Advances in Neural Information Processing Systems 13",
    pages={682, 688})
public class NystromKernelApproximation<DataType>
    extends DefaultKernelContainer<DataType>
    implements BatchLearner<Collection<? extends DataType>, KernelPrincipalComponentsAnalysis.Function<DataType>>,
        Randomized
{

    /** The default number of landmarks is {@value}. */
    public static final int DEFAULT_LANDMARK_COUNT = 100;

    /** The number of landmarks to sample from the data. */
    protected int landmarkCount;

    /** The random number generator to use. */
    protected Random random;

    /**
     * Creates a new {@link NystromKernelApproximation} with a null kernel and
     * the default number of landmarks. The kernel must be set before it is
     * used.
     */
    public NystromKernelApproximation()
    {
        this(null, DEFAULT_LANDMARK_COUNT);
    }

    /**
     * Creates a new {@link NystromKernelApproximation} with the given kernel
     * and number of landmarks.
     *
     * @param   kernel
     *      The kernel to approximate.
     * @param   landmarkCount
     *      The number of landmarks to sample from the data. Must be positive.
     */
    public NystromKernelApproximation(
        final Kernel<? super DataType> kernel,
        final int landmarkCount)
    {
        this(kernel, landmarkCount, new Random());
    }

    /**
     * Creates a new {@link NystromKernelApproximation} with the given
     * parameters.
     *
     * @param   kernel
     *      The kernel to approximate.
     * @param   landmarkCount
     *      The number of landmarks to sample from the data. Must be positive.
     * @param   random
     *      The random number generator to use.
     */
    public NystromKernelApproximation(
        final Kernel<? super DataType> kernel,
        final int landmarkCount,
        final Random random)
    {
        super(kernel);

        this.setLandmarkCount(landmarkCount);
        this.setRandom(random);
    }

    @Override
    public NystromKernelApproximation<DataType> clone()
    {
        final NystromKernelApproximation<DataType> clone =
            (NystromKernelApproximation<DataType>) super.clone();
        clone.random = ObjectUtil.deepCopy(this.random);
        return clone;
    }

    /**
     * Learns a function that approximates the kernel from the given data.
     *
     * @param   data
     *      The data to sample the landmarks from. Cannot be null or empty. If
     *      it has fewer examples than the number of landmarks, all of them are
     *      used.
     * @return
     *      A new function that turns inputs into vectors. The vectors have one
     *      element for each landmark, or fewer when some landmarks add nothing
     *      new, such as when they are repeated.
     */
    @Override
    public KernelPrincipalComponentsAnalysis.Function<DataType> learn(
        final Collection<? extends DataType> data)
    {
        ArgumentChecker.assertIsNotEmpty("data", data);

        // The sample can be a view of all of the data, so copy it to only keep
        // the landmarks.
        final List<? extends DataType> landmarks = new ArrayList<>(
            DiscreteSamplingUtil.sampleWithoutReplacement(this.random,
                CollectionUtil.asArrayList(data),
                Math.min(this.landmarkCount, data.size())));

        return new KernelPrincipalComponentsAnalysis<DataType>(
            this.kernel, landmarks.size(), false).learn(landmarks);
    }

    /**
     * Gets the number of landmarks to sample from the data.
     *
     * @return
     *      The number of landmarks. Must be positive.
     */
    public int getLandmarkCount()
    {
        return this.landmarkCount;
    }

    /**
     * Sets the number of landmarks to sample from the data.
     *
     * @param   landmarkCount
     *      The number of landmarks. Must be positive.
     */
    public void setLandmarkCount(
        final int landmarkCount)
    {
        ArgumentChecker.assertIsPositive("landmarkCount", landmarkCount);
        this.landmarkCount = landmarkCount;
    }

    @Override
    public Random getRandom()
    {
        return this.random;
    }

    @Override
    public void setRandom(
        final Random random)
    {
        this.random = random;
    }

}
