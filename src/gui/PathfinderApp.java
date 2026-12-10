package gui;

import algorithm.*;
import expirement.PathfindingExperiment;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.*;
import parallel.ParallelPathfindingEngine;

public class PathfinderApp extends JFrame {
    private static final Color BG = new Color(18, 22, 30), BAR = new Color(24, 29, 39);
    private static final Color TILE = new Color(30, 36, 48), HOVER = new Color(45, 54, 72);
    private static final Color WALL = new Color(71, 85, 105), PATH = new Color(56, 189, 248);
    private static final Color START = new Color(16, 185, 129), GOAL = new Color(244, 63, 94);
    private static final Color WEIGHT = new Color(245, 158, 11), ACCENT = new Color(99, 102, 241);

    private final int rows = 14, cols = 14, gap = 4;
    private Grid grid = new Grid(rows, cols);
    private Cell start = new Cell(0, 0), goal = new Cell(rows - 1, cols - 1), hover, lastDrag;
    private Set<Cell> pathCells = new HashSet<>();
    private String tool = "Wall", algo = "BFS", threads = "4", reqs = "50";
    private boolean dragWall = true;
    private Font tileFont = new Font("SansSerif", Font.BOLD, 14);
    private int cachedCell = -1;
    private final JLabel status = new JLabel("left click/drag to edit, right click to erase", SwingConstants.CENTER);
    private final JPanel board;

