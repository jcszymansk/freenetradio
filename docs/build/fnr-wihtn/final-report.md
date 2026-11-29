---
schema: gc.build.final-report.v1
workflow:
  id: fnr-wihtn
  formula: superpowers-lite-build
methodology:
  pack: superpowers
  name: superpowers-lite-build
producer:
  formula: superpowers-lite-build
  stage: finalize
  attempt: 1
status: approved
trace:
  upstream:
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/sleep-timer-eq/requirements.md
      hash: sha256:28e7a426d3881b6b304150621a069f6590fd1a232000b4f1bc66415755681d94
      ids: [REQ-001, REQ-002, REQ-003, REQ-004, REQ-005, REQ-006, REQ-007, REQ-008, REQ-009, REQ-010, REQ-011, REQ-012, REQ-013, REQ-014, REQ-015, REQ-016]
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/sleep-timer-eq/brainstorming/design-candidate.md
      hash: sha256:28fa681e530fd60eda9217fd7bdccae7ffe02caa0ccfa2eaf06325a78480f479
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/sleep-timer-eq/implementation-plan.md
      hash: sha256:3fad407638f34c2b71c863714d53e6f596f13a148ae3b0b0d7401a2b2155387c
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/sleep-timer-eq/decomposition.md
      hash: sha256:5f0beb9a49164d360c21ec0c5cabf4af3c5f89cecceb5d88f37079505893a12b
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/sleep-timer-eq/implementation-summary.md
      hash: sha256:dcb6efe99faac8dedc06424df5749e4d23caf9f36e0457fe774deefceb816fd2
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/sleep-timer-eq/review-report.md
      hash: sha256:c1021da10a444bbce4b1281a3ce9d1be681d5159fca73de57e1412bc55119d47
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/sleep-timer-eq/gap-analysis-report.md
      hash: sha256:0c127f6053eb8caba753aa1d766cf685bf6f564a5af1e40fdab00a6018c648a4
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/sleep-timer-eq/review-fix-summary.md
      hash: sha256:a7029fdfbd710a598474ed2caef0d30f767dbe63c43b9c1fb5c8273124d34571
    - path: git/fnr-sleep-timer-eq
      hash: git:23a267b6f1fa64d1983dde03104b5e8ad7d16da7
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
      status: covered
    - id: REQ-013
      status: covered
    - id: REQ-014
      status: covered
    - id: REQ-015
      status: covered
    - id: REQ-016
      status: covered
---

# Sleep timer and equaliser in Compose: final report

## Summary

Workflow `fnr-wihtn` (`superpowers-lite-build`) moves the sleep timer and the equaliser off their
View dialogs and onto the Compose `ScreenStack`. Each screen gets a `:common-ui` state holder:
`SleepTimerScreenModel` and `EqualizerModel`. The sleep timer uses the platform date and time
pickers and shows the date with the `EEEdMMM` best pattern. The equaliser is a preset
`ChoiceScreen` with a BANDS `KeyValueTable`. `SleepTimerDialog`, `EqualizerDialog`, both picker
fragments, `EqualizerPresenter`/`EqualizerPresenterImpl` and their layouts are deleted.

The work is on the local integration branch `fnr/sleep-timer-eq`: 10 commits on top of `master`
at `6092ab3`, head `23a267b6f1fa64d1983dde03104b5e8ad7d16da7`, 55 files changed (+2433 / -724).
`master` is an ancestor of the head, so the branch merges cleanly. Every commit carries a `Bead:`
trailer naming its task bead.

The owner approved the requirements, design and spec gates. The plan and the plan review were
approved. All seven tasks in implementation convoy `fnr-xvh22` (`fnr-w9c5g`, `fnr-9znb8`,
`fnr-ftxii`, `fnr-bm4an`, `fnr-cv2b7`, `fnr-12p4x`, `fnr-fi449`) closed with `gc.outcome=pass`,
and the convoy is closed. The whole-branch review closed `done` on attempt 1: the implementation
review and the gap analysis both approve `23a267b` with no required finding, so the review-fix
lane was a no-op.

Nothing was pushed and no PR was opened (`push=false`, `open_pr=false`). Only the owner merges an
integration branch into `master` with `--no-ff`, so this lane left the branch as it is.

## Outcome

**Pass. The branch is ready for the owner's review and merge.** No bead blocks the merge, and this
build filed no `review-followup` bead.

At the merge review the owner should:

1. Look at the ten new Roborazzi baselines in dark and light against `console-design/DESIGN.md`
   and `console-design/design-reference/png/` (REQ-016, AC-7):
   `settings_equalizer_{available,not_available}_{dark,light}.png` and
   `settings_sleep_timer_{off,24h,12h}_{dark,light}.png`. No existing baseline changed. The Task 7
   lane compared them by eye; the owner has not.
2. Read the commit subjects. They are the implementers' sentence-style notes
   (`fnr-fi449 (2/2 t1): Added SettingsView.scrollChoiceListTo and`), not the repository's short
   lowercase imperative form. Reword them before the merge if that matters.

