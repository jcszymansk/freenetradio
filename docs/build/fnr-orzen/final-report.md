---
schema: gc.build.final-report.v1
workflow:
  id: fnr-orzen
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
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/station-actions/requirements.md
      hash: sha256:d66df66b591af4ea1a0433c6c008edc2b949d725c87562861774be8bb9b86fec
      ids: [REQ-001, REQ-002, REQ-003, REQ-004, REQ-005, REQ-006, REQ-007, REQ-008, REQ-009, REQ-010, REQ-011, REQ-012, REQ-013, REQ-014, REQ-015, REQ-016]
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/station-actions/brainstorming/design-candidate.md
      hash: sha256:667e9706cef5b7c30321354656a5b048ab43827f2328bc603a7f561edfa1913d
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/station-actions/implementation-plan.md
      hash: sha256:0ae85ce41b9f706440ddc298cea0b34a48800a80d02f9674b5011f50e0957f8c
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/station-actions/decomposition.md
      hash: sha256:b83eb2070871670693e178078cd104019e501ec996225bd356834cde3a00fde8
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/station-actions/implementation-summary.md
      hash: sha256:37ece1724ac637c343cb511a3e68dbb7447991be874e16842729cad85a5e13b0
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/station-actions/review-report.md
      hash: sha256:d78f5de686cbdc769bd75392b373f9e8e67c6c46929c3f5b7f0af47f023b34c7
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/station-actions/gap-analysis-report.md
      hash: sha256:bd315327392d141e59bd15ba4ecb3b259c32bbb31af3f8fd1d829853217cf610
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/station-actions/review-fix-summary.md
      hash: sha256:908a646bbbd235c89d7a9dc2c329af167939b64b38d8cee0a49a2888faf58e0f
    - path: git/fnr-station-actions
      hash: git:4fda448612f8c9d2703118cfc08e321c496500f8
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

# Station add, edit, remove and sort in Compose: final report

## Summary

Workflow `fnr-orzen` (`superpowers-lite-build`, stage 5 build C, feature bead `fnr-uo578`) replaces
the long-press station dialogs with Compose. A long press on a station row opens a `DropdownMenu`
with Edit and Remove for local stations, plus Move up and Move down in sortable lists. Move up is
left out of the first row's menu and Move down out of the last row's. Edit and the FAB open one
Compose station form, `StationFormScreen`. Its country and genre choice screens allow None, and it
asks for image permission only when the user picks an image. Remove asks for confirmation first.
The state lives in `StationActionsModel` and `StationFormModel` in `:common-ui`. The build also
fixes fnr-fml: a validator warning about the home page is now folded into the single success
answer, so a station add can no longer report both success and failure. The eleven View
dialog/presenter files, their five layouts, `ServiceCommanderDependency`,
`BrowseReloadDependency`, `ic_sort.xml` and the two dialog instrumentation tests are deleted.

The work is on the local integration branch `fnr/station-actions`: 11 commits on top of `master`
at `73aa8432`, head `4fda448612f8c9d2703118cfc08e321c496500f8`, 97 files changed (+3359 / -2288).
`master` is an ancestor of the head, so the branch merges cleanly. Ten commits belong to the eight
task beads of convoy `fnr-7f4pf`. The eleventh, `328ecec0` (`warn against running the coverage
gate with a --tests filter`, `Bead: fnr-uo578`), is the owner's AGENTS.md note made during the
build. Every commit carries a `Bead:` trailer.

The owner approved the requirements, design and spec gates. The plan and the plan review were
approved. All eight tasks (`fnr-zn7ux`, `fnr-73z6z`, `fnr-sc4n8`, `fnr-8lbyd`, `fnr-xim8f`,
`fnr-ptu2t`, `fnr-1vmmr`, `fnr-zx1ve`) closed with `gc.outcome=pass`, and the convoy is closed.
The whole-branch review closed `done` on attempt 1. The implementation review and the gap
analysis both approve `4fda4486` with no required finding, so the review-fix lane was a no-op.

Nothing was pushed and no PR was opened (`push=false`, `open_pr=false`). Only the owner merges an
integration branch into `master`, with `--no-ff`, so this lane left the branch as it is.

## Outcome

**Pass. The branch is ready for the owner's review and merge.** No bead blocks the merge, and this
build filed no `review-followup` bead.

At the merge review the owner should:

1. Compare the 18 new Roborazzi baselines in dark and light with `console-design/DESIGN.md` and
   `console-design/design-reference/png/` (`msgsched-edit-{dark,light}.png`,
   `main_overflow_open_*.png`) (REQ-016). The baselines are
   `station_form_{add,edit,required,failure,saving}`, `station_choice_country_none`,
   `station_remove_confirmation` and `station_menu_{local,favorite}`, each `_dark` and `_light`.
   No existing baseline changed. The task lanes compared them by eye; the owner has not.
