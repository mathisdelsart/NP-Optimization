package mdd.exercise;

import java.util.BitSet;

/**
 * This is the class where you will define the STATE part of
 * your model to solve the maximum decarbonation problem.
 * 
 * PS: 
 * Do not forget to give a correct implementation for the
 * equals() and hashCode() methods.
 */
public final class MaximumDecarbonationState
{
    BitSet availableSites;

    public MaximumDecarbonationState(BitSet availableSites)
    {
        this.availableSites = availableSites;
    }

    @Override
    public boolean equals(final Object o)
    {
        if (this == o) { return true; }
        if (o instanceof MaximumDecarbonationState)
        {
            final MaximumDecarbonationState other = (MaximumDecarbonationState) o;
            return this.availableSites.equals(other.availableSites);
        }
        return false;
    }

    @Override
    public int hashCode() { return this.availableSites.hashCode(); }
}