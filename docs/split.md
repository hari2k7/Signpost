# Split and schedule

| Member | Algorithm | Files | Docs page | Points |
|---|---|---|---|---|
| Radhakrishnan | Kuhn's matching bound | MatchingBound, Puzzle, puzzles.txt, BoardPane, RacePane | puzzle.md, upper_bound.md | 1, 2, 3, 9 |
| Jashwanth | Brute force | BruteForceSolver, Verifier, Experiment, SolverTest | brute_force.md, comparison.md | 7, 13 |
| Hrishabh | Backtracking | BacktrackingSolver, DeadSquareCheck, Solver, Result, StepEvent, StepListener, TreePane, Main | backtracking.md | 4, 5, 6 |
| Hariharasudhan | Branch and Bound | BranchAndBoundSolver, Charts, SignpostApp, Launcher, pom.xml, .gitignore, mvnw | branch_and_bound.md | 8, 10, 11, 12 |

Everyone must understand both Backtracking and Branch and Bound. Hariharasudhan also
learns the bound, since his algorithm uses it.

## Order (steps with the same number run together; others wait for the previous merge)
| Day | Step | Member | Branch |
|---|---|---|---|
| Fri 1 | 1 | Hariharasudhan | main (project setup) |
| Fri 1 | 2 | Radhakrishnan | feat/puzzle-graph |
| Fri 1 | 3 | Hariharasudhan | feat/charts |
| Fri 1 | 3 | Hrishabh | feat/contracts |
| Fri 1 | 4 | Jashwanth | feat/brute-force |
| Sat 2 | 5 | Radhakrishnan | feat/upper-bound |
| Sat 2 | 5 | Hrishabh | feat/backtracking |
| Sat 2 | 6 | Hariharasudhan | feat/branch-and-bound |
| Sat 2 | 7 | Hrishabh | feat/state-space-tree |
| Sat 2 | 7 | Jashwanth | feat/experiment |
| Sat 2 | 8 | Hrishabh | feat/console |
| Sun 3 | 9 | Jashwanth | test/solvers |
| Sun 3 | 9 | Radhakrishnan | feat/board-view |
| Sun 3 | 10 | Hariharasudhan | feat/window |
| Sun 3 | 11 | Jashwanth | feat/results |
| Sun 3 | 12 | Each member | own docs page |

No code review is required: each member merges their own pull request.
Sunday evening: each member explains their part to the others and does one timed practice.
