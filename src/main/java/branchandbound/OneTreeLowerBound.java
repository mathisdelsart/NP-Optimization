package branchandbound;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

/**
 * A lower bound on the TSP based on the 1-tree relaxation
 * A minimum 1-tree is composed of the edges:
 * - that belong to the minimum spanning-tree that spans all
 *   nodes of the graph (independently of their direction), except the node 0.
 * - the two edges that connect the node 0 to the two
 *   closest nodes (also independently of their direction).
 */
public class OneTreeLowerBound implements TSPLowerBound
{
    int rootNode = 0;
    int startNode = 1; // Excluding the rootNode

    @Override
    public TSPLowerBoundResult compute(double[][] distMatrix, boolean[][] excluded)
    {
        // Calculate the Minimum Spanning Tree (MST) excluding the rootNode.
        List<Edge> edges = MST(distMatrix, excluded);

        // Get the two lowest-cost edges connected to rootNode.
        List<Edge> additionalEdges = getTwoLowestCosts(distMatrix[rootNode], excluded, rootNode);
        edges.addAll(additionalEdges);

        // Calculate the lower bound by summing the costs of the edges.
        double lb = edges.stream().mapToDouble(Edge::cost).sum();

        return new TSPLowerBoundResult(lb, edges);
    }

    private List<Edge> MST(double[][] distMatrix, boolean[][] excluded)
    {
        boolean[] included = new boolean[distMatrix.length];
        List<Edge> mstEdges = new ArrayList<>();
        PriorityQueue<Edge> queue = new PriorityQueue<>();

        included[startNode] = true;
        enqueueAvailableEdges(startNode, queue, distMatrix[startNode], included, excluded);

        // Prim's algorithm
        while (!queue.isEmpty())
        {
            Edge currEdge = queue.poll();
            int v1 = currEdge.v1();
            int v2 = currEdge.v2();

            if (included[v1] && included[v2]) { continue; }

            mstEdges.add(currEdge);

            if (!included[v1])
            {
                included[v1] = true;
                enqueueAvailableEdges(v1, queue, distMatrix[v1], included, excluded);
            }
            else
            {
                included[v2] = true;
                enqueueAvailableEdges(v2, queue, distMatrix[v2], included, excluded);
            }
        }

        return mstEdges;
    }

    private void enqueueAvailableEdges(int v, PriorityQueue<Edge> queue, double[] distArray, boolean[] included, boolean[][] excluded)
    {
        for (int j = startNode; j < distArray.length; j++)
        {
            if (j != v && !edgeExcluded(v, j, excluded) && !included[j])
            {
                queue.add(new Edge(v, j, distArray[j]));
            }
        }
    }

    private boolean edgeExcluded(int v1, int v2, boolean[][] excluded) { return excluded[v1][v2] && excluded[v2][v1]; }

    private List<Edge> getTwoLowestCosts(double[] distRootNode, boolean[][] excluded, int rootNode)
    {
        double[] lowestCosts = {Double.MAX_VALUE, Double.MAX_VALUE};
        int[] finalNodes = {-1, -1};

        for (int j = 0; j < distRootNode.length; j++)
        {
            if (j == rootNode || edgeExcluded(rootNode, j, excluded)) { continue; }

            double cost = distRootNode[j];

            if (cost < lowestCosts[0])
            {
                lowestCosts[1] = lowestCosts[0];
                finalNodes[1]  = finalNodes[0];
                lowestCosts[0] = cost;
                finalNodes[0]  = j;
            }
            else if (cost < lowestCosts[1])
            {
                lowestCosts[1] = cost;
                finalNodes[1]  = j;
            }
        }

        List<Edge> edges = new ArrayList<>();

        if (finalNodes[1] == -1)
        {
            if (finalNodes[0] == -1) { return edges; } // All edges adjacent to rootNode are excluded
            edges.add(new Edge(rootNode, finalNodes[0], lowestCosts[0]));
            return edges; // Only one adjacent edge to rootNode is not excluded
        }

        edges.add(new Edge(rootNode, finalNodes[0], lowestCosts[0]));
        edges.add(new Edge(rootNode, finalNodes[1], lowestCosts[1]));
        return edges;
    }
}
