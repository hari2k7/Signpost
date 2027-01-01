# Signpost Trail

Shared instructions for every AI tool used on this project.

Read before changing anything:
- docs/plan.md - the final plan: stack, structure, algorithms, schedule
- docs/split.md - who owns what, and the order of work
- docs/review.md - presentation order, viva questions, checklist
- docs/formats.md - input format and solver steps

Rules:
- Core is pure Java 17+ in src/main/java/com/signpost/core/. No UI code or dependencies there.
- UI is 2D JavaFX 21. It only calls Solver.solve(...) and replays StepEvents. No solver logic in UI.
- Build with Maven (mvnw). No React, Spring Boot, 3D or module-info.java.
- Tests use JUnit 5.
- Change only the current member's files (docs/split.md) unless they ask otherwise.
- Keep core code simple enough to explain in a viva.
- If a shared format or method name changes, update docs/formats.md in the same commit.

Git workflow:
- Docs-only changes (docs/, AGENTS.md, README.md): commit and push straight to main. No branch needed.
- Everything else (features, fixes, refactors, tests, config): use a branch, then a pull request into main. The author merges it; no review needed.
- Before merging: pull main into the branch and check that the build and tests pass.
- Branch names: feat/..., fix/..., refactor/..., test/..., chore/...
- A change that touches both code and docs counts as code and needs a branch.
- Never force push. Pull before pushing.
