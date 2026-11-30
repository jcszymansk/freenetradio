# Design candidate: search in the top bar, and the dialog machinery deleted (stage 5 build D)

- Source bead: fnr-baige (stage 5 build D, the last build of the Compose migration), build target
  `fnr/search-cleanup`
- Workflow root: fnr-v757q; lane bead: fnr-cyg8t (iteration 1)
- Approval mode: interactive
- Approval status: **approved** by the owner on 2026-11-29 (gate fnr-bnjbv). Answers: Q0 = no
  (no visual companion), Q1 = a, Q2 = a; differences D1-D4 agreed. Every "(if Q1 = a)" and
  "(if Q2 = a)" below holds.

## Checklist state

1. Project context inspected: done (see "Context found").
2. Visual companion: one look question is ahead (Q2, the empty field's hint). The owner declined
   the companion in builds fnr-pi6ap, fnr-8i7gz and fnr-qrmws. Those answers covered other builds,
   so the offer is queued again as Q0, in its own message.
3. Clarifying questions: queued as Q0-Q2, one question each, in the order they should be asked.
   This headless lane cannot wait for answers, so the approval lane asks them. Everything else is
   fixed by the stage 5 design the owner approved on 2026-11-27 (fnr-qrmws, gate fnr-y3xhu,
   answers Q14 and Q16) and by the bead.
4. Approaches: three, for where the field's state lives, with a recommendation (see "Approaches").
5. Design sections: drafted below, scaled to a small build.

## Requested outcome

Tapping the search icon turns the main top bar into a back arrow and a text field with the
keyboard up. The keyboard's search action runs the search and shows the results as today. An
empty query does nothing; today it shows the toast "Empty Search Query". Back closes the field.

Then the shared dialog code goes: `SearchDialog`, `dialog_search`, `BaseDialogFragment`,
`UiUtils.clearDialogs`, `MainActivity.showDialog` and the `JourneyDialogs` test helper. After this
build the app has no `DialogFragment`; the remove confirmation from build C is a Compose
`AlertDialog` and stays.

## Decided before this build

From the approved stage 5 design (`docs/build/fnr-qrmws/design.md`, sections 1, 2 and 7):

- Search becomes a field in place of the top bar's title, reached from the search icon (Q14 = a).
- Build D deletes `BaseDialogFragment`, `UiUtils.clearDialogs`, `MainActivity.showDialog` and
  `JourneyDialogs`, because it lands last (Q16 = a).
- No navigation library and no bottom sheets; stored settings keep their keys and meanings;
  Android Auto, `OpenRadioService`, the browse tree and the `MediaId`s do not change; nothing under
  `console-design/` is edited here.

## Context found

- **Entry point.** `MainTopBar` (app, `view/main/MainTopBar.kt`) draws `ConsoleTopBar` with the
  title, a back arrow when `canGoBack`, and the search and overflow icons. The search icon calls
  `MainScreenActions.onSearch`, which `MainActivity` implements as
  `showDialog(SearchDialog::class.java.name, SearchDialog.DIALOG_TAG)`.
- **SearchDialog** (common-ui, 74 lines) inflates `dialog_search` (a description, an `EditText`,
  a Search button). The button trims the text, shows `empty_search_msg` as a toast when it is
  empty, else calls `BrowseSearch.search(query)` and dismisses itself. It gets its `BrowseSearch`
  through `BrowseSearchDependency` and `DependencyRegistryCommonUi.injectBrowseSearch`; nothing
  else uses that interface or that injector.
- **The search itself.** `MainScreenModel.search(query)` (it implements the one-method
  `BrowseSearch`) drops any earlier search level from the selected tab's stack and pushes a level
  for `MediaId.MEDIA_ID_SEARCH_FROM_APP` titled with the query. `back()` closes Station details,
  else Now playing, else pops the selected tab. `MainActivity` decides the back order in one
  place: `mSettings.screens.backThen(mModel::back)`, the screen stack first.
- **The shared dialog code.** `MainActivity.showDialog` is now called only for search.
  `UiUtils.clearDialogs` removes only `SearchDialog.DIALOG_TAG`. `UiUtils.kt` also holds
  `View.findButton` and `View.findEditText`, used only by `SearchDialog`. `BaseDialogFragment` has
  one subclass left, `SearchDialog`. `app/proguard-rules.pro` keeps the no-argument constructor of
  every `BaseDialogFragment` subclass for `newInstance`'s reflection. `JourneyDialogs` has no
  callers left. `MediaResourcesManagerTest`'s KDoc names `SearchDialog`.
- **Strings.** `search_description` and `empty_search_msg` (common-ui) are used only by
  `SearchDialog` and its layout. `search_label` exists in both `common` and `common-ui` and is used
  only by `dialog_search`. `main_search` ("Search") labels the icon.
- **ConsoleTextField takes no keyboard options.** Its parameters are value, onValueChange,
  modifier, mono, singleLine, minLines and trailing. It has no `keyboardOptions`,
  `keyboardActions` or placeholder, and the console-design `main` branch (59d23ce, two commits past
  the submodule's 347ed51) has none either. The keyboard's search action cannot be wired through
  it. Build C met the same gap for the URI and number keyboards and answered it with the app-local
  `MonoField` (`view/settings/MonoField.kt`), drawn from the same tokens, whose KDoc says it goes
  "once `ConsoleTextField` takes keyboard options". No console-design bead asks for those options.
- **Tests that touch search.** `JourneyNavigation.search` pushes a search through the model
  directly; `JourneyNavigationTest` and `NowPlayingJourneyTest` use it. No instrumented test opens
  the search dialog. `MainScreenFixtures` (Roborazzi) stubs `onSearch`. Compose journeys find
  nodes by test tag (`MainScreenTags.SEARCH` exists).

## Constraints

- console-design rules: build with its components and tokens, never edit `console-design/`.
- No DI framework; new collaborators use the `configureWith` pattern (none are expected here).
- The pure-core coverage gate: changed classes in listed packages stay covered, and new ones are
  listed or excluded in `gradle/pure-core-coverage.tsv`.
- Tests make no network calls. Journeys run on an offline, cleared emulator.
- `./gradlew check` fails on any pixel difference; new baselines are recorded, checked by eye and
  committed with the change, and the owner reviews them in dark and light.

## Non-goals

- Search suggestions, history, search-as-you-type, or a clear button in the field.
- Changing what a search finds or how its results look.
- Retiring `MonoField`, or any change in the console-design repository from this build.
- Search from Now playing or from the settings screens; they have no search icon today.

## Approaches (where the open field lives)

**A. The model holds whether the field is open; the field holds the text (recommended).**
`MainScreenState` gains `isSearchOpen`. `MainScreenModel` gains `openSearch()`, `closeSearch()`
and `submitSearch(text)`, and `back()` closes an open field before anything else. The typed text
stays in the field's `rememberSaveable`, so a keystroke does not re-emit the whole screen state.
The back order stays in the one place `MainActivity` decides it, the rules (trim, empty does
nothing, close on submit, back closes) get JVM tests, and the open field survives a recreation as
the tabs and stacks do.

**B. All of it in Compose.** `MainTopBar` keeps `open` and the text in `rememberSaveable` and
registers a `BackHandler` while open. This is the least code, but back is then decided in two
places, and the rules can only be tested through Robolectric or a device.

**C. A Search destination on build A's `ScreenStack`.** The field becomes a screen that pops on
back. It reuses the stack's back handling, but the results list would not be under the field, so
the screen would have to draw the main list itself. Too much for a field in a top bar.

## Design

### 1. The field (Q1, Q2)

Tapping the search icon calls `openSearch()`. While `isSearchOpen`, `MainTopBar` draws
`ConsoleTopBar` with the back arrow as `navigation`, an empty title, no actions, and the field
filling the space between them. A `FocusRequester` focuses the field when it appears, which brings
the keyboard up. The field is single-line and sets `ImeAction.Search`; the keyboard's search action
calls `submitSearch(text)`. While empty it shows the hint "Search" in `textTertiary` (if Q2 = a).

The field is `SearchField`, an app-local composable next to `MonoField`, drawn from the same tokens
as `ConsoleTextField` (body type, `surface1`, 1 dp `divider` border, medium shape, accent cursor)
because `ConsoleTextField` takes no keyboard options (if Q1 = a). A follow-up bead in the
console-design rig asks for `keyboardOptions`, `keyboardActions` and a placeholder on
`ConsoleTextField`; once that lands, a FreeNetRadio bead bumps the submodule and deletes
`SearchField` and `MonoField`.

Test tags: `main.search.field` on the field and `main.search.close` on its back arrow.

### 2. Model and data flow

- `openSearch()` sets `isSearchOpen` and emits. Opening an open field does nothing.
- `submitSearch(text)` trims `text`. Empty: nothing changes and the field stays open with the
  keyboard up. Otherwise: closes the field and calls
  `search(trimmed)`, which pushes the search level as today. The top bar then shows the query as
  its title with the back arrow, as today.
- `closeSearch()` clears `isSearchOpen` and emits; the stacks do not change.
- `back()` closes an open field first and returns true. Otherwise it behaves as today.
- The field stays open across a tab change, and the search runs on whichever tab is selected when
  it is submitted, as the dialog did.
- Clearing the app data (the path that empties the stacks) also closes the field.

`MainScreenActions.onSearch()` becomes three actions: `onOpenSearch()`, `onSubmitSearch(text)`
and `onCloseSearch()`; `MainActivity` forwards them to the model. `MainTopBar` takes
`isSearchOpen` from the state.

### 3. Deletions

- `SearchDialog`, `dialog_search`, `BaseDialogFragment`, `MainActivity.showDialog` and its
  `UiUtils` and dialog imports, and the whole of `UiUtils.kt` (`clearDialogs` and the two find
  helpers only `SearchDialog` uses).
- `BrowseSearch` and `BrowseSearchDependency` with `DependencyRegistryCommonUi.injectBrowseSearch`:
  they existed to hand the dialog a narrow view of the model, and the activity already holds the
  model (difference D2). `MainScreenModel.search` stays as a plain method.
- The `BaseDialogFragment` keep rule in `app/proguard-rules.pro`, which would otherwise name a
  class that no longer exists.
- `JourneyDialogs`.
- The strings `search_description`, `empty_search_msg` and both copies of `search_label`, with
  their translations, once a search finds no other use. Planning confirms each string is unused
  before it goes.
- The KDocs that describe the dialog: `MainActivity`'s class comment ("launches the search
  dialog"), `MediaResourcesManagerTest`'s reference to `SearchDialog`, `JourneyNavigation`'s "the
  search field does" (it becomes true), and `BrowseSearch`'s own.

After this build `grep -r DialogFragment app common common-ui` finds nothing outside library code,
and no file names any of the deleted classes or resources.

### 4. Errors and edge cases

- An empty or blank query does nothing (difference D1, already approved as Q14 = a).
- The search fails or finds nothing: shown by the results list as today; this build changes
  nothing there.
- Recreation with the field open: the model keeps it open and `rememberSaveable` keeps the text.
- Settings, Sleep timer, Equalizer and About cannot open while the field is open, because the
  overflow is hidden. Now playing can, from the mini player below the list. Back then closes Now
  playing first and the field second, because `back()` checks the player screen before the field.
  Planning keeps that order and tests it.

### 5. Testing

- **JVM (`:common-ui`, `MainScreenModelTest`):** open and close; submit with `"  jazz  "` pushes
  one search level titled `jazz` and closes the field; submit with `""` and `"   "` changes
  nothing and leaves the field open; a second search replaces the first as today; back with the
  field open closes it and keeps the stack; back with Now playing and the field open closes Now
  playing first; clearing the app data closes the field. `MainScreenModel` stays covered by the
  pure-core gate.
- **Roborazzi, dark and light:** the main screen with the field open and empty (with the hint, if
  Q2 = a) and with typed text. The existing baselines should not change; any that do are
  re-recorded and named in the review.
- **Instrumented (offline, cleared emulator):** a new `SearchJourneyTest` taps `main.search`,
  types `fixture` into `main.search.field`, performs the IME action, and checks that the selected
  tab's stack ends in `MEDIA_ID_SEARCH_FROM_APP`, the top bar shows `fixture`, and the field is
  gone. A second case submits an empty field and checks that nothing changed and the field is
  still there. A third closes the field with system back and then with its arrow. The search runs
  offline, so the results are whatever the offline provider gives; the test asserts the
  navigation, not the results. `JourneyNavigationTest` and `NowPlayingJourneyTest` keep pushing
  searches through the model.

## Differences from DESIGN.md and today's behaviour (each needs the owner's agreement)

- **D1. Empty query does nothing**, where today it shows a toast. Approved as Q14 = a; listed for
  completeness.
- **D2. `BrowseSearch` and `BrowseSearchDependency` are deleted.** The bead says the keyboard's
  action "runs BrowseSearch.search"; this design runs `MainScreenModel.search`, the same method,
  without the interface that only the dialog needed.
- **D3. `SearchField` is app-local** and not a console-design component (if Q1 = a), as
  `MonoField` is.
- **D4. A hint in the empty field** (if Q2 = a). DESIGN.md forbids floating labels; a hint that
  disappears on typing is not one, but DESIGN.md does not mention hints either.

## Question queue (iteration 1; for the owner, one at a time, in this order)

**Q0 (visual companion, in its own message):** "Some of what we're working on might be easier to
explain if I can show it to you in a web browser. I can put together mockups, diagrams,
comparisons, and other visuals as we go. This feature is still new and can be token-intensive.
Want to try it? (Requires opening a local URL)"

**Q1 (the keyboard's search action):** "`ConsoleTextField` takes no keyboard options, so it cannot
offer the keyboard's search key. (a) Draw an app-local `SearchField` from the same tokens, as build
C did with `MonoField`, and file a console-design bead to add keyboard options and a placeholder
to `ConsoleTextField`, after which both app-local fields go (recommended: this build lands on its
own, and the duplication is one small composable with a planned exit). (b) Add the options in
console-design first, bump the submodule, and use `ConsoleTextField` here; this build waits for
that change. (c) Use `ConsoleTextField` with a search icon button in its trailing slot and no
keyboard action."

**Q2 (the empty field):** "(a) The empty field shows the hint 'Search' in `textTertiary`
(recommended: the bar has no title while the field is open, so the hint says what it is for).
(b) No hint; the empty field shows only the cursor."

## Answered questions

None yet.

## Unresolved questions

Q0, Q1 and Q2 above.

## Risks to check in planning

- `ConsoleTopBar` with an empty title still draws an empty `Text` in a weighted row; the field has
  to sit in that space without doubling the padding. If it cannot, the open bar is a `Row` built
  from the same `topBarHeight`, status-bar inset and background, and planning says so.
- Focus and keyboard on a Robolectric screenshot: the keyboard is not drawn, so the baselines show
  the field focused without it.
- `performImeAction` in the journey needs the field to declare `ImeAction.Search`; with Q1 = c the
  journey taps the trailing button instead.
- Deleting the strings: `search_label` exists in two modules, and translations may sit in several
  `values-*` folders.

## Acceptance criteria (from fnr-baige)

- Search runs from the top bar field as described, and the search journeys pass on it.
- `SearchDialog`, `dialog_search`, `BaseDialogFragment`, `UiUtils.clearDialogs`,
  `MainActivity.showDialog` and `JourneyDialogs` are deleted, and nothing references them.
- `./gradlew test assembleDebug :app:assembleDebugAndroidTest` and `./gradlew check` pass, the
  instrumented journeys pass on an offline, cleared emulator, and the owner has reviewed the new
  Roborazzi baselines in dark and light against DESIGN.md.
