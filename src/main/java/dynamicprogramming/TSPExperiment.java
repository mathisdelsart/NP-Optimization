package dynamicprogramming;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import util.tsp.TSPInstance;

class Result
{
    TSPInstance instance;
    int size;
    long runTime;

    public Result(TSPInstance instance, int size, long runTime)
    {
        this.instance = instance;
        this.size = size;
        this.runTime = runTime;
    }
}

public class TSPExperiment
{
    // Source : Inspired by ChatGPT for the implementation of this function, particularly the use of the File library.
    private static List<TSPInstance> getTSPInstances(int size)
    {
        List<TSPInstance> instances = new ArrayList<>();
        File dir = new File("data/TSP");
        File[] files = dir.listFiles();
        if (files != null)
        {
            for (File file : files)
            {
                if (file.isFile() && file.getName().contains("_" + size + "_"))  { instances.add(new TSPInstance(file.getAbsolutePath())); }
            }
        }
        return instances;
    }

    private static long runTSP(TSPInstance instance)
    {
        TSP TSP_Model = new TSP(instance);
        DynamicProgramming DP = new DynamicProgramming(TSP_Model);
        long startTime = System.nanoTime();
        DP.getSolution();
        long endTime = System.nanoTime();
        return endTime - startTime;
    }

    // Source : Helped by ChatGPT to identify relevant 'Runtime' functions
    private static void printMachineInfo()
    {
        System.out.println("Number of processors: " + Runtime.getRuntime().availableProcessors());
        System.out.println("Max memory (bytes): " + Runtime.getRuntime().maxMemory());
    }

    private static void printResults(List<Result> results)
    {
        System.out.println("Instance Name | Size | Run Time (ms)");
        for (Result result : results)
        {
            System.out.printf("%s | %d | %.2f ms\n", result.instance.toString(), result.size, result.runTime / 1_000_000.0);
        }
    }

    public static void main(String[] args) throws IOException
    {
        List<Result> results = new ArrayList<>();
        int[] sizes = {8, 10, 18};
        for (int size : sizes)
        {
            List<TSPInstance> TSPInstances = getTSPInstances(size);
            for (TSPInstance instance : TSPInstances)
            {
                long runtime = runTSP(instance);
                results.add(new Result(instance, size, runtime));
            }
        }
        printMachineInfo();
        printResults(results);
    }
}
