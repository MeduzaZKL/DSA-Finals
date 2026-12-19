package datastructures;

public final class Queue<T> {
    private Node front;
    private Node rear;
    private int size;

    public void enqueue(T item) {
        Node newNode = new Node(item);
        if (rear == null) {
            front = newNode;
        } else {
            rear.next = newNode;
        }
        rear = newNode;
        size++;
    }

    public T dequeue() {
        if (front == null) {
            return null;
        }

        T item = front.item;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return item;
    }

    public T peek() {
        if (front == null) {
            return null;
        }
        return front.item;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public T[] toArray(T[] destination) {
        if (destination.length < size) {
            throw new IllegalArgumentException("Destination array is smaller than the queue.");
        }

        Node current = front;
        for (int i = 0; i < size; i++) {
            destination[i] = current.item;
            current = current.next;
        }
        return destination;
    }

    private class Node {
        private final T item;
        private Node next;

        private Node(T item) {
            this.item = item;
        }
    }
}
