
package gov.sandia.cognition.learning.algorithm.minimization.matrix;

import gov.sandia.cognition.algorithm.event.AbstractIterativeAlgorithmListener;
import gov.sandia.cognition.algorithm.IterativeAlgorithm;
import gov.sandia.cognition.algorithm.IterativeAlgorithmListener;
import gov.sandia.cognition.learning.data.DefaultInputOutputPair;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.math.matrix.DimensionalityMismatchException;
import gov.sandia.cognition.math.matrix.MatrixFactory;
import gov.sandia.cognition.math.matrix.Vector;
import gov.sandia.cognition.math.matrix.custom.DenseVector;
import gov.sandia.cognition.math.matrix.custom.DiagonalMatrix;
import gov.sandia.cognition.math.matrix.custom.SparseMatrix;
import gov.sandia.cognition.math.matrix.custom.SparseVector;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import gov.sandia.cognition.testutil.EqualsChecker;
import java.util.Random;
import java.util.Set;
import org.junit.Test;

import static gov.sandia.cognition.testutil.AssertUtil.*;
import static org.junit.Assert.*;

/**
 * 
 * 
 * @author Jeremy D. Wendt
 */
public class IterativeMatrixSolversTest
{

    @Test
    public void basicCorrectnessTest()
    {
        // First, an easy diagonal matrix w/ all diagonals equal
        DiagonalMatrix mat = new DiagonalMatrix(5);
        mat.setElement(0, 0, 2);
        mat.setElement(1, 1, 2);
        mat.setElement(2, 2, 2);
        mat.setElement(3, 3, 2);
        mat.setElement(4, 4, 2);
        double[] vals =
        {
            1, 2, 3, 4, 5
        };
        DenseVector b = new DenseVector(vals);
        MatrixVectorMultiplier scale = new MatrixVectorMultiplier(mat);
        SteepestDescentMatrixSolver steepestDescent =
            new SteepestDescentMatrixSolver(
            new DenseVector(5), b);
        Vector x = steepestDescent.learn(scale).getOutput();
        assertEquals(b, x.scale(2), 1e-6);
        // NOTE: As all eigenvalues are equal, it only takes one step
        assertEquals(1, steepestDescent.getIteration());
        ConjugateGradientMatrixSolver conjugateGradient =
            new ConjugateGradientMatrixSolver(new DenseVector(5), b);
        x = conjugateGradient.learn(scale).getOutput();
        assertEquals(b, x.scale(2), 1e-6);
        // NOTE: As all eigenvalues are equal, it only takes one step
        assertEquals(1, conjugateGradient.getIteration());
        ConjugateGradientWithPreconditionerMatrixSolver precondCg =
            new ConjugateGradientWithPreconditionerMatrixSolver(
            new SparseVector(5), b);
        MatrixVectorMultiplierDiagonalPreconditioner precondMult =
            new MatrixVectorMultiplierDiagonalPreconditioner(mat);
        x = precondCg.learn(precondMult).getOutput();
        assertEquals(b, x.scale(2), 1e-6);
        assertEquals(1, precondCg.getIteration());
        OverconstrainedConjugateGradientMatrixMinimizer cgMin =
            new OverconstrainedConjugateGradientMatrixMinimizer(
            new SparseVector(5), b);
        OverconstrainedMatrixVectorMultiplier overMult =
            new OverconstrainedMatrixVectorMultiplier(mat);
        x = cgMin.learn(overMult).getOutput();
        assertEquals(b, x.scale(2), 1e-6);
        assertEquals(1, cgMin.getIteration());

        // Now it's still diagonal, but with 3 distinct values (out of 5)
        mat.setElement(0, 0, 1);
        mat.setElement(4, 4, 3);
        MatrixVectorMultiplier diag = new MatrixVectorMultiplier(mat);
        steepestDescent.setInitialGuess(new DenseVector(5));
        x = steepestDescent.learn(diag).getOutput();
        assertEquals(b, diag.evaluate(x), 1e-4);
        conjugateGradient.setInitialGuess(new DenseVector(5));
        x = conjugateGradient.learn(diag).getOutput();
        assertEquals(b, diag.evaluate(x), 1e-4);
        // NOTE: CG should only take the same number of iterations as there are
        // unique eigenvalues (barring numerical errors, which in this case
        // shouldn't happen).
        assertEquals(3, conjugateGradient.getIteration());
        assertTrue(conjugateGradient.getIteration()
            <= steepestDescent.getIteration());
        precondMult = new MatrixVectorMultiplierDiagonalPreconditioner(mat);
        precondCg.setInitialGuess(new SparseVector(5));
        x = precondCg.learn(precondMult).getOutput();
        assertEquals(b, diag.evaluate(x), 1e-4);
        assertEquals(1, precondCg.getIteration());
        assertTrue(precondCg.getIteration() <= conjugateGradient.getIteration());
        overMult = new OverconstrainedMatrixVectorMultiplier(mat);
        x = cgMin.learn(overMult).getOutput();
        assertEquals(b, diag.evaluate(x), 1e-4);
        // I don't care about the number of iterations for this one as much
        // as it should be stiffer than regular CG for square matrices

        // Now for something closer to "real" -- a small, 1D finite difference
        // matrix
        SparseMatrix finiteDiff = new SparseMatrix(5, 5);
        finiteDiff.setElement(0, 0, 2);
        finiteDiff.setElement(0, 1, -1);
        finiteDiff.setElement(1, 0, -1);
        finiteDiff.setElement(1, 1, 2);
        finiteDiff.setElement(1, 2, -1);
        finiteDiff.setElement(2, 1, -1);
        finiteDiff.setElement(2, 2, 2);
        finiteDiff.setElement(2, 3, -1);
        finiteDiff.setElement(3, 2, -1);
        finiteDiff.setElement(3, 3, 2);
        finiteDiff.setElement(3, 4, -1);
        finiteDiff.setElement(4, 3, -1);
        finiteDiff.setElement(4, 4, 2);
        MatrixVectorMultiplier fd = new MatrixVectorMultiplier(finiteDiff);
        SteepestDescentMatrixSolver fdSdSolve = new SteepestDescentMatrixSolver(
            new DenseVector(finiteDiff.getNumRows()), b, 1e-16, (int) 1e6);
        x = fdSdSolve.learn(fd).getOutput();
        assertEquals(b, finiteDiff.times(x), 1e-6);
        System.err.println(fdSdSolve.getIteration());
        ConjugateGradientMatrixSolver fdCgSolve =
            new ConjugateGradientMatrixSolver(new DenseVector(
            finiteDiff.getNumRows()), b, 1e-16, (int) 1e6);
        x = fdCgSolve.learn(fd).getOutput();
        assertEquals(b, finiteDiff.times(x), 1e-6);
        System.err.println(fdCgSolve.getIteration());
        assertTrue(fdCgSolve.getIteration() <= fdSdSolve.getIteration());
        // NOTE: CG should only take the same number of iterations as there are
        // unique eigenvalues (barring numerical errors, which in this case
        // shouldn't happen).
        assertEquals(5, fdCgSolve.getIteration());
        precondMult = new MatrixVectorMultiplierDiagonalPreconditioner(
            finiteDiff);
        precondCg.setInitialGuess(new SparseVector(5));
        x = precondCg.learn(precondMult).getOutput();
        assertEquals(b, finiteDiff.times(x), 1e-4);
        assertTrue(precondCg.getIteration() <= fdCgSolve.getIteration());
        overMult = new OverconstrainedMatrixVectorMultiplier(finiteDiff);
        x = cgMin.learn(overMult).getOutput();
        assertEquals(b, finiteDiff.times(x), 1e-4);
        // I don't care about the number of iterations for this one as much
        // as it should be stiffer than regular CG for square matrices

        // Now, I'll show that cgMin can solve for non-square matrices
        SparseMatrix m = new SparseMatrix(6, 5);
        m.setElement(0, 0, 1);
        m.setElement(1, 1, 1);
        m.setElement(2, 2, 1);
        m.setElement(3, 3, 1);
        m.setElement(4, 4, 1);
        m.setElement(5, 0, 1);
        m.setElement(5, 4, 1);
        double[] vals6 =
        {
            1, 2, 3, 4, 5, 6
        };
        DenseVector rhs = new DenseVector(vals6);
        cgMin = new OverconstrainedConjugateGradientMatrixMinimizer(
            new DenseVector(5), rhs);
        overMult = new OverconstrainedMatrixVectorMultiplier(m);
        x = cgMin.learn(overMult).getOutput();
        assertEquals(rhs, m.times(x), 1e-4);
        // Now make it have no exact solution, just a minimum
        m.setElement(5, 1, .5);
        overMult = new OverconstrainedMatrixVectorMultiplier(m);
        x = cgMin.learn(overMult).getOutput();
        // Make sure that the two columns that are uneffected by the change are
        // still the same
        assertEquals(3, x.getElement(2), 1e-6);
        assertEquals(4, x.getElement(3), 1e-6);
        // The rest should be close, but only really w/in .5-ish
        assertEquals(1, x.getElement(0), .5);
        assertEquals(2, x.getElement(1), .5);
        assertEquals(5, x.getElement(4), .5);
    }

