package trees;

import java.util.ArrayList;
import java.util.List;

/**
 * Binary Search Tree (BST) for food price indexing and searching.
 */
public class BinarySearchTree {
    public static class Node {
        public double key;
        public String label;
        public Node left, right;

        public Node(double key, String label) {
            this.key = key;
            this.label = label;
        }
    }

    private Node root;

    public void insert(double key, String label) {
        root = insertRec(root, key, label);
    }

    private Node insertRec(Node node, double key, String label) {
        if (node == null) return new Node(key, label);
        if (key < node.key) {
            node.left = insertRec(node.left, key, label);
        } else if (key > node.key) {
            node.right = insertRec(node.right, key, label);
        } else {
            node.label = label;
        }
        return node;
    }

    public Node search(double key) {
        return searchRec(root, key);
    }

    private Node searchRec(Node node, double key) {
        if (node == null || node.key == key) return node;
        return key < node.key ? searchRec(node.left, key) : searchRec(node.right, key);
    }

    public void delete(double key) {
        root = deleteRec(root, key);
    }

    private Node deleteRec(Node node, double key) {
        if (node == null) return null;
        if (key < node.key) {
            node.left = deleteRec(node.left, key);
        } else if (key > node.key) {
            node.right = deleteRec(node.right, key);
        } else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node min = minNode(node.right);
            node.key = min.key;
            node.label = min.label;
            node.right = deleteRec(node.right, min.key);
        }
        return node;
    }

    private Node minNode(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    public int height() {
        return heightRec(root);
    }

    private int heightRec(Node node) {
        if (node == null) return 0;
        return 1 + Math.max(heightRec(node.left), heightRec(node.right));
    }

    public List<Double> inorder() {
        List<Double> res = new ArrayList<>();
        inorderRec(root, res);
        return res;
    }

    private void inorderRec(Node node, List<Double> res) {
        if (node == null) return;
        inorderRec(node.left, res);
        res.add(node.key);
        inorderRec(node.right, res);
    }

    public List<Double> preorder() {
        List<Double> res = new ArrayList<>();
        preorderRec(root, res);
        return res;
    }

    private void preorderRec(Node node, List<Double> res) {
        if (node == null) return;
        res.add(node.key);
        preorderRec(node.left, res);
        preorderRec(node.right, res);
    }

    public List<Double> postorder() {
        List<Double> res = new ArrayList<>();
        postorderRec(root, res);
        return res;
    }

    private void postorderRec(Node node, List<Double> res) {
        if (node == null) return;
        postorderRec(node.left, res);
        postorderRec(node.right, res);
        res.add(node.key);
    }

    public Node getRoot() { return root; }
}
