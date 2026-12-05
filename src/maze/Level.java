package maze;

import java.awt.Color;

/** Definisi level: peta, ukuran petak, dan kecepatan pergeseran dunia. */
enum Level {
    EASY("Easy", "Calm tides and few bombs. Perfect for a first voyage.",
            new Color(74, 222, 128), Icons.TileType.SHIP, 1, 68, 6, 4,
            "S...#...",
            ".#....#.",
            "...#....",
            ".#...#..",
            "...#...#",
            ".#.....E"),

    MEDIUM("Medium", "More bombs and a sea that shifts often.",
            new Color(250, 204, 21), Icons.TileType.BOMB, 2, 58, 4, 3,
            "S..#....#.",
            ".#.#.##.#.",
            ".#...#..#.",
            ".####.#...",
            "......#.##",
            ".####.#...",
            "...#..###.",
            ".#...#...E"),

    HARD("Hard", "Dense minefield, fast-shifting waters.",
            new Color(248, 113, 113), Icons.TileType.EXPLOSION, 3, 50, 3, 2,
            "S.#...#....#",
            ".##.#.#.##.#",
            "....#...#...",
            ".####.###.#.",
            "......#...#.",
            "##.##.#.###.",
            "...#..#.....",
            ".#.#.####.#.",
            ".#...#....#E");

    final String label;
    final String blurb;
    final Color accent;
    final Icons.TileType icon;
    final int stars;        // 1..3, tingkat kesulitan
    final int tile;         // ukuran petak (px) yang diinginkan
    final int shiftEvery;   // dunia bergeser tiap N langkah
    final int exitEvery;    // treasure pindah tiap M pergeseran
    private final String[] map;

    Level(String label, String blurb, Color accent, Icons.TileType icon, int stars,
          int tile, int shiftEvery, int exitEvery, String... map) {
        this.label = label;
        this.blurb = blurb;
        this.accent = accent;
        this.icon = icon;
        this.stars = stars;
        this.tile = tile;
        this.shiftEvery = shiftEvery;
        this.exitEvery = exitEvery;
        this.map = map;
    }

    /** Maze baru tiap kali main (Maze menyimpan state wall yang berubah). */
    Maze newMaze() { return new Maze(map); }

    int rows() { return map.length; }
    int cols() { return map[0].length(); }

    int bombs() {
        int n = 0;
        for (String row : map) {
            for (char ch : row.toCharArray()) {
                if (ch == '#') n++;
            }
        }
        return n;
    }

    String stats() {
        return cols() + " x " + rows() + " sea  \u00b7  " + bombs() + " bombs  \u00b7  shifts every "
                + shiftEvery + " moves";
    }
}