    @Test
    public void testGettersAndSetters()
    {
        // First, an easy diagonal matrix w/ all diagonals equal
        DiagonalMatrix mat = new DiagonalMatrix(5);
        mat.setElement(0, 0, 2);
        mat.setElement(1, 1, 2);
        mat.setElement(2, 2, 2);
        mat.setElement(3, 3, 3);
        mat.setElement(4, 4, 4);
        double[] vals =
        {
            1, 2, 3, 4, 5
        };
        MatrixVectorMultiplier mvm = new MatrixVectorMultiplier(mat);
        DenseVector b = new DenseVector(vals);

        SteepestDescentMatrixSolver steepDesc = new SteepestDescentMatrixSolver(
            new DenseVector(5), b, 1e-10);
        ConjugateGradientMatrixSolver conjGrad =
            new ConjugateGradientMatrixSolver(new DenseVector(5), b, 1e-10);

        // steepDesc.clone();
        // steepDesc.equals(b);
        // Make sure it clones to the same values, but not the same reference
        assertTrue(steepDesc.clone().equals(steepDesc));
        assertFalse(steepDesc.clone() == steepDesc);
        assertTrue(conjGrad.clone().equals(conjGrad));
        assertFalse(conjGrad.clone() == conjGrad);

        // steepDesc.getInitialGuess();
        // steepDesc.setInitialGuess(b);
        assertTrue(steepDesc.getInitialGuess().isZero());
        assertTrue(conjGrad.getInitialGuess().isZero());
        Vector x0;
        x0 = new SparseVector(5);
        x0.setElement(0, 4);
        x0.setElement(4, 3);
        steepDesc.setInitialGuess(x0);
        conjGrad.setInitialGuess(x0);
        assertEquals(x0, steepDesc.getInitialGuess());
        assertEquals(x0, conjGrad.getInitialGuess());
        x0.zero();
        steepDesc.setInitialGuess(x0);
        conjGrad.setInitialGuess(x0);
        assertTrue(steepDesc.getInitialGuess().isZero());
        assertTrue(conjGrad.getInitialGuess().isZero());

        // steepDesc.getTolerance();
        // steepDesc.setTolerance(tolerance);
        assertEquals(1e-10, steepDesc.getTolerance(), 1e-16);
        assertEquals(1e-10, conjGrad.getTolerance(), 1e-16);
        steepDesc.setTolerance(1e-14);
        conjGrad.setTolerance(1e-14);
        assertEquals(1e-14, steepDesc.getTolerance(), 1e-16);
        assertEquals(1e-14, conjGrad.getTolerance(), 1e-16);

        // steepDesc.getMaxIterations();
        // steepDesc.setMaxIterations(maxIterations);
        steepDesc.setMaxIterations((int) 1e6);
        conjGrad.setMaxIterations((int) 1e6);
        assertEquals((int) 1e6, steepDesc.getMaxIterations());
        assertEquals((int) 1e6, conjGrad.getMaxIterations());
        steepDesc.setMaxIterations(2);
        conjGrad.setMaxIterations(2);
        assertEquals(2, steepDesc.getMaxIterations());
        assertEquals(2, conjGrad.getMaxIterations());

        // steepDesc.getIteration();
        // steepDesc.getResult();
        // steepDesc.isResultValid();
        // steepDesc.learn(null);
        InputOutputPair<Vector, Vector> sd1 = steepDesc.learn(mvm);
        InputOutputPair<Vector, Vector> sd2 = steepDesc.getResult();
        InputOutputPair<Vector, Vector> cg1 = conjGrad.learn(mvm);
        InputOutputPair<Vector, Vector> cg2 = conjGrad.getResult();
        assertFalse(steepDesc.isResultValid());
        assertFalse(conjGrad.isResultValid());
        assertTrue(sd1.equals(sd2));
        assertTrue(cg1.equals(cg2));
        assertEquals(2, steepDesc.getIteration());
        assertEquals(2, conjGrad.getIteration());
        mat.setElement(3, 3, 2);
        mat.setElement(4, 4, 2);
        mvm = new MatrixVectorMultiplier(mat);
        sd1 = steepDesc.learn(mvm);
        sd2 = steepDesc.getResult();
        cg1 = conjGrad.learn(mvm);
        cg2 = conjGrad.getResult();
        assertTrue(steepDesc.isResultValid());
        assertTrue(conjGrad.isResultValid());
        assertTrue(sd1.equals(sd2));
        assertTrue(cg1.equals(cg2));
        assertEquals(1, steepDesc.getIteration());
        assertEquals(1, conjGrad.getIteration());

        // steeDesc.hashCode() -- just call it to make sure it doesn't fail
        steepDesc.hashCode();
    }

