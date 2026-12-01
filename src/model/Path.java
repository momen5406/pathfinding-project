package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Path {
    private final List<Cell> cells;

    public Path(List<Cell> cells) {
        if (cells == null) {
            throw new IllegalArgumentException("Cells list cannot be null.");
        }

        this.cells = Collections.unmodifiableList(new ArrayList<>(cells));
    }

    public List<Cell> getCells() {
        return cells;
    }

    public boolean isFound() {
        return !cells.isEmpty();
    }

    public int getLength() {
        if (cells.isEmpty()) {
            return 0;
        }

        return cells.size() - 1;
    }

    public Cell getStart() {
        return cells.isEmpty() ? null : cells.getFirst();
    }

    public Cell getGoal() {
        return cells.isEmpty()
                ? null
                : cells.getLast();
    }

    @Override
    public String toString() {

        if (!isFound()) {
            return "No path found.";
        }

        return cells.toString();
    }
}
