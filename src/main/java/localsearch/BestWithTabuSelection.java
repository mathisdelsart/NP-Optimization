package localsearch;

import util.tsp.TSPInstance;

/**
 * Select the best neighbor that is not tabu
 */
public class BestWithTabuSelection implements NeighborSelection
{
    private int iteration;
    private final int tabuSize; // Size of the tabu list
    int[][] tabu; // tabu[i][j] is the next iteration when the edge (i, j) become non-tabu

    public BestWithTabuSelection(int tabuSize, TSPInstance tsp)
    {
        this.iteration = 0;
        this.tabuSize = tabuSize;
        this.tabu = new int[tsp.n][tsp.n];
    }

    public void addTabu(int i, int j) { tabu[i][j] = this.iteration + this.tabuSize; }

    public boolean isTabu(int i, int j) { return this.iteration < this.tabu[i][j]; }

    /**
     * Selects the best non-tabu 2-Opt neighbor
     * It should never return the same candidate as the one given in argument
     * The first removed edge in the selected move becomes tabu
     * @param candidate
     * @return the best non-tabu 2-Opt neighbor, the first removed edge in the selected move becomes tabu
     */
    @Override
    public Candidate getNeighbor(Candidate candidate)
    {
        int bestIdxCityI = -1; int bestIdxCityJ = -1;
        double bestDelta = Double.MAX_VALUE;
        this.iteration++;

        for (int i = 0; i < candidate.getTour().size() - 1; i++)
        {
            int cityI = candidate.getTour().get(i);

            for (int j = i + 2; j < candidate.getTour().size(); j++)
            {
                double currDelta = candidate.twoOptDelta(i, j);

                if (currDelta < bestDelta)
                {
                    int cityJ = candidate.getTour().get(j);
                    if (this.isTabu(cityI, cityJ)) { continue; }
                    bestDelta = currDelta;
                    bestIdxCityI = i; bestIdxCityJ = j;
                }
            }
        }

        Candidate bestCandidate = candidate.clone();
        bestCandidate.twoOpt(bestIdxCityI, bestIdxCityJ);
        applyTabuMove(bestCandidate, bestIdxCityI, bestIdxCityJ);
        return bestCandidate;
    }

    private void applyTabuMove(Candidate candidate, int idx1, int idx2)
    {
        int cityI = candidate.getTour().get(idx1);
        int cityJ = candidate.getTour().get(idx2);
        this.addTabu(cityI, cityJ);
    }
}