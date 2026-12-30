/*
 * File:                MultivariateMixtureDensityModel.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright Apr 12, 2011, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationType;
import gov.sandia.cognition.math.MathUtil;
import gov.sandia.cognition.math.RingAccumulator;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.statistics.ClosedFormComputableDistribution;
import gov.sandia.cognition.statistics.ProbabilityDensityFunction;
import gov.sandia.cognition.statistics.ProbabilityFunction;
import gov.sandia.cognition.util.ArgumentChecker;
import gov.sandia.cognition.util.ObjectUtil;
import java.util.Arrays;
import java.util.Collection;

/**
 * A LinearMixtureModel of multivariate distributions with associated PDFs.
 * @param <DistributionType>
 * Type of Distribution in the mixture
 * @author Kevin R. Dixon
 * @since 3.1
 */
@PublicationReference(
    author="Wikipedia",
    title="Mixture Model",
    type=PublicationType.WebPage,
    year=2009,
    url="http://en.wikipedia.org/wiki/Mixture_model"
)
public class MultivariateMixtureDensityModel<DistributionType extends ClosedFormComputableDistribution<Vector>>
    extends LinearMixtureModel<Vector, DistributionType>
    implements ClosedFormComputableDistribution<Vector>
{

    /**
     * Creates a new instance of MultivariateMixtureDensityModel
     * @param distributions
     * Underlying distributions from which we sample
     */
    public MultivariateMixtureDensityModel(
        Collection<? extends DistributionType> distributions )
    {
        this( distributions, null );
    }

    /**
     * Creates a new instance of MultivariateMixtureDensityModel
     * @param distributions
     * Underlying distributions from which we sample
     * @param priorWeights
     * Weights proportionate by which the distributions are sampled
     */
    public MultivariateMixtureDensityModel(
        Collection<? extends DistributionType> distributions,
        double[] priorWeights )
    {
        super( distributions, priorWeights );
    }

    /**
     * Copy Constructor
     * @param other
     * MultivariateMixtureDensityModel to copy
     */
    public MultivariateMixtureDensityModel(
        MultivariateMixtureDensityModel<? extends DistributionType> other )
    {
        this( ObjectUtil.cloneSmartElementsAsArrayList(other.getDistributions()),
            ObjectUtil.deepCopy(other.getPriorWeights()) );
    }

    @Override
    public MultivariateMixtureDensityModel<DistributionType> clone()
    {
        return (MultivariateMixtureDensityModel<DistributionType>) super.clone();
    }

    @Override
    public Vector getMean()
    {

        RingAccumulator<Vector> mean =
            new RingAccumulator<Vector>();
        final int K = this.getDistributionCount();
        for( int k = 0; k < K; k++ )
        {
            mean.accumulate( this.getDistributions().get(k).getMean().scale(
                this.getPriorWeights()[k] ) );
        }

        return mean.getSum().scale( 1.0 / this.getPriorWeightSum() );

    }

    @Override
    public Vector convertToVector()
    {
        return VectorFactory.getDefault().copyArray(this.getPriorWeights());
    }

    @Override
    public void convertFromVector(
        Vector parameters)
    {
        ArgumentChecker.assertDimensionalityEquals(
            "parameters", parameters, this.getDistributionCount());
        for( int k = 0; k < parameters.getDimensionality(); k++ )
        {
            this.priorWeights[k] = parameters.getElement(k);
        }
    }

    @Override
    public MultivariateMixtureDensityModel.PDF<DistributionType> getProbabilityFunction()
    {
        return new MultivariateMixtureDensityModel.PDF<DistributionType>( this );
    }
    
    /**
     * PDF of the MultivariateMixtureDensityModel
     * @param <DistributionType>
     * Type of Distribution in the mixture
     */
    public static class PDF<DistributionType extends ClosedFormComputableDistribution<Vector>>
        extends MultivariateMixtureDensityModel<DistributionType>
        implements ProbabilityDensityFunction<Vector>
    {

        /**
         * Creates a new instance of MultivariateMixtureDensityModel
         * @param distributions
         * Underlying distributions from which we sample
         */
        public PDF(
            Collection<? extends DistributionType> distributions )
        {
            super( distributions );
        }

        /**
         * Creates a new instance of MultivariateMixtureDensityModel
         * @param distributions
         * Underlying distributions from which we sample
         * @param priorWeights
         * Weights proportionate by which the distributions are sampled
         */
        public PDF(
            Collection<? extends DistributionType> distributions,
            double[] priorWeights )
        {
            super( distributions, priorWeights );
        }

        /**
         * Copy Constructor
         * @param other
         * MultivariateMixtureDensityModel to copy
         */
        public PDF(
            MultivariateMixtureDensityModel<? extends DistributionType> other )
        {
            super( other );
        }


        @Override
        public MultivariateMixtureDensityModel.PDF<DistributionType> getProbabilityFunction()
        {
            return this;
        }

        @Override
        public double logEvaluate(
            Vector input)
        {
            return MathUtil.logSumExp( this.computeLogWeightedLikelihoods(input) )
                - Math.log( this.getPriorWeightSum() );
        }

        @Override
        public Double evaluate(
            Vector input)
        {
            double sum = 0.0;
            final int K = this.getDistributionCount();
            for( int k = 0; k < K; k++ )
            {
                ProbabilityFunction<Vector> pdf =
                    this.getDistributions().get(k).getProbabilityFunction();
                sum += pdf.evaluate(input) * this.priorWeights[k];
            }

            return sum/this.getPriorWeightSum();
        }


        /**
         * Computes the probability distribution that the input was generated by
         * the underlying distributions
         * @param input Input to consider
         * @return probability distribution that the input was generated by
         * the underlying distributions
         */
        public double[] computeRandomVariableProbabilities(
            Vector input )
        {
            double[] result = this.computeLogWeightedLikelihoods( input );
            if( MathUtil.logSumExp(result) == Double.NEGATIVE_INFINITY )
            {
                // None of the distributions can produce the input, so it says
                // nothing about them. Use the prior weights.
                result = MathUtil.log( this.priorWeights );
                if( MathUtil.sum(this.priorWeights) <= 0.0 )
                {
                    Arrays.fill( result, 0.0 );
                }
            }

            MathUtil.softmaxEquals( result );
            return result;

        }

        /**
         * Computes the log of the prior weight times the likelihood of each of
         * the underlying distributions. In high dimensions the likelihoods are
         * often too small for a double, but their logs are not.
         *
         * @param   input
         *      The input to consider.
         * @return
         *      The log of the weighted likelihood of each distribution.
         */
        private double[] computeLogWeightedLikelihoods(
            final Vector input)
        {
            final double[] result = MathUtil.log(this.priorWeights);
            for (int k = 0; k < result.length; k++)
            {
                result[k] += this.getDistributions().get(k)
                    .getProbabilityFunction().logEvaluate(input);
            }
            return result;
        }


        /**
         * Computes the likelihoods of the underlying distributions
         * @param input Input to consider
         * @return Vector of likelihoods for the underlying distributions
         */
        public double[] computeRandomVariableLikelihoods(
            Vector input )
        {

            int K = this.getDistributionCount();
            double[] likelihoods = new double[ K ];
            for( int k = 0; k < K; k++ )
            {
                ProbabilityFunction<Vector> pdf =
                    this.getDistributions().get(k).getProbabilityFunction();
                likelihoods[k] = pdf.evaluate(input);
            }

            return likelihoods;
        }


        /**
         * Gets the index of the most-likely distribution, given the input.
         * That is, find the distribution that most likely generated the input
         * @param input input to consider
         * @return zero-based index of the most-likely distribution
         */
        public int getMostLikelyRandomVariable(
            Vector input )
        {

            double[] probabilities = this.computeRandomVariableProbabilities( input );
            int bestIndex = 0;
            double bestProbability = probabilities[0];
            for( int i = 1; i < probabilities.length; i++ )
            {
                double prob = probabilities[i];
                if( bestProbability < prob )
                {
                    bestProbability = prob;
                    bestIndex = i;
                }
            }

            return bestIndex;

        }

    }

}
