package localsearch;

/**
 * The main class to run the local search
 */
public class LocalSearch
{
    private Candidate bestCandidate, currentCandidate;
    private NeighborSelection neighborSelection;
    private Initialization initialization;
    public boolean hasImproved = true;
    int it = 0;

    public LocalSearch(NeighborSelection neighborSelection, Initialization initialization)
    {
        this.neighborSelection = neighborSelection;
        this.initialization = initialization;
    }

    public Candidate run()
    {
        currentCandidate = initialization.getInitialSolution();
        bestCandidate = currentCandidate.clone();
        while (stopCriterion())
        {
            hasImproved = false;
            it++;
            Candidate nCandidate = neighborSelection.getNeighbor(currentCandidate.clone());
            if (nCandidate.getCost() < currentCandidate.getCost())
            {
                hasImproved = true;
                bestCandidate = nCandidate.clone();
            }

            currentCandidate = nCandidate;
        }
        return bestCandidate;
    }

    public boolean stopCriterion() { return it < 200; }
}