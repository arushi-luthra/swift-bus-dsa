package datastructures;

import models.Passenger;

public class CustomLinkedList {
    private Node head;
    private Node tail;
    private int size;

    static class Node {
        Passenger data;
        Node next;

        Node(Passenger data) {
            this.data = data;
            this.next = null;
        }
    }

    public CustomLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    // Add passenger to end of list
    public void add(Passenger passenger) {
        Node newNode = new Node(passenger);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    // Check if list is empty
    public boolean isEmpty() {
        return head == null;
    }

    // Remove and return first passenger in list
    public Passenger poll() {
        if (isEmpty()) {
            return null;
        }
        Passenger passenger = head.data;
        head = head.next;
        if (head == null) {
            tail = null;
        }
        size--;
        return passenger;
    }

    // Get current size of list
    public int size() {
        return size;
    }
}
