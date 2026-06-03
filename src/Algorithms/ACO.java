package Algorithms;
import Tools.City;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class ACO {

    private final List<City> cities;
    private final int nPoints;
    private final int nAnts;
    private final int nIterations;
    private final double alpha;
    private final double beta;
    private final double evaporationRate;
    private final double Q;

    private double[][] pheromone;
    private int[] bestPath;
    private double bestPathLength;

    public ACO(List<City> cities, int nAnts, int nIterations,
               double alpha, double beta, double evaporationRate, double Q) {
        this.cities        = cities;
        this.nPoints       = cities.size();
        this.nAnts         = nAnts;
        this.nIterations   = nIterations;
        this.alpha         = alpha;
        this.beta          = beta;
        this.evaporationRate = evaporationRate;
        this.Q             = Q;
        this.bestPathLength = Double.MAX_VALUE;

        this.pheromone = new double[nPoints][nPoints];
        for (double[] row : pheromone)
            Arrays.fill(row, 1.0);
    }

    public ACO(List<City> cities) {
        this(cities, 0, 0, 0, 0, 0, 0);
    }

    private double distance(int i, int j) {
        return cities.get(i).distanceTo(cities.get(j));
    }

    public int[] run() {
        Random random = new Random();

        for (int iteration = 0; iteration < nIterations; iteration++) {

            int[][] paths       = new int[nAnts][nPoints];
            double[] pathLengths = new double[nAnts];

            for (int ant = 0; ant < nAnts; ant++) {

                boolean[] visited    = new boolean[nPoints];
                int currentPoint     = random.nextInt(nPoints);
                visited[currentPoint] = true;

                int[] path    = new int[nPoints];
                path[0]       = currentPoint;
                double length = 0.0;

                for (int step = 1; step < nPoints; step++) {

                    List<Integer> unvisited = new ArrayList<>();
                    for (int k = 0; k < nPoints; k++)
                        if (!visited[k]) unvisited.add(k);

                    double[] probabilities = new double[unvisited.size()];
                    double sum = 0.0;

                    for (int i = 0; i < unvisited.size(); i++) {
                        int next = unvisited.get(i);
                        double dist = distance(currentPoint, next);
                        probabilities[i] = Math.pow(pheromone[currentPoint][next], alpha)
                                * Math.pow(1.0 / dist, beta);
                        sum += probabilities[i];
                    }

                    for (int i = 0; i < probabilities.length; i++)
                        probabilities[i] /= sum;

                    int nextPoint = rouletteWheel(unvisited, probabilities, random);

                    path[step] = nextPoint;
                    length += distance(currentPoint, nextPoint);
                    visited[nextPoint] = true;
                    currentPoint = nextPoint;
                }

                length += distance(path[nPoints - 1], path[0]);

                paths[ant]       = path;
                pathLengths[ant] = length;

                if (length < bestPathLength) {
                    bestPathLength = length;
                    bestPath       = Arrays.copyOf(path, nPoints);
                    System.out.printf("Iter %3d | Ant %2d | Best = %.4f%n",
                            iteration, ant, bestPathLength);
                }
            }

            for (int i = 0; i < nPoints; i++)
                for (int j = 0; j < nPoints; j++)
                    pheromone[i][j] *= evaporationRate;

            for (int ant = 0; ant < nAnts; ant++) {
                double deposit = Q / pathLengths[ant];
                int[] path     = paths[ant];

                for (int i = 0; i < nPoints - 1; i++) {
                    pheromone[path[i]][path[i + 1]] += deposit;
                    pheromone[path[i + 1]][path[i]] += deposit; // đối xứng
                }
                pheromone[path[nPoints - 1]][path[0]] += deposit;
                pheromone[path[0]][path[nPoints - 1]] += deposit;
            }
        }

        return bestPath;
    }

    private int rouletteWheel(List<Integer> candidates,
                              double[] probabilities, Random random) {
        double r = random.nextDouble();
        double cumulative = 0.0;

        for (int i = 0; i < candidates.size(); i++) {
            cumulative += probabilities[i];
            if (r <= cumulative) return candidates.get(i);
        }

        return candidates.get(candidates.size() - 1); // fallback
    }

    public double getBestPathLength() { return bestPathLength; }
    public int[]  getBestPath()       { return bestPath; }
}
