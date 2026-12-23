/*
 * File:                SamplingImportanceResamplingParticleFilter.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright Dec 15, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive
 * license for use of this work by or on behalf of the U.S. Government.
 * Export of this program may require a license from the United States
 * Government. See CopyrightHistory.txt for complete details.
 *
 */

package gov.sandia.cognition.statistics.bayesian;

import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationType;
import gov.sandia.cognition.math.MathUtil;
import gov.sandia.cognition.math.ProbabilityUtil;
import gov.sandia.cognition.statistics.DataDistribution;
import java.util.ArrayList;
import java.util.Collection;

/**
 * An implementation of the standard Sampling Importance Resampling
 * particle filter. Each update moves every particle and multiplies its weight
 * by the likelihood of the observation. When the weights have become
 * concentrated on too few particles, the particles are first resampled
 * according to their weights.
 * @author Kevin R. Dixon
 * @since 3.0
 * @param <ObservationType>
 * Type of observations handled by the algorithm.
 * @param <ParameterType>
 * Type of parameters to infer.
 */
@PublicationReference(
    author={
        "M. Sanjeev Arulampalam",
        "Simon Maskell",
        "Neil Gordon",
        "Tim Clapp"
    },
    title="A Tutorial on Particle Filters for Online Nonlinear/Non-Gaussian Bayesian Tracking",
    type=PublicationType.Journal,
    publication="IEEE Transactions on Signal Processing, Vol. 50, No. 2",
    year=2002,
    pages={174,188},
    url="http://people.cs.ubc.ca/~murphyk/Software/Kalman/ParticleFilterTutorial.pdf"
)
public class SamplingImportanceResamplingParticleFilter<ObservationType,ParameterType>
    extends AbstractParticleFilter<ObservationType,ParameterType>
{

    /**
     * The default percentage of effective particles, below which we resample,
     * is {@value}.
     */
    public static final double DEFAULT_PARTICLE_PCT_THRESHOLD = 0.5;

    /**
     * Percentage of effective particles, below which we resample.
     */
    protected double particlePctThreadhold;

    /** 
     * Creates a new instance of SamplingImportanceResamplingParticleFilter
     */
    public SamplingImportanceResamplingParticleFilter()
    {
        super();

        this.setParticlePctThreadhold( DEFAULT_PARTICLE_PCT_THRESHOLD );
    }

    /**
     * Getter for particlePctThreadhold
     * @return
     * Percentage of effective particles, below which we resample.
     */
    public double getParticlePctThreadhold()
    {
        return this.particlePctThreadhold;
    }

    /**
     * Setter for particlePctThreadhold
     * @param particlePctThreadhold
     * Percentage of effective particles, below which we resample. Must be
     * between 0.0, which never resamples, and 1.0, which resamples unless
     * all of the weights are equal.
     */
    public void setParticlePctThreadhold(
        double particlePctThreadhold)
    {
        ProbabilityUtil.assertIsProbability(particlePctThreadhold);
        this.particlePctThreadhold = particlePctThreadhold;
    }

    @Override
    public void update(
        DataDistribution<ParameterType> particles,
        ObservationType value)
    {
        if( particles.isEmpty() )
        {
            throw new IllegalArgumentException( "particles cannot be empty." );
        }

        // Resample the particles if there are too few effective ones.
        final double particlePct =
            this.computeEffectiveParticles(particles) / this.getNumParticles();
        final boolean resample = particlePct < this.getParticlePctThreadhold();
        final Collection<? extends ParameterType> previousParticles = resample
            ? particles.sample( this.random, this.numParticles )
            : particles.getDomain();

        // Weight the updated particles by the observation likelihood. The
        // weights are normalized in the log domain so that they do not all
        // underflow.
        final ArrayList<ParameterType> updatedParticles =
            new ArrayList<ParameterType>( previousParticles.size() );
        final double[] weights = new double[ previousParticles.size() ];
        int i = 0;
        for( ParameterType previousParticle : previousParticles )
        {
            final ParameterType updatedParticle =
                this.getUpdater().update( previousParticle );
            weights[i] = this.getUpdater().computeLogLikelihood(
                updatedParticle, value );
            if( !resample )
            {
                // Resampling already accounts for the previous weights.
                weights[i] += Math.log( particles.get(previousParticle) );
            }
            updatedParticles.add( updatedParticle );
            i++;
        }
        MathUtil.softmaxEquals( weights );

        // Add the normalized weights back into the PMF. Equal particles are
        // combined.
        particles.clear();
        for( i = 0; i < weights.length; i++ )
        {
            particles.increment( updatedParticles.get(i), weights[i] );
        }
    }

}
