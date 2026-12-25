/*
 * File:                ModelIOHandler.java
 * Authors:             Justin Basilico
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Framework Lite
 *
 * Copyright July 24, 2007, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 *
 */

package gov.sandia.cognition.framework.io;

import gov.sandia.cognition.framework.CognitiveModel;
import gov.sandia.cognition.framework.CognitiveModelFactory;
import gov.sandia.cognition.io.CSVParseException;
import gov.sandia.cognition.io.FileUtil;
import gov.sandia.cognition.io.ObjectSerializationHandler;
import gov.sandia.cognition.io.XStreamSerializationHandler;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * The <code>ModelFileHandler</code> class is an entry point for reading files
 * that contain a <code>CognitiveModel</code> or 
 * <code>CognitiveModelFactory</code> objects. It handles the various file 
 * formats that the Framework supports.
 *
 * @author Justin Basilico
 * @since  2.0
 */
public class ModelFileHandler
    extends Object
{
    /** The extension for binary serialized models. */
    public static final String BINARY_SERIALIZED_EXTENSION = "jcm";
    
    /** The extension for XML serialized models. */
    public static final String XML_SERIALIZED_EXTENSION = "xml";
    
    /** The extension for comma-separated-value models. */
    public static final String CSV_EXTENSION = "csv";
    
    /**
     * Creates a new instance of ModelIOHandler
     */
    protected ModelFileHandler()
    {
        super();
    }
    
    /**
     * Attempts to read a CognitiveModel from the given file name.
     *
     * @param  fileName The name of the file.
     * @return The CognitiveModel read from the file or null if it does not
     *         contain a model.
     * @throws IOException If there is an IOException when reading the model.
     */
    public static CognitiveModel readModel(
        String fileName)
        throws IOException
    {
        return readModel(new File(fileName));
    }
    
    /**
     * Attempts to read a CognitiveModel from the given file.
     *
     * @param  file The file.
     * @return The CognitiveModel read from the file.
     * @throws IOException If there is an IOException when reading the model
     *         or if the data contained in the file is not a model.
     */
    public static CognitiveModel readModel(
        File file)
        throws IOException
    {
        // Use the extension as a best guess.
        return castOrCreateModel(read(file, FileUtil.getExtension(file)));
    }
    
    /**
     * Attempts to cast the given Object to a CognitiveModel. If it is not
     * a CognitiveModel or CognitiveModelFactory it throws an exception. If
     * the object is a CognitiveModelFactory it creates a model from the 
     * factory and returns it.
     *
     * @param  o The Object to cast to a model.
     * @return A casted or created CognitiveModel.
     * @throws IOException If the object is not a CognitiveModel or 
     *         CognitiveModelFactory.
     */
    public static CognitiveModel castOrCreateModel(
        Object o)
        throws IOException
    {
        if ( o == null )
        {
            return null;
        }
        else if ( o instanceof CognitiveModel )
        {
            return (CognitiveModel) o;
        }
        else if ( o instanceof CognitiveModelFactory )
        {
            return ((CognitiveModelFactory) o).createModel();
        }
        else
        {
            throw new IOException(
                "Not a CognitiveModel object: " + o.getClass().getName());
        }
    }
    
    /**
     * Attempts to read a CognitiveModel from the given file in XML serialized
     * format.
     *
     * @param  file The file.
     * @return The CognitiveModel read from the file.
     * @throws IOException If there is an IOException when reading the model
     *         or if the data contained in the file is not a model.
     */
    public static CognitiveModel readModelXMLSerialized(
        File file)
        throws IOException
    {
        return castOrCreateModel(read(file, XML_SERIALIZED_EXTENSION));
    }
    
    /**
     * Attempts to read a CognitiveModel from the given file in binary
     * serialized format.
     *
     * @param  file The file.
     * @return The CognitiveModel read from the file.
     * @throws IOException If there is an IOException when reading the model
     *         or if the data contained in the file is not a model.
     */
    public static CognitiveModel readModelBinarySerialized(
        File file)
        throws IOException
    {
        return castOrCreateModel(read(file, BINARY_SERIALIZED_EXTENSION));
    }
    
    /**
     * Attempts to read a CognitiveModel from the given file in CSV
     * format.
     *
     * @param  file The file.
     * @return The CognitiveModel read from the file.
     * @throws IOException If there is an IOException when reading the model
     *         or if the data contained in the file is not a model.
     */
    public static CognitiveModel readModelCSV(
        File file)
        throws IOException
    {
        return castOrCreateModel(read(file, CSV_EXTENSION));
    }
    
    /**
     * Attempts to read a CognitiveModelFactory from the given file name.
     *
     * @param  fileName The file name.
     * @return The CognitiveModelFactory read from the file.
     * @throws IOException If there is an IOException when reading the model
     *         or if the data contained in the file is not a model.
     */
    public static CognitiveModelFactory readModelFactory(
        String fileName)
        throws IOException
    {
        return readModelFactory(new File(fileName));
    }
    
    /**
     * Attempts to read a CognitiveModelFactory from the given file.
     *
     * @param  file The file.
     * @return The CognitiveModelFactory read from the file.
     * @throws IOException If there is an IOException when reading the model
     *         or if the data contained in the file is not a model.
     */
    public static CognitiveModelFactory readModelFactory(
        File file)
        throws IOException
    {
        // Use the extension as a best guess.
        return castFactory(read(file, FileUtil.getExtension(file)));
    }
    
    /**
     * Attempts to read a CognitiveModelFactory from the given file in XML 
     * serialized format.
     *
     * @param  file The file.
     * @return The CognitiveModelFactory read from the file.
     * @throws IOException If there is an IOException when reading the model
     *         factory or if the data contained in the file is not a model 
     *         factory.
     */
    public static CognitiveModelFactory readModelFactoryXMLSerialized(
        File file)
        throws IOException
    {
        return castFactory(read(file, XML_SERIALIZED_EXTENSION));
    }
    
    /**
     * Attempts to read a CognitiveModelFactory from the given file in binary 
     * serialized format.
     *
     * @param  file The file.
     * @return The CognitiveModelFactory read from the file.
     * @throws IOException If there is an IOException when reading the model
     *         factory or if the data contained in the file is not a model 
     *         factory.
     */
    public static CognitiveModelFactory readModelFactoryBinarySerialized(
        File file)
        throws IOException
    {
        return castFactory(read(file, BINARY_SERIALIZED_EXTENSION));
    }
    
    /**
     * Attempts to read a CognitiveModelFactory from the given file in CSV 
     * format.
     *
     * @param  file The file.
     * @return The CognitiveModelFactory read from the file.
     * @throws IOException If there is an IOException when reading the model
     *         factory or if the data contained in the file is not a model 
     *         factory.
     */
    public static CognitiveModelFactory readModelFactoryCSV(
        File file)
        throws IOException
    {
        return castFactory(read(file, CSV_EXTENSION));
    }

    /**
     * Casts the given object to a CognitiveModelFactory.
     *
     * @param  o The object to cast.
     * @return The object as a CognitiveModelFactory, or null if it is null.
     * @throws IOException If the object is not a CognitiveModelFactory.
     */
    static CognitiveModelFactory castFactory(
        final Object o)
        throws IOException
    {
        if ( o != null && !(o instanceof CognitiveModelFactory) )
        {
            throw new IOException(
                "Not a CognitiveModelFactory object: "
                + o.getClass().getName());
        }
        return (CognitiveModelFactory) o;
    }

    /**
     * Reads the object in the given file.
     *
     * @param  file The file.
     * @param  extension The extension for the format to read it as.
     * @return The object read from the file.
     * @throws IOException If there is an error reading the file.
     */
    private static Object read(
        final File file,
        final String extension)
        throws IOException
    {
        try ( InputStream stream = new FileInputStream(file) )
        {
            return read(stream, extension);
        }
    }

    /**
     * Reads the object in the given stream.
     *
     * @param  stream The stream.
     * @param  extension The extension for the format to read it as, ignoring
     *         case. It is read as XML if this is null or unknown.
     * @return The object read from the stream. For CSV it is a
     *         CognitiveModelFactory.
     * @throws IOException If there is an error reading the stream.
     */
    static Object read(
        final InputStream stream,
        final String extension)
        throws IOException
    {
        try
        {
            if ( BINARY_SERIALIZED_EXTENSION.equalsIgnoreCase(extension) )
            {
                return ObjectSerializationHandler.readFromStream(
                    new BufferedInputStream(stream));
            }
            else if ( CSV_EXTENSION.equalsIgnoreCase(extension) )
            {
                return CSVDefaultCognitiveModelLiteHandler
                    .parseCSVToModelFactory(new BufferedReader(
                        new InputStreamReader(stream, StandardCharsets.UTF_8)),
                        false);
            }
            else
            {
                return XStreamSerializationHandler.read(
                    new BufferedInputStream(stream));
            }
        }
        catch ( ClassNotFoundException | CSVParseException e )
        {
            throw new IOException(e.getMessage(), e);
        }
    }
}
