package expirement;

import algorithm.BFSPathFinder;
import algorithm.PathFinder;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import model.Cell;
import model.Grid;
import model.Path;
import model.PathRequest;
import parallel.ParallelPathfindingEngine;

public class PathfindingExperiment {

    private static final int[] REQUEST_COUNTS = {10, 50, 100};
    private static final int[] THREAD_COUNTS = {2, 4, 8};
    private static final int REPETITIONS = 20;

    public static void main(String[] args)
            throws InterruptedException, ExecutionException {

        Grid grid = createGrid();

        PathFinder pathFinder = new BFSPathFinder();

        ParallelPathfindingEngine engine =
                new ParallelPathfindingEngine(pathFinder);

        System.out.println("==============================================");
        System.out.println(" PATHFINDING PERFORMANCE EXPERIMENT ");
        System.out.println("==============================================");

        // Warm-up
        List<PathRequest> warmupRequests =
                createRequests(grid, 10);

        for (int i = 0; i < 5; i++) {
            runSequential(pathFinder, warmupRequests);
            engine.findPaths(warmupRequests, 2);
        }

        System.out.printf(
                "%-10s %-10s %-15s %-15s %-12s %-12s%n",
                "Requests",
                "Threads",
                "Seq (ms)",
                "Parallel (ms)",
                "Speedup",
                "Efficiency"
        );

        System.out.println(
                "--------------------------------------------------------------------------"
        );
         
        boolean allResultsCorrect = true;
        for (int requestCount : REQUEST_COUNTS) {

            List<PathRequest> requests =
                    createRequests(grid, requestCount);

            // Sequential execution
            List<Path> sequentialResults =
                    runSequential(pathFinder, requests);

            long sequentialTime =
                    measureSequential(pathFinder, requests);

            double sequentialMs =
                    sequentialTime / 1_000_000.0;

            // Parallel execution
            for (int threadCount : THREAD_COUNTS) {

                long parallelTime =
                        measureParallel(engine, requests, threadCount);

                List<Path> parallelResults =
                        engine.findPaths(requests, threadCount);

                double parallelMs =
                        parallelTime / 1_000_000.0;

                double speedup = parallelTime > 0
                        ? (double) sequentialTime / parallelTime
                        : 0;

                double efficiency =
                        (speedup / threadCount) * 100;

                boolean correct =
                        compareResults(
                                sequentialResults,
                                parallelResults
                        );

                System.out.printf(
                        "%-10d %-10d %-15.3f %-15.3f %-12.2f %-11.2f%%%n",
                        requestCount,
                        threadCount,
                        sequentialMs,
                        parallelMs,
                        speedup,
                        efficiency
                );

                if (!correct) {
                    allResultsCorrect = false;

                    System.out.println(
                            "ERROR: Sequential and Parallel results differ!"
                    );
                    
                }
            }

            System.out.println();
        }

        if (allResultsCorrect) {
            System.out.println("Experiment completed successfully.");
        } else {
            System.out.println("Experiment completed with errors.");
        }
    }

    // Create a grid with obstacles
    private static Grid createGrid() {

        Grid grid = new Grid(40, 40);

        // Vertical walls with gaps
        for (int col : new int[]{10, 20, 30}) {

            for (int row = 0; row < 40; row++) {

                if (row != 20) {
                    grid.setBlocked(
                            new Cell(row, col),
                            true
                    );
                }
            }
        }

        return grid;
    }

    // Generate random path requests
    private static List<PathRequest> createRequests(
            Grid grid,
            int count
    ) {

        List<Cell> walkableCells = new ArrayList<>();

        for (int row = 0; row < grid.getRows(); row++) {
            for (int col = 0; col < grid.getCols(); col++) {

                Cell cell = new Cell(row, col);

                if (grid.isWalkable(cell)) {
                    walkableCells.add(cell);
                }
            }
        }

        Random random = new Random(42);

        List<PathRequest> requests = new ArrayList<>();

        for (int i = 0; i < count; i++) {

            Cell start = walkableCells.get(
                    random.nextInt(walkableCells.size())
            );

            Cell goal = walkableCells.get(
                    random.nextInt(walkableCells.size())
            );

            requests.add(
                    new PathRequest(grid, start, goal)
            );
        }

        return requests;
    }

    // Run requests sequentially
    private static List<Path> runSequential(
            PathFinder pathFinder,
            List<PathRequest> requests
    ) {

        List<Path> results = new ArrayList<>();

        for (PathRequest request : requests) {
            results.add(pathFinder.findPath(request));
        }

        return results;
    }

    // Measure sequential execution time
    private static long measureSequential(
            PathFinder pathFinder,
            List<PathRequest> requests
    ) {

        long totalTime = 0;

        for (int i = 0; i < REPETITIONS; i++) {

            long start = System.nanoTime();

            runSequential(pathFinder, requests);

            long end = System.nanoTime();

            totalTime += (end - start);
        }

        return totalTime / REPETITIONS;
    }

    // Measure parallel execution time
    private static long measureParallel(
            ParallelPathfindingEngine engine,
            List<PathRequest> requests,
            int threadCount
    ) throws InterruptedException, ExecutionException {

        long totalTime = 0;

        for (int i = 0; i < REPETITIONS; i++) {

            long start = System.nanoTime();

            engine.findPaths(requests, threadCount);

            long end = System.nanoTime();

            totalTime += (end - start);
        }

        return totalTime / REPETITIONS;
    }

    // Compare sequential and parallel results
    private static boolean compareResults(
            List<Path> sequential,
            List<Path> parallel
    ) {

        if (sequential.size() != parallel.size()) {
            return false;
        }

        for (int i = 0; i < sequential.size(); i++) {

            if (!sequential.get(i).getCells().equals(
                    parallel.get(i).getCells()
            )) {
                return false;
            }
        }

        return true;
    }
}
