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

public final class Maze {
    private final char[][] grid;      // '#' = wall, selain itu open
    private final char[][] original;  // salinan layout awal, dipakai restore()
    private final int height;
    private final int width;
    private final Cell start;
    private final Cell originalExit;
    private Cell exit;

    public Maze(String... lines) {
        List<String> rows = List.of(lines);
        if (rows.isEmpty() || rows.get(0).isEmpty()) {
            throw new IllegalArgumentException("Supply a non-empty map.");
        }
        height = rows.size();
        width = rows.get(0).length();
        grid = new char[height][width];

        Cell s = null;
        Cell e = null;
        for (int r = 0; r < height; r++) {
            String line = rows.get(r);
            if (line.length() != width || !line.matches("[.#SE]+")) {
                throw new IllegalArgumentException("Check row widths and map symbols.");
            }
            for (int c = 0; c < width; c++) {
                char symbol = line.charAt(c);
                if (symbol == 'S') {
                    if (s != null) throw new IllegalArgumentException("Multiple starts.");
                    s = new Cell(r, c);
                }
                if (symbol == 'E') {
                    if (e != null) throw new IllegalArgumentException("Multiple exits.");
                    e = new Cell(r, c);
                }
                // S dan E disimpan sebagai sel terbuka; posisinya dipegang field start/exit.
                grid[r][c] = (symbol == '#') ? '#' : '.';
            }
        }
        if (s == null || e == null) throw new IllegalArgumentException("Require S and E.");
        start = s;
        originalExit = e;
        exit = e;

        original = new char[height][];
        for (int r = 0; r < height; r++) {
            original[r] = grid[r].clone();
        }
    }

    public int height() { return height; }
    public int width() { return width; }
    public Cell start() { return start; }
    public Cell exit() { return exit; }

    public boolean open(Cell p) {
        return p.row() >= 0 && p.row() < height && p.col() >= 0 && p.col() < width
                && grid[p.row()][p.col()] != '#';
    }

    // ===== Bagian dinamis =====

    /** Ubah satu sel menjadi wall atau open. Start dan exit tidak boleh dijadikan wall. */
    public boolean setWall(Cell p, boolean wall) {
        if (p.row() < 0 || p.row() >= height || p.col() < 0 || p.col() >= width) {
            return false;
        }
        if (wall && (p.equals(start) || p.equals(exit))) {
            return false;
        }
        grid[p.row()][p.col()] = wall ? '#' : '.';
        return true;
    }

    /** Pindahkan exit ke sel open lain (bukan start). */
    public boolean moveExit(Cell p) {
        if (!open(p) || p.equals(start)) {
            return false;
        }
        exit = p;
        return true;
    }

    /** Kembalikan layout dan posisi exit ke kondisi awal (dipakai saat restart/ledakan). */
    public void restore() {
        for (int r = 0; r < height; r++) {
            grid[r] = original[r].clone();
        }
        exit = originalExit;
    }

    /**
     * Legal destinations one move from an open cell.
     * Direction order is fixed: up, right, down, left.
     * Only orthogonal moves are allowed (no diagonals). Walls and cells
     * outside the board are excluded via open(). Returns an empty list
     * if p itself is not an open cell.
     */
    public List<Cell> neighbours(Cell p) {
        List<Cell> result = new ArrayList<>();
        if (!open(p)) return result;
        int[][] directions = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}}; // up, right, down, left
        for (int[] d : directions) {
            Cell next = new Cell(p.row() + d[0], p.col() + d[1]);
            if (open(next)) result.add(next);
        }
        return result;
    }
}