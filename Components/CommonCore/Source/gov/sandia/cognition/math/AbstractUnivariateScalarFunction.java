/*
 * File:                AbstractScalarFunction.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright November 1, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 */

package gov.sandia.cognition.math;


/**
 * Abstract implementation of ScalarFunction where the evaluate(Double) method
 * calls back into the evaluate(double) method.
 *
 * @author Kevin R. Dixon
 * @since  2.0
 */
public abstract class AbstractUnivariateScalarFunction
    extends AbstractScalarFunction<Double>
    implements UnivariateScalarFunction
{
    
    /**
     * Creates a new {@code AbstractUnivariateScalarFunction}.
     */
    public AbstractUnivariateScalarFunction()
    {
        super();
    }

}
