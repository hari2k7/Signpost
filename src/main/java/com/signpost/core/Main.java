package com.signpost.core;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Console version: solves one puzzle, then runs the experiment. */
public class Main {
    static final String GAME_ID = "4x4:1ecceddhgcfhgcba16a";       // paste any Game ID here
    static final Path PUZZLES = Path.of("data", "puzzles.txt");
    static final Path RESULTS = Path.of("results");

    public static void main(String[] args) throws IOException {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));
        Puzzle p = new Puzzle(GAME_ID);
        System.out.println("Puzzle " + GAME_ID);
        for (Map.Entry<String, Solver> s : solvers().entrySet()) {
            Result r = s.getValue().solve(p, null, false);
            System.out.printf("%n%s: %s, nodes %d, peak %d, %.2f ms%n", s.getKey(), status(p, r), r.nodes, r.peak, r.millis);
            if (r.path.length > 0) System.out.print(draw(p, r.path));
        }

        System.out.println("\nTiming every puzzle. This can take a minute.");
        Experiment.run(PUZZLES, RESULTS);
    }

    /** The algorithms that the window offers. Brute force is left out: it cannot finish a 4x4 board. */
    public static Map<String, Solver> solvers() {
        Map<String, Solver> all = new LinkedHashMap<>();
        all.put("Backtracking", new BacktrackingSolver(false));
        all.put("Backtracking + dead-square check", new BacktrackingSolver(true));
        all.put("Branch and Bound", new BranchAndBoundSolver());
        return all;
    }

    private static String status(Puzzle p, Result r) {
        if (r.timedOut) return "time limit";
        if (!r.solved) return "no solution";
        return Verifier.verify(p, r.path) ? "correct" : "WRONG";
    }

    private static String draw(Puzzle p, int[] path) {
        int[] number = new int[p.size()];
        for (int i = 0; i < path.length; i++) number[path[i]] = i + 1;
        StringBuilder text = new StringBuilder();
        for (int u = 0; u < p.size(); u++) {
            text.append(number[u] == 0 ? "   ." : String.format("%4d", number[u]));
            if (u % p.cols() == p.cols() - 1) text.append('\n');
        }
        return text.toString();
    }
}
