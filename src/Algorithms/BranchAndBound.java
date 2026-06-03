package Algorithms;

import Tools.City;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BranchAndBound {

    private final List<City> cities;
    private final int n;
    private final double[][] dist;

    private double[] minEdge;

    private double bestCost;
    private int[] bestPath;

    public BranchAndBound(List<City> cities) {
        this.cities = cities;
        this.n = cities.size();

        this.dist = buildDistanceMatrix();

        this.bestCost = Double.MAX_VALUE;
        this.bestPath = new int[n];

        computeMinEdges();
    }

    public List<City> solve() {
        boolean[] visited = new boolean[n];
        int[] currentPath = new int[n];

        visited[0] = true;
        currentPath[0] = 0;

        dfs(0, 1, 0.0, visited, currentPath);

        List<City> route = new ArrayList<>();
        for (int idx : bestPath) {
            route.add(cities.get(idx));
        }

        return route;
    }

    public double getBestCost() {
        return bestCost;
    }

    public int[] getBestPathIndices() {
        return Arrays.copyOf(bestPath, n);
    }

    private void dfs(int currentCity,
                     int level,
                     double currentCost,
                     boolean[] visited,
                     int[] currentPath) {

        if (level == n) {
            double totalCost = currentCost + dist[currentCity][0];

            if (totalCost < bestCost) {
                bestCost = totalCost;
                System.arraycopy(currentPath, 0, bestPath, 0, n);
            }

            return;
        }

        double bound = lowerBound(currentCost, visited);

        if (bound >= bestCost) {
            return;
        }

        for (int next = 1; next < n; next++) {
            if (!visited[next]) {

                visited[next] = true;
                currentPath[level] = next;

                dfs(
                        next,
                        level + 1,
                        currentCost + dist[currentCity][next],
                        visited,
                        currentPath
                );

                visited[next] = false;
            }
        }
    }

    private double lowerBound(double currentCost,
                              boolean[] visited) {

        double bound = currentCost;

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                bound += minEdge[i];
            }
        }

        return bound;
    }

    private void computeMinEdges() {
        minEdge = new double[n];

        for (int i = 0; i < n; i++) {
            minEdge[i] = Double.MAX_VALUE;

            for (int j = 0; j < n; j++) {
                if (i != j) {
                    minEdge[i] = Math.min(minEdge[i], dist[i][j]);
                }
            }
        }
    }

    private double[][] buildDistanceMatrix() {
        double[][] matrix = new double[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {

                if (i == j) {
                    matrix[i][j] = 0.0;
                } else {
                    matrix[i][j] =
                            cities.get(i).distanceTo(cities.get(j));
                }
            }
        }

        return matrix;
    }
}