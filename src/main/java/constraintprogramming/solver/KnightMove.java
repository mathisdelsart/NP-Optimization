package constraintprogramming.solver;

import java.util.HashSet;
import java.util.Set;

/**
 * A constraint between two
 * consecutive variables of a knight's tour
 * ensuring that the knight can move from one
 * position to the other.
 */
public class KnightMove extends Constraint
{
    private final Variable x;
    private final Variable y;
    private final int n;

    /**
     * y is a position of the chess board accessible from x
     * by a knight move.
     * @param x
     * @param y
     * @param n the size of the board (n x n)
     */
    public KnightMove(Variable x, Variable y, int n)
    {
        this.x = x;
        this.y = y;
        this.n = n;
    }

    private Set<Integer> getReachableIndices(int position)
    {
        Set<Integer> reachable = new HashSet<>();

        int row = position / n;
        int col = position % n;

        int[][] moves = {
                {2, 1}, {2, -1}, {-2, 1}, {-2, -1},
                {1, 2}, {1, -2}, {-1, 2}, {-1, -2}
        };

        for (int[] move : moves)
        {
            int newRow = row + move[0];
            int newCol = col + move[1];

            if (newRow >= 0 && newRow < n && newCol >= 0 && newCol < n)
            {
                reachable.add(newRow * n + newCol);
            }
        }

        return reachable;
    }

    @Override
    boolean propagate()
    {
        boolean domChanged = false;
        Set<Integer> moves = new HashSet<>();
        for (Integer posX : x.dom) { moves.addAll(getReachableIndices(posX)); }
        for (Integer posY : y.dom)
        {
            if (!moves.contains(posY))
            {
                if (y.dom.remove(posY)) { domChanged = true; }
            }
        }
        return domChanged;
    }
}