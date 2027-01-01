package com.signpost.core;

import java.util.Arrays;

/**
 * Brute force (exhaustive search): writes down every order of the squares and
 * checks the arrows only when an order is complete. Like the other solvers, it
 * looks for the longest chain 1, 2, 3, ... and stops early if one covers the board.
 *
 * Squares 1 and n are given, so there are (n-2)! orders. Use it on small boards only.
 */
public class BruteForceSolver implements Solver {
    private Puzzle p;
    private int[] order;            // order[i] = square that gets number i+1
    private boolean[] used;
    private int best;
    private long deadline;
    private Result result;

    /** Brute force is only compared by its counts and time, so it reports no steps. */
    @Override
    public Result solve(Puzzle puzzle, StepListener listener, boolean recordEvents) {
        p = puzzle;
        int n = p.size();
        result = new Result();
        long start = System.nanoTime();
        deadline = start + TIME_LIMIT_MS * 1_000_000;

        order = new int[n];
        used = new boolean[n];
        order[0] = p.squareOf(1);
        order[n - 1] = p.squareOf(n);
        used[order[0]] = true;
        used[order[n - 1]] = true;
        best = 0;
        result.nodes = 1;
        result.peak = n;

        fill(1);
        result.solved = best == n;
        result.millis = (System.nanoTime() - start) / 1e6;
        return result;
    }

    /** Puts every unused square at position k. No rule is checked here. */
    private void fill(int k) {
        int n = p.size();
        if (k == n - 1) {                                       // the order is complete
            result.nodes++;                                     // the last square
            check();
            return;
        }
        for (int v = 0; v < n && best < n && !result.timedOut; v++) {
            if (used[v]) continue;
            order[k] = v;
            used[v] = true;
            result.nodes++;
            fill(k + 1);
            used[v] = false;
        }
    }

    /** How far does this order follow the rules? */
    private void check() {
        int length = 1;
        while (length < p.size() && follows(order[length - 1], order[length], length + 1)) length++;
        if (length > best) {
            best = length;
            result.path = Arrays.copyOf(order, length);
        }
        if (System.nanoTime() > deadline) result.timedOut = true;
    }

    private boolean follows(int u, int v, int number) {
        if (p.clue(v) != number && (p.clue(v) != 0 || p.squareOf(number) != -1)) return false;
        for (int next : p.links(u))
            if (next == v) return true;
        return false;
    }
}
