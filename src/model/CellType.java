package model;

import java.awt.Color;

/**
 * Cell types with associated costs for weighted pathfinding.
 */
public enum CellType {
    GRASS(1, new Color(144, 238, 144)),    // Light green
    MUD(5, new Color(139, 90, 43)),        // Brown
    WATER(10, new Color(100, 149, 237));   // Cornflower blue

    private final int cost;
    private final Color color;

    CellType(int cost, Color color) {
        this.cost = cost;
        this.color = color;
    }

    public int getCost() {
        return cost;
    }

    public Color getColor() {
        return color;
    }
}
