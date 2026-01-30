package dynamicprogramming;

import java.util.Objects;

public class TSPState extends State {

    int currCity;
    /*
     Source : https://www.geeksforgeeks.org/travelling-salesman-problem-using-dynamic-programming/
     Inspired by the implementation of representing the set of visited cities as integers using bit manipulation for optimization.
     Example : visitedCities = 10 = 0b001010 => only the city 1 and 3 has been visited.
     */
    int visitedCities;

    public TSPState(int currCity, int visitedCities)
    {
        this.currCity = currCity;
        this.visitedCities = visitedCities;
    }

    @Override
    int hash() { return Objects.hash(this.currCity, visitedCities); }

    @Override
    boolean isEqual(State s)
    {
        if (!(s instanceof TSPState)) { return false; }
        TSPState state = (TSPState) s;
        return this.currCity == state.currCity && this.visitedCities == state.visitedCities;
    }
}
