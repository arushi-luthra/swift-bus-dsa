package models;

import java.io.*;
import java.util.*;

public class Route {
    public int routeId;
    public String source;
    public String destination;
    public String time;
    public int distance;
    public Bus bus = new Bus();

    public Route(int routeId, String source, String destination, String time, int distance) {
        this.routeId = routeId;
        this.source = source;
        this.destination = destination;
        this.time = time;
        this.distance = distance;
    }

    public static void saveRoutesToFile(List<Route> routes, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Route route : routes) {
                String line = route.routeId + "," + route.source + "," + route.destination + "," + route.time + ","
                        + route.distance;
                writer.write(line);
                writer.newLine();
                // Debug statement removed
            }
        }
    }

    public static List<Route> loadRoutesFromFile(String filePath) throws IOException {
        List<Route> routes = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    int routeId = Integer.parseInt(parts[0]);
                    String source = parts[1];
                    String destination = parts[2];
                    String time = parts[3];
                    int distance = Integer.parseInt(parts[4]);
                    routes.add(new Route(routeId, source, destination, time, distance));
                }
            }
        }
        return routes;
    }
}