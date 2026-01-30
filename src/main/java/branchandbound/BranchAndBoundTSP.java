package branchandbound;

import util.tsp.TSPInstance;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static branchandbound.BranchAndBoundTSP.distances;
import static branchandbound.BranchAndBoundTSP.lbAlgorithm;
import static branchandbound.BranchAndBoundTSP.startCity;
import static branchandbound.BranchAndBoundTSP.nbCities;

public class BranchAndBoundTSP
{
    /**
     * Entry point for your Branch and Bound TSP Solver
     *
     * You must use the BrandAndBound class without modifying it (except possibly to compute the gap).
     * Have a look at @see {@link branchandbound.BranchAndBoundKnapsack} for an example.
     * As you will see, you have to implement your own State/Node class.
     *
     * You are free to choose your state representation.
     * This is part of the difficulty of the exercise.
     * Choose one representation that makes it easy to generate the successors of a node.
     *
     * @param instance an instance for the TSP
     * @param lbAlgo a lower-bound algorithm for TSP that computes a one-tree
     * @return the list of edges in the optimal solution
     */

    // Static variable for distance matrix, lower bound algorithm, starting city and the number of cities.
    // Accessible from both BranchAndBoundTSP and NodeTSP
    public static double[][] distances;
    public static TSPLowerBound lbAlgorithm;
    public static int startCity = 0;
    public static int nbCities;

    public static List<Edge> optimize(TSPInstance instance, TSPLowerBound lbAlgo)
    {
        boolean[][] excludedEdges = new boolean[instance.n][instance.n];
        int visitedCities = 1;
        lbAlgorithm = lbAlgo;
        distances = instance.distanceMatrix;
        nbCities = distances.length;

        NodeTSP root = new NodeTSP(startCity, visitedCities, 0.0, excludedEdges, null);
        OpenNodes<NodeTSP> openNodes = new DepthFirstOpenNodes<>();
        // OpenNodes<NodeTSP> openNodes = new BestFirstOpenNodes<>();
        // OpenNodes<NodeTSP> openNodes = new DepthFirstBestFirstOpenNodes<>();
        openNodes.add(root);

        AtomicReference<NodeTSP> bestSolution = new AtomicReference<>(root);
        BranchAndBound.minimize(openNodes, node -> bestSolution.set(node.getState()));

        return bestSolution.get().getPath();
    }

    public static void main(String[] args) { }
}

class NodeTSP implements Node<NodeTSP>
{
    private final int currCity;
    private final int visitedCities;
    private final double cost;
    private final boolean[][] excludedEdges;
    protected final NodeTSP parent;

    public NodeTSP(int currCity, int visitedCities, double cost, boolean[][] excludedEdges, NodeTSP parent)
    {
        this.visitedCities = visitedCities;
        this.cost = cost;
        this.currCity = currCity;
        this.excludedEdges = excludedEdges;
        this.parent = parent;
    }

    @Override
    public int depth() { return Integer.bitCount(visitedCities); }

    @Override
    public boolean isSolutionCandidate() { return depth() == nbCities; }

    @Override
    public double objectiveFunction() { return updateCost(startCity); }

    @Override
    public double lowerBound() { return lbAlgorithm.compute(distances, excludedEdges).lb(); }

    @Override
    public NodeTSP getState() { return this; }

    @Override
    public List<Node<NodeTSP>> children()
    {
        List<Node<NodeTSP>> children = new ArrayList<>();

        if (visitedCities == (1 << nbCities) - 1)
        {
            boolean[][] excluded = copyMatrix();
            children.add(new NodeTSP(startCity, visitedCities, updateCost(startCity), excluded, this));
            return children;
        }

        for (int nextCity = 0; nextCity < nbCities; nextCity++)
        {
            if (!isAlreadyVisited(nextCity))
            {
                boolean[][] excluded = copyMatrix();
                if (currCity != startCity)
                {
                    for (int i = 0; i < nbCities; i++)
                    {
                        if (i != startCity && i != nextCity && i != parent.currCity)
                        {
                            excluded[currCity][i] = true;
                            excluded[i][currCity] = true;
                        }
                    }
                } else { excluded[nextCity][startCity] = true; }
                children.add(new NodeTSP(nextCity, updateVisitedCities(nextCity), updateCost(nextCity), excluded, this));
            }
        }

        return children;
    }

    //** Additional private methods **//

    private boolean[][] copyMatrix()
    {
        boolean[][] excluded = new boolean[nbCities][nbCities];
        for (int i = 0; i < nbCities; i++) { System.arraycopy(excludedEdges[i], 0, excluded[i], 0, nbCities); }
        return excluded;
    }


    private double updateCost(int nextCity) { return cost + distances[currCity][nextCity]; }

    private int updateVisitedCities(int nextCity) { return visitedCities | (1 << nextCity); }

    private boolean isAlreadyVisited(int city) { return (visitedCities & (1 << city)) != 0; }

    public List<Edge> getPath()
    {
        Stack<Edge> stack = new Stack<>();
        for (NodeTSP currNode = this; currNode.parent != null; currNode = currNode.parent)
        {
            int v1 = currNode.parent.currCity;
            int v2 = currNode.currCity;
            stack.push(new Edge(v1, v2, distances[v1][v2]));
        }

        List<Edge> edges = new ArrayList<>();
        while (!stack.isEmpty()) { edges.add(stack.pop()); }
        edges.add(new Edge(currCity, startCity, distances[currCity][startCity]));

        return edges;
    }
}
