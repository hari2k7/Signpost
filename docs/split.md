# Split

Each member owns a clear set of core files with zero Git merge conflicts, while the 2D JavaFX `ui/` layer stays unassigned as common AI-assisted work.

### Day-1 Kickoff Rule (Hour 1)

- Jashwanth pushes `pom.xml`, the shared contracts (`Solver`, `Result`, `StepEvent`, `StepListener`), and stubs for `DeadSquareCheck` and `Verifier`.
- Radhakrishnan pushes stubs and read-only getters for `Puzzle` and `MatchingBound` so all four members can branch off and compile in parallel right away.

### Team Responsibilities

| Member | Module Role | Exact Core Files Owned | Viva Lead Topic |
|---|---|---|---|
| **Member 1: Hrishabh** | Backtracking Engine & Results Table | `BacktrackingSolver.java` (DFS choose/undo, `useDeadSquareCheck` toggle calling `DeadSquareCheck`, metrics & `StepEvent` hooks), `Main.java` (3-way comparison runner & results table: nodes, ms, peak memory), `docs/backtracking.md` | Backtracking state undo, dead-square integration & 3-way empirical results |
| **Member 2: Hariharasudhan** | Branch & Bound Search Engine | `BranchAndBoundSolver.java` (parent-linked Node tree, `PriorityQueue` with UB & length tie-breaks, `used[]` reconstruction, `bestLength`, `UB <= best` pruning, immediate exit at `length == n`, metrics & `StepEvent` hooks), `docs/branch_and_bound.md` | Best-first search order, parent-link memory optimization, pruning & termination |
| **Member 3: Radhakrishnan** | Graph Engine & Kuhn's Matching Bound | `Puzzle.java` (Game ID parser, 1D directed ray graph `links[][]`, O(1) `canPlace`, read-only getters — no answer checker), `MatchingBound.java` (bipartite modeling + Kuhn's augmenting-path DFS for `UB = placed + maxLinks`), `docs/mapping.md` | Hamiltonian path reduction, graph representation & Kuhn's UB admissibility proof |
| **Member 4: Jashwanth** | Dead-Square Check, Verifier, Contracts & Tests | `DeadSquareCheck.java` (predecessor/successor dead-square scan), `Verifier.java` (independent answer checker), `pom.xml`, `Solver.java`, `Result.java`, `StepEvent.java`, `StepListener.java`, `data/puzzles.txt` (29 puzzles + extra-given + unsolvable), `SolverTest.java` (JUnit 5), `docs/complexity.md` | Dead-square soundness proof, independent verification, edge cases & complexity bounds |

## Working rules
- Cross-review ring: Hrishabh -> Hariharasudhan -> Radhakrishnan -> Jashwanth -> Hrishabh.
- Everyone must be able to explain both algorithms, not only their own files.
- Commit in small steps from your own account.
