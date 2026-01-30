package localsearch;

import util.tsp.TSPInstance;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a candidate solution for the TSP problem
 */
public class Candidate
{
    // The tour of the candidate solution from the first city
    // to the last, the first and last city is not repeated
    private ArrayList<Integer> tour; // A permutation of the cities from 0 to n-1

    private TSPInstance tsp;
    private double cost;

    public Candidate(TSPInstance tsp, List<Integer> tour)
    {
        this.tsp = tsp;
        this.tour = new ArrayList<>(tour);
        // Only called once at initialisation and updated using twoOptDelta at each move
        this.cost = computeCost();
    }

    public TSPInstance getTsp() { return tsp; }

    public double getCost() { return cost; }

    public void setCost(double newCost) { cost = newCost; }

    /**
     * return the index of the city that is after the city placed at index 'idx'
     * @param the index of the city
     * @return an int that is the index of the next city
     */
    private int getNextIdx(int idx) { return (idx + 1) % tour.size(); }

    /**
     *returns the city that is after the city placed at index index
     * @param index
     * @return an int that is the next city
     */
    public int getSucc(int idx) { return tour.get(getNextIdx(idx)); }

    /**
     * Computes the cost of the solution.
     * The cost of the solution is the sum of the distances between each city in the tour.
     * This method is called only once at the initialization of the solution and then updated using twoOptDelta at each move.
     * @param none
     * @return the cost of the solution
     */
    public double computeCost()
    {
        double totalCost = 0;
        for (int i = 0; i < tour.size(); i++) { totalCost += tsp.distance(tour.get(i), getSucc(i)); }
        return totalCost;
    }

    /**
     * Compute the delta of the 2-opt move between idx1 and idx2
     *
     * @param idx1 the first index (excluded)
     * @param idx2 > idx1, the second index (included)
     * @return the delta of the 2-opt move, that is the cost after the move minus the cost before the move
     */
    public double twoOptDelta(int idx1, int idx2)
    {
        double oldCost = tsp.distance(tour.get(idx1), getSucc(idx1)) + tsp.distance(tour.get(idx2), getSucc(idx2));
        double newCost = tsp.distance(tour.get(idx1), tour.get(idx2)) + tsp.distance(getSucc(idx1), getSucc(idx2));
        return newCost - oldCost;
    }

    /**
     * Apply the 2-opt move by reverting the order of the cities between
     * idx1 (excluded) and idx2 (included) if idx1 > idx2 they need to be swapped
     * and also update the cost of the solution
     * @param idx1 the first index (excluded)
     * @param idx2 the second index (included)
     * @return void
     */
    public void twoOpt(int idx1, int idx2)
    {
        if (idx1 > idx2)
        {
            int tmp = idx1;
            idx1 = idx2;
            idx2 = tmp;
        }

        this.cost += twoOptDelta(idx1, idx2);

        for (int i = 0; i < (idx2 - idx1 + 1) / 2; i++)
        {
            int tmp = this.tour.get(getNextIdx(idx1 + i));
            this.tour.set(getNextIdx(idx1 + i), this.tour.get(idx2 - i));
            this.tour.set(idx2 - i, tmp);
        }
    }

    public List<Integer> getTour() { return tour; }

    @Override
    public Candidate clone() { return new Candidate(tsp, this.tour); }

    // To Debug and check if the implementation is correct
    public static void main(String[] args)
    {
        List<Integer> listTour = new ArrayList<>();
        TSPInstance instance = new TSPInstance("data/TSP/instance_10_0.xml");
        listTour.add(0); listTour.add(1);
        listTour.add(2); listTour.add(3);
        listTour.add(4); listTour.add(5);
        listTour.add(6); listTour.add(7);
        listTour.add(8); listTour.add(9);
        Candidate candidate = new Candidate(instance, listTour);

        System.out.println(candidate.getTour());

        System.out.println(candidate.computeCost());
        System.out.println(candidate.getCost());

        candidate.twoOpt(1, 4);
        System.out.println(candidate.getTour());

        System.out.println(candidate.computeCost());
        System.out.println(candidate.getCost());

        candidate.twoOpt(7, 2);
        System.out.println(candidate.getTour());

        System.out.println(candidate.computeCost());
        System.out.println(candidate.getCost());
    }
}