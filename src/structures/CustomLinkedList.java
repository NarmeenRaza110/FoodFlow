package structures;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Custom Singly LinkedList implementation for dynamic shopping cart management.
 */
public class CustomLinkedList<T> {
    private static class Node<T> {
        T data;
        Node<T> next;
        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void add(T item) {
        Node<T> node = new Node<>(item);
        if (head == null) {
            head = tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    public boolean removeIf(Predicate<T> predicate) {
        Node<T> prev = null;
        Node<T> curr = head;
        while (curr != null) {
            if (predicate.test(curr.data)) {
                if (prev == null) {
                    head = curr.next;
                } else {
                    prev.next = curr.next;
                }
                if (curr == tail) {
                    tail = prev;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public T search(Predicate<T> predicate) {
        Node<T> curr = head;
        while (curr != null) {
            if (predicate.test(curr.data)) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    public List<T> traverse() {
        List<T> list = new ArrayList<>();
        Node<T> curr = head;
        while (curr != null) {
            list.add(curr.data);
            curr = curr.next;
        }
        return list;
    }

    public void clear() {
        head = tail = null;
        size = 0;
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
}
