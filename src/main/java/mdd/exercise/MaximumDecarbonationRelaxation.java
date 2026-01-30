package mdd.exercise;

import java.util.BitSet;
import java.util.Iterator;

import mdd.framework.core.Decision;
import mdd.framework.core.Relaxation;
import util.decarbonation.MaximumDecarbonationInstance;

/**
 * In this class you will implement a relaxation of the the maximum decarbonation
 * problem model that you have defined.
 */
public final class MaximumDecarbonationRelaxation implements Relaxation<MaximumDecarbonationState>
{
    /** The instance of the problem we want to solve */
    private final int nbSites;
    
    /** 
     * Creates the DP model based on a given instance
     * @param instance the actual problem instance which is going to be solved
     */
    public MaximumDecarbonationRelaxation(final MaximumDecarbonationInstance instance)
    {
        this.nbSites = instance.nbSites();
    }

    @Override
    public MaximumDecarbonationState mergeStates(final Iterator<MaximumDecarbonationState> states)
    {
        MaximumDecarbonationState mergeState = new MaximumDecarbonationState(new BitSet(this.nbSites));
        if (!states.hasNext()) { return mergeState; }
        mergeState.availableSites.or(states.next().availableSites);
        while (states.hasNext()) { mergeState.availableSites.and(states.next().availableSites); }
        return mergeState;
    }

    @Override
    public int relaxEdge(final MaximumDecarbonationState from, final MaximumDecarbonationState to, final MaximumDecarbonationState merged, final Decision d, final int cost)
    {
        return cost;
    }
}