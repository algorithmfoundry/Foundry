/*
 * File:                BinomialDistribution.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright August 19, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.statistics.distribution;

import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationType;
import gov.sandia.cognition.collection.IntegerSpan;
import gov.sandia.cognition.math.MathUtil;
import gov.sandia.cognition.math.ProbabilityUtil;
import gov.sandia.cognition.math.UnivariateStatisticsUtil;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.statistics.AbstractClosedFormIntegerDistribution;
import gov.sandia.cognition.statistics.AbstractIncrementalEstimator;
import gov.sandia.cognition.statistics.AbstractSufficientStatistic;
import gov.sandia.cognition.statistics.ClosedFormDiscreteUnivariateDistribution;
import gov.sandia.cognition.statistics.ClosedFormCumulativeDistributionFunction;
import gov.sandia.cognition.statistics.DistributionEstimator;
import gov.sandia.cognition.statistics.EstimableDistribution;
import gov.sandia.cognition.statistics.ProbabilityMassFunction;
import gov.sandia.cognition.statistics.ProbabilityMassFunctionUtil;
import gov.sandia.cognition.util.AbstractCloneableSerializable;
import gov.sandia.cognition.util.ArgumentChecker;
import java.util.Collection;
import java.util.Random;

/**
 * Binomial distribution, which is a collection of Bernoulli trials
 *
 * @author Kevin R. Dixon
 * @since  2.0
 *
 */