    /**
     * Tests that the conjugate gradient solvers equal their clones after
     * learning, when their search direction is still set.
     */
    @Test
    public void testEqualsAfterLearn()
    {
        final DiagonalMatrix mat = new DiagonalMatrix(3);
        mat.setElement(0, 0, 1);
        mat.setElement(1, 1, 2);
        mat.setElement(2, 2, 3);
        final DenseVector b = new DenseVector(new double[] { 1, 2, 3 });

        final ConjugateGradientMatrixSolver conjugateGradient =
            new ConjugateGradientMatrixSolver(new DenseVector(3), b);
        conjugateGradient.learn(new MatrixVectorMultiplier(mat));
        assertTrue(conjugateGradient.equals(conjugateGradient.clone()));

        final ConjugateGradientWithPreconditionerMatrixSolver preconditioned =
            new ConjugateGradientWithPreconditionerMatrixSolver(
                new DenseVector(3), b);
        preconditioned.learn(
            new MatrixVectorMultiplierDiagonalPreconditioner(mat));
        assertTrue(preconditioned.equals(preconditioned.clone()));

        final OverconstrainedConjugateGradientMatrixMinimizer overconstrained =
            new OverconstrainedConjugateGradientMatrixMinimizer(
                new DenseVector(3), b);
        overconstrained.learn(new OverconstrainedMatrixVectorMultiplier(mat));
        assertTrue(overconstrained.equals(overconstrained.clone()));
    }

