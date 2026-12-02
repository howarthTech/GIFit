# GIFit — Status

## Status
live — https://play.google.com/store/apps/details?id=com.gifit.app

Verify: ./gradlew.bat :app:testDebugUnitTest

## Recently shipped
- **Product stats + finance tracker check (2026-12-02, T20 handoff).** Added
  `scripts/product-stats.py`. It reads the Play Console stats exports (read-only, counts only)
  and rewrites `_Company\status\product-stats\GIFit.json`. First real run: 109 active installs,
  106 installs in the last 30 days, and a 5.0 Play rating. A Windows scheduled task
  ("HTS GIFit product-stats", Mondays 07:05) re-runs it every week. To run it by hand:
  `py -3.11 scripts/product-stats.py`. Play bucket access works now, so the old 403 item is closed.
  Finance tracker (`play-apps-tracker.xlsx`): **no GIFit rows were added, on purpose.** GIFit is
  free, with no ads, purchases or backend, so it has no income and no costs of its own. Its only
  cost is the $25 Play developer fee. That fee is account-wide, already a line in
  `shared-costs.xlsx` (key `play`), and has no amount or date recorded. The "tracker empty"
  gap will stay until that fee is booked (see Needs Darrell).
  DELEGATION: mid — new single script with a precise spec, modeled on LazrChess's script.
  VERIFIED: ./gradlew.bat :app:testDebugUnitTest — BUILD SUCCESSFUL in 13s
- **First automated tests (2026-11-24, T11 handoff).** The autopilot's PR #1 ("No automated
  tests") failed twice to re-open and got stuck. Its round-trip test imported `javax.imageio`,
  which isn't available to Android unit tests, so it never compiled under Gradle even though
  the PR said "VERIFIED". Replaced it with an LZW decoder written inside the test and dropped
  the fallback script that scraped the Gradle cache. 5 JUnit tests now cover `GifWriter` and
  `LzwEncoder`. Merged into `main` locally; pushing `main` marks PR #1 merged.
  DELEGATION: mid — test-only rewrite with a clear spec, too much for the 7B.
  VERIFIED: ./gradlew.bat :app:testDebugUnitTest — BUILD SUCCESSFUL in 21s (tests=5 failures=0)
- **1.2 (versionCode 4) uploaded to Production** (2026-07-28): added a **"Start New GIF"**
  action to the post-generation screen — finishing a GIF previously left no way to begin a
  fresh one short of deleting each frame by hand. Clears the output, frames, photo list,
  overlay text and undo history, then returns Home; confirms first if the GIF is unsaved.
  Output preferences (resolution/quality/dithering/transition/delay) intentionally persist.
  Verified on-device. Signed AAB: `dist/GIFit-release-v1.2-vc4.aab`.
- **LIVE ON GOOGLE PLAY (2026-07-28)** — 1.1 (versionCode 3) passed production review and is
  publicly rolled out. Listing verified resolving (HTTP 200). First public release: includes
  the stale-frames fix, 16 overlay fonts, WYSIWYG outline text, and the in-app version label.
