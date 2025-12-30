// package models;

// import java.io.*;
// import java.util.*;

// public class BookingRecord {
//     public String source;
//     public String destination;
//     public String time;
//     public int distance;
//     public String passengerName;
//     public int passengerAge;
//     public int seatNumber;

//     public BookingRecord(String source, String destination, String time, int distance,
//                          String passengerName, int passengerAge, int seatNumber) {
//         this.source = source;
//         this.destination = destination;
//         this.time = time;
//         this.distance = distance;
//         this.passengerName = passengerName;
//         this.passengerAge = passengerAge;
//         this.seatNumber = seatNumber;
//     }

//     public static void saveBookingsToFile(List<BookingRecord> bookings, String filePath) throws IOException {
//         try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
//             for (BookingRecord booking : bookings) {
//                 String line = booking.source + "," + booking.destination + "," + booking.time + "," + booking.distance + "," +
//                              booking.passengerName + "," + booking.passengerAge + "," + booking.seatNumber;
//                 writer.write(line);
//                 writer.newLine();
//                 System.out.println("Saved booking: " + line); // Debug statement
//             }
//         }
//     }

//     public static List<BookingRecord> loadBookingsFromFile(String filePath) throws IOException {
//         List<BookingRecord> bookings = new ArrayList<>();
//         try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
//             String line;
//             while ((line = reader.readLine()) != null) {
//                 String[] parts = line.split(",");
//                 if (parts.length == 7) {
//                     String source = parts[0];
//                     String destination = parts[1];
//                     String time = parts[2];
//                     int distance = Integer.parseInt(parts[3]);
//                     String passengerName = parts[4];
//                     int passengerAge = Integer.parseInt(parts[5]);
//                     int seatNumber = Integer.parseInt(parts[6]);
//                     bookings.add(new BookingRecord(source, destination, time, distance, passengerName, passengerAge, seatNumber));
//                 }
//             }
//         }
//         return bookings;
//     }
// }

package models;

import java.io.*;
import java.util.*;

public class BookingRecord {
    public String source;
    public String destination;
    public String time;
    public int distance;
    public String passengerName;
    public int passengerAge;
    public int seatNumber;

    public BookingRecord(String source, String destination, String time, int distance,
            String passengerName, int passengerAge, int seatNumber) {
        this.source = source;
        this.destination = destination;
        this.time = time;
        this.distance = distance;
        this.passengerName = passengerName;
        this.passengerAge = passengerAge;
        this.seatNumber = seatNumber;
    }

    public static void saveBookingsToFile(List<BookingRecord> bookings, String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (BookingRecord booking : bookings) {
                String line = booking.source + "," + booking.destination + "," + booking.time + "," + booking.distance
                        + "," +
                        booking.passengerName + "," + booking.passengerAge + "," + booking.seatNumber;
                writer.write(line);
                writer.newLine();
                // Debug statement removed
            }
        }
    }

    public static List<BookingRecord> loadBookingsFromFile(String filePath) throws IOException {
        List<BookingRecord> bookings = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 7) {
                    String source = parts[0];
                    String destination = parts[1];
                    String time = parts[2];
                    int distance = Integer.parseInt(parts[3]);
                    String passengerName = parts[4];
                    int passengerAge = Integer.parseInt(parts[5]);
                    int seatNumber = Integer.parseInt(parts[6]);
                    bookings.add(new BookingRecord(source, destination, time, distance, passengerName, passengerAge,
                            seatNumber));
                }
            }
        }
        return bookings;
    }
}