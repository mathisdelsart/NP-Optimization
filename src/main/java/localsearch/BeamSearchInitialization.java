package localsearch;

import util.tsp.TSPInstance;
import java.util.*;

/**
 * Beam a TSP using a beam search algorithm
 */
public class BeamSearchInitialization extends Initialization
{
    private final int beamWidth;

    public BeamSearchInitialization(TSPInstance tsp, int beamWidth)
    {
        super(tsp);
        this.beamWidth = beamWidth;
    }

    @Override
    public Candidate getInitialSolution()
    {
        List<Integer> initialTour = new ArrayList<>();
        initialTour.add(0);
        return getInitialSolutionFromPartialTour(initialTour);
    }

    public Candidate getInitialSolutionFromPartialTour(List<Integer> initialTour)
    {
        PriorityQueue<Candidate> candidates = new PriorityQueue<>(Comparator.comparingDouble(Candidate::getCost));
        candidates.add(new Candidate(this.tsp, initialTour));

        for (int iter = 0; iter < this.tsp.n - initialTour.size(); iter++)
        {
            PriorityQueue<Candidate> nextCandidates = new PriorityQueue<>(Comparator.comparingDouble(Candidate::getCost));

            for (int k = 0; k < this.beamWidth && !candidates.isEmpty(); k++)
            {
                Candidate currCandidate = candidates.poll();
                List<Integer> currTour = currCandidate.getTour();

                for (int city = 0; city < this.tsp.n; city++)
                {
                    if (currTour.contains(city)) { continue; }
                    Candidate expandedCandidate = expandCandidate(currTour, city);
                    nextCandidates.add(expandedCandidate);
                }
            }
            candidates = nextCandidates;
        }

        return candidates.poll();
    }

    protected Candidate expandCandidate(List<Integer> tour, int newCity)
    {
        List<Integer> newTour = new ArrayList<>(tour);
        newTour.add(newCity);
        return new Candidate(this.tsp, newTour);
    }
}