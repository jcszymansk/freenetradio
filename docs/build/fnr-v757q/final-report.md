---
schema: gc.build.final-report.v1
workflow:
  id: fnr-v757q
  formula: superpowers-lite-build
methodology:
  pack: superpowers
  name: superpowers-build
producer:
  formula: superpowers-lite-build
  stage: finalize
  attempt: 1
status: approved
trace:
  upstream:
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/requirements.md
      hash: sha256:ce6c4f8cffe6b108fc1a8d99d3ac2b423bd03f7ab894485b2fd51e655eb069c3
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/implementation-plan.md
      hash: sha256:4b3a2b91790f86997dcb7906d5b529cc5287c88f1b604b52ec5b6b0e4e074e91
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/implementation-summary.md
      hash: sha256:6d082a332dc633ef778a37a8a9b3a7fb1abfcc840c4ace88ba25de7c1a8d0215
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/review-report.md
      hash: sha256:f5373fdd5f0c473a01773cc3cadb32c6d271513363766410ca75ff4df95df098
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/gap-analysis-report.md
      hash: sha256:5f15ee4c090f2454039ea7f27b5b9d2864f32c01ebecd1bd427d2b6a0b33753b
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/review-fix-summary.md
      hash: sha256:41ebc71825c46611e9467bdd3a987e67a336dbd6ab73884b20161d23f98c0ada
    - path: commit/3cf716c
      hash: git:3cf716c73e701cb462ab4f84b2feb2ba9043dc6f
  coverage:
    - id: REQ-001
      status: covered
    - id: REQ-002
      status: covered
    - id: REQ-003
      status: covered
    - id: REQ-004
      status: covered
    - id: REQ-005
      status: covered
    - id: REQ-006
      status: covered
    - id: REQ-007
      status: covered
    - id: REQ-008
      status: covered
    - id: REQ-009
      status: covered
    - id: REQ-010
      status: covered
    - id: REQ-011
      status: covered
    - id: REQ-012
      status: deferred
      rationale: SearchJourneyTest and the new JourneyNavigationTest case compile but have never run on a device; no lane may use a device (ANDROID_SERIAL=none). The device run is the owner's, before the merge.
    - id: REQ-013
      status: deferred
      rationale: JVM, lint, coverage and screenshot gates pass at 3cf716c; connectedDebugAndroidTest and the owner's by-eye review of the four main_search_open baselines remain.
---

# search cleanup final report (fnr-v757q)

## Summary

The search cleanup is finished and ready for the owner to merge. The main top bar's search icon now
opens an in-bar `SearchField`: a back arrow, `ImeAction.Search` and the hint "Search". The open state
and the typed text live in `MainScreenModel`. `SearchDialog`, `BaseDialogFragment`, `UiUtils`,
`BrowseSearch`, `BrowseSearchDependency`, `dialog_search.xml` and `JourneyDialogs` are deleted.

The work is on the local branch `fnr/search-cleanup`: five commits on `master` at `4037ced5`, head
`3cf716c73e701cb462ab4f84b2feb2ba9043dc6f`, 34 files changed (923 insertions, 538 deletions). Four
task beads did the work (`fnr-apf3f`, `fnr-9t6wo`, `fnr-bmwr8`, `fnr-hy5cw`). The review-fix lane
(`fnr-h3k59`) added one KDoc commit and filed the REQ-009 follow-up beads.

## Outcome

- Code review: approved at attempt 2. Both the implementation review and the gap analysis returned
  `approve` at `3cf716c` with no new findings. Root metadata `gc.build.code_review_status=approved`.
- The attempt 1 findings are resolved. F-1 / GAP-001 (REQ-009): `cds-q9v` was filed in the
  console-design rig, and `fnr-o015i` was filed blocked on it, with a `discovered-from` edge to
  `fnr-baige`. The notes on `fnr-hy5cw` record both ids, which this lane confirmed. F-2 (the
  `SearchJourneyTest` KDoc) is fixed by `3cf716c`.
- Verification in this lane: `./gradlew check assembleDebug :app:assembleDebugAndroidTest`, run in
  the worktree at `3cf716c`, exited 0 (`BUILD SUCCESSFUL`, 234 tasks). The tasks were up to date from
  the attempt 2 review's passing run at the same commit. `check` covers the JVM unit tests,
  `verifyPureCoreCoverage` and `verifyRoborazziDebug`. Task 4 recorded a passing
  `./gradlew :app:assembleRelease` (R8 without the removed keep rule). Nothing has changed under
  `app/proguard-rules.pro` since then.
- Not run: `./gradlew :app:connectedDebugAndroidTest`. No lane may use a device.
- Publishing: none. Under the workflow variables `push=false` and `open_pr=false`, nothing was pushed
  and no PR was opened. `master` is untouched.

Verdict: **ready for owner merge**, after the two owner checks below.

## Artifacts

| Artifact | Path |
| --- | --- |
| Requirements | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/requirements.md` |
| Design | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/brainstorming/design-candidate.md` |
| Implementation plan | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/implementation-plan.md` |
| Decomposition | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/decomposition.md` |
| Implementation summary | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/implementation-summary.md` |
| Review report | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/review-report.md` |
| Gap analysis | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/gap-analysis-report.md` |
| Review fix summary | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/review-fix-summary.md` |
| Final report | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/factory-run.md` |

The implementation summary was kept as it was, because it validates as
`gc.build.implementation-summary.v1`. It was written before the review fixes, so it still shows
REQ-009 as `blocked` at `827ce98`. The review artifacts and this report supersede that entry:
REQ-009 is covered.

| ID | Status |
| --- | --- |
| REQ-001 | covered |
| REQ-002 | covered |
| REQ-003 | covered |
| REQ-004 | covered |
| REQ-005 | covered |
| REQ-006 | covered |
| REQ-007 | covered |
| REQ-008 | covered |
| REQ-009 | covered |
| REQ-010 | covered |
| REQ-011 | covered |
| REQ-012 | deferred |
| REQ-013 | deferred |

## Remaining Risks

- The device suite has never run (REQ-012, REQ-013). Before merging, on a cleared offline device, the
  owner should run `adb shell svc wifi disable && adb shell svc data disable`, then
  `adb shell pm clear com.github.jcszymansk.freenetradio`, then
  `./gradlew :app:connectedDebugAndroidTest`. Then confirm that `SearchJourneyTest` and the new
  `JourneyNavigationTest` case pass.
- The owner's visual review is still open. Compare
  `app/src/test/screenshots/main_search_open_{empty,text}_{dark,light}.png` with
  `console-design/design-reference/png/` in dark and light.
- Follow-up `fnr-o015i` (replace `SearchField` and `MonoField` with `ConsoleTextField`) is blocked on
  `cds-q9v` in console-design. Until both land, the app keeps its local `SearchField`.
- `fnr/search-cleanup` exists only on this machine. The owner merges it into `master` with `--no-ff`.