@PublicationReference(
    author="Wikipedia",
    title="Binomial distribution",
    type=PublicationType.WebPage,
    year=2009,
    url="http://en.wikipedia.org/wiki/Binomial_distribution"
)
public class BinomialDistribution
    extends AbstractClosedFormIntegerDistribution
    implements ClosedFormDiscreteUnivariateDistribution<Number>,
    EstimableDistribution<Number,BinomialDistribution>
{

    /**
     * Default p, {@value}.
     */
    public static final double DEFAULT_P = 0.5;

    /**
     * Default N, {@value}.
     */
    public static final int DEFAULT_N = 1;

    /**
     * Total number of experiments, must be greater than zero
     */
    private int N;

    /**
     * Probability of a positive outcome (Bernoulli probability), [0,1]
     */
    private double p;

    /**
     * Default constructor.
     */
    public BinomialDistribution()
    {
        this( DEFAULT_N, DEFAULT_P );
    }

    /**
     * Creates a new instance of BinomialDistribution
     * @param N
     * Total number of experiments, must be greater than zero
     * @param p
     * Probability of a positive outcome (Bernoulli probability), [0,1]
     */
    public BinomialDistribution(
        final int N,
        final double p )
    {
        this.setN( N );
        this.setP( p );
    }

    /**
     * Copy constructor
     * @param other BinomialDistribution to copy
     */
    public BinomialDistribution(
        final BinomialDistribution other  )
    {
        this( other.getN(), other.getP() );
    }

    @Override
    public BinomialDistribution clone()
    {
        return (BinomialDistribution) super.clone();
    }
    
    @Override
    public Double getMean()
    {
        return this.getMeanAsDouble();
    }
    
    public double getMeanAsDouble()
    {
        return this.N * this.p;
    }

    /**
     * Gets the variance of the distribution.  This is sometimes called
     * the second central moment by more pedantic people, which is equivalent
     * to the square of the standard deviation.
     * @return
     * Variance of the distribution.
     */
    @Override
    public double getVariance()
    {
        return this.N*this.p*(1.0-this.p);
    }
    
    @Override
    public void sampleInto(
        final Random random,
        final int sampleCount,
        final Collection<? super Number> output)
    {
        ProbabilityMassFunctionUtil.sampleInto(
            this.getProbabilityFunction(), random, sampleCount, output);
    }

    @Override
    public int sampleAsInt(
        final Random random)
    {
// TODO: See if there is a way to do this without any boxing.
        return ProbabilityMassFunctionUtil.sampleSingle(
            this.getProbabilityFunction(), random).intValue();
    }

    @Override
    public void sampleInto(
        final Random random,
        final int[] output,
        final int start,
        final int length)
    {
        ProbabilityMassFunctionUtil.sampleInto(
            this.getProbabilityFunction(), random, output, start, length);
    }
    
    @Override
    public Vector convertToVector()
    {
        return VectorFactory.getDefault().copyValues( this.getN(), this.getP() );
    }

    @Override
    public void convertFromVector(
        final Vector parameters )
    {
        ArgumentChecker.assertDimensionalityEquals("parameters", parameters, 2);
        this.setN( (int) parameters.getElement(0) );
        this.setP( parameters.getElement(1) );
    }

    /**
     * Getter for N
     * @return 
     * Total number of experiments, must be greater than zero
     */
    public int getN()
    {
        return this.N;
    }

    /**
     * Setter for N
     * @param N 
     * Total number of experiments, must be greater than zero
     */
    public void setN(
        final int N )
    {
        ArgumentChecker.assertIsPositive("N", N);
        this.N = N;
    }

    /**
     * Getter for p
     * @return 
     * Probability of a positive outcome (Bernoulli probability), [0,1]
     */
    public double getP()
    {
        return this.p;
    }

    /**
     * Setter for p
     * @param p 
     * Probability of a positive outcome (Bernoulli probability), [0,1]
     */
    public void setP(
        final double p )
    {
        ProbabilityUtil.assertIsProbability(p);
        this.p = p;
    }

    @Override
    public IntegerSpan getDomain()
    {
        return new IntegerSpan( 0, this.getN() );
    }

    @Override
    public int getDomainSize()
    {
        return this.getN() + 1;
    }

    @Override
    public BinomialDistribution.CDF getCDF()
    {
        return new BinomialDistribution.CDF( this );
    }

    @Override
    public BinomialDistribution.PMF getProbabilityFunction()
    {
        return new BinomialDistribution.PMF( this );
    }

    @Override
    public Integer getMinSupport()
    {
        return 0;
    }

    @Override
    public Integer getMaxSupport()
    {
        return this.getN();
    }

    @Override
    public BinomialDistribution.MaximumLikelihoodEstimator getEstimator()
    {
        return new BinomialDistribution.MaximumLikelihoodEstimator();
    }

    /**
     * The Probability Mass Function of a binomial distribution.
     */
    public static class PMF
        extends BinomialDistribution
        implements ProbabilityMassFunction<Number>
    {

        /**
         * Default constructor.
         */
        public PMF()
        {
            super();
        }

        /**
         * Creates a new instance of PMF
         * @param N
         * Total number of experiments, must be greater than zero
         * @param p
         * Probability of a positive outcome (Bernoulli probability), [0,1]
         */
        public PMF(
            final int N,
            final double p )
        {
            super( N, p );
        }

        /**
         * Copy constructor
         * @param other BinomialDistribution to copy
         */
        public PMF(
            final BinomialDistribution other )
        {
            super( other );
        }
    
        /**
         * Returns the binomial PMF for the parameters N, k, p, which is the
         * probability of exactly k successes in N experiments with expected
         * per-trial success probability (Bernoulli) p
         * @param input
         * Number of successes
         * @return
         * Probability of exactly input successes in N experiments with expected
         * per-trial success probability (Bernoulli) p
         */
        @Override
        public Double evaluate(
            final Number input )
        {
            return evaluate( this.getN(), input.intValue(), this.getP() );
        }

        /**
         * Returns the binomial CDF for the parameters N, k, p, which is the
         * probability of exactly k successes in N experiments with expected
         * per-trial success probability (Bernoulli) p
         * @param N
         * Total number of experiments
         * @param k
         * Total number of successes
         * @param p
         * Expected probability of success, Bernoulli parameter
         * @return
         * Probability of exactly k successes in N experiments with expected
         * per-trial success probability (Bernoulli) p
         */
        public static double evaluate(
            final int N,
            final int k,
            final double p )
        {
            if (k < 0)
            {
                return 0.0;
            }
            else if (k > N)
            {
                return 0.0;
            }
            else
            {
                return Math.exp(logEvaluate(N, k, p));
            }
        }

        @Override
        public double logEvaluate(
            final Number input)
        {
            return logEvaluate( this.getN(), input.intValue(), this.getP() );
        }

        /**
         * Computes the natural logarithm of the PMF.
         * @param N
         * Total number of experiments
         * @param k
         * Total number of successes
         * @param p
         * Expected probability of success, Bernoulli parameter
         * @return
         * Computes the natural logarithm of the PMF.
         */
        public static double logEvaluate(
            final int N,
            final int k,
            final double p )
        {
            if (k < 0)
            {
                return Math.log(0.0);
            }
            else if (k > N)
            {
                return Math.log(0.0);
            }
            else
            {
                double n1 = MathUtil.logBinomialCoefficient(N, k);
                double n2 = (k==0) ? 0.0 : (k * Math.log(p));
                double n3 = ((N-k)==0) ? 0.0 : ((N-k) * MathUtil.log1Plus(-p));
                return n1+n2+n3;
            }
        }

        @Override
        public double getEntropy()
        {
            return ProbabilityMassFunctionUtil.getEntropy( this );
        }

        @Override
        public BinomialDistribution.PMF getProbabilityFunction()
        {
            return this;
        }
        
    }    
    
    /**
     * CDF of the Binomial distribution, which is the probability of getting
     * up to "x" successes in "N" trials with a Bernoulli probability of "p"
     */
    public static class CDF
        extends BinomialDistribution
        implements ClosedFormCumulativeDistributionFunction<Number>
    {

        /**
         * Default constructor.
         */
        public CDF()
        {
            super();
        }

        /**
         * Creates a new instance of BinomialDistribution
         * @param N
         * Total number of experiments, must be greater than zero
         * @param p
         * Probability of a positive outcome (Bernoulli probability), [0,1]
         */
        public CDF(
            final int N,
            final double p )
        {
            super( N, p );
        }
        
        /**
         * Creates a new instance of CDF
         * @param other Underlying Binomial PMF to use
         */
        public CDF(
            final BinomialDistribution other  )
        {
            super( other );
        }

        @Override
        public Double evaluate(
            final Number input )
        {
            int k = (int) Math.floor(input.doubleValue());
            return evaluate( this.getN(), k, this.getP() );
        }

        /**
         * Evaluates the CDF for integer values of x, N, and double p
         * @param k Number of successful trials
         * @param N
         * Total number of possibilities in the distribution
         * @param p 
         * Bernoulli probability of a positive experiment outcome
         * @return 
         * Value of the Binomial CDF(N,n,p)
         */
        public static double evaluate(
            final int N,
            final int k,
            final double p )
        {

            double retval;

            if (k < 0)
            {
                retval = 0.0;
            }
            else if (k >= N)
            {
                retval = 1.0;
            }
            else
            {
                retval = 1.0 - MathUtil.regularizedIncompleteBetaFunction(
                    k + 1, N - k, p );
            }
            
            return retval;

        }

        @Override
        public CDF getCDF()
        {
            return this;
        }

    }

    /**
     * Maximum likelihood estimator of the distribution
     */
    public static class MaximumLikelihoodEstimator
        extends AbstractCloneableSerializable
        implements DistributionEstimator<Number,BinomialDistribution>
    {

        /**
         * Default constructor
         */
        public MaximumLikelihoodEstimator()
        {
        }

        @Override
        public BinomialDistribution.PMF learn(
            final Collection<? extends Number> data )
        {
            double r = UnivariateStatisticsUtil.computeMaximum(data);
//            int N = (int) Math.ceil( r );
            int N = (int) Math.ceil( r + 1.0/data.size() );
            double psum = 0.0;
            for( Number value : data )
            {
                double p = value.doubleValue() / N;
                psum += p;
            }
            double phat = psum/data.size();
            return new BinomialDistribution.PMF( N, phat );
        }

    }

    /**
     * Sufficient statistics for a binomial distribution with a known number of
     * trials (N). They are the number of values and their sum. The estimated
     * probability is the fraction of all of the trials that had a positive
     * outcome, which is its maximum likelihood.
     *
     * @since   4.1.0
     */
    public static class SufficientStatistic
        extends AbstractSufficientStatistic<Number, BinomialDistribution>
    {

        /** The number of trials behind each value. */
        protected int numTrials;

        /** The number of positive outcomes, which is the sum of the values. */
        protected long successCount;

        /**
         * Creates a new, empty {@link SufficientStatistic}.
         *
         * @param   numTrials
         *      The number of trials behind each value. Must be positive.
         */
        public SufficientStatistic(
            final int numTrials)
        {
            super();

            ArgumentChecker.assertIsPositive("numTrials", numTrials);
            this.numTrials = numTrials;
            this.successCount = 0;
        }

        @Override
        public SufficientStatistic clone()
        {
            return (SufficientStatistic) super.clone();
        }

        /**
         * Adds a value to the sufficient statistics.
         *
         * @param   value
         *      The number of positive outcomes. Must be an integer from 0 to
         *      the number of trials.
         */
        @Override
        public void update(
            final Number value)
        {
            final double number = value.doubleValue();
            ArgumentChecker.assertIsInRangeInclusive(
                "value", number, 0.0, this.numTrials);
            if (number != Math.rint(number))
            {
                throw new IllegalArgumentException(
                    "value must be an integer (was " + value + ").");
            }

            this.count++;
            this.successCount += (long) number;
        }

        @Override
        public BinomialDistribution.PMF create()
        {
            final BinomialDistribution.PMF result =
                new BinomialDistribution.PMF();
            this.create(result);
            return result;
        }

        @Override
        public void create(
            final BinomialDistribution distribution)
        {
            distribution.setN(this.getNumTrials());
            distribution.setP(this.getP());
        }

        /**
         * Gets the number of trials behind each value.
         *
         * @return
         *      The number of trials. Must be positive.
         */
        public int getNumTrials()
        {
            return this.numTrials;
        }

        /**
         * Gets the number of positive outcomes, which is the sum of the values.
         *
         * @return
         *      The number of positive outcomes.
         */
        public long getSuccessCount()
        {
            return this.successCount;
        }

        /**
         * Gets the maximum likelihood estimate of the probability of a positive
         * outcome.
         *
         * @return
         *      The fraction of the trials that had a positive outcome. If
         *      there are no values, {@link BinomialDistribution#DEFAULT_P}.
         */
        public double getP()
        {
            return this.count == 0 ? DEFAULT_P
                : (double) this.successCount / this.count / this.numTrials;
        }

    }

    /**
     * Estimates a binomial distribution incrementally, one value at a time. The
     * number of trials (N) must be given, because the values alone say little
     * about it. {@link MaximumLikelihoodEstimator} guesses it as one more
     * than the largest value, which is usually too low when p is small.
     *
     * @since   4.1.0
     */
    public static class IncrementalEstimator
        extends AbstractIncrementalEstimator<Number, BinomialDistribution, BinomialDistribution.SufficientStatistic>
    {

        /** The number of trials behind each value. */
        protected int numTrials;

        /**
         * Creates a new {@link IncrementalEstimator}.
         *
         * @param   numTrials
         *      The number of trials behind each value. Must be positive.
         */
        public IncrementalEstimator(
            final int numTrials)
        {
            super();

            this.setNumTrials(numTrials);
        }

        @Override
        public BinomialDistribution.SufficientStatistic createInitialLearnedObject()
        {
            return new BinomialDistribution.SufficientStatistic(
                this.getNumTrials());
        }

        /**
         * Gets the number of trials behind each value.
         *
         * @return
         *      The number of trials. Must be positive.
         */
        public int getNumTrials()
        {
            return this.numTrials;
        }

        /**
         * Sets the number of trials behind each value.
         *
         * @param   numTrials
         *      The number of trials. Must be positive.
         */
        public void setNumTrials(
            final int numTrials)
        {
            ArgumentChecker.assertIsPositive("numTrials", numTrials);
            this.numTrials = numTrials;
        }

    }

}
