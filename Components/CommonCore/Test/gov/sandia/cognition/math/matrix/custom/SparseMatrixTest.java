/*
 * File:            SparseMatrixTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix.custom;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link SparseMatrix}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class SparseMatrixTest
{

    /**
     * Creates a new test.
     */
    public SparseMatrixTest()
    {
        super();
    }

    /**
     * Test of compact method, of class SparseMatrix.
     */
    @Test
    public void testCompact()
    {
        // The first, a middle, and the last row end up empty.
        final double[][] values =
        {
            {1.0, 0.0, 1.0},
            {0.0, 2.0, 1.0},
            {0.0, 0.0, 0.0},
            {1.0, Double.NaN, 3.0},
            {1.0, 1.0, 1.0}
        };
        final SparseMatrix m = new SparseMatrix(5, 3);
        for (int i = 0; i < 5; i++)
        {
            for (int j = 0; j < 3; j++)
            {
                m.set(i, j, values[i][j]);
            }
        }
        m.compress();
        final int entryCount = m.values.length;
        for (int k = 0; k < entryCount; k++)
        {
            if (m.values[k] == 1.0)
            {
                m.values[k] = 0.0;
            }
        }
        assertEquals(10, entryCount);

        // Compacting again changes nothing.
        for (int repeat = 0; repeat < 2; repeat++)
        {
            m.compact();
            assertTrue(m.isCompressed());
            assertEquals(3, m.values.length);
            assertEquals(3, m.getEntryCount());
            for (int i = 0; i < 5; i++)
            {
                for (int j = 0; j < 3; j++)
                {
                    final double value = values[i][j];
                    assertEquals(value == 1.0 ? 0.0 : value, m.get(i, j), 0.0);
                }
            }
        }

        // It can still be changed.
        m.set(4, 0, 5.0);
        m.compact();
        assertEquals(4, m.getEntryCount());
        assertEquals(5.0, m.get(4, 0), 0.0);

        // There is nothing to remove.
        final SparseMatrix empty = new SparseMatrix(2, 2);
        empty.compact();
        assertEquals(0, empty.getEntryCount());
    }

}
