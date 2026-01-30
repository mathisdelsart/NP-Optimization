package competition;

import java.lang.management.ManagementFactory;
import java.util.Set;

public class Main
{
    public static void main(String[] args)
    {
        // instance = new PathSelectionInstance("data/competition/LambdaNet.paths");
        PathSelectionInstance instance = new PathSelectionInstance(args[0]);
        Solver mySolver = new HeuristicSolver(instance);
        long startTime = ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
        Set<Integer> solution = mySolver.solve();
        long endTime = ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
        System.out.printf("Solution found in %.3f seconds\n", (endTime - startTime) / 1e9d);
        if (instance.isValid(solution, true)) { System.out.println("The solution is valid"); }
        else { System.out.println("The solution is not valid"); }
        System.out.println("Solution : " + solution);
        System.out.printf("Cost : %d\n", solution.size());
    }
}