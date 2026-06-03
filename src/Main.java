import Algorithms.ACO;
import Algorithms.BranchAndBound;
import Algorithms.SA;
import Algorithms.GA;
import Tools.City;
import Tools.Plot;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<City> cities = City.loadCities("C:\\Users\\Pc\\IdeaProjects\\TSP_DAA\\src\\Data\\cities_128.data");
//        runBranchAndBound(cities);
        runACO(cities);
//        runSA(cities);
//        runGA(cities);
    }

    private static void runBranchAndBound(List<City> cities) {
        BranchAndBound solver = new BranchAndBound(cities);

        long start = System.currentTimeMillis();
        solver.solve();
        long elapsed = System.currentTimeMillis() - start;

        System.out.println("===== BRANCH AND BOUND =====");
        System.out.printf("Best cost:    %.2f%n", solver.getBestCost());
        System.out.printf("Running time: %d ms%n", elapsed);
        Plot.showTour(cities, solver.getBestPathIndices(), "TSP - Branch and Bound");
    }

    private static void runACO(List<City> cities) {
        ACO aco = new ACO(cities, 20, 200, 1.0, 2.0, 0.5, 100.0);

        long start = System.currentTimeMillis();
        int[] tour = aco.run();
        long elapsed = System.currentTimeMillis() - start;

        System.out.println("\n===== ANT COLONY OPTIMIZATION =====");
        System.out.printf("Best tour length: %.4f%n", aco.getBestPathLength());
        System.out.printf("Running time:     %d ms%n", elapsed);
        System.out.print("Tour: ");
        for (int city : tour) System.out.print(city + " ");
        System.out.println();
        Plot.showTour(cities, tour, "ACO - TSP Result");
    }

    private static void runSA(List<City> cities) {
        SA sa = new SA(cities, 10_000.0, 1e-3, 0.9995);

        long start = System.currentTimeMillis();
        int[] tour = sa.run();
        long elapsed = System.currentTimeMillis() - start;

        System.out.println("\n===== SIMULATED ANNEALING =====");
        System.out.printf("Best tour length: %.4f%n", sa.getBestPathLength());
        System.out.printf("Running time:     %d ms%n", elapsed);
        System.out.print("Tour: ");
        for (int city : tour) System.out.print(city + " ");
        System.out.println();
        Plot.showTour(cities, tour, "SA - TSP Result");
    }

    private static void runGA(List<City> cities) {
        GA ga = new GA(cities, 100, 500, 0.9, 0.01, 5);

        long start = System.currentTimeMillis();
        int[] tour = ga.run();
        long elapsed = System.currentTimeMillis() - start;

        System.out.println("\n===== GENETIC ALGORITHM =====");
        System.out.printf("Best tour length: %.4f%n", ga.getBestPathLength());
        System.out.printf("Running time:     %d ms%n", elapsed);
        System.out.print("Tour: ");
        for (int city : tour) System.out.print(city + " ");
        System.out.println();
        Plot.showTour(cities, tour, "GA - TSP Result");
    }
}