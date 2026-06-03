package Algorithms;

import Tools.City;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GA {

    private final List<City> cities;
    private final int        nPoints;
    private final int    populationSize;
    private final int    nIterations;
    private final double crossoverRate;   // xác suất lai ghép, ví dụ 0.9
    private final double mutationRate;    // xác suất đột biến,  ví dụ 0.01
    private final int    tournamentSize;  // số cá thể tham gia tournament
    private int[]  bestPath;
    private double bestPathLength;


    public GA(List<City> cities,
              int    populationSize,
              int    nIterations,
              double crossoverRate,
              double mutationRate,
              int    tournamentSize) {
        this.cities          = cities;
        this.nPoints         = cities.size();
        this.populationSize  = populationSize;
        this.nIterations     = nIterations;
        this.crossoverRate   = crossoverRate;
        this.mutationRate    = mutationRate;
        this.tournamentSize  = tournamentSize;
        this.bestPathLength  = Double.MAX_VALUE;
    }

    public GA(List<City> cities) {
        this(cities, 0, 0, 0, 0, 0);
    }


    public int[] run() {
        Random random = new Random();
        int[][] population = new int[populationSize][nPoints];
        for (int i = 0; i < populationSize; i++)
            population[i] = randomTour(random);
        for (int iteration = 0; iteration < nIterations; iteration++) {
            double[] fitness = new double[populationSize];
            for (int i = 0; i < populationSize; i++) {
                double len = tourLength(population[i]);
                fitness[i] = 1.0 / len;
                if (len < bestPathLength) {
                    bestPathLength = len;
                    bestPath       = Arrays.copyOf(population[i], nPoints);
                    System.out.printf("Iter %4d | Best = %.4f%n", iteration, bestPathLength);
                }
            }
            int[][] newPopulation = new int[populationSize][nPoints];
            for (int i = 0; i < populationSize; i += 2) {
                int[] parent1 = tournamentSelect(population, fitness, random);
                int[] parent2 = tournamentSelect(population, fitness, random);

                int[] child1, child2;
                if (random.nextDouble() < crossoverRate) {
                    child1 = orderCrossover(parent1, parent2, random);
                    child2 = orderCrossover(parent2, parent1, random);
                } else {
                    child1 = Arrays.copyOf(parent1, nPoints);
                    child2 = Arrays.copyOf(parent2, nPoints);
                }
                swapMutation(child1, random);
                swapMutation(child2, random);
                newPopulation[i] = child1;
                if (i + 1 < populationSize)
                    newPopulation[i + 1] = child2;
            }
            population = newPopulation;
        }

        return bestPath;
    }

    private int[] tournamentSelect(int[][] population, double[] fitness, Random random) {
        int best = random.nextInt(populationSize);

        for (int i = 1; i < tournamentSize; i++) {
            int candidate = random.nextInt(populationSize);
            if (fitness[candidate] > fitness[best])
                best = candidate;
        }

        return Arrays.copyOf(population[best], nPoints);
    }

    private int[] orderCrossover(int[] parent1, int[] parent2, Random random) {
        int[] child = new int[nPoints];
        Arrays.fill(child, -1);

        int start = random.nextInt(nPoints);
        int end   = random.nextInt(nPoints);
        if (start > end) { int tmp = start; start = end; end = tmp; }

        boolean[] inChild = new boolean[nPoints];
        for (int i = start; i <= end; i++) {
            child[i]              = parent1[i];
            inChild[parent1[i]]   = true;
        }

        int pos = (end + 1) % nPoints;
        for (int i = 0; i < nPoints; i++) {
            int city = parent2[(end + 1 + i) % nPoints];
            if (!inChild[city]) {
                child[pos]   = city;
                inChild[city] = true;
                pos = (pos + 1) % nPoints;
            }
        }

        return child;
    }

    private void swapMutation(int[] tour, Random random) {
        if (random.nextDouble() < mutationRate) {
            int i = random.nextInt(nPoints);
            int j = random.nextInt(nPoints);
            while (j == i) j = random.nextInt(nPoints);

            int tmp  = tour[i];
            tour[i]  = tour[j];
            tour[j]  = tmp;
        }
    }

    private int[] randomTour(Random random) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < nPoints; i++) indices.add(i);
        Collections.shuffle(indices, random);

        int[] tour = new int[nPoints];
        for (int i = 0; i < nPoints; i++) tour[i] = indices.get(i);
        return tour;
    }

    private double tourLength(int[] tour) {
        double length = 0.0;
        for (int i = 0; i < nPoints - 1; i++)
            length += cities.get(tour[i]).distanceTo(cities.get(tour[i + 1]));
        length += cities.get(tour[nPoints - 1]).distanceTo(cities.get(tour[0]));
        return length;
    }

    public double getBestPathLength() { return bestPathLength; }
    public int[]  getBestPath()       { return bestPath; }
}