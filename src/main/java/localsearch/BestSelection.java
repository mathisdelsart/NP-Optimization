package localsearch;

/**
 * Select the best neighbor that improves the solution.
 * If no neighbor improves the solution, return the original solution
 */
public class BestSelection implements NeighborSelection
{
    @Override
    public Candidate getNeighbor(Candidate candidate)
    {
        int bestI = -1; int bestJ = -1;
        double bestDelta = Double.MAX_VALUE;

        for (int i = 0; i < candidate.getTour().size() - 1; i++)
        {
            for (int j = i + 2; j < candidate.getTour().size(); j++)
            {
                double delta = candidate.twoOptDelta(i, j);
                if (delta < bestDelta) { bestDelta = delta; bestI = i; bestJ = j; }
            }
        }

        Candidate bestCandidate = candidate.clone();
        if (bestI == -1) { return bestCandidate; }
        bestCandidate.twoOpt(bestI, bestJ);
        return bestCandidate;
    }
}