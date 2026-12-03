package maze;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public final class BfsFinder implements PathFinder {
    @Override
    public List<Cell> path(Maze maze, Cell from, Cell to) {
        // TODO C: FIFO frontier, discovery record, parents, then route reconstruction.
        if (maze == null || from == null || to == null || !maze.open(from) || !maze.open(to)) {
            return List.of();
        }
        if (from.equals(to)) {
            return List.of(from);
        }

        // State pencarian dibuat lokal pada setiap pemanggilan path(...)
        Queue<Cell> queue = new ArrayDeque<>();
        Set<Cell> discovered = new HashSet<>();
        Map<Cell, Cell> parent = new HashMap<>();

        queue.add(from);
        discovered.add(from);
        parent.put(from, null);

        boolean found = false;
        while (!queue.isEmpty()) {
            Cell current = queue.poll();
            if (current.equals(to)) {
                found = true;
                break;
            }

            // Mengunjungi tetangga sesuai urutan tetap dari Maze.neighbours(current)
            for (Cell next : maze.neighbours(current)) {
                if (!discovered.contains(next)) {
                    discovered.add(next);
                    parent.put(next, current);
                    queue.add(next);
                }
            }
        }

        if (!found) {
            return List.of();
        }

        // Rekonstruksi rute dari 'to' kembali ke 'from' lewat parent, lalu balik urutannya
        List<Cell> route = new ArrayList<>();
        for (Cell step = to; step != null; step = parent.get(step)) {
            route.add(step);
        }
        Collections.reverse(route);
        return List.copyOf(route);
    }
}