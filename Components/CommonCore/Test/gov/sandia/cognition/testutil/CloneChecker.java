/*
 * File:            CloneChecker.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.testutil;

import gov.sandia.cognition.io.ObjectSerializationHandler;
import gov.sandia.cognition.time.DefaultDuration;
import gov.sandia.cognition.util.CloneableSerializable;
import gov.sandia.cognition.util.ObjectUtil;
import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

/**
 * Checks the clone method of an object by comparing the fields of the object
 * and its clone, including private and inherited ones. It looks at the fields
 * rather than the getters because a getter may return a copy, which would hide
 * that the clone shares a field with the original.
 * <p>
 * Each field must have an equal value in the clone, and must not be the same
 * object unless that object can't change. Fields where the class does something
 * else on purpose must be named. For example:
 * <pre>
 * CloneChecker.check(instance);
 *
 * new CloneChecker(instance)
 *     .shares("vectorFactory")
 *     .resets("result")
 *     .check();
 * </pre>
 * Give it an object with its fields filled in, since a null field has nothing
 * to check. It does not look for objects that are shared inside of a field,
 * such as the elements of a list.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class CloneChecker
    extends Object
{
    /**
     * Classes whose objects never change, so are safe to share. Enums and
     * classes with no fields are also safe and don't need to be here.
     */
    public static final Set<Class<?>> DEFAULT_IMMUTABLE_CLASSES =
        Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(
            Boolean.class, Character.class, Byte.class, Short.class,
            Integer.class, Long.class, Float.class, Double.class,
            BigInteger.class, BigDecimal.class, String.class, Class.class,
            DefaultDuration.class)));

    /** The object to clone. */
    protected final CloneableSerializable instance;

    /** The names of the fields that the clone shares with the original. */
    protected final Set<String> shared;

    /** The names of the fields that the clone does not copy the value of. */
    protected final Set<String> reset;

    /** The classes whose objects are safe to share. */
    protected final Set<Class<?>> immutableClasses;

    /**
     * Creates a new {@code CloneChecker}.
     *
     * @param   instance
     *      The object to clone.
     */
    public CloneChecker(
        final CloneableSerializable instance)
    {
        super();

        this.instance = instance;
        this.shared = new LinkedHashSet<>();
        this.reset = new LinkedHashSet<>();
        this.immutableClasses = new LinkedHashSet<>(DEFAULT_IMMUTABLE_CLASSES);
    }

    /**
     * Checks the clone of an object that copies all of its fields.
     *
     * @param   instance
     *      The object to clone.
     */
    public static void check(
        final CloneableSerializable instance)
    {
        new CloneChecker(instance).check();
    }

    /**
     * Names fields where the clone must have the same object as the original.
     *
     * @param   fieldNames
     *      The names of the fields.
     * @return
     *      This checker.
     */
    public CloneChecker shares(
        final String... fieldNames)
    {
        this.shared.addAll(Arrays.asList(fieldNames));
        return this;
    }

    /**
     * Names fields where the clone must have a different value than the
     * original. Also use it for a new object that has no way to compare its
     * value, such as a thread pool.
     *
     * @param   fieldNames
     *      The names of the fields.
     * @return
     *      This checker.
     */
    public CloneChecker resets(
        final String... fieldNames)
    {
        this.reset.addAll(Arrays.asList(fieldNames));
        return this;
    }

    /**
     * Adds classes whose objects never change, so that the clone may either
     * share or copy them. It does not include their subclasses, which may have
     * fields that can change.
     *
     * @param   classes
     *      The classes.
     * @return
     *      This checker.
     */
    public CloneChecker immutable(
        final Class<?>... classes)
    {
        this.immutableClasses.addAll(Arrays.asList(classes));
        return this;
    }

    /**
     * Clones the object and checks the clone. A failure lists every field that
     * is wrong.
     */
    public void check()
    {
        final CloneableSerializable clone = this.instance.clone();
        assertNotNull("clone is null", clone);
        assertNotSame("clone is the same object", this.instance, clone);
        assertSame("clone class", this.instance.getClass(), clone.getClass());

        final Set<String> unknown = new LinkedHashSet<>(this.shared);
        unknown.addAll(this.reset);
        final List<String> problems = new ArrayList<>();
        for (final Field field : getInstanceFields(this.instance.getClass()))
        {
            unknown.remove(field.getName());
            final String problem = this.findProblem(field,
                getValue(field, this.instance), getValue(field, clone));
            if (problem != null)
            {
                problems.add(problem);
            }
        }

        assertTrue("no such fields: " + unknown, unknown.isEmpty());
        assertTrue("clone of " + this.instance.getClass().getName() + ": "
            + String.join(", ", problems), problems.isEmpty());
    }

    /**
     * Finds what is wrong with the value of a field in the clone.
     *
     * @param   field
     *      The field.
     * @param   original
     *      The value in the original. May be null.
     * @param   copy
     *      The value in the clone. May be null.
     * @return
     *      A description of what is wrong or null if nothing is.
     */
    private String findProblem(
        final Field field,
        final Object original,
        final Object copy)
    {
        final String path =
            field.getDeclaringClass().getSimpleName() + "." + field.getName();
        final String difference =
            findDifference(path, original, copy, new IdentityHashMap<>());
        if (this.shared.contains(field.getName()))
        {
            return original == copy ? null : path + " is not shared";
        }
        else if (this.reset.contains(field.getName()))
        {
            return difference == null ? path + " is not reset" : null;
        }
        else if (original == copy && !isImmutable(original))
        {
            return path + " is shared";
        }
        else
        {
            return difference;
        }
    }

    /**
     * Determines if an object is known to never change, which makes it safe to
     * share.
     *
     * @param   value
     *      The object. May be null.
     * @return
     *      True if it is null, an enum, one of the immutable classes or has no
     *      fields.
     */
    private boolean isImmutable(
        final Object value)
    {
        return value == null
            || value instanceof Enum
            || this.immutableClasses.contains(value.getClass())
            || (!isStandard(value) && !value.getClass().isArray()
                && getInstanceFields(value.getClass()).isEmpty());
    }

    /**
     * Finds the first difference between two values. Uses their equals method
     * if it says they are equal. Otherwise, compares what is in them, since
     * many classes have no equals method of their own.
     *
     * @param   path
     *      Where the values are, to use in the description.
     * @param   original
     *      The value in the original. May be null.
     * @param   copy
     *      The value in the clone. May be null.
     * @param   compared
     *      The objects whose fields are already being compared.
     * @return
     *      A description of the first difference or null if there is none.
     */
    private static String findDifference(
        final String path,
        final Object original,
        final Object copy,
        final Map<Object, Object> compared)
    {
        if (original == copy || (original != null && original.equals(copy)))
        {
            return null;
        }

        final String difference =
            path + " was " + original + " but the clone has " + copy;
        if (original == null || copy == null)
        {
            return difference;
        }
        else if (original instanceof Map && copy instanceof Map)
        {
            final Map<?, ?> originalMap = (Map<?, ?>) original;
            final Map<?, ?> copyMap = (Map<?, ?>) copy;
            if (!originalMap.keySet().equals(copyMap.keySet()))
            {
                return difference;
            }

            final List<Object> copyValues = new ArrayList<>();
            for (final Object key : originalMap.keySet())
            {
                copyValues.add(copyMap.get(key));
            }
            return findElementDifference(path,
                new ArrayList<>(originalMap.values()), copyValues, compared);
        }
        else if (original instanceof Collection && copy instanceof Collection)
        {
            return findElementDifference(path,
                new ArrayList<>((Collection<?>) original),
                new ArrayList<>((Collection<?>) copy), compared);
        }
        else if (original.getClass() != copy.getClass())
        {
            return difference;
        }
        else if (original.getClass().isArray())
        {
            return findElementDifference(path, arrayAsList(original),
                arrayAsList(copy), compared);
        }
        else if (hasEquals(original))
        {
            return difference;
        }
        else if (isStandard(original))
        {
            // This handles classes such as Random.
            return original instanceof Serializable && Arrays.equals(
                toBytes(original), toBytes(copy)) ? null : difference;
        }
        else if (compared.put(original, copy) == copy)
        {
            // It refers back to itself, so it is already being compared.
            return null;
        }

        for (final Field field : getInstanceFields(original.getClass()))
        {
            final String fieldDifference = findDifference(
                path + "." + field.getName(), getValue(field, original),
                getValue(field, copy), compared);
            if (fieldDifference != null)
            {
                return fieldDifference;
            }
        }
        return null;
    }

    /**
     * Finds the first difference between the elements of two lists.
     *
     * @param   path
     *      Where the lists are, to use in the description.
     * @param   original
     *      The elements in the original.
     * @param   copy
     *      The elements in the clone.
     * @param   compared
     *      The objects whose fields are already being compared.
     * @return
     *      A description of the first difference or null if there is none.
     */
    private static String findElementDifference(
        final String path,
        final List<?> original,
        final List<?> copy,
        final Map<Object, Object> compared)
    {
        if (original.size() != copy.size())
        {
            return path + " had " + original.size()
                + " elements but the clone has " + copy.size();
        }

        for (int i = 0; i < original.size(); i++)
        {
            final String difference = findDifference(path + "[" + i + "]",
                original.get(i), copy.get(i), compared);
            if (difference != null)
            {
                return difference;
            }
        }
        return null;
    }

    /**
     * Gets the elements of an array of any type, including primitives.
     *
     * @param   array
     *      The array.
     * @return
     *      The elements.
     */
    private static List<Object> arrayAsList(
        final Object array)
    {
        final List<Object> result = new ArrayList<>();
        for (int i = 0; i < Array.getLength(array); i++)
        {
            result.add(Array.get(array, i));
        }
        return result;
    }

    /**
     * Serializes an object.
     *
     * @param   value
     *      The object, which must be serializable.
     * @return
     *      The bytes for it.
     */
    private static byte[] toBytes(
        final Object value)
    {
        try
        {
            return ObjectSerializationHandler.convertToBytes(
                (Serializable) value);
        }
        catch (IOException e)
        {
            throw new AssertionError(e);
        }
    }

    /**
     * Determines if an object is from the standard Java library, whose fields
     * newer versions of Java don't allow access to.
     *
     * @param   value
     *      The object.
     * @return
     *      True if its class is part of the standard library.
     */
    private static boolean isStandard(
        final Object value)
    {
        return value.getClass().getName().startsWith("java");
    }

    /**
     * Determines if an object has its own equals method.
     *
     * @param   value
     *      The object.
     * @return
     *      True if its class does not use the equals method from Object.
     */
    private static boolean hasEquals(
        final Object value)
    {
        try
        {
            return value.getClass().getMethod("equals", Object.class)
                .getDeclaringClass() != Object.class;
        }
        catch (NoSuchMethodException e)
        {
            throw new AssertionError(e);
        }
    }

    /**
     * Gets the fields that each object of a class has, including private and
     * inherited ones.
     *
     * @param   type
     *      The class.
     * @return
     *      The fields that are not static or made by the compiler.
     */
    private static List<Field> getInstanceFields(
        final Class<?> type)
    {
        final List<Field> result = new ArrayList<>();
        for (final Field field : ObjectUtil.getAllFields(type))
        {
            if (!Modifier.isStatic(field.getModifiers())
                && !field.isSynthetic())
            {
                result.add(field);
            }
        }
        return result;
    }

    /**
     * Gets the value of a field, even if it is private.
     *
     * @param   field
     *      The field.
     * @param   owner
     *      The object to get it from.
     * @return
     *      The value of the field.
     */
    private static Object getValue(
        final Field field,
        final Object owner)
    {
        try
        {
            field.setAccessible(true);
            return field.get(owner);
        }
        catch (IllegalAccessException e)
        {
            throw new AssertionError(e);
        }
    }

}
