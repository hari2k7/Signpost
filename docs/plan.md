# DESIGN & ANALYSIS OF ALGORITHMS — CASE STUDY

# Signpost Solver: Final Project Plan (Review 1)

**Backtracking and Branch & Bound on a Shared Directed-Graph Puzzle Model**

- **Review Date:** 4 Jan 2027 (confirm: the review sheet says 5–9 Jan)
- **Target Demo-Ready:** 3 Jan 2027
- **Team Size:** 4 Members
- **Grading:** 10 Marks (2 each: Mapping, Complexity & Correctness, Demo, Viva, GitHub)

---

## 1. Project Overview & Tech Stack

The project solves Signpost puzzles (from Simon Tatham's Portable Puzzle Collection) by modeling each board as a directed graph and searching for a Hamiltonian path from square 1 to square n.

Because the team will only defend algorithm code during the viva, the codebase is strictly split into two isolated layers:

- A pure-Java `core/` package (all algorithms, metrics, unit tests, and individual commits).
- A thin 2D JavaFX `ui/` shell that only replays recorded solver events.

| Layer | Selected Tool | Rationale |
|---|---|---|
| Core Engine | Java 17+ | Strong typing, clean class structure for viva defense, and zero UI dependencies inside `core/`. |
| 2D Desktop UI | JavaFX 21 (2D only) | Smooth Timeline replay animations and clean CSS styling without React, Spring Boot, or 3D overhead. |
| Build & Run | Maven (`mvnw`) + `javafx-maven-plugin` | Single-command launch (`./mvnw javafx:run`) across all laptops. Omit `module-info.java` to avoid module-path friction. |
| Testing | JUnit 5 | Automated verification across valid boards, extra-given boards, and unsolvable edge cases. |

---

## 2. Repository Structure

The layout below preserves your existing repository files (`AGENTS.md`, `docs/formats.md`, `docs/plan.md`, and `docs/split.md`) and adds the Maven build, pure-Java `core/` engine, JUnit 5 test suite, and shared 2D JavaFX `ui/` shell.

```text
signpost-solver/
├── AGENTS.md
├── pom.xml
├── README.md
├── data/
│   └── puzzles.txt
├── docs/
│   ├── formats.md
│   ├── plan.md
│   ├── split.md
│   ├── mapping.md
│   ├── backtracking.md
│   ├── branch_and_bound.md
│   └── complexity.md
└── src/
    ├── main/java/com/signpost/
    │   ├── core/
    │   │   ├── Puzzle.java
    │   │   ├── Verifier.java
    │   │   ├── DeadSquareCheck.java
    │   │   ├── Solver.java
    │   │   ├── Result.java
    │   │   ├── StepEvent.java
    │   │   ├── StepListener.java
    │   │   ├── BacktrackingSolver.java
    │   │   ├── BranchAndBoundSolver.java
    │   │   ├── MatchingBound.java
    │   │   └── Main.java
    │   ├── SignpostApp.java
    │   ├── BoardPane.java
    │   └── RacePane.java
    └── test/java/com/signpost/
        └── SolverTest.java
```

### Core Files and Ownership

| File | Responsibility |
|---|---|
| `Puzzle.java` | Game ID parser, `links[][]` graph, `canPlace` (Radhakrishnan) |
| `Verifier.java` | Independent answer checker (Jashwanth) |
| `DeadSquareCheck.java` | Predecessor/successor dead-square scan (Jashwanth) |
| `Solver.java` | Shared interface for Reviews 1, 2, and 3 |
| `Result.java` | Path, solved, nodes, backtracks, prunes, ms, peakMem |
| `StepEvent.java` | PLACE, BACKTRACK, DEAD_SQUARE, PRUNE, SOLVED, UNSOLVABLE |
| `StepListener.java` | Callback interface for UI event recording |
| `BacktrackingSolver.java` | Plain BT + optional dead-square check flag (Hrishabh) |
| `BranchAndBoundSolver.java` | PriorityQueue + parent Node + pruning (Hariharasudhan) |
| `MatchingBound.java` | Standalone Kuhn's bipartite matching UB (Radhakrishnan) |
| `Main.java` | Console runner + 3-way benchmark table (Hrishabh) |
| `SignpostApp.java` | Controls, presets, Game ID input, live counters |
| `BoardPane.java` | 2D grid, arrows, path lines, dead-square flash |
| `RacePane.java` | Side-by-side BT vs. B&B animated replay |
| `SolverTest.java` | JUnit 5 tests (valid, extra givens, unsolvable) |

---

## 3. Core Data Structures

To keep lookups O(1) and avoid object allocation inside recursive loops, the board is flattened from 2D `(row, col)` coordinates into 1D integer IDs from `0` to `n - 1` using:

```java
id = row * cols + col;
```

| Used By | Data Structure | Java Type & Field | Exact Job in the Engine |
|---|---|---|---|
| Both | Adjacency list (2D array) | `int[][] links` | `links[u]` stores all square IDs lying along `u`'s arrow direction. |
| Both | Direction array | `int[] dir` | Stores the arrow direction (0–7 for letters a–h) of each square `u`. |
| Both | Clue lookup array | `int[] clue` | `clue[u]` holds the fixed number on square `u` (or 0 if blank). |
| Both | Reverse clue lookup | `int[] squareOf` | `squareOf[k]` holds the fixed square ID for number `k` (or -1 if unfixed). |
| Both | Visited set | `boolean[] used` | `used[u] == true` when square `u` is already placed in the current path. |
| Backtracking | Path array & call stack | `int[] path` + JVM stack | `path[k]` records which square holds number `k`; recursion stack handles undo. |
| Branch & Bound | Priority queue (min/max heap) | `PriorityQueue<Node> live` | Pops the open state with highest `ub` first (tie-break: larger `length`). |
| Branch & Bound | Parent-linked tree node | `Node(square, length, ub, parent)` | Stores a partial chain in O(1) memory by pointing back to its parent instead of copying `path[]`. |
| Matching Bound | Bipartite matching arrays | `int[] matchedFrom`, `boolean[] visited` | Used by Kuhn's augmenting-path DFS in `MatchingBound.java` to compute max remaining links. |
| Core → UI | Event list & metrics | `List<StepEvent>`, `Result` | Records PLACE, BACKTRACK, DEAD_SQUARE, PRUNE steps plus node, time, and peak-memory counts. |

---

## 4. How the Core Engine Works

The core pipeline flows in one direction with zero UI coupling:

```text
Game ID string
      ↓
Puzzle (Graph + Rules)
      ↓
Solver (BT or B&B)
      ↓
Result + StepEvents
```

### 4.1 Puzzle.java — Parsing, Graph Construction & Verification

- **Game ID Parsing:** Reads `rows` and `cols` before the colon (`n = rows × cols`), accepting an optional `c` after the size (`4x4c:`). Confirm the order with a non-square ID, since the site lists width first. Scanning left to right after the colon, any digits before a letter populate both `clue[u] = k` and `squareOf[k] = u`; the letter (`a–h`) maps to a `(dRow, dCol)` step vector stored in `dir[u]`.

- **Building `links[u]`:** For every square `u` except `squareOf[n]`, walks step-by-step along `(dRow, dCol)` until the board edge. Every square `v` along that ray is added to `links[u]` unless clues already make `u → v` impossible (e.g., `v` holds 1, or both have fixed clues where `clue[v] != clue[u] + 1`).

- **O(1) Move Legality (`canPlace(v, nextNum)`):** Having both `clue[]` and `squareOf[]` validates a candidate move in constant time:

```java
!used[v] &&
(clue[v] == 0 || clue[v] == nextNum) &&
(squareOf[nextNum] == -1 || squareOf[nextNum] == v)
```

- **Independent Verifier (`verify(int[] path)`):** Checks after solving that the path has length `n`, starts at `squareOf[1]`, ends at `squareOf[n]`, visits each square once, respects every clue, and follows each arrow.

### 4.2 BacktrackingSolver.java — DFS, Dead-Square Check

#### Choose → Explore → Undo

- Starts at `(squareOf[1], k = 1)`.
- If `k == n`, returns `true`.
- Otherwise loops over `links[u]` directly (no per-level candidate list), taking each `v` that passes `canPlace(v, k + 1)`.
- Marks `used[v] = true` and `path[k + 1] = v`.
- Recurses to `(v, k + 1)`.
- Unmarks `used[v] = false` on dead ends.

#### Dead-Square Toggle (`useDeadSquareCheck`)

After placing `k + 1` on `v`, scans every still-unused square `w` to confirm:

1. `w` still has at least one possible predecessor (either `v` or another unused square points to `w`).
2. If `w != squareOf[n]`, `w` still has at least one unused successor in `links[w]`.

If any square fails, the move is undone immediately.

### 4.3 BranchAndBoundSolver.java — Best-First Search & Parent-Linked Nodes

- **Optimization Framing:** Searches for the longest valid chain `1, 2, 3, ...` starting at `squareOf[1]`. Tracks `bestLength` and `bestNode` across the search.

- **Heap Priority & Stop Rule:** Pops `curr` from `live` with the highest `ub` (tie-break: larger `length`). If `curr.ub <= bestLength`, no remaining node can beat `bestLength`, so the solver stops cleanly (returning the longest reachable chain on unsolvable boards).

- **State Reconstruction & Branching:** Walks `curr.parent` up to the root in O(n) time to rebuild `used[]`. For each legal neighbor `v` in `links[curr.square]`, creates child with `length = curr.length + 1`, updates `bestLength`, and returns immediately if `child.length == n` (skipping Kuhn's matching on a solved board).

- **Pruning:** Calls `MatchingBound.computeUpperBound(puzzle, used, v, child.length)`. Pushes `child` into `live` only if `child.ub > bestLength`; otherwise increments `pruned` and discards it.

### 4.4 MatchingBound.java — Kuhn's Maximum Bipartite Matching UB

- **Formula:**

```text
UB = length + maxLinks
```

Where `maxLinks` is the maximum number of remaining legal links.

- **Bipartite Graph Model:**
  - Left vertices (senders) are the current chain tip plus every unused square except `squareOf[n]` (at most one outgoing edge each).
  - Right vertices (receivers) are all unused squares (at most one incoming edge each).
  - Edges are legal arrows `a → b`. Edges from the chain tip must also pass `canPlace(b, length + 1)`.

- **Kuhn's Augmenting-Path DFS:**
  - Uses `matchedFrom[b]` and `visited[b]`.
  - For each left vertex `a`, assigns an unmatched neighbor `b` or recursively reassigns `oldA = matchedFrom[b]` to another neighbor.

- **Admissibility Proof:**

Any real chain extension of `t` steps uses `t` edges with at most one outgoing and one incoming edge per square—forming a valid matching.

Because Kuhn's finds the maximum possible matching (even allowing cycles), `maxLinks >= t` always holds, so UB never underestimates and pruning never removes a valid solution.

---

## 5. Shared Contracts & Complexity Guardrails

All solvers implement one shared interface:

```java
Result solve(Puzzle puzzle, StepListener listener, boolean recordEvents);
```

- Set `recordEvents = false` during timing benchmarks in `Main.java` so event allocation does not skew runtime measurements.
- Set `recordEvents = true` when feeding the JavaFX UI replay.
- Use one consistent variable convention everywhere:
  - `n` = total squares
  - `m` = longer side of the board.

### Complexity Comparison

| Metric | Plain BT | BT + Dead-Square | Branch & Bound |
|---|---|---|---|
| Work per node | O(m) | O(nm) | O(n²m) per child |
| Worst-case time | O(mⁿ) | O(mⁿ · nm) | O(mⁿ · n²m) |
| Auxiliary space | O(n) | O(n) | O(m^(n−1)) |
| Total space (with graph) | O(nm) | O(nm) | O(m^(n−1)) |

### Key Viva Guardrails

1. **Branch & Bound Pruning:** Keep `UB <= bestLength` as the pruning condition so it remains a textbook optimization-based Branch & Bound that returns the longest partial chain on unsolvable puzzles, while returning immediately the moment `child.length == n`.

2. **Nodes vs. Time:** Fewer nodes do not always mean lower wall-clock time on 4×4 boards because Kuhn's bipartite matching costs more per node than plain Backtracking; the 3-way benchmark proves this with real millisecond and peak-memory numbers.

---

## 6. 2D UI & Race Mode Specification (Common Shared Layer)

Because no team member is defending UI code in the viva, keep `ui/` as a thin, AI-assisted shared replay layer built once `core/` passes JUnit tests.

**Hard Rule:** `ui/` only calls `Solver.solve(puzzle, listener, true)` and replays the returned `List<StepEvent>` — zero graph or solver logic inside UI files.

(Verify your course's policy on AI-written code before generating the UI layer.)

### UI Components

#### Top Bar

- Game ID text field.
- Preset dropdown:
  - 4×4
  - 5×5
  - 6×6
  - Extra-given
  - Unsolvable
- 3-way solver selector.

#### 2D Board View

- Grid squares showing arrows and bold given clues.
- Solid blue line for the active path.
- Dashed line for the candidate move.
- Orange flash on stranded dead squares.
- Red rewind on backtracks.
- Green highlight upon completion.

#### Playback Controls

- Play / Pause.
- Step (bound to N or Space for viva walkthroughs).
- Speed slider (with a steps-per-tick multiplier for larger boards).
- Solve Instantly.
- Reset.

#### Telemetry Sidebar

- Live counters for:
  - Nodes expanded.
  - Backtracks/prunes.
  - Peak stack/queue size.
  - Runtime (ms).
  - Current UB vs. Best Length for Branch & Bound.

#### Race Mode Rules

- Two boards side-by-side running Backtracking and Branch & Bound simultaneously.
- Advance both panels by equal solver steps per tick (not real-time ms) so the node-count advantage is visually unmistakable.
- Run the live Race Mode demo on 4×4 or 5×5 boards to avoid 14,000+ frame replays.

---

## 7. Pure-Core Four-Member Work Split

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

---

## 8. Four-Day Execution Schedule (31 Dec – 3 Jan; Review on 4 Jan)

| Date | Daily Deliverable | Definition of Done |
|---|---|---|
| **Dec 31** | Hour-1 shared contract kickoff (Jashwanth + Radhakrishnan) + parallel core development (`Puzzle`, `BacktrackingSolver`, `BranchAndBoundSolver`, `MatchingBound`, `DeadSquareCheck`, `Verifier`) | Example 3×3 board solves on console and passes `Verifier.verify()`. |
| **Jan 1** | Complete dead-square integration, Kuhn's UB, pruning, peak memory/ms metrics, event recording, and JUnit 5 `SolverTest.java` | All JUnit 5 tests pass (valid, extra-given, and unsolvable boards). |
| **Jan 2** | Merge all `core/` branches into `main`, run Hrishabh's 3-way benchmark in `Main.java` (`recordEvents = false`), and plug in shared AI-assisted JavaFX `ui/` | Single-solver Step playback and side-by-side Race Mode run smoothly via `./mvnw javafx:run`. |
| **Jan 3** | Finish all four viva `docs/*.md` sheets, cross-review ring (Hrishabh → Hariharasudhan → Radhakrishnan → Jashwanth → Hrishabh), hand-trace BT & B&B on a 4×4 board, and run a 5-minute demo rehearsal | Demo-ready one day ahead of the Jan 4 review, with `Main.java` verified as a terminal fallback. |

---

## 9. Five-Minute Demo Flow & Viva Checklist

Run the entire demonstration live inside the application without slides.

### Five-Minute Demo Flow

1. **Live Input & Mapping (30s):**
   - Paste a 4×4 Game ID (only 1 and 16 given) from Simon Tatham's site.
   - Explain the directed-graph Hamiltonian path mapping.

2. **Backtracking Walkthrough (60s):**
   - Press Step until a dead-square alert flashes on a stranded tile.
   - Step through one backtrack unwinding.

3. **Branch & Bound Walkthrough (60s):**
   - Highlight `UB = placed + max matching` alongside `Best`.
   - Point out a pruned branch where `UB <= bestLength`.

4. **Side-by-Side Race Mode (60s):**
   - Run BT vs. B&B on a 5×5 board at equal steps per tick so evaluators see the live node-count gap.

5. **Benchmarks & Edge Case (60s):**
   - Show the 3-way benchmark table (highlighting why fewer nodes does not always mean faster runtime on 4×4).
   - Load an unsolvable board to demonstrate clean termination.

### Core Viva Questions (All Four Members)

1. Why is Signpost modeled as a Hamiltonian path problem in a directed graph?
2. Where exactly in `BacktrackingSolver` does backtracking occur, and what state is undone?
3. Why can the dead-square check safely reject a partial path without ever discarding a valid solution?
4. How does Branch & Bound's priority-queue exploration order differ from Backtracking's depth-first search?
5. Why is Kuhn's maximum bipartite matching upper bound admissible (never smaller than the remaining legal links)?
6. Why do both algorithms remain exponential in the worst case, and what is the difference between auxiliary space O(n) and total space O(nm)?
7. Why does the 3-way comparison track runtime (ms) and peak queue/stack size alongside node counts?

---

**End of Project Plan**