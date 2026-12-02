import model.Cell;
import model.Grid;
import model.Path;
import model.PathRequest;

public class Main {
    public static void main(String[] args) {

        Grid grid = new Grid(5, 5);

        Cell start = new Cell(0, 0);
        Cell goal = new Cell(4, 4);

        grid.setBlocked(new Cell(1, 1), true);
        grid.setBlocked(new Cell(3, 1), true);
        grid.setBlocked(new Cell(3, 3), true);

        PathRequest request =
                new PathRequest(grid, start, goal);

        grid.printGrid();

        System.out.println("Start: " + request.getStart());
        System.out.println("Goal: " + request.getGoal());
    }
}
