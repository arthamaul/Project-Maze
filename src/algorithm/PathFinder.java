package algorithm;

import model.Cell;
import model.PathNode;

import java.util.*;

/**
 * Pathfinding algorithms for maze solving.
 * Supports BFS, DFS, Dijkstra, and A*.
 */
public class PathFinder {
    private Cell[][] grid;
    private int rows;
    private int cols;
    private Cell start;
    private Cell goal;
    
    // For visualization
    private Set<Cell> visitedCells;
    private List<Cell> solutionPath;

    public PathFinder(Cell[][] grid) {
        this.grid = grid;
        this.rows = grid.length;
        this.cols = grid[0].length;
        this.start = grid[0][0];
        this.goal = grid[rows - 1][cols - 1];
        this.visitedCells = new HashSet<>();
        this.solutionPath = new ArrayList<>();
    }

    public void setStartAndGoal(Cell start, Cell goal) {
        this.start = start;
        this.goal = goal;
    }

    /**
     * Reset for new search.
     */
    public void reset() {
        visitedCells.clear();
        solutionPath.clear();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c].setVisited(false);
            }
        }
    }

    // ==================== BFS ====================
    
    public boolean solveBFS() {
        reset();
        Queue<Cell> queue = new LinkedList<>();
        Map<Cell, Cell> parentMap = new HashMap<>();

        queue.offer(start);
        start.setVisited(true);
        visitedCells.add(start);

        while (!queue.isEmpty()) {
            Cell current = queue.poll();

            if (current.equals(goal)) {
                reconstructPath(parentMap);
                return true;
            }

            for (Cell neighbor : getAccessibleNeighbors(current)) {
                if (!neighbor.isVisited()) {
                    neighbor.setVisited(true);
                    visitedCells.add(neighbor);
                    parentMap.put(neighbor, current);
                    queue.offer(neighbor);
                }
            }
        }

        return false;
    }

    // ==================== DFS ====================
    
    public boolean solveDFS() {
        reset();
        Map<Cell, Cell> parentMap = new HashMap<>();
        boolean found = dfsRecursive(start, parentMap);
        
        if (found) {
            reconstructPath(parentMap);
        }
        
        return found;
    }

    private boolean dfsRecursive(Cell current, Map<Cell, Cell> parentMap) {
        current.setVisited(true);
        visitedCells.add(current);

        if (current.equals(goal)) {
            return true;
        }

        for (Cell neighbor : getAccessibleNeighbors(current)) {
            if (!neighbor.isVisited()) {
                parentMap.put(neighbor, current);
                if (dfsRecursive(neighbor, parentMap)) {
                    return true;
                }
            }
        }

        return false;
    }

    // ==================== Dijkstra ====================
    
    public boolean solveDijkstra() {
        reset();
        PriorityQueue<PathNode> pq = new PriorityQueue<>();
        Map<Cell, Integer> distances = new HashMap<>();
        Map<Cell, Cell> parentMap = new HashMap<>();

        PathNode startNode = new PathNode(start, 0, 0, null);
        pq.offer(startNode);
        distances.put(start, 0);

        while (!pq.isEmpty()) {
            PathNode currentNode = pq.poll();
            Cell current = currentNode.getCell();

            if (current.isVisited()) continue;
            current.setVisited(true);
            visitedCells.add(current);

            if (current.equals(goal)) {
                reconstructPath(parentMap);
                return true;
            }

            for (Cell neighbor : getAccessibleNeighbors(current)) {
                if (!neighbor.isVisited()) {
                    int newDist = distances.get(current) + neighbor.getType().getCost();
                    
                    if (newDist < distances.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                        distances.put(neighbor, newDist);
                        parentMap.put(neighbor, current);
                        pq.offer(new PathNode(neighbor, newDist, 0, currentNode));
                    }
                }
            }
        }

        return false;
    }

    // ==================== A* ====================
    
    public boolean solveAStar() {
        reset();
        PriorityQueue<PathNode> openSet = new PriorityQueue<>();
        Map<Cell, Integer> gScore = new HashMap<>();
        Map<Cell, Cell> parentMap = new HashMap<>();
        Set<Cell> closedSet = new HashSet<>();

        gScore.put(start, 0);
        int h = heuristic(start);
        openSet.offer(new PathNode(start, 0, h, null));

        while (!openSet.isEmpty()) {
            PathNode currentNode = openSet.poll();
            Cell current = currentNode.getCell();

            if (closedSet.contains(current)) continue;
            closedSet.add(current);
            visitedCells.add(current);

            if (current.equals(goal)) {
                reconstructPath(parentMap);
                return true;
            }

            for (Cell neighbor : getAccessibleNeighbors(current)) {
                if (closedSet.contains(neighbor)) continue;

                int tentativeG = gScore.get(current) + neighbor.getType().getCost();
                
                if (tentativeG < gScore.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    parentMap.put(neighbor, current);
                    gScore.put(neighbor, tentativeG);
                    int hCost = heuristic(neighbor);
                    openSet.offer(new PathNode(neighbor, tentativeG, hCost, currentNode));
                }
            }
        }

        return false;
    }

    /**
     * Manhattan distance heuristic.
     */
    private int heuristic(Cell cell) {
        return Math.abs(cell.getRow() - goal.getRow()) + Math.abs(cell.getCol() - goal.getCol());
    }

    // ==================== Helpers ====================

    private List<Cell> getAccessibleNeighbors(Cell cell) {
        List<Cell> neighbors = new ArrayList<>();
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        
        for (int[] dir : dirs) {
            int nr = cell.getRow() + dir[0];
            int nc = cell.getCol() + dir[1];
            
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                Cell neighbor = grid[nr][nc];
                if (cell.canMoveTo(neighbor)) {
                    neighbors.add(neighbor);
                }
            }
        }
        
        return neighbors;
    }

    private void reconstructPath(Map<Cell, Cell> parentMap) {
        solutionPath.clear();
        Cell current = goal;
        
        while (current != null) {
            solutionPath.add(0, current);
            current = parentMap.get(current);
        }
    }

    /**
     * Calculate total cost of solution path.
     */
    public int getPathCost() {
        int cost = 0;
        for (Cell cell : solutionPath) {
            cost += cell.getType().getCost();
        }
        return cost;
    }

    // Getters for visualization
    public Set<Cell> getVisitedCells() { return visitedCells; }
    public List<Cell> getSolutionPath() { return solutionPath; }
}
