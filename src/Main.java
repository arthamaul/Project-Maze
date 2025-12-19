import ui.MazePanel;
import javax.swing.*;

/**
 * Maze Generator & Solver - Entry Point
 * 
 * Features:
 * - Dynamic maze generation using Prim's algorithm
 * - Pathfinding: BFS, DFS, Dijkstra, A*
 * - Weighted cells: Grass (1), Mud (5), Water (10)
 * - Visual step-by-step solving
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("🌀 Maze Generator & Solver");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new MazePanel());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            frame.setVisible(true);
        });
    }
}
