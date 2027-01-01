package com.signpost.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A Signpost board stored as a directed graph.
 * Squares are numbered 0 to n-1: id = row * cols + col.
 * There is an edge u -> v when v lies along u's arrow and the clues allow it.
 */
public class Puzzle {
    // a=N, b=NE, c=E, d=SE, e=S, f=SW, g=W, h=NW
    private static final int[] D_ROW = {-1, -1, 0, 1, 1, 1, 0, -1};
    private static final int[] D_COL = {0, 1, 1, 1, 0, -1, -1, -1};

    private final int rows, cols, n;
    private final int[] dir;        // arrow of each square, 0 to 7
    private final int[] clue;       // given number, or 0
    private final int[] squareOf;   // squareOf[k] = square with clue k, or -1
    private final int[][] links;    // links[u] = squares that may follow u

    /** Reads a Game ID from the website, e.g. 4x4:1cde...16a. The size is columns x rows. */
    public Puzzle(String gameId) {
        String[] parts = gameId.trim().split(":");
        if (parts.length != 2 || !parts[0].matches("\\d{1,2}x\\d{1,2}c?"))
            throw new IllegalArgumentException("A Game ID looks like 4x4:1cde...16a");
        String[] size = parts[0].replace("c", "").split("x");
        cols = Integer.parseInt(size[0]);
        rows = Integer.parseInt(size[1]);
        n = rows * cols;
        if (n < 2) throw new IllegalArgumentException("The board is too small");
        dir = new int[n];
        clue = new int[n];
        squareOf = new int[n + 1];
        Arrays.fill(squareOf, -1);
        readSquares(parts[1]);
        if (squareOf[1] == -1 || squareOf[n] == -1)
            throw new IllegalArgumentException("Numbers 1 and " + n + " must be given");

        links = new int[n][];
        for (int u = 0; u < n; u++) links[u] = findLinks(u);
    }

    private void readSquares(String text) {
        int u = 0, number = 0;
        for (char c : text.toCharArray()) {
            if (c >= '0' && c <= '9') {
                number = number * 10 + (c - '0');
                if (number > n) throw new IllegalArgumentException("Number " + number + " is too large");
            } else if (c >= 'a' && c <= 'h') {
                if (u == n) throw new IllegalArgumentException("Too many squares in the Game ID");
                if (number > 0 && squareOf[number] != -1)
                    throw new IllegalArgumentException("Number " + number + " is given twice");
                dir[u] = c - 'a';
                clue[u] = number;
                if (number > 0) squareOf[number] = u;
                number = 0;
                u++;
            } else {
                throw new IllegalArgumentException("Unexpected character: " + c);
            }
        }
        if (u != n) throw new IllegalArgumentException("Too few squares in the Game ID");
    }

    /** Walks along u's arrow to the edge of the board. */
    private int[] findLinks(int u) {
        List<Integer> found = new ArrayList<>();
        int r = u / cols + D_ROW[dir[u]];
        int c = u % cols + D_COL[dir[u]];
        while (r >= 0 && r < rows && c >= 0 && c < cols) {
            int v = r * cols + c;
            if (cluesAllow(u, v)) found.add(v);
            r += D_ROW[dir[u]];
            c += D_COL[dir[u]];
        }
        return found.stream().mapToInt(Integer::intValue).toArray();
    }

    /** Could v follow u, judging only by the given numbers? */
    private boolean cluesAllow(int u, int v) {
        if (clue[u] == n || clue[v] == 1) return false;
        if (clue[u] > 0) return fits(v, clue[u] + 1);
        if (clue[v] > 0) return squareOf[clue[v] - 1] == -1;
        return true;
    }

    /** May square v hold this number, judging only by the given numbers? */
    private boolean fits(int v, int number) {
        return clue[v] == number || (clue[v] == 0 && squareOf[number] == -1);
    }

    /** O(1) test: is v unused, and may it hold this number? */
    public boolean canPlace(boolean[] used, int v, int number) {
        return !used[v] && fits(v, number);
    }

    public int rows() { return rows; }
    public int cols() { return cols; }
    public int size() { return n; }
    public int clue(int u) { return clue[u]; }
    public int squareOf(int number) { return squareOf[number]; }
    public int[] links(int u) { return links[u]; }
    public int rowStep(int u) { return D_ROW[dir[u]]; }
    public int colStep(int u) { return D_COL[dir[u]]; }

    /** Row letter and column number: square 0 is A1. */
    public String name(int u) {
        return (char) ('A' + u / cols) + String.valueOf(u % cols + 1);
    }
}