    /**
     * Tests that learning again gives the same answer, that it leaves the
     * initial guess alone, and that a clone is separate from its original.
     */
    @Test
    public void testLearnAgain()
    {
        final Vector guess = new DenseVector(new double[] { 2, 1 });
        final Vector rhs = new DenseVector(new double[] { 1, 2 });
        final Vector expected =
            new DenseVector(new double[] { 1.0 / 11.0, 7.0 / 11.0 });
        for (final IterativeMatrixSolver<?> solver : createSolvers(guess, rhs))
        {
            final IterativeMatrixSolver<?> clone =
                (IterativeMatrixSolver<?>) solver.clone();
            assertEquals(solver, clone);
            assertEquals(expected, learn(clone).getOutput(), 1e-6);
            assertEquals(guess, solver.getInitialGuess());
            assertEquals(guess, clone.getInitialGuess());

            final Vector first = learn(solver).getOutput();
            assertEquals(expected, first, 1e-6);
            assertTrue(solver.isResultValid());
            assertEquals(guess, solver.getInitialGuess());
            assertEquals(first, learn(solver).getOutput());
            assertTrue(solver.isResultValid());
        }
    }

    /**
     * Tests that both parts of the result are the solution, not the initial
     * guess.
     */
    @Test
    public void testLearnResult()
    {
        final Vector guess = new DenseVector(new double[] { 2, 1 });
        final Vector rhs = new DenseVector(new double[] { 1, 2 });
        final Vector solution =
            new DenseVector(new double[] { 1.0 / 11.0, 7.0 / 11.0 });
        for (final IterativeMatrixSolver<?> solver : createSolvers(guess, rhs))
        {
            final InputOutputPair<Vector, Vector> result = learn(solver);
            assertSame(result, solver.getResult());
            assertEquals(solution, result.getInput(), 1e-6);
            assertEquals(solution, result.getOutput(), 1e-6);
        }
    }

    /**
     * Tests starting from the exact answer, where there is no direction left
     * to move in, and a right-hand side of zero, where that is the default.
     */
    @Test
    public void testExactInitialGuess()
    {
        final Vector exact = new DenseVector(new double[] { 1, 2 });
        final Vector rhs = new DenseVector(new double[] { 6, 7 });
        final Vector zero = new DenseVector(2);
        for (final double tolerance : new double[] { 1e-10, 0.0 })
        {
            for (final IterativeMatrixSolver<?> solver
                : createSolvers(exact, rhs))
            {
                solver.setTolerance(tolerance);
                assertEquals(exact, learn(solver).getOutput());
                assertTrue(solver.isResultValid());
            }
            for (final IterativeMatrixSolver<?> solver
                : createSolvers(zero, zero))
            {
                solver.setTolerance(tolerance);
                assertEquals(zero, learn(solver).getOutput());
                assertTrue(solver.isResultValid());
            }
        }
    }

    /**
     * Tests that a clone has its own listeners.
     */
    @Test
    public void testCloneListeners()
    {
        final Vector zero = new DenseVector(2);
        for (final IterativeMatrixSolver<?> solver : createSolvers(zero, zero))
        {
            final IterativeMatrixSolver<?> clone =
                (IterativeMatrixSolver<?>) solver.clone();
            clone.addIterativeAlgorithmListener(
                new AbstractIterativeAlgorithmListener()
                {
                });
            assertNotEquals(solver, clone);
            assertEquals(0, solver.listeners.size());
            assertEquals(1, clone.listeners.size());
        }
    }

    /**
     * Creates one of each kind of solver.
     *
     * @param guess The initial guess.
     * @param rhs The right-hand side.
     * @return The solvers.
     */
    private static List<IterativeMatrixSolver<?>> createSolvers(
        final Vector guess,
        final Vector rhs)
    {
        return Arrays.asList(
            new SteepestDescentMatrixSolver(guess, rhs, 1e-14, 100),
            new ConjugateGradientMatrixSolver(guess, rhs, 1e-14, 100),
            new ConjugateGradientWithPreconditionerMatrixSolver(
                guess, rhs, 1e-14, 100),
            new OverconstrainedConjugateGradientMatrixMinimizer(
                guess, rhs, 1e-14, 100));
    }

