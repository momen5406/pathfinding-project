
package parallel;

import algorithm.PathFinder;
import model.Path;
import model.PathRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelPathfindingEngine {

    private final PathFinder pathFinder;

    public ParallelPathfindingEngine(PathFinder pathFinder) {
        this.pathFinder = pathFinder;
    }

    public List<Path> findPaths(
            List<PathRequest> requests,
            int numberOfThreads
    ) throws InterruptedException, ExecutionException {

        if (requests == null) {
            throw new IllegalArgumentException("Requests cannot be null.");
        }

        if (numberOfThreads <= 0) {
            throw new IllegalArgumentException("Number of threads must be positive.");
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfThreads);

        List<Future<Path>> futures = new ArrayList<>();

        try {

            for (PathRequest request : requests) {

                Callable<Path> task = () -> pathFinder.findPath(request);

                Future<Path> future = executor.submit(task);

                futures.add(future);
            }

            List<Path> results = new ArrayList<>();

            for (Future<Path> future : futures) {
                results.add(future.get());
            }

            return results;

        } catch (InterruptedException | ExecutionException e) {

            for (Future<Path> future : futures) {
                future.cancel(true);
            }

            throw e;

        } finally {
            executor.shutdown();
        }
    }
}
