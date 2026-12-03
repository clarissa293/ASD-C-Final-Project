package maze;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class MazeApp extends JPanel {

    static final Maze DEMO = new Maze(
        "S..#...",
        ".#.#.#.",
        "...#.#.",
        ".#...#E",
        "......."
    );

    private final GameState game;
    private final JLabel[][] tiles;
    private final JLabel movesLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();
    private Cell hint;

    private final Color BACKGROUND = new Color(17, 24, 39);
    private final Color PANEL = new Color(31, 41, 55);
    private final Color WALL = new Color(71, 85, 105);
    private final Color PATH = new Color(226, 232, 240);
    private final Color PLAYER = new Color(34, 197, 94);
    private final Color EXIT = new Color(245, 158, 11);

    public MazeApp(GameState game) {
        this.game = game;

        setLayout(new BorderLayout(10, 10));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        Maze maze = game.maze();
        tiles = new JLabel[maze.height()][maze.width()];

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);

        JLabel title = new JLabel("MAZE ESCAPE");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 27));

        JLabel subtitle = new JLabel("FIND YOUR WAY OUT! Use the arrow keys or buttons!");
        subtitle.setForeground(Color.LIGHT_GRAY);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 11));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setBackground(BACKGROUND);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // MAIN CONTENT
        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setBackground(BACKGROUND);

        // GAME BOARD
        JPanel grid = new JPanel(
            new GridLayout(maze.height(), maze.width(), 5, 5)
        );
        grid.setBackground(PANEL);
        grid.setBorder(new EmptyBorder(15, 15, 15, 15));

        for (int r = 0; r < maze.height(); r++) {
            for (int c = 0; c < maze.width(); c++) {
                JLabel tile = new JLabel("", SwingConstants.CENTER);

                tile.setPreferredSize(new Dimension(65, 65));
                tile.setOpaque(true);
                tile.setFont(new Font("Arial", Font.BOLD, 20));

                tiles[r][c] = tile;
                grid.add(tile);
            }
        }

        content.add(grid, BorderLayout.CENTER);

        // SIDE PANEL
        JPanel side = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        side.setBackground(PANEL);
        side.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel movesTitle = new JLabel("TOTAL MOVES");
        movesTitle.setForeground(Color.LIGHT_GRAY);

        movesLabel.setForeground(Color.WHITE);
        movesLabel.setFont(new Font("Arial", Font.BOLD, 30));

        JLabel controlsTitle = new JLabel("CONTROLS");
        controlsTitle.setForeground(Color.WHITE);
        controlsTitle.setFont(new Font("Arial", Font.BOLD, 16));

        JButton up = createButton("↑");
        JButton down = createButton("↓");
        JButton left = createButton("←");
        JButton right = createButton("→");

        JPanel controls = new JPanel(new GridLayout(2, 3, 5, 5));
        controls.setBackground(PANEL);

        controls.add(new JLabel(""));
        controls.add(up);
        controls.add(new JLabel(""));
        controls.add(left);
        controls.add(down);
        controls.add(right);

        addMoveAction(up, "UP", -1, 0);
        addMoveAction(down, "DOWN", 1, 0);
        addMoveAction(left, "LEFT", 0, -1);
        addMoveAction(right, "RIGHT", 0, 1);

        JButton hintButton = createButton("HINT");
        JButton restartButton = createButton("RESTART");

        hintButton.addActionListener(e -> showHint());

        restartButton.addActionListener(e -> {
            game.reset();
            hint = null;
            draw("Game restarted.");
        });

        statusLabel.setForeground(Color.LIGHT_GRAY);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        side.add(movesTitle);
        side.add(movesLabel);

        side.add(controlsTitle);
        side.add(controls);

        side.add(hintButton);
        side.add(restartButton);
        side.add(statusLabel);

       content.add(side, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);

        draw("Find the exit!");

        // KEYBOARD CONTROLS
        addKey("UP", -1, 0);
        addKey("DOWN", 1, 0);
        addKey("LEFT", 0, -1);
        addKey("RIGHT", 0, 1);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setBackground(new Color(51, 65, 85));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(180, 45));

        return button;
    }

    private void addMoveAction(
        JButton button, String key, int dr, int dc
    ) {
        button.addActionListener(e -> movePlayer(dr, dc));
    }

    private void addKey(String key, int dr, int dc) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(key), key
        );

        getActionMap().put(key, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                movePlayer(dr, dc);
            }
        });
    }

    private void movePlayer(int dr, int dc) {
        if (game.won()) {
            draw("Exit reached! Restart to play again.");
            return;
        }

        boolean moved = game.move(dr, dc);

        if (moved) {
            hint = null;
        }

        draw(
            game.won() ? "Congratulations! You escaped!" :
            moved ? "Keep exploring!" : "Cannot move there."
        );
    }

    private void showHint() {
        if (game.won()) {
            draw("Already at the exit!");
            return;
        }

        try {
            List<Cell> route = game.route();

            hint = route.size() > 1 ? route.get(1) : null;

            draw(
                hint == null
                ? "No route available."
                : "Follow the highlighted tile!"
            );

        } catch (UnsupportedOperationException e) {
            draw(e.getMessage());
        }
    }

    private void draw(String feedback) {
        Maze maze = game.maze();

        for (int r = 0; r < tiles.length; r++) {
            for (int c = 0; c < tiles[r].length; c++) {

                Cell p = new Cell(r, c);
                JLabel tile = tiles[r][c];

                String mark =
                    p.equals(game.player()) ? "P" :
                    p.equals(hint) ? "+" :
                    p.equals(maze.start()) ? "S" :
                    p.equals(maze.exit()) ? "E" : "";

                tile.setText(mark);

                if (!maze.open(p)) {
                    tile.setBackground(WALL);
                    tile.setForeground(Color.WHITE);
                } else if (p.equals(game.player())) {
                    tile.setBackground(PLAYER);
                    tile.setForeground(Color.WHITE);
                } else if (p.equals(hint)) {
                    tile.setBackground(new Color(96, 165, 250));
                    tile.setForeground(Color.WHITE);
                } else if (p.equals(maze.exit())) {
                    tile.setBackground(EXIT);
                    tile.setForeground(Color.BLACK);
                } else {
                    tile.setBackground(PATH);
                    tile.setForeground(Color.BLACK);
                }
            }
        }

        movesLabel.setText(String.valueOf(game.moves()));
        statusLabel.setText("<html>" + feedback + "</html>");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Maze Escape | ES234317");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(
                new MazeApp(new GameState(DEMO, new BfsFinder()))
            );

            frame.pack();
            frame.setMinimumSize(new Dimension(700, 520));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
