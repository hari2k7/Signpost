# Split

| Member | Backtracking | Branch and Bound | Also owns | UI part |
| --- | --- | --- | --- | --- |
| 1 | DFS recursion and undo | Node class, branching | Graph model | 3D board, play mode |
| 2 | Legal moves, ordering | Priority function, queue | Solution checker | Bridges, rewind, alerts |
| 3 | Dead-square pruning | BFS lower bound | Input parser, REST API | Race mode, queue view, BFS ripple |
| 4 | Solution counting | Main loop, goal test, statistics | Generator, comparison tests | Story mode, controls, counters |

Code review ring: 2 reviews 1, 3 reviews 2, 4 reviews 3, 1 reviews 4.

## Working rules
- Every member writes core Java in both algorithms, plus one UI part.
- The UI is one shared codebase built with AI help.
- Put each piece in its own method or file, so commits show who did what.
- Member 1 pushes empty classes with agreed method names first; others build on them.
- Member 4 presents solution counting together with the generator that uses it.
- 3 Jan: each member explains a piece they did not write.
- 4 Jan: each member traces both algorithms by hand on the 4x4 puzzle.
- Commit in small steps from your own account, with clear messages.
- Add a README: what you built, how to run it, how it connects.
- Check the course rule on AI-written code.
- Ask faculty whether one team repo is enough or each member needs their own.