This lane re-ran the verification itself at `23a267b` in the harness worktree
`gcexp/.gc/worktrees/freenetradio/fnr-fi449`. The worktree was clean, `console-design` was at
`347ed51`, the JDK was 17.0.21 and `ANDROID_HOME=$HOME/Android/Sdk`. Every task was forced to
execute:

```sh
./gradlew --no-daemon --offline --rerun-tasks test assembleDebug :app:assembleDebugAndroidTest check
```

Result: `BUILD SUCCESSFUL in 4m 12s`, 234 of 234 actionable tasks executed, exit 0. The JUnit XML
adds up to 1158 JVM tests (`:common` 706, `:common-ui` 296, `:app` 134, `:android-jvm-stubs` 22),
with 0 failures, 0 errors and 0 skipped. `check` also ran `:app:verifyRoborazziDebug`,
`verifyPureCoreCoverage` and lint for every module, and all of them passed. The worktree was still
clean afterwards.

This lane did not run `:app:connectedDebugAndroidTest` or `verifyPureCoreAttribution`. Its
session has `ANDROID_SERIAL=none`, so it may not use a device; the attached `emulator-5556` was
not touched. The Task 7 lane (`fnr-fi449`) did have the device: at the same tree `23a267b`, on a
cleared, offline emulator, `SleepTimerEqualizerJourneyTest` ran 8 tests with 0 failures, and the
full `:app:connectedDebugAndroidTest` ran 416 tests with 0 failures, 0 errors and 0 skipped. That
lane also ran `verifyPureCoreAttribution` (71 owner classes ok). The implementation review and
the gap analysis re-ran the JVM, Robolectric, Roborazzi and coverage evidence at `23a267b` and
report it green.

## Artifacts

All paths are under `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/sleep-timer-eq/`:

| Artifact | File | Schema | Status |
| --- | --- | --- | --- |
| Requirements | `requirements.md` | `gc.build.requirements.v1` | approved |
| Design | `brainstorming/design-candidate.md`, gates `brainstorming/approval-summary.md`, `brainstorming/spec-approval-summary.md` | - | approved by the owner |
| Plan | `implementation-plan.md` | `gc.build.plan.v1` | approved |
| Plan review | `plan-review-report.md`, `plan-review-apply-summary.md` | - | approved |
| Decomposition | `decomposition.md` | `gc.build.decomposition.v1` | approved |
| Implementation summary | `implementation-summary.md` | `gc.build.implementation-summary.v1` | validates, kept unchanged |
| Review report | `review-report.md` (identical to `implementation-review-report.md`) | `gc.build.review.v1` | approved |
| Gap analysis | `gap-analysis-report.md` | `gc.build.review.v1` | approved |
| Review fix summary | `review-fix-summary.md` | `gc.build.review.v1` | approved, no-op |
| Final report | `factory-run.md` (this file) | `gc.build.final-report.v1` | approved |

Code: branch `fnr/sleep-timer-eq` at `23a267b6f1fa64d1983dde03104b5e8ad7d16da7` in
`/home/jsz/Devel/jacekszymanski/FreeNetRadio`.

The implementation summary predates the review. Its last risk says the whole-branch review has
not run yet; that is no longer true, and the review approved the branch. The summary validates,
and this lane's instructions say to keep a valid summary, so it was left as it is.

## Remaining Risks

- **"Timer fired" is inferred, not observed.** When the switch shows on but
  `SleepTimerModel.isEnabled()` is already false, `SleepTimerScreenModel.onLeave` treats the timer
  as fired and leaves quietly. A crash or service restart between arming and firing looks the same
  at the model layer. This is a plan decision, it is tested, and both reviewers accepted it
  (gap N3).
- **The visual check is the owner's.** Nothing compares the ten baselines with the reference PNGs
  automatically (gap N5).
- **Minor review findings are not fixed:**
  - The rotation journey does not assert that no picker window leaked. The dispose path is covered
    on the JVM by `TimerPickersTest` (review Minor 1, gap N2).
  - `TimerPickers` captures `time` and `actions` in `DisposableEffect(picker)` without
    `rememberUpdatedState`. It is correct for every current caller (review Minor 2).
  - The equaliser journey stores its own synthetic state, documented in the class KDoc (review
    Minor 3, gap N1).
- **Locale-dependent date text.** The date reads `Thu, 12 Nov` in English, with a comma; this is
  the owner's recorded `EEEdMMM` decision (gap N4).
- **Leftover dialog support is intended.** `BaseDialogFragment`, `clearDialogs`, `showDialog`,
  `JourneyDialogs` and `sEqualizerLayer` stay for the other dialogs and for `EqualizerModel`
  (REQ-013).
- **The lasting documents are not on the branch yet.** This lane committed nothing. If the
  workflow's later `commit-docs` step runs, it moves the branch head past `23a267b`.
- **Leftover worktrees.** The harness's detached worktrees for the seven task beads remain under
  `gcexp/.gc/worktrees/freenetradio/`. This lane only built in `fnr-fi449` and removed nothing.

## Coverage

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
| REQ-012 | covered |
| REQ-013 | covered |
| REQ-014 | covered |
| REQ-015 | covered |
| REQ-016 | covered |
