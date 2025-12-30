package datastructures;

import models.Passenger;

public class CustomQueue {
    private CustomLinkedList list;

    public CustomQueue() {
        this.list = new CustomLinkedList();
    }

    /**
     * Add passenger to the queue
     */
    public void enqueue(Passenger passenger) {
        list.add(passenger);
    }

    /**
     * Remove and return first passenger in queue
     */
    public Passenger dequeue() {
        return list.poll();
    }

    /**
     * Check if queue is empty
     */
    public boolean isEmpty() {
        return list.isEmpty();
    }

    /**
     * Get current size of queue
     */
    public int size() {
        return list.size();
    }
}
