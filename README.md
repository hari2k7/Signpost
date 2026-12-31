\# Signpost Solver



\### Solving Signpost Puzzles Using Backtracking and Branch \& Bound



A Design and Analysis of Algorithms (DAA) case study exploring two search-based approaches to solving Signpost puzzles through directed graph modelling, optimisation and performance analysis.



\---



\## 1. Project Overview



\*\*Signpost\*\* is a logic puzzle from Simon Tatham's Portable Puzzle Collection. The objective is to arrange numbers sequentially across a grid, following the directional arrows in each square while ensuring that every square is visited exactly once.



This project implements two algorithmic approaches to solve Signpost puzzles:



\- \*\*Backtracking:\*\* Uses Depth-First Search (DFS) to systematically explore possible paths, undoing decisions when they lead to dead ends.

\- \*\*Branch and Bound:\*\* Uses best-first search with an admissible upper bound to prioritise promising paths and prune branches that cannot improve the current solution.



Both algorithms operate on a shared directed-graph representation of the puzzle, allowing their correctness and performance to be compared under the same conditions.



The project also incorporates dead-square detection, bipartite matching-based upper bounds, automated testing and a JavaFX visualisation interface.



\## 2. Understanding the Problem



A Signpost board consists of numbered or unnumbered squares, each containing an arrow that indicates the direction in which the next number can appear.



The objective is to construct a sequence:



\\\[

1 \\rightarrow 2 \\rightarrow 3 \\rightarrow \\cdots \\rightarrow n

\\]



subject to the following constraints:



1\. The sequence must start at the square containing `1`.

2\. The sequence must end at the square containing `n`.

3\. Every square must be visited exactly once.

4\. Consecutive numbers must follow the arrow direction of the preceding square.

5\. All pre-existing numbered clues must be respected.



\### Graph Representation



The puzzle is modelled as a \*\*directed graph\*\*:



\- \*\*Vertices:\*\* Each square represents a vertex.

\- \*\*Directed edges:\*\* An edge \\(u \\rightarrow v\\) exists if square `v` lies along the arrow direction of square `u`.

\- \*\*Fixed clues:\*\* Pre-numbered squares restrict the positions of specific vertices in the sequence.

\- \*\*Valid solution:\*\* A Hamiltonian path beginning at vertex `1` and ending at vertex `n`.



Finding a solution therefore becomes a Hamiltonian path search problem with additional constraints.



\## 3. Algorithms Implemented



\### 3.1 Backtracking



Backtracking explores the search space using Depth-First Search (DFS).



It follows the fundamental \*\*Choose → Explore → Undo\*\* strategy.



\*\*Algorithm workflow:\*\*



1\. Begin at the square containing number `1`.

2\. Identify all legal neighbouring squares that can contain the next number.

3\. Choose a candidate square and mark it as visited.

4\. Recursively explore the resulting partial path.

5\. If the candidate leads to a dead end, undo the choice and explore another candidate.

6\. Continue until a complete valid path is found or all possibilities have been exhausted.



\*\*Dead-Square Detection\*\*



An optional dead-square check is incorporated to identify impossible partial configurations early.



After placing a number, the algorithm examines the remaining unused squares to ensure that:



\- Every unused square has at least one possible predecessor.

\- Every unused square, except the final destination, has at least one possible successor.



If either condition fails, the current partial path cannot be extended into a valid solution and is abandoned.



This optimisation reduces unnecessary exploration while preserving correctness.



\### 3.2 Branch and Bound



Branch and Bound uses a best-first search strategy to explore promising partial solutions before less promising ones.



Each search node represents a partial path and maintains:



\- Current square.

\- Length of the partial path.

\- Upper bound (`UB`) on the maximum achievable path length.

\- Reference to its parent node.



A priority queue determines the order in which partial paths are explored.



\*\*Upper Bound Using Bipartite Matching\*\*



