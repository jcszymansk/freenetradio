# Design candidate: the sleep timer and the equaliser as Compose screens (stage 5 build B)

- Source bead: fnr-hkpbe (stage 5 build B), input convoy fnr-n17w3, target branch
  `fnr/sleep-timer-eq`
- Workflow root: fnr-wihtn; lane bead: fnr-8kjch (iteration 1)
- Approval mode: interactive
- Parent design: the approved stage 5 design (workflow fnr-qrmws, gate fnr-y3xhu, 2026-11-27),
  now in the repository at `docs/build/fnr-qrmws/design.md`. Section 2 (placement table) and
  section 7 (build B) of that design are binding here, and nothing below reopens them.
- Approval status: **approved** by the owner on 2026-11-28 (gate fnr-jcnhb): QB1 (a), DB1-DB5
  agreed as written.

## Checklist state

1. Project context inspected: done (see "Context found"). Build A has landed on master (6092ab3),
   so the screen host, the choice sub-screen and the notice port it introduced exist, and this
   design builds on them.
2. Visual companion: **not offered**. The layout is already fixed by the approved section 7 and the
   `msgsched-edit` reference (date and time `PickerField`s under a `FieldLabel`), and the one open
   question (QB1, the date format) is a text choice. The owner declined the companion in builds
   fnr-pi6ap, fnr-8i7gz and fnr-qrmws.
3. Clarifying questions: one, QB1, queued below for the approval lane. The other points the bead
   leaves open are settled from the code and the parent design, and are listed as differences
   DB1-DB5 for the owner to agree to.
4. Approaches: three, with a recommendation (see "Approaches").
5. Design sections: drafted below at the depth this build needs.

## Requested outcome

From the main overflow and from the Now playing overflow, Sleep timer and Equalizer open as
Compose screens on build A's `ScreenStack` and work as the dialogs did. The sleep timer's time
follows the system 12/24-hour setting. `SleepTimerDialog`, `DatePickerFragment`,
`TimePickerFragment`, `EqualizerDialog`, `EqualizerPresenter`/`EqualizerPresenterImpl`,
`dialog_sleep_timer` and `dialog_eq` are deleted.

## Decided already (stage 5 design and fnr-hkpbe)

- Screens and sub-screens only, no bottom sheets (Q3, D1). New screens are `Destination`s on
  build A's `ScreenStack`, with no navigation library (Q2).
- Sleep timer: `SettingSwitchRow` "Sleep timer" and, while it is on, `FieldLabel` DATE and TIME
  `PickerField`s that open the platform date and time pickers. Leaving the screen arms or disarms
  the timer through `SleepTimerModel.updateTimer`, and a failure is reported as it is today.
