# Formats (proposed: agree as a team before coding)

Input: N, then N rows of arrows (N NE E SE S SW W NW, - for the last square),
then N rows of given numbers (0 = blank).

Solver step (JSON): {"type": "place|backtrack|prune|expand", "cell": 0, "number": 1, "reason": ""}

## Example: 4x4 demo puzzle (one solution)
    4
    S  E  E  S
    SE SE NW W
    E  SW NW W
    E  NE N  -
    1  0  0  0
    0  0  0  0
    0  0  0  0
    0  0  0  16

Solution:

    1  10 11 12
    7  15 9  6
    2  3  14 13
    4  5  8  16

## Step fields
- type: place, backtrack, prune or expand
- cell: 0 to N*N-1, row by row
- number: the number placed, removed or rejected
- reason: why a branch was pruned (empty otherwise)
