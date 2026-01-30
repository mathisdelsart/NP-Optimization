package localsearch;

import util.Pair;

import static java.lang.Math.abs;

/**
 * Implements a KOpt neighborhood for the TSP problem
 * Also known as the Lin-Kernighan heuristic
 */
public class KOptSelection implements NeighborSelection
{
    private final int maxK;

    public KOptSelection(int maxK) { this.maxK = maxK; }

    @Override
    public Candidate getNeighbor(Candidate candidate)
    {
        Candidate bestCandidate = candidate.clone();
        double bestCumulativeDelta = Double.MAX_VALUE;

        for (int fixedIdxCity = 0; fixedIdxCity < candidate.getTour().size(); fixedIdxCity++)
        {
            Pair<Candidate, Double> resultKOpt = applyKOpt(candidate.clone(), fixedIdxCity);

            if (resultKOpt.getSecond() < bestCumulativeDelta)
            {
                bestCumulativeDelta = resultKOpt.getSecond();
                bestCandidate = resultKOpt.getFirst();
            }
        }

        return bestCandidate;
    }

    private Pair<Candidate, Double> applyKOpt(Candidate candidate, int fixedIdxCity)
    {
        double cumulativeDelta = 0.0;
        for (int k = 0; k < this.maxK - 1; k++)
        {
            int bestIdxCity = -1;
            double bestDelta = Double.MAX_VALUE;

            for (int idxCity = 0; idxCity < candidate.getTour().size(); idxCity++)
            {
                if (abs(idxCity - fixedIdxCity) <= 1) { continue; }
                double currDelta = candidate.twoOptDelta(fixedIdxCity, idxCity);

                if (currDelta < bestDelta)
                {
                    bestIdxCity = idxCity;
                    bestDelta = currDelta;
                }
            }

            candidate.twoOpt(fixedIdxCity, bestIdxCity);
            cumulativeDelta += bestDelta;
        }

        return new Pair<>(candidate, cumulativeDelta);
    }
}