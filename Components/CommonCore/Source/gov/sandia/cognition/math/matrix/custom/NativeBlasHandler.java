/*
 * File:                NativeBlasHandler.java
 * Authors:             Jeremy D. Wendt
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 *
 * Copyright 2015, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 */

package gov.sandia.cognition.math.matrix.custom;

import com.github.fommil.netlib.BLAS;
import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationType;

/**
 * This class provides a uniform interface between working with a native-coded
 * BLAS package or netlib-java's pure Java BLAS package. This code was begun
 * from an example found at http://www.jeshua.me/content/code/NetlibTest.java
 * but modified for our purposes.
 * <p>
 * netlib-java itself chooses between native BLAS and its pure Java BLAS when
 * it first loads, and {@link BLAS#getInstance()} returns that choice. It can be
 * controlled with the {@code com.github.fommil.netlib.BLAS} system property.
 * This class used to reach into netlib-java's static fields through
 * reflection, which did not change that choice and fails on Java 12 and later,
 * so the methods that set the BLAS implementation no longer do anything and
 * are deprecated.
 *
 * @author Jeremy D. Wendt
 * @since   3.4.3
 */
@PublicationReference(author = "Jeshua",
    title = "Netlib and Java",
    type = PublicationType.WebPage,
    year = 2013,
    url = "http://www.jeshua.me/content/code/NetlibTest.java")
public class NativeBlasHandler
{

    /**
     * Creates a new {@code NativeBlasHandler}.
     */
    public NativeBlasHandler()
    {
        // Nothing to set up: netlib-java chooses its BLAS when it loads.
    }

    /**
     * Returns true if BLAS is available in any form. This should always return
     * true because netlib-java includes a pure Java BLAS.
     *
     * @return true if BLAS is available in any form.
     */
    public static boolean blasAvailable()
    {
        return (BLAS.getInstance() != null);
    }

    /**
     * Returns true if netlib-java is using a native version of BLAS.
     *
     * @return true if a native version of BLAS was found
     */
    public static boolean nativeBlasAvailable()
    {
        final BLAS blas = BLAS.getInstance();
        return (blas != null) && isNativeBlasClassName(blas.getClass().getName());
    }

    /**
     * Returns true if the given class name is one of netlib-java's native BLAS
     * implementations. netlib-java 1.1 has two: {@code NativeSystemBLAS}, which
     * uses the system's BLAS library, and {@code NativeRefBLAS}, which uses the
     * reference BLAS bundled with netlib-java. {@code NativeBLAS} is the name
     * this class used to check for, and is kept in case an older netlib-java
     * is used.
     *
     * @param   className
     *      The fully qualified class name to check.
     * @return
     *      True if the class name is a native netlib-java BLAS implementation.
     */
    static boolean isNativeBlasClassName(
        final String className)
    {
        return "com.github.fommil.netlib.NativeSystemBLAS".equals(className)
            || "com.github.fommil.netlib.NativeRefBLAS".equals(className)
            || "com.github.fommil.netlib.NativeBLAS".equals(className);
    }

    /**
     * Has no effect: netlib-java uses native BLAS automatically when it is
     * available. Kept for compatibility.
     *
     * @deprecated  Since 4.1.0. netlib-java chooses its BLAS implementation
     *      itself; use the {@code com.github.fommil.netlib.BLAS} system
     *      property to control it.
     */
    @Deprecated
    final public void setToNativeBlas()
    {
        // Nothing to do: see the class documentation.
    }

    /**
     * Has no effect: netlib-java chooses its BLAS implementation when it
     * loads. Kept for compatibility.
     *
     * @deprecated  Since 4.1.0. netlib-java chooses its BLAS implementation
     *      itself; use the {@code com.github.fommil.netlib.BLAS} system
     *      property to control it.
     */
    @Deprecated
    final public void setToJBlas()
    {
        // Nothing to do: see the class documentation.
    }

}