    /**
     * Learns on the matrix with rows (4, 1) and (1, 3).
     *
     * @param solver The solver to use.
     * @return What it learned.
     */
    private static InputOutputPair<Vector, Vector> learn(
        final IterativeMatrixSolver<?> solver)
    {
        final SparseMatrix matrix = new SparseMatrix(2, 2);
        matrix.setElement(0, 0, 4.0);
        matrix.setElement(0, 1, 1.0);
        matrix.setElement(1, 0, 1.0);
        matrix.setElement(1, 1, 3.0);
        if (solver instanceof ConjugateGradientWithPreconditionerMatrixSolver)
        {
            return ((ConjugateGradientWithPreconditionerMatrixSolver) solver)
                .learn(new MatrixVectorMultiplierDiagonalPreconditioner(
                    matrix));
        }
        else if (solver
            instanceof OverconstrainedConjugateGradientMatrixMinimizer)
        {
            return ((OverconstrainedConjugateGradientMatrixMinimizer) solver)
                .learn(new OverconstrainedMatrixVectorMultiplier(matrix));
        }
        else if (solver instanceof ConjugateGradientMatrixSolver)
        {
            return ((ConjugateGradientMatrixSolver) solver)
                .learn(new MatrixVectorMultiplier(matrix));
        }
        else
        {
            return ((SteepestDescentMatrixSolver) solver)
                .learn(new MatrixVectorMultiplier(matrix));
        }
    }

    @Test
    public void exceptionsThrown()
    {
        // First, an easy diagonal matrix w/ all diagonals equal
        DiagonalMatrix mat = new DiagonalMatrix(5);
        mat.setElement(0, 0, 2);
        mat.setElement(1, 1, 2);
        mat.setElement(2, 2, 2);
        mat.setElement(3, 3, 3);
        mat.setElement(4, 4, 4);
        double[] vals =
        {
            1, 2, 3, 4, 5
        };
        MatrixVectorMultiplier mvm = new MatrixVectorMultiplier(mat);
        DenseVector b = new DenseVector(vals);

        SteepestDescentMatrixSolver steepDesc = new SteepestDescentMatrixSolver(
            new DenseVector(3), b, 1e-10);
        ConjugateGradientMatrixSolver conjGrad =
            new ConjugateGradientMatrixSolver(new DenseVector(5), b.subVector(
            0, 3), 1e-10);

        // steepDesc.clone();
        // No exceptions possible
        // steepDesc.equals(b);
        // No exceptions possible
        // steepDesc.getInitialGuess();
        // No exceptions possible
        // steepDesc.getTolerance();
        // No exceptions possible
        // steepDesc.getMaxIterations();
        // No exceptions possible
        // steepDesc.getIteration();
        // No exceptions possible
        // steepDesc.getResult();
        // No exceptions possible
        // steepDesc.isResultValid();
        // No exceptions possible

        // steepDesc.setInitialGuess(b);
        assertThrows(NullPointerException.class,
            () -> steepDesc.setInitialGuess(null));
        assertThrows(NullPointerException.class,
            () -> conjGrad.setInitialGuess(null));

        // steepDesc.setTolerance(tolerance);
        assertThrows(IllegalArgumentException.class,
            () -> steepDesc.setTolerance(-1e12));
        assertThrows(IllegalArgumentException.class,
            () -> conjGrad.setTolerance(-1e12));
        // This is fine
        steepDesc.setTolerance(0);
        conjGrad.setTolerance(0);

        // steepDesc.setMaxIterations(maxIterations);
        assertThrows(IllegalArgumentException.class,
            () -> steepDesc.setMaxIterations(-1));
        assertThrows(IllegalArgumentException.class,
            () -> conjGrad.setMaxIterations(-1));
        assertThrows(IllegalArgumentException.class,
            () -> steepDesc.setMaxIterations(0));
        assertThrows(IllegalArgumentException.class,
            () -> conjGrad.setMaxIterations(0));

        // steepDesc.learn(null);
        assertThrows(DimensionalityMismatchException.class,
            () -> steepDesc.learn(mvm));
        assertThrows(DimensionalityMismatchException.class,
            () -> conjGrad.learn(mvm));
        assertThrows(NullPointerException.class, () -> steepDesc.learn(null));
        assertThrows(NullPointerException.class, () -> conjGrad.learn(null));
    }

