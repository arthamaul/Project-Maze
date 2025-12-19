package algorithm;

import model.Cell;

import java.util.*;

/**
 * Generates a maze using Prim's algorithm.
 */
public class MazeGenerator {
    private int rows;
    private int cols;
    private Cell[][] grid;
    private Random random;

    public MazeGenerator(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.random = new Random();
    }

    /**
     * Generate a maze grid using Prim's algorithm.
     */
    public Cell[][] generate() {
        // Initialize grid
        grid = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = new Cell(r, c);
            }
        }

        // Prim's algorithm
        List<Cell> frontier = new ArrayList<>();
        
        // Start from random cell
        Cell start = grid[random.nextInt(rows)][random.nextInt(cols)];
        start.setVisited(true);
        addFrontier(start, frontier);

        while (!frontier.isEmpty()) {
            // Pick random frontier cell
            int index = random.nextInt(frontier.size());
            Cell current = frontier.remove(index);

            // Find visited neighbors
            List<Cell> visitedNeighbors = getVisitedNeighbors(current);
            
            if (!visitedNeighbors.isEmpty()) {
                // Connect to a random visited neighbor
                Cell neighbor = visitedNeighbors.get(random.nextInt(visitedNeighbors.size()));
                current.removeWallTo(neighbor);
                current.setVisited(true);
                addFrontier(current, frontier);
            }
        }

        // Reset visited flags for pathfinding
        resetVisited();

        return grid;
    }

    /**
     * Add unvisited neighbors to frontier.
     */
    private void addFrontier(Cell cell, List<Cell> frontier) {
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        
        for (int[] dir : dirs) {
            int nr = cell.getRow() + dir[0];
            int nc = cell.getCol() + dir[1];
            
            if (isValid(nr, nc) && !grid[nr][nc].isVisited() && !frontier.contains(grid[nr][nc])) {
                frontier.add(grid[nr][nc]);
            }
        }
    }

    /**
     * Get visited neighbors of a cell.
     */
    private List<Cell> getVisitedNeighbors(Cell cell) {
        List<Cell> neighbors = new ArrayList<>();
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        
        for (int[] dir : dirs) {
            int nr = cell.getRow() + dir[0];
            int nc = cell.getCol() + dir[1];
            
            if (isValid(nr, nc) && grid[nr][nc].isVisited()) {
                neighbors.add(grid[nr][nc]);
            }
        }
        
        return neighbors;
    }

    private boolean isValid(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    private void resetVisited() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c].setVisited(false);
            }
        }
    }

    public Cell[][] getGrid() {
        return grid;
    }
}
