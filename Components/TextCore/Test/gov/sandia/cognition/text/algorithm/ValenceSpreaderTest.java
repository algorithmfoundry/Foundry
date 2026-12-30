
package gov.sandia.cognition.text.algorithm;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * A couple of basic tests. These are most useful for running and looking at the
 * results to try to understand what the algorithm does. They are very hard to
 * make "realistic" enough to truly test that the spread is done correctly. So,
 * don't be surprised when some of the results are different than you might
 * expect.
 *
 * NOTE: For a more robust test, look at the ValenceAnewExample code in the
 * Examples project.
 *
 * @author jdwendt
 */
public class ValenceSpreaderTest
{

    /**
     * Loads the input terms into a set and returns the set.
     *
     * @param terms The terms to add
     * @return A set composed of all of the input terms
     */
    private static Set<String> toSet(String... terms)
    {
        Set<String> ret = new HashSet<String>(terms.length);
        for (String s : terms)
        {
            ret.add(s);
        }

        return ret;
    }

    /**
     * Simple helper that creates four "nice" and four "mean" documents. As each
     * document is very short, there may be insufficient connectivity to
     * properly spread values.
     *
     * @param v The solver to put the data into
     */
    private static void fillData(ValenceSpreader<String, String> v)
    {
        // Note that the terms overlap a bit in the different nice and mean groups
        v.addDocumentTermOccurrences("nice1", toSet("awesome", "cool",
            "fantastic", "buddy", "the", "of"));
        v.addDocumentTermOccurrences("nice2", toSet("bff", "friends", "amigos",
            "compadres", "with", "the", "of"));
        v.addDocumentTermOccurrences("nice3", toSet("awesome", "friends",
            "compadre", "amigo", "the", "of"));
        v.addDocumentTermOccurrences("nice4", toSet("cool", "amigo",
            "compadre", "amigo", "the", "of"));
        v.addDocumentTermOccurrences("mean1", toSet("jerk", "bum", "freak",
            "meany", "the", "of"));
        v.addDocumentTermOccurrences("mean2", toSet("moron", "dummy", "loser",
            "dimwit", "the", "of"));
        v.addDocumentTermOccurrences("mean3", toSet("bum", "loser", "zombie",
            "braindead", "the", "of"));
        v.addDocumentTermOccurrences("mean4", toSet("freak", "dummy", "zombie",
            "braindead", "the", "of"));
    }

    /**
     * Prints the input map to standard out.
     *
     * @param scores The map to print
     */
    private void printMap(Map<String, Double> scores)
    {
        for (Map.Entry<String, Double> e : scores.entrySet())
        {
            System.out.println(e.getKey() + " --> " + e.getValue());
        }
    }

    /**
     * A simple test that creates a set of "documents", assigns scores to a few
     * terms, and then prints the resulting scores from the full algorithm.
     */
    @Test
    public void basicTermSpreadTest()
    {
        System.out.println("Term Test!!");
        ValenceSpreader<String, String> v = new ValenceSpreader<String, String>();
        fillData(v);
        v.addWeightedTerm("jerk", -1);
        v.addWeightedTerm("moron", -1);
        v.addWeightedTerm("meany", -1);
        v.addWeightedTerm("bff", 1);
        v.addWeightedTerm("awesome", 1);
        v.addWeightedTerm("fantastic", 1);

        ValenceSpreader.Result<String, String> r = v.spreadValence();
        System.out.println("Documents:");
        printMap(r.documentWeights);
        System.out.println("Terms:");
        printMap(r.termWeights);

        // Make sure the documents connected to the labeled terms get the same
        // valence range
        assertTrue(r.documentWeights.get("nice2") >= .9);
        assertTrue(r.documentWeights.get("nice1") >= .9);
        assertTrue(r.documentWeights.get("mean2") <= -.9);
        assertTrue(r.documentWeights.get("mean1") <= -.9);
        // Make sure companion words in the same documents get similar valences
        assertTrue(r.termWeights.get("bum") <= -.5);
        assertTrue(r.termWeights.get("freak") <= -.5);
        assertTrue(r.termWeights.get("dummy") <= -.5);
        assertTrue(r.termWeights.get("loser") <= -.5);
        assertTrue(r.termWeights.get("cool") >= .5);
        assertTrue(r.termWeights.get("buddy") >= .5);
        assertTrue(r.termWeights.get("friends") >= .5);
        assertTrue(r.termWeights.get("fantastic") >= .5);
    }

