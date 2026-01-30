package mdd.framework.implem.solver;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

import mdd.exercise.MaximumDecarbonationProblem;
import mdd.exercise.MaximumDecarbonationRelaxation;
import mdd.exercise.MaximumDecarbonationState;
import mdd.exercise.MaximumDecarbonationStateRanking;
import mdd.framework.core.CompilationInput;
import mdd.framework.core.CompilationType;
import mdd.framework.core.Decision;
import mdd.framework.core.DecisionDiagram;
import mdd.framework.core.Frontier;
import mdd.framework.core.Problem;
import mdd.framework.core.Relaxation;
import mdd.framework.core.Solver;
import mdd.framework.core.SubProblem;
import mdd.framework.heuristics.StateRanking;
import mdd.framework.heuristics.VariableHeuristic;
import mdd.framework.heuristics.WidthHeuristic;
import mdd.framework.implem.frontier.SimpleFrontier;
import mdd.framework.implem.heuristics.DefaultVariableHeuristic;
import mdd.framework.implem.heuristics.FixedWidth;
import mdd.framework.implem.mdd.LinkedDecisionDiagram;
import util.decarbonation.MaximumDecarbonationInstance;

/**
 * From the lecture, you should have a good grasp on what a branch-and-bound
 * with mdd solver does even though you haven't looked into concrete code 
 * yet.
 * 
 * One of the tasks from this assignment is for you to implement the vanilla
 * algorithm (sequentially) as it has been explained during the lecture. 
 * 
 * To help you, we provide you with a well documented framework that defines
 * and implements all the abstractions you will need in order to implement 
 * a generic solver. Additionally, and because the BaB-MDD framework parallelizes 
 * *VERY* well, we provide you with a parallel implementation of the algorithm
 * (@see ParallelSolver). Digging into that code, understanding it, and stripping
 * away all the parallel-related concerns should finalize to give you a thorough
 * understanding of the sequential algo.
 * 
 * # Note
 * ONCE YOU HAVE A CLEAR IDEA OF HOW THE CODE WORKS, THIS TASK SHOULD BE EXTREMELY
 * EASY TO COMPLETE.
 */
public final class SequentialSolver<T> implements Solver
{
    /**
     * The problem we want to maximize
     */
    private final Problem<T> problem;
    /**
     * A suitable relaxation for the problem we want to maximize
     */
    private final Relaxation<T> relax;
    /**
     * An heuristic to identify the most promising nodes
     */
    private final StateRanking<T> ranking;
    /**
     * An heuristic to chose the maximum width of the DD you compile
     */
    private final WidthHeuristic<T> width;
    /**
     * An heuristic to chose the next variable to branch on when developing a DD
     */
    private final VariableHeuristic<T> varh;

    /**
     * This is the fringe: the set of nodes that must still be explored before
     * the problem can be considered 'solved'.
     * <p>
     * # Note:
     * This fringe orders the nodes by upper bound (so the highest ub is going
     * to pop first). So, it is guaranteed that the upper bound of the first
     * node being popped is an upper bound on the value reachable by exploring
     * any of the nodes remaining on the fringe. As a consequence, the
     * exploration can be stopped as soon as a node with an ub <= current best
     * lower bound is popped.
     */
    private final Frontier<T> frontier;

    /**
     * Your implementation (just like the parallel version) will reuse the same
     * data structure to compile all mdds.
     * <p>
     * # Note:
     * This approach is recommended but we do not force this design choice on you.
     * You might decide against reusing the same object over and over (even though
     * it has been designed to be reused). Should you decide to not reuse this
     * object, then you can simply ignore this field (and remove it altogether).
     */
    private final DecisionDiagram<T> mdd;

    /**
     * This is the value of the best known lower bound.
     */
    private int bestLB;

    /**
     * If set, this keeps the info about the best solution so far.
     */
    private Optional<Set<Decision>> bestSol;

    /**
     * Creates a fully qualified instance
     */
    public SequentialSolver(
            final Problem<T> problem,
            final Relaxation<T> relax,
            final VariableHeuristic<T> varh,
            final StateRanking<T> ranking,
            final WidthHeuristic<T> width,
            final Frontier<T> frontier) {
        this.problem = problem;
        this.relax = relax;
        this.varh = varh;
        this.ranking = ranking;
        this.width = width;
        this.frontier = frontier;
        this.mdd = new LinkedDecisionDiagram<>();
        this.bestLB = Integer.MIN_VALUE;
        this.bestSol = Optional.empty();
    }

