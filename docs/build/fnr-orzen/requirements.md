---
schema: gc.build.requirements.v1
workflow:
  id: fnr-orzen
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
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/station-actions/brainstorming/design-candidate.md
      hash: sha256:667e9706cef5b7c30321354656a5b048ab43827f2328bc603a7f561edfa1913d
      ids: [REQ-001, REQ-002, REQ-003, REQ-004, REQ-005, REQ-006, REQ-007, REQ-008, REQ-009, REQ-010, REQ-011, REQ-012, REQ-013, REQ-014, REQ-015, REQ-016]
    - path: docs/build/fnr-qrmws/design.md
      hash: sha256:37074054bd4a36ebc79b7d5ca4287d6ac36a887d95f67aa6954c4fe888f2a66c
    - path: beads/fnr-uo578
      hash: bead:fnr-uo578
    - path: beads/fnr-fml
      hash: bead:fnr-fml
    - path: beads/fnr-d0so2
      hash: bead:fnr-d0so2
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

# Station add, edit, remove and sort in Compose (stage 5, build C): requirements

| Field | Value |
|-------|-------|
| Source bead | fnr-uo578 (stage 5 build C of the Compose migration); fixes fnr-fml (TASK-038) |
| Workflow root | fnr-orzen (`superpowers-lite-build`), input convoy fnr-f23h9 |
| Target branch | `fnr/station-actions`, from `origin/master` at 73aa8432 (build B merged) |
| Approved design | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/station-actions/brainstorming/design-candidate.md` |
| Design approval | gate fnr-d0so2, 2026-11-29: "Q0 = no (no visual companion). Q1-Q7: the recommended answer (a) for each, as written in the design candidate. Verdict: approve." |
| Parent design | stage 5 design, `docs/build/fnr-qrmws/design.md` in the repository; its section 2 (placement table) and section 7 (build C) are binding |
| Approach | A: `StationActionsModel` and `StationFormModel`, two `@MainThread` state holders in a new `:common-ui` package `shared/presenter/station`, held in the `SettingsModels` bundle; `MainScreenModel` only decides a row's menu entries |
| Scope | Build C of four (A → B → C → D). D (search and the shared dialog machinery) is fnr-baige; this build files no beads for it |
| Repository mirror | none; see "Spec location" below |

### Spec location

This artifact is the spec. It is not mirrored under `docs/superpowers/specs/` in the repository:
the only checkout this lane can reach is `master`, which nothing but the owner's merge may move,
and the `commit-docs` step of this build commits lasting documents to `fnr/station-actions`.

### Coverage

| ID | Requirement | Status |
|----|-------------|--------|
| REQ-001 | State holders, destinations and wiring | covered |
| REQ-002 | Which menu entries a row offers | covered |
| REQ-003 | Row menu display and routing | covered |
| REQ-004 | Move up and Move down | covered |
| REQ-005 | Remove confirmation | covered |
| REQ-006 | Opening the station form | covered |
| REQ-007 | Station form layout | covered |
| REQ-008 | Country and genre choice screens | covered |
| REQ-009 | Image picker and storage permission | covered |
| REQ-010 | Save: required fields and the request | covered |
| REQ-011 | The answer to a save, and leaving during one | covered |
| REQ-012 | fnr-fml: one answer per add | covered |
| REQ-013 | Deleted View code and resources | covered |
| REQ-014 | JVM tests and the coverage gate | covered |
| REQ-015 | Screenshots and instrumented journeys | covered |
| REQ-016 | Verification commands and visual review | covered |

## Problem Statement

Builds A and B (merged into `master`, last at 73aa8432) moved Settings, its sub-screens, the
sleep timer and the equaliser to Compose screens on a `ScreenStack`. Adding, editing, removing
and sorting local stations still go through View dialogs opened by reflection through
`showDialog`: a long press on a station row opens `RSSettingsDialog`, which offers Edit and
Remove for local stations and a `NumberPicker` for the sort position; the "+ Add" FAB opens
`AddStationDialog`; Edit and Remove open `EditStationDialog` and `RemoveStationDialog`. These
dialogs break `console-design/DESIGN.md`, report every outcome as a toast, ask for the photo
permission every time the add/edit dialog opens, and give a new station the first country
(Afghanistan) and the first genre unless the user changes the spinners.

Adding a station has a defect too (fnr-fml): `RadioStationManagerLayerImpl.addRadioStation`
wires the validator's `onWarning` to its own `onFailure`, so a station whose stream works but
whose home page cannot be loaded is reported as a failure and then, from the same run, as a
success.

This build moves these actions to Compose: a row menu on long press, a station form screen with
its choice sub-screens, and a confirmation dialog for Remove. It fixes fnr-fml by reporting one
success that names the home page problem, and deletes the dialogs, presenters and layouts it
replaces.

## W6H

- **Who:** phone and tablet users of FreeNetRadio who keep their own stations ("Mine") or sort
  their favourites. Android Auto users are unaffected.
- **What:** a long-press `DropdownMenu` on station rows (Edit, Remove, Move up, Move down); a
  station form `Destination` with NAME, STREAM URL, HOME PAGE, IMAGE, COUNTRY, GENRE and "Add to
  favourites"; COUNTRY and GENRE choice sub-screens; a Remove `AlertDialog`; one answer per add;
  deletion of the dialogs, presenters and layouts they replace.
- **When:** this build, on `fnr/station-actions`, after build B. Build D follows as its own
  build.
- **Where:** the state holders in a new `:common-ui` package `shared/presenter/station`;
  `Destination`, `SettingsModels` and the registry in `:common-ui` `shared/presenter/screen` and
  `shared/dependencies`; `RowState`, `MainScreenActions` and `MainScreenModel` where they are now;
  `RadioStationManagerLayerImpl` in `:common`; composables, the platform launchers and
  `MainActivity` in `:app`; screenshot tests in `app/src/test`; journeys in `app/src/androidTest`;
  deletions in `:common-ui` `shared/view/dialog/`, `shared/presenter/`, `res/layout/` and the
  registry.
- **Why:** fnr-uo578: the third step of stage 5, so the station actions follow DESIGN.md, and
  fnr-fml, so the user is no longer told an added station failed.
- **Which:** approach A of the approved design and answers Q2-Q7 (a), as agreed at gate fnr-d0so2.
- **How:** a long press shows the entries `MainScreenModel` computed for the row. Each entry
  goes through `MainActivity` to a state holder: `StationActionsModel` sends moves and holds the
  pending removal; `StationFormModel` fills, validates and saves the form and pushes and pops its
  destinations. Platform work (image picker, permission request, path conversion, toasts) is done
  by an `:app` platform class the holders talk to through ports, as build A's settings screens do.

## User Stories

- **US-1.** As a listener, I tap "+ Add", fill in a name and a stream URL, save, and the station
  appears in Mine with one "added" message.
- **US-2.** As a listener, I add a station whose stream works but whose home page cannot be
  loaded, and I am told once that it was added and that its home page could not be checked, not
  that it failed.
- **US-3.** As a listener, I long-press one of my stations, choose Edit, change its fields, save,
  and see the change in the list.
- **US-4.** As a listener, I long-press one of my stations, choose Remove, confirm "Remove
  <name>?", and the station is gone; Cancel, back or a tap outside keeps it.
- **US-5.** As a listener, I long-press a station in Mine or Favourites and move it up or down
  one place; the list redraws in the new order and stays where I was scrolled.
- **US-6.** As a listener, I leave COUNTRY and GENRE as None when I do not care, or pick them
  from a list that starts with None.
- **US-7.** As a listener, I am asked for the photo permission only when I tap IMAGE.
- **US-8.** As a listener, I am told under the field when NAME or STREAM URL is empty, and under
  the form when the station cannot be added.
- **US-9.** As a listener, I rotate the phone with the form, a choice screen or the remove
  confirmation open and find them as I left them.
- **US-10.** As a listener, I close the form while a save is still running and still get its one
  answer.

## Technical Stories

- **TS-1.** As a maintainer, I test the row-menu rule, `moveTarget`, `StationActionsModel` and
  `StationFormModel` on the JVM with hand-written fakes of `RadioStationManagerLayer`,
  `DeviceLocalsStorage`/`FavoritesStorage` reads, the command sender, `BrowseReload`,
  `ServiceCommander`, the notice port and the platform port, and a real `ScreenStack`.
- **TS-2.** As a maintainer, I test fnr-fml in `RadioStationManagerLayerImplTest` with an
  injected fake `RadioStationValidator`.
- **TS-3.** As a maintainer, I render the row menu, the confirmation, the form and the choice
  screen in Roborazzi from fixed state, in dark and light.
- **TS-4.** As a maintainer, I find none of the deleted dialogs, presenters, layouts,
  `StationSettingsTarget`, `longPressTarget`, `onRowLongClick`, their `clearDialogs` lines, their
  registry `inject` overloads or their `JourneyDialogs` helpers.
- **TS-5.** As a maintainer, I find the new `shared/presenter/station` classes listed in
  `gradle/pure-core-coverage.tsv` with their owner tests.

## Behavior Requirements

### REQ-001: state holders, destinations and wiring

- A new `:common-ui` package `shared.presenter.station` holds two `@MainThread` state holders,
  `StationActionsModel` and `StationFormModel`. Their public API has no Android View, `Activity`,
  `Context` or Compose type, so they run in JVM tests. Each exposes its state as a `StateFlow`.
- `Destination` gains `StationForm(mediaId: String?)` (null adds, a media id edits) and
  `StationChoice(field)`, where `field` is `COUNTRY` or `GENRE`. The `Destination` KDoc no longer
  names the station form as a later addition; it still names search.
- `SettingsModels` gains `stationActions` and `stationForm`. `DependencyRegistryCommonUi` builds
  both once, next to the other holders, and hands them over through the existing
  `SettingsModelsDependency`. No DI framework is added. `SettingsModels` is not renamed.
- `DestinationScreen` renders both new destinations. The platform work the holders need (image
  picker, storage permission request, content URI to path, text-carrying toasts) is reached
  through ports implemented in `:app`, following build A's `SettingsPlatform` pattern; whether
  that is `SettingsPlatform` itself or a sibling class is a planning decision.
- A new text-carrying notice port shows an arbitrary message as a toast, because the existing
  `SettingsNotices` carries only `Notice.SUCCESS`/`FAILURE`. `SettingsNotices` does not change.
- Stored data keeps its keys and meanings. `RadioStationManagerLayer`'s interface does not
  change: add and edit keep `onSuccess(msg)`/`onFailure(msg)`, and remove keeps its message-less
  `onSuccess()`. Android Auto, `OpenRadioService`, the browse tree and the
  `MediaId`s do not change. Nothing under `console-design/` is edited.

### REQ-002: which menu entries a row offers

- `RowState.Station.canLongPress: Boolean` is replaced by `menu: Set<RowAction>`, with
  `RowAction` = `EDIT`, `REMOVE`, `MOVE_UP`, `MOVE_DOWN`.
- `MainScreenModel` fills `menu` from the node on top, by one pure function:
  - EDIT and REMOVE when the node is `MEDIA_ID_LOCAL_RADIO_STATIONS_LIST`;
  - MOVE_UP when the node is sortable (`MediaId.isSortable`) and the row is not the node's first
    station;
  - MOVE_DOWN when the node is sortable and the row is not the node's last station.
- First and last are counted among the node's station rows only. A sortable node with one
  station gives that row an empty set (Q2 (a)).
- In FAV a local station's row gets moves only, because its parent is FAV, as `RSSettingsDialog`
  did.
- An empty set means long press does nothing, as `canLongPress = false` does now. Rows of
  non-sortable nodes (search results, countries, genres) get an empty set.

### REQ-003: row menu display and routing

- `StationRow` keeps `combinedClickable`. A long press on a row with a non-empty `menu` sets a
  remembered `expanded` flag and shows an M3 `DropdownMenu` anchored at the row, styled as the
  app's overflow menus, under `ConsoleTheme`.
- Entries appear in the fixed order Edit, Remove, Move up, Move down, each only when in `menu`.
  Remove's label is in `Console.colors.danger`.
- Choosing an entry closes the menu and calls `MainScreenActions.onRowAction(rowId, action)`,
  which replaces `onRowLongClick(rowId)`. Tapping outside or back closes the menu and does
  nothing else. Rotation closes the menu; it holds no other state.
- `MainActivity` routes: EDIT → `stationForm.openEdit(mediaId)`; REMOVE →
  `stationActions.askRemove(mediaId, name)`; MOVE_UP / MOVE_DOWN → `stationActions.move(...)`
  with the result of `MainScreenModel.moveTarget(rowId, direction)`.
- `longPressTarget` and `StationSettingsTarget` are deleted; `moveTarget(rowId, direction)`
  returns the media id, the parent id and the new position, or null when the row is unknown or
  the move cannot apply.

### REQ-004: Move up and Move down

- The new position is the row's index among the node's stations minus one (up) or plus one
  (down).
- `StationActionsModel.move` sends `CMD_UPDATE_SORT_IDS` with
  `OpenRadioStore.makeUpdateSortIdsBundle(mediaId, newPosition, parentId)` and then calls
  `BrowseReload.reload()`, as `RSSettingsDialog.onPause` does today. The list redraws in the new
  order and keeps its scroll position.
- A move changes the stored sort ids so that the moved station and its neighbour swap places and
  every other station keeps its place. `SortUtils.resortIds` assigns the sent value to the moved
  station and numbers the rest densely in storage order, so the sent index is the right value
  only if the rows reach the UI in storage order. Planning confirms that `MediaItemLocalsList` and
  `MediaItemFavoritesList` hand rows over in the storage's `TreeSet` order, or sends the
  neighbour's sort id instead; the observable rule above is fixed either way.
- A move is one place per action. Nothing is moved when `moveTarget` returns null.

### REQ-005: remove confirmation

- `StationActionsModel.state.removal: Removal?` (`mediaId`, `name`). `askRemove(mediaId, name)`
  sets it.
- While it is set, the `MainActivity` composition shows an M3 `AlertDialog` under `ConsoleTheme`:
  text "Remove <name>?" in `Console.type.body`, a text action "Remove" in `danger`, and a text
  action "Cancel".
- Cancel, back or a tap outside clears `removal` and changes nothing else.
- Remove clears `removal`, calls `RadioStationManagerLayer.removeRadioStation`, and on its
  callback calls `ServiceCommander.updateBrowseTree()`, as `RemoveStationDialog` does. A remove
  shows no notice: the callback carries no text, and a "removed" message would be a new text
  that only the owner can approve.
- The state lives in the holder, so the dialog is still shown after rotation.

### REQ-006: opening the station form

- The FAB calls `stationForm.openAdd()`; Edit calls `stationForm.openEdit(mediaId)`.
- Both reset the holder's state (fields, errors, save in progress, pending answer) before
  filling it, so nothing from an earlier form remains.
- `openAdd()` starts with every text field empty, IMAGE, COUNTRY and GENRE as None, and "Add to
  favourites" off, then pushes `Destination.StationForm(null)`.
- `openEdit(mediaId)` loads the station from `DeviceLocalsStorage` and its favourite state from
  `FavoritesStorage`, fills NAME, STREAM URL, HOME PAGE, IMAGE, COUNTRY, GENRE and the switch from
  them, then pushes `Destination.StationForm(mediaId)`.
- A station that cannot be loaded (`isInvalid()`) does not open the form: the holder shows the
  `failure` text once through the notice port and pushes nothing.

### REQ-007: station form layout

- Top to bottom: a top bar in build A's `SubScreenBar` style with ✕, the title "Add station" (add)
  or "Edit station" (edit) and a `SmallPrimaryButton` "Save"; a thin accent `ProgressLine` under
  the bar while a save is in progress; then a scrolling column with `FieldLabel` and field for
  NAME, STREAM URL, HOME PAGE, IMAGE, COUNTRY and GENRE, then a `SettingSwitchRow` "Add to
  favourites".
- STREAM URL and HOME PAGE are set in mono and use the URI keyboard.
- IMAGE is a `PickerField` showing the chosen path, or "None". COUNTRY and GENRE are
  `PickerField`s showing the value, or "None".
- Field errors use build A's `FieldError` (one `textSecondary` line with an outlined error icon)
  directly under the field they belong to; a save failure uses it below the last field.
- Only console-design components and builds A and B's app-local screen parts are used.

### REQ-008: country and genre choice screens

- Tapping COUNTRY or GENRE pushes `Destination.StationChoice(COUNTRY)` or `(GENRE)`, rendered with
  build A's `ChoiceScreen(title, rows, onChoose, onBack)`.
- COUNTRY lists the country names from `LocationService.COUNTRY_CODE_TO_NAME`, sorted as the
  spinner sorted them. GENRE lists `AppUtils.predefinedCategories()` in their order.
- The first row of each list is "None" (Q3 (a)). The current value's row is selected; None is
  selected when the field is None.
- Choosing a row sets the field and pops back to the form. Back pops back without a change.
- The stored values are the strings the spinners stored: the country's name and the genre's
  text, or the empty string for None.
- An edited station whose stored country or genre is not in the list shows the stored string as
  the field's value; its choice screen then selects no row. An empty stored value shows None.

### REQ-009: image picker and storage permission

- Tapping IMAGE opens the system content picker for `"image/*"` through an
  `ActivityResultContracts.GetContent` launcher registered in the activity.
- When the storage permission (`READ_MEDIA_IMAGES` on Android 13+, else `READ_EXTERNAL_STORAGE`)
  is missing, tapping IMAGE first asks for it (Q4 (a)); the request is raised as holder state and
  performed by the platform class, as build A's Bluetooth request is. The picker opens after the
  answer whether or not it was granted. When the permission is already held, the picker opens at
  once. Opening the form asks for nothing.
- The picker's URI is turned into a path by `ImageFilePath.getPath` in the platform class, as
  today; the holder receives only a path or a failure.
- A non-empty path sets IMAGE and clears its error. An empty path leaves IMAGE as it was and shows
  a `FieldError` under IMAGE with the `can_not_open_file` text, instead of today's toast.
  Cancelling the picker changes nothing.

### REQ-010: Save: required fields and the request

- Save does nothing while a save is in progress.
- NAME and STREAM URL must not be blank (empty or whitespace only). Each blank one gets a
  `FieldError` under it, "Enter a name" or "Enter a stream URL", and nothing is sent. Errors from
  an earlier Save are cleared when Save is pressed again; editing a field with an error clears
  that field's error.
- Otherwise the holder builds the same `RadioStationToAdd` the dialog built from the fields
  (None stored as the empty string), marks the save in progress, and calls
  `RadioStationManagerLayer.addRadioStation` (add) or `editRadioStation` (edit).
- An edit is not validated against the network (Q7 (a)): only the two non-blank checks apply, as
  `editRadioStation` does not call the validator today.

### REQ-011: the answer to a save, and leaving during one

- **Failure while the form is shown:** the progress clears, the failure text appears as a
  `FieldError` below the last field, and the form stays with its fields as they were.
- **Success while the form is shown:** the form's destination is popped (with any choice screen
  above it), the success text is shown once as a toast through the text-carrying notice port, and
  `ServiceCommander.updateBrowseTree()` is called.
- ✕ and back leave the form without saving.
- **Leaving during a save is allowed** (Q6 (a)): the save is not cancelled. A success still shows
  its one message and refreshes the list; a failure shows its text once as a toast, because there
  is no form left to show it under.
- Each save produces exactly one user-visible answer. An answer that arrives after a rotation is
  handled the same way, because the holder outlives the activity.
- When a new form is opened before an earlier save answers, the earlier answer is still shown once
  as a toast (and a success still refreshes the list), and it does not change the new form's state.

### REQ-012: fnr-fml: one answer per add

- `RadioStationManagerLayerImpl.addRadioStation` no longer wires the validator's `onWarning` to
  `onFailure`. It keeps the warning text and, on the validator's success, stores the station as
  now and calls `onSuccess` once with "Radio Station added successfully", followed on a second
  line by the warning when there was one (Q5 (a)): "Radio Station's home page is invalid" or "No
  network connection, Radio Station's home page can not be checked". No new text is added.
- A warning never produces an `onFailure`. A validator failure (invalid name, invalid url,
  unreachable stream) stores nothing and calls `onFailure` once with the validator's text.
- `editRadioStation` and `removeRadioStation` do not change.
- This relies on the validator's contract: exactly one of success or failure, and any warning
  before the success. `RadioStationValidatorImpl` posts its answers in that order on the UI scope;
  the new tests pin the manager's side of that contract.
- fnr-fml is closed when this build lands.

### REQ-013: deleted View code and resources

- Deleted: `RSSettingsDialog`, `BaseAddEditStationDialog`, `AddStationDialog`,
  `EditStationDialog`, `RemoveStationDialog`; `AddEditStationDialogPresenter` and its `Impl`,
  `EditStationPresenter` and its `Impl`, `RemoveStationDialogPresenter` and its `Impl`, their
  registry fields, construction and `inject` overloads; the layouts `dialog_rs_settings`,
  `dialog_rs_settings_edit_remove`, `dialog_rs_settings_sort`, `dialog_add_edit_station` and
  `dialog_remove_station`; their `UiUtils.clearDialogs` lines; `StationSettingsTarget`,
  `longPressTarget` and `onRowLongClick`; the instrumented `AddStationDialogTest` and
  `EditStationDialogTest`; the station-dialog helpers in `JourneyDialogs`.
- Also deleted: strings, ids, dimensions, drawables and View helpers that nothing uses after these
  deletions. A resource or helper still used elsewhere stays.
- Kept: `MediaItemHelper.getSortIdField` (the browse code and its tests use it);
  `BaseDialogFragment`, `UiUtils.clearDialogs`, `MainActivity.showDialog` and `JourneyDialogs`
  itself, which build D still needs for `SearchDialog`.
- The `BaseDialogFragment` keep rule in `app/proguard-rules.pro` stays for `SearchDialog`. Nothing
  new is loaded by name.

### REQ-014: JVM tests and the coverage gate

- **Row-menu rule** (`:common-ui`): the local node (all four entries in the middle, no Move up on
  the first, no Move down on the last), the FAV node (moves only, including a local station in
  FAV), a single-station sortable node (empty), non-sortable nodes (empty).
- **`moveTarget`:** up and down positions, parent id, null at the ends and for unknown rows.
- **`StationActionsModel`:** move sends the right `CMD_UPDATE_SORT_IDS` bundle, then reloads, in
  that order; remove asks, cancels (nothing removed), confirms (removed, browse tree updated,
  no notice); the removal survives as state until cleared.
- **`StationFormModel`:** add fill-in (empty, None, switch off); edit fill-in from the storages;
  the invalid station (no push, one failure message); None choices and stored values; a stored
  value outside the list; blank NAME and STREAM URL errors and their clearing; the image path and
  its `can_not_open_file` error; the permission request raised only when missing and only on
  IMAGE; Save ignored while saving; success pops and notifies once and updates the browse tree;
  failure shown under the form; leaving during a save (success and failure each answered once);
  a new form opened before an earlier answer.
- **`RadioStationManagerLayerImplTest`** (`:common`) gains, with an injected fake
  `RadioStationValidator`: warning then success stores once and answers one success naming the
  home page; failure stores nothing and answers one failure; success without warning answers the
  plain success; no case calls both callbacks.
- Every new class in `shared.presenter.station` with a branch or 20 lines is listed in
  `gradle/pure-core-coverage.tsv` with its owner test. `verifyPureCoreCoverage` passes.
- Tests use hand-written fakes only and make no network calls.

### REQ-015: screenshots and instrumented journeys

- **Roborazzi baselines, dark and light**, from fixed state: the row menu for a local station
  (all four entries) and for a FAV row (moves only); the remove confirmation; the form empty (add);
  filled in (edit); with both required-field errors; with a validator failure under the form;
  while saving; the COUNTRY choice screen with None selected. The captures must include the
  `DropdownMenu` and `AlertDialog` popups; planning checks whether builds A and B already capture
  the whole window and adds that where needed.
- **Instrumented, offline, cleared emulator:** `LocalStationLifecycleJourneyTest` drives the FAB,
  the form, the row menu and the confirmation by test tag instead of View ids, against a
  `LoopbackHttpFixture` stream as today, and keeps its cases (add, edit, remove, outlive the
  activity, long press on a FAV row, which now shows moves only).
- **New journeys:**
  - Move down then Move up on Mine restores the order shown and the stored sort ids.
  - A station whose stream is served by a `LoopbackHttpFixture` and whose home page points at
    `UNREACHABLE_ORIGIN` is added, appears in Mine, and produces one success message and no
    failure message.
  - Back from the form and from a choice screen returns to the screen it came from.
  - Rotation keeps the form's fields and keeps the remove confirmation shown.
- Fixtures point at no host name, as `AGENTS.md` requires.

### REQ-016: verification commands and visual review

- `./gradlew test assembleDebug :app:assembleDebugAndroidTest` passes.
- `./gradlew check` passes, including `:app:verifyRoborazziDebug` and `verifyPureCoreCoverage`.
- `./gradlew :app:connectedDebugAndroidTest` passes on an emulator with wifi and data disabled and
  the app's data cleared, on the device `ANDROID_SERIAL` names when it is set.
- The new baselines are recorded with `recordRoborazziDebug`, committed with the change that
  caused them, and compared by eye with `console-design/design-reference/png/` (`msgsched-edit-*`
  for the form) in dark and light. The owner reviews them against DESIGN.md before the
  integration branch is merged.

## Example Mapping

**Rule: a row offers only the entries that can apply (REQ-002).**

- Mine holds A, B, C. Long press on B → Edit, Remove, Move up, Move down. On A → Edit, Remove,
  Move down. On C → Edit, Remove, Move up.
- Mine holds only A → long press on A → Edit, Remove.
- Favourites holds X (a Radio Browser station) and M (a local station) → long press on X → Move
  down; on M → Move up. No Edit or Remove for M in Favourites.
- Favourites holds only X → long press does nothing.
- A country's list → long press does nothing.

**Rule: a move swaps the station with its neighbour (REQ-004).**

- Mine shows A(0), B(1), C(2). Move down on B → `CMD_UPDATE_SORT_IDS(B, 2, locals)`, reload →
  A, C, B.
- Then Move up on B → `CMD_UPDATE_SORT_IDS(B, 1, locals)` → A, B, C, stored ids 0, 1, 2.

**Rule: Remove asks once and acts only on confirmation (REQ-005).**

- Long press on "Jazz FM" → Remove → "Remove Jazz FM?" → Cancel → nothing changes.
- Same, rotate with the dialog up → the dialog is still there → Remove → the station is gone and
  the list refreshes, with no notice.

**Rule: required fields are checked before anything is sent (REQ-010).**

- NAME empty, STREAM URL "   " → Save → "Enter a name" under NAME, "Enter a stream URL" under
  STREAM URL; the manager is not called.
- User types a name → the NAME error goes; the STREAM URL error stays until Save or an edit there.

**Rule: an add answers once (REQ-011, REQ-012).**

- Stream reachable, no home page → one toast "Radio Station added successfully"; form closed;
  list refreshed.
- Stream reachable, home page unreachable → one toast "Radio Station added successfully" with
  "Radio Station's home page is invalid" on a second line; no failure shown.
- Same with no network for the home page check → second line "No network connection, Radio
  Station's home page can not be checked".
- Stream unreachable → the form stays; the validator's failure text under the form; nothing
  stored.
- Stream unreachable, user pressed ✕ while saving → one toast with the failure text; nothing
  stored.

**Rule: None is a real choice (REQ-008).**

- New station, COUNTRY and GENRE untouched → stored with empty country and genre.
- Edit of a station stored with genre "Retro" not in the predefined list → GENRE shows "Retro";
  its choice screen selects no row; choosing None stores the empty string.

**Rule: the photo permission is asked only for IMAGE (REQ-009).**

- Permission missing, user opens the form → no prompt. Taps IMAGE → prompt; denies → the picker
  opens anyway.
- Picker returns a URI that `ImageFilePath.getPath` cannot resolve → IMAGE keeps its value;
  "Can not open File" under IMAGE.

**Rule: edits are not probed (REQ-010, Q7).**

- Edit, STREAM URL changed to an unreachable url → Save → stored, one "Radio Station updated successfully" toast;
  no network probe.

## Acceptance Criteria

- **AC-1.** Long press on a station row shows the menu entries of REQ-002, and Edit, Remove, Move
  up and Move down do what REQ-003 - REQ-005 describe, in Compose (REQ-001 - REQ-005).
- **AC-2.** The FAB and Edit open the station form, which fills in, validates, picks image,
  country and genre, and saves as REQ-006 - REQ-011 describe, with one answer per save.
- **AC-3.** Adding a station with a working stream and an unreachable home page adds it and
  reports one success that names the home page problem, and never a failure (REQ-012, fnr-fml).
- **AC-4.** The dialogs, presenters, layouts and helpers of REQ-013 are deleted, and the kept
  machinery for build D is still there (REQ-013).
- **AC-5.** The JVM, Roborazzi and instrumented tests of REQ-014 and REQ-015 exist and pass, and
  the new classes are in `gradle/pure-core-coverage.tsv` (REQ-014, REQ-015).
- **AC-6.** `./gradlew test assembleDebug :app:assembleDebugAndroidTest` and `./gradlew check`
  pass; the instrumented journeys pass on an offline, cleared emulator; the owner has reviewed
  the new baselines in dark and light against DESIGN.md (REQ-016).

## Out Of Scope

- Search and the shared dialog machinery (`BaseDialogFragment`, `clearDialogs`, `showDialog`,
  `JourneyDialogs`, `SearchDialog`): build D, fnr-baige.
- Validating edits against the network (Q7 (a)).
- Drag-and-drop reordering, or moving a station more than one place per action.
- Changing how a station is stored, its id scheme, the image cache, the browse tree, the
  `MediaId`s, Android Auto or `OpenRadioService`.
- Long press on rows of non-sortable nodes, which does nothing today and still does nothing.
- New user-facing texts for the fnr-fml warning (Q5 (a)); new validator rules.
- Surviving process death with the form open (the `ScreenStack` survives rotation only, as for the
  settings screens).
- Anything under `console-design/`; adding test dependencies without the owner's agreement.

## Open Questions

None for the owner: Q0-Q7 are answered at gate fnr-d0so2. Points the design left to planning,
where the behaviour is fixed and only the mechanism is open:

- REQ-004: whether the rows reach the UI in storage order with dense sort ids, so the row index is
  the right position to send, or the neighbour's sort id must be sent instead.
- REQ-001, REQ-009: whether the image picker, the storage permission request and the text notices
  go into `SettingsPlatform` or a sibling platform class; `PermissionChecker` takes a View today,
  so reuse build A's activity-level permission solution.
- REQ-001: where the holders get the `Context` that every `RadioStationManagerLayer` call takes.
  The public API stays free of `Context`; a constructor argument from the registry (which
  `:android-jvm-stubs` can stand in for in JVM tests) and a port are both acceptable.
- REQ-015: how Roborazzi captures the `DropdownMenu` and `AlertDialog` popups.
