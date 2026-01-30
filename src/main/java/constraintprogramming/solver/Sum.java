package constraintprogramming.solver;

public class Sum extends Constraint
{
    private final Variable[] x;
    private final Variable y;

    /**
     * Creates a sum constraint.
     * This constraint holds iff
     * {@code x[0] + x[1] + ... + x[x.length - 1] == y}.
     *
     * @param x the non-empty left hand side of the sum
     * @param y the right hand side of the sum
     */
    public Sum(Variable[] x, Variable y)
    {
        this.x = x;
        this.y = y;
    }

    /**
     * Creates a sum constraint.
     * This constraint holds iff
     * {@code x[0] + x[1] + ... + x[x.length - 1] == y}.
     *
     * @param x the non-empty left hand side of the sum
     * @param y the right hand side of the sum
     */
    public Sum(Variable[] x, int y) 
    {
        this(x, x[0].getCsp().makeVariable(y + 1));
        this.y.dom.fix(y);
    }

    @Override
    boolean propagate()
    {
        boolean domChanged = false;

        int sumXMin = 0;
        int sumXMax = 0;
        for (Variable var : x)
        {
            sumXMin += var.dom.min();
            sumXMax += var.dom.max();
        }

        if (y.dom.removeBelow(sumXMin) || y.dom.removeAbove(sumXMax)) { domChanged = true; }

        int yMin = y.dom.min();
        int yMax = y.dom.max();
        for (Variable var : x)
        {
            int newSumXMin = Math.max(var.dom.min(), yMin - (sumXMax - var.dom.max()));
            int newSumXMax = Math.min(var.dom.max(), yMax - (sumXMin - var.dom.min()));

            if (var.dom.removeBelow(newSumXMin) || var.dom.removeAbove(newSumXMax)) { domChanged = true; }
        }

        return domChanged;
    }
}