- **Portfolio pack dropped** (2026-07-12) at
  `Howarth Tech Solutions\_Company\marketing\portfolio-inbox\gifit\` — pack.md (Overview /
  Key features / Technical highlights / What it demonstrates), 2880×1620 hero, OG image,
  512 icon, 4 raw phone screenshots. Marked `Status: draft`; flip to `ready` + drop the
  draft note in pack.md once the Play listing is live.
- **1.1 (versionCode 3)** (2026-07-12): overlay fonts expanded 4 → 16 device system font
  families (casual, cursive, small caps, typewriter, weights, italics — all offline); removed
  the translucent background chip behind preview text and replaced it with the same
  outline-over-fill the encoder bakes, so the preview is now pixel-faithful WYSIWYG. Signed
  AAB at `dist/GIFit-release-v1.1-vc3.aab` — upload this into the Play Console Production
  draft ("Untitled release") and Start rollout. Note: the earlier 1.0.1 (vc2) production
  submission never actually went out — the draft was created without a bundle and was never
  sent for review; vc3 supersedes it.
- **1.0.1 (versionCode 2) — fixed stale-frames bug** (2026-07-12): starting a new GIF after
  clearing images kept showing the previous project's frames in preview (activity-scoped
  PreviewViewModel + an `if (frames.isEmpty())` reload guard). Fixed the reload trigger, cleared
  prior frames/generated GIF on load, and clamped the preview index. Verified on-device. Signed
  AAB built (`GIFit-release-v1.0.1-vc2.aab`). This is the bundle to publish — not the vc1 one.
- **Published to Google Play Closed Testing (Alpha) on 2026-07-09** — signed AAB
  (versionCode 1, 1.0), store listing, content rating, and Data Safety all accepted by review.
- Reconciled a month-long divergence between `main` and an abandoned `master` branch (both had
  independently built overlay-text systems and independent "remove dead service / sign release"
  cleanups). Kept `main` — the more mature line — as the base, ported forward `master`'s clean,
  non-overlapping wins (new app icon, keyboard fix, build-output redirect, 10s delay sliders).
  See `.claude/plan.md` for the full reconciliation notes.
- Confirmed `main` already had the dead-service/permission cleanup and a release signing config;
  added `isShrinkResources = true` on top of the existing R8 minification.
- Added `OutOfMemoryError` handling around image loading and GIF generation in
  `PreviewViewModel`, with a user-facing message suggesting fewer frames / lower resolution,
  instead of a hard crash on large batches.
- Added `strings.xml` (`app_name`) and pointed the manifest label at it instead of a hardcoded
  string.
- Drafted `PRIVACY_POLICY.md` and a styled `docs/privacy-policy.html` for GitHub Pages hosting.
- Release keystore (`gifit-release.jks`, repo root, gitignored) generated, backed up externally,
  and verified against a real signed `assembleRelease` build.
- Published the privacy policy: GitHub Pages enabled on `main` serving `/docs`, live at
  https://howarthtech.github.io/GIFit/privacy-policy.html

## Next
- Push `main` (`dd548b9`, holds the T11 tests); that marks PR #1 merged on GitHub. The
  keystore-password blocker is **resolved**: the unpushed work was squashed into `dd548b9`
  with the password already redacted, and the pre-push judge said VERIFIED (2026-12-01 14:39).
  **Now blocked only on the runner's GitHub SSH key** (see Needs Darrell).
- 2026-12-01 (headless): approval 14:22 acknowledged. The runner's push failed with
  `Permission denied (publickey)`, and I reproduced that with `ssh -T git@github.com`.
  Headless rules forbid `git push`, so I did not retry it. No code changed.
  VERIFIED: ./gradlew.bat :app:testDebugUnitTest — BUILD SUCCESSFUL in 1s
- Monitor first public installs/ratings in Play Console; respond to any user reviews.
- Confirm the stale-frames-bug tester gets 1.1 via the Alpha track and re-verifies the fix.
- Marketing to add the now-live Play Store link to portfolio-gifit.html (comms sent 2026-07-28).
- Feature roadmap (loop count selector, speed presets, sticker overlays, etc.) is tracked in
  `.claude/plan.md`.

## Needs Darrell
- **Push approved and checked, but the automatic push can't sign in to GitHub (2026-12-01).**
  The password problem is fixed, since the work was squashed into one clean commit, and the
  pre-push check passed. The runner's push still failed because GitHub rejected this PC's SSH
  key (`Permission denied (publickey)`). **What you need to do:** push it yourself once, which
  takes about 1 minute: open a terminal in the GIFit folder and run `git push origin main`.
  Fetching over HTTPS with the `gh` login works, so `git push https://github.com/howarthTech/GIFit.git main`
  should work too if SSH fails for you. I've also asked Ops to fix the runner's SSH key so
  later auto-pushes go through.
  The pre-squash originals are kept locally on `backup/pre-squash-2026-12-01`. Don't push that
  branch, because it still contains the password.
  Separately, the password has been sitting in Google Drive in plain text (audit F02). Whether
  to rotate the upload key in Play Console is your call. Moving the keystore out of Drive is
  still open.
- **Did HTS pay the $25 Google Play developer fee, and when? (2026-12-02)** GIFit makes no money
  and has no costs of its own, so the only real number for its finance tracker is that one-time
  fee. It's listed in the shared costs sheet with no amount or date. **What you need to do:**
  tell Finance the date and amount, or that you paid it personally (about 1 minute). Finance then
  books it on the shared line, and the "tracker empty" note on the scorecard goes away.
  (The Play installs access problem from before is fixed. Stats now read fine.)

## Notes
- No backend, no network permissions, no analytics/ads SDKs — nothing to configure server-side.
- App is not yet hosted anywhere (it's a local APK/AAB, not a VPS-hosted product) — no Ops/infra
  note needed for this round of changes.
