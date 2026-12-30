/*
 * File:            BaseMatrixTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix.custom;

import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import gov.sandia.cognition.math.matrix.mtj.DenseVectorFactoryMTJ;
import gov.sandia.cognition.math.matrix.mtj.SparseVectorFactoryMTJ;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class BaseMatrix.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class BaseMatrixTest
{

    /**
     * Creates a new test.
     */
    public BaseMatrixTest()
    {
        super();
    }

    /**
     * Tests preTimes with vectors from both packages.
     */
    @Test
    public void testPreTimes()
    {
        final double[][] values =
            {{1.0, 2.0, 0.0}, {5.0, 0.0, 6.0}, {0.0, 4.0, 4.0}};
        final double[] vector = {2.0, 0.0, -3.0};
        final double[] expected = {2.0, -8.0, -12.0};
        for (final BaseMatrix matrix : Arrays.asList(
            new CustomDenseMatrixFactory().copyArray(values),
            new CustomSparseMatrixFactory().copyArray(values)))
        {
            for (final VectorFactory<?> factory : Arrays.asList(
                DenseVectorFactoryMTJ.INSTANCE,
                SparseVectorFactoryMTJ.INSTANCE,
                new CustomDenseVectorFactory(),
                new CustomSparseVectorFactory()))
            {
                final Vector actual =
                    matrix.preTimes(factory.copyArray(vector));
                assertArrayEquals(expected, actual.toArray(), 0.0);
            }
        }
    }

}
