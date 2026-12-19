/*
 * File:                EvaluatedGenome.java
 * Authors:             Justin Basilico and Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright February 21, 2006, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.learning.algorithm.genetic;

import gov.sandia.cognition.util.Pair;
import java.io.Serializable;

/**
 * The EvaluatedGenome class wraps together a Genome and its cost score.
 *
 * @param <GenomeType> Type of genome used to represent a single element in the
 * genetic population, such as a Vector, for example.
 * @author Justin Basilico
 * @author Kevin R. Dixon
 * @since  1.0
 */
public class EvaluatedGenome<GenomeType>
    extends java.lang.Object
    implements Pair<GenomeType, Double>, Serializable
{
    /** The genome that was evaluated. */
    private GenomeType genome = null;
    
    /** The cost associated with a Genome. */
    private double cost = 0.0;
    
    /**
     * Creates a new instance of EvaluatedGenome.
     *
     * @param genome The genome.
     * @param cost The cost associated with the genome.
     */
    public EvaluatedGenome(
        double cost,
        GenomeType genome)
    {
        super();
        
        this.setGenome(genome);
        this.setCost(cost);
    }
    
    /**
     * Gets the genome.
     *
     * @return The genome.
     */
    public GenomeType getGenome()
    {
        return this.genome;
    }
    
    /**
     * Gets the cost of the genome.
     *
     * @return The cost.
     */
    public double getCost()
    {
        return this.cost;
    }

    /**
     * Sets the genome.
     *
     * @param genome The new genome.
     */
    public void setGenome(
        GenomeType genome)
    {
        this.genome = genome;
    }
    
    /**
     * Sets the cost of the genome.
     *
     * @param cost The new cost.
     */
    public void setCost(
        double cost)
    {
        this.cost = cost;
    }

    /**
     * The first entry in the pair is the genome.
     * 
     * @return The genome.
     */
    public GenomeType getFirst()
    {
        return this.getGenome();
    }

    /**
     * The second entry in the pair is the cost.
     * 
     * @return The cost.
     */
    public Double getSecond()
    {
        return this.getCost();
    }
}
