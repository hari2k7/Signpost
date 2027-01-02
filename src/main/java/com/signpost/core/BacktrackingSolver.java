package com.signpost.core;

import java.util.Arrays;

/**
 * Backtracking: a depth-first search that places 1, 2, 3, ... and undoes a
 * number when it leads to a dead end.
 *
 * Without the dead-square check it finds the longest chain, the same problem that
 * Branch and Bound solves. The check throws away every chain that cannot fill the
 * board, so with it we only learn whether the puzzle has a solution.
 */
public class BacktrackingSolver implements Solver {
    private final boolean useDeadSquareCheck;

    private Puzzle p;
    private boolean[] used;
    private int[] path;             // path[i] = square that holds number i+1
    private Result result;
    private StepListener listener;
    private boolean record;
    private int best;
    private long deadline;

    public BacktrackingSolver(boolean useDeadSquareCheck) {
        this.useDeadSquareCheck = useDeadSquareCheck;
    }

    @Override
    public Result solve(Puzzle puzzle, StepListener listener, boolean recordEvents) {
        this.p = puzzle;
        this.listener = listener;
        this.record = recordEvents;
        used = new boolean[p.size()];
        path = new int[p.size()];
        result = new Result();
        long start = System.nanoTime();
        deadline = start + TIME_LIMIT_MS * 1_000_000;

        int first = p.squareOf(1);
        path[0] = first;
        used[first] = true;
        best = 1;
        if (!useDeadSquareCheck) result.path = new int[]{first};
        result.nodes = 1;
        result.peak = 1;
        report(StepEvent.Type.PLACE, first, 1);

        result.solved = extend(first, 1);
        if (result.solved) result.path = path.clone();
        if (!result.timedOut)
            report(result.solved ? StepEvent.Type.SOLVED : StepEvent.Type.UNSOLVABLE, -1, result.solved ? p.size() : 1);
        result.millis = (System.nanoTime() - start) / 1e6;
        return result;
    }

    /** Square u holds number k. Try to place k+1, k+2, ..., n. */
    private boolean extend(int u, int k) {
        if (k == p.size()) return true;                         // every square has a number

        for (int v : p.links(u)) {
            if (!p.canPlace(used, v, k + 1)) continue;
            if (System.nanoTime() > deadline) result.timedOut = true;
            if (result.timedOut) return false;

            path[k] = v;                                        // choose
            used[v] = true;
            result.nodes++;
            if (k + 1 > best) {                                 // longest chain so far
                best = k + 1;
                if (!useDeadSquareCheck) result.path = Arrays.copyOf(path, best);
            }
            result.peak = Math.max(result.peak, k + 1);
            report(StepEvent.Type.PLACE, v, k + 1);

            int dead = useDeadSquareCheck ? DeadSquareCheck.find(p, used, v, k + 1) : -1;
            if (dead != -1) report(StepEvent.Type.DEAD_SQUARE, dead, k + 1);

            if (dead == -1 && extend(v, k + 1)) return true;    // explore

            used[v] = false;                                    // undo
            result.backtracks++;
            report(StepEvent.Type.BACKTRACK, v, k);
        }
        return false;
    }

    private void report(StepEvent.Type type, int square, int length) {
        if (listener == null && !record) return;                // no cost while timing
        result.report(new StepEvent(type, Arrays.copyOf(path, length), square, 0, best,
                result.nodes, result.backtracks, length), listener, record);
    }
}
