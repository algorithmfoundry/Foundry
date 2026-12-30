/*
 * File:            AbstractLearningExperimentTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.experiment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link AbstractLearningExperiment}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class AbstractLearningExperimentTest
    extends Object
{

    /**
     * An experiment with two trials that do nothing.
     */
    private static class TwoTrialExperiment
        extends AbstractLearningExperiment
    {

        /**
         * Runs the experiment.
         */
        public void run()
        {
            this.fireExperimentStarted();
            for (int i = 0; i < this.getNumTrials(); i++)
            {
                this.fireTrialStarted();
                this.fireTrialEnded();
            }
            this.fireExperimentEnded();
        }

        @Override
        public int getNumTrials()
        {
            return 2;
        }

    }

    /**
     * A listener that keeps the events it gets from one experiment.
     */
    private static class RecordingListener
        extends Object
        implements LearningExperimentListener
    {

        /** The experiment the events should be from. */
        private final LearningExperiment expected;

        /** The events so far. */
        private final List<String> events = new ArrayList<>();

        /**
         * Creates a listener.
         *
         * @param   expected
         *      The experiment the events should be from.
         */
        RecordingListener(
            final LearningExperiment expected)
        {
            super();
            this.expected = expected;
        }

        @Override
        public void experimentStarted(
            final LearningExperiment experiment)
        {
            assertSame(this.expected, experiment);
            this.events.add("start");
        }

        @Override
        public void experimentEnded(
            final LearningExperiment experiment)
        {
            assertSame(this.expected, experiment);
            this.events.add("end");
        }

        @Override
        public void trialStarted(
            final LearningExperiment experiment)
        {
            assertSame(this.expected, experiment);
            this.events.add("trial start");
        }

        @Override
        public void trialEnded(
            final LearningExperiment experiment)
        {
            assertSame(this.expected, experiment);
            this.events.add("trial end");
        }

    }

    /** The events from running the experiment once. */
    protected List<String> expectedEvents = Arrays.asList("start",
        "trial start", "trial end", "trial start", "trial end", "end");

    /**
     * Creates a new test.
     */
    public AbstractLearningExperimentTest()
    {
        super();
    }

    /**
     * Tests that every listener gets each event in order.
     */
    @Test
    public void testFireEvents()
    {
        final TwoTrialExperiment instance = new TwoTrialExperiment();
        // It also runs with no listeners.
        instance.run();

        final RecordingListener first = new RecordingListener(instance);
        final RecordingListener second = new RecordingListener(instance);
        instance.addListener(first);
        instance.addListener(second);
        assertEquals(Arrays.asList(first, second), instance.getListeners());
        instance.run();
        assertEquals(this.expectedEvents, first.events);
        assertEquals(this.expectedEvents, second.events);
    }

    /**
     * Test of removeListener method, of class AbstractLearningExperiment.
     */
    @Test
    public void testRemoveListener()
    {
        final TwoTrialExperiment instance = new TwoTrialExperiment();
        final RecordingListener first = new RecordingListener(instance);
        final RecordingListener second = new RecordingListener(instance);
        // Removing from an experiment with no listeners does nothing.
        instance.removeListener(first);
        assertNull(instance.getListeners());

        instance.addListener(first);
        instance.addListener(second);
        instance.removeListener(first);
        instance.run();
        assertEquals(Collections.emptyList(), first.events);
        assertEquals(this.expectedEvents, second.events);

        instance.removeListener(second);
        assertNull(instance.getListeners());
        instance.run();
        assertEquals(this.expectedEvents, second.events);
    }

}
