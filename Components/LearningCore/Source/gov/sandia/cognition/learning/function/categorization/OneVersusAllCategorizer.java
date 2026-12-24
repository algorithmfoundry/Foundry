/*
 * File:            OneVersusAllCategorizer.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package gov.sandia.cognition.learning.function.categorization;

import gov.sandia.cognition.annotation.PublicationReference;
import gov.sandia.cognition.annotation.PublicationType;
import gov.sandia.cognition.collection.CollectionUtil;
import gov.sandia.cognition.learning.algorithm.AbstractBatchLearnerContainer;
import gov.sandia.cognition.learning.algorithm.BatchLearner;
import gov.sandia.cognition.learning.algorithm.SupervisedBatchLearner;
import gov.sandia.cognition.learning.data.DatasetUtil;
import gov.sandia.cognition.learning.data.DefaultWeightedValueDiscriminant;
import gov.sandia.cognition.learning.data.InputOutputPair;
import gov.sandia.cognition.util.ArgumentChecker;
import gov.sandia.cognition.util.ObjectUtil;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * An adapter that allows binary categorizers to be used for multi-category
 * problems by having one binary categorizer for each category, which separates
 * it from all the others. The category whose binary categorizer gives the
 * highest score is chosen.
 *
 * The scores are compared as they are, so the binary categorizers should give
 * scores on similar scales, as ones from the same learner usually do.
 *
 * @param   <InputType>
 *      The type of the input to categorize.
 * @param   <CategoryType>
 *      The type of the output categories.
 * @author  Justin Basilico
 * @since   4.1.0
 * @see     BinaryVersusCategorizer
 */
@PublicationReference(
    author={"Ryan Rifkin", "Aldebaro Klautau"},
    title="In Defense of One-Vs-All Classification",
    type=PublicationType.Journal,
    publication="Journal of Machine Learning Research",
    year=2004,
    pages={101, 141},
    url="http://www.jmlr.org/papers/v5/rifkin04a.html")
