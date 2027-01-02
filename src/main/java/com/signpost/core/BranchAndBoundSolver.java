package com.signpost.core;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Best-first Branch and Bound. It looks for the LONGEST chain 1, 2, 3, ...
 * The puzzle is solved when that chain covers all n squares.
 */
public class BranchAndBoundSolver implements Solver {

    /** A chain, stored as its last square and a link to the chain before it. */
    private static class Node {
        final Node parent;
        final int square, length;
        int ub;

        Node(Node parent, int square, int length) {
            this.parent = parent;
            this.square = square;
            this.length = length;
        }

        int[] chain() {
            int[] chain = new int[length];
            for (Node x = this; x != null; x = x.parent) chain[x.length - 1] = x.square;
            return chain;
        }
    }

    private Result result;
    private StepListener listener;
    private boolean record;
    private Node best;

    @Override
    public Result solve(Puzzle p, StepListener listener, boolean recordEvents) {
        this.listener = listener;
        this.record = recordEvents;
        result = new Result();
        long start = System.nanoTime();
        int n = p.size();

        // Highest upper bound first; on a tie, the longer chain first.
        PriorityQueue<Node> live = new PriorityQueue<>(
                Comparator.comparingInt((Node x) -> -x.ub).thenComparingInt(x -> -x.length));
        boolean[] used = new boolean[n];

        Node root = new Node(null, p.squareOf(1), 1);
        used[root.square] = true;
        root.ub = MatchingBound.computeUpperBound(p, used, root.square, 1);
        live.add(root);
        best = root;
        result.nodes = 1;
        result.peak = 1;
        report(StepEvent.Type.PLACE, root, root.square, live.size());

        while (!live.isEmpty() && best.length < n) {
            if (System.nanoTime() - start > TIME_LIMIT_MS * 1_000_000) {
                result.timedOut = true;
                break;
            }
            Node curr = live.poll();
            if (curr.ub <= best.length) {               // nothing left can beat the best
                live.add(curr);
                break;
            }
            report(StepEvent.Type.EXPAND, curr, curr.square, live.size());

            Arrays.fill(used, false);
            for (Node x = curr; x != null; x = x.parent) used[x.square] = true;

            for (int v : p.links(curr.square)) {                            // branch
                if (!p.canPlace(used, v, curr.length + 1)) continue;
                Node child = new Node(curr, v, curr.length + 1);
                result.nodes++;
                if (child.length > best.length) best = child;
                if (child.length == n) {                                    // solved
                    child.ub = n;
                    report(StepEvent.Type.PLACE, child, v, live.size());
                    break;
                }

                used[v] = true;
                child.ub = MatchingBound.computeUpperBound(p, used, v, child.length);   // bound
                used[v] = false;

                if (child.ub > best.length) {
                    live.add(child);
                    result.peak = Math.max(result.peak, live.size());
                    report(StepEvent.Type.PLACE, child, v, live.size());
                } else {                                                    // prune
                    result.pruned++;
                    report(StepEvent.Type.PRUNE, child, v, live.size());
                }
            }
        }

        result.solved = best.length == n;
        result.path = best.chain();
        if (!result.timedOut) {
            if (!live.isEmpty()) {                      // the rest is pruned without being opened
                result.pruned += live.size();
                report(StepEvent.Type.PRUNE, best, -1, 0);
            }
            report(result.solved ? StepEvent.Type.SOLVED : StepEvent.Type.UNSOLVABLE, best, -1, 0);
        }
        result.millis = (System.nanoTime() - start) / 1e6;
        return result;
    }

    private void report(StepEvent.Type type, Node node, int square, int waiting) {
        if (listener == null && !record) return;        // no cost while timing
        result.report(new StepEvent(type, node.chain(), square, node.ub, best.length,
                result.nodes, result.pruned, waiting), listener, record);
    }
}
