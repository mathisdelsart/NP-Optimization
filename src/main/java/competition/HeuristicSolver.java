package competition;

import java.lang.management.ManagementFactory;
import java.util.*;

public class HeuristicSolver extends Solver
{
    private final int n; // Number of nodes
    private final int m; // Number of paths

    public HeuristicSolver(PathSelectionInstance problem)
    {
        super(problem);
        n = problem.n;
        m = problem.m;
    }

    /*
     * Evaluate a path based on the number of new nodes it covers and the number of new pairs it distinguishes.
     * The evaluation is normalized and weighted to give more importance to coverage and distinction.
     * The path size is penalized to avoid selecting large paths that cover few new nodes.
     * The weights were chosen empirically to give good results.
     * 
     * Parameters:
     * - pathIndex: Index of the path to evaluate.
     * - coveredNodes: BitSet representing the nodes that have already been covered.
     * - distinguishablesPairs: BitSet representing the pairs of nodes that have already been distinguished.
     * 
     * Returns:
     * - The evaluation of the path.
     */
    private double evaluatePath(int pathIndex, BitSet coveredNodes, BitSet distinguishablesPairs)
    {
        // Compute new coverage and distinction
        Path path = problem.getPath(pathIndex);
        BitSet newCoverage = (BitSet) path.nodes.clone();
        newCoverage.andNot(coveredNodes);
        int newCoverageCount = newCoverage.cardinality();

        BitSet newDistinction = path.getDistinguishedSet(n);
        newDistinction.andNot(distinguishablesPairs);
        int newDistinctionCount = newDistinction.cardinality();
        
        // Normalize values
        int pathSize = path.nodes.cardinality();
        int maxCoverageCount = coveredNodes.size();
        int maxDistinctionCount = (n * (n - 1)) / 2;

        double normalizedCoverage    = (double) newCoverageCount / maxCoverageCount;
        double normalizedDistinction = (double) newDistinctionCount / maxDistinctionCount;
        double normalizedPathSize    = (double) pathSize / n;

        // Weights were chosen empirically
        double coverageWeight = 10.0;
        double distinctionWeight = 16.0;
        double pathSizePenalty = 0.1;
        
        return normalizedCoverage * coverageWeight + normalizedDistinction * distinctionWeight - normalizedPathSize * pathSizePenalty;
    }

    /*
     * Solve the problem using Simulated Annealing.
     * The algorithm starts with an empty solution and iteratively adds paths to it.
     * The paths are selected based on the evaluation function, which considers the number of new nodes covered and the number of new pairs distinguished.
     * The algorithm stops when the time limit is reached.
     * 
     * Parameters:
     * - timeLimitMillis: Time limit in milliseconds.
     * 
     * Returns:
     * - The best solution found.
     */
    private Set<Integer> solveSimulatedAnnealing(long timeLimitMillis)
    {
        // Start timer
        long startTime = ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();

        // Initialize data structures
        BitSet coveredNodes = new BitSet(n);
        BitSet distinguishablePairs = new BitSet(n * (n - 1) / 2);
        List<Integer> pathIndexes = new ArrayList<>();
        for (int i = 0; i < m; i++) { pathIndexes.add(i); }
        Set<Integer> bestSolution = new HashSet<>();
        
        // Initialize parameters
        double temperature = 1000.0;
        double coolingRate = 0.995;
        int bestCoverage = 0;
        int maxIterationsWithoutImprovement = 50;
        int totalNodesToCover = n;
        int totalPairsToDistinguish = n * (n - 1) / 2;
        int iterationsWithoutImprovement = 0;
        
        // Main loop during time limit
        while (ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime() - startTime < timeLimitMillis * 1000000)
        {
            // Initialize iteration data structures
            BitSet iterationCoveredNodes = (BitSet) coveredNodes.clone();
            BitSet iterationDistinguishablePairs = (BitSet) distinguishablePairs.clone();
            Set<Integer> iterationSolution = new HashSet<>();

            // Shuffle path indexes
            Collections.shuffle(pathIndexes);

            // Add paths to the solution until all nodes are covered and all pairs are distinguished
            while (iterationCoveredNodes.cardinality() != totalNodesToCover || iterationDistinguishablePairs.cardinality() != totalPairsToDistinguish)
            {
                pathIndexes.sort((a, b) ->
                        Double.compare(
                                evaluatePath(b, iterationCoveredNodes, iterationDistinguishablePairs),
                                evaluatePath(a, iterationCoveredNodes, iterationDistinguishablePairs)
                        )
                );

                if (pathIndexes.isEmpty()) { break; }

                int bestPathIndex = pathIndexes.get(0);
                Path bestPath = problem.getPath(bestPathIndex);

                iterationSolution.add(bestPathIndex);
                iterationCoveredNodes.or(bestPath.nodes);
                iterationDistinguishablePairs.or(bestPath.getDistinguishedSet(n));

                pathIndexes.remove(0);
            }
            
            // Update best solution using coverage and distinction
            int currentCoverage = iterationCoveredNodes.cardinality() + iterationDistinguishablePairs.cardinality();
            if (currentCoverage > bestCoverage)
            {
                bestCoverage = currentCoverage;
                bestSolution = new HashSet<>(iterationSolution);
                iterationsWithoutImprovement = 0;
            }
            else
            {
                // Simulated Annealing acceptance criterion
                double delta = currentCoverage - bestCoverage;
                if (delta < 0 && Math.random() < Math.exp(delta / temperature))
                {
                    bestCoverage = currentCoverage;
                    bestSolution = new HashSet<>(iterationSolution);
                    iterationsWithoutImprovement = 0;
                }
                else { iterationsWithoutImprovement++; }
            }

            // Update temperature
            temperature *= coolingRate;
            
            // Reset if no improvement after a fixed number of iterations
            if (iterationsWithoutImprovement >= maxIterationsWithoutImprovement)
            {
                iterationsWithoutImprovement = 0;
                temperature = 1000.0;
                pathIndexes.clear();
                for (int i = 0; i < m; i++) { pathIndexes.add(i); }
                Collections.shuffle(pathIndexes);
            }
        }
        
        // Return best solution found
        return bestSolution;
    }

    /*
     * Solve the problem.
     * 
     * Returns:
     * - The solution found.
     */
    @Override
    public Set<Integer> solve()
    {
        Set<Integer> solution = solveSimulatedAnnealing(5 * 60 * 1000 - 20);
        problem.writeSolution(solution);
        return solution;
    }
}