package com.signpost.core;

import java.util.Arrays;

/**
 * Upper bound for Branch and Bound: the longest length a chain could reach.
 *
 * Every remaining square can have at most one next and one previous square. If we
 * ignore the rule that the links must form one chain, the most links that fit is a
 * maximum bipartite matching. A real extension is also a matching, so the bound is
 * never too low.
 */
public class MatchingBound {
    private final Puzzle p;
    private final boolean[] used;
    private final int tip, length;
    private final int[] matchedFrom;    // matchedFrom[b] = square linked to b, or -1
    private final boolean[] visited;    // squares already tried for the current sender

    private MatchingBound(Puzzle p, boolean[] used, int tip, int length) {
        this.p = p;
        this.used = used;
        this.tip = tip;
        this.length = length;
        matchedFrom = new int[p.size()];
        visited = new boolean[p.size()];
        Arrays.fill(matchedFrom, -1);
    }

    /** UB = squares placed + maximum links still possible. */
    public static int computeUpperBound(Puzzle p, boolean[] used, int tip, int length) {
        return length + new MatchingBound(p, used, tip, length).maxLinks();
    }

    private int maxLinks() {
        int links = 0;
        for (int a = 0; a < p.size(); a++) {
            if (used[a] && a != tip) continue;      // senders: the tip and all unused squares
            Arrays.fill(visited, false);
            if (findPartner(a)) links++;
        }
        return links;
    }

    /** Kuhn's algorithm: link a to a free square, moving earlier links if needed. */
    private boolean findPartner(int a) {
        for (int b : p.links(a)) {
            if (used[b] || visited[b]) continue;
            if (a == tip && !p.canPlace(used, b, length + 1)) continue;
            visited[b] = true;
            if (matchedFrom[b] == -1 || findPartner(matchedFrom[b])) {
                matchedFrom[b] = a;
                return true;
            }
        }
        return false;
    }
}
