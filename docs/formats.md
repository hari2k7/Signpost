# Formats

## Input: Game ID
    <size>[c]:<cells, row by row>
Each cell is an optional given number followed by one arrow letter:
a=N b=NE c=E d=SE e=S f=SW g=W h=NW. The arrow of the last number's square is ignored.

Examples (one solution each):
    3x3:1cegedgbb9a
    4x4:1ecceddhgcfhgcba16a

## Step events
Types: PLACE, BACKTRACK, DEAD_SQUARE, PRUNE, SOLVED, UNSOLVABLE.
Proposed fields (agree on day 1): type, square (0 to n-1), number, ub and best (B&B only).
