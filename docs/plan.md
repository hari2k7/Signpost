# Signpost Case Study: Plan (Review 1)

Review: Monday 4 January 2027 (confirm: the rubric sheet says 5-9 January).
Team: Radhakrishnan, Jashwanth, Hrishabh, Hariharasudhan.

## 1. Problem formulation
Puzzle: number the n squares 1 to n so each arrow points towards the next number, at any
distance. 1 and n are given; some others may be.

- Model: directed graph. Vertex = square. Edge u -> v if v is on u's arrow line and the
  givens allow it. A solution is a Hamiltonian path from square 1 to square n.
- Input: board size, arrows, given numbers (one representation for everyone; see formats.md).
- Output: the square of each number, or the longest chain if there is no solution.
- Constraints: follow the arrows, use each square at most once, keep the givens.
- n = number of squares, m = longer side of the board.

3x3 example `3x3:1cegedgbb9a`, solution by row: A = 1 3 2, B = 6 8 5, C = 7 4 9.

## 2. Data structures
| Structure | Use |
|---|---|
| int[][] links | Adjacency list |
| boolean[] used | Visited squares |
| int[] path | Square of each number |
| Recursion stack | Backtracking |
| PriorityQueue<Node> | Highest bound first |
| Node with parent link | Chains share their beginning |
| int[] matchedFrom | Matching for the bound |

## 3. Brute force (comparison only)
Try every order of the other n-2 squares and check the arrows only at the end.

## 4. Backtracking
    extend(u, k):
        best = max(best, k)
        if k == n: return true
        for v in links[u]:
            if v is unused and may hold k+1:
                used[v] = true; path[k+1] = v
                if extend(v, k+1): return true
                used[v] = false          // backtrack
        return false

Dead-square check (switch): every open square must still have a possible previous square,
and every one except the last a possible next square. Otherwise undo at once.
It is safe because in a solution every square has both, except the two ends.

## 5. Branch and Bound
- Objective: MAXIMISE the chain length 1, 2, 3, ... Solved when the length is n.
- Feasible solution: any chain from square 1 that follows arrows and givens.
- Upper bound: UB = squares placed + maximum bipartite matching (Kuhn) of possible links.
- Valid because every real extension is itself a matching, so it is never longer than the
  maximum. It can be too high, since a matching may contain loops or separate pieces.
- Best so far: the longest chain created; updated whenever a child is longer.
- Prune: UB <= best. Priority: highest UB, then longer chain.

    queue = {start chain}; best = 1
    while queue not empty and best < n:
        node = highest UB
        if node.ub <= best: stop
        for each legal next square:
            child = node + square; best = max(best, child.length)
            if child.length == n: return child
            child.ub = child.length + matching(child)
            if child.ub > best: add child to queue
    return best chain

## 6. State-space trees (3x3)
Backtracking (20 nodes, in creation order): A1=1; A2=2; B2=3 dead end; C2=3; B3=4;
B2=5 dead end; B1=5; C1=6; B2=7 dead end; A3=7 dead end; A3=2; A2=3; B2=4 dead end; C2=4;
B3=5; B2=6 dead end; B1=6; C1=7; B2=8; C3=9 solved.
Node "B2=3" is dead: B2 points only to C3, fixed as 9.
With the dead-square check, 2 on A2 is rejected at once (A3 could never be left).

Branch and Bound (12 nodes):
| Node | Number | Square | UB | Status |
|---|---|---|---|---|
| 1 | 1 | A1 | 9 | Opened |
| 2 | 2 | A2 | 8 | Pruned by bound |
| 3 | 2 | A3 | 9 | Opened |
| 4 | 3 | A2 | 9 | Opened |
| 5 | 4 | B2 | 7 | Dead end (only C3, fixed as 9) and pruned |
| 6 | 4 | C2 | 9 | Opened |
| 7 | 5 | B3 | 9 | Opened |
| 8 | 6 | B2 | 7 | Dead end (only C3, fixed as 9) and pruned |
| 9 | 6 | B1 | 9 | Opened |
| 10 | 7 | C1 | 9 | Opened |
| 11 | 8 | B2 | 9 | Opened |
| 12 | 9 | C3 | 9 | Solved |

## 7. Complexity (worst case)
| | Brute force | Backtracking | + Dead-square | Branch and Bound |
|---|---|---|---|---|
| Nodes | grows like (n-2)! | O((m-1)^(n-1)) | O((m-1)^(n-1)) | O((m-1)^(n-1)) |
| Time | O((n-2)! * nm) | O(m^n) | O(m^n * n) | O(m^n * n^2) |
| Space | O(n) | O(n) | O(n) | O(m^(n-1)) |

Space excludes the graph, which is O(nm). All are exponential or worse.
Hamiltonian path in a general directed graph is NP-complete.

## 8. Experiments
- Sizes: 3x2, 4x2, 3x3, 5x2, 4x3, 4x4, 5x5, 6x6, 7x7 (brute force up to 12 squares: 3x2 to 4x3).
- 10 website puzzles per size (90 total), plus 21 boards with no solution.
- Record nodes and time; take the fastest of 20 runs after warm-up; same laptop.
- Point 7: brute force vs plain Backtracking, same goal.
- Point 13: Backtracking WITHOUT the dead-square check vs Branch and Bound. Both keep the
  longest chain, so they solve the same optimisation problem. The dead-square check throws
  away long chains that cannot fill the board, so it is excluded here.
- Graphs go in results/. Use only numbers measured by our own code.
- Expected: Branch and Bound visits fewer nodes on larger boards but costs more per node,
  so it is not always faster. Confirm this from our results before saying it.

## 9. Stack
Java 17+, core in src/main/java/com/signpost/core/. JavaFX 21 (2D) window that only replays
solver events. Maven wrapper. JUnit 5.

| To do | Ubuntu | Windows |
|---|---|---|
| Window | ./mvnw javafx:run | .\mvnw.cmd javafx:run |
| Trees, graphs, table | ./mvnw compile exec:java | .\mvnw.cmd compile exec:java |
| Tests | ./mvnw test | .\mvnw.cmd test |

## 10. References
1. A. Levitin, Introduction to the Design and Analysis of Algorithms, 3rd ed.:
   exhaustive search (pp. 115, 423), backtracking / Hamiltonian circuit (pp. 424-427),
   branch and bound (pp. 432-433), maximum matching (pp. 372-378).
2. T. H. Cormen et al. (CLRS), Introduction to Algorithms, 4th ed.:
   maximum bipartite matching (from p. 705).
3. M. T. Goodrich and R. Tamassia, Data Structures and Algorithms in Java:
   branch and bound with a priority queue (pp. 632-637).
4. Simon Tatham's Portable Puzzle Collection: https://www.chiark.greenend.org.uk/~sgtatham/puzzles/js/signpost.html
