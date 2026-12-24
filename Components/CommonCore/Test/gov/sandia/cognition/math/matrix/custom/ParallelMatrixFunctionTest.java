/*
 * File:            ParallelMatrixFunctionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix.custom;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for class {@link ParallelMatrixFunction}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class ParallelMatrixFunctionTest
    extends Object
{

    /**
     * Creates a new test.
     */
    public ParallelMatrixFunctionTest()
    {
        super();
    }

    /**
     * Tests that an exception from one piece reaches the caller.
     */
    @Test
    public void testSolveFailure()
    {
        final IllegalStateException failure = new IllegalStateException();
        final ParallelMatrixFunction.Factory<Object, Object, double[]> factory =
            (Object input1, Object input2, double[] output, int minRow, int maxRow) ->
                new ParallelMatrixFunction<Object, Object, double[]>(
                    input1, input2, output, minRow, maxRow)
                {
                    @Override
                    public Integer call()
                    {
                        if (this.maxRow == this.output.length)
                        {
                            throw failure;
                        }
                        return 0;
                    }
                };

        boolean exceptionThrown = false;
        try
        {
            ParallelMatrixFunction.solve(null, null, new double[4], 4, 2, 4, factory);
        }
        catch (RuntimeException e)
        {
            exceptionThrown = true;
            assertSame(failure, e.getCause().getCause());
        }
        finally
        {
            assertTrue(exceptionThrown);
        }
    }

}