    @Test
    public void listenersTest()
    {
        DiagonalMatrix mat = new DiagonalMatrix(5);
        mat.setElement(0, 0, 2);
        mat.setElement(1, 1, 3);
        mat.setElement(2, 2, 4);
        mat.setElement(3, 3, 5);
        mat.setElement(4, 4, 6);
        double[] vals =
        {
            1, 2, 3, 4, 5
        };
        DenseVector b = new DenseVector(vals);
        MatrixVectorMultiplier scale = new MatrixVectorMultiplier(mat);

        TestAlgListener l1 = new TestAlgListener();
        assertFalse(l1.started);
        assertFalse(l1.ended);
        assertEquals(0, l1.numStepStarted);
        assertEquals(0, l1.numStepEnded);
        assertEquals(-1, l1.stopAtStep);

        ConjugateGradientMatrixSolver cg = new ConjugateGradientMatrixSolver(
            new SparseVector(5), b);
        cg.addIterativeAlgorithmListener(l1);
        cg.learn(scale);
        assertTrue(l1.started);
        assertTrue(l1.ended);
        assertEquals(5, l1.numStepStarted);
        assertEquals(5, l1.numStepEnded);
        assertEquals(-1, l1.stopAtStep);
        l1.started = false;
        l1.ended = false;
        l1.numStepStarted = 0;
        l1.numStepEnded = 0;
        l1.stopAtStep = 3;
        cg.learn(scale);
        assertTrue(l1.started);
        assertTrue(l1.ended);
        assertEquals(3, l1.numStepStarted);
        assertEquals(3, l1.numStepEnded);
        assertEquals(3, l1.stopAtStep);
        l1.started = false;
        l1.ended = false;
        l1.numStepStarted = 0;
        l1.numStepEnded = 0;
        l1.stopAtStep = 3;
        cg.removeIterativeAlgorithmListener(l1);
        cg.learn(scale);
        assertFalse(l1.started);
        assertFalse(l1.ended);
        assertEquals(0, l1.numStepStarted);
        assertEquals(0, l1.numStepEnded);
        assertEquals(3, l1.stopAtStep);
    }

    private static class TestAlgListener
        implements IterativeAlgorithmListener
    {

        boolean started = false;

        boolean ended = false;

        int numStepStarted = 0;

        int numStepEnded = 0;

        int stopAtStep = -1;

        @Override
        public void algorithmStarted(IterativeAlgorithm algorithm)
        {
            started = true;
        }

        @Override
        public void algorithmEnded(IterativeAlgorithm algorithm)
        {
            ended = true;
        }

        @Override
        public void stepStarted(IterativeAlgorithm algorithm)
        {
            ++numStepStarted;
            if ((stopAtStep != -1) && (stopAtStep == algorithm.getIteration()))
            {
                ((IterativeMatrixSolver) algorithm).stop();
            }
        }

        @Override
        public void stepEnded(IterativeAlgorithm algorithm)
        {
            ++numStepEnded;
        }

    };

