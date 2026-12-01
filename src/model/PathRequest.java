package model;

public class PathRequest {
    private final Grid grid;
    private final Cell start;
    private final Cell goal;

    public PathRequest(Grid grid, Cell start, Cell goal) {

        if (grid == null) {
            throw new IllegalArgumentException("Grid cannot be null.");
        }

        if (start == null || goal == null) {
            throw new IllegalArgumentException("Start and goal cannot be null.");
        }

        if (!grid.isInside(start) || !grid.isInside(goal)) {
            throw new IllegalArgumentException("Start and goal must be inside the grid.");
        }

        this.grid = grid;
        this.start = start;
        this.goal = goal;
    }

    public Grid getGrid() {
        return grid;
    }

    public Cell getStart() {
        return start;
    }

    public Cell getGoal() {
        return goal;
    }
}
