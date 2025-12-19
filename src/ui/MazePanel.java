package ui;

import model.Cell;
import model.CellType;
import algorithm.MazeGenerator;
import algorithm.PathFinder;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Enhanced Maze Panel with animated solving and manual play mode.
 */
public class MazePanel extends JPanel {
    private int rows = 15;
    private int cols = 15;
    private int cellSize = 28;

    private Cell[][] grid;
    private MazeGenerator generator;
    private PathFinder pathFinder;
    private boolean showWeights = false;
    private String lastAlgorithm = "";

    // Manual play mode
    private boolean manualMode = false;
    private int playerRow = 0, playerCol = 0;
    private long manualStartTime = 0;
    private int manualMoves = 0;

    // Animated solving
    private javax.swing.Timer animationTimer;
    private List<Cell> animationQueue = new ArrayList<>();
    private int animationIndex = 0;
    private Set<Cell> animatedVisited = new HashSet<>();
    private List<Cell> animatedPath = new ArrayList<>();
    private boolean animating = false;
    private int animationSpeed = 50; // ms per step

    private JPanel mazePanel;
    private JLabel statusLabel;
    private JSlider sizeSlider;
    private JSlider speedSlider;
    private JToggleButton manualBtn;

    public MazePanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        generator = new MazeGenerator(rows, cols);
        
