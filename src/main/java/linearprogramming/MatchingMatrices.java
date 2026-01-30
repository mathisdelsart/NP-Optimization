package linearprogramming;

import java.util.*;

/**
 * Encodes a maximum cardinality matching problem
 * Given a bipartite undirected graph {@link Graph}, its set of edges {@link Edge} and vertices, the goal is to find
 * the biggest set of edges ({@link Graph#edges()} or {@link Graph#uniqueEdges()})
 * that can be selected without having common vertices
 *
 * This problem is very similar to the {@link FlowMatrices}. There are 2 main ways to solve it:
 *  - do it from scratch
 *  - transform the problem to a {@link FlowMatrices} one and benefit from your already implemented function(s)
 *
 * This is encoded as a linear program, by initializing the matrices A, b and c suitable for
 * solving the problem through a simplex solver {@link LinearProgramming}
 */
public class MatchingMatrices
{
    // Matrices of the problem: maximize cx s.t. Ax <= b
    final double[][] A;
    final double[] b;
    final double[] c;
    private final Graph graph;
    private final List<Edge> edges;

    /**
     * Creates the matrices A, b and c from a maximum cardinality matching graph
     * The graph is assumed to be bipartite
     * @param graph maximum cardinality matching that needs to be modeled as a linear program
     */
    public MatchingMatrices(Graph graph)
    {
        this.graph = graph;
        edges = new ArrayList<>();

        int nbVertex = graph.V();
        int nbEdges = graph.E();

        // Initialize b, where b[i] = 1 for each vertex 'i' since each vertex can be matched with at most one edge.
        b = new double[nbVertex];
        Arrays.fill(b, 1);

        // Initialize c, where c[j] = 1 for all edges since we aim to maximize the sum of selected edges.
        c = new double[2 * nbEdges];
        Arrays.fill(c, 1);

        // Initialize matrix A, where A[i][j] = 1 if vertex 'i' is connected to edge 'j'.
        // Each row corresponds to a vertex, and each column corresponds to an edge.
        A = new double[nbVertex][2 * nbEdges];
        int edgeIdx = 0;
        for (Edge edge : graph.edges())
        {
            A[edge.v()][edgeIdx] = 1; // Constraint for vertex v of the edge
            A[edge.w()][edgeIdx] = 1; // Constraint for vertex w of the edge

            edges.add(edge);
            edgeIdx++;
        }
    }

    /**
     * Given the solution from the {@link LinearProgramming} created based on the problem,
     * tells if an edge has been selected in the matching
     *
     * @param solution optimal primal solution from the linear program
     *                 this is retrieved through a {@link LinearProgramming#primal()} call by using
     *                 the A, B and C matrices from the formulation
     * @param edge edge for which the selection must be told
     * @return true if the edge is selected in the solution
     */
    public boolean isEdgeSelected(double[] solution, Edge edge)
    {
        // Get index of the edge in the list
        int edgeIdx = edges.indexOf(edge);
        // Return true if the edge is selected in the solution
        return edgeIdx != -1 && solution[edgeIdx] == 1;
    }

    public static void main(String[] args)
    {
        Edge[] edges = new Edge[] {
                new Edge(0, 4),
                new Edge(1, 5),
                new Edge(1, 6),
                new Edge(2, 7),
                new Edge(3, 7),
        };
        Graph instance = Graph.bipartite(8, edges);
        MatchingMatrices matrices = new MatchingMatrices(instance);  // Transform the problem in LP form
        LinearProgramming simplex = new LinearProgramming(matrices.A, matrices.b, matrices.c);
        System.out.println("max matching = " + simplex.value());
        double[] solution = simplex.primal();
        System.out.println(edges[2] + " is" + (matrices.isEdgeSelected(solution, edges[2]) ? "" : " not") + " selected ");
    }
}