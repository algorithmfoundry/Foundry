/*
 * File:            PropertyChecker.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 * 
 * Copyright 2016 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.test;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import static org.junit.Assert.*;

/**
 * Utility class for asserting aspects of bean properties.
 * 
 * @author Justin Basilico
 * @since 4.0.0
 */
public class PropertyChecker
    extends Object
{
    /**
     * Protected to prevent creation of singleton class.
     */
    protected PropertyChecker()
    {
        super();
    }

    /**
     * Checks that the getter and setter of a property work as expected, for a
     * property with no bad values to check.
     *
     * @param   <T>
     *      The type of the property. Its values are compared using equals.
     * @param   getter
     *      The getter for the property.
     * @param   setter
     *      The setter for the property.
     * @param   expectedInitialValue
     *      The value the getter should return before the setter is called. The
     *      setter must also accept it.
     * @param   goodValues
     *      The values that the setter should accept, in the order to set them.
     *      The getter should return each one after it is set.
     */
    public static <T> void checkGetSet(
        final Supplier<? extends T> getter,
        final Consumer<? super T> setter,
        final T expectedInitialValue,
        final List<? extends T> goodValues)
    {
        checkGetSet(getter, setter, expectedInitialValue, goodValues,
            Collections.emptyList());
    }

    /**
     * Checks that the getter and setter of a property work as expected. For
     * example:
     * <pre>
     * PropertyChecker.checkGetSet(kernel::getSigma, kernel::setSigma,
     *     RadialBasisKernel.DEFAULT_SIGMA,
     *     Arrays.asList(0.1, 2.0),
     *     Arrays.asList(0.0, -1.0));
     * </pre>
     *
     * @param   <T>
     *      The type of the property. Its values are compared using equals.
     * @param   getter
     *      The getter for the property.
     * @param   setter
     *      The setter for the property.
     * @param   expectedInitialValue
     *      The value the getter should return before the setter is called. The
     *      setter must also accept it.
     * @param   goodValues
     *      The values that the setter should accept, in the order to set them.
     *      The getter should return each one after it is set.
     * @param   badValues
     *      The values that the setter should reject by throwing an
     *      {@link IllegalArgumentException}, without changing the property.
     */
    public static <T> void checkGetSet(
        final Supplier<? extends T> getter,
        final Consumer<? super T> setter,
        final T expectedInitialValue,
        final List<? extends T> goodValues,
        final List<? extends T> badValues)
    {
        T expected = expectedInitialValue;
        assertEquals("initial value", expected, getter.get());

        setter.accept(expected);
        assertEquals("after setting the initial value again",
            expected, getter.get());

        for (final T goodValue : goodValues)
        {
            setter.accept(goodValue);
            expected = goodValue;
            assertEquals("after setting a good value", expected, getter.get());
        }

        for (final T badValue : badValues)
        {
            assertThrows("setting the bad value " + badValue,
                IllegalArgumentException.class, () -> setter.accept(badValue));
            assertEquals("after rejecting the bad value " + badValue,
                expected, getter.get());
        }
    }

    /**
     * Checks that the getter of a property returns the same object that was
     * given to the setter, not just an equal one. For example:
     * <pre>
     * PropertyChecker.checkGetSetSame(learner::getKernel, learner::setKernel,
     *     null,
     *     Arrays.asList(new RadialBasisKernel(), null));
     * </pre>
     *
     * @param   <T>
     *      The type of the property. Its values are compared by identity.
     * @param   getter
     *      The getter for the property.
     * @param   setter
     *      The setter for the property.
     * @param   expectedInitialValue
     *      The value the getter should return before the setter is called. The
     *      setter must also accept it.
     * @param   goodValues
     *      The values that the setter should accept, in the order to set them.
     *      The getter should return each one after it is set.
     */
    public static <T> void checkGetSetSame(
        final Supplier<? extends T> getter,
        final Consumer<? super T> setter,
        final T expectedInitialValue,
        final List<? extends T> goodValues)
    {
        assertSame("initial value", expectedInitialValue, getter.get());

        setter.accept(expectedInitialValue);
        assertSame("after setting the initial value again",
            expectedInitialValue, getter.get());

        for (final T goodValue : goodValues)
        {
            setter.accept(goodValue);
            assertSame("after setting a good value", goodValue, getter.get());
        }
    }

}
