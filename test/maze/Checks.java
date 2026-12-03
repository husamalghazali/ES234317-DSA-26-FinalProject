package maze;

import java.util.List;

public final class Checks {
    static void require(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        Maze m = new Maze("S#E", "...");
        GameState g = new GameState(m, new BfsFinder());
        require(!m.open(new Cell(0, 1)), "wall");
        require(!m.open(new Cell(-1, 0)), "boundary");
        require(m.open(m.exit()), "exit is walkable");
        require(g.moves() == 0 && g.player().equals(m.start()), "initial state");
        System.out.println("Supplied model checks passed.");
        if (args.length == 0) return;
        require(m.neighbours(m.start()).equals(List.of(new Cell(1, 0))), "A: neighbours");
        require(!g.move(0, 1) && g.moves() == 0, "B: wall leaves state unchanged");
        require(g.move(1, 0) && g.moves() == 1, "B: legal move");
        g.reset();
        List<Cell> route = g.route();
        require(route.size() == 5 && route.get(0).equals(m.start())
                && route.get(4).equals(m.exit()), "C: four-step detour");
        System.out.println("First three milestones passed.");

        // ===== Remaining guide cases =====
        checkNeighbours();
        checkMovementRules();
        checkWinAndRestart();
        checkBfsCases();
        checkHintLifecycle();
        checkDynamicMode();
        System.out.println("Remaining guide cases and dynamic mode checks passed.");
    }

    /** Validasi rute: ujung benar, tiap langkah edge legal, jumlah move sesuai. */
    private static void requireRoute(Maze m, List<Cell> route, Cell from, Cell to,
                                     int expectedMoves, String label) {
        require(!route.isEmpty(), label + ": route not empty");
        require(route.get(0).equals(from), label + ": starts at from");
        require(route.get(route.size() - 1).equals(to), label + ": ends at to");
        for (int i = 0; i + 1 < route.size(); i++) {
            require(m.neighbours(route.get(i)).contains(route.get(i + 1)),
                    label + ": step " + i + " is a legal edge");
        }
        require(route.size() - 1 == expectedMoves, label + ": expected " + expectedMoves
                + " moves but got " + (route.size() - 1));
    }

    private static void checkNeighbours() {
        Maze m = new Maze("S#E", "...");
        require(m.neighbours(new Cell(0, 1)).isEmpty(), "A: wall has no neighbours");
        require(m.neighbours(new Cell(9, 9)).isEmpty(), "A: out of bounds has no neighbours");
        require(m.neighbours(new Cell(1, 1)).size() == 2, "A: corridor has two neighbours");
        for (int r = 0; r < m.height(); r++) {
            for (int c = 0; c < m.width(); c++) {
                Cell a = new Cell(r, c);
                for (Cell b : m.neighbours(a)) {
                    require(m.neighbours(b).contains(a), "A: edge works both ways " + a + "-" + b);
                }
            }
        }
    }

    private static void checkMovementRules() {
        GameState g = new GameState(new Maze("S#E", "..."), new BfsFinder());
        require(!g.move(-1, 0), "B: boundary blocks move");
        require(!g.move(1, 1), "B: diagonal blocked");
        require(g.moves() == 0, "B: rejected moves cost nothing");
        require(g.move(1, 0) && g.player().equals(new Cell(1, 0)), "B: legal move updates position");
        require(g.moves() == 1, "B: legal move counts once");
    }

    private static void checkWinAndRestart() {
        GameState g = new GameState(new Maze("SE"), new BfsFinder());
        require(!g.move(0, -1), "SE: left from start has no effect");
        require(!g.move(-1, 1), "SE: diagonal has no effect");
        require(g.move(0, 1) && g.won() && g.moves() == 1, "SE: right wins in one move");
        require(!g.move(0, -1) && g.moves() == 1, "SE: moves ignored after victory");
        g.reset();
        require(g.player().equals(g.maze().start()) && g.moves() == 0, "SE: restart restores start");
    }

    private static void checkBfsCases() {
        BfsFinder finder = new BfsFinder();

        Maze detour = new Maze("S#E", "...");
        requireRoute(detour, finder.path(detour, detour.start(), detour.exit()),
                detour.start(), detour.exit(), 4, "detour");

        Maze cycle = new Maze("S.", ".E");
        requireRoute(cycle, finder.path(cycle, cycle.start(), cycle.exit()),
                cycle.start(), cycle.exit(), 2, "cycle");

        Maze blocked = new Maze("S#E");
        require(finder.path(blocked, blocked.start(), blocked.exit()).isEmpty(),
                "C: unreachable exit gives empty route");

        Maze open = new Maze("S.E");
        List<Cell> same = finder.path(open, open.start(), open.start());
        require(same.size() == 1 && same.get(0).equals(open.start()),
                "C: equal endpoints give singleton route");
    }

    private static void checkHintLifecycle() {
        GameState g = new GameState(new Maze("S#E", "..."), new BfsFinder());
        require(g.route().get(1).equals(new Cell(1, 0)), "hint from (0,0) points down");
        g.route();
        g.route();
        require(g.moves() == 0 && g.player().equals(new Cell(0, 0)), "repeated hints preserve state");
        g.move(1, 0);
        g.move(0, 1);
        require(g.player().equals(new Cell(1, 1)), "player at (1,1)");
        require(g.route().get(1).equals(new Cell(1, 2)), "hint from (1,1) points right");
    }

    private static void checkDynamicMode() {
        Maze m = new Maze("S..#...", ".#.#.#.", "...#.#.", ".#...#E", ".......");
        GameState g = new GameState(m, new BfsFinder()).enableDynamic(1, 2);
        int[][] dirs = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

        for (int i = 0; i < 200 && !g.won(); i++) {
            for (int[] d : dirs) {
                if (g.move(d[0], d[1])) break;
            }
            require(g.won() || !g.route().isEmpty(), "dynamic: exit reachable at step " + i);
        }

        g.reset();
        require(g.maze().exit().equals(new Cell(3, 6)), "dynamic: reset restores exit");
        require(g.moves() == 0 && g.player().equals(g.maze().start()), "dynamic: reset restores start");
        require(!g.maze().open(new Cell(0, 3)) && !g.maze().open(new Cell(1, 1)),
                "dynamic: reset restores walls");
    }
}