# GIFit — dev lessons (senior memory)

One generalized line per surprise — a command that failed unexpectedly, a wrong
assumption about the stack, a correction or denial from Darrell. Read at session
start (after CLAUDE.md); append before finishing. Newest last; prune duplicates.

- Android local unit tests compile against android.jar: JDK-only APIs (javax.imageio, java.awt) aren't there. An autopilot "VERIFIED" with "Check: none" proves nothing, so run gradle yourself.
- Headless: `git fetch` over the SSH remote fails. Use `git fetch https://github.com/howarthTech/GIFit.git refs/pull/N/head:...` (gh credential helper).
- Bare `python` resolves to a broken WindowsApps stub, which breaks the commit-msg hook and the wrappers. Prepend `/c/Users/Darrell/AppData/Local/Programs/Python/Python313` to PATH.
- mid_dev.py refuses a `git worktree` (no .git dir); check the branch out in the main repo instead.
- Audit/review docs must never quote secret values (passwords, keys) — reference the file holding them; a secret in an unpushed commit blocks the push and only a history rewrite (not allowed headless) clears it.
- A standing auto-push approval keeps re-issuing on a branch the judge has already refuted. Don't redo the analysis: acknowledge it, add a dated line to the existing Needs Darrell item, and move on.
- An approvals-runner push failure (e.g. SSH publickey) is infra, not a code problem. Headless runs never push, so acknowledge it, ask Darrell to push manually, and send the key issue to Ops.
- A free app's finance tracker can legitimately stay empty: the read_tracker scorecard skips zero/blank amounts, so don't invent $0 rows. Name the real missing cost (e.g. a shared developer fee) for Finance or Darrell instead.
