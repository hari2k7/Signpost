package com.signpost.core;

import java.util.ArrayList;
import java.util.List;

/** What a solver found, and how much work it took. */
public class Result {
    /** Steps kept for replay. Longer searches are solved, but not recorded any further. */
    public static final int MAX_EVENTS = 200_000;

    public int[] path = {};         // path[i] = square that holds number i+1 (the longest chain, if not solved)
    public boolean solved;
    public boolean timedOut;
    public long nodes;              // chains created, including the start
    public long backtracks;         // numbers taken back (Backtracking)
    public long pruned;             // nodes that were never opened (Branch and Bound)
    public int peak;                // deepest stack, or longest queue
    public double millis;
    public final List<StepEvent> events = new ArrayList<>();

    /** Passes a step on to the listener and the list, if they are wanted. */
    void report(StepEvent event, StepListener listener, boolean record) {
        if (listener != null) listener.onStep(event);
        if (record && events.size() < MAX_EVENTS) events.add(event);
    }

    public boolean fullyRecorded() {
        return events.size() < MAX_EVENTS;
    }
}