- Equaliser: the preset choice rows (build A's choice sub-screen), then a `KeyValueTable` of band
  frequency to level in dB, mono and display-only. One line "Equalizer not available" when there
  is no equaliser state. The bands stay non-editable.
- Stored settings keep their keys and meanings. Android Auto, `OpenRadioService`, the browse tree
  and the `MediaId`s do not change. Nothing under `console-design/` is edited.
- Each build deletes the dialogs, layouts, `clearDialogs` lines and `JourneyDialogs` uses it
  replaces (Q16). `BaseDialogFragment`, `clearDialogs` and `showDialog` stay until build D.

## Context found

- **Entry points.** `MainActivity.onOverflow` maps `OverflowItem.SLEEP_TIMER` and `EQUALIZER` to
  `showDialog(...)`. `onPlayerMenu` does the same for `PlayerMenuItem.SLEEP_TIMER` and
  `EQUALIZER`. `UiUtils.clearDialogs` holds a line for each of the two dialogs.
- **Build A's host.** `ScreenStack` (`common-ui/.../presenter/screen`) holds `Destination`s and
  tells `LeaveListener`s about each popped destination before it publishes the new top. Popping
  is a leave, and an activity recreation pops nothing. `MainActivity.setContent` renders
  `DestinationScreen(top, ...)` over Now playing and the main screen, and system back goes through
  `screens.backThen(mModel::back)`. Because Now playing's state lives in `MainScreenModel`, popping
  a destination that was opened from Now playing returns to Now playing. The state holders come
  in a `SettingsModels` bundle that the registry builds once. `SettingsNotices` shows a
  `Notice.SUCCESS`/`FAILURE` as the old toast.
- **Choice sub-screen.** `ChoiceScreen(title, rows, onChoose, onBack, footer)` in
  `app/.../view/settings/ChoiceScreen.kt`: a back arrow and the title, then hairlined
  `ChoiceRow`s with the selected label in accent, and an optional footer item at the end of the
  same `LazyColumn`. What happens after a tap is up to the caller. Its KDoc already names build B
  as a user.
- **SleepTimerDialog.** On open it reads `isEnabled()`, calls `updateTime(enabled)` (the editing
  calendar is set to the stored date when the timer is on, and to now when it is off), and shows
  date `yyyy-MM-dd` and time `hh:mm`. `hh:mm` is a 12-hour clock without AM/PM, so 15:00 shows as
  `03:00`. Toggling calls `setEnabled` at once, which stores the flag and cancels a running timer
  when it is turned off, and shows or hides the date and time. The pickers are `DialogFragment`s
  opened **at the current date and time**, not at the shown value. The date picker's minimum is
  now. They find the dialog through `findDialog` and call `setDate`/`setTime`. `onDetach` calls
  `updateTimer(getTimestamp(), enabled)` and shows the `failure` toast when that returns false.
  `onDetach` also runs on an activity recreation, so **rotating the phone arms the timer
  today**.
- **SleepTimerModel** (`:common`) holds the editing calendar and the stored flag and date, and its
  monitor makes `init`/`setEnabled`/`updateTimer` atomic. A time in the past is refused: the
  earlier timer, if any, keeps running, and otherwise the stored flag goes off. Turning the timer
  on without picking a time leaves the calendar at "now", which has passed by the time the user
  leaves, so that is refused and reported as a failure. This is today's behaviour and stays.
- **EqualizerDialog** shows the "not available" text when `hasEqualizerState()` is false, which
  happens when the stored state is empty. Otherwise it shows a preset spinner and, for each band,
  `centerFrequency / 1000` + " Hz" and a **disabled** SeekBar between the range labels
  (`range / 100` dB). It never shows a band's own level as a number. Choosing a preset calls
  `EqualizerPresenterImpl.selectEqualizerState`, which sets `currentPreset`, saves the state and
  calls `EqualizerLayer.applyState`. When a live `Equalizer` exists, that applies the preset,
  stores the resulting state and calls back with it, and the bands redraw. When there is none, it
  logs and calls nothing back, so the stored preset changes and the bands stay as they were. The
  spinner fires once on open for the current preset, so opening the dialog re-applies it.
- **EqualizerPresenter** has no users besides `EqualizerDialog` and its registry wiring
  (`DependencyRegistryCommonUi.sEqualizerPresenter`, `inject(EqualizerDialog)`), so it is deleted.
- **Strings.** `eq_not_available` ("Equalizer is not available"), `main_menu_sleep_timer`,
  `date_lbl`, `time_lbl`, `equalizer_presets_label`, `eq_label` and `failure` exist. After the
  layouts go, any of them left unused are deleted, and so are the `find*` View helpers in
  `UiUtils`/extensions that nothing calls any more.
- **DESIGN.md.** Data (times, dates, key-value tables) is set in mono. Times follow
  `DateFormat.is24HourFormat`, and `h:mm a` is never hard-coded. Dates "in lists" read "Thu 12 Nov",
  and in detail tables they are ISO-like. The `msgsched-edit` reference shows a date `PickerField`
  "Thu 12 Nov" beside a time `PickerField` "14:00" under one `FieldLabel`. `KeyValueTable`
  upper-cases its keys.
- **Tests.** Neither dialog is driven by any journey or Roborazzi test today. `SleepTimerModelImplTest`
  (instrumented) covers the model. The coverage gate lists build A's `presenter/screen` and
  `presenter/settings` classes in `gradle/pure-core-coverage.tsv`. Only espresso-core is on the
  androidTest classpath: there is no espresso-contrib and no UI Automator.

## Constraints

- console-design rules and components only (`SettingSwitchRow`, `FieldLabel`, `PickerField`,
  `KeyValueTable`, `SectionHeader`, build A's `SubScreenBar`/`SettingsFrame`/`ChoiceScreen`). No
  edits under `console-design/`.
- No DI framework: the state holders are built by the registry and handed over through the
  existing `SettingsModelsDependency`.
- Hand-written fakes and no network. Roborazzi baselines in dark and light, which the owner
  reviews against DESIGN.md and `msgsched-edit`.
- `./gradlew test assembleDebug :app:assembleDebugAndroidTest` and `./gradlew check` pass, and
  the instrumented journeys pass on an offline, cleared emulator.

## Non-goals

- Editable equaliser bands, a slider, or any new equaliser feature.
- A default sleep time (for example "in 30 minutes") or any other new sleep timer feature. Turning
  the timer on and leaving without picking a time fails as it does today.
- Now playing's sleep and EQ rows or ghost buttons (fnr-dm6fz), and the `SleepTimerModel` and
  `EqualizerLayer` APIs, which stay as they are.
- Renaming build A's `SettingsModels` or moving its screens out of `view/settings`.

## Approaches

**A. Two destinations and two state holders on build A's host (recommended).** Add
`Destination.SleepTimer` and `Destination.Equalizer`. Two small `@MainThread` state holders in
`:common-ui` each expose a `StateFlow`: `SleepTimerScreenModel` over `SleepTimerModel` and
`SettingsNotices`, and `EqualizerModel` over `EqualizerLayer`. Both push their destination, and
the sleep timer one is a `LeaveListener`. They join the `SettingsModels` bundle, and
`DestinationScreen` renders them. The activity's platform part supplies only the platform
pickers and the 12/24-hour formatting.
- For: the same shape as build A's User agent and Buffering screens. The leave rule is the
  `ScreenStack` leave, so a rotation no longer arms the timer. The logic runs in JVM tests with
  fakes, and the screens render from fixed state in Roborazzi.
- Against: `SettingsModels` now also carries two holders that are not settings. The name is
  build A's; renaming it is outside this build.

**B. Screens that keep their logic in the composition.** The screens call `SleepTimerModel` and
`EqualizerLayer` from `remember`ed state and arm the timer in a `DisposableEffect`.
- For: fewer classes.
- Against: dispose runs on rotation, which is today's bug again. The logic can only be tested
  under Robolectric or on a device, and the pattern differs from build A's.

**C. Keep the presenter.** Turn `EqualizerPresenter` into the equaliser's state holder and give
the sleep timer a matching presenter in `view/dialog`.
- For: smaller diffs in the registry.
- Against: the presenter's callback API mutates the state it is given, it lives in a package that
  build D empties, and the bead asks for it to be deleted when unused.

Recommendation: **A**.

## Design

### 1. Wiring

- `Destination` gains `data object SleepTimer` and `data object Equalizer`, and its KDoc drops
  "later builds add the sleep timer, the equalizer".
- `SettingsModels` gains `sleepTimer: SleepTimerScreenModel` and `equalizer: EqualizerModel`,
  built in `DependencyRegistryCommonUi` next to build A's holders. The registry's
  `sEqualizerPresenter`, its `EqualizerPresenterImpl` construction and `inject(EqualizerDialog)`
  are removed.
- `MainActivity.onOverflow`: `SLEEP_TIMER -> mSettings.sleepTimer.open()` and
  `EQUALIZER -> mSettings.equalizer.open()`. `onPlayerMenu` gets the same two lines. The menus
  themselves are unchanged (D6 left Sleep timer and Equalizer in the main overflow).
- `SettingsActions` gains the sleep timer and equaliser actions (switch, open date picker, open
  time picker, choose preset). `SettingsPlatform` forwards them to the holders, as it does for
  build A's actions.
- `UiUtils.clearDialogs` loses its `SleepTimerDialog` and `EqualizerDialog` lines.
- The state holders go in new packages `presenter/timer` and `presenter/eq` in `:common-ui`. Every
  class there with a branch or 20 lines is listed in `gradle/pure-core-coverage.tsv` with its test
  class, as build A did, even though a package with nothing listed is not checked automatically.

### 2. Sleep timer screen

Layout, top to bottom: `SubScreenBar` with a back arrow and "Sleep timer"; `SettingSwitchRow`
"Sleep timer"; while the switch is on, two labelled fields side by side, as in `msgsched-edit`:
`FieldLabel` DATE above a date `PickerField` (calendar icon) and `FieldLabel` TIME above a time
`PickerField` (clock icon). The values are mono. While
the switch is off, nothing is shown below it.

`SleepTimerScreenModel(timer: SleepTimerModel, screens: ScreenStack, notices: SettingsNotices)`:

- **State:** `SleepTimerState(enabled: Boolean, time: Long)`, where `time` is the editing
  calendar's timestamp, plus `picker: TimerPicker?` (`DATE`, `TIME` or none). The picker is held
  in the state so a rotation shows the same picker again.
- **`open()`:** reads `isEnabled()`, calls `updateTime(enabled)` (unchanged: the stored date when
  on, now when off), publishes the state and pushes `Destination.SleepTimer`.
- **`setEnabled(on)`:** calls `timer.setEnabled(on)` at once, as the toggle does today (it stores
  the flag, and switching off cancels a running timer), and publishes.
- **`openDatePicker()` / `openTimePicker()` / `pickerClosed()`:** set or clear `picker`.
- **`setDate(y, m, d)` / `setTime(h, min)`:** call the model, clear `picker` and publish the new
  `getTimestamp()`.
- **`onLeave(Destination.SleepTimer)`:** `if (!timer.updateTimer(timer.getTimestamp(),
  state.enabled)) notices.show(Notice.FAILURE)`, which is the dialog's `onDetach` rule with the
  same toast. It also clears `picker`. Other destinations are ignored.

**Pickers.** The app opens the platform `android.app.DatePickerDialog` and `TimePickerDialog`
directly, not through fragments. A composable effect keyed on `state.picker` shows the dialog
while the key is set. On dispose it removes its listeners and then dismisses the dialog, so a
rotation does not leak the window and does not count as a cancel. The new activity then shows
the picker again. Set and cancel go to `setDate`/`setTime`/`pickerClosed`. The date picker keeps
today's minimum (now). Both pickers open **at the date and time shown in the field** (DB1). The
time picker's 24-hour flag comes from `DateFormat.is24HourFormat(context)`, as it does today.

**Formatting** lives in the app module, because it needs the system settings. A small
`TimerTexts` built from the `Context`:
- time: `DateFormat.getTimeFormat(context)`, the platform formatter that follows the system
  12/24-hour setting and the locale. This replaces `hh:mm`.
- date: `DateFormat.getBestDateTimePattern(locale, "EEEdMMM")`, for example "Thu 12 Nov", in the
  locale's order (QB1 (a)).

The screen composable takes the formatted strings, so Roborazzi renders fixed text in both
formats.

### 3. Equaliser screen

`EqualizerModel(layer: EqualizerLayer, screens: ScreenStack)`:

- **State:** `EqualizerScreenState` is either `Unavailable` or `Available(presets: List<String>,
  current: Int, bands: List<Band>)`, where `Band(frequencyMilliHz: Int, levelMilliBel: Short)`.
  It is built from a copy of `EqualizerState`, so nothing in it is mutable.
- **`open()`:** `layer.isInit()` decides between `Unavailable` and `Available(loadState())`. The
  state is published and `Destination.Equalizer` is pushed. Opening applies nothing (DB3).
- **`choose(index)`:** a tap on the selected preset does nothing. Otherwise it does what
  `EqualizerPresenterImpl` did: load the state, set `currentPreset`, `saveState`, then
  `applyState`. The selection is published at once. The bands are published from the callback's
  state when a live equaliser answers, and stay as they were when none does (today's behaviour).
- The screen stays open after a tap (DB2).

Layout: build A's `ChoiceScreen` titled "Equalizer", one `ChoiceRow` per preset with the selected
row in accent, and as its footer a `SectionHeader` "BANDS" and a `KeyValueTable`. Each table row
has the key `"${frequencyMilliHz / 1000} Hz"` (today's text, shown upper-cased by the table) and
the value as the level in dB with a sign and one decimal, for example `+3.0 dB`, `0.0 dB`,
`-1.5 dB`. The dialog never showed a band's own level as a number, so this is the one new value
(DB4). The two formatting functions are pure and live beside the model. When the state is
`Unavailable`, the screen shows the bar and one body line in `textSecondary` from
`eq_not_available`.

### 4. Deletions

`SleepTimerDialog`, `DatePickerFragment`, `TimePickerFragment`, `EqualizerDialog`,
`EqualizerPresenter`, `EqualizerPresenterImpl`, `dialog_sleep_timer.xml`, `dialog_eq.xml`, their
`clearDialogs` lines, their registry wiring, and any strings, ids and View-lookup helpers
(`findToggleButton`, `findSpinner`, `findLinearLayout`, ...) that nothing uses after these
deletions. No `JourneyDialogs` use refers to these dialogs, so `JourneyDialogs` is unchanged.

### 5. Error handling

- A refused sleep time shows the same `failure` toast through `SettingsNotices`, once per leave.
  Storage follows `SleepTimerModel`'s existing rules, which do not change.
- `applyState` failures are logged inside `EqualizerLayerImpl` and call nothing back. The screen
  then keeps showing the selected preset and the previous bands, as the dialog did. No new
  message.
- A destination opened while the other is on top simply goes on top of it, because `push` adds to
  the stack. Back returns through the stack in order.

### 6. Testing

- **JVM (`:common-ui`)**
  - `SleepTimerScreenModelTest` uses a recording fake `SleepTimerModel` and covers: open with the
    timer on and off (what `updateTime` gets, and the state); the switch storing at once; date and
    time setting and clearing the picker; leave calling `updateTimer` with the shown time and the
    switch value; a refused time showing one FAILURE; no leave on other destinations; and the
    picker kept until it is closed.
  - `EqualizerModelTest` uses a fake `EqualizerLayer` and covers: unavailable; available with
    presets and bands; choose saving and applying with the new preset; bands updated from the
    callback and kept when there is no callback; a tap on the selected preset doing nothing;
    opening applying nothing.
  - The level and frequency formatting, at the range bounds, at zero, and for half-dB values.
  - The new classes are listed in `gradle/pure-core-coverage.tsv`.
- **Robolectric (`:app`)**: `TimerTexts` with the 24-hour setting on and off, set through
  Robolectric's settings shadow, under a fixed locale and time zone.
- **Roborazzi, dark and light**: sleep timer off; on with 24-hour text; on with 12-hour text;
  equaliser available, scrolled to show the bands; equaliser not available. The owner reviews them
  against DESIGN.md and `msgsched-edit`.
- **Instrumented (offline, cleared emulator)**, a new `SleepTimerEqualizerJourneyTest`:
  - Sleep timer and Equalizer open from the main overflow and from the Now playing overflow, and
    back returns to the screen they were opened from.
  - Switching the sleep timer off and leaving stores it as off.
  - Picking a future date and time and leaving arms it: storage says on with that time. The test
    switches it off again before it ends.
  - Rotating with the sleep timer screen up arms nothing.
  - With no equaliser state (a cleared device), the equaliser screen shows the "not available"
    line.

  The platform pickers are driven with espresso-core alone: a `ViewAction` that calls
  `DatePicker.updateDate`/`TimePicker.setHour/Minute`, then a click on `android.R.id.button1`. If
  that proves unreliable, the planner may add a picker seam to `SettingsPlatform`, as build A did
  for the document launchers.

## Differences from today's behaviour (agreed by the owner, 2026-11-28)

- **DB1. The pickers open at the shown date and time,** not at the current ones. The value the
  user sees is the value they edit.
- **DB2. Choosing a preset keeps the Equalizer screen open,** unlike build A's choice
  sub-screens, which return after a tap. The band table on the same screen shows the result, and
  the approved section 7 puts both on one screen.
- **DB3. Opening the Equalizer applies nothing.** Today the spinner's first callback re-applies the
  current preset every time the dialog opens.
- **DB4. Each band shows its level as a number** (`+3.0 dB`) instead of a disabled SeekBar between
  the range labels. The range labels go.
- **DB5. Rotating with the sleep timer screen open no longer arms the timer.** Only leaving does,
  through back or the bar's back arrow. Today `onDetach` runs on every recreation.

## Question queue (iteration 1; for the owner, one at a time)

**QB1 (sleep timer date format):** "The sleep timer's DATE field shows `2026-11-12` today.
(a) Show it as in the `msgsched-edit` reference, `Thu 12 Nov`, in the locale's order through
`getBestDateTimePattern` (recommended: it matches the reference image of this exact field, and a
sleep timer is nearly always set for today or tomorrow, so the year adds nothing). (b) Keep
`2026-11-12`, DESIGN.md's ISO-like form."

After QB1: "Do you agree to DB1-DB5?"

## Answered questions

- QB1 (sleep timer date format): **(a)**, `Thu 12 Nov` through
  `getBestDateTimePattern(locale, "EEEdMMM")`, in the locale's order.
- DB1-DB5: agreed as written.

## Unresolved questions

None.

## Risks to check in planning

- Driving the platform pickers with espresso-core only (see Testing). Fall back to a seam rather
  than adding espresso-contrib or UI Automator without the owner's agreement.
- `TimePickerDialog` and `DatePickerDialog` must not leak on rotation. Remove the listeners and
  then dismiss in the effect's dispose, and check it with a rotation in the journey.
- `EqualizerLayerImpl.applyState` runs `android.media.audiofx.Equalizer` calls on the caller's
  thread. Today that is the main thread, and it stays the main thread.
- The sleep timer firing while its screen is open finishes the activity through
  `MainScreenPlatform`'s listener, as it does today. `ScreenStack` outlives the activity, so the
  planner must check what happens to a `SleepTimer` destination still on the stack: whether
  anything clears the stack when the activity finishes, and if not, what the leave does when it
  finally pops. `updateTimer` refuses the passed time, and the stored flag is already off, so
  nothing is re-armed, but a stray FAILURE toast is possible. That needs a test, and a fix if it
  shows the toast.

## Acceptance criteria (from fnr-hkpbe)

- Sleep timer and Equalizer open as Compose screens from both overflows and behave as the dialogs
  did, apart from the agreed differences, with the time in the system's 12/24-hour format.
- `SleepTimerDialog`, `DatePickerFragment`, `TimePickerFragment`, `EqualizerDialog`,
  `EqualizerPresenter`(`Impl`), `dialog_sleep_timer` and `dialog_eq` are deleted, with their
  `clearDialogs` lines and registry wiring.
- `./gradlew test assembleDebug :app:assembleDebugAndroidTest` and `./gradlew check` pass. The
  instrumented journeys pass on an offline, cleared emulator. The owner has reviewed the new
  Roborazzi baselines in dark and light against DESIGN.md.