        initUI();
        generateMaze();
        setupKeyboard();
    }

    private void setupKeyboard() {
        setFocusable(true);
        
        // Key bindings for arrow keys and shortcuts
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();
        
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "up");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "down");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "left");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "right");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "regenerate");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "solve");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_M, 0), "manual");
        
        am.put("up", new AbstractAction() { public void actionPerformed(ActionEvent e) { movePlayer(-1, 0); }});
        am.put("down", new AbstractAction() { public void actionPerformed(ActionEvent e) { movePlayer(1, 0); }});
        am.put("left", new AbstractAction() { public void actionPerformed(ActionEvent e) { movePlayer(0, -1); }});
        am.put("right", new AbstractAction() { public void actionPerformed(ActionEvent e) { movePlayer(0, 1); }});
        am.put("regenerate", new AbstractAction() { public void actionPerformed(ActionEvent e) { generateMaze(); }});
        am.put("solve", new AbstractAction() { public void actionPerformed(ActionEvent e) { solveAnimated("A*"); }});
        am.put("manual", new AbstractAction() { public void actionPerformed(ActionEvent e) { toggleManualMode(); }});
    }

    private void initUI() {
        // Header
        JLabel titleLabel = new JLabel("🌀 Maze Generator & Solver", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(72, 61, 139));
        add(titleLabel, BorderLayout.NORTH);

        // Maze display
        mazePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawMaze(g);
            }
        };
        updateMazeSize();
        mazePanel.setBackground(Color.WHITE);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(mazePanel);
        add(centerPanel, BorderLayout.CENTER);

        // Controls
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBackground(new Color(240, 248, 255));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        controlPanel.setPreferredSize(new Dimension(220, 0));

        // Size slider
        JLabel sizeLabel = new JLabel("Maze Size: " + rows + "x" + cols);
        sizeLabel.setFont(new Font("Arial", Font.BOLD, 11));
        sizeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sizeSlider = new JSlider(8, 25, rows);
        sizeSlider.setMaximumSize(new Dimension(180, 30));
        sizeSlider.addChangeListener(e -> {
            rows = cols = sizeSlider.getValue();
            sizeLabel.setText("Maze Size: " + rows + "x" + cols);
            if (!sizeSlider.getValueIsAdjusting()) {
                generateMaze();
            }
        });

        // Speed slider
        JLabel speedLabel = new JLabel("Animation Speed");
        speedLabel.setFont(new Font("Arial", Font.BOLD, 11));
        speedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        speedSlider = new JSlider(10, 200, 50);
        speedSlider.setMaximumSize(new Dimension(180, 30));
        speedSlider.setInverted(true); // Lower value = faster
        speedSlider.addChangeListener(e -> animationSpeed = speedSlider.getValue());

        // Buttons
        JButton generateBtn = createButton("🔄 Generate [R]");
        generateBtn.addActionListener(e -> generateMaze());

        manualBtn = new JToggleButton("🎮 Manual Mode [M]");
        manualBtn.setFont(new Font("Arial", Font.BOLD, 12));
        manualBtn.setMaximumSize(new Dimension(180, 35));
        manualBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        manualBtn.addActionListener(e -> toggleManualMode());

        JButton bfsBtn = createButton("📊 BFS (Animated)");
        bfsBtn.addActionListener(e -> solveAnimated("BFS"));

        JButton dfsBtn = createButton("🔍 DFS (Animated)");
        dfsBtn.addActionListener(e -> solveAnimated("DFS"));

        JButton addWeightsBtn = createButton("🏔️ Add Weights");
        addWeightsBtn.addActionListener(e -> addWeights());

        JButton dijkstraBtn = createButton("⚖️ Dijkstra");
        dijkstraBtn.addActionListener(e -> solveAnimated("Dijkstra"));

        JButton astarBtn = createButton("⭐ A* [SPACE]");
        astarBtn.addActionListener(e -> solveAnimated("A*"));

        JButton resetBtn = createButton("🔄 Reset");
        resetBtn.addActionListener(e -> reset());

        // Status
        statusLabel = new JLabel("<html>R = Regenerate<br>M = Manual Mode<br>SPACE = Solve A*<br>Arrows = Move</html>");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 10));

        // Legend
        JPanel legendPanel = createLegend();

        // Add all controls
        controlPanel.add(sizeLabel);
        controlPanel.add(sizeSlider);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(speedLabel);
        controlPanel.add(speedSlider);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        controlPanel.add(generateBtn);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(manualBtn);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        controlPanel.add(new JSeparator());
        controlPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        controlPanel.add(bfsBtn);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(dfsBtn);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(addWeightsBtn);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(dijkstraBtn);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(astarBtn);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        controlPanel.add(new JSeparator());
        controlPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        controlPanel.add(resetBtn);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        controlPanel.add(legendPanel);
        controlPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        controlPanel.add(statusLabel);

        add(controlPanel, BorderLayout.EAST);
    }

    private void updateMazeSize() {
        // Calculate cell size to fit in ~500px area
        cellSize = Math.max(12, 450 / Math.max(rows, cols));
        int mazeWidth = cols * cellSize + 10;
        int mazeHeight = rows * cellSize + 10;
        mazePanel.setPreferredSize(new Dimension(mazeWidth, mazeHeight));
        mazePanel.setMinimumSize(new Dimension(mazeWidth, mazeHeight));
        mazePanel.revalidate();
        
        // Repack the parent window to adjust size
        SwingUtilities.invokeLater(() -> {
            Container parent = getTopLevelAncestor();
            if (parent instanceof JFrame) {
                ((JFrame) parent).pack();
            }
        });
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 11));
        btn.setMaximumSize(new Dimension(180, 32));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFocusPainted(false);
        return btn;
    }

    private JPanel createLegend() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createTitledBorder("Legend"));

        addLegendItem(panel, new Color(255, 255, 150), "Visited");
        addLegendItem(panel, new Color(65, 105, 225), "Path");
        addLegendItem(panel, new Color(0, 200, 0), "Start");
        addLegendItem(panel, new Color(255, 69, 0), "Goal");
        addLegendItem(panel, new Color(255, 100, 255), "Player");

        return panel;
    }

    private void addLegendItem(JPanel panel, Color color, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 1));
        item.setBackground(new Color(240, 248, 255));
        
        JPanel colorBox = new JPanel();
        colorBox.setPreferredSize(new Dimension(12, 12));
        colorBox.setBackground(color);
        colorBox.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 9));
        
        item.add(colorBox);
        item.add(label);
        panel.add(item);
    }

    private void toggleManualMode() {
        manualMode = !manualMode;
        manualBtn.setSelected(manualMode);
        if (manualMode) {
            playerRow = 0;
            playerCol = 0;
            manualStartTime = System.currentTimeMillis();
            manualMoves = 0;
            reset();
            updateStatus("<html><b>🎮 Manual Mode</b><br>Use arrow keys!<br>Reach the goal!</html>");
        } else {
            updateStatus("Manual mode off.");
        }
        mazePanel.repaint();
    }

    private void movePlayer(int dr, int dc) {
        if (!manualMode || grid == null) return;

        int newRow = playerRow + dr;
        int newCol = playerCol + dc;

        // Check bounds
        if (newRow < 0 || newRow >= rows || newCol < 0 || newCol >= cols) return;

        // Check walls
        Cell current = grid[playerRow][playerCol];
        Cell next = grid[newRow][newCol];
        if (!current.canMoveTo(next)) return;

        playerRow = newRow;
        playerCol = newCol;
        manualMoves++;
        mazePanel.repaint();

        // Check win
        if (playerRow == rows - 1 && playerCol == cols - 1) {
            long elapsed = (System.currentTimeMillis() - manualStartTime) / 1000;
            updateStatus(String.format("<html><b>🎉 YOU WON!</b><br>Time: %ds<br>Moves: %d</html>", elapsed, manualMoves));
            manualMode = false;
            manualBtn.setSelected(false);
        }
    }

    private void generateMaze() {
        stopAnimation();
        generator = new MazeGenerator(rows, cols);
        grid = generator.generate();
        pathFinder = new PathFinder(grid);
        showWeights = false;
        lastAlgorithm = "";
        animatedVisited.clear();
        animatedPath.clear();
        playerRow = 0;
        playerCol = 0;
        updateMazeSize();
        updateStatus("Maze generated! Size: " + rows + "x" + cols);
        revalidate();
        mazePanel.repaint();
    }

    private void addWeights() {
        if (grid == null) generateMaze();

        Random random = new Random();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                double rand = random.nextDouble();
                if (rand < 0.15) {
                    grid[r][c].setType(CellType.WATER);
                } else if (rand < 0.35) {
                    grid[r][c].setType(CellType.MUD);
                } else {
                    grid[r][c].setType(CellType.GRASS);
                }
            }
        }
        grid[0][0].setType(CellType.GRASS);
        grid[rows-1][cols-1].setType(CellType.GRASS);

        showWeights = true;
        reset();
        updateStatus("Weights added! Try Dijkstra or A*.");
        mazePanel.repaint();
    }

    private void solveAnimated(String algorithm) {
        if (grid == null) generateMaze();
        if (animating) stopAnimation();

        pathFinder.reset();
        animatedVisited.clear();
        animatedPath.clear();
        lastAlgorithm = algorithm;

        // Solve first to get data
        boolean found = switch (algorithm) {
            case "BFS" -> pathFinder.solveBFS();
            case "DFS" -> pathFinder.solveDFS();
            case "Dijkstra" -> pathFinder.solveDijkstra();
            case "A*" -> pathFinder.solveAStar();
            default -> false;
        };

        if (!found) {
            updateStatus("No path found!");
            return;
        }

        // Setup animation queue
        animationQueue = new ArrayList<>(pathFinder.getVisitedCells());
        animationIndex = 0;
        animating = true;

        updateStatus("<html><b>" + algorithm + "</b><br>Animating...</html>");

        animationTimer = new javax.swing.Timer(animationSpeed, e -> {
            if (animationIndex < animationQueue.size()) {
                animatedVisited.add(animationQueue.get(animationIndex));
                animationIndex++;
                mazePanel.repaint();
            } else {
                // Show path
                animatedPath = new ArrayList<>(pathFinder.getSolutionPath());
                stopAnimation();
                updateStatus(String.format(
                    "<html><b>%s</b><br>Visited: %d<br>Path: %d<br>Cost: %d</html>",
                    algorithm, animatedVisited.size(), animatedPath.size(), pathFinder.getPathCost()
                ));
                mazePanel.repaint();
            }
        });
        animationTimer.start();
    }

    private void stopAnimation() {
        animating = false;
        if (animationTimer != null) {
            animationTimer.stop();
        }
    }

    private void reset() {
        stopAnimation();
        if (pathFinder != null) pathFinder.reset();
        animatedVisited.clear();
        animatedPath.clear();
        lastAlgorithm = "";
        mazePanel.repaint();
    }

    private void updateStatus(String text) {
        statusLabel.setText(text);
    }

    private void drawMaze(Graphics g) {
        if (grid == null) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Set<Cell> pathSet = new HashSet<>(animatedPath);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = grid[r][c];
                int x = c * cellSize + 5;
                int y = r * cellSize + 5;

                // Background
                Color bgColor = Color.WHITE;
                if (showWeights) bgColor = cell.getType().getColor();
                
                if (pathSet.contains(cell)) {
                    bgColor = new Color(65, 105, 225);
                } else if (animatedVisited.contains(cell)) {
                    bgColor = new Color(255, 255, 150);
                }

                if (r == 0 && c == 0) bgColor = new Color(0, 200, 0);
                else if (r == rows - 1 && c == cols - 1) bgColor = new Color(255, 69, 0);

                g2d.setColor(bgColor);
                g2d.fillRect(x, y, cellSize, cellSize);

                // Walls
                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(2));
                if (cell.hasTopWall()) g2d.drawLine(x, y, x + cellSize, y);
                if (cell.hasRightWall()) g2d.drawLine(x + cellSize, y, x + cellSize, y + cellSize);
                if (cell.hasBottomWall()) g2d.drawLine(x, y + cellSize, x + cellSize, y + cellSize);
                if (cell.hasLeftWall()) g2d.drawLine(x, y, x, y + cellSize);
            }
        }

        // Draw path numbers
        if (!animatedPath.isEmpty()) {
            int step = 1;
            for (Cell cell : animatedPath) {
                int x = cell.getCol() * cellSize + 5 + cellSize/2 - 4;
                int y = cell.getRow() * cellSize + 5 + cellSize/2 + 4;
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, Math.max(8, cellSize/3)));
                g2d.drawString(String.valueOf(step++), x, y);
            }
        }

        // Draw player in manual mode
        if (manualMode) {
            int px = playerCol * cellSize + 5 + cellSize/2;
            int py = playerRow * cellSize + 5 + cellSize/2;
            int size = cellSize - 8;
            g2d.setColor(new Color(255, 100, 255));
            g2d.fillOval(px - size/2, py - size/2, size, size);
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(px - size/2, py - size/2, size, size);
        }
    }
}
