# Design candidate: station add, edit, remove and sort in Compose (stage 5 build C)

- Source bead: fnr-uo578, build target `fnr/station-actions`
- Workflow root: fnr-orzen; lane bead: fnr-6is43 (iteration 1)
- Approval mode: interactive
- Approval status: **approved** by the owner on 2026-11-29 (gate fnr-d0so2). Q0: no visual
  companion. Q1-Q7: the recommended answer (a) for each, so the design sections stand as drafted.

## Checklist state

1. Project context inspected: done (see "Context found"). The stage 5 design (approved
   2026-11-27, `docs/build/fnr-qrmws/design.md`, sections 2 and 7) and build B's design
   (`docs/build/fnr-wihtn/design.md`) were read; their stage-wide decisions are not reopened.
2. Visual companion: layout questions are still ahead (the row menu, the station form). The owner
   declined the companion in builds fnr-pi6ap, fnr-8i7gz and fnr-qrmws. Each answer covered its
   own build, so the offer is queued again as Q0, in its own message.
3. Clarifying questions: Q1-Q7, one question each, in the order they should be asked. Only
   questions the stage design left open are asked.
4. Approaches: three, with a recommendation (see "Approaches"). Q1 asks the owner to confirm it.
5. Design sections: drafted from the recommended answers (see "Design").

## Requested outcome

Long press on a station row, the "+ Add" FAB, Edit, Remove, Move up and Move down work in
Compose with the Console design, as section 7 of the stage design describes. Adding a station
whose stream works but whose home page cannot be loaded adds it and reports one success that
names the home page problem (fnr-fml). The replaced dialogs, presenters and layouts are deleted.

## Decided already (stage 5 design, fnr-qrmws, and fnr-uo578)

- Screens and sub-screens only, no bottom sheets (Q3, D1). New screens are `Destination`s on
  build A's `ScreenStack`; no navigation library (Q2).
- Long press opens an M3 `DropdownMenu` anchored at the row, in the overflow's look: Edit and
  Remove for local stations, Move up and Move down in sortable lists. The NumberPicker goes. Each
  move sends `CMD_UPDATE_SORT_IDS` with the new position, then reloads (Q13, D7).
- Station form: ✕, "Add station" / "Edit station", Save. Fields NAME, STREAM URL, HOME PAGE,
  IMAGE (`PickerField`, `ACTION_GET_CONTENT`), COUNTRY and GENRE (`PickerField`s opening the
  choice sub-screen), and a switch row "Add to favourites". Required fields are checked on Save
  and shown with the stage's error line (Q9, D9: one `textSecondary` line with an outlined error
  icon, build A's `FieldError`).
- The validator's answer is shown once: a failure under the form, a success as one message on
  return, and a warning in that same success message (Q15, fnr-fml).
- Remove stays the one destructive confirmation: an M3 `AlertDialog` under `ConsoleTheme`,
  "Remove <name>?", Remove in `danger`, and Cancel (Q12, D8).
- Stored data keeps its keys and meanings. Android Auto, `OpenRadioService`, the browse tree and
  the `MediaId`s do not change. Nothing under `console-design/` is edited.
- This build deletes the dialogs, layouts, `clearDialogs` lines and `JourneyDialogs` uses it
  replaces (Q16). `BaseDialogFragment`, `UiUtils.clearDialogs`, `MainActivity.showDialog` and
  `JourneyDialogs` itself stay for build D, which still needs them for `SearchDialog`.

## Context found

- **Long press today.** `StationRow` uses `combinedClickable` and calls
  `MainScreenActions.onRowLongClick(rowId)` when `RowState.Station.canLongPress`, which
  `MainScreenModel` sets only on rows of a sortable node (FAV and the locals node,
  `MediaId.isSortable`). `MainActivity.onRowLongClick` asks `mModel.longPressTarget(rowId)` for a
  `StationSettingsTarget(item, parentId, itemsCount)` and opens `RSSettingsDialog` by reflection.
