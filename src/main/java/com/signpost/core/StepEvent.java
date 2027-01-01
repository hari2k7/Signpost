package com.signpost.core;

/**
 * One step of a search, with everything the screen needs to draw it.
 *
 * @param type     what happened
 * @param chain    squares holding 1, 2, 3, ... after this step
 * @param square   the square this step is about, or -1
 * @param ub       upper bound of the chain (Branch and Bound), or 0
 * @param best     longest chain found so far
 * @param nodes    nodes created so far
 * @param cuts     backtracks, or nodes pruned, so far
 * @param waiting  current stack depth or queue size
 */
public record StepEvent(Type type, int[] chain, int square, int ub, int best, long nodes, long cuts, int waiting) {
    public enum Type {
        PLACE,          // a number is placed (in Branch and Bound: a child is created)
        DEAD_SQUARE,    // 'square' can no longer be entered or left
        BACKTRACK,      // 'square' lost its number again
        EXPAND,         // Branch and Bound opens this chain
        PRUNE,          // this child (or, with square -1, everything still waiting) cannot win
        SOLVED,
        UNSOLVABLE
    }
}
