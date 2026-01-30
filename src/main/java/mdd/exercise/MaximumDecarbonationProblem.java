package mdd.exercise;

import java.util.*;

import mdd.framework.core.Decision;
import mdd.framework.core.Problem;
import util.decarbonation.MaximumDecarbonationInstance;

/**
 * In this class you will model the maximum decarbonation problem that is
 * described in your assignment.
 * You can use it more easily with the methods defined in {@link Example}
 */
public final class MaximumDecarbonationProblem implements Problem<MaximumDecarbonationState>
{
    /** The instance of the problem we want to solve */
    private final MaximumDecarbonationInstance instance;
    private final List<BitSet> precalculatedNeighbors;

    /** 
     * Creates the DP model based on a given instance
     * @param instance the actual problem instance which is going to be solved
     */
    public MaximumDecarbonationProblem(final MaximumDecarbonationInstance instance)
    {
        this.instance = instance;
        this.precalculatedNeighbors = new ArrayList<>(this.nbVars());
        for (int i = 1; i <= this.nbVars(); i++)
        {
            this.precalculatedNeighbors.add(instance.neighbors(i));
        }
    }

    @Override
    public int nbVars() { return this.instance.nbSites(); }

    @Override
    public MaximumDecarbonationState initialState()
    {
        return new MaximumDecarbonationState(new BitSet(this.nbVars()));
    }

    @Override
    public int initialValue() { return 0; }

    @Override
    public Iterator<Integer> domain(final MaximumDecarbonationState state, final int var)
    {
        return (!state.availableSites.get(var)) ? Arrays.asList(1, 0).iterator() : Arrays.asList(0).iterator();
    }

    @Override
    public MaximumDecarbonationState transition(final MaximumDecarbonationState state, final Decision decision)
    {
        MaximumDecarbonationState newState = this.initialState();
        newState.availableSites.or(state.availableSites);
        newState.availableSites.set(decision.var());
        if (decision.val() == 1) { newState.availableSites.or(precalculatedNeighbors.get(decision.var())); }
        return newState;
    }

    @Override
    public int transitionCost(final MaximumDecarbonationState state, final Decision decision) { return decision.val(); }
}