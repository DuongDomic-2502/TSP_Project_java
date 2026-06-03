package Tools;
import java.io.*;
import java.util.*;

public class City {

    private int id;
    private double x;
    private double y;

    public City(int id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public int getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double distanceTo(City other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toString() {
        return "City " + id + " (" + x + ", " + y + ")";
    }

    public static List<City> loadCities(String fileName) {
        List<City> cities = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {

            String line;
            int id = 0;

            while ((line = br.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\s+");

                double x = Double.parseDouble(parts[0]);
                double y = Double.parseDouble(parts[1]);

                cities.add(new City(id++, x, y));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return cities;
    }

    public static double[][] buildDistanceMatrix(List<City> cities) {
        int n = cities.size();
        double[][] dist = new double[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = i; j < n; j++) {

                if (i == j) {
                    dist[i][j] = 0;
                } else {
                    double d = cities.get(i).distanceTo(cities.get(j));
                    dist[i][j] = d;
                    dist[j][i] = d;
                }
            }
        }

        return dist;
    }
}