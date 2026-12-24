/*
 * File:            LinearBasisRegressionTest.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.algorithm.regression;

import gov.sandia.cognition.evaluator.Evaluator;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.DefaultWeightedInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.learning.function.scalar.PolynomialFunction;
import gov.sandia.cognition.learning.function.scalar.VectorFunctionLinearDiscriminant;
import gov.sandia.cognition.learning.function.vector.ScalarBasisSet;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.mtj.Vector2;
import java.util.ArrayList;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link LinearBasisRegression}.
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class LinearBasisRegressionTest
    extends Object
{

    /** The tolerance for comparing values. */
    private static final double EPSILON = 1.0e-6;

    /** The random number generator, with a fixed seed. */
    protected Random random = new Random(1);

    /**
     * Creates a new test.
     */
    public LinearBasisRegressionTest()
    {
        super();
    }

    /**
     * Test of the constructors of class LinearBasisRegression.
     */
    @Test
    public void testConstructors()
    {
        final ScalarBasisSet<Double> basisSet =
            new ScalarBasisSet<>(this.createBasisFunctions());
        LinearBasisRegression<Double> instance =
            new LinearBasisRegression<>(basisSet);
        assertSame(basisSet, instance.getInputToVectorMap());
        assertTrue(instance.getUsePseudoInverse());

        final Evaluator<Double, Vector> function = basisSet;
        instance = new LinearBasisRegression<>(function);
        assertSame(function, instance.getInputToVectorMap());
        assertTrue(instance.getUsePseudoInverse());

        instance = new LinearBasisRegression<>(this.createBasisFunctions());
        assertEquals(new Vector2(2.0, 4.0),
            instance.getInputToVectorMap().evaluate(2.0));
        assertTrue(instance.getUsePseudoInverse());
    }

    /**
     * Test of clone method, of class LinearBasisRegression.
     */
    @Test
    public void testClone()
    {
        final LinearBasisRegression<Double> instance =
            new LinearBasisRegression<>(this.createBasisFunctions());
        instance.setUsePseudoInverse(false);
        final LinearBasisRegression<Double> clone = instance.clone();
        assertNotSame(instance, clone);
        assertNotNull(clone.getInputToVectorMap());
        assertNotSame(instance.getInputToVectorMap(),
            clone.getInputToVectorMap());
        assertFalse(clone.getUsePseudoInverse());
    }

    /**
     * Test of learn method, of class LinearBasisRegression, on a quadratic
     * function that it can fit exactly.
     */
    @Test
    public void testLearn()
    {
        final ArrayList<InputOutputPair<Double, Double>> data =
            new ArrayList<>();
        for (int i = 0; i < 20; i++)
        {
            final double x = this.random.nextGaussian();
            data.add(DefaultInputOutputPair.create(x, this.evaluateReal(x)));
        }

        final LinearBasisRegression<Double> instance =
            new LinearBasisRegression<>(this.createBasisFunctions());
        for (final boolean usePseudoInverse : new boolean[] {true, false})
        {
            instance.setUsePseudoInverse(usePseudoInverse);
            this.assertMatchesReal(instance.learn(data));
        }
    }

    /**
     * Test of learn method, of class LinearBasisRegression, with a constant
     * basis function. It is redundant, because the regression adds a constant
     * too, but the pseudoinverse can handle that.
     */
    @Test
    public void testLearnConstantBasisFunction()
    {
        final ArrayList<InputOutputPair<Double, Double>> data =
            new ArrayList<>();
        for (int i = 0; i < 20; i++)
        {
            final double x = this.random.nextGaussian();
            data.add(DefaultInputOutputPair.create(x, this.evaluateReal(x)));
        }

        final ArrayList<PolynomialFunction> basisFunctions =
            this.createBasisFunctions();
        basisFunctions.add(new PolynomialFunction(0));
        this.assertMatchesReal(
            new LinearBasisRegression<>(basisFunctions).learn(data));
    }

    /**
     * Test of learn method, of class LinearBasisRegression, with weights.
     * Examples with a weight of zero have no effect.
     */
    @Test
    public void testLearnWeighted()
    {
        final ArrayList<InputOutputPair<Double, Double>> data =
            new ArrayList<>();
        for (int i = 0; i < 20; i++)
        {
            final double x = this.random.nextGaussian();
            data.add(new DefaultWeightedInputOutputPair<>(
                x, this.evaluateReal(x), 1.0 + this.random.nextDouble()));
            data.add(new DefaultWeightedInputOutputPair<>(
                x, this.random.nextGaussian(), 0.0));
        }
        this.assertMatchesReal(new LinearBasisRegression<>(
            this.createBasisFunctions()).learn(data));
    }

    /**
     * Test of getInputToVectorMap method, of class LinearBasisRegression.
     */
    @Test
    public void testGetInputToVectorMap()
    {
        this.testSetInputToVectorMap();
    }

    /**
     * Test of setInputToVectorMap method, of class LinearBasisRegression.
     */
    @Test
    public void testSetInputToVectorMap()
    {
        final LinearBasisRegression<Double> instance =
            new LinearBasisRegression<>(this.createBasisFunctions());
        final ScalarBasisSet<Double> basisSet =
            new ScalarBasisSet<>(this.createBasisFunctions());
        instance.setInputToVectorMap(basisSet);
        assertSame(basisSet, instance.getInputToVectorMap());
    }

    /**
     * Test of getUsePseudoInverse method, of class LinearBasisRegression.
     */
    @Test
    public void testGetUsePseudoInverse()
    {
        this.testSetUsePseudoInverse();
    }

    /**
     * Test of setUsePseudoInverse method, of class LinearBasisRegression.
     */
    @Test
    public void testSetUsePseudoInverse()
    {
        final LinearBasisRegression<Double> instance =
            new LinearBasisRegression<>(this.createBasisFunctions());
        instance.setUsePseudoInverse(false);
        assertFalse(instance.getUsePseudoInverse());
        instance.setUsePseudoInverse(true);
        assertTrue(instance.getUsePseudoInverse());
    }

    /**
     * Creates the basis functions x and x^2. The regression adds the constant.
     *
     * @return
     *      The basis functions.
     */
    private ArrayList<PolynomialFunction> createBasisFunctions()
    {
        final ArrayList<PolynomialFunction> result = new ArrayList<>();
        for (int exponent = 1; exponent <= 2; exponent++)
        {
            result.add(new PolynomialFunction(exponent));
        }
        return result;
    }

    /**
     * Evaluates the function to learn.
     *
     * @param   x
     *      The input.
     * @return
     *      The output.
     */
    private double evaluateReal(
        final double x)
    {
        return 3.0 - 2.0 * x + 0.5 * x * x;
    }

    /**
     * Asserts that what was learned matches the real function.
     *
     * @param   learned
     *      The learned function.
     */
    private void assertMatchesReal(
        final VectorFunctionLinearDiscriminant<Double> learned)
    {
        for (double x = -3.0; x <= 3.0; x += 0.5)
        {
            assertEquals(this.evaluateReal(x), learned.evaluate(x), EPSILON);
        }
    }

}
