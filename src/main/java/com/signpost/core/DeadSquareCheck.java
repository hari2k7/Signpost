package com.signpost.core;

/**
 * Finds a square that makes the current chain hopeless.
 * In a solution every square except the first has a previous square, and every
 * square except the last has a next one. If an open square has none left, no
 * solution can follow, so rejecting the chain never loses an answer.
 */
public class DeadSquareCheck {

    /**
     * @param used which squares already hold a number, including tip
     * @param tip  the square holding 'number', the end of the chain
     * @return a dead square, or -1 if there is none
     */
    public static int find(Puzzle p, boolean[] used, int tip, int number) {
        int n = p.size();
        boolean[] canBeEntered = new boolean[n];

        for (int u = 0; u < n; u++) {
            if (used[u] && u != tip) continue;              // already has its next square
            boolean canBeLeft = u == p.squareOf(n);         // the last square needs no next
            for (int v : p.links(u)) {
                if (used[v]) continue;
                if (u == tip && !p.canPlace(used, v, number + 1)) continue;
                canBeLeft = true;
                canBeEntered[v] = true;
            }
            if (!canBeLeft) return u;
        }
        for (int v = 0; v < n; v++)
            if (!used[v] && !canBeEntered[v]) return v;
        return -1;
    }
}
