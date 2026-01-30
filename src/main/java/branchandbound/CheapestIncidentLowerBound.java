package branchandbound;

import java.util.ArrayList;
import java.util.List;

/**
 * Compute the cheapest incident edges lower bound for the TSP
 * For each node, the cheapest incoming edge is selected.
 * The sum of these edges is a lower bound on the TSP
 */
public class CheapestIncidentLowerBound implements TSPLowerBound
{
    public CheapestIncidentLowerBound() { }

    @Override
    public TSPLowerBoundResult compute(double[][] distanceMatrix, boolean[][] excludedEdges)
    {
        int n = distanceMatrix.length;
        List<Edge> edges = new ArrayList<>();
        double lb = 0.0;

        for (int i = 0; i < n; i++)
        {
            double minDist = Double.MAX_VALUE;
            int selectedNode = -1;

            for (int j = 0; j < n; j++)
            {
                if (j != i && !excludedEdges[j][i] && distanceMatrix[j][i] < minDist)
                {
                    minDist = distanceMatrix[j][i];
                    selectedNode = j;
                }
            }

            if (selectedNode == -1) { continue; } // All the incident edges are excluded

            edges.add(new Edge(selectedNode, i, minDist));
            lb += minDist;
        }

        return new TSPLowerBoundResult(lb, edges);
    }
}