- **RSSettingsDialog** (228 lines) shows the name and logo, Edit and Remove only when the parent
  is `MEDIA_ID_LOCAL_RADIO_STATIONS_LIST`, and for sortable parents a `NumberPicker`
  0..itemsCount starting at the item's sort id. In `onPause`, a changed value is sent as
  `CMD_UPDATE_SORT_IDS` (`OpenRadioStore.makeUpdateSortIdsBundle(mediaId, sortId, parentId)`),
  then `BrowseReload.reload()`. Edit and Remove replace it with `EditStationDialog` or
  `RemoveStationDialog`.
- **Sorting in the service.** `SortUtils.resortIds` gives the moved station the sent sort id and
  numbers the others from 0 in the storage's iteration order, skipping that id. The storage is a
  `TreeSet` ordered by sort id. So the sent value is a position in the list, not an opaque id.
- **Add/EditStationDialog** (`BaseAddEditStationDialog`, 277 lines): name, stream URL, home page,
  an image path field with a browse button (`ACTION_GET_CONTENT` "image/*" through a chooser,
  turned into a file path by `ImageFilePath.getPath`; an empty path toasts `can_not_open_file`),
  country and genre spinners (country *names* from `LocationService.COUNTRY_CODE_TO_NAME`,
  sorted; genres from `AppUtils.predefinedCategories()`), and an "add to favourites" checkbox.
  The spinners always hold a value, so a new station today gets the first country and the first
  genre unless the user changes them. `onResume` asks for the storage permission
  (`READ_MEDIA_IMAGES` on 13+, else `READ_EXTERNAL_STORAGE`) every time the dialog shows, through
  `PermissionChecker.requestExternalStoragePermission(activity, view)`. Results come back as
  toasts; success calls `ServiceCommander.updateBrowseTree()` and dismisses.
- **EditStationDialog** loads the station from `DeviceLocalsStorage` and its favourite state from
  `FavoritesStorage` (through `EditStationPresenter`); an invalid station toasts `failure` and
  disables the button.
- **RadioStationManagerLayerImpl.addRadioStation** wires the validator's `onWarning` and
  `onFailure` both to its own `onFailure`, which is fnr-fml: a bad home page reports a failure,
  then a success for the same add. `editRadioStation` does **not** call the validator: it deletes
  the cached image, rewrites the station through `DeviceLocalsStorage.update` and answers
  "updated successfully" or "Can not update Radio Station". `removeRadioStation` deletes the
  image and the station, then answers.
