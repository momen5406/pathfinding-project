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
// import model.Cell;
// import model.Grid;
// import model.Path;
// import model.PathRequest;

// import algorithm.BFSPathFinder;
// import algorithm.DijkstraPathFinder;

// public class Main {
//     public static void main(String[] args) {

//         Grid grid = new Grid(5, 5);
//         Cell start = new Cell(0, 0);
//         Cell goal = new Cell(4, 4);

//         grid.setBlocked(new Cell(1, 1), true);
//         grid.setBlocked(new Cell(3, 1), true);
//         grid.setBlocked(new Cell(3, 3), true);

//         grid.setWeight(new Cell(0, 1), 10);
//         grid.setWeight(new Cell(0, 2), 10);
//         grid.setWeight(new Cell(1, 2), 10);

//         PathRequest request = new PathRequest(grid, start, goal);

//         System.out.println("========== GRID ==========");
//         grid.printGrid();

//         // 5. Run BFS
//         BFSPathFinder bfs = new BFSPathFinder();

//         long bfsStartTime = System.nanoTime();
//         Path bfsPath = bfs.findPath(request);
//         long bfsEndTime = System.nanoTime();

//         // 6. Run Dijkstra
//         DijkstraPathFinder dijkstra = new DijkstraPathFinder();

//         long dijkstraStartTime = System.nanoTime();
//         Path dijkstraPath = dijkstra.findPath(request);
//         long dijkstraEndTime = System.nanoTime();

//         // 7. Print BFS Results
//         System.out.println("\n========== BFS RESULTS ==========");

//         System.out.println("Path: " + bfsPath);
//         System.out.println("Found: " + bfsPath.isFound());
//         System.out.println("Length: " + bfsPath.getLength());
//         System.out.println("Execution Time: " +
//                 (bfsEndTime - bfsStartTime) + " ns");

//         // 8. Print Dijkstra Results
//         System.out.println("\n========== DIJKSTRA RESULTS ==========");

//         System.out.println("Path: " + dijkstraPath);
//         System.out.println("Found: " + dijkstraPath.isFound());
//         System.out.println("Length: " + dijkstraPath.getLength());
//         System.out.println("Execution Time: " +
//                 (dijkstraEndTime - dijkstraStartTime) + " ns");

//         // 9. Compare Results
//         System.out.println("\n========== COMPARISON ==========");

//         System.out.println("BFS Path Length: " + bfsPath.getLength());
//         System.out.println("Dijkstra Path Length: " + dijkstraPath.getLength());

//         System.out.println("BFS Time: " +
//                 (bfsEndTime - bfsStartTime) + " ns");

//         System.out.println("Dijkstra Time: " +
//                 (dijkstraEndTime - dijkstraStartTime) + " ns");
//     }
// }