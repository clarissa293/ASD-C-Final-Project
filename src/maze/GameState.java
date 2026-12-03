package maze;

import java.util.List;

public final class GameState {
    private final Maze maze;
    private final PathFinder finder;
    private Cell player;
    private int moves;

    public GameState(Maze maze, PathFinder finder) {
        this.maze = maze;
        this.finder = finder;
        reset();
    }

    public Maze maze() { return maze; }
    public Cell player() { return player; }
    public int moves() { return moves; }
    public boolean won() { return player.equals(maze.exit()); }

    public void reset() {
        player = maze.start();
        moves = 0;
    }

    /** Return true only when the move is applied. */
   
    public boolean move(int dr, int dc) {
        // Check whether the player has already won
        if (won()) {
            return false;
        }

        // Determine the destination cell
        Cell next = player.offset(dr, dc);

        // Check whether the destination is a legal neighbour
        if (!maze.neighbours(player).contains(next)) {
            return false;
        }

        // Update player position
        player = next;

        // Increment move count
        moves++;

        return true;
    }


    public List<Cell> route() { return finder.path(maze, player, maze.exit()); }
}