- **RadioStationValidatorImpl:** an empty name fails with "Radio Station's name is invalid"; a
  url that is not http(s) to a connectable host fails with "Radio Station's url is invalid";
  then the stream is probed (unreachable → failure, worded differently without a network), then a
  non-empty home page (unreachable → warning, "Radio Station's home page is invalid" or "No
  network connection, Radio Station's home page can not be checked"), then success. The answers
  are posted on the UI scope in that order, so a warning always arrives before its success.
- **Presenters:** `AddEditStationDialogPresenter(Impl)`, `EditStationPresenter(Impl)` and
  `RemoveStationDialogPresenter(Impl)` are used only by the dialogs and their registry `inject`
  overloads.
- **Build A/B patterns to follow:** `Destination` (sealed, in `presenter/screen`), the
  `SettingsModels` bundle injected into `MainActivity`, `DestinationScreen` dispatch, the shared
  `ChoiceScreen(title, rows, onChoose, onBack)`, `FieldError`, `SubScreenBar`, `SettingsFrame`,
  `SettingsTags`, `SettingsNotices`/`ToastNotices` (generic success/failure toasts only), and the
  Bluetooth permission request raised as model state and performed by `SettingsPlatform`.
- **Tests:** `LocalStationLifecycleJourneyTest` (add, edit, remove, outlive the activity,
  long press on a FAV row) drives the dialogs through `JourneyDialogs`; `AddStationDialogTest`
  and `EditStationDialogTest` are instrumented dialog tests with hand-written fakes.
  `RadioStationManagerLayerImplTest` and `RadioStationValidatorImplTest` are JVM tests.
- **R8:** `app/proguard-rules.pro` keeps every `BaseDialogFragment` subclass for the reflection in
  `newInstance`; nothing new is loaded by name in this build.

## Constraints

- console-design rules; nothing under `console-design/` is edited. There is no console-design
  menu or dialog component: the menu is M3 `DropdownMenu` and the confirmation M3 `AlertDialog`,
  both under `ConsoleTheme`, as decided.
- No DI framework (`*Dependency` / `configureWith`); no navigation library.
- Tests: hand-written fakes, no network, Roborazzi baselines in both themes that the owner
  reviews against DESIGN.md and the `msgsched-edit-*` reference images (the nearest edit screen).
- New classes with a branch or 20 lines in a package that already holds a listed pure-core class
  are listed in `gradle/pure-core-coverage.tsv`.
- `./gradlew test assembleDebug :app:assembleDebugAndroidTest` and `./gradlew check` pass; the
  instrumented journeys pass on an offline, cleared emulator.

## Non-goals

- Search and the dialog machinery itself (build D).
- Validating edits against the network: editing does not run the validator today and does not
  start to here (Q7).
- Drag-and-drop reordering, or moving a station more than one place per action.
- Changing how a station is stored, its id scheme, the image cache, or the browse tree.
- Long press on rows of non-sortable nodes (search results, countries, genres): it does nothing
  today and still does nothing.

## Approaches (where the station actions' state lives; Q1)

**A. Two small state holders in `:common-ui`, beside the settings models (recommended).**
A new package `presenter/station` holds `StationActionsModel` (the pending remove confirmation,
remove, move) and `StationFormModel` (the form's fields, errors, the save in progress and its
answer). Both are registry singletons added to the `SettingsModels` bundle, so `MainActivity`
receives them the way it receives the sleep timer and the equaliser. `MainScreenModel` only
works out which menu entries a row offers, because it already knows the node on top and its
items. The menu's open/closed state is local to the row composable.
- For: `MainScreenModel` grows by a pure function, not by a feature; the form's logic and the
  fnr-fml rule run in JVM tests with fakes; the form survives rotation because its model does;
  an answer that arrives after rotation still lands.
- Against: a long press now reaches three places (row, `MainScreenModel` for entries, the
  station models for actions), wired in `MainActivity`.

**B. Everything in `MainScreenModel`.** The menu, the confirmation, moves and the form state.
- For: one model owns everything the main screen shows.
- Against: the model passes 650 lines and mixes browse, playback and editing, which build A's
  approach A was chosen to avoid.

**C. Keep the existing presenters and hold the form in composable state.** The Compose screens
call `AddEditStationDialogPresenter` and `EditStationPresenter` and keep fields in
`rememberSaveable`.
- For: the smallest change to `:common-ui`.
- Against: the logic can only be tested on a device; an answer arriving after the activity was
  recreated has nowhere to go; the presenters' `TODO: move business logic here` stays true.

Recommendation: **A**.

## Design (approved 2026-11-29)

### 1. Row menu (long press)

- `RowState.Station.canLongPress: Boolean` becomes `menu: Set<RowAction>`, where `RowAction` is
  `EDIT`, `REMOVE`, `MOVE_UP`, `MOVE_DOWN`. `MainScreenModel` fills it from the node on top: EDIT
  and REMOVE when the node is `MEDIA_ID_LOCAL_RADIO_STATIONS_LIST`; MOVE_UP when the node is
  sortable and the row is not the first station; MOVE_DOWN when it is sortable and the row is not
  the last (Q2). An empty set means long press does nothing, as `canLongPress = false` does now.
  The rule is one pure function, unit-tested.
- `StationRow` keeps `combinedClickable`; long press sets a remembered `expanded` flag and shows
  an M3 `DropdownMenu` anchored at the row, styled as the overflow menus (`OverflowItem`'s menu),
  entries in the fixed order Edit, Remove, Move up, Move down. Remove's label is in `danger`.
  Rotation closes the menu; nothing is lost because the menu holds no state.
- `MainScreenActions.onRowLongClick(rowId)` is replaced by `onRowAction(rowId, RowAction)`.
  `MainActivity` routes it: EDIT → `stationForm.openEdit(mediaId)`; REMOVE →
  `stationActions.askRemove(mediaId, name)`; MOVE_UP/MOVE_DOWN → `stationActions.move(...)`.
  `longPressTarget` and `StationSettingsTarget` are replaced by a `moveTarget(rowId, direction)`
  that returns the media id, the parent id and the new position, or null.
- **Move:** the new position is the row's index among the node's stations minus or plus one.
  `StationActionsModel.move` sends `CMD_UPDATE_SORT_IDS` with
  `OpenRadioStore.makeUpdateSortIdsBundle(mediaId, newPosition, parentId)`, then
  `BrowseReload.reload()`, as `RSSettingsDialog.onPause` does today, so the list redraws in the
  new order and keeps its scroll position.

### 2. Remove confirmation

`StationActionsModel.state.removal: Removal?` (`mediaId`, `name`). `askRemove` sets it; the
`MainActivity` composition shows an M3 `AlertDialog` under `ConsoleTheme` while it is set:
text "Remove <name>?" in `Console.type.body`, a text action "Remove" in `danger`, and "Cancel".
Cancel, back or a tap outside clears it. Remove calls
`RadioStationManagerLayer.removeRadioStation`, clears the state, and on the answer calls
`ServiceCommander.updateBrowseTree()`, as `RemoveStationDialog` does. Because the state lives in
the model, the dialog is still up after rotation.

### 3. Station form

- `Destination.StationForm(mediaId: String?)`: null adds, a media id edits. The FAB calls
  `stationForm.openAdd()`; Edit calls `openEdit(mediaId)`. Both reset the model, fill it (from
  `DeviceLocalsStorage` and `FavoritesStorage` for an edit) and push the destination. A station
  that cannot be loaded (`isInvalid()`) does not open the form; it shows the failure message, as
  the dialog's toast did.
- Screen: `SubScreenBar`-style top bar with ✕, the title "Add station" or "Edit station", and a
  `SmallPrimaryButton` "Save". Then, in a scrolling column, `FieldLabel` + field for NAME,
  STREAM URL (mono, URI keyboard), HOME PAGE (mono, URI keyboard), IMAGE (`PickerField` showing
  the chosen path or "None"), COUNTRY and GENRE (`PickerField`s showing the value or "None"),
  then `SettingSwitchRow` "Add to favourites". A thin accent `ProgressLine` under the top bar runs
  while Save is in progress, and Save does nothing then.
- COUNTRY and GENRE open `Destination.StationChoice(field)` (`field` is `COUNTRY` or `GENRE`),
  rendered with build A's `ChoiceScreen`. COUNTRY lists the country names, sorted, as the
  spinner did; GENRE lists `AppUtils.predefinedCategories()`. The first row of each is "None"
  (Q3). Choosing a row sets the field and returns to the form. The stored values are the same
  strings the spinners stored: the country's name and the genre's text, or empty for None. An
  edited station whose stored country or genre is not in the list shows it as the value, and no
  row is selected.
- IMAGE starts an `ActivityResultContracts.GetContent` launcher for `"image/*"` registered in the
  activity. The answer is turned into a path with `ImageFilePath.getPath`, as today; an empty path
  shows a `FieldError` under IMAGE with `can_not_open_file` instead of a toast. When the storage
  permission is missing, tapping IMAGE first asks for it (Q4), raised as model state and performed
  by the platform class, like build A's Bluetooth request; the picker opens whether or not it is
  granted, as the dialog let the user browse either way.
- **Save:** NAME and STREAM URL must not be blank; each blank one gets a `FieldError` under it
  ("Enter a name", "Enter a stream URL") and nothing is sent. Otherwise the model builds the same
  `RadioStationToAdd` the dialog built and calls `addRadioStation` or `editRadioStation`.
- **Answer:** a failure clears the progress and shows the failure text as a `FieldError` below the
  last field (under the form). A success pops the form, shows the success text once as a toast
  through a new text-carrying notice port, and calls `ServiceCommander.updateBrowseTree()`. ✕ and
  back leave without saving. Leaving while a save is in progress is allowed (Q6): the save
  finishes, a success still shows its one message and refreshes the list, and a failure shows its
  text as a toast because there is no form left to show it under.

### 4. fnr-fml: one answer per add

`RadioStationManagerLayerImpl.addRadioStation` stops wiring `onWarning` to `onFailure`. It keeps
the warning it was given and, on the validator's success, stores the station as now and answers
`onSuccess` with one message: "Radio Station added successfully" alone, or followed by the
warning (Q5). The interface keeps `onSuccess(msg)`/`onFailure(msg)`, so callers stay simple. The
validator's contract ("exactly one of success or failure, plus a warning ahead of the success") is
what makes this safe; a test pins that a warning never produces an `onFailure`. An invalid stream
still fails and stores nothing. Close fnr-fml when this lands.

### 5. Deletions

`RSSettingsDialog`, `BaseAddEditStationDialog`, `AddStationDialog`, `EditStationDialog`,
`RemoveStationDialog`; `AddEditStationDialogPresenter(Impl)`, `EditStationPresenter(Impl)`,
`RemoveStationDialogPresenter(Impl)` and their registry `inject` overloads; the layouts
`dialog_rs_settings`, `dialog_rs_settings_edit_remove`, `dialog_rs_settings_sort`,
`dialog_add_edit_station`, `dialog_remove_station`; strings and ids only they use; their
`clearDialogs` lines; `StationSettingsTarget`, `longPressTarget` and `onRowLongClick`;
`AddStationDialogTest` and `EditStationDialogTest` (replaced by the JVM model tests); and the
station-dialog helpers in `JourneyDialogs`. `MediaItemHelper.getSortIdField` stays: the browse
code and its tests use it.

### 6. Testing

- JVM (`:common-ui`): the row-menu rule (local node, FAV node, first and last row, a single
  station, non-sortable nodes); `moveTarget` positions; `StationActionsModel` (move sends the
  right bundle then reloads; remove asks, cancels, confirms, refreshes); `StationFormModel`
  (add and edit fill-in, the invalid station, None choices, blank NAME and STREAM URL, the image
  path and its failure, the permission request, Save while saving, success pops and notifies
  once, failure under the form, leaving during a save). New classes are listed in
  `gradle/pure-core-coverage.tsv`.
- JVM (`:common`): `RadioStationManagerLayerImplTest` gains the fnr-fml cases with an injected
  fake `RadioStationValidator`: warning then success adds once and answers one success naming the
  home page; failure adds nothing and answers one failure; no warning answers the plain success.
- Roborazzi, dark and light: the row menu for a local station (all four entries) and for a FAV
  row (moves only); the remove confirmation; the form empty, filled in for an edit, with both
  required-field errors, with a validator failure, and while saving; the COUNTRY choice screen
  with None selected. The owner reviews them against DESIGN.md and `msgsched-edit-*`.
- Instrumented (offline, cleared emulator): `LocalStationLifecycleJourneyTest` drives the FAB,
  the form, the row menu and the confirmation by test tag instead of View ids, against a
  `LoopbackHttpFixture` stream as today. New journeys: Move down then Move up on Mine restores the
  order and the stored sort ids; a station whose stream is served and whose home page points at
  `UNREACHABLE_ORIGIN` is added with one success message; back from the form and from a choice
  screen returns where it came from; rotation keeps the form's fields and the confirmation.

## Question queue (iteration 1; for the owner, one at a time, in this order)

**Q0 (visual companion, in its own message):** "Some of what we're working on might be easier to
explain if I can show it to you in a web browser. I can put together mockups, diagrams,
comparisons, and other visuals as we go. This feature is still new and can be token-intensive.
Want to try it? (Requires opening a local URL)"

**Q1 (where the state lives):** "(a) Two small models in `:common-ui`, one for the row actions and
the remove confirmation, one for the station form, held beside the settings models;
`MainScreenModel` only decides which menu entries a row gets (approach A, recommended).
(b) Put all of it in `MainScreenModel`. (c) Keep the dialog presenters and hold the form in
Compose state, tested only on a device."

**Q2 (moves at the ends of the list):** "(a) The first station's menu has no Move up and the last
one's has no Move down; a list with one station offers no moves, so a FAV row of a single station
has an empty menu and long press does nothing (recommended). (b) Show both entries always,
disabled where they cannot apply."

**Q3 (country and genre of a new station):** "Today the spinners always hold a value, so a new
station silently gets the first country (Afghanistan) and the first genre unless changed.
(a) Both start as None and may stay None, which stores an empty value; each choice list starts
with a None row (recommended). (b) Both are required on Save. (c) Keep today's behaviour: start
at the first entry of each list."

**Q4 (storage permission for the image):** "The dialog asks for the photo permission every time
it opens, even when no image is wanted. (a) Ask only when IMAGE is tapped and the permission is
missing, then open the picker (recommended). (b) Ask when the form opens, as today. (c) Never ask;
open the picker and use whatever it returns."

**Q5 (the fnr-fml message):** "A station whose stream works but whose home page cannot be loaded
is added and reported once, as a success. Which text? (a) 'Radio Station added successfully' and
the validator's warning on a second line: 'Radio Station's home page is invalid', or 'No network
connection, Radio Station's home page can not be checked' (recommended: no new texts, and the
no-network case stays distinct). (b) New wording, e.g. 'Station added. Its home page could not be
loaded.'"

**Q6 (leaving during Save):** "Adding a station probes its stream, which can take seconds.
(a) ✕ and back still work while it runs; the add finishes, a success shows its one message and
refreshes the list, and a failure shows as a message (recommended). (b) ✕ and back are blocked
until the answer arrives."

**Q7 (validating edits):** "Editing a station today stores it without probing the stream; only
adding runs the validator. (a) Keep that; the form checks only that NAME and STREAM URL are not
blank before an edit is stored (recommended; out of this build's scope). (b) Run the validator on
edits too, with the same failure and warning handling as an add."

## Answered questions

Answered by the owner on 2026-11-29, all at once, through gate fnr-d0so2:

- Q0: no visual companion.
- Q1: (a) two small models in `:common-ui` (`StationActionsModel`, `StationFormModel`) beside
  the settings models; `MainScreenModel` only decides a row's menu entries (approach A).
- Q2: (a) no Move up on the first station, no Move down on the last; a single-station list
  offers no moves and long press does nothing on it.
- Q3: (a) COUNTRY and GENRE start as None and may stay None (stored empty); each choice list
  starts with a None row.
- Q4: (a) ask for the storage permission only when IMAGE is tapped and it is missing, then open
  the picker.
- Q5: (a) "Radio Station added successfully" with the validator's warning on a second line; no
  new texts.
- Q6: (a) ✕ and back work during Save; the add finishes and reports once.
- Q7: (a) edits are not validated against the network; only NAME and STREAM URL non-blank.

## Unresolved questions

None.

## Risks to check in planning

- The move position assumes the node's stations are shown in storage order with dense sort ids
  0..n-1. Planning must confirm that `MediaItemLocalsList` and `MediaItemFavoritesList` hand the
  rows over in `TreeSet` order and that sort ids are renumbered densely, or send the neighbour's
  sort id instead of the index.
- In FAV, a local station's row offers only moves (its parent is FAV), as RSSettingsDialog did;
  check that the journeys expect that.
- Roborazzi must capture the `DropdownMenu` and `AlertDialog` popups; build A's screenshot tests
  show whether a whole-window capture is already in use.
- `PermissionChecker.requestExternalStoragePermission(activity, view)` takes a View, as the
  Bluetooth request did; reuse build A's activity-level solution.
- `ImageFilePath.getPath` needs a `Context` and a content URI; it stays in the platform class, so
  the model sees only a path or a failure.
- `Destination.StationForm(mediaId)` on a registry `ScreenStack` survives rotation, but not a
  process death; that matches the settings screens.

## Acceptance criteria (from fnr-uo578)

- Long press, the FAB, Edit, Remove, Move up and Move down work in Compose as described, and the
  local station journeys pass on the new screens.
- Adding a station with a working stream and an unreachable home page adds it and reports one
  success that names the home page problem (fnr-fml).
- The replaced dialogs, presenters and layouts are deleted.
- `./gradlew test assembleDebug :app:assembleDebugAndroidTest` and `./gradlew check` pass, the
  instrumented journeys pass on an offline, cleared emulator, and the owner has reviewed the new
  Roborazzi baselines in dark and light against DESIGN.md.
