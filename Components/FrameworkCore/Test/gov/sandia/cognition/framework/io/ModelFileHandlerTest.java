/*
 * File:            ModelFileHandlerTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.framework.io;

import gov.sandia.cognition.framework.CognitiveModel;
import gov.sandia.cognition.framework.CognitiveModelFactory;
import gov.sandia.cognition.framework.lite.CognitiveModelLite;
import gov.sandia.cognition.framework.lite.CognitiveModelLiteFactory;
import gov.sandia.cognition.io.CSVParseException;
import gov.sandia.cognition.io.ObjectSerializationHandler;
import gov.sandia.cognition.io.XStreamSerializationHandler;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link ModelFileHandler}. The formats are tested in memory
 * instead of with files, so that the tests are fast.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class ModelFileHandlerTest
{

    /** A model in the CSV format. */
    private static final String CSV = "CSVDefaultCognitiveModelLite\n"
        + "Version,1.0\n"
        + "node,a\n"
        + "node,b\n"
        + "link,a,b,0.5\n";

    /** A file that does not exist, for each format. */
    private static final String[] MISSING_FILES = {
        "missing/model", "missing/model.xml", "missing/model.jcm",
        "missing/model.csv", "missing/model.other"};

    /**
     * Creates a new test.
     */
    public ModelFileHandlerTest()
    {
        super();
    }

    /**
     * Creates a model factory to test with.
     *
     * @return
     *      A new model factory.
     * @throws  Exception
     *      If there is an error creating it.
     */
    private static CognitiveModelLiteFactory createFactory()
        throws Exception
    {
        return CSVDefaultCognitiveModelLiteHandler.parseCSVToModelFactory(
            new BufferedReader(new StringReader(CSV)), false);
    }

    /**
     * Asserts that the bytes contain a model factory with two modules.
     *
     * @param   bytes
     *      The bytes to read.
     * @param   extension
     *      The extension to read them as.
     * @throws  IOException
     *      If there is an error reading them.
     */
    private static void assertReadsFactory(
        final byte[] bytes,
        final String extension)
        throws IOException
    {
        final Object result = ModelFileHandler.read(
            new ByteArrayInputStream(bytes), extension);
        assertTrue(result instanceof CognitiveModelLiteFactory);
        assertEquals(2, ((CognitiveModelLiteFactory) result).createModel()
            .getModules().size());
    }

    /**
     * Test of constants, of class ModelFileHandler.
     */
    @Test
    public void testConstants()
    {
        assertEquals("jcm", ModelFileHandler.BINARY_SERIALIZED_EXTENSION);
        assertEquals("xml", ModelFileHandler.XML_SERIALIZED_EXTENSION);
        assertEquals("csv", ModelFileHandler.CSV_EXTENSION);
    }

    /**
     * Test of read method, of class ModelFileHandler, for each format.
     *
     * @throws  Exception
     *      If there is an error.
     */
    @Test
    public void testRead()
        throws Exception
    {
        final CognitiveModelLiteFactory factory = createFactory();

        final byte[] csv = CSV.getBytes(StandardCharsets.UTF_8);
        assertReadsFactory(csv, "csv");
        assertReadsFactory(csv, "CSV");

        final byte[] binary =
            ObjectSerializationHandler.convertToBytes(factory);
        assertReadsFactory(binary, "jcm");
        assertReadsFactory(binary, "JCM");

        // XML is also used when the extension does not give the format.
        final byte[] xml = XStreamSerializationHandler.convertToString(factory)
            .getBytes(StandardCharsets.UTF_8);
        assertReadsFactory(xml, "xml");
        assertReadsFactory(xml, "XML");
        assertReadsFactory(xml, "other");
        assertReadsFactory(xml, null);
    }

    /**
     * Test of read method, of class ModelFileHandler, for data that is not in
     * the format.
     */
    @Test
    public void testReadBadData()
    {
        final byte[] bad = "bad".getBytes(StandardCharsets.UTF_8);
        for (final String extension : new String[] {"csv", "jcm", "xml"})
        {
            final IOException e = assertThrows(IOException.class, () ->
                ModelFileHandler.read(
                    new ByteArrayInputStream(bad), extension));
            if (extension.equals("csv"))
            {
                assertTrue(e.getCause() instanceof CSVParseException);
            }
        }
    }

    /**
     * Test of castOrCreateModel method, of class ModelFileHandler.
     *
     * @throws  Exception
     *      If there is an error.
     */
    @Test
    public void testCastOrCreateModel()
        throws Exception
    {
        assertNull(ModelFileHandler.castOrCreateModel(null));

        final CognitiveModelLiteFactory factory = createFactory();
        final CognitiveModel model = factory.createModel();
        assertSame(model, ModelFileHandler.castOrCreateModel(model));

        final CognitiveModel created =
            ModelFileHandler.castOrCreateModel(factory);
        assertTrue(created instanceof CognitiveModelLite);
        assertNotSame(model, created);

        final IOException e = assertThrows(IOException.class, () ->
            ModelFileHandler.castOrCreateModel("bad"));
        assertTrue(e.getMessage().contains("java.lang.String"));
    }

    /**
     * Test of castFactory method, of class ModelFileHandler.
     *
     * @throws  Exception
     *      If there is an error.
     */
    @Test
    public void testCastFactory()
        throws Exception
    {
        assertNull(ModelFileHandler.castFactory(null));

        final CognitiveModelFactory factory = createFactory();
        assertSame(factory, ModelFileHandler.castFactory(factory));

        // A model is not a factory.
        final CognitiveModel model = factory.createModel();
        final IOException e = assertThrows(IOException.class, () ->
            ModelFileHandler.castFactory(model));
        assertTrue(e.getMessage().contains(model.getClass().getName()));
    }

    /**
     * Test of readModel method, of class ModelFileHandler.
     */
    @Test
    public void testReadModel()
    {
        for (final String fileName : MISSING_FILES)
        {
            assertThrows(FileNotFoundException.class, () ->
                ModelFileHandler.readModel(fileName));
        }
    }

    /**
     * Test of readModelXMLSerialized method, of class ModelFileHandler.
     */
    @Test
    public void testReadModelXMLSerialized()
    {
        assertThrows(FileNotFoundException.class, () -> ModelFileHandler
            .readModelXMLSerialized(new File(MISSING_FILES[0])));
    }

    /**
     * Test of readModelBinarySerialized method, of class ModelFileHandler.
     */
    @Test
    public void testReadModelBinarySerialized()
    {
        assertThrows(FileNotFoundException.class, () -> ModelFileHandler
            .readModelBinarySerialized(new File(MISSING_FILES[0])));
    }

    /**
     * Test of readModelCSV method, of class ModelFileHandler.
     */
    @Test
    public void testReadModelCSV()
    {
        assertThrows(FileNotFoundException.class, () -> ModelFileHandler
            .readModelCSV(new File(MISSING_FILES[0])));
    }

    /**
     * Test of readModelFactory method, of class ModelFileHandler.
     */
    @Test
    public void testReadModelFactory()
    {
        for (final String fileName : MISSING_FILES)
        {
            assertThrows(FileNotFoundException.class, () ->
                ModelFileHandler.readModelFactory(fileName));
        }
    }

    /**
     * Test of readModelFactoryXMLSerialized method, of class ModelFileHandler.
     */
    @Test
    public void testReadModelFactoryXMLSerialized()
    {
        assertThrows(FileNotFoundException.class, () -> ModelFileHandler
            .readModelFactoryXMLSerialized(new File(MISSING_FILES[0])));
    }

    /**
     * Test of readModelFactoryBinarySerialized method, of class
     * ModelFileHandler.
     */
    @Test
    public void testReadModelFactoryBinarySerialized()
    {
        assertThrows(FileNotFoundException.class, () -> ModelFileHandler
            .readModelFactoryBinarySerialized(new File(MISSING_FILES[0])));
    }

    /**
     * Test of readModelFactoryCSV method, of class ModelFileHandler.
     */
    @Test
    public void testReadModelFactoryCSV()
    {
        assertThrows(FileNotFoundException.class, () -> ModelFileHandler
            .readModelFactoryCSV(new File(MISSING_FILES[0])));
    }

}
