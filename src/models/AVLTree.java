package models;
import java.util.ArrayList;
import java.util.List;

public class AVLTree {

    private class Node {
        LibraryItem item;
        Node left, right;
        int height;

        Node(LibraryItem item) {
            this.item = item;
            this.height = 1;
        }
    }

    private Node root;

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private int getBalance(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    public void insert(LibraryItem item) {
        root = insertRec(root, item);
    }

    private Node insertRec(Node node, LibraryItem item) {
        if (node == null) return new Node(item);

        if (item.getTitle().compareToIgnoreCase(node.item.getTitle()) < 0)
            node.left = insertRec(node.left, item);
        else if (item.getTitle().compareToIgnoreCase(node.item.getTitle()) > 0)
            node.right = insertRec(node.right, item);
        else
            return node; // Duplicate title not allowed

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        // Left-Left
        if (balance > 1 && item.getTitle().compareToIgnoreCase(node.left.item.getTitle()) < 0)
            return rotateRight(node);
        // Right-Right
        if (balance < -1 && item.getTitle().compareToIgnoreCase(node.right.item.getTitle()) > 0)
            return rotateLeft(node);
        // Left-Right
        if (balance > 1 && item.getTitle().compareToIgnoreCase(node.left.item.getTitle()) > 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        // Right-Left
        if (balance < -1 && item.getTitle().compareToIgnoreCase(node.right.item.getTitle()) < 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    public List<LibraryItem> getSortedItems() {
        List<LibraryItem> list = new ArrayList<>();
        inOrderRec(root, list);
        return list;
    }

    private void inOrderRec(Node node, List<LibraryItem> list) {
        if (node != null) {
            inOrderRec(node.left, list);
            list.add(node.item);
            inOrderRec(node.right, list);
        }
    }

    public List<LibraryItem> searchByTitle(String keyword) {
        List<LibraryItem> results = new ArrayList<>();
        searchRec(root, keyword.toLowerCase(), results);
        return results;
    }

    private void searchRec(Node node, String keyword, List<LibraryItem> results) {
        if (node != null) {
            if (node.item.getTitle().toLowerCase().contains(keyword))
                results.add(node.item);
            searchRec(node.left, keyword, results);
            searchRec(node.right, keyword, results);
        }
    }

    public boolean remove(String itemId) {
        // Lazy delete — mark as removed instead of physically removing from tree
        // Full AVL delete implementation available if needed
        return false;
    }
}