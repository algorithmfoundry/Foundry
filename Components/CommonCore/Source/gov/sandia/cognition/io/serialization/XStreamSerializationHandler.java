/*
 * File:                XStreamSerializationHandler.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright September 23, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 * See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.io.serialization;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import gov.sandia.cognition.util.ArgumentChecker;
import java.io.IOException;
import java.io.Reader;
import java.io.Serializable;
import java.io.Writer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Serializes objects to and from XML using the XStream library.
 * <BR><BR>
 * Reading XML can create objects of any class XStream is allowed to create,
 * so reading XML from an untrusted source can be used to attack a program.
 * Because of this, the default configuration only allows the classes listed
 * by {@link #DEFAULT_ALLOWED_TYPE_WILDCARDS} (the Foundry and the matrix
 * library it uses, every class in those packages, now or later) plus the
 * standard Java types XStream allows by default, such as primitives,
 * strings, arrays, collections and maps. Reading any
 * other class fails with a {@code ForbiddenClassException}. It also refuses
 * {@code Constructor} and {@code Method} objects where the XML names them,
 * which XStream otherwise allows, since with one of those XML could make an
 * object run any constructor or method it names. XStream does not check a
 * field declared with one of those types, so a class that keeps one should
 * make the field {@code transient}, as {@code ConstructorBasedFactory} does.
 * A {@code Class} is still allowed, so XML can still make a
 * {@code DefaultFactory} create any class that has a constructor without
 * arguments.
 * <BR><BR>
 * This makes reading XML safer, but it does not make reading any XML safe:
 * the default configuration is meant for reading saved Foundry objects from
 * trusted or controlled sources.
 * <BR><BR>
 * To read your own classes, create a handler with its own {@code XStream}
 * object, starting from {@link #createDefaultXStream()}, and allow them on
 * it:
 * <pre>{@code
 * final XStream xstream = XStreamSerializationHandler.createDefaultXStream();
 * xstream.allowTypesByWildcard(new String[] { "com.example.**" });
 * final XStreamSerializationHandler handler =
 *     new XStreamSerializationHandler(xstream);
 * }</pre>
 * That way, the types you allow do not change what other code using the
 * default handler can read. The default handler, from {@link #getDefault()},
 * is shared by all of a program's code, including the static methods of
 * {@link gov.sandia.cognition.io.XStreamSerializationHandler}. A program
 * that uses those methods can allow its types on
 * {@code getDefault().getXStream()} instead, once, when it starts. Allow
 * types before a handler reads anything: an {@code XStream} object remembers
 * the classes it has refused, so allowing one afterwards has no effect, and
 * it should not be reconfigured while another thread uses it.
 * <BR><BR>
 * Lambdas and method references are not saved. An object that holds one is
 * written with {@code null} in its place, without an error, unless it was cast
 * to {@code Serializable}. To save a model, give it a class, such as a
 * {@code Kernel} implementation, instead.
 * <BR><BR>
 * On Java 17 and later, XStream can only read and write some JDK classes,
 * such as {@code TreeMap} and {@code Random}, if the Java program is started
 * with arguments that open those JDK packages to it:
 * {@code --add-opens java.base/java.util=ALL-UNNAMED --add-opens
 * java.base/java.lang=ALL-UNNAMED}. Without them, those classes fail with a
 * {@code ConversionException} or {@code ExceptionInInitializerError}.
 * 
 * @author  Justin Basilico
 * @since   3.0
 */
