package com.signpost.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Times the algorithms on the same puzzles and writes a table and the graphs
 * to the results folder. The times belong to the computer that runs it.
 */
public class Experiment {
    private static final int RUNS = 20;             // the fastest run is used: Java speeds up after a few runs
    private static final int BRUTE_FORCE_RUNS = 3;
    private static final int BRUTE_FORCE_LIMIT = 12;    // squares

    /** Average nodes and time of one algorithm on one group of puzzles. */
    private static class Average {
        double nodes, millis;
        int puzzles;

        void add(Result r) {
            nodes += r.nodes;
            millis += r.millis;
            puzzles++;
        }

        double nodes() { return nodes / puzzles; }
        double millis() { return millis / puzzles; }
    }

    private static final String BRUTE = "Brute force", BT = "Backtracking",
            CHECK = "Backtracking + dead-square check", BB = "Branch and Bound";

    /** Each line of the file is: name | Game ID. Lines starting with # are comments. */
    public static Map<String, String> loadPuzzles(Path file) throws IOException {
        Map<String, String> puzzles = new LinkedHashMap<>();
        for (String line : Files.readAllLines(file)) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] parts = line.split("\\|");
            puzzles.put(parts[0].trim(), parts[1].trim());
        }
        return puzzles;
    }

    public static void run(Path puzzleFile, Path folder) throws IOException {
        Map<String, Solver> solvers = new LinkedHashMap<>();
        solvers.put(BRUTE, new BruteForceSolver());
        solvers.put(BT, new BacktrackingSolver(false));
        solvers.put(CHECK, new BacktrackingSolver(true));
        solvers.put(BB, new BranchAndBoundSolver());

        // number of squares -> algorithm -> average; once for solvable and once for unsolvable puzzles
        Map<Integer, Map<String, Average>> solvable = new TreeMap<>(), unsolvable = new TreeMap<>();
        Map<Integer, String> sizes = new TreeMap<>();
        StringBuilder csv = new StringBuilder("puzzle,squares,algorithm,nodes,ms,solved,longest_chain\n");

        for (Map.Entry<String, String> entry : loadPuzzles(puzzleFile).entrySet()) {
            String name = entry.getKey();
            boolean website = name.contains("website"), broken = name.contains("no solution");
            if (!website && !broken) continue;
            Puzzle p = new Puzzle(entry.getValue());
            int n = p.size();
            sizes.put(n, p.cols() + "x" + p.rows());
            for (Map.Entry<String, Solver> s : solvers.entrySet()) {
                if (s.getKey().equals(BRUTE) && n > BRUTE_FORCE_LIMIT) continue;
                Result r = fastest(s.getValue(), p, s.getKey().equals(BRUTE) ? BRUTE_FORCE_RUNS : RUNS);
                if (r.timedOut) throw new IllegalStateException(s.getKey() + " ran out of time on " + name);
                if (r.solved && !Verifier.verify(p, r.path)) throw new IllegalStateException("Wrong answer: " + name);
                (website ? solvable : unsolvable).computeIfAbsent(n, k -> new LinkedHashMap<>())
                        .computeIfAbsent(s.getKey(), k -> new Average()).add(r);
                csv.append(String.format(Locale.ROOT, "%s,%d,%s,%d,%.5f,%b,%s%n", name, n, s.getKey(), r.nodes, r.millis,
                        r.solved, s.getKey().equals(CHECK) && !r.solved ? "" : r.path.length));
            }
        }

        Files.createDirectories(folder);
        Files.writeString(folder.resolve("results.csv"), csv);
        String tables = "# Results\n\nAverages for each board size. Times are the fastest of " + RUNS + " runs (" + BRUTE_FORCE_RUNS
                + " for brute force), in milliseconds.\n\n## Puzzles from the website\n\n" + table(solvable, sizes, solvers)
                + "\n## Boards with no solution\n\nThe algorithms must prove that no chain covers the board.\n\n" + table(unsolvable, sizes, solvers);
        Files.writeString(folder.resolve("results.md"), tables);
        System.out.println("\n" + tables);

        graphs(folder, solvable, sizes);
        System.out.println("The table and the graphs are in the folder: " + folder);
    }

    private static void graphs(Path folder, Map<Integer, Map<String, Average>> data, Map<Integer, String> sizes) throws IOException {
        List<Integer> small = new ArrayList<>(), large = new ArrayList<>();
        for (int n : data.keySet()) (n <= BRUTE_FORCE_LIMIT ? small : large).add(n);

        graph(folder, "1_backtracking_time", "Backtracking: execution time", data, sizes, large, false, true, BT, CHECK);
        graph(folder, "2_brute_force_nodes", "Brute force and Backtracking: nodes visited", data, sizes, small, true, false, BRUTE, BT);
        graph(folder, "3_brute_force_time", "Brute force and Backtracking: execution time", data, sizes, small, false, false, BRUTE, BT);
        graph(folder, "4_branch_and_bound_time", "Branch and Bound: execution time", data, sizes, large, false, true, BB);
        graph(folder, "5_comparison_nodes", "Backtracking and Branch and Bound: nodes visited", data, sizes, large, true, false, BT, BB);
        graph(folder, "6_comparison_time", "Backtracking and Branch and Bound: execution time", data, sizes, large, false, true, BT, BB);
    }

    private static void graph(Path folder, String file, String title, Map<Integer, Map<String, Average>> data,
                              Map<Integer, String> sizes, List<Integer> squares, boolean nodes, boolean plain, String... names) throws IOException {
        String[] labels = new String[squares.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = squares.get(i) + " (" + sizes.get(squares.get(i)) + ")";
        List<Charts.Series> series = new ArrayList<>();
        for (String name : names) {
            double[] values = new double[labels.length];
            for (int i = 0; i < labels.length; i++) {
                Average a = data.get(squares.get(i)).get(name);
                values[i] = nodes ? a.nodes() : a.millis();
            }
            series.add(new Charts.Series(name, values));
        }
        Charts.write(folder.resolve(file + ".svg"), title, "Number of squares (board size)",
                nodes ? "Nodes visited" : "Time in ms", labels, !plain, series);
    }

    private static String table(Map<Integer, Map<String, Average>> data, Map<Integer, String> sizes, Map<String, Solver> solvers) {
        StringBuilder t = new StringBuilder("| Size | Puzzles |");
        solvers.keySet().forEach(name -> t.append(' ').append(name).append(" |"));
        t.append("\n|---|---|").append("---|".repeat(solvers.size())).append('\n');
        data.forEach((n, row) -> {
            t.append("| ").append(sizes.get(n)).append(" | ").append(row.get(BT).puzzles).append(" |");
            for (String name : solvers.keySet()) {
                Average a = row.get(name);
                t.append(a == null ? " not run |" : String.format(Locale.ROOT, " %,.0f nodes, %.4f ms |", a.nodes(), a.millis()));
            }
            t.append('\n');
        });
        return t.toString();
    }

    private static Result fastest(Solver solver, Puzzle p, int runs) {
        Result best = solver.solve(p, null, false);
        for (int i = 1; i < runs && !best.timedOut; i++) {
            Result r = solver.solve(p, null, false);
            if (r.millis < best.millis) best = r;
        }
        return best;
    }
}
