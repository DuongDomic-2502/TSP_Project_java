package Algorithms;

import Tools.City;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SA {

    private final List<City> cities;
    private final int        nPoints;
    private final double initialTemperature;
    private final double minTemperature;
    private final double coolingRate;
    private int[]  bestPath;
    private double bestPathLength;


    public SA(List<City> cities,
              double initialTemperature,
              double minTemperature,
              double coolingRate) {
        this.cities             = cities;
        this.nPoints            = cities.size();
        this.initialTemperature = initialTemperature;
        this.minTemperature     = minTemperature;
        this.coolingRate        = coolingRate;
        this.bestPathLength     = Double.MAX_VALUE;
    }

    public SA(List<City> cities) {
        this(cities, 0, 0, 0);
    }

    public int[] run() {
        Random random = new Random();
        int[]  currentPath   = randomTour(random);
        double currentLength = tourLength(currentPath);

        bestPath       = Arrays.copyOf(currentPath, nPoints);
        bestPathLength = currentLength;

        double temperature = initialTemperature;
        int    iteration   = 0;

        while (temperature > minTemperature) {

            int[] newPath    = swap(currentPath, random);
            double newLength = tourLength(newPath);

            double delta = newLength - currentLength;

            if (delta < 0 || Math.exp(-delta / temperature) > random.nextDouble()) {
                currentPath   = newPath;
                currentLength = newLength;
            }

            if (currentLength < bestPathLength) {
                bestPathLength = currentLength;
                bestPath       = Arrays.copyOf(currentPath, nPoints);
                System.out.printf("Iter %6d | T = %10.4f | Best = %.4f%n",
                        iteration, temperature, bestPathLength);
            }

            temperature *= coolingRate;
            iteration++;
        }

        return bestPath;
    }

    private int[] randomTour(Random random) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < nPoints; i++) indices.add(i);
        Collections.shuffle(indices, random);

        int[] tour = new int[nPoints];
        for (int i = 0; i < nPoints; i++) tour[i] = indices.get(i);
        return tour;
    }

    private int[] swap(int[] tour, Random random) {
        int[] newTour = Arrays.copyOf(tour, nPoints);

        int i = random.nextInt(nPoints);
        int j = random.nextInt(nPoints);
        while (j == i) j = random.nextInt(nPoints);

        int tmp    = newTour[i];
        newTour[i] = newTour[j];
        newTour[j] = tmp;

        return newTour;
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