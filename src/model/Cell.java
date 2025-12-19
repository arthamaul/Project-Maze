package model;

/**
 * Represents a cell in the maze grid.
 * Has walls on all four sides and a type for weighted pathfinding.
 */
public class Cell {
    private int row;
    private int col;
    private boolean topWall = true;
    private boolean rightWall = true;
    private boolean bottomWall = true;
    private boolean leftWall = true;
    private boolean visited = false;
    private CellType type = CellType.GRASS;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    // Getters
    public int getRow() { return row; }
    public int getCol() { return col; }
    public boolean hasTopWall() { return topWall; }
    public boolean hasRightWall() { return rightWall; }
    public boolean hasBottomWall() { return bottomWall; }
    public boolean hasLeftWall() { return leftWall; }
    public boolean isVisited() { return visited; }
    public CellType getType() { return type; }

    // Setters
    public void setTopWall(boolean topWall) { this.topWall = topWall; }
    public void setRightWall(boolean rightWall) { this.rightWall = rightWall; }
    public void setBottomWall(boolean bottomWall) { this.bottomWall = bottomWall; }
    public void setLeftWall(boolean leftWall) { this.leftWall = leftWall; }
    public void setVisited(boolean visited) { this.visited = visited; }
    public void setType(CellType type) { this.type = type; }

    /**
     * Remove wall between this cell and neighbor.
     */
    public void removeWallTo(Cell neighbor) {
        int dx = neighbor.col - this.col;
        int dy = neighbor.row - this.row;

        if (dx == 1) {
            this.rightWall = false;
            neighbor.leftWall = false;
        } else if (dx == -1) {
            this.leftWall = false;
            neighbor.rightWall = false;
        } else if (dy == 1) {
            this.bottomWall = false;
            neighbor.topWall = false;
        } else if (dy == -1) {
            this.topWall = false;
            neighbor.bottomWall = false;
        }
    }

    /**
     * Check if can move to neighbor (no wall between).
     */
    public boolean canMoveTo(Cell neighbor) {
        int dx = neighbor.col - this.col;
        int dy = neighbor.row - this.row;

        if (dx == 1) return !this.rightWall;
        if (dx == -1) return !this.leftWall;
        if (dy == 1) return !this.bottomWall;
        if (dy == -1) return !this.topWall;

        return false;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Cell) {
            Cell other = (Cell) obj;
            return this.row == other.row && this.col == other.col;
        }
        return false;
    }

    @Override
    public int hashCode() {
        return row * 31 + col;
    }
}
