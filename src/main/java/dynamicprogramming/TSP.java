package dynamicprogramming;

import java.util.LinkedList;
import java.util.List;

import util.tsp.TSPInstance;

public class TSP extends Model<TSPState>
{
    TSPInstance instance;
    TSPState root;
    int startCity = 0; // Assuming the salesman starts at city 0

    public TSP(TSPInstance instance)
    {
        this.instance = instance;
        this.root = new TSPState(startCity, 1);
    }

    @Override
    boolean isBaseCase(TSPState state)
    {
        /*
        Source : I knew the approach but used ChatGPT for assistance with the binary
        implementation of the formula "(1 << n) - 1".
        Example : if n is equal to 5, the result is "11111"
         */
        return state.visitedCities == (1 << this.instance.n) - 1;
    }

    @Override
    double getBaseCaseValue(TSPState state)
    {
        return this.instance.distanceMatrix[state.currCity][startCity];
    }

    @Override
    TSPState getRootState() { return root; }

    private boolean isAlreadyVisited(TSPState state, int city)
    {
        return (state.visitedCities & (1 << city)) != 0;
    }

    @Override
    List<Transition<TSPState>> getTransitions(TSPState state)
    {
        List<Transition<TSPState>> transitions = new LinkedList<>();

        if (this.isBaseCase(state))
        {
            transitions.add(new Transition<>(
                    new TSPState(startCity, state.visitedCities),
                    startCity,
                    this.instance.distanceMatrix[state.currCity][startCity]
            ));
            return transitions;
        }

        for (int nextCity = 0; nextCity < this.instance.n; nextCity++)
        {
            if (!isAlreadyVisited(state, nextCity))
            {
                int newCitiesVisited = state.visitedCities | (1 << nextCity);
                transitions.add(new Transition<>(
                        new TSPState(nextCity, newCitiesVisited),
                        nextCity,
                        this.instance.distanceMatrix[state.currCity][nextCity]
                ));
            }
        }
        return transitions;
    }

    @Override
    boolean isMaximization() { return false; }   
}
