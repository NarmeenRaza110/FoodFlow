package trees;

import java.util.ArrayList;
import java.util.List;

/**
 * Self-balancing AVL Tree with LL, RR, LR, RL rotations.
 */
public class AVLTree {
    public static class Node {
        public double key;
        public String label;
        public int height;
        public Node left, right;

        public Node(double key, String label) {
            this.key = key;
            this.label = label;
            this.height = 1;
        }
    }

    private Node root;
    private final List<String> rotationLog = new ArrayList<>();

    public int height(Node n) {
        return n == null ? 0 : n.height;
    }

    public int getBalance(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    private Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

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
            return node;
        }

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        // LL
        if (balance > 1 && key < node.left.key) {
            rotationLog.add("LL Rotation at " + node.key);
            return rightRotate(node);
        }
        // RR
        if (balance < -1 && key > node.right.key) {
            rotationLog.add("RR Rotation at " + node.key);
            return leftRotate(node);
        }
        // LR
        if (balance > 1 && key > node.left.key) {
            rotationLog.add("LR Rotation at " + node.key);
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        // RL
        if (balance < -1 && key < node.right.key) {
            rotationLog.add("RL Rotation at " + node.key);
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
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
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                Node temp = minValueNode(node.right);
                node.key = temp.key;
                node.label = temp.label;
                node.right = deleteRec(node.right, temp.key);
            }
        }
        if (node == null) return null;

        node.height = Math.max(height(node.left), height(node.right)) + 1;
        int balance = getBalance(node);

        if (balance > 1 && getBalance(node.left) >= 0) return rightRotate(node);
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if (balance < -1 && getBalance(node.right) <= 0) return leftRotate(node);
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    private Node minValueNode(Node node) {
        Node curr = node;
        while (curr.left != null) curr = curr.left;
        return curr;
    }

    public Node search(double key) {
        Node curr = root;
        while (curr != null) {
            if (key == curr.key) return curr;
            curr = key < curr.key ? curr.left : curr.right;
        }
        return null;
    }

    public int getTreeHeight() { return height(root); }
    public Node getRoot() { return root; }
    public List<String> getRotationLog() { return rotationLog; }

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
}
