# 🌀 Maze Generator & Solver

A Java Swing maze application with animated solving, manual play mode, and multiple pathfinding algorithms.

## ✨ Features

### Core
- **Prim's Algorithm** maze generation
- **Adjustable Size** 8x8 to 25x25 via slider
- **4 Pathfinding Algorithms**: BFS, DFS, Dijkstra, A*
- **Weighted Cells**: Grass (1), Mud (5), Water (10)

### Polish Features
- 🎮 **Manual Mode** - Navigate maze yourself with arrow keys
- 📽️ **Animated Solving** - Watch algorithms step by step
- ⏱️ **Speed Control** - Adjust animation speed
- ⌨️ **Keyboard Shortcuts** - Quick access to all features

## 🎮 Controls

| Key | Action |
|-----|--------|
| **R** | Regenerate maze |
| **M** | Toggle manual mode |
| **SPACE** | Solve with A* |
| **↑↓←→** | Move player (manual mode) |

| Button | Function |
|--------|----------|
| Size Slider | Adjust maze 8x8 to 25x25 |
| Speed Slider | Control animation speed |
| Add Weights | Add Mud/Water obstacles |

## 📋 Requirements
- Java 17+
- Docker (optional)

## 🚀 Run

```bash
cd src
javac -d ../out Main.java model/*.java algorithm/*.java ui/*.java
cd ../out
java Main
```

Or with Docker:
```bash
docker-compose up --build
```

## 📁 Structure
```
maze/src/
├── Main.java           # Entry point
├── model/
│   ├── Cell.java       # Maze cell with walls
│   ├── CellType.java   # Grass/Mud/Water costs
│   └── PathNode.java   # A*/Dijkstra node
├── algorithm/
│   ├── MazeGenerator.java  # Prim's algorithm
│   └── PathFinder.java     # BFS/DFS/Dijkstra/A*
└── ui/
    └── MazePanel.java      # Main visualization
```

## 🏗️ Data Structures

| Structure | Usage |
|-----------|-------|
| **2D Array** | Maze grid |
| **Queue** | BFS frontier |
| **Stack** | DFS recursion |
| **PriorityQueue** | Dijkstra/A* open set |
| **HashSet** | Visited cell tracking |
| **HashMap** | Parent pointers for path |

## 🧮 Algorithm Complexity

| Algorithm | Time | Space |
|-----------|------|-------|
| Prim's | O(V log V) | O(V) |
| BFS | O(V + E) | O(V) |
| DFS | O(V + E) | O(V) |
| Dijkstra | O(V log V) | O(V) |
| A* | O(V log V) | O(V) |

## 👥 Credits
College Final Project - Algorithms & Data Structures
