package constraintprogramming.problems;

import constraintprogramming.solver.TinyCSP;
import constraintprogramming.solver.Variable;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Solves a magic square problem
 * A magic square is a square of size n*n, with the following constraints:
 * - each number within a cell is included between 1 (included) and n*n (included)
 * - each number can appear once and only once within the magic square
 * - the sum of each row, columns and of the 2 diagonals are equal
 */
public class MagicSquareSolver
{
    public final MagicSquareInstance instance; // The instance to solve
    public final TinyCSP csp; // The solver to use to solve the instance

    public MagicSquareSolver(MagicSquareInstance instance)
    {
        this.instance = instance;
        this.csp = new TinyCSP();
    }

    /**
     * Solves the instance {@link MagicSquareSolver#instance} by
     * - creating the variables {@link TinyCSP#makeVariable(int)} of the problems
     * - adding the constraints of the problem to the variables
     *   (see the methods within {@link TinyCSP} for a list of the constraints)
     * and returns all {@link constraintprogramming.problems.MagicSquareInstance.Solution} related to it
     *
     * @return list of solutions to the given instance (possibly empty if no solution exists)
     */
    public List<MagicSquareInstance.Solution> solve()
    {
        List<MagicSquareInstance.Solution> listSol = new ArrayList<>();
        int magicConstant = getMagicConstant();
        int n = instance.n();
        int n_squared = n * n;

        Variable[][] grid = new Variable[n][n];
        for (int i = 0; i < n; i++)
        {
            for (int j = 0; j < n; j++)
            {
                grid[i][j] = csp.makeVariable(n_squared + 1);
                if (instance.isValue(i, j)) { grid[i][j].dom.fix(instance.value(i, j)); }
                else  { grid[i][j].dom.remove(0); }
            }
        }

        for (int i = 0; i < n_squared; i++)
        {
            for (int j = i + 1; j < n_squared; j++)
            {
                csp.notEqual(grid[i / n][i % n], grid[j / n][j % n]); // Uniqueness Constraint
            }
        }

        Variable[] mainDiagonal = new Variable[n];
        Variable[] antiDiagonal = new Variable[n];
        for (int i = 0; i < n; i++)
        {
            Variable[] row = new Variable[n];
            Variable[] col = new Variable[n];
            for (int j = 0; j < n; j++)
            {
                row[j] = grid[i][j];
                col[j] = grid[j][i];
            }
            csp.sum(row, magicConstant); // Row Constraint
            csp.sum(col, magicConstant); // Col Constraint

            mainDiagonal[i] = grid[i][i];
            antiDiagonal[i] = grid[i][n - 1 - i];
        }

        csp.sum(mainDiagonal, magicConstant); // Main-Diagonal Constraint
        csp.sum(antiDiagonal, magicConstant); // Anti-Diagonal Constraint

        // To Break Some Symmetries
        // csp.lessOrEqual(grid[0][0], grid[0][1]);

        // List<Long> times = new ArrayList<>();
        // long solutionStartTime = System.nanoTime();
        csp.dfs(() -> {
            int[][] solution = new int[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    solution[i][j] = grid[i][j].dom.value();
                }
            }
            MagicSquareInstance.Solution sol = new MagicSquareInstance.Solution(solution);
            listSol.add(sol);

            // times.add(System.nanoTime() - solutionStartTime);
        });

        System.out.println("# Recursive Call: " + csp.nRecur);
        System.out.println("# Failures: " + csp.nFailures);
        // writeNumbersToFile(times, "timesMagicSquare_4x4_withoutSymmetriesBroken.txt");

        return listSol;
    }

    /**
     * Computes the magic constant of the magic square
     * The magic constant is the value of the sum that needs to be found
     *
     * @return expected sum across all rows, columns and diagonals
     */
    public int getMagicConstant()
    {
        int n = instance.n();
        return n * (n * n + 1) / 2;
    }

    private static void writeNumbersToFile(List<Long> numbers, String filePath)
    {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(filePath));

            for (int i = 0; i < numbers.size(); i++)
            {
                writer.write(Long.toString(numbers.get(i)));

                if (i < numbers.size() - 1) { writer.write(", "); }
            }
            writer.newLine();

            System.out.println("Numbers written to file successfully.");

        }
        catch (IOException e) { System.err.println("Error writing to file: " + e.getMessage()); }
        finally
        {
            try { if (writer != null) { writer.close(); } }
            catch (IOException e) { System.err.println("Error closing the writer: " + e.getMessage()); }
        }
    }

    public static void main(String[] args)
    {
        int[][] values = new int[][] {
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        };
        MagicSquareInstance instance = new MagicSquareInstance(values);
        System.out.println(instance);
        MagicSquareSolver solver = new MagicSquareSolver(instance);
        List<MagicSquareInstance.Solution> solutionList = solver.solve();
        System.out.println("# solutions = " + solutionList.size());
        System.out.println("1st solution = \n" + solutionList.get(0));
    }
}