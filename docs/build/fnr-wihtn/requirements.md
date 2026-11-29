---
schema: gc.build.requirements.v1
workflow:
  id: fnr-wihtn
  formula: superpowers-lite-build
methodology:
  pack: superpowers
  name: superpowers-brainstorming
producer:
  formula: superpowers-brainstorming
  stage: write-requirements-spec
  attempt: 1
status: approved
trace:
  upstream:
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/sleep-timer-eq/brainstorming/design-candidate.md
      hash: sha256:28fa681e530fd60eda9217fd7bdccae7ffe02caa0ccfa2eaf06325a78480f479
      ids: [REQ-001, REQ-002, REQ-003, REQ-004, REQ-005, REQ-006, REQ-007, REQ-008, REQ-009, REQ-010, REQ-011, REQ-012, REQ-013, REQ-014, REQ-015, REQ-016]
    - path: beads/fnr-hkpbe
      hash: bead:fnr-hkpbe
    - path: beads/fnr-jcnhb
      hash: bead:fnr-jcnhb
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

# Sleep timer and equaliser in Compose (stage 5, build B): requirements

| Field | Value |
|-------|-------|
| Source bead | fnr-hkpbe (stage 5 build B of the Compose migration) |
| Workflow root | fnr-wihtn (`superpowers-lite-build`), input convoy fnr-n17w3 |
| Target branch | `fnr/sleep-timer-eq`, from `origin/master` at 6092ab3 (build A merged) |
| Approved design | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/sleep-timer-eq/brainstorming/design-candidate.md` |
| Design approval | gate fnr-jcnhb, 2026-11-28: "approve. QB1 = a (Thu 12 Nov, locale order). Agree to DB1-DB5 as written. Verdict: approve." |
| Parent design | stage 5 design, `docs/build/fnr-qrmws/design.md` in the repository; its section 2 (placement table) and section 7 (build B) are binding |
| Approach | A: `Destination.SleepTimer` and `Destination.Equalizer` on build A's `ScreenStack`, with two `@MainThread` state holders in `:common-ui` |
| Scope | Build B of four (A → B → C → D). C and D are filed as fnr-uo578 and fnr-baige; this build files no beads for them |
| Repository mirror | none; see "Spec location" below |

### Spec location

This artifact is the spec. It is not mirrored under `docs/superpowers/specs/` in the repository:
the only checkout this lane can reach is `master`, which nothing but the owner's merge may move,
and the `commit-docs` step of this build commits lasting documents to `fnr/sleep-timer-eq`.

### Coverage

| ID | Requirement | Status |
|----|-------------|--------|
| REQ-001 | Destinations, state holders and wiring | covered |
| REQ-002 | Entry points and back order | covered |
| REQ-003 | Sleep timer screen layout | covered |
| REQ-004 | Opening the sleep timer and its switch | covered |
| REQ-005 | Date and time pickers | covered |
| REQ-006 | Leaving the sleep timer screen | covered |
| REQ-007 | App closed while the sleep timer screen is open | covered |
| REQ-008 | Time and date text | covered |
| REQ-009 | Equaliser state holder and opening it | covered |
| REQ-010 | Choosing a preset | covered |
| REQ-011 | Equaliser screen layout and band text | covered |
| REQ-012 | Error handling | covered |
| REQ-013 | Deleted View code and resources | covered |
| REQ-014 | JVM and Robolectric tests, coverage gate | covered |
| REQ-015 | Screenshots and instrumented journeys | covered |
| REQ-016 | Verification commands and visual review | covered |

## Problem Statement

Build A (fnr-urmil, merged into `master` at 6092ab3) replaced the settings dialogs with Compose
screens on a `ScreenStack`. Sleep timer and Equalizer still open View dialogs from the main
overflow and the Now playing overflow, through `showDialog`, `BaseDialogFragment` and
`UiUtils.clearDialogs`. They break `console-design/DESIGN.md`: the sleep timer shows its time as
a hard-coded `hh:mm`, a 12-hour clock without AM/PM, so 15:00 reads `03:00`; its date is
`yyyy-MM-dd` where the `msgsched-edit` reference shows `Thu 12 Nov`; the equaliser shows each
band as a disabled SeekBar and never its level. The sleep timer dialog also arms the timer on
every activity recreation, because its `onDetach` runs on rotation.

This build moves both to Compose screens on build A's host, keeps what they do, fixes the time
format, and deletes the two dialogs, the two picker fragments, `EqualizerPresenter` and its
implementation, and both layouts.

## W6H

- **Who:** phone and tablet users of FreeNetRadio. Android Auto users are unaffected.
- **What:** a Sleep timer screen (switch, DATE and TIME picker fields) and an Equalizer screen
  (preset choice rows, then a BANDS table), each a `Destination` with a state holder; deletion of
  the View dialogs, fragments, presenter and layouts they replace.
- **When:** this build, on `fnr/sleep-timer-eq`, after build A. Builds C and D follow as their
  own builds.
- **Where:** `Destination`, `SettingsModels` and the registry in `:common-ui`
  `shared/presenter/screen` and `shared/dependencies`; the new state holders in new packages
  `shared/presenter/timer` and `shared/presenter/eq` of `:common-ui`; the composables, the
  platform pickers, the text formatting and `MainActivity` in `:app`; screenshot tests in
  `app/src/test`; journeys in `app/src/androidTest`; deletions in `:common-ui`
  `shared/view/dialog/`, `res/layout/` and the registry.
- **Why:** fnr-hkpbe: the next step of stage 5, so these screens follow DESIGN.md and the View
  dialog code shrinks toward build D's removal of the shared machinery.
- **Which:** approach A of the approved design, QB1 (a) and the differences DB1-DB5 as agreed at
  gate fnr-jcnhb.
- **How:** each overflow entry calls the state holder's `open()`, which publishes its state and
  pushes the destination. `DestinationScreen` renders the top destination from that state. The
  sleep timer holder is a `ScreenStack.LeaveListener`, so popping its destination applies the
  timer; a recreation pops nothing.

## User Stories

- **US-1.** As a listener, I open Sleep timer from the main overflow or from the Now playing
  overflow, turn it on, pick a date and a time, go back, and the app stops at that time.
- **US-2.** As a listener, I read the sleep time in the 12- or 24-hour form my phone is set to,
  and the date as a short day and month, such as `Thu 12 Nov`.
- **US-3.** As a listener, I turn the sleep timer off, go back, and it does not fire.
- **US-4.** As a listener, I am told when the time I left the screen with cannot be used, as the
  old dialog told me.
- **US-5.** As a listener, I rotate the phone with the sleep timer screen or one of its pickers
  open and find the same screen and picker, without arming anything.
- **US-6.** As a listener, I open Equalizer from either overflow, choose a preset, and see each
  band's level on the same screen.
- **US-7.** As a listener without an equaliser state, I see one line saying the equaliser is not
  available.
- **US-8.** As a listener, back from either screen returns me to the screen I opened it from.

## Technical Stories

- **TS-1.** As a maintainer, I test the sleep timer and equaliser state holders on the JVM with
  hand-written fakes of `SleepTimerModel`, `EqualizerLayer`, `SettingsNotices` and a real
  `ScreenStack`.
- **TS-2.** As a maintainer, I render both screens in Roborazzi from fixed state and fixed text,
  in dark and light.
- **TS-3.** As a maintainer, I find no `SleepTimerDialog`, `DatePickerFragment`,
  `TimePickerFragment`, `EqualizerDialog`, `EqualizerPresenter`, `EqualizerPresenterImpl`,
  `dialog_sleep_timer`, `dialog_eq`, their `clearDialogs` lines, or View helpers nothing calls.
- **TS-4.** As a maintainer, I find the new `:common-ui` classes listed in
  `gradle/pure-core-coverage.tsv` with their owner tests, as build A's are.

## Behavior Requirements

### REQ-001: destinations, state holders and wiring

- `Destination` gains `data object SleepTimer` and `data object Equalizer`. Its KDoc no longer
  says that later builds add the sleep timer and the equalizer; it still names the station form
  and search as later additions.
- Two `@MainThread` state holders, working names `SleepTimerScreenModel` (package
  `shared.presenter.timer`) and `EqualizerModel` (package `shared.presenter.eq`), live in
  `:common-ui`. Their public API has no Android View, `Activity`, `Context` or Compose type, so
  they run in JVM tests. Each exposes its state as a `StateFlow`.
- `SleepTimerScreenModel` takes the existing `SleepTimerModel`, the `ScreenStack` and
  `SettingsNotices`, and registers itself as a `ScreenStack.LeaveListener`. `EqualizerModel`
  takes the existing `EqualizerLayer` and the `ScreenStack`.
- `SettingsModels` gains `sleepTimer` and `equalizer`. `DependencyRegistryCommonUi` builds both
  once, next to build A's holders, and hands them over through the existing
  `SettingsModelsDependency`. No DI framework is added. `SettingsModels` is not renamed.
- `DestinationScreen` renders both destinations. `SettingsActions` gains the sleep timer and
  equaliser actions (switch, open date picker, open time picker, picker set or cancelled, choose
  preset) and `SettingsPlatform` forwards them to the holders, as it does for build A's actions.
- The `SleepTimerModel` and `EqualizerLayer` interfaces and their implementations do not change.
  Stored settings keep their keys and meanings. Android Auto, `OpenRadioService`, the browse tree
  and the `MediaId`s do not change. Nothing under `console-design/` is edited.

### REQ-002: entry points and back order

- `MainActivity.onOverflow` maps `OverflowItem.SLEEP_TIMER` to `sleepTimer.open()` and
  `OverflowItem.EQUALIZER` to `equalizer.open()`. `onPlayerMenu` maps
  `PlayerMenuItem.SLEEP_TIMER` and `PlayerMenuItem.EQUALIZER` the same way. The items and order
  of both menus do not change.
- System back and each screen's back arrow pop one level through `ScreenStack`, as for build A's
  screens. Back from a screen opened from the main overflow returns to the main screen as it was;
  back from a screen opened from the Now playing overflow returns to Now playing.
- Opening one of these screens while the other is on top pushes it on top; back then returns
  through the stack in order. Pushing the destination already on top changes nothing
  (`ScreenStack.push`'s existing rule).

### REQ-003: sleep timer screen layout

- Top to bottom: build A's `SubScreenBar` with a back arrow and the title "Sleep timer"; a
  `SettingSwitchRow` "Sleep timer"; and, only while the switch is on, two labelled fields side by
  side as in `console-design/design-reference/png/msgsched-edit`: `FieldLabel` DATE above a date
  `PickerField` with the calendar icon, and `FieldLabel` TIME above a time `PickerField` with the
  clock icon. The field values are set in mono.
- While the switch is off, nothing is shown below it.
- Only console-design components and build A's app-local screen parts are used.

### REQ-004: opening the sleep timer and its switch

- `open()` reads `SleepTimerModel.isEnabled()`, calls `updateTime(enabled)` once (unchanged
  model rule: the editing calendar takes the stored date when the timer is on and now when it is
  off), publishes `enabled`, the editing timestamp (`getTimestamp()`) and no open picker, then
  pushes `Destination.SleepTimer`.
- Turning the switch calls `SleepTimerModel.setEnabled(on)` at once, as the dialog's toggle did:
  the flag is stored, and turning it off cancels a running timer. The published `enabled`
  follows. The editing timestamp does not change.
- Turning the switch on without picking a date or time leaves the editing time at the value
  `open()` set. Leaving then is refused by the model when that time has passed, and reported as
  in REQ-006. That is today's behaviour; no default sleep time is added.

### REQ-005: date and time pickers

- Tapping the DATE field opens the platform `android.app.DatePickerDialog`; tapping TIME opens
  the platform `android.app.TimePickerDialog`. No `DialogFragment` and no picker library is used.
- Which picker is open is part of the state holder's state (`DATE`, `TIME` or none), so after an
  activity recreation the same picker is shown again over the same screen.
- Both pickers open at the date and time shown in the field, not at the current date and time
  (DB1).
- The date picker's minimum date is the current time when it opens, as today.
- The time picker uses the 24-hour layout exactly when `DateFormat.is24HourFormat(context)` is
  true, as today.
- Setting a date calls `SleepTimerModel.setDate(year, month, day)`; setting a time calls
  `setTime(hour, minute)`. Either then clears the open picker and publishes the new
  `getTimestamp()`. Cancelling or dismissing the picker clears the open picker and changes
  nothing else.
- When the composition that shows a picker is disposed (rotation, theme change, leaving), the
  picker's listeners are removed before it is dismissed, so the dismissal is not taken as a
  cancel and the window does not leak. Leaving the screen also clears the open picker (REQ-006).

### REQ-006: leaving the sleep timer screen

- When `Destination.SleepTimer` leaves the stack, the holder calls
  `SleepTimerModel.updateTimer(getTimestamp(), enabled)`, where `enabled` is the switch value the
  screen shows. When that returns false, it shows `Notice.FAILURE` through `SettingsNotices`
  exactly once. This is the old dialog's `onDetach` rule with the same `failure` toast.
- A leave of any other destination does nothing to the sleep timer.
- An activity recreation pops nothing, so rotating or switching dark and light with the screen
  open does not arm or disarm the timer (DB5). Only a pop does, by system back, the bar's back
  arrow, or a clear of the stack (REQ-007).
- Storage follows `SleepTimerModel`'s existing rules: a refused time keeps an already armed timer
  running, and otherwise turns the stored flag off.

### REQ-007: app closed while the sleep timer screen is open

The registry's `ScreenClose` (the notification's close action and the sleep timer firing) calls
`ScreenStack.clear()`, which pops every destination, so it counts as leaving the sleep timer
screen.

- **The sleep timer fires while its screen is open.** `SleepTimerModelImpl` stores the flag as
  off and then closes the app through `ScreenClose`. The leave that follows must show no FAILURE
  toast and must leave the timer off and unarmed. Without a fix, the holder's switch value is
  still on and the time has passed, so `updateTimer` refuses it and a stray FAILURE toast shows.
  How the holder learns of the completion (for example as a `SleepTimerListener`, or by reading
  `isEnabled()` at leave time) is a planning decision. A JVM test covers it.
- **The notification's close action while the screen is open** is a leave like any other: it
  arms or disarms the timer by the REQ-006 rule, as the old dialog's `onDetach` did when the
  activity finished.
- Clearing the cache is not a leave: since 9b3e873 (fnr-xuhfx) `SettingsModel.clearCache` leaves
  the stack as it is, and it is reachable only from Settings, so it never runs while the sleep
  timer screen is on the stack. Nothing is added to the app-data path for this build.

### REQ-008: time and date text

- An app-module formatter, working name `TimerTexts`, built from the `Context`, turns the editing
  timestamp into the two field strings. It lives in `:app` because it reads system settings.
- **Time:** `android.text.format.DateFormat.getTimeFormat(context)`, which follows the system
  12/24-hour setting and the locale (for example `15:00`, or `3:00 PM`). The hard-coded `hh:mm`
  goes. `h:mm a` or any other fixed pattern is not used.
- **Date:** the pattern from `DateFormat.getBestDateTimePattern(locale, "EEEdMMM")` for the
  default locale (QB1 (a)), for example `Thu 12 Nov` in English (United Kingdom). The year is not
  shown.
- Both use the device's default time zone, as the model's calendar does.
- The sleep timer composable takes the two strings, not the timestamp, so screenshots render
  fixed text.

### REQ-009: equaliser state holder and opening it

- The state is either `Unavailable` or `Available(presets, current, bands)`, where `presets` is
  the list of preset names, `current` the selected preset index, and each band holds its centre
  frequency in milli-hertz and its level in millibels. It is built from a copy of the
  `EqualizerState` values, so nothing in the published state is mutable or shared with the layer.
- `open()` publishes `Unavailable` when `EqualizerLayer.isInit()` is false (no stored equaliser
  state), and otherwise `Available` from `loadState()`. It then pushes `Destination.Equalizer`.
  The state is empty only when creating the platform `Equalizer` failed: `OpenRadioPlayer`'s
  `init` calls `EqualizerLayerImpl.init`, which saves a fresh state whenever the `Equalizer` can
  be created, so a cleared device normally has a state once the service has started.
- Opening applies nothing: no `saveState` and no `applyState` (DB3). Today the spinner's first
  callback re-applied the current preset on every open.

### REQ-010: choosing a preset

- Choosing the preset that is already selected does nothing: no save, no apply, no state change.
- Choosing another preset does what `EqualizerPresenterImpl.selectEqualizerState` did: load the
  state, set `currentPreset` to the chosen index, `saveState`, then `applyState`. The new
  selection is published at once.
- When `applyState` calls back, the bands (and the rest of the state) are published from the
  state it passes. When it does not call back (no live `Equalizer`), the stored preset has
  changed and the shown bands stay as they were, as today.
- The Equalizer screen stays open after a choice (DB2), unlike build A's choice sub-screens,
  which return after a tap.
- `applyState` runs on the main thread, as today.

### REQ-011: equaliser screen layout and band text

- **Available:** build A's `ChoiceScreen` titled "Equalizer", with one `ChoiceRow` per preset and
  the selected one in accent. Its footer is a `SectionHeader` "BANDS" and a `KeyValueTable` with
  one row per band, in band order, mono and display-only. The bands are not editable; no slider
  is added.
- Each row's key is `"${frequencyMilliHz / 1000} Hz"` with integer division, today's text (for
  example `60 Hz`, `14000 Hz`); the table shows it upper-cased, as `KeyValueTable` does.
- Each row's value is the level in dB with one decimal and a unit, `levelMilliBel / 100`: a `+`
  sign for positive values, `-` for negative, none for zero. Examples: `300` → `+3.0 dB`, `0` →
  `0.0 dB`, `-150` → `-1.5 dB`, `1500` → `+15.0 dB`. Millibel values are multiples of 10 for one
  decimal; any other value is rounded to the nearest tenth of a dB, halves away from zero, and a
  value that rounds to zero is shown as `0.0 dB`. The decimal separator is always `.`, whatever
  the locale, because the value is data in a mono table. The range labels of the old dialog go
  (DB4).
- The key and value formatting are pure functions beside `EqualizerModel` in `:common-ui`.
- **Unavailable:** the same bar with the title and back arrow, and one body line in
  `textSecondary` from the existing `eq_not_available` string ("Equalizer is not available"). No
  preset rows and no BANDS section.
- An `Available` state with no presets shows no rows; one with no bands shows the BANDS header
  and an empty table. Neither crashes.

### REQ-012: error handling

- A refused sleep time shows the `failure` toast through `SettingsNotices` once per leave, and
  never in the REQ-007 timer-fired case.
- `applyState` failures stay logged inside `EqualizerLayerImpl` and call nothing back; the
  screen keeps the selected preset and the previous bands. No new message is added.
- No new exception escapes to the UI from either holder.

### REQ-013: deleted View code and resources

- Deleted: `SleepTimerDialog`, `DatePickerFragment`, `TimePickerFragment`, `EqualizerDialog`,
  `EqualizerPresenter`, `EqualizerPresenterImpl`, `dialog_sleep_timer.xml`, `dialog_eq.xml`, the
  two `UiUtils.clearDialogs` lines, `DependencyRegistryCommonUi.sEqualizerPresenter`, its
  construction and `inject(EqualizerDialog)`.
- Also deleted: the strings, ids, dimensions and View-lookup helpers (`findToggleButton`,
  `findSpinner`, `findLinearLayout` and the like) that nothing uses after these deletions. A
  resource or helper still used elsewhere stays.
- `BaseDialogFragment`, `clearDialogs`, `showDialog` and `JourneyDialogs` stay; build D removes
  them. No `JourneyDialogs` use refers to these two dialogs, so it does not change.

### REQ-014: JVM and Robolectric tests, coverage gate

- **`SleepTimerScreenModelTest`** (`:common-ui`, recording fake `SleepTimerModel`, fake
  `SettingsNotices`, real `ScreenStack`): open with the timer on and off (what `updateTime` gets,
  the published state, the push); the switch storing at once and the state following; date and
  time setting calling the model, publishing the new time and clearing the picker; cancel
  clearing the picker only; the picker kept in state until set, cancelled or left; leave calling
  `updateTimer` with the shown time and switch value; a refused time showing one FAILURE; an
  accepted one showing none; other destinations' leaves ignored; the REQ-007 timer-fired case
  showing no FAILURE and leaving the timer off.
- **`EqualizerModelTest`** (`:common-ui`, recording fake `EqualizerLayer`): unavailable;
  available with presets and bands; the published state not changed by later mutation of the
  layer's `EqualizerState`; opening applying and saving nothing; choosing saving and applying
  with the new preset; bands updated from the callback and kept without one; a choice of the
  selected preset doing nothing.
- **Formatting tests** for the frequency and level text: at the band level range bounds, at zero,
  at whole and half dB, negative values, and the rounding rule of REQ-011.
- **`TimerTexts`** under Robolectric in `:app`, with the 24-hour setting on and off through
  Robolectric's settings shadow, under a fixed locale and time zone.
- Every new class in `shared.presenter.timer` and `shared.presenter.eq` with a branch or 20
  lines is listed in `gradle/pure-core-coverage.tsv` with its owner test, as build A did, even
  though a package with nothing listed would not be checked automatically.
  `verifyPureCoreCoverage` passes.
- Tests use hand-written fakes only and make no network calls.

### REQ-015: screenshots and instrumented journeys

- **Roborazzi baselines, dark and light**, from fixed state and text: sleep timer off; on with
  24-hour time text; on with 12-hour time text; equaliser available, scrolled to show the BANDS
  table; equaliser not available.
- **A new instrumented `SleepTimerEqualizerJourneyTest`** on an offline, cleared emulator:
  - Sleep timer and Equalizer open from the main overflow and from the Now playing overflow, and
    back returns to the screen they were opened from.
  - Switching the sleep timer off and leaving stores it as off.
  - Picking a future date and time and leaving arms it: storage says on, with that time. The test
    turns it off again before it ends.
  - Rotating with the sleep timer screen up arms nothing; rotating with a picker open shows the
    picker again and does not leak its window.
  - The Equalizer screen shows the "not available" line when there is no equaliser state. The
    journey sets that state up itself rather than relying on the device: after the service has
    started (so `OpenRadioPlayer`'s `init` has already run for the process), it stores an empty
    equaliser state, opens the screen, asserts the line, and restores the stored value it found,
    since each test owns the preferences it touches. With the state it found, the screen shows
    the preset rows and the BANDS table.
- The platform pickers are driven with espresso-core alone: a `ViewAction` calling
  `DatePicker.updateDate` or `TimePicker.setHour`/`setMinute`, then a click on
  `android.R.id.button1`. If that proves unreliable, planning may add a picker seam to
  `SettingsPlatform`, as build A did for the document launchers. espresso-contrib or UI
  Automator is not added without the owner's agreement.
- Fixtures point at no host name, as `AGENTS.md` requires.

### REQ-016: verification commands and visual review

- `./gradlew test assembleDebug :app:assembleDebugAndroidTest` passes.
- `./gradlew check` passes, including `:app:verifyRoborazziDebug` and `verifyPureCoreCoverage`.
- `./gradlew :app:connectedDebugAndroidTest` passes on an emulator with wifi and data disabled
  and the app's data cleared, on the device `ANDROID_SERIAL` names when it is set.
- The new baselines are recorded with `recordRoborazziDebug`, committed with the change that
  caused them, and compared by eye with `console-design/design-reference/png/` (`msgsched-edit`
  for the sleep timer) in dark and light. The owner reviews them against DESIGN.md before the
  integration branch is merged.

## Example Mapping

**Rule: leaving the sleep timer screen applies the shown switch and time (REQ-006).**

- Timer off, user opens the screen, turns it on, picks tomorrow 07:30, presses back →
  `updateTimer(<tomorrow 07:30>, true)` returns true; stored on with that time; no toast.
- Timer on for tomorrow 07:30, user opens the screen, turns it off, presses back →
  `setEnabled(false)` already cancelled it; `updateTimer(<07:30>, false)`; stored off; no toast.
- Timer off, user opens the screen at 14:00:00, turns it on, waits, presses back at 14:00:20
  without picking → `updateTimer(<14:00:00>, true)` is refused; stored off; one FAILURE toast.
- Timer on for 22:00, user opens the screen, picks a time already passed, presses back → refused;
  the 22:00 timer keeps running; one FAILURE toast.

**Rule: a recreation is not a leave (REQ-006, DB5).**

- Timer off, user turns it on, picks 23:00, rotates → screen shows on and 23:00; storage says on
  (from the switch) but no timer is armed and no date is saved until back is pressed.
- TIME picker open, user rotates → the TIME picker shows again at the shown time; the first
  picker's dismissal does not count as a cancel.

**Rule: the timer firing with its screen open closes the app quietly (REQ-007).**

- Timer on for 14:05, screen open, the timer fires at 14:05 → the app closes; storage says off;
  no FAILURE toast; nothing armed.
- Timer on for 14:05, screen open, user taps the notification's close action at 14:00 → leave
  arms 14:05 (accepted), no toast; the app closes.

**Rule: pickers open at the shown value (REQ-005, DB1).**

- Field shows `Fri 13 Nov` and `07:30` → the date picker opens at 13 Nov, the time picker at
  07:30, not at now.
- Timer off, screen opened at 14:00 on 12 Nov → fields (once on) show `Thu 12 Nov` and `14:00`;
  pickers open there.

**Rule: the time follows the system 12/24-hour setting (REQ-008).**

- 24-hour on, 15:00 → `15:00`. 24-hour off, English (US), 15:00 → `3:00 PM`. Never `03:00`.
  Recent ICU data (SDK 34 under Robolectric) puts U+202F, a narrow no-break space, before `PM`,
  so the `TimerTexts` test compares with what `DateFormat.getTimeFormat` produces, or normalises
  that space, rather than hard-coding an ASCII `"3:00 PM"`.
- English (UK), 12 Nov 2026 → `Thu 12 Nov`; English (US) → the locale's own order of the same
  fields, `Thu, Nov 12`.

**Rule: opening the equaliser applies nothing (REQ-009, DB3).**

- Stored state with preset 2 selected, user opens Equalizer → preset 2 shown in accent; no
  `saveState`, no `applyState`.
- No stored equaliser state (creating the platform `Equalizer` failed, or a test stored an empty
  state), user opens Equalizer → one line "Equalizer is not available".

**Rule: choosing a preset saves, applies and stays (REQ-010, DB2).**

- Preset 0 selected, user taps preset 3 with a live equaliser → saved with preset 3, applied; the
  callback's bands are shown; the screen stays.
- Preset 0 selected, user taps preset 3 with no live equaliser → saved with preset 3; row 3 in
  accent; the bands as before; the screen stays.
- Preset 3 selected, user taps preset 3 → nothing happens.

**Rule: band text (REQ-011, DB4).**

- Band 60000 mHz at 300 mB → key `60 HZ` (as shown upper-cased), value `+3.0 dB`.
- Band 230000 mHz at 0 mB → `230 HZ`, `0.0 dB`. Band 14000000 mHz at -1500 mB → `14000 HZ`,
  `-15.0 dB`. Level -4 mB → `0.0 dB`.

## Acceptance Criteria

- **AC-1.** Sleep timer and Equalizer open as Compose screens from the main overflow and the Now
  playing overflow, and back returns to the screen they were opened from (REQ-001, REQ-002).
- **AC-2.** The sleep timer screen and its pickers behave as the old dialog did, apart from DB1
  and DB5, and the time follows the system 12/24-hour setting; the date reads as in QB1 (a)
  (REQ-003 - REQ-008).
- **AC-3.** The timer firing while its screen is open closes the app without a FAILURE toast
  and leaves the timer off (REQ-007).
- **AC-4.** The Equalizer screen behaves as the old dialog did, apart from DB2, DB3 and DB4, and
  shows "Equalizer is not available" without an equaliser state (REQ-009 - REQ-012).
- **AC-5.** `SleepTimerDialog`, `DatePickerFragment`, `TimePickerFragment`, `EqualizerDialog`,
  `EqualizerPresenter`, `EqualizerPresenterImpl`, `dialog_sleep_timer` and `dialog_eq` are
  deleted, with their `clearDialogs` lines, registry wiring and resources nothing else uses
  (REQ-013).
- **AC-6.** The JVM, Robolectric, Roborazzi and instrumented tests of REQ-014 and REQ-015 exist
  and pass, and the new classes are in `gradle/pure-core-coverage.tsv` (REQ-014, REQ-015).
- **AC-7.** `./gradlew test assembleDebug :app:assembleDebugAndroidTest` and `./gradlew check`
  pass; the instrumented journeys pass on an offline, cleared emulator; the owner has reviewed
  the new baselines in dark and light against DESIGN.md (REQ-016).

## Out Of Scope

- Editable equaliser bands, a slider, or any new equaliser feature.
- A default sleep time (such as "in 30 minutes") or any other new sleep timer feature.
- Changes to the `SleepTimerModel` and `EqualizerLayer` APIs or implementations.
- Now playing's sleep and EQ rows or ghost buttons (fnr-dm6fz).
- Renaming build A's `SettingsModels` or moving its screens out of `view/settings`.
- The station actions and form (build C, fnr-uo578), search and the shared dialog machinery
  (`BaseDialogFragment`, `clearDialogs`, `showDialog`, `JourneyDialogs`; build D, fnr-baige).
- Android Auto, `OpenRadioService`, the browse tree and `MediaId`s; anything under
  `console-design/`.
- Adding espresso-contrib, UI Automator or any other test dependency without the owner's
  agreement.

## Open Questions

None for the owner. QB1 is answered (a), and DB1-DB5 are agreed (gate fnr-jcnhb). Two points the
design left to this spec are settled here and stay open only for planning to choose the
mechanism:

- REQ-007: how the sleep timer holder avoids the stray FAILURE toast when the timer fires with
  its screen open. The behaviour is fixed; the mechanism is not.
- REQ-015: whether espresso-core can drive the platform pickers, or a picker seam on
  `SettingsPlatform` is needed.
