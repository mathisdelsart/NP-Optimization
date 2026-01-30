package branchandbound;

import util.tsp.TSPInstance;

import java.util.*;

public class HeldKarpLowerBound implements TSPLowerBound
{
    public HeldKarpLowerBound() {}

    public static void main(String[] args)
    {
        HeldKarpLowerBound lbAlgo = new HeldKarpLowerBound();
        String filename = "data/TSP/instance_30_0.xml";
        TSPInstance instance = new TSPInstance(filename);
        int n = instance.distanceMatrix.length;
        boolean[][] excludedEdges = new boolean[n][n];
        lbAlgo.compute(instance.distanceMatrix, excludedEdges);
    }

    @Override
    public TSPLowerBoundResult compute(double[][] distanceMatrix, boolean[][] excludedEdges)
    {
        OneTreeLowerBound oneTreeLbAlgo = new OneTreeLowerBound();
        TSPLowerBoundResult result;
        int n = distanceMatrix.length;
        double[] multipliers = new double[n];
        double lamda = 0.1;
        double curr_lb;
        double lb = 0.0;
        double best_lb = 0.0;
        List<Edge> optimal_edges = new ArrayList<>();
        double epsilon = 1e-6;

        while (lamda >= epsilon)
        {
            double[][] newDistMatrix = copyMatrix(distanceMatrix);
            update_weight(newDistMatrix, multipliers);

            result = oneTreeLbAlgo.compute(newDistMatrix, excludedEdges);
            curr_lb = result.lb();
            optimal_edges = result.edges();

            if (curr_lb <= lb) { lamda *= 0.9; }

            int[] degrees = getDegrees(optimal_edges);
            int denominator = (int) Arrays.stream(degrees)
                    .mapToDouble(degree -> Math.pow(degree - 2, 2))
                    .sum();

            if (denominator == 0) { best_lb = Math.max(curr_lb, best_lb); break; }

            // double mu = 0.01;
            double mu = (lamda * lb) / denominator;
            for (int i = 0; i < n; i++) { multipliers[i] += mu * (2 - degrees[i]); }

            lb = curr_lb;
            best_lb = Math.max(lb, best_lb);
        }

        return new TSPLowerBoundResult(best_lb, optimal_edges);
    }

    private int[] getDegrees(List<Edge> oneTree)
    {
        int[] degrees = new int[oneTree.size()];
        for (Edge e: oneTree) { degrees[e.v1()] += 1; degrees[e.v2()] += 1; }
        return degrees;
    }

    private double[][] copyMatrix(double[][] matrix)
    {
        int n = matrix.length;
        double[][] copy = new double[n][n];
        for (int i = 0; i < n; i++) { System.arraycopy(matrix[i], 0, copy[i], 0, n); }
        return copy;
    }

    private void update_weight(double[][] distMatrix, double[] multipliers)
    {
        int n = distMatrix.length;
        for (int i = 0; i < n; i++)
        {
            for (int j = 0; j < n; j++)
            {
                distMatrix[i][j] -= multipliers[i] + multipliers[j];
            }
        }
    }
}