The project uses Kuhn's maximum bipartite matching algorithm to estimate the maximum number of additional links that could extend a partial path.



The upper bound is calculated as:



\\\[

UB = \\text{Current Length} + \\text{Maximum Remaining Links}

\\]



The matching-based bound is admissible: it never underestimates the maximum possible extension of a valid path.



\*\*Pruning Condition\*\*



A branch is discarded when:



\\\[

UB \\leq \\text{bestLength}

\\]



This ensures that branches incapable of improving the best solution found so far are not explored further.



The algorithm terminates when no remaining search node can improve the current best solution.



For unsolvable puzzles, it retains the longest reachable partial chain.



\## 4. Project Architecture



The project follows a layered architecture that separates algorithm implementation from graphical visualisation.



```text

Signpost/

│

├── AGENTS.md

├── README.md

├── pom.xml

│

├── data/

│   └── puzzles.txt

│

├── docs/

│   ├── formats.md

│   ├── plan.md

│   ├── split.md

│   ├── mapping.md

│   ├── backtracking.md

│   ├── branch\_and\_bound.md

│   └── complexity.md

│

└── src/

&#x20;   ├── main/

&#x20;   │   └── java/com/signpost/

&#x20;   │       ├── core/

&#x20;   │       │   ├── Puzzle.java

&#x20;   │       │   ├── Verifier.java

&#x20;   │       │   ├── DeadSquareCheck.java

&#x20;   │       │   ├── Solver.java

&#x20;   │       │   ├── Result.java

&#x20;   │       │   ├── StepEvent.java

&#x20;   │       │   ├── StepListener.java

&#x20;   │       │   ├── BacktrackingSolver.java

&#x20;   │       │   ├── BranchAndBoundSolver.java

&#x20;   │       │   ├── MatchingBound.java

&#x20;   │       │   └── Main.java

&#x20;   │       │

&#x20;   │       ├── SignpostApp.java

&#x20;   │       ├── BoardPane.java

&#x20;   │       └── RacePane.java

&#x20;   │

&#x20;   └── test/

&#x20;       └── java/com/signpost/

&#x20;           └── SolverTest.java

```



\*The structure above represents the planned project organisation. Files will be added as development progresses.\*



\### Core Engine



The `core/` package contains all algorithmic logic, graph representation, verification, performance metrics and solver event recording.



It has no JavaFX dependencies, ensuring that the algorithms can be independently tested and executed.



\### Visualisation Layer



The JavaFX interface provides a graphical representation of the puzzle and replays events generated by the core engine.



It supports:



\- Interactive puzzle input and predefined puzzle configurations.

\- Step-by-step solver execution.

\- Visual representation of the active path and backtracking.

\- Branch and Bound pruning visualisation.

\- Side-by-side comparison of Backtracking and Branch and Bound.

\- Live solver statistics.



The interface acts only as a visualisation layer and does not contain algorithmic or graph-solving logic.



\## 5. Performance Analysis



An important objective of this project is to compare the effectiveness of different search strategies.



Three configurations are evaluated:



1\. Plain Backtracking.

2\. Backtracking with Dead-Square Detection.

3\. Branch and Bound with Matching-Based Upper Bound.



The following metrics are recorded:



| Metric | Description |

|---|---|

| Nodes explored | Number of search states expanded |

| Backtracks | Number of unsuccessful DFS decisions undone |

| Pruned nodes | Number of branches discarded |

| Execution time | Time taken to execute the algorithm |

| Peak memory | Maximum memory usage during execution |



\### Complexity Comparison



Let:



\- \\(n\\) = total number of squares.

\- \\(m\\) = length of the longer side of the board.



The planned complexity bounds are:



| Metric | Plain BT | BT + Dead-Square | Branch \& Bound |

|---|---|---|---|

| Work per node | \\(O(m)\\) | \\(O(nm)\\) | \\(O(n^2m)\\) per child |

