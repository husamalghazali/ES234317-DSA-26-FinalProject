/**
 * ES234317-Algorithm and Data Structures
 * Semester Ganjil, 2026/2027
 * Group Capstone Project
 * Group #5
 * 1 - 5026251019 - Alberto Marcelo Payong Dahe Belolu (Bartsdentt)
 * 2 - 5026251121 - Husam Al Ghazali Putra Slamwa (husamalghazali)
 * 3 - 5026251066 - Chandika Daffa Aqil Radhitya (chandikadaffa)
 */

package maze;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class GameState {
    private final Maze maze;
    private final PathFinder finder;
    private Cell player;
    private int moves;

    // ===== Field mode dinamis =====
    private WorldShifter shifter;
    private int shiftEvery = 0;          // 0 = mode dinamis mati
    private int exitEveryNShifts = 3;
    private int shiftCount = 0;
    private final List<Cell> lastChanged = new ArrayList<>();
    private boolean exitMoved = false;

    public GameState(Maze maze, PathFinder finder) {
        this.maze = maze;
        this.finder = finder;
        reset();
    }

    public Maze maze() { return maze; }
    public Cell player() { return player; }
    public int moves() { return moves; }
    public boolean won() { return player.equals(maze.exit()); }

    // ===== API mode dinamis =====

    /**
     * Aktifkan mode dinamis.
     * @param shiftEvery       dunia bergeser setiap N langkah sukses (<= 0 untuk mematikan)
     * @param exitEveryNShifts exit pindah setiap M kali pergeseran
     * @return this, agar bisa di-chain
     */
    public GameState enableDynamic(int shiftEvery, int exitEveryNShifts) {
        this.shiftEvery = Math.max(0, shiftEvery);
        this.exitEveryNShifts = Math.max(1, exitEveryNShifts);
        this.shifter = new WorldShifter(finder, new Random());
        return this;
    }

    public boolean dynamic() { return shiftEvery > 0; }

    public int movesUntilShift() {
        return dynamic() ? shiftEvery - (moves % shiftEvery) : 0;
    }

    /** Salinan daftar sel yang berubah pada pergeseran terakhir. */
    public List<Cell> lastChanged() { return List.copyOf(lastChanged); }

    public boolean exitMoved() { return exitMoved; }

    /** Ambil dan hapus status "dunia baru saja berubah". */
    public boolean consumeShift() {
        boolean had = !lastChanged.isEmpty() || exitMoved;
        lastChanged.clear();
        exitMoved = false;
        return had;
    }

    // ===== Logika inti =====

    public void reset() {
        maze.restore();          // kembalikan wall dan exit ke kondisi awal
        player = maze.start();
        moves = 0;
        shiftCount = 0;
        lastChanged.clear();
        exitMoved = false;
    }

    /** Return true only when the move is applied. */
    public boolean move(int dr, int dc) {
        if (won()) {
            return false;
        }
        Cell next = player.offset(dr, dc);
        if (!maze.neighbours(player).contains(next)) {
            return false;
        }
        player = next;
        moves++;
        if (dynamic() && !won() && moves % shiftEvery == 0) {
            shiftWorld();
        }
        return true;
    }

    private void shiftWorld() {
        shiftCount++;
        lastChanged.clear();
        lastChanged.addAll(shifter.shiftWalls(maze, player, 2));
        if (shiftCount % exitEveryNShifts == 0) {
            exitMoved = shifter.relocateExit(maze, player, 3);
        }
    }

    public List<Cell> route() { return finder.path(maze, player, maze.exit()); }
}