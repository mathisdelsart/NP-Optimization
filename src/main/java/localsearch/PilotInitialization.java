package localsearch;

import util.tsp.TSPInstance;
import java.util.ArrayList;
import java.util.List;

public class PilotInitialization extends BeamSearchInitialization
{
    public PilotInitialization(TSPInstance tsp) { super(tsp, 1); }

    protected Candidate expandCandidate(List<Integer> candidateTour, int newCity)
    {
        List<Integer> newTour = new ArrayList<>(candidateTour);
        newTour.add(newCity);
        Candidate partialCandidate = new Candidate(this.tsp, newTour);

        while (newTour.size() < this.tsp.n)
        {
            int lastCity = newTour.get(newTour.size() - 1);
            int bestCity = -1;
            double bestCost = Double.MAX_VALUE;
            for (int city = 0; city < this.tsp.n; city++)
            {
                if (newTour.contains(city)) { continue; }
                double cost = this.tsp.distance(lastCity, city);
                if (cost < bestCost) { bestCost = cost; bestCity = city; }
            }
            newTour.add(bestCity);
        }

        Candidate completeCandidate = new Candidate(this.tsp, newTour);
        partialCandidate.setCost(completeCandidate.getCost());

        return partialCandidate;
    }
}