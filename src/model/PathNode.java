package model;

/**
 * Node used in pathfinding algorithms.
 * Stores costs for Dijkstra and A* algorithms.
 */
public class PathNode implements Comparable<PathNode> {
    private Cell cell;
    private int gCost;      // Cost from start
    private int hCost;      // Heuristic cost to goal (for A*)
    private PathNode parent;

    public PathNode(Cell cell) {
        this.cell = cell;
        this.gCost = Integer.MAX_VALUE;
        this.hCost = 0;
        this.parent = null;
    }

    public PathNode(Cell cell, int gCost, int hCost, PathNode parent) {
        this.cell = cell;
        this.gCost = gCost;
        this.hCost = hCost;
        this.parent = parent;
    }

    public int getFCost() {
        return gCost + hCost;
    }

    // Getters
    public Cell getCell() { return cell; }
    public int getGCost() { return gCost; }
    public int getHCost() { return hCost; }
    public PathNode getParent() { return parent; }

    // Setters
    public void setGCost(int gCost) { this.gCost = gCost; }
    public void setHCost(int hCost) { this.hCost = hCost; }
    public void setParent(PathNode parent) { this.parent = parent; }

    @Override
    public int compareTo(PathNode other) {
        int fCompare = Integer.compare(this.getFCost(), other.getFCost());
        if (fCompare != 0) return fCompare;
        // Tie-breaker: lower h-cost preferred
        return Integer.compare(this.hCost, other.hCost);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof PathNode) {
            return this.cell.equals(((PathNode) obj).cell);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return cell.hashCode();
    }
}
