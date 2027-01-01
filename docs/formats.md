# Formats

## Input: Game ID
    <width>[x<height>][c]:<cells, row by row>
Each cell is an optional given number followed by one arrow letter:
a=N b=NE c=E d=SE e=S f=SW g=W h=NW. The arrow of the last number's square is ignored.

Examples (one solution each):
    3x3:1cegedgbb9a
    4x4:1ecceddhgcfhgcba16a

## Step events
Types: PLACE, DEAD_SQUARE, BACKTRACK, EXPAND, PRUNE, SOLVED, UNSOLVABLE.
Fields (StepEvent record): type, chain (int[]), square (0 to n-1, or -1), ub (B&B, or 0), best, nodes, cuts, waiting.
