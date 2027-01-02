# The puzzle (points 1 to 3)

## 1. Rules
Every square has an arrow. Number the squares 1, 2, 3, ..., n so that each number's arrow points towards the square with the next number. The next square can be any distance away along the arrow. Some numbers are given and must stay. 1 and n are always given.

**Example:** `3x3:1cegedgbb9a`

```
      1    2    3               1   2   3
A    1→    ↓    ←           A   1   3   2
B     ↓    ↘    ←           B   6   8   5
C     ↗    ↗    9           C   7   4   9
```

1 is on A1 and points right, so 2 is on A2 or A3. On A2 it leads nowhere, because then nothing can follow A3. On A3 it points left, so 3 goes on A2, and so on: A1, A3, A2, C2, B3, B1, C1, B2, C3.

## 2. Representation
The board is a directed graph, stored as an adjacency list.

| Part | In Signpost |
|---|---|
| Vertex | A square, numbered 0 to n-1 (`row * cols + col`) |
| Edge u -> v | v lies on the line of u's arrow, and the given numbers allow v to follow u |
| `links[u]` | All squares that may follow u |
| `clue[u]` | The given number on u, or 0 |
| `squareOf[k]` | The square where k is given, or -1 |
| `used[u]` | Does u already hold a number in this chain? |

In the example, `links[A1]` = A2, A3 and `links[B2]` = C3.

A solution visits every vertex exactly once, so it is a **Hamiltonian path** from square 1 to square n.

**Why an adjacency list?** An arrow reaches at most m-1 squares (m = the longer side), so the list needs O(nm) space. A matrix needs O(n²).

**Is a square allowed?** `canPlace` answers in O(1): the square is unused, and it either has this number already, or is blank while the number is not given anywhere else.

## 3. Problem specification
| | |
|---|---|
| Input | Board size, the arrow of each square, the given numbers (one Game ID) |
| Output | `path`, where `path[i]` is the square with number i+1. If there is no solution: the longest chain |
| Constraints | Follow the arrows, use each square at most once, keep the given numbers |
| Goal | A chain of length n |

The three algorithms all use this same graph.
