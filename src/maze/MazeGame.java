package maze;

import javax.swing.*;

/** Jendela utama: pindah antara menu awal dan layar permainan. */
public final class MazeGame {
    private final JFrame frame = new JFrame("Maze Escape | ES234317");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MazeGame().start());
    }

    private void start() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        showMenu(false);
        frame.setVisible(true);
    }

    private void showMenu(boolean openLevels) {
        setScreen(new MenuPanel(this::play, () -> System.exit(0), openLevels));
    }

    private void play(Level level) {
        Maze maze = level.newMaze();
        // [DYNAMIC] kecepatan pergeseran dunia ditentukan oleh level
        GameState state = new GameState(maze, new BfsFinder())
                .enableDynamic(level.shiftEvery, level.exitEvery);
        setScreen(new MazeApp(state, level, () -> showMenu(true)));
    }

    private void setScreen(JComponent screen) {
        frame.setContentPane(screen);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.revalidate();
        frame.repaint();
    }
}
