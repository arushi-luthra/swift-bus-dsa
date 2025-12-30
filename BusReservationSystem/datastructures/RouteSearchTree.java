package datastructures;

import models.Route;

public class RouteSearchTree {
    private TreeNode root;

    static class TreeNode {
        Route data;
        TreeNode left;
        TreeNode right;

        TreeNode(Route data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }
    }

    /** Insert a route into the BST */
    public void insert(Route route) {
        root = insertRecursive(root, route);
    }

    private TreeNode insertRecursive(TreeNode node, Route route) {
        if (node == null) {
            return new TreeNode(route);
        }
        if (route.routeId < node.data.routeId) {
            node.left = insertRecursive(node.left, route);
        } else if (route.routeId > node.data.routeId) {
            node.right = insertRecursive(node.right, route);
        }
        return node;
    }

    /** Search for a route by ID in the BST */
    public Route search(int routeId) {
        TreeNode node = searchRecursive(root, routeId);
        return node != null ? node.data : null;
    }

    private TreeNode searchRecursive(TreeNode node, int routeId) {
        if (node == null || node.data.routeId == routeId) {
            return node;
        }
        if (routeId < node.data.routeId) {
            return searchRecursive(node.left, routeId);
        } else {
            return searchRecursive(node.right, routeId);
        }
    }

    /** Delete a route from the BST by ID */
    public void delete(int routeId) {
        root = deleteRecursive(root, routeId);
    }

    private TreeNode deleteRecursive(TreeNode node, int routeId) {
        if (node == null) {
            return null;
        }
        if (routeId < node.data.routeId) {
            node.left = deleteRecursive(node.left, routeId);
        } else if (routeId > node.data.routeId) {
            node.right = deleteRecursive(node.right, routeId);
        } else {
            // Node with one or no child
            if (node.left == null) {
                return node.right;
            } else if (node.right == null) {
                return node.left;
            }
            // Node with two children: get the inorder successor
            Route minRoute = minValue(node.right);
            node.data = minRoute;
            node.right = deleteRecursive(node.right, minRoute.routeId);
        }
        return node;
    }

    /** Find the minimum value (leftmost node) in a BST */
    private Route minValue(TreeNode node) {
        Route minv = node.data;
        while (node.left != null) {
            minv = node.left.data;
            node = node.left;
        }
        return minv;
    }

    /** Perform in-order traversal of the BST */
    public void inOrderTraversal() {
        inOrderTraversalRecursive(root);
    }

    private void inOrderTraversalRecursive(TreeNode node) {
        if (node != null) {
            inOrderTraversalRecursive(node.left);
            Route r = node.data;
            System.out.printf("%-4d %-20s %-20s %-12s %-10d%n",
                    r.routeId, r.source, r.destination, "[" + r.time + "]", r.distance);
            inOrderTraversalRecursive(node.right);
        }
    }

    public void inOrderTraversalWithFare() {
        inOrderTraversalWithFareRecursive(root);
    }

    private void inOrderTraversalWithFareRecursive(TreeNode node) {
        if (node != null) {
            inOrderTraversalWithFareRecursive(node.left);
            Route r = node.data;
            int fare = r.distance * 2;
            System.out.printf("%-4d %-20s %-20s %-12s %-10d Rs. %-10d%n",
                    r.routeId, r.source, r.destination, "[" + r.time + "]", r.distance, fare);
            inOrderTraversalWithFareRecursive(node.right);
        }
    }
}
