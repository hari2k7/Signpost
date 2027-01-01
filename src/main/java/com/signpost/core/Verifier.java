package com.signpost.core;

/** Checks a finished answer directly on the board. It does not use the graph or trust the solvers. */
public class Verifier {

    /** path[i] is the square that holds number i+1. */
    public static boolean verify(Puzzle p, int[] path) {
        int n = p.size();
        if (path == null || path.length != n) return false;
        boolean[] seen = new boolean[n];
        for (int i = 0; i < n; i++) {
            int u = path[i];
            if (u < 0 || u >= n || seen[u]) return false;               // every square exactly once
            seen[u] = true;
            if (p.clue(u) != 0 && p.clue(u) != i + 1) return false;     // given numbers stay
            if (i + 1 < n && !pointsTo(p, u, path[i + 1])) return false;
        }
        return path[0] == p.squareOf(1) && path[n - 1] == p.squareOf(n);
    }

    /** Is v somewhere along u's arrow? */
    private static boolean pointsTo(Puzzle p, int u, int v) {
        int dRow = v / p.cols() - u / p.cols();
        int dCol = v % p.cols() - u % p.cols();
        int steps = Math.max(Math.abs(dRow), Math.abs(dCol));
        return steps > 0 && dRow == p.rowStep(u) * steps && dCol == p.colStep(u) * steps;
    }
}
