/*
 * File:            NativeBlasHandlerTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry Common Core
 * 
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.math.matrix.custom;

import com.github.fommil.netlib.BLAS;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for class {@link NativeBlasHandler}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class NativeBlasHandlerTest
{

    /**
     * Creates a new test.
     */
    public NativeBlasHandlerTest()
    {
        super();
    }

    /**
     * Test of blasAvailable method, of class NativeBlasHandler.
     */
    @Test
    public void testBlasAvailable()
    {
        assertTrue(NativeBlasHandler.blasAvailable());
    }

    /**
     * Test of nativeBlasAvailable method, of class NativeBlasHandler.
     */
    @Test
    public void testNativeBlasAvailable()
    {
        // It should agree with the implementation netlib-java picked, whichever
        // one that is on this machine.
        final String className = BLAS.getInstance().getClass().getName();
        assertEquals(NativeBlasHandler.isNativeBlasClassName(className),
            NativeBlasHandler.nativeBlasAvailable());

        // The build picks netlib-java's BLAS for the tests: pure Java by
        // default, or native when testing native BLAS. netlib-java falls back
        // to pure Java if the native library fails to load, so check that it
        // did not.
        final String requested = System.getProperty(
            "com.github.fommil.netlib.BLAS");
        if ("com.github.fommil.netlib.F2jBLAS".equals(requested))
        {
            assertFalse(NativeBlasHandler.nativeBlasAvailable());
        }
        else if (NativeBlasHandler.isNativeBlasClassName(requested))
        {
            assertEquals(requested, className);
            assertTrue(NativeBlasHandler.nativeBlasAvailable());
        }
    }

    /**
     * Test of isNativeBlasClassName method, of class NativeBlasHandler.
     */
    @Test
    public void testIsNativeBlasClassName()
    {
        assertTrue(NativeBlasHandler.isNativeBlasClassName(
            "com.github.fommil.netlib.NativeSystemBLAS"));
        assertTrue(NativeBlasHandler.isNativeBlasClassName(
            "com.github.fommil.netlib.NativeRefBLAS"));
        assertTrue(NativeBlasHandler.isNativeBlasClassName(
            "com.github.fommil.netlib.NativeBLAS"));

        assertFalse(NativeBlasHandler.isNativeBlasClassName(
            "com.github.fommil.netlib.F2jBLAS"));
        assertFalse(NativeBlasHandler.isNativeBlasClassName(""));
        assertFalse(NativeBlasHandler.isNativeBlasClassName(null));
    }

    /**
     * Test of setToNativeBlas and setToJBlas, of class NativeBlasHandler. They
     * should not change which implementation netlib-java uses.
     */
    @Test
    @SuppressWarnings("deprecation")
    public void testSetBlasHasNoEffect()
    {
        final BLAS before = BLAS.getInstance();
        final NativeBlasHandler instance = new NativeBlasHandler();
        instance.setToNativeBlas();
        assertSame(before, BLAS.getInstance());
        instance.setToJBlas();
        assertSame(before, BLAS.getInstance());
    }

}
