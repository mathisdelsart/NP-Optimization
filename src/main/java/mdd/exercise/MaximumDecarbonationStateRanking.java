package mdd.exercise;

import mdd.framework.heuristics.StateRanking;

/** 
 * This is the class where you will define a heuristic to compare two nodes and
 * pick the most promising of the two.
 */
public final class MaximumDecarbonationStateRanking implements StateRanking<MaximumDecarbonationState>
{
    @Override
    public int compare(MaximumDecarbonationState o1, MaximumDecarbonationState o2)
    {
        return o2.availableSites.cardinality() - o1.availableSites.cardinality();
    }
}