| Worst-case time | \\(O(m^n)\\) | \\(O(m^n \\cdot nm)\\) | \\(O(m^n \\cdot n^2m)\\) |

| Auxiliary space | \\(O(n)\\) | \\(O(n)\\) | \\(O(m^{n-1})\\) |

| Total space | \\(O(nm)\\) | \\(O(nm)\\) | \\(O(m^{n-1})\\) |



These are theoretical worst-case bounds based on the project plan. Actual performance will be evaluated experimentally.



\*\*Important observation:\*\* Exploring fewer nodes does not necessarily mean an algorithm will execute faster. Branch and Bound performs additional bipartite matching computations during node expansion, which introduces computational overhead.



The experimental comparison investigates this trade-off.



\## 6. Technology Stack



| Technology | Purpose |

|---|---|

| Java 17+ | Core algorithm implementation |

| JavaFX 21 | 2D graphical interface |

| Maven | Build and dependency management |

| JUnit 5 | Automated testing |

| Git \& GitHub | Version control and collaboration |



\## 7. Building and Running



The project uses Maven with the JavaFX Maven plugin.



Once the build configuration and application implementation are integrated, the graphical application can be launched using:



\*\*Linux / macOS\*\*



```bash

./mvnw javafx:run

```



\*\*Windows\*\*



```powershell

.\\mvnw.cmd javafx:run

```



The console-based runner also provides an interface for executing the solvers and comparing their performance independently of the graphical interface.



\## 8. Testing and Validation



The project uses JUnit 5 to validate solver correctness across different puzzle configurations.



The planned test cases include:



\- Standard solvable puzzles.

\- Puzzles with additional fixed-number clues.

\- Unsolvable puzzle configurations.

\- Edge cases involving restricted movement and dead ends.



An independent verifier checks the resulting path for:



\- Correct path length.

\- Correct starting and ending squares.

\- Unique visitation of every square.

\- Compliance with all fixed-number clues.

\- Valid directional transitions between consecutive squares.



This independent verification helps ensure that solver output is correct rather than relying solely on the algorithms' internal termination conditions.



\## 9. Team Contributions



The project is developed collaboratively, with each member responsible for a distinct part of the core engine.



| Member | Responsibilities |

|---|---|

| \*\*Hrishabh\*\* | Backtracking solver, dead-square integration, benchmarking runner, results comparison and Backtracking documentation. |

| \*\*Hariharasudhan\*\* | Branch and Bound solver, priority-queue search, parent-linked nodes and matching-based pruning integration. |

| \*\*Radhakrishnan\*\* | Puzzle parsing, directed-graph construction, move legality and Kuhn's matching-based upper bound. |

| \*\*Jashwanth\*\* | Dead-square checking, independent solution verification, shared solver contracts and automated testing. |



Each member maintains individual ownership of their assigned core modules, with changes integrated into the shared project through Git.



\## 10. Project Documentation



Additional technical documentation is maintained in the `docs/` directory.



| Document | Description |

|---|---|

| `formats.md` | Game ID and puzzle data format |

| `plan.md` | Overall project design and implementation plan |

| `split.md` | Team responsibilities and development workflow |

| `mapping.md` | Directed-graph modelling of Signpost |

| `backtracking.md` | Backtracking algorithm and dead-square integration |

| `branch\_and\_bound.md` | Best-first search, upper bounds and pruning |

| `complexity.md` | Complexity analysis and performance comparison |



\## 11. Project Status



\*\*Development in progress.\*\*



The project is being developed in stages, beginning with the shared graph representation and core solving algorithms, followed by testing, performance evaluation and graphical integration.



Benchmark results and implementation details will be documented as the corresponding components are completed.



\---



\*\*Course:\*\* Design and Analysis of Algorithms  

\*\*Project:\*\* Signpost Solver  

\*\*Approach:\*\* Backtracking and Branch \& Bound  

\*\*Language:\*\* Java 17+

