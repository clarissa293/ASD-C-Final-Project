
package maze;

import java.util.*;

public final class LevelGenerator {

    private static final int DEFAULT_HEIGHT = 11;
    private static final int DEFAULT_WIDTH = 15;

    private static final int[][] DIRECTIONS = {
        {-2, 0},
        {2, 0},
        {0, -2},
        {0, 2}
    };

    private LevelGenerator() {
    }

    public static Maze generate() {
        return generate(DEFAULT_HEIGHT, DEFAULT_WIDTH);
    }

    public static Maze generate(int height, int width) {

        if (height < 5 || width < 5
                || height % 2 == 0 || width % 2 == 0) {
            throw new IllegalArgumentException(
                "Maze dimensions must be odd and at least 5."
            );
        }

        char[][] grid = new char[height][width];

        for (char[] row : grid) {
            Arrays.fill(row, '#');
        }

        Random random = new Random();

        // Start carving from the top-left interior cell.
        Cell start = new Cell(1, 1);

        Stack<Cell> stack = new Stack<>();
        stack.push(start);
        grid[1][1] = '.';

        // Randomized Depth-First Search.
        while (!stack.isEmpty()) {

            Cell current = stack.peek();

            List<Cell> candidates = new ArrayList<>();

            List<int[]> directions = new ArrayList<>(
                Arrays.asList(DIRECTIONS)
            );

            Collections.shuffle(directions, random);

            for (int[] direction : directions) {

                int nr = current.row() + direction[0];
                int nc = current.col() + direction[1];

                if (nr > 0 && nr < height - 1
                        && nc > 0 && nc < width - 1
                        && grid[nr][nc] == '#') {

                    candidates.add(new Cell(nr, nc));
                }
            }

            if (candidates.isEmpty()) {
                stack.pop();
                continue;
            }

            Cell next = candidates.get(0);

            int middleRow =
                (current.row() + next.row()) / 2;

            int middleCol =
                (current.col() + next.col()) / 2;

            grid[middleRow][middleCol] = '.';
            grid[next.row()][next.col()] = '.';

            stack.push(next);
        }

        // Find the farthest reachable cell for the exit.
        Cell exit = findFarthestCell(grid, start);

        grid[start.row()][start.col()] = 'S';
        grid[exit.row()][exit.col()] = 'E';

        String[] lines = new String[height];

        for (int r = 0; r < height; r++) {
            lines[r] = new String(grid[r]);
        }

        return new Maze(lines);
    }

    private static Cell findFarthestCell(
        char[][] grid,
        Cell start
    ) {

        int height = grid.length;
        int width = grid[0].length;

        Queue<Cell> queue = new ArrayDeque<>();
        Map<Cell, Integer> distance = new HashMap<>();

        queue.add(start);
        distance.put(start, 0);

        Cell farthest = start;
        int maxDistance = 0;

        int[][] moves = {
            {-1, 0},
            {1, 0},
            {0, -1},
            {0, 1}
        };

        while (!queue.isEmpty()) {

            Cell current = queue.poll();

            int currentDistance = distance.get(current);

            if (currentDistance > maxDistance) {
                maxDistance = currentDistance;
                farthest = current;
            }

            for (int[] move : moves) {

                int nr = current.row() + move[0];
                int nc = current.col() + move[1];

                if (nr < 0 || nr >= height
                        || nc < 0 || nc >= width) {
                    continue;
                }

                if (grid[nr][nc] == '#') {
                    continue;
                }

                Cell next = new Cell(nr, nc);

                if (!distance.containsKey(next)) {

                    distance.put(
                        next,
                        currentDistance + 1
                    );

                    queue.add(next);
                }
            }
        }

        return farthest;
    }
}