    /**
     * A simple test that creates a set of "documents", assigns scores to a few
     * documents, and then prints the resulting scores from the full algorithm.
     */
    @Test
    public void basicDocumentSpreadTest()
    {
        System.out.println("Document Test!!");
        ValenceSpreader<String, String> v = new ValenceSpreader<String, String>();
        fillData(v);
        v.addWeightedDocument("mean1", -1);
        v.addWeightedDocument("mean2", -1);
        v.addWeightedDocument("mean4", -1);
        v.addWeightedDocument("nice1", 1);
        v.addWeightedDocument("nice2", 1);
        v.addWeightedDocument("nice4", 1);

        ValenceSpreader.Result<String, String> r = v.spreadValence();
        System.out.println("Documents:");
        printMap(r.documentWeights);
        System.out.println("Terms:");
        printMap(r.termWeights);

        // Make sure the terms connected to the labeled documents get the same
        // valence range
        assertTrue(r.termWeights.get("bum") <= -.4);
        assertTrue(r.termWeights.get("freak") <= -.4);
        assertTrue(r.termWeights.get("jerk") <= -.4);
        assertTrue(r.termWeights.get("moron") <= -.4);
        assertTrue(r.termWeights.get("dummy") <= -.4);
        assertTrue(r.termWeights.get("loser") <= -.4);
        assertTrue(r.termWeights.get("cool") >= .4);
        assertTrue(r.termWeights.get("awesome") >= .4);
        assertTrue(r.termWeights.get("fantastic") >= .4);
        assertTrue(r.termWeights.get("bff") >= .4);
        assertTrue(r.termWeights.get("friends") >= .4);
        assertTrue(r.termWeights.get("amigos") >= .4);
        // Make sure companion documents get similar valences
        assertTrue(r.documentWeights.get("nice3") >= .4);
        assertTrue(r.documentWeights.get("mean3") <= -.4);
    }