2. Read the commit subjects. Ten of them are the drain's sentence-style notes
   (`fnr-zx1ve (t1): Deleted the eleven View station-dialog and presenter`), not the repository's
   short lowercase imperative form, and the task commits have no `Co-Authored-By` line. Reword
   them before the merge if that matters.
3. Close fnr-fml after the merge (REQ-012).

This lane re-ran the verification itself at `4fda4486` in the harness worktree
`gcexp/.gc/worktrees/freenetradio/fnr-zx1ve`. The worktree was clean, `console-design` was at
`347ed51`, the JDK was 17.0.21 and `ANDROID_HOME=$HOME/Android/Sdk`. Every task was forced to
execute:

```sh
./gradlew --no-daemon --offline --rerun-tasks test assembleDebug :app:assembleDebugAndroidTest check
```

Result: `BUILD SUCCESSFUL in 4m 46s`, 234 of 234 actionable tasks executed, exit 0. The JUnit XML
adds up to 1228 JVM tests (`:common` 708, `:common-ui` 341, `:app` 157, `:android-jvm-stubs` 22),
with 0 failures, 0 errors and 0 skipped. `check` also ran `:app:verifyRoborazziDebug`,
`verifyPureCoreCoverage` and lint for every module, and all of them passed. The worktree was still
clean afterwards. The card's two `grep` checks for leftover dialog names, helpers and resources
also found nothing at this commit.

This lane did not run `:app:connectedDebugAndroidTest`, `verifyPureCoreAttribution` or
`assembleRelease`. Its session has `ANDROID_SERIAL=none`, so it may not use a device; the
attached `emulator-5556` was not touched. The Task 8 lane (`fnr-zx1ve`, round t1.r2) had the
device. At the same tree `4fda4486`, on `emulator-5556` with wifi and data disabled, the full
`:app:connectedDebugAndroidTest` ran 52 classes and 417 tests with 0 failures.
`LocalStationLifecycleJourneyTest` and `StationActionsJourneyTest` were among the classes that
passed, and `AddStationDialogTest` and `EditStationDialogTest` are gone. In the same round,
`verifyPureCoreAttribution` passed for all 74 owner classes and `assembleRelease` succeeded. The
implementation review re-ran `./gradlew test :app:verifyRoborazziDebug verifyPureCoreCoverage` at
`4fda4486` and reports it green.

## Artifacts

All paths are under `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/station-actions/`:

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

Code: branch `fnr/station-actions` at `4fda448612f8c9d2703118cfc08e321c496500f8` in
`/home/jsz/Devel/jacekszymanski/FreeNetRadio`. Task 8's device and release evidence is in
`/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/superpowers-lite/fnr-zx1ve/cards/1/attempts/t1.r2/report.md`.

The implementation summary was written before the review ran. Its last risk says the
whole-branch review is still to come. That is out of date: the review has run and approved the
branch. The summary still validates, and this lane's instructions say to keep a valid summary, so
it was not changed.

## Remaining Risks

- **The owner has not done the visual check.** Nothing compares the 18 new baselines with the
  reference PNGs automatically (REQ-016). The review points at one candidate: the save-failure
  `FieldError` has no top spacing under the "Add to favourites" hairline (review note 2).
- **fnr-fml (`TASK-038`) is still open.** It closes once this branch lands on `master` (REQ-012).
  Feature bead `fnr-uo578` is also still open.
- **Minor review findings are not fixed:**
  - `StationFormModel` keeps `isSaving = true` if the user leaves the form during a save. Nothing
    renders it, and the next `open` resets it (review note 4).
  - The device journey cannot read the fnr-fml toast. The text is pinned in
    `RadioStationManagerLayerImplTest` and `StationFormModelTest` (review note 3).
  - Task 8's evidence is in its lite report and in commit `4fda4486`, not in the notes of bead
    `fnr-zx1ve`. Neither record says `pm clear` ran, though the provider assertions would have
    failed loudly on a dirty device (gap observation 1). The body of commit `4fda4486` says
    "five" done_when commands when there are seven (gap observation 2).
- **Some dialog support is kept on purpose.** `SearchDialog`, `BaseDialogFragment`,
  `UiUtils.clearDialogs`, `MainActivity.showDialog`, `JourneyDialogs` and
  `MediaItemHelper.getSortIdField` stay for build D (`fnr-baige`).
- **The release build has not been tried on a device.** Task 8 ran `assembleRelease`, but no lane
  installed the R8 build on a device. This build adds no code that loads classes by name.
- **The lasting documents are not on the branch yet.** This lane committed nothing. If the
  workflow's later `commit-docs` step runs, it moves the branch head past `4fda4486`.
- **Old worktrees remain.** The harness's detached worktrees for the eight task beads are still
  under `gcexp/.gc/worktrees/freenetradio/`. This lane built only in `fnr-zx1ve` and removed
  nothing.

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
