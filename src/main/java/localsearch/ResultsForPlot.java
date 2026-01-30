package localsearch;

import util.tsp.TSPInstance;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ResultsForPlot
{
    public static void main(String[] args)
    {
        TSPInstance tsp = new TSPInstance("data/TSP/gr48.xml");

        List<Initialization> initializations = new ArrayList<>();
        initializations.add(new RandomInitialization(tsp));
        initializations.add(new BeamSearchInitialization(tsp, 5));
        initializations.add(new BeamSearchInitialization(tsp, 15));
        initializations.add(new PilotInitialization(tsp));

        List<NeighborSelection> selections = new ArrayList<>();
        selections.add(new BestSelection());
        selections.add(new BestWithTabuSelection(3, tsp));
        selections.add(new BestWithTabuSelection(7, tsp));
        selections.add(new BestWithTabuSelection(15, tsp));
        selections.add(new BestWithTabuSelection(25, tsp));
        selections.add(new KOptSelection(3));
        selections.add(new KOptSelection(6));
        selections.add(new KOptSelection(10));
        selections.add(new KOptSelection(20));

        List<String> filenames = new ArrayList<>();
        filenames.add("BestSelection_Results.txt");
        filenames.add("Tabu3Selection_Results.txt");
        filenames.add("Tabu7Selection_Results.txt");
        filenames.add("Tabu15Selection_Results.txt");
        filenames.add("Tabu25Selection_Results.txt");
        filenames.add("KOpt3Selection_Results.txt");
        filenames.add("KOpt6Selection_Results.txt");
        filenames.add("KOpt10Selection_Results.txt");
        filenames.add("KOpt20Selection_Results.txt");

        List<String> initNames = new ArrayList<>();
        initNames.add("RandomInit_");
        initNames.add("BeamSearchInit_5_");
        initNames.add("BeamSearchInit_15_");
        initNames.add("PilotInit_");

        int numRuns = 20;

        for (int j = 0; j < initializations.size(); j++)
        {
            for (int run = 1; run <= numRuns; run++)
            {
                Candidate candidate = initializations.get(j).getInitialSolution();

                for (int i = 0; i < selections.size(); i++)
                {
                    List<Double> costs = new ArrayList<>();
                    Candidate currCandidate = candidate.clone();
                    costs.add(currCandidate.getCost());
                    NeighborSelection selection = selections.get(i);

                    for (int k = 0; k < 200; k++)
                    {
                        currCandidate = selection.getNeighbor(currCandidate);
                        costs.add(currCandidate.getCost());
                    }

                    StringBuilder resultString = new StringBuilder("[");
                    for (int k = 0; k < costs.size(); k++)
                    {
                        resultString.append(costs.get(k));
                        if (k < costs.size() - 1) { resultString.append(", "); }
                    }
                    resultString.append("]");

                    try (BufferedWriter writer = new BufferedWriter(new FileWriter(initNames.get(j) + filenames.get(i) + "_" + run)))
                    {
                        writer.write(resultString.toString());
                        writer.newLine();
                    }
                    catch (IOException e) { e.printStackTrace(); }
                }
            }
        }
    }
}