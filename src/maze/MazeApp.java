
package maze;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.sound.sampled.*;
import java.io.File;
import java.util.concurrent.ThreadLocalRandom;

public final class MazeApp extends JPanel {

    // ===== DEMO MAZE =====
    static final Maze DEMO = new Maze(
        "S..#...",
        ".#.#.#.",
        "...#.#.",
        ".#...#E",
        "......."
    );

    // ===== GAME DATA =====
    private GameState game;
    private Maze currentMaze = DEMO;
    private boolean victoryDialogShown = false;
    private final Board board;

    private Cell hint;

    private int seconds = 0;
    private boolean timerStarted = false;

    // ===== SPRITE IMAGES =====
    private Image mouseDown;
    private Image mouseUp;
    private Image mouseLeft;
    private Image mouseRight;

    private Image cheese;
    private Image cabinetSmall;
    private Image cabinetBig;

    // Default mouse direction
    private Image currentMouse;

    // ===== UI COMPONENTS =====
    private final JLabel movesLabel = new JLabel("0");
    private final JLabel timerLabel = new JLabel("00:00");
    private final JLabel statusLabel =
        new JLabel("Find the cheese!");

    private javax.swing.Timer timer;

    // ===== COLORS =====
    private final Color BACKGROUND =
        new Color(48, 37, 31);

    private final Color PANEL =
        new Color(72, 54, 41);

    private final Color FLOOR =
        new Color(235, 216, 174);

    private final Color FLOOR_ALT =
        new Color(221, 198, 151);

    private final Color WALL_DARK =
        new Color(54, 34, 24);

    private final Color GOLD =
        new Color(245, 190, 65);

    private final Color CREAM =
        new Color(255, 239, 196);

    // ===== CONSTRUCTOR =====
    public MazeApp(GameState game) {

        this.game = game;
        this.currentMaze = game.maze();

        // Load assets and sounds
        loadImages();
        loadSounds();

        // Default sprite
        currentMouse = mouseDown;

        setLayout(new BorderLayout(12, 12));
        setBackground(BACKGROUND);

        setBorder(
            new EmptyBorder(20, 20, 16, 20)
        );

        // Header
        add(createHeader(), BorderLayout.NORTH);

        // Maze board
        board = new Board();

        JPanel boardContainer =
            new JPanel(new GridBagLayout());

        boardContainer.setBackground(BACKGROUND);
        boardContainer.add(board);

        add(boardContainer, BorderLayout.CENTER);

        // Bottom controls
        add(createBottomPanel(), BorderLayout.SOUTH);

        // Keyboard controls
        addKey("UP", -1, 0, "UP");
        addKey("DOWN", 1, 0, "DOWN");
        addKey("LEFT", 0, -1, "LEFT");
        addKey("RIGHT", 0, 1, "RIGHT");

        // Timer
        timer = new javax.swing.Timer(1000, e -> {

            if (!game.won()) {

                seconds++;
                updateTimer();

            } else {

                timer.stop();
            }
        });

        // Timer waits for first arrow input
        updateUIData();
        updateTimer();

        board.repaint();

        // Start mouse idle sound
        startIdleSound();
    }

    // ==========================================
    // LOAD IMAGES
    // ==========================================

    private void loadImages() {

        mouseDown = loadAsset("mouseDown");
        mouseUp = loadAsset("mouseUp");
        mouseLeft = loadAsset("mouseLeft");
        mouseRight = loadAsset("mouseRight");

        cheese = loadAsset("cheese");

        cabinetSmall = loadAsset("cabinetSmall");
        cabinetBig = loadAsset("cabinetBig");

        // Check missing assets
        checkAsset(mouseDown, "mouseDown");
        checkAsset(mouseUp, "mouseUp");
        checkAsset(mouseLeft, "mouseLeft");
        checkAsset(mouseRight, "mouseRight");

        checkAsset(cheese, "cheese");
        checkAsset(cabinetSmall, "cabinetSmall");
        checkAsset(cabinetBig, "cabinetBig");
    }

    private Image loadAsset(String fileName) {

        String[] extensions = {
            ".jpg",
            ".jpeg",
            ".png",
            ".gif"
        };

        for (String extension : extensions) {

            File file = new File(
                "assets/" + fileName + extension
            );

            if (file.exists()) {

                ImageIcon icon =
                    new ImageIcon(file.getPath());

                if (icon.getIconWidth() > 0) {

                    System.out.println(
                        "Loaded asset: " + file.getPath()
                    );

                    return icon.getImage();
                }
            }
        }

        System.err.println(
            "Missing asset: " + fileName
        );

        return null;
    }

