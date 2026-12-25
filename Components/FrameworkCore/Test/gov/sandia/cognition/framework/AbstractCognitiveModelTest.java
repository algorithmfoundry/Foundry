/*
 * File:                AbstractCognitiveModelTest.java
 * Authors:             Kevin R. Dixon
 * Company:             Sandia National Laboratories
 * Project:             Cognitive Framework Lite
 *
 * Copyright July 10, 2006, Sandia Corporation.  Under the terms of Contract
 * DE-AC04-94AL85000, there is a non-exclusive license for use of this work by
 * or on behalf of the U.S. Government. Export of this program may require a
 * license from the United States Government. See CopyrightHistory.txt for
 * complete details.
 *
 *
 */
package gov.sandia.cognition.framework;

import gov.sandia.cognition.framework.lite.ArrayBasedPerceptionModuleFactory;
import gov.sandia.cognition.framework.lite.CognitiveModelLiteFactory;
import gov.sandia.cognition.framework.lite.SharedSemanticMemoryLiteFactory;
import gov.sandia.cognition.framework.lite.SimplePatternRecognizer;
import junit.framework.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Random;

/**
 * Unit tests for AbstractCognitiveModelTest
 *
 * @author Kevin R. Dixon
 */
public class AbstractCognitiveModelTest extends TestCase
{

    /** The random number generator for the tests. */
    protected Random random = new Random(1);
    
    public AbstractCognitiveModelTest(String testName)
    {
        super(testName);
    }

    protected void setUp() throws Exception
    {
    }

    protected void tearDown() throws Exception
    {
    }

    public static Test suite()
    {
        TestSuite suite = new TestSuite(AbstractCognitiveModelTest.class);
        
        return suite;
    }
    
    public AbstractCognitiveModel createTestInstance()
    {

        SimplePatternRecognizer recognizer =
            new SimplePatternRecognizer();
        recognizer.addNode( new DefaultSemanticLabel("i1") );
        recognizer.addNode( new DefaultSemanticLabel("i2") );
        recognizer.addNode( new DefaultSemanticLabel("i3") );

        recognizer.addNode( new DefaultSemanticLabel("o1") );
        recognizer.addNode( new DefaultSemanticLabel("o2") );

        recognizer.setAssociation( new DefaultSemanticLabel("i1"), new DefaultSemanticLabel("o1"), this.random.nextDouble() );
        recognizer.setAssociation( new DefaultSemanticLabel("i3"), new DefaultSemanticLabel("o1"), this.random.nextDouble() );
        recognizer.setAssociation( new DefaultSemanticLabel("i3"), new DefaultSemanticLabel("o2"), this.random.nextDouble() );

        recognizer.setAssociation( new DefaultSemanticLabel("o1"), new DefaultSemanticLabel("o1"), this.random.nextDouble() );
        recognizer.setAssociation( new DefaultSemanticLabel("o1"), new DefaultSemanticLabel("o2"), this.random.nextDouble() );
        
        CognitiveModelLiteFactory factory = new CognitiveModelLiteFactory();
        factory.addModuleFactory(new ArrayBasedPerceptionModuleFactory());
        factory.addModuleFactory(
            new SharedSemanticMemoryLiteFactory(recognizer));
        
        return factory.createModel();
    }
    

    /**
     * Test of addCognitiveModelListener method, of class gov.sandia.isrc.cognition.framework.AbstractCognitiveModel.
     */
    public void testAddCognitiveModelListener()
    {
        System.out.println("addCognitiveModelListener");
        
        CognitiveModelListener listener = null;
        AbstractCognitiveModel instance = this.createTestInstance();

        // A null listener is ignored.
        instance.addCognitiveModelListener(listener);
        assertNull(instance.getModelListeners());

        listener = event -> { };
        instance.addCognitiveModelListener(listener);
        assertEquals(Arrays.asList(listener), instance.getModelListeners());

        final CognitiveModelListener other = event -> { };
        instance.addCognitiveModelListener(other);
        assertEquals(Arrays.asList(listener, other),
            instance.getModelListeners());
    }

    /**
     * Test of removeCognitiveModelListener method, of class gov.sandia.isrc.cognition.framework.AbstractCognitiveModel.
     */
    public void testRemoveCognitiveModelListener()
    {
        System.out.println("removeCognitiveModelListener");
        
        AbstractCognitiveModel instance = this.createTestInstance();
        
        // A null listener is ignored, and so is removing one before any have
        // been added.
        CognitiveModelListener listener = null;
        instance.removeCognitiveModelListener(listener);
        listener = event -> { };
        instance.removeCognitiveModelListener(listener);
        assertNull(instance.getModelListeners());

        final CognitiveModelListener other = event -> { };
        instance.addCognitiveModelListener(listener);
        instance.addCognitiveModelListener(other);
        instance.removeCognitiveModelListener(null);
        instance.removeCognitiveModelListener(listener);
        assertEquals(Arrays.asList(other), instance.getModelListeners());
    }

    /**
     * Test of fireModelStateChangedEvent method, of class gov.sandia.isrc.cognition.framework.AbstractCognitiveModel.
     */
    public void testFireModelStateChangedEvent()
    {
        System.out.println("fireModelStateChangedEvent");
        
        AbstractCognitiveModel instance = this.createTestInstance();
        
        // It works without any listeners.
        instance.fireModelStateChangedEvent();

        final ArrayList<CognitiveModelStateChangeEvent> first =
            new ArrayList<CognitiveModelStateChangeEvent>();
        final ArrayList<CognitiveModelStateChangeEvent> second =
            new ArrayList<CognitiveModelStateChangeEvent>();
        final CognitiveModelListener firstListener = first::add;
        instance.addCognitiveModelListener(firstListener);
        instance.addCognitiveModelListener(second::add);

        instance.fireModelStateChangedEvent();
        assertEquals(1, first.size());
        assertSame(instance, first.get(0).getModel());
        assertSame(instance.getCurrentState(), first.get(0).getState());
        assertEquals(first, second);

        // A given event is passed on as it is, and a null one is ignored.
        final CognitiveModelStateChangeEvent event =
            new CognitiveModelStateChangeEvent(
                instance, instance.getCurrentState());
        instance.fireModelStateChangedEvent(event);
        instance.fireModelStateChangedEvent(null);
        assertEquals(2, first.size());
        assertSame(event, first.get(1));

        // A removed listener gets no more events.
        instance.removeCognitiveModelListener(firstListener);
        instance.fireModelStateChangedEvent();
        assertEquals(2, first.size());
        assertEquals(3, second.size());
    }

    /**
     * Test of getModelListeners method, of class gov.sandia.isrc.cognition.framework.AbstractCognitiveModel.
     */
    public void testGetModelListeners()
    {
        System.out.println("getModelListeners");
        
        AbstractCognitiveModel instance = this.createTestInstance();
        
        LinkedList<CognitiveModelListener> expResult =
            new LinkedList<CognitiveModelListener>();
  
        assertNull( instance.getModelListeners() );
        assertNotSame( instance.getModelListeners(), expResult );
                
    }
    
}
