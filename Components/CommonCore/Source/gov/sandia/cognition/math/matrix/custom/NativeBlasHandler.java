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
 * BLAS package or the jBLAS package. This code was begun from an example found
 * at http://www.jeshua.me/content/code/NetlibTest.java but modified for our
 * purposes.
 * <p>
 * netlib-java itself chooses between native BLAS and its pure Java BLAS when
 * it first loads, and {@link BLAS#getInstance()} returns that choice. It can be
 * controlled with the {@code com.github.fommil.netlib.BLAS} system property.
 * This class used to reach into netlib-java's static fields through
 * reflection, which did not change that choice and fails on Java 12 and later,
 * so the methods that set the BLAS implementation no longer do anything.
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
        super();
    }

    /**
     * Returns true if BLAS is available in any form. This should always return
     * true because we've included JBLAS.
     *
     * @return true if BLAS is available in any form.
     */
    public static boolean blasAvailable()
    {
        return (BLAS.getInstance() != null);
    }

    /**
     * Returns true if a native version of BLAS was found.
     *
     * @return true if a native version of BLAS was found
     */
    public static boolean nativeBlasAvailable()
    {
        return (BLAS.getInstance() != null)
            && "com.github.fommil.netlib.NativeBLAS".equals(
            BLAS.getInstance().getClass().getName());
    }

    /**
     * Has no effect: netlib-java uses native BLAS automatically when it is
     * available. Kept for compatibility.
     */
    final public void setToNativeBlas()
    {
        // Nothing to do: see the class documentation.
    }

    /**
     * Has no effect: netlib-java chooses its BLAS implementation when it
     * loads. Kept for compatibility.
     */
    final public void setToJBlas()
    {
        // Nothing to do: see the class documentation.
    }

}
