# GIFit — Status

## Status
live — https://play.google.com/store/apps/details?id=com.gifit.app

Verify: ./gradlew.bat :app:testDebugUnitTest

## Recently shipped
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
- Push `main` (holds the T11 test commits); that marks PR #1 merged on GitHub. **BLOCKED**
  until `f7bfc8d` is rewritten without the keystore password (see Needs Darrell).
- 2026-11-30 (headless): redacted the keystore password from `audit-2026-10.md` and
  gitignored `.kotlin/`, the untracked Kotlin daemon cache that had failed the last
  post-run check. No code changed, so no DELEGATION line.
  VERIFIED: ./gradlew.bat :app:testDebugUnitTest — BUILD SUCCESSFUL in 15s (32 tasks up-to-date)
  TWINS: searched the keystore password value across tracked files, docs and history — 0 other sites (history: only f7bfc8d)
- Monitor first public installs/ratings in Play Console; respond to any user reviews.
- Confirm the stale-frames-bug tester gets 1.1 via the Alpha track and re-verifies the fix.
- Marketing to add the now-live Play Store link to portfolio-gifit.html (comms sent 2026-07-28).
- Feature roadmap (loop count selector, speed presets, sticker overlays, etc.) is tracked in
  `.claude/plan.md`.

## Needs Darrell
- **Push held: an unpushed commit contains the release keystore password (2026-11-30).**
  You approved the push, but the pre-push check caught that the Q4 audit file committed in
  `f7bfc8d` quoted the signing password word for word. I removed it from the file in a new
  commit and did not push. The old commit still contains it, though, so pushing `main` as it is
  would still put the password on GitHub. **What you need to do:** pick one of these. My
  recommendation is (a). It takes about 2 minutes in an interactive session, and since nothing
  has been pushed, it is safe:
  (a) Have an interactive session fold the redaction into `f7bfc8d`, so the password never
  enters history (`git reset --soft f11f166` and re-commit), then push. Headless runs aren't
  allowed to rewrite history.
  (b) Push only the test commits for now (`git push origin f11f166:main`). That closes PR #1,
  but the STATUS/audit commit stays local until (a) is done.
  **Update 2026-12-01:** the standing auto-push approval issued another approval (13:39), and
  the pre-push check turned it down for the same reason. I didn't push. Further auto-approvals
  will keep failing the same way until (a) or (b) is done.
  Separately, the password has been sitting in Google Drive in plain text (audit F02). Whether
  to rotate the upload key in Play Console is your call. Moving the keystore out of Drive is
  still open.
- **Play installs: one grant still not landed.** Bucket is configured
  (`pubsite_prod_5310438300317077507`) and the collector is wired, but the service account still
  gets a flat `403` on the stats bucket — verified it's an access problem, not a missing-file
  one (an `objects.list` also 403s; with access-but-no-files that returns an empty 200).
  Most likely cause: the Play Console permission was granted **at app level rather than account
  level** — only the **Account permissions** tab's *"View app information and download bulk
  reports"* produces bucket access. Worth re-opening Play Console → Users and permissions →
  `hts-analytics-collector@howarth-tech-solutions.iam.gserviceaccount.com` and confirming it's
  set on the account, not just GIFit. If it already is, it may simply be propagation (can take
  up to ~24h) — the collector retries every cycle on its own and will start reporting with no
  further action. Details: `_Company\docs\10-analytics-collector.md` § "Play installs source".
  Separately, exports lag ~2 days after launch, so `installs` may stay declared-missing briefly
  even once access works. No code change pending — GIFit writes an honest row meanwhile.

## Notes
- No backend, no network permissions, no analytics/ads SDKs — nothing to configure server-side.
- App is not yet hosted anywhere (it's a local APK/AAB, not a VPS-hosted product) — no Ops/infra
  note needed for this round of changes.
