package model;

import java.util.ArrayList;
import java.util.List;

public class Grid {
    private final int rows;
    private final int cols;
    private final boolean[][] blocked;
    private final int[][] weights;
    
    public Grid(int rows, int cols) {
        
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Grid dimensions must be positive.");
        }

        this.rows = rows;
        this.cols = cols;
        this.blocked = new boolean[rows][cols];
        this.weights = new int[rows][cols];
        for (int row = 0; row < rows; row++) {
           for (int col = 0; col < cols; col++) {
               weights[row][col] = 1;
           }
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public boolean isInside(Cell cell) {
        return cell != null && cell.getRow() >= 0 && cell.getRow() < rows && cell.getCol() >= 0 && cell.getCol() < cols;
    }

    public boolean isWalkable(Cell cell) {
        return isInside(cell) && !blocked[cell.getRow()][cell.getCol()];
    }

    public void setBlocked(Cell cell, boolean isBlocked) {
        if (!isInside(cell)) {
            throw new IllegalArgumentException("Cell is outside the grid.");
        }

        blocked[cell.getRow()][cell.getCol()] = isBlocked;
    }

    public void setWeight(Cell cell, int weight) {
    if (!isInside(cell)) {
        throw new IllegalArgumentException("Cell is outside the grid.");
    }

    if (weight <= 0) {
        throw new IllegalArgumentException("Weight must be positive.");
    }

    weights[cell.getRow()][cell.getCol()] = weight;
}

    public int getWeight(Cell cell) {
        if (!isInside(cell)) {
            throw new IllegalArgumentException("Cell is outside the grid.");
        }

        return weights[cell.getRow()][cell.getCol()];
    }

    public List<Cell> getNeighbors(Cell cell) {
        List<Cell> neighbors = new ArrayList<>();

        if (!isWalkable(cell)) {
            return neighbors;
        }

        int[][] directions = {
            {-1, 0},
            {1, 0},
            {0, -1},
            {0, 1}
        };

        for (int[] direction: directions) {
            int newRow = cell.getRow() + direction[0];
            int newCol = cell.getCol() + direction[1];

            Cell neighbor = new Cell(newRow, newCol);

            if (isWalkable(neighbor)) {
                neighbors.add(neighbor);
            }
        }

        return neighbors;
    }

    public void printGrid() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                System.out.print(blocked[row][col] ? "#" : ".");
            }
            System.out.println();
        }
    }
}
