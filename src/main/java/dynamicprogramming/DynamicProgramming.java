package dynamicprogramming;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import util.Solution;

public class DynamicProgramming<S extends State>
{
    Model<S> model;                        // The dynamic programming model to solve
    HashMap<State, Double> table;          // Table to store the best value found for each state
    Solution solution;

    /**
     * Creates a DynamicProgramming object for the given problem
     * @param model the DP problem to solve
     */
    public DynamicProgramming(Model<S> model)
    {
        this.model = model;
        this.table = new HashMap<>();
        this.solution = null;
    }

    /**
     * Computes the optimal solution of the DP problem and returns the Solution object
     * @return the solution containing the objective value and the decisions taken
     */
    public Solution getSolution()
    {
        S rootState = this.model.getRootState();
        getValueForState(rootState); // Compute the table
        this.solution = this.rebuildSolution();
        return this.solution;
    }

    /**
     * Computes the optimal solution for a given state of the DP model
     * @param state a state of the DP model
     * @return the value of the optimal solution for the given state
     */
    private double getValueForState(S state)
    {
        if (this.table.containsKey(state)) { return this.table.get(state); }
        if (this.model.isBaseCase(state))
        {
            double baseValue = this.model.getBaseCaseValue(state);
            this.table.put(state, baseValue);
            return baseValue;
        }

        double bestValue = this.model.isMaximization() ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
        List<Transition<S>> transitions = this.model.getTransitions(state);

        for (Transition<S> t : transitions)
        {
            S successor = t.getSuccessor();
            double value = this.getValueForState(successor) + t.getValue(); // Recurrence formula
            bestValue = this.model.isMaximization() ? Math.max(value, bestValue) : Math.min(value, bestValue);
        }

        this.table.put(state, bestValue);
        return bestValue;
    }

    /**
     * Recomputes and returns the optimal solution of the DP problem and the set of decisions taken to obtain it
     * @return the optimal solution of the DP problem and the set of decisions taken to obtain it
     */
    private Solution rebuildSolution()
    {
        S state = this.model.getRootState();
        List<Integer> decisions = new LinkedList<>();
        double optimalValue = 0.0;

        while (!this.model.isBaseCase(state))
        {
            double bestValue = this.table.get(state);
            Transition<S> bestTransition = null;

            // Finding the best transition
            for (Transition<S> t : this.model.getTransitions(state))
            {
                S successor = t.getSuccessor();
                double value = this.table.get(successor) + t.getValue();
                if (value == bestValue) { bestTransition = t; break; }
            }

            if (bestTransition == null)  { throw new IllegalStateException("No valid transition found."); }

            decisions.add(bestTransition.getDecision());
            state = bestTransition.getSuccessor();
            optimalValue += bestTransition.getValue();
        }

        optimalValue += this.model.getBaseCaseValue(state);
        return new Solution(optimalValue, decisions);
    }
}

/**
 * Interface for describing a dynamic programming model
 */
abstract class Model<S extends State>
{
    /**
     * Returns true if the state is a base case of the dynamic programming model
     * @return true if the state is a base case of the dynamic programming model
     */
    abstract boolean isBaseCase(S state);

    /**
     * Returns the value of the base case
     * @return the value of the base case
     */
    abstract double getBaseCaseValue(S state);

    /**
     * Returns the root state of the dynamic programming model, the one that represents the whole problem
     * @return the root state of the dynamic programming model
     */
    abstract S getRootState();

    /**
     * Returns the list of transitions from the given state
     * @return the list of transitions from the given state
     */
    abstract List<Transition<S>> getTransitions(S state);

    /**
     * Returns true if the problem is a maximization
     * @return true if the problem is a maximization
     */
    abstract boolean isMaximization();
}

/**
 * State interface for dynamic programming
 * Equivalent states should have equal hash values
 */
abstract class State
{
    /**
     * Computes a hash value that uniquely identifies a state of the dynamic programming model
     * Equivalent states should thus have equal hash values
     * Hint: use Objects.hash(...) with the fields related to the dynamic programming state
     * @return a hash of the state
     */
    abstract int hash();

    /**
     * Returns true if both states are equal, needed in case of collisions in the hash table
     * @return true if both states are equal
     */
    abstract boolean isEqual(State state);
    
    @Override
    public int hashCode() {
        return this.hash();
    }

    @Override
    public boolean equals(Object o)
    {
        if (o instanceof State)
        {
            State state = (State) o;
            return isEqual(state);
        }
        return false;
    }

}

/**
 * Class representing a transition in the dynamic programming model
 */
class Transition<S extends State>
{
    private S successor;
    private int decision;
    private double value;

    public Transition(S successor, int decision, double value)
    {
        this.successor = successor;
        this.decision = decision;
        this.value = value;
    }

    public S getSuccessor() {
        return successor;
    }

    public int getDecision() {
        return decision;
    }

    public double getValue() {
        return value;
    }
}