    /**
     * Tests settings, trusts and powers that are not positive.
     */
    @Test
    public void testBadArguments()
    {
        final ValenceSpreader<String, String> instance =
            new ValenceSpreader<String, String>();
        assertThrows(IllegalArgumentException.class, () ->
            instance.setNumThreads(0));
        assertThrows(IllegalArgumentException.class, () ->
            instance.setIterativeSolverTolerance(0.0));
        assertThrows(IllegalArgumentException.class, () ->
            instance.setIterativeSolverTolerance(Double.NaN));
        assertThrows(IllegalArgumentException.class, () ->
            instance.addWeightedTerm("a", 1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () ->
            instance.addWeightedTerm("a", 1.0, Double.NaN));
        assertThrows(IllegalArgumentException.class, () ->
            instance.addWeightedDocument("a", 1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () ->
            instance.spreadValence(0));
    }

    /**
     * Tests that scores for terms and documents that were never added are not
     * used.
     */
    @Test
    public void testUnknownTermAndDocument()
    {
        final ValenceSpreader<String, String> expected =
            new ValenceSpreader<String, String>();
        fillData(expected);
        expected.addWeightedDocument("nice1", 1.0);
        expected.addWeightedDocument("mean1", -1.0);

        final ValenceSpreader<String, String> instance =
            new ValenceSpreader<String, String>();
        fillData(instance);
        instance.addWeightedDocument("nice1", 1.0);
        instance.addWeightedDocument("mean1", -1.0);
        instance.addWeightedTerm("unknown", 1.0);
        instance.addWeightedDocument("unknown", 1.0);

        final ValenceSpreader.Result<String, String> expectedResult =
            expected.spreadValence();
        final ValenceSpreader.Result<String, String> result =
            instance.spreadValence();
        assertEquals(expectedResult.termWeights, result.termWeights);
        assertEquals(expectedResult.documentWeights, result.documentWeights);
    }

    /**
     * Tests that centering gives the same answer as scores that already go
     * from -1 to 1, for scores with any signs.
     */
    @Test
    public void testCenterWeightsRangeSigns()
    {
        final ValenceSpreader.Result<String, String> expected =
            spreadScores(-1.0, 0.0, 1.0, false);
        assertSameResult(expected, spreadScores(-3.0, -2.0, -1.0, true));
        assertSameResult(expected, spreadScores(-2.0, 0.0, 2.0, true));
        assertSameResult(expected, spreadScores(1.0, 5.0, 9.0, true));
    }

    /**
     * Tests that scores that are all the same are centered to zero, since
     * there is no range to spread them over.
     */
    @Test
    public void testCenterWeightsRangeSameScores()
    {
        final ValenceSpreader.Result<String, String> expected =
            spreadScores(0.0, 0.0, 0.0, false);
        assertSameResult(expected, spreadScores(4.0, 4.0, 4.0, true));
        assertSameResult(expected, spreadScores(-4.0, -4.0, -4.0, true));
    }

    /**
     * Spreads the scores of three terms, along with two documents whose
     * scores are already centered.
     *
     * @param low The score for "jerk".
     * @param middle The score for "cool".
     * @param high The score for "awesome".
     * @param center True to center the scores first.
     * @return The result.
     */
    private static ValenceSpreader.Result<String, String> spreadScores(
        final double low,
        final double middle,
        final double high,
        final boolean center)
    {
        final ValenceSpreader<String, String> instance =
            new ValenceSpreader<String, String>();
        fillData(instance);
        instance.setNumThreads(1);
        instance.addWeightedTerm("jerk", low);
        instance.addWeightedTerm("cool", middle);
        instance.addWeightedTerm("awesome", high);
        instance.addWeightedDocument("mean1", -1.0);
        instance.addWeightedDocument("nice1", 1.0);
        if (center)
        {
            instance.centerWeightsRange();
        }
        return instance.spreadValence();
    }

    /**
     * Checks that two results have the same weights, and that they are finite.
     *
     * @param expected The expected result.
     * @param actual The actual result.
     */
    private static void assertSameResult(
        final ValenceSpreader.Result<String, String> expected,
        final ValenceSpreader.Result<String, String> actual)
    {
        assertEquals(expected.termWeights, actual.termWeights);
        assertEquals(expected.documentWeights, actual.documentWeights);
        for (final double weight : actual.termWeights.values())
        {
            assertTrue(Double.isFinite(weight));
        }
    }


    /**
     * Tests that giving each term a weight of one is the same as only giving
     * the terms, and that a larger weight brings a term closer to its document.
     */
    @Test
    public void testAddDocumentTermWeights()
    {
        final ValenceSpreader<String, String> occurrences =
            new ValenceSpreader<String, String>();
        final ValenceSpreader<String, String> ones =
            new ValenceSpreader<String, String>();
        final ValenceSpreader<String, String> uneven =
            new ValenceSpreader<String, String>();
        final String[] documents = {"good", "bad"};
        for (final String document : documents)
        {
            occurrences.addDocumentTermOccurrences(document,
                toSet("shared", document + " term"));
            final Map<String, Double> weights = new HashMap<String, Double>();
            weights.put("shared", 1.0);
            weights.put(document + " term", 1.0);
            ones.addDocumentTermWeights(document, weights);
            // The spreader has its own copy of the weights.
            weights.put("shared", "good".equals(document) ? 5.0 : 1.0);
            uneven.addDocumentTermWeights(document, weights);
        }
        for (final ValenceSpreader<String, String> instance
            : Arrays.asList(occurrences, ones, uneven))
        {
            instance.setNumThreads(1);
            instance.setIterativeSolverTolerance(1e-12);
            instance.addWeightedDocument("good", 1.0);
            instance.addWeightedDocument("bad", -1.0);
        }

        final ValenceSpreader.Result<String, String> expected =
            occurrences.spreadValence();
        final ValenceSpreader.Result<String, String> result =
            ones.spreadValence();
        assertEquals(expected.termWeights, result.termWeights);
        assertEquals(expected.documentWeights, result.documentWeights);
        assertEquals(0.0, result.termWeights.get("shared"), 1e-5);
        assertTrue(
            uneven.spreadValence().termWeights.get("shared") > 0.1);
    }

    /**
     * Tests that centering scores from 1 to 9 is the same as giving them from
     * -1 to 1.
     */
    @Test
    public void testCenterWeightsRange()
    {
        final ValenceSpreader<String, String> expected =
            new ValenceSpreader<String, String>();
        fillData(expected);
        expected.setNumThreads(1);
        expected.addWeightedTerm("jerk", -1.0);
        expected.addWeightedTerm("cool", 0.0, 2.0);
        expected.addWeightedTerm("awesome", 1.0);
        expected.addWeightedDocument("mean1", -1.0);
        expected.addWeightedDocument("nice1", 1.0);

        final ValenceSpreader<String, String> instance =
            new ValenceSpreader<String, String>();
        fillData(instance);
        instance.setNumThreads(1);
        instance.addWeightedTerm("jerk", 1.0);
        instance.addWeightedTerm("cool", 5.0, 2.0);
        instance.addWeightedTerm("awesome", 9.0);
        instance.addWeightedDocument("mean1", 0.0);
        instance.addWeightedDocument("nice1", 4.0);
        instance.centerWeightsRange();

        final ValenceSpreader.Result<String, String> expectedResult =
            expected.spreadValence();
        final ValenceSpreader.Result<String, String> result =
            instance.spreadValence();
        assertEquals(expectedResult.termWeights, result.termWeights);
        assertEquals(expectedResult.documentWeights, result.documentWeights);
    }

}