public class OneVersusAllCategorizer<InputType, CategoryType>
    extends AbstractDiscriminantCategorizer<InputType, CategoryType, Double>
{

    /** Maps each category to the binary categorizer that gives its score. */
    protected Map<CategoryType, DiscriminantBinaryCategorizer<? super InputType>>
        binaryCategorizers;

    /**
     * Creates a new {@link OneVersusAllCategorizer} with no categories.
     */
    public OneVersusAllCategorizer()
    {
        this(new LinkedHashSet<>(), new LinkedHashMap<>());
    }

    /**
     * Creates a new {@link OneVersusAllCategorizer} with the given categories
     * and binary categorizers.
     *
     * @param   categories
     *      The possible output categories.
     * @param   binaryCategorizers
     *      The mapping of each category to the binary categorizer that
     *      separates it from the others. Cannot be null.
     */
    public OneVersusAllCategorizer(
        final Set<CategoryType> categories,
        final Map<CategoryType, DiscriminantBinaryCategorizer<? super InputType>> binaryCategorizers)
    {
        super(categories);

        this.setBinaryCategorizers(binaryCategorizers);
    }

    @Override
    public OneVersusAllCategorizer<InputType, CategoryType> clone()
    {
        final OneVersusAllCategorizer<InputType, CategoryType> clone =
            (OneVersusAllCategorizer<InputType, CategoryType>) super.clone();

        clone.binaryCategorizers = new LinkedHashMap<>();
        for (final Map.Entry<CategoryType, DiscriminantBinaryCategorizer<? super InputType>> entry
            : this.binaryCategorizers.entrySet())
        {
            clone.binaryCategorizers.put(
                entry.getKey(), ObjectUtil.cloneSmart(entry.getValue()));
        }

        return clone;
    }

    /**
     * Finds the category with the highest score for the given input. Ties are
     * broken by taking the first category with the highest score. A score that
     * is NaN is ignored.
     *
     * @param   input
     *      The input to categorize.
     * @return
     *      The category and its score, or null if no category has a score. If
     *      there is only one category, it is returned with a score of 1.0.
     */
    @Override
    public DefaultWeightedValueDiscriminant<CategoryType> evaluateWithDiscriminant(
        final InputType input)
    {
        if (this.categories.size() == 1)
        {
            // There is only one category, so there is nothing to compare.
            return DefaultWeightedValueDiscriminant.create(
                CollectionUtil.getFirst(this.categories), 1.0);
        }

        DefaultWeightedValueDiscriminant<CategoryType> result = null;
        for (final Map.Entry<CategoryType, DiscriminantBinaryCategorizer<? super InputType>> entry
            : this.binaryCategorizers.entrySet())
        {
            final double score = entry.getValue().evaluateAsDouble(input);
            if (   !Double.isNaN(score)
                && (result == null || score > result.getWeight()))
            {
                // This is the best category so far.
                result = DefaultWeightedValueDiscriminant.create(
                    entry.getKey(), score);
            }
        }

        return result;
    }

    /**
     * Gets the mapping of each category to the binary categorizer that
     * separates it from the others.
     *
     * @return
     *      The mapping of categories to their binary categorizers.
     */
    public Map<CategoryType, DiscriminantBinaryCategorizer<? super InputType>> getBinaryCategorizers()
    {
        return this.binaryCategorizers;
    }

    /**
     * Sets the mapping of each category to the binary categorizer that
     * separates it from the others.
     *
     * @param   binaryCategorizers
     *      The mapping of categories to their binary categorizers. Cannot be
     *      null.
     */
    public void setBinaryCategorizers(
        final Map<CategoryType, DiscriminantBinaryCategorizer<? super InputType>> binaryCategorizers)
    {
        ArgumentChecker.assertIsNotNull("binaryCategorizers", binaryCategorizers);
        this.binaryCategorizers = binaryCategorizers;
    }

    /**
     * A learner for the {@link OneVersusAllCategorizer}. For each category, it
     * learns a binary categorizer where the examples of that category are true
     * and all the others are false. Any example weights are passed on to the
     * binary learner.
     *
     * To use a learner that produces a scalar function, such as logistic
     * regression, wrap it in a
     * {@link ScalarFunctionToBinaryCategorizerAdapter.Learner}.
     *
     * @param   <InputType>
     *      The input to learn from and the input to the learned categorizer.
     * @param   <CategoryType>
     *      The type of categories to learn from.
     */
    public static class Learner<InputType, CategoryType>
        extends AbstractBatchLearnerContainer<BatchLearner<? super Collection<? extends InputOutputPair<? extends InputType, Boolean>>, ? extends DiscriminantBinaryCategorizer<? super InputType>>>
        implements SupervisedBatchLearner<InputType, CategoryType, OneVersusAllCategorizer<InputType, CategoryType>>
    {

        /**
         * Creates a new {@link OneVersusAllCategorizer.Learner} with no
         * initial binary categorizer learner.
         */
        public Learner()
        {
            this(null);
        }

        /**
         * Creates a new {@link OneVersusAllCategorizer.Learner} with the given
         * binary categorizer learner.
         *
         * @param   learner
         *      The learner to use to separate each category from the others.
         */
        public Learner(
            final BatchLearner<? super Collection<? extends InputOutputPair<? extends InputType, Boolean>>, ? extends DiscriminantBinaryCategorizer<? super InputType>> learner)
        {
            super(learner);
        }

        @Override
        public OneVersusAllCategorizer<InputType, CategoryType> learn(
            final Collection<? extends InputOutputPair<? extends InputType, CategoryType>> data)
        {
            final Set<CategoryType> categories =
                DatasetUtil.findUniqueOutputs(data);
            final Map<CategoryType, DiscriminantBinaryCategorizer<? super InputType>> binaryCategorizers =
                new LinkedHashMap<>();

            if (categories.size() > 1)
            {
                for (final CategoryType category : categories)
                {
                    // Learn to separate this category from all the others.
                    final Collection<InputOutputPair<InputType, Boolean>> binaryData =
                        DatasetUtil.transformOutputs(data, (
                            final CategoryType output) ->
                                ObjectUtil.equalsSafe(category, output));
                    binaryCategorizers.put(category,
                        this.getLearner().learn(binaryData));
                }
            }
            // else - There are no other categories to separate from.

            return new OneVersusAllCategorizer<>(
                categories, binaryCategorizers);
        }

    }

}
