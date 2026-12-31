/*
 * File:                Metric.java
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

package gov.sandia.cognition.math;

import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationType;

/**
 * A metric is a non-negative function that satisfies the following properties
 *
 *     g(x, y) + g(y, z) >= g(x, z)
 *               g(x, y) == g(y, x)
 *               g(x, x) == 0.
 * In other words, a metric is a semimetric that obeys the triangle inequality.
 *
 * @param <EvaluatedType> Class of objects that this metric can evaluate
 * @author Justin Basilico
 * @author Kevin R. Dixon
 * @since  1.0
 */
@PublicationReference(
    author="Wikipedia",
    title="Metric (mathematics)",
    type=PublicationType.WebPage,
    year=2009,
    url="http://en.wikipedia.org/wiki/Metric_(mathematics)"
)
@FunctionalInterface
public interface Metric<EvaluatedType>
    extends Semimetric<EvaluatedType>
{
}
