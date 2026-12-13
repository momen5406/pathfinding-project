// to run code excute ./gui/pathfinderApp
# Parallel Pathfinding on Grid

A Java-based parallel computing project that implements shortest-path search on a 2D grid containing obstacles and weighted cells. The project processes multiple independent pathfinding requests concurrently and compares sequential and parallel execution performance.

## 📌 Project Overview

Developed for the Parallel Processing course — Fall 2026.

The project uses:

- **BFS** for shortest-path search on unweighted grids.
- **Dijkstra** for shortest-path search on weighted grids.
- **A*** for heuristic-based shortest-path search.
- **ExecutorService** for parallel task execution.
- **Callable and Future** for submitting tasks and retrieving results.
- **Java Swing** for interactive grid visualization.
- **Object-Oriented Programming** to organize system components.

## 🛠️ Technologies

- Java
- Java Swing
- Java Concurrency API
- ExecutorService
- Callable & Future
- IntelliJ IDEA

## 📂 Project Structure

```text
PP-Project-PathFinding/
│
├── src/
│   ├── algorithm/
│   │   ├── PathFinder.java
│   │   ├── BFSPathFinder.java
│   │   ├── DijkstraPathFinder.java
│   │   └── AStarPathFinder.java
│   │
│   ├── expirement/
│   │   └── PathfindingExperiment.java
│   │
│   ├── gui/
│   │   └── PathfinderApp.java
│   │
│   ├── model/
│   │   ├── Cell.java
│   │   ├── Grid.java
│   │   ├── Path.java
│   │   └── PathRequest.java
│   │
│   ├── parallel/
│   │   └── ParallelPathfindingEngine.java
│   │
│   └── Main.java
│
├── docs/
│   └── Project_Report.pdf
├── .gitignore
└── README.md
```

## 🧩 Core Components

| Component | Responsibility |
|---|---|
| Model | Represents the grid, cells, paths and requests. |
| Algorithm | Implements BFS, Dijkstra and A*. |
| Parallel Engine | Processes independent requests using a fixed thread pool. |
| Experiment | Measures and compares sequential and parallel performance. |
| GUI | Provides interactive grid and path visualization. |

## ⚙️ How to Run

### Requirements

- Java JDK 21 (recommended).
- IntelliJ IDEA or another Java-compatible IDE.

No external libraries are required.

### Using IntelliJ IDEA

1. Open the project in IntelliJ IDEA.
2. Configure the project JDK.
3. Mark `src` as Sources Root if necessary.
4. Run `gui/PathfinderApp.java` to launch the GUI.
5. Run `expirement/PathfindingExperiment.java` to execute the performance benchmark.

### Using Windows PowerShell

Compile the project from its root directory:

```powershell
New-Item -ItemType Directory -Force out
$files = Get-ChildItem -Path src -Recurse -Filter *.java
javac -d out $files.FullName
```

Run the graphical application:

```bash
java -cp out gui.PathfinderApp
```

Run the performance experiment:

```bash
java -cp out expirement.PathfindingExperiment
```

## 📊 Performance Experiments

The experiment compares sequential and parallel BFS execution using:

- Grid size: 40 × 40.
- Request counts: 10, 50 and 100.
- Thread counts: 2, 4 and 8.
- Execution time measured using `System.nanoTime()`.

### Results

- Maximum speedup: **2.69×**.
- Maximum execution time reduction: **62.76%**.
- Highest parallel efficiency: **83.26%**.
- All nine benchmark configurations completed successfully.

## ⭐ Bonus Features

- Interactive Java Swing GUI.
- Weighted grid cells.
- Dijkstra's algorithm.
- A* with Manhattan distance heuristic.

## 📄 Documentation

The project report includes algorithm descriptions, object-oriented architecture, parallel implementation, experimental results and application screenshots.
