# Signpost Trail

Shared instructions for every AI tool used on this project.

Read before changing anything:
- docs/plan.md - goal, stack and graph model
- docs/split.md - who owns what
- docs/formats.md - input format and solver steps

Rules:
- Core is Java (17 or later). UI is React with three.js. API is Spring Boot.
- Change only the current member's part unless they ask otherwise.
- Keep core code simple enough to explain in a viva.
- If a shared format or method name changes, update docs/formats.md in the same commit.

Git workflow:
- Docs-only changes (docs/, AGENTS.md, README.md): commit and push straight to main. No branch needed.
- Everything else (features, fixes, refactors, tests, config): use a branch, then a pull request into main.
- Branch names: feat/..., fix/..., refactor/..., test/..., chore/...
- A change that touches both code and docs counts as code and needs a branch.
- Never force push. Pull before pushing.
