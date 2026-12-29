# Split

| Member | Headline topic | Backtracking | Branch and Bound | Demo experiment | Also owns | UI part |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Search engine | DFS recursion and undo | Main loop, node creation, goal test | DFS vs best-first: nodes, memory | Graph model | Board, play mode |
| 2 | Choosing the next move | Legal moves, ordering | Priority function, queue | Ordering on vs off | Checker, tests | Bridges, rewind |
| 3 | Cutting dead ends | Dead-square check, in/out counters | Counters carried in each node | Check on vs off | Parser, REST API | Race mode, queue view, alerts |
| 4 | Looking ahead | Reachability check | BFS lower bound | Look-ahead on vs off | Puzzle generator | Story mode, controls, BFS ripple |

Code review ring: 2 reviews 1, 3 reviews 2, 4 reviews 3, 1 reviews 4.

## Working rules
- Every member writes core Java in both algorithms, plus one UI part.
- The UI is one shared codebase built with AI help.
- Put each piece in its own method or file, so commits show who did what.
- Member 1 pushes empty classes with agreed method names first; others build on them.
- Each solver has on/off switches for ordering, dead-square, reachability and BFS bound.
- Member 1's recursion takes a solution limit, which the generator uses to check uniqueness.
- 3 Jan: each member explains a piece they did not write.
- 4 Jan: each member traces both algorithms by hand on the 4x4 puzzle.
- Commit in small steps from your own account, with clear messages.
- Add a README: what you built, how to run it, how it connects.
- Check the course rule on AI-written code.
- Ask faculty whether one team repo is enough or each member needs their own.