public class XStreamSerializationHandler
    extends AbstractTextSerializationHandler<Serializable>
{

    /**
     * The wildcards of the classes the default configuration allows XStream
     * to read, in addition to the standard Java types XStream allows by
     * default. They are the Foundry's own classes and the classes of the MTJ
     * matrix library it uses.
     *
     * They cannot be changed, since they are part of the default security
     * configuration.
     *
     * @since   4.1.0
     */
    public static final List<String> DEFAULT_ALLOWED_TYPE_WILDCARDS =
        Collections.unmodifiableList(Arrays.asList(
            "gov.sandia.cognition.**",
            "no.uib.cipr.matrix.**"));

    /** The default instance. Is only initialized when it is needed. */
    private static XStreamSerializationHandler DEFAULT;

    /**
     * Gets the default instance {@code XStreamSerializationHandler}.
     *
     * @return
     *      The default instance.
     */
    public static XStreamSerializationHandler getDefault()
    {
        // We use lazy initialization so that we don't pollute memory lots of
        // statics.
        synchronized (XStreamSerializationHandler.class)
        {
            if (DEFAULT == null)
            {
                DEFAULT = new XStreamSerializationHandler();
            }
        }

        return DEFAULT;
    }

    /** The configured XStream object to use. */
    protected transient XStream xstream;

    /**
     * Creates a new {@code XStreamSerializationHandler} using a default
     * {@code XStream} object underneath, from
     * {@link #createDefaultXStream()}.
     */
    public XStreamSerializationHandler()
    {
        this(createDefaultXStream());
    }

    /**
     * Creates a new {@code XStreamSerializationHandler} with the given
     * {@code XStream} configuration.
     *
     * @param   xstream
     *      The XStream configuration to use. Cannot be null.
     */
    public XStreamSerializationHandler(
        final XStream xstream)
    {
        super();

        ArgumentChecker.assertIsNotNull("xstream", xstream);

        this.xstream = xstream;
    }

    /**
     * Creates a new {@code XStream} object with the default configuration.
     * It writes XML using the StAX driver and can only read the classes
     * allowed by {@link #addDefaultPermissions(XStream)}. Allow more types
     * on it before using it if needed.
     *
     * @return
     *      A new {@code XStream} object with the default configuration.
     * @since   4.1.0
     */
    public static XStream createDefaultXStream()
    {
        final XStream result = new XStream(new StaxDriver());
        addDefaultPermissions(result);
        return result;
    }

    /**
     * Adds the default type permissions to the given {@code XStream} object:
     * it allows the classes in {@link #DEFAULT_ALLOWED_TYPE_WILDCARDS} and
     * refuses {@code Constructor} and {@code Method} objects. A new
     * {@code XStream} object already allows standard Java types such as
     * primitives, strings, arrays, collections and maps.
     *
     * @param   xstream
     *      The {@code XStream} object to add the permissions to. Cannot be
     *      null.
     * @since   4.1.0
     */
    public static void addDefaultPermissions(
        final XStream xstream)
    {
        // A new XStream object already allows XStream's default list of
        // standard types, so only the Foundry's types need adding.
        xstream.allowTypesByWildcard(DEFAULT_ALLOWED_TYPE_WILDCARDS.toArray(
            new String[DEFAULT_ALLOWED_TYPE_WILDCARDS.size()]));

        // That list includes constructors and methods, which would let XML
        // put code to run into an allowed object, so refuse them. The rule
        // added last wins. XStream only checks types the XML names, so a
        // field declared as one of these types has to be transient instead.
        xstream.denyTypes(new Class<?>[] { Constructor.class, Method.class });
    }

    @Override
    public void writeObject(
        final Writer writer,
        final Serializable object)
        throws IOException
    {
        this.xstream.toXML(object, writer);
    }

    @Override
    public Object readObject(
        final Reader reader)
        throws IOException
    {
        // Close the reader since when XStream has read an object it will have
        // read until the end of a stream, and close it too when reading
        // fails, such as for a class that is not allowed.
        try (Reader input = reader)
        {
            return this.xstream.fromXML(input);
        }
    }

    /**
     * Gets the {@code XStream} object the handler uses. Use it to change the
     * configuration, for example to allow more types to be read. Change it
     * before the handler reads anything: XStream remembers the classes it has
     * refused, so allowing one afterwards has no effect.
     *
     * @return
     *      The {@code XStream} object the handler uses.
     * @since   4.1.0
     */
    public XStream getXStream()
    {
        return this.xstream;
    }

}
