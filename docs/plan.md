# Signpost Trail: project plan

Course: DAA lab review. Team of four. Review 1: 5-9 January 2027.

## 1. Goal
Solve N x N Signpost (Simon Tatham's Portable Puzzle Collection). The same puzzle is used
for all three reviews; the algorithm changes. Review 1 needs Backtracking and Branch & Bound.

| Rubric item | Marks | How we show it |
|---|---|---|
| Mapping | 2 | Section 3 |
| Complexity & Correctness | 2 | Sections 5-7 |
| Demo | 2 | Working solvers on several puzzles |
| Viva | 2 | Everyone explains both algorithms |
| GitHub (individual) | 2 | Regular, verifiable commits by each member |

## 2. Puzzle rules
- Every square except the last has an arrow (8 compass directions).
- Fill numbers 1 to N*N, each once.
- Number k+1 lies anywhere in the arrow direction of k, at any distance.
- 1 and N*N are given; a few other numbers may be given.

## 3. Mapping
Directed graph: each square is a vertex, with an edge u -> v if v lies along u's arrow.
Goal: a Hamiltonian path from number 1 to number N*N.

| Item | In Signpost |
|---|---|
| Inputs | N, arrows, given numbers |
| Output | A number from 1 to N*N for every square |
| State | Current square, its number k, visited set, path |
| Choice | An unvisited square along the arrow to receive k+1 |
| Constraints | Numbers used once; follow arrows; givens fixed |
| Goal | Path of N*N squares |

## 4. Data structures
Squares are numbered 0 to N*N-1, row by row.

| Data | Java structure |
|---|---|
| Arrows | Direction[] (enum) |
| Edges / reverse edges | int[][] successors, int[][] predecessors |
| Given numbers | int[] numberAt, int[] cellOf |
| Visited | BitSet |
| Current path | int[] with a depth counter |
| Branch & Bound frontier | PriorityQueue<Node> |
| BFS | ArrayDeque<Integer> |
| Animation steps | ArrayList<Step> |

Adjacency lists take O(N^3) space; a matrix would take O(N^4).

## 5. Backtracking
    solve(u, k):
        if k == N*N: return true
        C = unvisited squares along arrow(u) that may take k+1
        sort C by fewest onward moves
        for v in C:
            place k+1 on v
            if no_dead_square(v) and solve(v, k+1): return true
            remove k+1 from v        // backtrack
        return false

- May take k+1: a given square must equal k+1; a blank square needs k+1 not given elsewhere.
- Dead-square check: every unvisited square needs a possible predecessor, and all except
  square N*N need a possible successor.
- Reachability check: every unvisited square must be reachable from the current square
  through unvisited squares; otherwise backtrack.
- Speed-up: keep in/out counters per square, updated on each move and restored on undo.

Correctness
- Sound: every move follows an arrow, uses a new square and respects givens.
- Complete: every legal candidate is tried; pruning removes only impossible states.
- Terminates: each call adds one square, so depth is at most N*N.

## 6. Branch & Bound
| Part | Choice |
|---|---|
| Node | Current square, k, visited set, path |
| Branch | One child per legal next square |
| Bound | BFS moves to the next given number m, through unvisited squares; prune if more than m-k |
| Extra pruning | Dead-square and reachability checks |
| Priority | Fewest legal next moves, then larger k |
| Stop | First node with k = N*N |

The bound is safe because no real path can be shorter than the BFS distance.
Open question for faculty: is feasibility-based bounding acceptable with no cost to minimise?

## 7. Complexity
With L = N-1 (most squares one arrow reaches):
- Backtracking worst-case time O((N-1)^(N*N) * N^3), space O(N^3).
- Branch & Bound: exponential time and space, as many partial paths wait in the queue.

Early Python prototype (backtracking calls, to be re-measured in Java):

| Puzzle | Without dead-square check | With it |
|---|---|---|
| 4x4 | 399 | 51 |
| 5x5 | 25,059 | 134 |

Large boards with few givens can take far longer. Demo on 4x4 to 6x6.

## 8. Tech stack
| Layer | Choice |
|---|---|
| Core | Java 17+ |
| API | Spring Boot REST, JSON |
| UI | React with Vite |
| 3D | three.js through React Three Fiber |
| Tests | JUnit 5 |

Solvers only record steps; the UI replays them.

## 9. UI and visualization
Floating stone tiles, wooden signpost arrows, glowing bridges for the path. Long jumps arc
over tiles. Layout: board on the left; controls, counters and search tree on the right.

| Feature | Priority |
|---|---|
| Play mode: drag between squares, legal targets light up | Review 1 |
| Solve animation: bridges grow and collapse on backtrack | Review 1 |
| Step, pause, speed | Review 1 |
| Dead-square alert: tile sinks, turns red, shows reason | Review 1 |
| Race mode: both solvers side by side with counters | Review 1 |
| BFS ripple and search tree | If time allows |
| Visit heatmap | Later review |

Build a flat top view first; add 3D after both solvers work.

## 10. Presentation (no slides)
| Idea | What happens | Helps with |
|---|---|---|
| Lost explorer | Visit every tile once to reach treasure | Mapping |
| Beat the algorithm | Volunteer plays 4x4, then the solver replays it | Demo |
| Two explorers race | Both solvers on twin islands with counters | Complexity |
| Break it live | Evaluator changes N or a given, even to an impossible one | Correctness |
| Human backtracking | Walk a floor grid with a ribbon, rewind at dead ends | Viva |

Order: volunteer challenge, explorer story, one backtrack and one prune, race, evaluator's puzzle.

## 11. Timeline
| Date | Goal |
|---|---|
| 28-29 Dec | Play the puzzle, agree formats and method names, create repositories |
| 30-31 Dec | Parser and flat board; basic backtracking solves 4x4 |
| 1-2 Jan | Pruning and animation; Branch & Bound solves 4x4 and 5x5 |
| 3 Jan | Integrate, race mode, record numbers, teach back |
| 4 Jan | Optional features only if all else works; rehearsal, mock viva |
| 5-9 Jan | Review 1 |

## 12. Demo puzzle and viva
The 4x4 demo puzzle is in formats.md. Then show a 5x5, one with extra givens, one unsolvable.

Everyone must answer:
1. Why is this a Hamiltonian path problem?
2. Where does the code backtrack, and what is undone?
3. Why does the dead-square check never remove a valid solution?
4. How does Branch & Bound explore differently from backtracking?
5. Why is the BFS distance a safe bound?
6. Why is the worst case still exponential?
