package algorithm;

import model.Cell;
import model.Grid;
import model.Path;
import model.PathRequest;
import java.util.*;

public class BFSPathFinder implements PathFinder {

    @Override
    public Path findPath(PathRequest request) {

        Grid grid = request.getGrid();
        Cell start = request.getStart();
        Cell goal = request.getGoal();
        if (!grid.isWalkable(start) || !grid.isWalkable(goal)) {
            return new Path(Collections.emptyList());
        }
        Queue<Cell> queue = new LinkedList<>();
        Set<Cell> visited = new HashSet<>();
        Map<Cell, Cell> parent = new HashMap<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {

            Cell current = queue.poll();
            if (current.equals(goal)) {
                return buildPath(parent, start, goal);
            }

            for (Cell neighbor : grid.getNeighbors(current)) {

                if (!visited.contains(neighbor)) {

                    visited.add(neighbor);

                    parent.put(neighbor, current);

                    queue.add(neighbor);
                }
            }
        }
        return new Path(Collections.emptyList());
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