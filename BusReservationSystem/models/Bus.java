package models;

import datastructures.CustomQueue;

public class Bus {
    public int totalSeats = 10;
    public boolean[] seats = new boolean[totalSeats];
    public Passenger[] bookings = new Passenger[totalSeats];
    public CustomQueue waitlist = new CustomQueue();
}
