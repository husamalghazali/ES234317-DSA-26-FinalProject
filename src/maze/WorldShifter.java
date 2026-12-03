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

/**
 * Mengubah wall (bom) dan posisi exit secara acak.
 * Setiap perubahan diverifikasi dengan PathFinder (BFS) agar exit
 * selalu tetap reachable dari posisi pemain.
 */
public final class WorldShifter {
    private final PathFinder finder;
    private final Random rnd;

    public WorldShifter(PathFinder finder, Random rnd) {
        this.finder = finder;
        this.rnd = rnd;
    }

    /** Toggle hingga `count` sel wall/open. Return sel yang benar-benar berubah. */
    public List<Cell> shiftWalls(Maze maze, Cell player, int count) {
        List<Cell> changed = new ArrayList<>();
        int attempts = count * 10; // batas percobaan agar tidak loop selamanya
        while (changed.size() < count && attempts-- > 0) {
            Cell p = new Cell(rnd.nextInt(maze.height()), rnd.nextInt(maze.width()));
            if (p.equals(player) || p.equals(maze.start()) || p.equals(maze.exit())) {
                continue;
            }

            boolean wasOpen = maze.open(p);
            if (!maze.setWall(p, wasOpen)) {
                continue; // toggle: open -> wall, wall -> open
            }

            // Jika baru saja menutup jalan, batalkan bila exit jadi tidak terjangkau.
            if (wasOpen && finder.path(maze, player, maze.exit()).isEmpty()) {
                maze.setWall(p, false);
                continue;
            }
            changed.add(p);
        }
        return changed;
    }

    /** Pindahkan exit ke sel yang reachable dan berjarak minimal minDist langkah dari pemain. */
    public boolean relocateExit(Maze maze, Cell player, int minDist) {
        List<Cell> candidates = new ArrayList<>();
        for (int r = 0; r < maze.height(); r++) {
            for (int c = 0; c < maze.width(); c++) {
                Cell p = new Cell(r, c);
                if (!maze.open(p) || p.equals(player) || p.equals(maze.exit())
                        || p.equals(maze.start())) {
                    continue;
                }
                List<Cell> route = finder.path(maze, player, p);
                if (!route.isEmpty() && route.size() - 1 >= minDist) {
                    candidates.add(p);
                }
            }
        }
        if (candidates.isEmpty()) {
            return false;
        }
        return maze.moveExit(candidates.get(rnd.nextInt(candidates.size())));
    }
}