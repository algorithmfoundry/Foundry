/*
 * File:                XStreamSerializationHandlerTest.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Foundry
 * 
 * Copyright October 16, 2009, Sandia Corporation.
 * Under the terms of Contract DE-AC04-94AL85000, there is a non-exclusive 
 * license for use of this work by or on behalf of the U.S. Government. Export 
 * of this program may require a license from the United States Government. 
 * See CopyrightHistory.txt for complete details.
 * 
 */

package gov.sandia.cognition.io.serialization;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import com.thoughtworks.xstream.security.ForbiddenClassException;
import gov.sandia.cognition.factory.ConstructorBasedFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.VectorFactory;
import java.io.Serializable;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import static org.junit.Assert.assertThrows;

/**
 * Unit tests for class XStreamSerializationHandler.
 *
 * @author  Justin Basilico
 * @since   3.0
 */
public class XStreamSerializationHandlerTest
    extends TextSerializationHandlerTestHarness<Serializable>
{

    /**
     * XML that would create a {@code ProcessBuilder}, a class used to attack
     * programs that read untrusted XML.
     */
    public static final String PROCESS_BUILDER_XML =
        "<java.lang.ProcessBuilder><command><string>echo</string></command>"
        + "</java.lang.ProcessBuilder>";

    /** Random number generator. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     *
     * @param   testName The test name.
     */
    public XStreamSerializationHandlerTest(
        String testName)
    {
        super(testName);
    }

    @Override
    public XStreamSerializationHandler createInstance()
    {
        return new XStreamSerializationHandler();
    }

    @Override
    public List<Serializable> createTestObjectList()
    {
        return createSerializableTestObjectList(this.random);
    }

    /**
     * Test of constructors of class XStreamSerializationHandler.
     */
    public void testConstructors()
    {
        XStreamSerializationHandler instance =
            new XStreamSerializationHandler();
        assertNotNull(instance);

        assertNotNull(instance.getXStream());

        XStream xstream = new XStream(new StaxDriver());
        instance = new XStreamSerializationHandler(xstream);
        assertNotNull(instance);
        assertSame(xstream, instance.getXStream());
    }

    /**
     * Tests the constants.
     */
    public void testConstants()
    {
        assertEquals(Arrays.asList("gov.sandia.cognition.**",
            "no.uib.cipr.matrix.**"),
            XStreamSerializationHandler.DEFAULT_ALLOWED_TYPE_WILDCARDS);

        // The wildcards cannot be changed.
        boolean exceptionThrown = false;
        try
        {
            XStreamSerializationHandler.DEFAULT_ALLOWED_TYPE_WILDCARDS.set(
                0, "**");
        }
        catch (UnsupportedOperationException e)
        {
            exceptionThrown = true;
        }
        finally
        {
            assertTrue(exceptionThrown);
        }
    }

    /**
     * Tests createDefaultXStream.
     */
    public void testCreateDefaultXStream()
    {
        final XStream result = XStreamSerializationHandler.createDefaultXStream();
        assertNotNull(result);
        assertNotSame(result, XStreamSerializationHandler.createDefaultXStream());

        // Foundry classes can be read.
        final Vector vector = VectorFactory.getSparseDefault().copyValues(
            1.0, 0.0, 3.0);
        assertEquals(vector, result.fromXML(result.toXML(vector)));

        // Classes that are not allowed cannot be read, even when the XML
        // came from somewhere else.
        assertRefused(result, PROCESS_BUILDER_XML);
    }

    /**
     * Tests that the default configuration refuses constructors and methods,
     * and that a factory read from XML does not get the constructor the XML
     * names.
     *
     * @throws  Exception
     *      If the constructor or method used in the test cannot be found.
     */
    public void testDefaultRefusesConstructorsAndMethods()
        throws Exception
    {
        // Write with an XStream object that allows everything, as an
        // attacker's could.
        final XStream writer = new XStream(new StaxDriver());
        writer.allowTypesByWildcard(new String[] { "**" });
        final XStream xstream =
            XStreamSerializationHandler.createDefaultXStream();

        // XML for a factory that would run ProcessBuilder's constructor. Its
        // field is transient, so it is written by hand.
        final String factoryXML =
            "<gov.sandia.cognition.factory.ConstructorBasedFactory>"
            + "<constructor><class>java.lang.ProcessBuilder</class>"
            + "<parameter-types><class>[Ljava.lang.String;</class>"
            + "</parameter-types></constructor>"
            + "<parameters><string-array><string>echo</string>"
            + "</string-array></parameters>"
            + "</gov.sandia.cognition.factory.ConstructorBasedFactory>";
        assertNull(((ConstructorBasedFactory<?>) xstream.fromXML(
            factoryXML)).getConstructor());
        assertNull(((ConstructorBasedFactory<?>) writer.fromXML(
            factoryXML)).getConstructor());

        // Constructors and methods are refused where the XML names them.
        assertRefused(xstream, writer.toXML(
            ProcessBuilder.class.getConstructor(String[].class)));
        assertRefused(xstream, writer.toXML(
            String.class.getMethod("length")));

        // A class is still allowed.
        assertSame(String.class, xstream.fromXML(writer.toXML(String.class)));
    }

    /**
     * Tests addDefaultPermissions.
     */
    public void testAddDefaultPermissions()
    {
        // A plain XStream object only allows standard Java types.
        final Vector vector = VectorFactory.getDenseDefault().copyValues(
            1.0, 2.0, 3.0);
        final String xml = new XStream(new StaxDriver()).toXML(vector);
        assertRefused(new XStream(new StaxDriver()), xml);

        final XStream xstream = new XStream(new StaxDriver());
        XStreamSerializationHandler.addDefaultPermissions(xstream);
        assertEquals(vector, xstream.fromXML(xml));
        assertRefused(xstream, PROCESS_BUILDER_XML);
    }

    /**
     * Tests getXStream, including allowing more types on it.
     */
    public void testGetXStream()
    {
        final XStream xstream = new XStream(new StaxDriver());
        XStreamSerializationHandler instance =
            new XStreamSerializationHandler(xstream);
        assertSame(xstream, instance.getXStream());

        // Types outside the Foundry are refused unless they are allowed.
        final String xml = "<junit.framework.TestResult/>";
        assertRefused(new XStreamSerializationHandler().getXStream(), xml);
        instance = new XStreamSerializationHandler();
        instance.getXStream().allowTypesByWildcard(
            new String[] { "junit.framework.**" });
        assertTrue(instance.getXStream().fromXML(xml)
            instanceof junit.framework.TestResult);

        // That does not change other handlers.
        assertRefused(new XStreamSerializationHandler().getXStream(), xml);
    }

    /**
     * Tests that readObject closes the reader, also when reading fails.
     *
     * @throws  Exception
     *      If there is an IO error.
     */
    public void testReadObjectClosesReader()
        throws Exception
    {
        final XStreamSerializationHandler instance =
            new XStreamSerializationHandler();
        for (String xml : new String[] { "<string>a</string>",
            PROCESS_BUILDER_XML })
        {
            final boolean[] closed = { false };
            final StringReader reader = new StringReader(xml)
            {
                @Override
                public void close()
                {
                    closed[0] = true;
                    super.close();
                }
            };
            try
            {
                instance.readObject(reader);
            }
            catch (ForbiddenClassException e)
            {
                // Expected for the class that is not allowed.
            }
            assertTrue(closed[0]);
        }
    }

    /**
     * Asserts that the given XStream object refuses to read the given XML
     * because it names a class that is not allowed.
     *
     * @param   xstream
     *      The XStream object.
     * @param   xml
     *      The XML to read.
     */
    public static void assertRefused(
        final XStream xstream,
        final String xml)
    {
        boolean exceptionThrown = false;
        try
        {
            xstream.fromXML(xml);
        }
        catch (ForbiddenClassException e)
        {
            exceptionThrown = true;
        }
        finally
        {
            assertTrue(exceptionThrown);
        }
    }

    /**
     * Test of getDefault method, of class XStreamSerializationHandler.
     */
    public void testGetDefault()
    {
        XStreamSerializationHandler result =
            XStreamSerializationHandler.getDefault();
        assertNotNull(result);
        assertSame(result, XStreamSerializationHandler.getDefault());
    }

    /**
     * Tests that the serializer only allows one object written to a file.
     *
     * @throws  Exception
     */
    public void testWriteMultiple()
        throws Exception
    {
        XStreamSerializationHandler instance = this.createInstance();

        StringWriter writer = new StringWriter();
        instance.writeObject(writer, "first");
        instance.writeObject(writer, "second");
        writer.close();

        StringReader reader = new StringReader(writer.toString());
        int numRead = 0;

        // We should be able to read the first object fine.
        Object o = instance.readObject(reader);
        numRead++;
        assertEquals("first", o);

        // But we should barf on the second object in the file
        // For details about why, see http://xstream.codehaus.org/objectstream.html
        boolean exceptionThrown = false;
        try
        {
            o = instance.readObject(reader);
        }
        catch (Exception e)
        {
            exceptionThrown = true;
        }
        finally
        {
            assertTrue(
                "XStream XML files allow only ONE object written to them.",
                exceptionThrown);
        }
    }

    /**
     * Tests the constructor with no XStream.
     */
    public void testConstructorNull()
    {
        assertThrows(IllegalArgumentException.class, () ->
            new XStreamSerializationHandler(null));
    }
}
