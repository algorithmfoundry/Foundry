/*
 * File:            DataDistributionExample.java
 * Authors:         Justin Basilico
 * Project:         Cognitive Foundry
 *
 * Copyright 2026 Cognitive Foundry. All rights reserved.
 */

package examples;

import gov.sandia.cognition.collection.LongMap;
import gov.sandia.cognition.statistics.distribution.DefaultCountDistribution;
import gov.sandia.cognition.statistics.distribution.DefaultDataDistribution;
import gov.sandia.cognition.statistics.distribution.LogDataDistribution;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * This example demonstrates how to use distributions over data, which keep a
 * value for each key along with the total, and how to choose between them:
 * <ul>
 * <li>{@link DefaultCountDistribution} counts how often things happen.</li>
 * <li>{@link DefaultDataDistribution} adds up weights, which can be
 *     fractions.</li>
 * <li>{@link LogDataDistribution} is for values that can be too small or too
 *     large for a {@code double}, such as likelihoods.</li>
 * </ul>
 *
 * @author  Justin Basilico
 * @since   4.1.0
 */
public class DataDistributionExample
{

    /**
     * The main method where execution begins.
     *
     * @param   arguments
     *      The command-line arguments (ignored).
     */
    public static void main(
        final String... arguments)
    {
        // Lets say we wrote down the weather in Seattle each day.
        final List<String> days = Arrays.asList(
            "rain", "rain", "cloud", "rain", "sun",
            "cloud", "rain", "cloud", "rain", "sun");

        // Version 1:
        // Count how often each kind of weather happened. The counts are whole
        // numbers, so use a count distribution.
        final DefaultCountDistribution<String> seattle =
            new DefaultCountDistribution<>(days);
        System.out.println("Days of rain: " + seattle.get("rain")
            + " of " + seattle.getTotal());

        // It can be updated as more data arrives. A key that has not been
        // seen has a count of zero, so there is no need to check for it.
        System.out.println("Days of snow: " + seattle.get("snow"));
        seattle.increment("snow");
        seattle.increment("rain", 9);

        // The fraction is the count divided by the total.
        for (LongMap.Entry<String> entry : seattle.entrySet())
        {
            System.out.println("    " + entry.getKey() + ": "
                + entry.getValue() + " days, fraction "
                + seattle.getFraction(entry.getKey()));
        }
        System.out.println("Most common: " + seattle.getMaxValueKey());
        System.out.println("Top two: " + seattle.getTopValueKeys(2));
        System.out.println("Entropy: " + seattle.getEntropy());

        // It is a distribution, so we can also sample from it.
        final Random random = new Random(1);
        System.out.println("Random days: " + seattle.sample(random, 5));

        // Version 2:
        // Now lets say that recent days matter more, so each day has a weight
        // that is 10% less than the day after it. The weights are not whole
        // numbers, so use a data distribution, which works the same way but
        // with double values.
        final DefaultDataDistribution<String> recent =
            new DefaultDataDistribution<>();
        double weight = 1.0;
        for (int i = days.size() - 1; i >= 0; i--)
        {
            recent.increment(days.get(i), weight);
            weight *= 0.9;
        }
        System.out.println("Weight of rain: " + recent.get("rain")
            + " of " + recent.getTotal());
        System.out.println("Recent fraction of rain: "
            + recent.getFraction("rain"));

        // Version 3:
        // Someone gives us the weather for 1,000 days, but not which city it
        // is from. We can find out how likely each city is by multiplying
        // together the fractions for each day.
        final DefaultCountDistribution<String> phoenix =
            new DefaultCountDistribution<>();
        phoenix.set("sun", 16);
        phoenix.set("cloud", 2);
        phoenix.set("rain", 1);
        phoenix.set("snow", 1);
        final List<String> mystery = seattle.sample(random, 1000);

        // Using the values directly does not work. They get so small that
        // both of them become zero.
        final DefaultDataDistribution<String> direct =
            new DefaultDataDistribution<>(Arrays.asList("Seattle", "Phoenix"));
        for (String day : mystery)
        {
            direct.set("Seattle",
                direct.get("Seattle") * seattle.getFraction(day));
            direct.set("Phoenix",
                direct.get("Phoenix") * phoenix.getFraction(day));
        }
        System.out.println("Using the values: Seattle "
            + direct.get("Seattle") + ", Phoenix " + direct.get("Phoenix"));

        // A log data distribution stores the logarithms of the values, so
        // they stay accurate. Multiplying the values is adding their
        // logarithms. Both cities start out with a value of one, which means
        // that they are equally likely.
        final LogDataDistribution<String> cities =
            new LogDataDistribution<>(Arrays.asList("Seattle", "Phoenix"));
        for (String day : mystery)
        {
            cities.setLog("Seattle",
                cities.getLog("Seattle") + seattle.getLogFraction(day));
            cities.setLog("Phoenix",
                cities.getLog("Phoenix") + phoenix.getLogFraction(day));
        }
        System.out.println("Using logarithms: Seattle "
            + cities.getLog("Seattle") + ", Phoenix "
            + cities.getLog("Phoenix"));

        // The fractions are the probability of each city given the data.
        System.out.println("Most likely city: " + cities.getMaxValueKey()
            + ", probability " + cities.getFraction("Seattle"));
    }

}
