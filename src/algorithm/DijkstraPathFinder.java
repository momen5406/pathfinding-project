package algorithm;
import model.Cell;
import model.Grid;
import model.Path;
import model.PathRequest;
import java.util.*;

public class DijkstraPathFinder implements PathFinder {

    // Represents a cell with its current cost
    private static class Node {
        Cell cell;
        int cost;

        Node(Cell cell, int cost) {
            this.cell = cell;
            this.cost = cost;
        }
    }

    @Override
    public Path findPath(PathRequest request) {

        Grid grid = request.getGrid();
        Cell start = request.getStart();
        Cell goal = request.getGoal();

        // Check if start and goal are walkable
        if (!grid.isWalkable(start) || !grid.isWalkable(goal)) {
            return new Path(Collections.emptyList());
        }

        // Store the minimum cost to reach each cell
        Map<Cell, Integer> distances = new HashMap<>();

        // Store the previous cell to rebuild the path
        Map<Cell, Cell> parent = new HashMap<>();

        // Priority Queue processes the cell with the lowest cost first
        PriorityQueue<Node> pq = new PriorityQueue<>(
                Comparator.comparingInt(node -> node.cost)
        );

        distances.put(start, 0);
        pq.add(new Node(start, 0));

        while (!pq.isEmpty()) {

            Node node = pq.poll();

            Cell current = node.cell;
            int currentCost = node.cost;

            // Skip outdated entries
            if (currentCost != distances.get(current)) {
                continue;
            }

            // Destination reached
            if (current.equals(goal)) {
                return buildPath(parent, start, goal);
            }

            // Check all valid neighboring cells
            for (Cell neighbor : grid.getNeighbors(current)) {

                int newCost = currentCost + grid.getWeight(neighbor);

                // Update if a cheaper path is found
                if (newCost < distances.getOrDefault(
                        neighbor, Integer.MAX_VALUE)) {

                    distances.put(neighbor, newCost);
                    parent.put(neighbor, current);

                    pq.add(new Node(neighbor, newCost));
                }
            }
        }

        // No path found
        return new Path(Collections.emptyList());
    }

    // Reconstruct the path from goal to start
    private Path buildPath(
            Map<Cell, Cell> parent,
            Cell start,
            Cell goal) {

        List<Cell> path = new ArrayList<>();

        Cell current = goal;

        while (current != null) {
            path.add(current);

            if (current.equals(start)) {
                break;
            }

            current = parent.get(current);
        }

        Collections.reverse(path);

        return new Path(path);
    }
}