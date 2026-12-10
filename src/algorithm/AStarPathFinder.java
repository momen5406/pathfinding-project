package algorithm;

import java.util.*;
import model.Cell;
import model.Grid;
import model.Path;
import model.PathRequest;

public class AStarPathFinder implements PathFinder {

    private static class Node {
        Cell cell;
        int cost;
        int estimatedTotalCost;

        Node(Cell cell, int cost, int estimatedTotalCost) {
            this.cell = cell;
            this.cost = cost;
            this.estimatedTotalCost = estimatedTotalCost;
        }
    }

    @Override
    public Path findPath(PathRequest request) {

        Grid grid = request.getGrid();
        Cell start = request.getStart();
        Cell goal = request.getGoal();

        if (!grid.isWalkable(start) || !grid.isWalkable(goal)) {
            return new Path(Collections.emptyList());
        }

        Map<Cell, Integer> distances = new HashMap<>();
        Map<Cell, Cell> parent = new HashMap<>();

        PriorityQueue<Node> pq = new PriorityQueue<>(
                Comparator.comparingInt(node -> node.estimatedTotalCost)
        );

        distances.put(start, 0);
        pq.add(new Node(start, 0, heuristic(start, goal)));

        while (!pq.isEmpty()) {

            Node node = pq.poll();

            Cell current = node.cell;
            int currentCost = node.cost;

            if (currentCost != distances.get(current)) {
                continue;
            }

            if (current.equals(goal)) {
                return buildPath(parent, start, goal);
            }

            for (Cell neighbor : grid.getNeighbors(current)) {

                int newCost = currentCost + grid.getWeight(neighbor);

                if (newCost < distances.getOrDefault(
                        neighbor, Integer.MAX_VALUE)) {

                    distances.put(neighbor, newCost);
                    parent.put(neighbor, current);

                    int estimatedTotalCost =
                            newCost + heuristic(neighbor, goal);

                    pq.add(new Node(
                            neighbor,
                            newCost,
                            estimatedTotalCost
                    ));
                }
            }
        }

        return new Path(Collections.emptyList());
    }

    private int heuristic(Cell current, Cell goal) {

        return Math.abs(current.getRow() - goal.getRow())
                + Math.abs(current.getCol() - goal.getCol());
    }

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
