package com.signpost.core;

/** The contract that every algorithm follows, in this review and the next ones. */
public interface Solver {
    /** A search stops after this long, so that a very hard puzzle cannot hang the program. */
    long TIME_LIMIT_MS = 10_000;

    /**
     * @param listener     called for each step while solving; may be null
     * @param recordEvents true to keep the steps in the result for replay, false when timing
     */
    Result solve(Puzzle puzzle, StepListener listener, boolean recordEvents);
}