    /**
     * Tests that the diagonal preconditioner needs a square matrix.
     */
    @Test
    public void diagonalPreconditionerNotSquare()
    {
        final IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class, () ->
            new MatrixVectorMultiplierDiagonalPreconditioner(
                MatrixFactory.getDefault().createMatrix(2, 3)));
        assertEquals("m must be square (was 2x3).", error.getMessage());
    }

    /**
     * Creates the matrix for the second differences of a sequence, which has 2
     * on its diagonal and -1 beside it.
     *
     * @param   size
     *      The number of rows and columns.
     * @return
     *      The matrix.
     */
    private static SparseMatrix createSecondDifferences(
        final int size)
    {
        final SparseMatrix result = new SparseMatrix(size, size);
        for (int i = 0; i < size; i++)
        {
            result.setElement(i, i, 2.0);
            if (i > 0)
            {
                result.setElement(i, i - 1, -1.0);
                result.setElement(i - 1, i, -1.0);
            }
        }
        return result;
    }

    /**
     * Tests a problem that takes more than 50 steps, since the solvers compute
     * the residual again from the start every 50.
     */
    @Test
    public void testManyIterations()
    {
        final int size = 60;
        final SparseMatrix matrix = createSecondDifferences(size);
        final Vector start = new DenseVector(size);
        final Vector rhs = new DenseVector(size);
        final Random random = new Random(1);
        for (int i = 0; i < size; i++)
        {
            rhs.setElement(i, random.nextGaussian());
        }

        final double tolerance = 1e-14;
        final int maxIterations = 100000;
        final MatrixVectorMultiplier multiplier =
            new MatrixVectorMultiplier(matrix);
        final SteepestDescentMatrixSolver steepest =
            new SteepestDescentMatrixSolver(
                start, rhs, tolerance, maxIterations);
        assertEquals(rhs,
            matrix.times(steepest.learn(multiplier).getOutput()), 1e-6);
        assertTrue(steepest.isResultValid());
        assertTrue(steepest.getIteration() > 50);

        final ConjugateGradientMatrixSolver conjugate =
            new ConjugateGradientMatrixSolver(
                start, rhs, tolerance, maxIterations);
        assertEquals(rhs,
            matrix.times(conjugate.learn(multiplier).getOutput()), 1e-6);
        assertTrue(conjugate.isResultValid());
        assertTrue(conjugate.getIteration() > 50);
        assertTrue(conjugate.getIteration() < steepest.getIteration());

        final ConjugateGradientWithPreconditionerMatrixSolver preconditioned =
            new ConjugateGradientWithPreconditionerMatrixSolver(
                start, rhs, tolerance, maxIterations);
        assertEquals(rhs, matrix.times(preconditioned.learn(
            new MatrixVectorMultiplierDiagonalPreconditioner(matrix))
            .getOutput()), 1e-6);
        assertTrue(preconditioned.isResultValid());
        assertTrue(preconditioned.getIteration() > 50);

        final OverconstrainedConjugateGradientMatrixMinimizer overconstrained =
            new OverconstrainedConjugateGradientMatrixMinimizer(
                start, rhs, tolerance, maxIterations);
        assertEquals(rhs, matrix.times(overconstrained.learn(
            new OverconstrainedMatrixVectorMultiplier(matrix))
            .getOutput()), 1e-4);
        assertTrue(overconstrained.isResultValid());
        assertTrue(overconstrained.getIteration() > 50);
    }

    /**
     * Tests that the shorter constructors use the default tolerance and number
     * of iterations, and that solvers are only equal to others of their class
     * with the same settings.
     */
    @Test
    public void testConstructorsAndEquals()
    {
        final Vector x = new DenseVector(new double[] {1, 2});
        final Vector b = new DenseVector(new double[] {3, 4});
        new EqualsChecker()
            .addGroup(new SteepestDescentMatrixSolver(x, b),
                new SteepestDescentMatrixSolver(x, b, 1e-10),
                new SteepestDescentMatrixSolver(x, b, 1e-10, 20))
            .addGroup(new SteepestDescentMatrixSolver(x, b, 1e-5))
            .addGroup(new SteepestDescentMatrixSolver(x, b, 1e-10, 5))
            .addGroup(new SteepestDescentMatrixSolver(b, b))
            .addGroup(new SteepestDescentMatrixSolver(x, x))
            .addGroup(new ConjugateGradientMatrixSolver(x, b),
                new ConjugateGradientMatrixSolver(x, b, 1e-10),
                new ConjugateGradientMatrixSolver(x, b, 1e-10, 20))
            .addGroup(new ConjugateGradientMatrixSolver(x, b, 1e-5))
            .addGroup(
                new ConjugateGradientWithPreconditionerMatrixSolver(x, b),
                new ConjugateGradientWithPreconditionerMatrixSolver(
                    x, b, 1e-10),
                new ConjugateGradientWithPreconditionerMatrixSolver(
                    x, b, 1e-10, 20))
            .addGroup(new ConjugateGradientWithPreconditionerMatrixSolver(
                x, b, 1e-5))
            .addGroup(
                new OverconstrainedConjugateGradientMatrixMinimizer(x, b),
                new OverconstrainedConjugateGradientMatrixMinimizer(
                    x, b, 1e-10),
                new OverconstrainedConjugateGradientMatrixMinimizer(
                    x, b, 1e-10, 20))
            .addGroup(new OverconstrainedConjugateGradientMatrixMinimizer(
                x, b, 1e-5))
            .check();
    }

    /**
     * Tests that the equals and hashCode methods of each solver use every
     * field that it changes while it learns, whether or not it is null.
     *
     * @throws IllegalAccessException If a field can't be set.
     */
    @Test
    public void testEqualsFields()
        throws IllegalAccessException
    {
        final Vector guess = new DenseVector(2);
        final Vector rhs = new DenseVector(new double[] {1, 2});
        for (int i = 0; i < createSolvers(guess, rhs).size(); i++)
        {
            final Class<?> type = createSolvers(guess, rhs).get(i).getClass();
            for (final Field field : type.getDeclaredFields())
            {
                // The minimizer computes AtransB from other fields, so its
                // equals method leaves it out.
                if (!field.isSynthetic()
                    && !Modifier.isStatic(field.getModifiers())
                    && !field.getName().equals("AtransB"))
                {
                    checkEqualsField(field, createSolvers(guess, rhs).get(i),
                        createSolvers(guess, rhs).get(i));
                }
            }
            for (final Field field
                : IterativeMatrixSolver.class.getDeclaredFields())
            {
                if (field.getName().equals("x0")
                    || field.getName().equals("rhs")
                    || field.getName().equals("result")
                    || field.getName().equals("listeners"))
                {
                    checkEqualsField(field, createSolvers(guess, rhs).get(i),
                        createSolvers(guess, rhs).get(i));
                }
            }
        }
    }

    /**
     * Checks that two equal solvers differ when one has another value for a
     * field, and are equal again when both have it.
     *
     * @param field The field to set.
     * @param first The first solver.
     * @param second The second solver.
     * @throws IllegalAccessException If the field can't be set.
     */
    private static void checkEqualsField(
        final Field field,
        final IterativeMatrixSolver<?> first,
        final IterativeMatrixSolver<?> second)
        throws IllegalAccessException
    {
        field.setAccessible(true);
        assertEquals(first, second);
        field.set(first, createValue(field));
        assertFalse(field.toString(), first.equals(second));
        assertFalse(field.toString(), second.equals(first));
        assertNotEquals(field.toString(), first.hashCode(), second.hashCode());
        field.set(second, createValue(field));
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        if (!field.getType().isPrimitive())
        {
            // The method must also handle a null on either side.
            field.set(first, null);
            assertFalse(field.toString(), first.equals(second));
            assertFalse(field.toString(), second.equals(first));
            field.set(second, null);
            assertEquals(first, second);
            assertEquals(first.hashCode(), second.hashCode());
        }
    }

    /**
     * Creates a value for a field of a solver. It is equal each time, but is
     * not the same object.
     *
     * @param field The field.
     * @return The value.
     */
    private static Object createValue(
        final Field field)
    {
        final DiagonalMatrix matrix = new DiagonalMatrix(2);
        matrix.setElement(0, 0, 3.0);
        matrix.setElement(1, 1, 4.0);
        final Vector vector = new DenseVector(new double[] {5, 6});
        final Class<?> type = field.getType();
        if (type == double.class)
        {
            return 7.0;
        }
        else if (type == Vector.class)
        {
            return vector;
        }
        else if (type == Set.class)
        {
            return Collections.singleton("listener");
        }
        else if (type == OverconstrainedMatrixVectorMultiplier.class)
        {
            return new OverconstrainedMatrixVectorMultiplier(matrix);
        }
        else if (MatrixVectorMultiplier.class.isAssignableFrom(type))
        {
            return new MatrixVectorMultiplierDiagonalPreconditioner(matrix);
        }
        else
        {
            return DefaultInputOutputPair.create(vector, vector);
        }
    }

    /**
     * Tests the classes that multiply a vector by a matrix.
     */
    @Test
    public void testMultipliers()
    {
        final SparseMatrix matrix = new SparseMatrix(3, 2);
        matrix.setElement(0, 0, 1.0);
        matrix.setElement(1, 0, 2.0);
        matrix.setElement(1, 1, 3.0);
        matrix.setElement(2, 1, -1.0);
        final Vector input = new DenseVector(new double[] {1, 2});
        final Vector product = new DenseVector(new double[] {1, 8, -2});

        final MatrixVectorMultiplier multiplier =
            new MatrixVectorMultiplier(matrix);
        assertEquals(product, multiplier.evaluate(input), 0.0);
        assertTrue(multiplier.canEvaluateAgainst(input, product));
        assertFalse(multiplier.canEvaluateAgainst(product, product));
        assertFalse(multiplier.canEvaluateAgainst(input, input));

        // This one multiplies by the matrix and then its transpose.
        final OverconstrainedMatrixVectorMultiplier overconstrained =
            new OverconstrainedMatrixVectorMultiplier(matrix);
        final Vector expected = new DenseVector(new double[] {17, 26});
        assertEquals(expected, overconstrained.transposeMult(product), 0.0);
        assertEquals(expected, overconstrained.evaluate(input), 0.0);
        assertThrows(IllegalArgumentException.class,
            () -> new OverconstrainedMatrixVectorMultiplier(
                matrix.transpose()));

        // They have their own copy of the matrix.
        final SparseMatrix other = new SparseMatrix(3, 2);
        matrix.setElement(0, 0, 100.0);
        assertEquals(product, multiplier.evaluate(input), 0.0);
        matrix.setElement(0, 0, 1.0);
        assertEquals(multiplier, new MatrixVectorMultiplier(matrix));
        assertEquals(multiplier.hashCode(),
            new MatrixVectorMultiplier(matrix).hashCode());
        assertNotEquals(multiplier, new MatrixVectorMultiplier(other));
        assertNotEquals(multiplier, null);
        assertEquals(overconstrained,
            new OverconstrainedMatrixVectorMultiplier(matrix));
        assertEquals(overconstrained.hashCode(),
            new OverconstrainedMatrixVectorMultiplier(matrix).hashCode());
        assertNotEquals(overconstrained,
            new OverconstrainedMatrixVectorMultiplier(other));
        assertNotEquals(overconstrained, multiplier);
    }

    /**
     * Tests that the diagonal preconditioner needs a square matrix with no
     * zeros on its diagonal.
     */
    @Test
    public void testDiagonalPreconditionerBadMatrix()
    {
        assertThrows(IllegalArgumentException.class,
            () -> new MatrixVectorMultiplierDiagonalPreconditioner(
                new SparseMatrix(3, 2)));
        final DiagonalMatrix matrix = new DiagonalMatrix(2);
        matrix.setElement(0, 0, 1.0);
        assertThrows(IllegalArgumentException.class,
            () -> new MatrixVectorMultiplierDiagonalPreconditioner(matrix));
    }

}
