package linearprogramming;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * Encodes a maximum fow problem
 * Given a flow network {@link FlowNetwork}, the goal is to find the flow on all edges {@link FlowEdge} maximizing
 * the flow passing from the source {@link FlowNetwork#source()} until the sink {@link FlowNetwork#sink()}
 *
 * This is encoded as a linear program, by initializing the matrices A, b and c suitable for
 * solving the problem through a simplex solver {@link LinearProgramming}
 */
public class FlowMatrices
{
    // Matrices of the problem: maximize cx s.t. Ax <= b
    final double[][] A;
    final double[] b;
    final double[] c;
    private final FlowNetwork network;

    /**
     * Creates the matrices A, b and c from a flow network
     * The network is assumed to have only one source {@link FlowNetwork#source()}
     * and one sink {@link FlowNetwork#sink()}
     *
     * @param network flow network that needs to be modeled as a linear program
     */
    public FlowMatrices(FlowNetwork network)
    {
        this.network = network;

        int nbEdges = network.E();
        int nbVertex = network.V();
        int source = network.source();
        int sink = network.sink();

        // nbVertex - 2 for flow conservation constraint at each vertex (excluding source and sink)
        // 2 * nbEdges for capacity constraints (upper and lower bounds on flow)
        int m = 2 * nbEdges + nbVertex - 2;

        this.A = new double[m][nbEdges];
        this.b = new double[m];
        this.c = new double[nbEdges];

        int[] nodeIndex = new int[nbVertex];
        int index = 0;
        for (int v = 0; v < nbVertex; v++)
        {
            if (v == source || v == sink) { continue; }
            nodeIndex[v] = index++;
        }

        int edgeIdx = 0;
        for (FlowEdge edge : network.edges())
        {
            // Constrain : Flow ≤ capacity
            A[2 * edgeIdx][edgeIdx] = 1.0;
            b[2 * edgeIdx] = edge.capacity();

            // Constrain : -Flow ≤ 0
            A[2 * edgeIdx + 1][edgeIdx] = -1.0;
            b[2 * edgeIdx + 1] = 0.0;

            // Maximise the flow that enter to the sink
            if (edge.to() == sink) { c[edgeIdx] = 1.0; }

            // Constrain : Sum_OUT - Sum_IN = 0
            if (edge.from() != source) { A[2 * nbEdges + nodeIndex[edge.from()]][edgeIdx] = 1.0; }
            if (edge.to() != sink)     { A[2 * nbEdges + nodeIndex[edge.to()]][edgeIdx] = -1.0; }

            edgeIdx++;
        }
    }

    /**
     * Assign the flow passing through the {@link FlowEdge} in the solution
     * You are supposed to assign the flow from the provided {@code solution} only
     *
     * @param solution optimal primal solution from the linear program
     *                 this is retrieved through a {@link LinearProgramming#primal()} call by using
     *                 the A, B and C matrices from the formulation
     * @return flow network where the flow across all edges is set according to the primal solution
     */
    public FlowNetwork assignFlow(double[] solution)
    {
        // Initialize a new FlowNetwork with the same number of vertices as the original network
        FlowNetwork result = new FlowNetwork(network.V());

        // Set source and sink in the new network
        result.addSource(network.source());
        result.addSink(network.sink());

        // Iterate through the original network's edges and assign flows based on solution array
        int edgeIdx = 0;
        for (FlowEdge edge : network.edges())
        {
            // Retrieve the corresponding flow value from the solution array
            double flow = solution[edgeIdx];
            // Create and add a new FlowEdge with the original capacity and computed flow
            result.addEdge(new FlowEdge(edge.from(), edge.to(), edge.capacity(), flow));
            edgeIdx++;
        }
        return result;
    }

    public static void main(String[] args)
    {
        String directoryPath = "data/Flow/";
        File folder = new File(directoryPath);
        File[] listOfFiles = folder.listFiles();

        List<String> instances = new ArrayList<>();
        for (File file : listOfFiles)
        {
            if (file.isFile() && file.getName().endsWith(".txt") && !file.getName().equals("example.txt")) { instances.add(file.getPath()); }
        }

        double[] solvingTimes = new double[50];
        for (int i = 0; i < instances.size(); i++)
        {
            try {
                FlowNetwork G = FlowNetwork.fromFile(instances.get(i));

                long startTime = System.nanoTime();

                FlowMatrices matrices = new FlowMatrices(G); // Transform the problem in LP form
                LinearProgramming simplex = new LinearProgramming(matrices.A, matrices.b, matrices.c);
                // double[] solution = simplex.primal();
                // FlowNetwork flowAssigned = matrices.assignFlow(solution); // Assign the flow

                long endTime = System.nanoTime();

                double duration = (endTime - startTime) / 1_000_000_000.0;
                solvingTimes[i] = duration;

                System.out.println(i + " - Instance: " + instances.get(i) + " | Max Flow: " + simplex.value() + " | Time: " + duration + " seconds");

            } catch (Exception e) {
                System.err.println("Error processing instance: " + instances.get(i));
                e.printStackTrace();
            }
        }

        writeResultsToFile("solving_times_FlowMatrices_LP.txt", solvingTimes);
    }

    private static void writeResultsToFile(String filename, double[] solvingTimes)
    {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename)))
        {
            writer.write(Arrays.toString(solvingTimes));
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error writing to file: " + filename);
            e.printStackTrace();
        }
    }
}