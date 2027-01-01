# Review day

## Presentation order
1. Radhakrishnan: puzzle, 3x3 example, graph, inputs, outputs, constraints (1-3)
2. Hrishabh: pseudocode, tree, dead ends, demo, time graph (4-6)
3. Jashwanth: brute force vs Backtracking graphs (7)
4. Hariharasudhan: objective and pseudocode (8, 10)
5. Radhakrishnan: upper bound, 8 for A2 and 9 for A3 (9)
6. Hariharasudhan: tree, pruning, demo, growth graph (11, 12)
7. Jashwanth: race view, Branch and Bound vs Backtracking, tests (13)
8. Everyone: own GitHub commits

## Viva questions
Radhakrishnan
- Why a graph? The puzzle becomes a Hamiltonian path; arrows are worked out once.
- Why an adjacency list? O(nm) against O(n^2) for a matrix.
- What does Kuhn do when a square is taken? Asks its owner to move to another.
- Why can the bound be too high? A matching may contain loops or separate pieces.

Jashwanth
- How does brute force work? Writes every order and checks arrows at the end.
- How many orders? At most (n-2)!; 5,040 on 3x3.
- Why is fewer nodes not always faster? Matching costs O(n^2 m) per child, Backtracking O(m).
- Why the fastest of 20 runs? Java warm-up and other programs disturb timing.

Hrishabh
- Where does it backtrack? After the recursive call fails, used[v] becomes false.
- Why is path not reset? The next choice overwrites it.
- Why is the dead-square check safe? Every square in a solution has a previous and next one,
  except the ends.

Hariharasudhan
- Why maximise? A longer chain is closer to a solution; length n solves it.
- When do you prune? When UB is not higher than the best chain.
- Why parent links? Chains share their beginning, so each node stores one square.

Anyone
- Does pruning change the worst case? No, it is still exponential.
- How did you write the code? Answer truthfully, including AI use.

## Checklist
- [ ] Faculty knows AI was used
- [ ] All work merged; GitHub shows all four names
- [ ] Results from our own laptop, and the text agrees with them
- [ ] Pictures show on GitHub
- [ ] Window opens on the demo laptop without internet
- [ ] Each person can draw a tree by hand
- [ ] Each person has read their own code line by line
- [x] Textbook page numbers checked