    private void checkAsset(Image image, String name) {

        if (image == null) {
            System.err.println(
                "WARNING: " + name + " was not loaded!"
            );
        }
    }

    // ==========================================
    // SOUND EFFECTS
    // ==========================================

    private Clip[] thumpSounds = new Clip[3];

    private Clip[] moveSounds = new Clip[5];

    private Clip[] mouseSounds = new Clip[3];

    private Clip finishSound;

    // Idle sound timer
    private javax.swing.Timer idleSoundTimer;

    // ==========================================
    // HEADER
    // ==========================================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(BACKGROUND);
        header.setPreferredSize(new Dimension(0, 75));

        JPanel titlePanel = new JPanel();

        titlePanel.setLayout(
            new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        titlePanel.setBackground(BACKGROUND);

        JLabel title = new JLabel("MOUSE'S MAZE ESCAPE");

        title.setFont(
            new Font("Monospaced", Font.BOLD, 26)
        );

        title.setForeground(CREAM);

        JLabel subtitle = new JLabel(
            "HELP THE MOUSE GET TO THE CHEESE!"
        );

        subtitle.setFont(
            new Font("Monospaced", Font.PLAIN, 10)
        );

        subtitle.setForeground(
            new Color(210, 181, 137)
        );

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);

        return header;
    }

    // ==========================================
    // LOAD SOUND EFFECTS
    // ==========================================

    private Clip loadSound(String fileName) {

        String[] extensions = {
            ".wav",
            ".au",
            ".aiff",
            ".aif",
            ".mp3"
        };

        for (String extension : extensions) {

            File file = new File(
                "sound/" + fileName + extension
            );

            if (file.exists()) {

                try (
                    AudioInputStream audioStream =
                        AudioSystem.getAudioInputStream(file)
                ) {

                    Clip clip = AudioSystem.getClip();

                    clip.open(audioStream);

                    System.out.println(
                        "Loaded sound: " + file.getPath()
                    );

                    return clip;

                } catch (Exception e) {

                    System.err.println(
                        "Failed to load sound: "
                        + file.getPath()
                        + " - "
                        + e.getMessage()
                    );

                    return null;
                }
            }
        }

        System.err.println(
            "Missing sound: " + fileName
        );

        return null;
    }

    private void loadSounds() {

        // Wall collision sounds
        for (int i = 0; i < thumpSounds.length; i++) {

            thumpSounds[i] = loadSound(
                "thump" + (i + 1)
            );
        }

        // Movement sounds
        for (int i = 0; i < moveSounds.length; i++) {

            moveSounds[i] = loadSound(
                "moveNoise" + (i + 1)
            );
        }

        // Mouse idle / interaction sounds
        for (int i = 0; i < mouseSounds.length; i++) {

            mouseSounds[i] = loadSound(
                "mouseNoise" + (i + 1)
            );
        }

        // Finish sound
        finishSound = loadSound("gameFinnish");
    }

    // ==========================================
    // PLAY SOUND
    // ==========================================

    private void playSound(Clip clip) {

        if (clip == null) {
            return;
        }

        try {

            if (clip.isRunning()) {
                clip.stop();
            }

            clip.setFramePosition(0);
            clip.start();

        } catch (Exception e) {

            System.err.println(
                "Unable to play sound: " + e.getMessage()
            );
        }
    }

    private void playRandomSound(Clip[] sounds) {

        if (sounds == null || sounds.length == 0) {
            return;
        }

        // Collect available sounds
        java.util.List<Clip> available =
            new java.util.ArrayList<>();

        for (Clip sound : sounds) {

            if (sound != null) {
                available.add(sound);
            }
        }

        if (available.isEmpty()) {
            return;
        }

        int index = ThreadLocalRandom.current()
            .nextInt(available.size());

        playSound(available.get(index));
    }

    // ==========================================
    // IDLE SOUND SYSTEM
    // ==========================================

    private void startIdleSound() {

        playRandomSound(mouseSounds);

        if (idleSoundTimer != null) {
            idleSoundTimer.stop();
        }

        idleSoundTimer = new javax.swing.Timer(
            3000,
            e -> playRandomSound(mouseSounds)
        );

        idleSoundTimer.start();
    }

    private void resetIdleSound() {

        if (idleSoundTimer != null) {
            idleSoundTimer.restart();
        }
    }

    // ==========================================
    // BOTTOM PANEL
    // ==========================================

    private JPanel createBottomPanel() {

        JPanel bottom = new JPanel();

        bottom.setLayout(
            new BoxLayout(bottom, BoxLayout.Y_AXIS)
        );

        bottom.setBackground(PANEL);

        bottom.setBorder(
            new EmptyBorder(8, 12, 8, 12)
        );

        // Stats
        JPanel stats = new JPanel(
            new GridLayout(1, 2, 20, 0)
        );

        stats.setBackground(PANEL);

        stats.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 45)
        );

        stats.add(
            createStat("MOVES", movesLabel)
        );

        stats.add(
            createStat("TIME", timerLabel)
        );

        // Control area
        JPanel controlArea =
            new JPanel(new BorderLayout(12, 0));

        controlArea.setBackground(PANEL);

        controlArea.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 78)
        );

        // Directional buttons
        JPanel arrows =
            new JPanel(new GridLayout(2, 3, 4, 4));

        arrows.setBackground(PANEL);

        arrows.setPreferredSize(
            new Dimension(126, 74)
        );

        JButton up = createButton("^");
        JButton down = createButton("v");
        JButton left = createButton("<");
        JButton right = createButton(">");

        arrows.add(new JLabel(""));
        arrows.add(up);
        arrows.add(new JLabel(""));

        arrows.add(left);
        arrows.add(down);
        arrows.add(right);

        // Arrow actions
        up.addActionListener(
            e -> movePlayer(-1, 0, "UP")
        );

        down.addActionListener(
            e -> movePlayer(1, 0, "DOWN")
        );

        left.addActionListener(
            e -> movePlayer(0, -1, "LEFT")
        );

        right.addActionListener(
            e -> movePlayer(0, 1, "RIGHT")
        );

        // Hint and Restart
        JPanel actions =
            new JPanel(new GridLayout(1, 3, 8, 0));

        actions.setBackground(PANEL);

        actions.setPreferredSize(
            new Dimension(390, 94)
        );

        JButton hintButton =createButton("HINT");
        JButton restartButton =createButton("RESTART");
        JButton newLevelButton = createButton("NEW LEVEL");

        hintButton.addActionListener(
            e -> showHint()
        );

        restartButton.addActionListener(
            e -> restartGame()
        );

        newLevelButton.addActionListener(
        e -> generateNewLevel()
        );

        actions.add(hintButton);
        actions.add(restartButton);
        actions.add(newLevelButton);

        controlArea.add(
            arrows,
            BorderLayout.WEST
        );

        controlArea.add(
            actions,
            BorderLayout.EAST
        );

        // Status
        statusLabel.setForeground(CREAM);

        statusLabel.setFont(
            new Font("Monospaced", Font.BOLD, 11)
        );

        bottom.add(stats);

        bottom.add(
            Box.createVerticalStrut(7)
        );

        bottom.add(controlArea);

        bottom.add(
            Box.createVerticalStrut(5)
        );

        bottom.add(statusLabel);

        return bottom;
    }

    // ==========================================
    // STAT COMPONENT
    // ==========================================

    private JPanel createStat(
        String name,
        JLabel value
    ) {

        JPanel panel = new JPanel();

        panel.setLayout(
            new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(PANEL);

        JLabel title = new JLabel(name);

        title.setForeground(
            new Color(207, 177, 133)
        );

        title.setFont(
            new Font("Monospaced", Font.BOLD, 10)
        );

        value.setForeground(CREAM);

        value.setFont(
            new Font("Monospaced", Font.BOLD, 16)
        );

        panel.add(title);

        panel.add(
            Box.createVerticalStrut(4)
        );

        panel.add(value);

        return panel;
    }

    // ==========================================
    // BUTTON DESIGN
    // ==========================================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        Color normal =
            new Color(125, 84, 49);

        Color hover =
            new Color(169, 116, 59);

        button.setFont(
            new Font("Monospaced", Font.BOLD, 13)
        );

        button.setForeground(CREAM);
        button.setBackground(normal);

        button.setFocusPainted(false);

        button.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    WALL_DARK, 2
                ),
                new EmptyBorder(5, 8, 5, 8)
            )
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        if (
            text.equals("HINT")
            || text.equals("RESTART")
            || text.equals("NEW LEVEL")
        ) {

            button.setPreferredSize(
                new Dimension(90, 42)
            );

        } else {

            button.setPreferredSize(
                new Dimension(38, 32)
            );
        }

        button.addMouseListener(
            new java.awt.event.MouseAdapter() {

                @Override
                public void mouseEntered(
                    java.awt.event.MouseEvent e
                ) {
                    button.setBackground(hover);
                }

                @Override
                public void mouseExited(
                    java.awt.event.MouseEvent e
                ) {
                    button.setBackground(normal);
                }
            }
        );

        return button;
    }

    // ==========================================
    // KEYBOARD CONTROLS
    // ==========================================

    private void addKey(
        String key,
        int dr,
        int dc,
        String direction
    ) {

        getInputMap(
            WHEN_IN_FOCUSED_WINDOW
        ).put(
            KeyStroke.getKeyStroke(key),
            key
        );

        getActionMap().put(
            key,
            new AbstractAction() {

                @Override
                public void actionPerformed(
                    ActionEvent e
                ) {

                    movePlayer(
                        dr, dc, direction
                    );
                }
            }
        );
    }

    // ==========================================
    // GAME MOVEMENT
    // ==========================================
    private void movePlayer(
        int dr,
        int dc,
        String direction
    ) {

        if (game.won()) {

        setStatus(
            "YOU FOUND THE CHEESE! WELL DONE!"
        );

        updateUIData();

        board.repaint();

        showVictoryPopup();

        return;
    }

        // Change mouse sprite
        switch (direction) {

            case "UP" ->
                currentMouse = mouseUp;

            case "DOWN" ->
                currentMouse = mouseDown;

            case "LEFT" ->
                currentMouse = mouseLeft;

            case "RIGHT" ->
                currentMouse = mouseRight;
        }

        // Start game timer on first arrow input
        if (!timerStarted) {

            timerStarted = true;
            timer.start();
        }

        // Reset idle countdown
        resetIdleSound();

        // Move player
        boolean moved = game.move(dr, dc);

        if (moved) {

            hint = null;

            // Movement sound
            if (game.won()) {
                stopAllSounds();

                timer.stop();

                if (idleSoundTimer != null) {
                    idleSoundTimer.stop();
                }

                playSound(finishSound);

                setStatus("YOU FOUND THE CHEESE! WELL DONE!");

                updateUIData();
                board.repaint();

                // Show victory popup
                SwingUtilities.invokeLater(() -> showVictoryPopup());

                return;
            }

            else {

                playRandomSound(moveSounds);

                setStatus(
                    "Keep going, little mouse!"
                );
            }

            else {

            // Collision sound
            playRandomSound(thumpSounds);

            setStatus(
                "Oops! Something is blocking the way."
            );
        }

        updateUIData();

        board.repaint();
    }

    // ==========================================
    // HINT
    // ==========================================
    private void showHint() {

        if (game.won()) {

            setStatus(
                "You already found the cheese!"
            );

            return;
        }

        // Play mouse sound
        playRandomSound(mouseSounds);

        resetIdleSound();

        try {

            List<Cell> route = game.route();

            hint = route.size() > 1
                ? route.get(1)
                : null;

            setStatus(
                hint == null
                    ? "No path to the cheese!"
                    : "Follow the golden hint tile!"
            );

        } catch (UnsupportedOperationException e) {

            setStatus(e.getMessage());
        }

        board.repaint();
    }

    // ==========================================
    // RESTART
    // ==========================================
    private void restartGame() {

    game.reset();

    resetLevelUI();

    playRandomSound(mouseSounds);

    setStatus(
        "Level restarted!"
    );
    }

    // ==========================================
    // GENERATE NEW LEVEL
    // ==========================================

    private void generateNewLevel() {

        // Stop game timer
        timer.stop();

        // Generate a new solvable maze
        currentMaze = LevelGenerator.generate();

        // Create new game state
        game = new GameState(
            currentMaze,
            new BfsFinder()
        );

        resetLevelUI();

        playRandomSound(mouseSounds);

        board.repaint();
    }

    // ==========================================
    // RESET LEVEL UI
    // ==========================================

    private void resetLevelUI() {

        hint = null;

        seconds = 0;

        timerStarted = false;

        victoryDialogShown = false;

        currentMouse = mouseDown;

        timer.stop();

        if (idleSoundTimer != null) {
            idleSoundTimer.restart();
        }

        updateTimer();

        updateUIData();

        board.repaint();
    }

    // ==========================================
    // UI UPDATES
    // ==========================================

    private void updateUIData() {

        movesLabel.setText(
            String.valueOf(game.moves())
        );
    }

    private void updateTimer() {

        int minutes = seconds / 60;

        int remainingSeconds =
            seconds % 60;

        timerLabel.setText(
            String.format(
                "%02d:%02d",
                minutes,
                remainingSeconds
            )
        );
    }

    private void setStatus(String message) {

        statusLabel.setText(message);
    }

    // ==========================================
    // DRAW IMAGE WITH ASPECT RATIO
    // ==========================================

    private void drawImageFit(
        Graphics2D g,
        Image image,
        int x,
        int y,
        int w,
        int h,
        int padding
    ) {

        if (image == null) {
            return;
        }

        int imageWidth = image.getWidth(this);
        int imageHeight = image.getHeight(this);

        if (imageWidth <= 0 || imageHeight <= 0) {
            return;
        }

        int availableWidth = w - padding * 2;
        int availableHeight = h - padding * 2;

        double scale = Math.min(
            (double) availableWidth / imageWidth,
            (double) availableHeight / imageHeight
        );

        int drawWidth =
            (int) (imageWidth * scale);

        int drawHeight =
            (int) (imageHeight * scale);

        int drawX =
            x + (w - drawWidth) / 2;

        int drawY =
            y + (h - drawHeight) / 2;

        g.drawImage(
            image,
            drawX,
            drawY,
            drawWidth,
            drawHeight,
            this
        );
    }

    // ==========================================
    // MAZE BOARD
    // ==========================================

    private class Board extends JPanel {

        Board() {

            setPreferredSize(
                new Dimension(560, 400)
            );

            setBackground(WALL_DARK);

            setBorder(
                BorderFactory.createLineBorder(
                    new Color(35, 25, 20),
                    5
                )
            );
        }

        @Override
        protected void paintComponent(
            Graphics graphics
        ) {

            super.paintComponent(graphics);

            Graphics2D g =
                (Graphics2D) graphics.create();

            // Pixel art rendering
            g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
            );

            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_OFF
            );

            Maze maze = game.maze();

            int cellWidth =
                getWidth() / maze.width();

            int cellHeight =
                getHeight() / maze.height();

            for (int r = 0;
                 r < maze.height(); r++) {

                for (int c = 0;
                     c < maze.width(); c++) {

                    Cell p = new Cell(r, c);

                    int x = c * cellWidth;
                    int y = r * cellHeight;

                    // Draw floor or wall
                    if (maze.open(p)) {

                        drawFloor(
                            g,
                            x, y,
                            cellWidth,
                            cellHeight,
                            r, c
                        );

                    } else {

                        drawWall(
                            g,
                            x, y,
                            cellWidth,
                            cellHeight,
                            r, c
                        );
                    }

                    // Draw hint
                    if (p.equals(hint)) {

                        g.setColor(
                            new Color(255, 205, 80, 130)
                        );

                        g.fillRect(
                            x + 3,
                            y + 3,
                            cellWidth - 6,
                            cellHeight - 6
                        );
                    }

                    // Draw cheese
                    if (p.equals(maze.exit())) {

                        drawImageFit(
                            g,
                            cheese,
                            x, y,
                            cellWidth,
                            cellHeight,
                            12
                        );
                    }

                    // Draw mouse
                    if (p.equals(game.player())) {

                        drawImageFit(
                            g,
                            currentMouse,
                            x, y,
                            cellWidth,
                            cellHeight,
                            8
                        );
                    }
                }
            }

            g.dispose();
        }

        // ======================================
        // FLOOR
        // ======================================

        private void drawFloor(
            Graphics2D g,
            int x, int y,
            int w, int h,
            int r, int c
        ) {

            Color floorColor =
                (r + c) % 2 == 0
                    ? FLOOR
                    : FLOOR_ALT;

            g.setColor(floorColor);

            g.fillRect(
                x, y, w, h
            );

            g.setColor(
                new Color(190, 164, 119)
            );

            g.drawRect(
                x, y, w - 1, h - 1
            );
        }

        // ======================================
        // WALL / CABINET
        // ======================================

        private void drawWall(
            Graphics2D g,
            int x, int y,
            int w, int h,
            int r, int c
        ) {

            // Background behind cabinet
            g.setColor(WALL_DARK);

            g.fillRect(
                x, y, w, h
            );

            // Alternate between cabinet images
            Image cabinet;

            if ((r + c) % 3 == 0) {

                cabinet = cabinetBig;

            } else {

                cabinet = cabinetSmall;
            }

            // Draw cabinet image
            if (cabinet != null) {

                drawImageFit(
                    g,
                    cabinet,
                    x, y,
                    w, h,
                    0
                );

            } else {

                // Fallback if image is missing
                g.setColor(
                    new Color(116, 78, 48)
                );

                g.fillRect(
                    x + 4,
                    y + 4,
                    w - 8,
                    h - 8
                );

                g.setColor(GOLD);

                g.fillRect(
                    x + w / 2 - 4,
                    y + h / 2,
                    8, 5
                );
            }
        }
    }

    // ==========================================
    // STOP SOUNDS
    // ==========================================

    private void stopAllSounds() {

        for (Clip clip : thumpSounds) {

            if (clip != null && clip.isRunning()) {
                clip.stop();
            }
        }

        for (Clip clip : moveSounds) {

            if (clip != null && clip.isRunning()) {
                clip.stop();
            }
        }

        for (Clip clip : mouseSounds) {

            if (clip != null && clip.isRunning()) {
                clip.stop();
            }
        }
    }

    // ==========================================
    // VICTORY POPUP
    // ==========================================

    private void showVictoryPopup() {

        if (victoryDialogShown) {
            return;
        }

        victoryDialogShown = true;

        timer.stop();

        if (idleSoundTimer != null) {
            idleSoundTimer.stop();
        }

        stopAllSounds();

        playSound(finishSound);

        JDialog dialog = new JDialog(
            SwingUtilities.getWindowAncestor(this),
            "Level Completed!",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setDefaultCloseOperation(
            JDialog.DO_NOTHING_ON_CLOSE
        );

        JPanel panel = new JPanel();

        panel.setLayout(
            new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(PANEL);

        panel.setBorder(
            new EmptyBorder(25, 30, 25, 30)
        );

        // Title
        JLabel title = new JLabel("LEVEL COMPLETED!");

        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        title.setForeground(GOLD);

        title.setFont(
            new Font("Monospaced", Font.BOLD, 22)
        );

        // Subtitle
        JLabel subtitle = new JLabel(
            "Congratulations! You found the cheese!"
        );

        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        subtitle.setForeground(CREAM);

        subtitle.setFont(
            new Font("Monospaced", Font.PLAIN, 11)
        );

        // Game statistics
        JLabel moves = new JLabel(
            "MOVES: " + game.moves()
        );

        moves.setAlignmentX(Component.CENTER_ALIGNMENT);
        moves.setForeground(CREAM);

        moves.setFont(
            new Font("Monospaced", Font.BOLD, 15)
        );

        JLabel time = new JLabel(
            "TIME: " + timerLabel.getText()
        );

        time.setAlignmentX(Component.CENTER_ALIGNMENT);
        time.setForeground(CREAM);

        time.setFont(
            new Font("Monospaced", Font.BOLD, 15)
        );

        // Buttons
        JButton restartButton =
            createButton("RESTART LEVEL");

        JButton newLevelButton =
            createButton("NEW LEVEL");

        restartButton.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        newLevelButton.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        restartButton.setMaximumSize(
            new Dimension(220, 45)
        );

        newLevelButton.setMaximumSize(
            new Dimension(220, 45)
        );

        restartButton.addActionListener(e -> {

            dialog.dispose();

            restartGame();
        });

        newLevelButton.addActionListener(e -> {

            dialog.dispose();

            generateNewLevel();
        });

        // Assemble popup
        panel.add(title);

        panel.add(Box.createVerticalStrut(12));

        panel.add(subtitle);

        panel.add(Box.createVerticalStrut(25));

        panel.add(moves);

        panel.add(Box.createVerticalStrut(8));

        panel.add(time);

        panel.add(Box.createVerticalStrut(25));

        panel.add(restartButton);

        panel.add(Box.createVerticalStrut(10));

        panel.add(newLevelButton);

        dialog.setContentPane(panel);

        dialog.pack();

        dialog.setResizable(false);

        dialog.setLocationRelativeTo(this);

        dialog.setVisible(true);
    }

    // ==========================================
    // MAIN
    // ==========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame(
                "Maze Escape | ES234317"
            );

            frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            frame.setContentPane(
                new MazeApp(
                    new GameState(
                        DEMO,
                        new BfsFinder()
                    )
                )
            );

            frame.pack();

            frame.setMinimumSize(
                new Dimension(700, 700)
            );

            frame.setLocationRelativeTo(null);

            frame.setVisible(true);
        });
    }
}
