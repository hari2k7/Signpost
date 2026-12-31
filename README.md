# Signpost Solver

### Solving Signpost Puzzles Using Backtracking and Branch & Bound

A **Design and Analysis of Algorithms (DAA)** case study exploring two search-based approaches to solving Signpost puzzles through directed graph modelling, optimisation, and performance analysis.

---

## Table of Contents

- [1. Project Overview](#1-project-overview)
- [2. Understanding the Problem](#2-understanding-the-problem)
- [3. Algorithms Implemented](#3-algorithms-implemented)
- [4. Project Architecture](#4-project-architecture)
- [5. Performance Analysis](#5-performance-analysis)
- [6. Technology Stack](#6-technology-stack)
- [7. Building and Running](#7-building-and-running)
- [8. Testing and Validation](#8-testing-and-validation)
- [9. Team Contributions](#9-team-contributions)
- [10. Project Documentation](#10-project-documentation)
- [11. Project Status](#11-project-status)

---

## 1. Project Overview

**Signpost** is a logic puzzle from Simon Tatham's Portable Puzzle Collection. The objective is to arrange numbers sequentially across a grid, following the directional arrows in each square while ensuring that every square is visited exactly once.

This project implements two algorithmic approaches to solve Signpost puzzles:

- **Backtracking:** Uses Depth-First Search (DFS) to systematically explore possible paths, undoing decisions when they lead to dead ends.
- **Branch and Bound:** Uses best-first search with an admissible upper bound to prioritise promising paths and prune branches that cannot improve the current solution.

Both algorithms operate on a shared directed-graph representation of the puzzle, allowing their correctness and performance to be compared under the same conditions. The project also incorporates dead-square detection, bipartite matching-based upper bounds, automated testing, and a JavaFX visualisation interface.

---

## 2. Understanding the Problem

A Signpost board consists of numbered or unnumbered squares, each containing an arrow that indicates the direction in which the next number can appear.

The objective is to construct a sequence:

$$1 \rightarrow 2 \rightarrow 3 \rightarrow \cdots \rightarrow n$$

subject to the following constraints:

1. The sequence must start at the square containing `1`.
2. The sequence must end at the square containing `n`.
3. Every square must be visited exactly once.
4. Consecutive numbers must follow the arrow direction of the preceding square.
5. All pre-existing numbered clues must be respected.

### Graph Representation

The puzzle is modelled as a **directed graph**:

- **Vertices:** Each square represents a vertex.
- **Directed edges:** An edge $u \rightarrow v$ exists if square `v` lies along the arrow direction of square `u`.
- **Fixed clues:** Pre-numbered squares restrict the positions of specific vertices in the sequence.
- **Valid solution:** A Hamiltonian path beginning at vertex `1` and ending at vertex `n`.

Finding a solution therefore becomes a **Hamiltonian path search problem** with additional constraints.

---

## 3. Algorithms Implemented

### 3.1 Backtracking

Backtracking explores the search space using Depth-First Search (DFS), following the fundamental **Choose → Explore → Undo** strategy.

**Algorithm workflow:**

1. Begin at the square containing number `1`.
2. Identify all legal neighbouring squares that can contain the next number.
3. Choose a candidate square and mark it as visited.
4. Recursively explore the resulting partial path.
5. If the candidate leads to a dead end, undo the choice and explore another candidate.
6. Continue until a complete valid path is found or all possibilities have been exhausted.

#### Dead-Square Detection

An optional dead-square check is incorporated to identify impossible partial configurations early. After placing a number, the algorithm examines the remaining unused squares to ensure that:

- Every unused square has at least one possible predecessor.
- Every unused square, except the final destination, has at least one possible successor.

If either condition fails, the current partial path cannot be extended into a valid solution and is abandoned. This optimisation reduces unnecessary exploration while preserving correctness.

### 3.2 Branch and Bound

Branch and Bound uses a best-first search strategy to explore promising partial solutions before less promising ones. Each search node represents a partial path and maintains:

- Current square
- Length of the partial path
- Upper bound (`UB`) on the maximum achievable path length
- Reference to its parent node

A priority queue determines the order in which partial paths are explored.

#### Upper Bound Using Bipartite Matching

The project uses Kuhn's maximum bipartite matching algorithm to estimate the maximum number of additional links that could extend a partial path:

$$UB = \text{Current Length} + \text{Maximum Remaining Links}$$

The matching-based bound is **admissible**: it never underestimates the maximum possible extension of a valid path.

#### Pruning Condition

A branch is discarded when:

$$UB \leq \text{bestLength}$$

This ensures that branches incapable of improving the best solution found so far are not explored further. The algorithm terminates when no remaining search node can improve the current best solution. For unsolvable puzzles, it retains the longest reachable partial chain.

---

## 4. Project Architecture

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
│   ├── branch_and_bound.md
│   └── complexity.md
│
└── src/
    ├── main/
    │   └── java/com/signpost/
    │       ├── core/
    │       │   ├── Puzzle.java
    │       │   ├── Verifier.java
    │       │   ├── DeadSquareCheck.java
    │       │   ├── Solver.java
    │       │   ├── Result.java
    │       │   ├── StepEvent.java
    │       │   ├── StepListener.java
    │       │   ├── BacktrackingSolver.java
    │       │   ├── BranchAndBoundSolver.java
    │       │   ├── MatchingBound.java
    │       │   └── Main.java
    │       │
    │       ├── SignpostApp.java
    │       ├── BoardPane.java
    │       └── RacePane.java
    │
    └── test/
        └── java/com/signpost/
            └── SolverTest.java
