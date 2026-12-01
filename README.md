# Parallel Pathfinding on Grid

A Java-based parallel computing project that implements shortest-path search on a 2D grid containing obstacles. The project explores how multiple independent pathfinding requests can be processed concurrently using Java concurrency tools and compares sequential and parallel execution performance.

## 📌 Project Overview

The objective is to implement a shortest-path search algorithm on a 2D grid and extend it to support multiple pathfinding requests.

The project uses:

- **BFS (Breadth-First Search)** for shortest-path finding on unweighted grids.
- **Java ExecutorService** for parallel task execution.
- **Callable and Future** for submitting tasks and retrieving results.
- **Object-Oriented Programming** to organize the grid, cells, paths, and pathfinding operations.

## 🛠️ Technologies

- Java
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
│   │   └── BFSPathFinder.java
│   │
│   ├── experiment/
│   │   └── PathfindingExperiment.java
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
├── .gitignore
└── README.md
```

## 🧩 Core Components

### 1. Grid & Data Model

Responsible for representing the environment and its data.

| Class | Responsibility |
|---|---|
| `Cell` | Represents a grid position using row and column coordinates. |
| `Grid` | Represents the 2D grid and manages walkable and blocked cells. |
| `Path` | Represents a sequence of cells from the starting point to the destination. |
| `PathRequest` | Encapsulates a grid, start cell, and goal cell. |

### 2. Pathfinding Algorithm

| Class | Responsibility |
|---|---|
| `PathFinder` | Defines the pathfinding interface. |
| `BFSPathFinder` | Implements sequential shortest-path search using BFS. |

BFS explores neighboring cells level by level and guarantees a shortest path in an unweighted grid.

### 3. Parallel Processing

`ParallelPathfindingEngine` handles multiple independent pathfinding requests using Java's `ExecutorService`.

Each request is submitted as a separate task using `Callable<Path>`, and results are collected using `Future<Path>`.

### 4. Performance Experiments

`PathfindingExperiment` is responsible for:

- Generating multiple pathfinding requests.
- Executing requests sequentially.
- Executing requests in parallel.
- Measuring execution time.
- Comparing performance under different workloads and thread counts.

## ⚙️ Execution & Performance Comparison

The project will compare sequential and parallel processing using different numbers of requests and threads.

### Planned Experiments

**Request counts:**
- 10 requests
- 50 requests
- 100 requests

**Thread counts:**
- 2 threads
- 4 threads
- 8 threads

Execution time will be measured using Java's `System.nanoTime()`.

Results will be organized in tables to evaluate the performance differences between sequential and parallel execution.