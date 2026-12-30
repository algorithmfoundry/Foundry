/*
 * File:                RootMeanSquaredErrorEvaluator.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright December 18, 2007, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 * See CopyrightHistory.txt for complete details.
 *
 * 
 */

package gov.sandia.cognition.learning.performance;

import gov.sandia.cognition.learning.data.TargetEstimatePair;
import java.util.Collection;

/**
 * The {@code RootMeanSquaredErrorEvaluator} class implements a method for 
 * computing the performance of a supervised learner for a scalar function by 
 * the root mean squared error (RMSE or RSE) between the target and estimated 
 * outputs.
 * 
 * @param   <InputType> The type of the input to the evaluator to compute the
 *          performance of.
 * @author  Justin Basilico
 * @since   2.0
 */
public class RootMeanSquaredErrorEvaluator<InputType>
    extends AbstractSupervisedPerformanceEvaluator<InputType, Double, Double, Double>
{

    /**
     * Creates a new {@code RootMeanSquaredErrorEvaluator}.
     */
    public RootMeanSquaredErrorEvaluator()
    {
        super();
    }

    /**
     * {@inheritDoc}
     *
     * @param  data {@inheritDoc}
     * @return {@inheritDoc}
     */
    public Double evaluatePerformance(
        final Collection<? extends TargetEstimatePair<? extends Double, ? extends Double>> data )
    {
        return RootMeanSquaredErrorEvaluator.compute( data );
    }

    /**
     * Computes the root mean squared error for the given pairs of values, which
     * is the square root of their mean squared error.
     *
     * @param  data The data to compute the root mean squared error over.
     * @return The root mean squared error.
     */
    public static double compute(
        final Collection<? extends TargetEstimatePair<? extends Double, ? extends Double>> data )
    {
        return Math.sqrt(MeanSquaredErrorEvaluator.compute(data));
    }

}
