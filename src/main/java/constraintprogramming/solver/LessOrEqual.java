package constraintprogramming.solver;

public class LessOrEqual extends Constraint
{
    Variable x, y;

    /**
     * Creates a constraint such
     * that {@code x <= y}
     *
     * @param x the left member
     * @param y the right member
     * @see TinyCSP#notEqual(Variable, Variable)
     */
    public LessOrEqual(Variable x, Variable y)
    {
        this.x = x;
        this.y = y;
    }

    @Override
    boolean propagate()
    {
        return x.dom.removeAbove(y.dom.max()) || y.dom.removeBelow(x.dom.min());
    }
}