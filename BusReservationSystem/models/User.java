package models;

import java.io.*;
import java.util.*;

public class User {
    public String username;
    public String password;
    public boolean isAdmin;

    public User(String username, String password, boolean isAdmin) {
        this.username = username;
        this.password = password;
        this.isAdmin = isAdmin;
    }

    public static void saveUsersToFile(List<User> users, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (User user : users) {
                String line = user.username + "," + user.password + "," + user.isAdmin;
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public static List<User> loadUsersFromFile(String filePath) throws IOException {
        List<User> users = new ArrayList<>();
        File file = new File(filePath);

        // Create file if it doesn't exist
        if (!file.exists()) {
            // Create default admin account
            users.add(new User("admin", "admin123", true));
            saveUsersToFile(users, filePath);
            return users;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String username = parts[0];
                    String password = parts[1];
                    boolean isAdmin = Boolean.parseBoolean(parts[2]);
                    users.add(new User(username, password, isAdmin));
                }
            }
        }
        return users;
    }
}