    public PathfinderApp() {
        super("Project 6 - Pathfinder");
        board = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGrid((Graphics2D) g);
            }
        };
        board.setPreferredSize(new Dimension(760, 580));
        board.setBackground(BG);

        JPanel toolPills = pills(new String[]{"Wall", "Start", "Goal", "W=5", "Erase"}, 0, s -> tool = s);
        JPanel algoPills = pills(new String[]{"BFS", "Dijkstra", "A*"}, 0, s -> algo = s);
        JButton runBtn = btn("Find Path", START, e -> runSingle());
        JButton clearBtn = btn("Clear", WALL, e -> { pathCells.clear(); board.repaint(); });
        JButton resetBtn = btn("Reset", WALL, e -> resetGrid());

        // placeholders for unfinished parallel and experiment classes
        JPanel threadPills = pills(new String[]{"2", "4", "8"}, 1, s -> threads = s);
        JPanel reqPills = pills(new String[]{"10", "50", "100"}, 1, s -> reqs = s);
        JButton parBtn = btn("Run Parallel", WALL, e -> runParallel());
        JButton expBtn = btn("Run Experiment", WALL, e -> runExperiment());

        MouseAdapter mouse = new MouseAdapter() {
            public void mousePressed(MouseEvent e) { applyTool(e, true); }
            public void mouseDragged(MouseEvent e) { applyTool(e, false); }
            public void mouseReleased(MouseEvent e) { lastDrag = null; }
            public void mouseMoved(MouseEvent e) {
                Cell next = toCell(e);
                if (!Objects.equals(next, hover)) { hover = next; board.repaint(); }
            }
            public void mouseExited(MouseEvent e) { if (hover != null) { hover = null; board.repaint(); } }
        };
        board.addMouseListener(mouse);
        board.addMouseMotionListener(mouse);

        status.setForeground(new Color(203, 213, 225));
        status.setFont(new Font("SansSerif", Font.PLAIN, 13));
        status.setBorder(new EmptyBorder(4, 12, 10, 12));

        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(BAR);
        south.add(bar(lbl("Threads:"), threadPills, lbl("Requests:"), reqPills, parBtn, expBtn), BorderLayout.NORTH);
        south.add(status, BorderLayout.SOUTH);

        add(bar(toolPills, algoPills, runBtn, clearBtn, resetBtn), BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private int cellSize() {
        int w = board.getWidth() - 24, h = board.getHeight() - 24;
        return Math.max(8, Math.min((w + gap) / cols - gap, (h + gap) / rows - gap));
    }

    private Cell toCell(MouseEvent e) {
        int cell = cellSize(), step = cell + gap;
        int ox = (board.getWidth() - (cols * step - gap)) / 2;
        int oy = (board.getHeight() - (rows * step - gap)) / 2;
        int mx = e.getX() - ox, my = e.getY() - oy;
        if (mx < 0 || my < 0) return null;
        Cell c = new Cell(my / step, mx / step);
        return grid.isInside(c) ? c : null;
    }

    private void applyTool(MouseEvent e, boolean pressed) {
        Cell cell = toCell(e);
        if (cell == null) return;
        if (pressed) dragWall = grid.isWalkable(cell);
        else if (cell.equals(lastDrag)) return;
        boolean right = SwingUtilities.isRightMouseButton(e);
        pathCells.clear();
        if (lastDrag == null || pressed || "Start".equals(tool) || "Goal".equals(tool)) {
            paintCell(cell, right, dragWall);
        } else {
            int r0 = lastDrag.getRow(), c0 = lastDrag.getCol();
            int steps = Math.max(Math.abs(cell.getRow() - r0), Math.abs(cell.getCol() - c0));
            for (int i = 1; i <= steps; i++) {
                int r = Math.round(r0 + (cell.getRow() - r0) * (float) i / steps);
                int c = Math.round(c0 + (cell.getCol() - c0) * (float) i / steps);
                paintCell(new Cell(r, c), right, dragWall);
            }
        }
        lastDrag = cell;
        board.repaint();
    }

    private void paintCell(Cell cell, boolean right, boolean blockVal) {
        if (right || "Erase".equals(tool)) {
            grid.setBlocked(cell, false);
            grid.setWeight(cell, 1);
        } else if ("Wall".equals(tool) && !cell.equals(start) && !cell.equals(goal)) {
            grid.setBlocked(cell, blockVal);
        } else if ("Start".equals(tool) && grid.isWalkable(cell) && !cell.equals(goal)) {
            start = cell;
        } else if ("Goal".equals(tool) && grid.isWalkable(cell) && !cell.equals(start)) {
            goal = cell;
        } else if ("W=5".equals(tool) && !cell.equals(start) && !cell.equals(goal)) {
            grid.setBlocked(cell, false);
            grid.setWeight(cell, 5);
        }
    }

    private void runSingle() {
        PathFinder finder;

        if ("BFS".equals(algo)) {
            finder = new BFSPathFinder();
        } else if ("Dijkstra".equals(algo)) {
            finder = new DijkstraPathFinder();
        } else {
            finder = new AStarPathFinder();
        }

        long t0 = System.nanoTime();
        Path path = finder.findPath(new PathRequest(grid, start, goal));
        double ms = (System.nanoTime() - t0) / 1_000_000.0;
        pathCells = new HashSet<>(path.getCells());
        board.repaint();
        status.setText(path.isFound()
                ? String.format("%s found path | length: %d | time: %.3f ms", algo, path.getLength(), ms)
                : algo + ": no path found");
    }

    private void resetGrid() {
        grid = new Grid(rows, cols);
        start = new Cell(0, 0);
        goal = new Cell(rows - 1, cols - 1);
        pathCells.clear();
        status.setText("grid reset");
        board.repaint();
    }

    // draw responsive rounded tiles
    private void drawGrid(Graphics2D g) {
        int cell = cellSize(), step = cell + gap, arc = Math.max(4, cell / 5);
        int ox = (board.getWidth() - (cols * step - gap)) / 2;
        int oy = (board.getHeight() - (rows * step - gap)) / 2;
        if (cell != cachedCell) {
            cachedCell = cell;
            tileFont = tileFont.deriveFont(Math.max(10f, cell * 0.38f));
        }
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(tileFont);
        FontMetrics fm = g.getFontMetrics();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cellPos = new Cell(r, c);
                int x = ox + c * step, y = oy + r * step, w = grid.getWeight(cellPos);
                String text = "";
                Color fill = TILE;
                if (cellPos.equals(start)) { fill = START; text = "S"; }
                else if (cellPos.equals(goal)) { fill = GOAL; text = "G"; }
                else if (!grid.isWalkable(cellPos)) fill = WALL;
                else if (pathCells.contains(cellPos)) { fill = PATH; if (w > 1) text = "" + w; }
                else if (w > 1) { fill = WEIGHT; text = "" + w; }
                else if (cellPos.equals(hover)) fill = HOVER;

                g.setColor(fill);
                g.fillRoundRect(x, y, cell, cell, arc, arc);
                if (!text.isEmpty()) {
                    g.setColor(Color.WHITE);
                    g.drawString(text, x + (cell - fm.stringWidth(text)) / 2, y + (cell + fm.getAscent() - fm.getDescent()) / 2);
                }
            }
        }
    }

    private JPanel pills(String[] items, int def, Consumer<String> onPick) {
        JPanel box = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        box.setBackground(TILE);
        box.setBorder(new EmptyBorder(3, 3, 3, 3));
        JButton[] btns = new JButton[items.length];
        for (int i = 0; i < items.length; i++) {
            String item = items[i];
            int idx = i;
            btns[i] = btn(item, i == def ? ACCENT : TILE, e -> {
                for (int j = 0; j < btns.length; j++) btns[j].setBackground(j == idx ? ACCENT : TILE);
                onPick.accept(item);
            });
            btns[i].setBorder(new EmptyBorder(5, 10, 5, 10));
            box.add(btns[i]);
        }
        return box;
    }

    private JButton btn(String text, Color bg, ActionListener act) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBorder(new EmptyBorder(7, 13, 7, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(act);
        return b;
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(148, 163, 184));
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        return l;
    }

    private JPanel bar(JComponent... items) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        p.setBackground(BAR);
        for (JComponent c : items) p.add(c);
        return p;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PathfinderApp::new);
    }

    private void runParallel() {
    PathFinder finder;

    if ("BFS".equals(algo)) {
        finder = new BFSPathFinder();
    } else if ("Dijkstra".equals(algo)) {
        finder = new DijkstraPathFinder();
    } else {
        finder = new AStarPathFinder();
    }
    
    int numberOfThreads = Integer.parseInt(threads);
    int numberOfRequests = Integer.parseInt(reqs);

    List<PathRequest> requests = new ArrayList<>();
    Random random = new Random();

    for (int i = 0; i < numberOfRequests; i++) {
        Cell requestStart = new Cell(
                random.nextInt(rows),
                random.nextInt(cols)
        );

        Cell requestGoal = new Cell(
                random.nextInt(rows),
                random.nextInt(cols)
        );

        requests.add(new PathRequest(grid, requestStart, requestGoal));
    }

    long startTime = System.nanoTime();

    try {
        ParallelPathfindingEngine engine =
                new ParallelPathfindingEngine(finder);

        List<Path> results =
                engine.findPaths(requests, numberOfThreads);

        double timeMs =
                (System.nanoTime() - startTime) / 1_000_000.0;

        long foundPaths = results.stream()
                .filter(Path::isFound)
                .count();

        status.setText(String.format(
                "Parallel %s | %d/%d paths found | Threads: %d | Time: %.3f ms",
                algo, foundPaths, numberOfRequests,
                numberOfThreads, timeMs
        ));

        if (!results.isEmpty()) {
            pathCells = new HashSet<>(results.get(0).getCells());
            board.repaint();
        }

    } catch (InterruptedException | ExecutionException e) {
        Thread.currentThread().interrupt();
        status.setText("Parallel execution interrupted or failed");
        e.printStackTrace();
    }
}

private void runExperiment() {
    status.setText("Performance experiment is running...");

    new SwingWorker<Void, Void>() {

        @Override
        protected Void doInBackground() throws Exception {
            PathfindingExperiment.main(new String[0]);
            return null;
        }

        @Override
        protected void done() {
            status.setText(
                    "Experiment completed. Check the Terminal for results."
            );
        }

    }.execute();
}
}