    @Override
    public void maximize()
    {
        SubProblem<T> root = new SubProblem<>(
                problem.initialState(),
                problem.initialValue(),
                Integer.MAX_VALUE,
                Collections.emptySet()
        );
        frontier.push(root);

        this.bestLB = Integer.MIN_VALUE;
        this.bestSol = Optional.empty();
        while (!frontier.isEmpty())
        {
            SubProblem<T> currentNode = frontier.pop();

            if (currentNode.getUpperBound() <= bestLB) { continue; }

            int maxWidth = this.width.maximumWidth(currentNode.getState());
            CompilationInput<T> compilation = new CompilationInput<>(
                    CompilationType.Restricted,
                    problem,
                    relax,
                    varh,
                    ranking,
                    currentNode,
                    maxWidth,
                    bestLB
            );
            mdd.compile(compilation);
            maybeUpdateBest(mdd);

            if (mdd.isExact()) { continue; }

            compilation = new CompilationInput<>(
                    CompilationType.Relaxed,
                    problem,
                    relax,
                    varh,
                    ranking,
                    currentNode,
                    maxWidth,
                    bestLB
            );
            mdd.compile(compilation);

            if (mdd.isExact()) { maybeUpdateBest(mdd); }
            else { enqueueCutset(mdd); }
        }
    }

    private void maybeUpdateBest(DecisionDiagram<T> mdd)
    {
        Optional<Integer> bestValueMDD = mdd.bestValue();
        if (bestValueMDD.isPresent() && bestValueMDD.get() > bestLB)
        {
            bestLB = bestValueMDD.get();
            bestSol = mdd.bestSolution();
        }
    }

    private void enqueueCutset(DecisionDiagram<T> mdd)
    {
        Iterator<SubProblem<T>> cutset = mdd.exactCutset();
        while (cutset.hasNext())
        {
            SubProblem<T> cutsetNode = cutset.next();
            if (cutsetNode.getUpperBound() > bestLB)
            {
                frontier.push(cutsetNode);
            }
        }
    }

    @Override
    public Optional<Integer> bestValue()
    {
        if (bestSol.isPresent()) { return Optional.of(bestLB); }
        else { return Optional.empty(); }
    }

    @Override
    public Optional<Set<Decision>> bestSolution() { return bestSol; }

    private static void saveTimesIntoFile(ArrayList<Long> times, String filename)
    {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename)))
        {
            for (Long time : times)
            {
                writer.write(String.valueOf(time));
                writer.newLine();
            }
        }
        catch (IOException e) { e.printStackTrace(); }
    }

    public static void main(String[] args) throws IOException {
        int[] widths = new int[] {1, 50, 100, 1000, 2000, 5000, 10000};
        String[] filenames = new String[] {
                "mdd_time_solver_1.txt", "mdd_time_solver_50.txt",
                "mdd_time_solver_100.txt", "mdd_time_solver_1000.txt",
                "mdd_time_solver_2000.txt", "mdd_time_solver_5000.txt",
                "mdd_time_solver_10000.txt"
        };

        ArrayList<String> instances = new ArrayList<>();
        int[] optimalInstances = new int[] {12, 12, 11, 12, 11, 11, 11, 11, 11, 12, 11, 12, 12, 11, 12, 12, 12, 11, 12, 12};
        for (int i = 0; i < 10; i++) {
            instances.add(String.format("data/decarbonation/instances/decarbonation_100_00%d.dimacs", i));
        }
        for (int i = 10; i < 20; i++) {
            instances.add(String.format("data/decarbonation/instances/decarbonation_100_0%d.dimacs", i));
        }

        for (int i = 0; i < widths.length; i++)
        {
            int maximumWidth = widths[i];
            ArrayList<Long> times = new ArrayList<>();
            for (int j = 0; j < instances.size(); j++)
            {
                System.out.println(instances.get(j));
                MaximumDecarbonationInstance instance = null;
                try {
                    instance = MaximumDecarbonationInstance.fromFile(instances.get(j));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                final MaximumDecarbonationProblem problem = new MaximumDecarbonationProblem(instance);
                final Relaxation<MaximumDecarbonationState> relax = new MaximumDecarbonationRelaxation(instance);
                final StateRanking<MaximumDecarbonationState> ranking = new MaximumDecarbonationStateRanking();
                final VariableHeuristic<MaximumDecarbonationState> varh = new DefaultVariableHeuristic<>();
                final WidthHeuristic<MaximumDecarbonationState> width = new FixedWidth<>(maximumWidth);
                final Frontier<MaximumDecarbonationState> frontier = new SimpleFrontier<>(ranking);

                final Solver solver = new SequentialSolver<>(problem, relax, varh, ranking, width, frontier);

                long startTimer = System.nanoTime();
                solver.maximize();
                long endTimer = System.nanoTime();

                times.add(endTimer - startTimer);
                System.out.println("Time to solve the instance: " + (endTimer - startTimer));
                System.out.println("Best Solution Found: " + solver.bestValue());
                System.out.println("Optimal Solution: " + optimalInstances[j]);
            }
            saveTimesIntoFile(times, filenames[i]);
            System.out.printf("Times saved into filename named %s%n", filenames[i]);
        }
    }
}