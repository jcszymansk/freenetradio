---
schema: gc.build.requirements.v1
workflow:
  id: fnr-v757q
  formula: superpowers-lite-build
methodology:
  pack: superpowers
  name: superpowers-brainstorming
producer:
  formula: superpowers-brainstorming
  stage: write-requirements-spec
  attempt: 2
status: approved
trace:
  upstream:
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/brainstorming/design-candidate.md
      hash: sha256:b38a864cc5d950c87418d90b4c7c5390810729a38979bb130a7e58f931cb109c
      ids: [REQ-001, REQ-002, REQ-003, REQ-004, REQ-005, REQ-006, REQ-007, REQ-008, REQ-009, REQ-010, REQ-011, REQ-012, REQ-013]
    - path: /home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/brainstorming/spec-approval-summary.md
      hash: sha256:ee34a74cf103f1c8d05250e4b2d38c3d6f8c6f2b3b855b435a261b6fce65d1b7
    - path: beads/fnr-g7k87
      hash: bead:fnr-g7k87
    - path: docs/build/fnr-qrmws/design.md
      hash: sha256:37074054bd4a36ebc79b7d5ca4287d6ac36a887d95f67aa6954c4fe888f2a66c
    - path: beads/fnr-baige
      hash: bead:fnr-baige
    - path: beads/fnr-bnjbv
      hash: bead:fnr-bnjbv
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
---

# Search in the top bar, and the dialog machinery deleted (stage 5, build D): requirements

| Field | Value |
|-------|-------|
| Source bead | fnr-baige (stage 5 build D, the last build of the Compose migration) |
| Workflow root | fnr-v757q (`superpowers-lite-build`), input convoy fnr-ai7nd |
| Target branch | `fnr/search-cleanup`, from `origin/master` at 4037ced5 (build C merged) |
| Approved design | `/home/jsz/Devel/jacekszymanski/gcexp/.gc/artifacts/freenetradio/search-cleanup/brainstorming/design-candidate.md` |
| Design approval | gate fnr-bnjbv, 2026-11-29: Q0 = no (no visual companion), Q1 = a (app-local `SearchField` plus a console-design bead), Q2 = a (hint "Search" in `textTertiary`), D1-D4 agreed, verdict approve |
| Parent design | stage 5 design, `docs/build/fnr-qrmws/design.md` in the repository; its section 2 (placement table) and section 7 (build D) are binding, with Q14 = a and Q16 = a |
| Approach | A: `MainScreenModel` holds whether the field is open; the typed text lasts as long as the field is open, held by the model or by state hoisted above the player screens, never only by the field's own `rememberSaveable` (REQ-003) |
| Spec approval | gate fnr-g7k87, 2026-11-29: REQ-002 approved as written; REQ-003 revised at the owner's request (the text is kept while the field is open); everything else approved as written |
| Scope | Build D of four (A → B → C → D); nothing in the migration follows it |
| Repository mirror | none; see "Spec location" below |

### Spec location

This artifact is the spec. It is not mirrored under `docs/superpowers/specs/` in the repository:
the only checkout this lane can reach is `master`, which nothing but the owner's merge may move,
and the `commit-docs` step of this build commits lasting documents to `fnr/search-cleanup`.

### Coverage

| ID | Requirement | Status |
|----|-------------|--------|
| REQ-001 | Search state and operations in `MainScreenModel` | covered |
| REQ-002 | Back order with the field open | covered |
| REQ-003 | The field across tab changes, recreation and screen close | covered |
| REQ-004 | The top bar while the field is open | covered |
| REQ-005 | `SearchField` | covered |
| REQ-006 | Actions and activity wiring | covered |
| REQ-007 | Deleted classes and code | covered |
| REQ-008 | Deleted resources, keep rule and stale KDocs | covered |
| REQ-009 | Follow-up beads for `ConsoleTextField` | covered |
| REQ-010 | JVM tests and the coverage gate | covered |
| REQ-011 | Screenshots | covered |
| REQ-012 | Instrumented journeys | covered |
| REQ-013 | Verification commands and visual review | covered |

## Problem Statement

Builds A, B and C (merged into `master`, last at 4037ced5) moved Settings, the sleep timer, the
equaliser and the station actions to Compose. Search is the last screen element still on the
View dialog machinery: the top bar's search icon calls `MainActivity.showDialog`, which creates
`SearchDialog` by reflection through `BaseDialogFragment.newInstance`. The dialog inflates
`dialog_search` (a description, an `EditText` and a Search button), breaks
`console-design/DESIGN.md`, and answers an empty query with the toast "Empty Search Query".

Because `SearchDialog` is the last subclass of `BaseDialogFragment`, it alone keeps alive the
shared dialog code: `BaseDialogFragment`, `UiUtils.clearDialogs`, `MainActivity.showDialog`, the
proguard keep rule for reflection, the `BrowseSearch` interface with its dependency and injector,
and the `JourneyDialogs` test helper that has no callers left.

This build turns the top bar itself into the search field, as the approved stage 5 design
decided (Q14 = a), and then deletes all of that machinery (Q16 = a). After it the app holds no
`DialogFragment`; the Remove confirmation from build C is a Compose `AlertDialog` and stays.

## W6H

- **Who:** phone and tablet users of FreeNetRadio who search for stations. Android Auto users are
  unaffected: their search goes through the service, which does not change.
- **What:** the search icon opens a field in the main top bar, with a back arrow and the keyboard
  up; the keyboard's search action runs the search; an empty query does nothing; back closes the
  field. `SearchDialog`, `dialog_search`, `BaseDialogFragment`, `UiUtils.kt`,
  `MainActivity.showDialog`, `BrowseSearch`, `BrowseSearchDependency`, the injector, the keep
  rule, `JourneyDialogs` and the dialog-only strings are deleted.
- **When:** this build, on `fnr/search-cleanup`, after build C.
- **Where:** `MainScreenModel` and `MainScreenState` in `:common-ui`
  `shared/presenter/main`; `MainTopBar`, `MainScreenActions`, `MainScreenTags` and the new
  `SearchField` in `:app` `view/main` (or next to `MonoField` in `view/settings`, see REQ-005);
  `MainActivity` in `:app` `view/activity`; JVM tests in `common-ui/src/test`; Roborazzi tests in
  `app/src/test`; journeys in `app/src/androidTest`; deletions in `:common-ui`
  `shared/view/dialog/`, `shared/utils/`, `shared/dependencies/`, `shared/presenter/main/`,
  `res/layout/`, `res/values/`, `:common` `res/values/`, `app/proguard-rules.pro` and
  `app/src/androidTest`.
- **Why:** fnr-baige: the fourth and last step of stage 5, so search follows DESIGN.md and the
  app's dialog machinery goes.
- **Which:** approach A of the approved design, with Q1 = a and Q2 = a, as agreed at gate
  fnr-bnjbv.
- **How:** the search icon calls `MainScreenModel.openSearch()`; `MainTopBar` draws the field
  while `MainScreenState.isSearchOpen`; the field's search action calls `submitSearch(text)`,
  which trims, ignores an empty query, else closes the field and pushes the search level as
  `search(query)` does today. `back()` closes the field after the player screens and before
  popping the tab. The typed text is kept while the field is open and forgotten when it closes.

## User Stories

- **US-1.** As a listener, I tap the search icon and the top bar becomes a back arrow and a field
  with the keyboard up, so I can type at once.
- **US-2.** As a listener, I type "jazz", press the keyboard's search key, and see the results
  under a top bar titled "jazz" with a back arrow, as a search shows them today.
- **US-3.** As a listener, I press the search key with an empty or blank field and nothing
  happens: no toast, the field stays open, the keyboard stays up.
- **US-4.** As a listener, I press back or the field's arrow and the field closes, leaving the
  list as it was before I opened it.
- **US-5.** As a listener, I see "Search" in the empty field, so I know what it is for while the
  bar has no title.
- **US-6.** As a listener, I rotate the phone with the field open and find it open with the text
  I had typed.
- **US-7.** As a listener, I type into the open field, tap the mini player to look at Now playing,
  come back, and find the field open with my text still in it.

## Technical Stories

- **TS-1.** As a maintainer, I test the open, close, submit and back rules on the JVM in
  `MainScreenModelTest`, with the fakes its support file already provides.
- **TS-2.** As a maintainer, I render the open field, empty and with text, in Roborazzi from fixed
  state, in dark and light.
- **TS-3.** As a maintainer, I run a search journey on an offline, cleared emulator that types
  into the field and performs the IME action.
- **TS-4.** As a maintainer, I find no `DialogFragment` in the text files of `app`, `common` or
  `common-ui`, and no tracked text file that names `SearchDialog`, `dialog_search`, `BaseDialogFragment`, `UiUtils`,
  `clearDialogs`, `showDialog`, `BrowseSearch`, `BrowseSearchDependency`, `injectBrowseSearch`,
  `JourneyDialogs`, `search_description`, `empty_search_msg` or `search_label`.
- **TS-5.** As a maintainer, I find a console-design bead asking for keyboard options and a
  placeholder on `ConsoleTextField`, and a FreeNetRadio bead, blocked on it, that deletes
  `SearchField` and `MonoField`.

## Behavior Requirements

### REQ-001: search state and operations in `MainScreenModel`

- `MainScreenState` gains `isSearchOpen: Boolean`, documented in the class KDoc like the other
  fields. It is false when the model is created.
- `MainScreenModel` gains three `@MainThread` operations:
  - `openSearch()` sets the open flag and emits. When the field is already open it does nothing
    and emits nothing.
  - `closeSearch()` clears the open flag and emits. The tab stacks, the selected tab and the
    player screen do not change. When the field is already closed it does nothing and emits
    nothing.
  - `submitSearch(text: String)` trims `text`. When the result is empty, nothing changes, nothing
    is emitted and the field stays open. Otherwise it clears the open flag and runs
    `search(trimmed)`, so that exactly one state is emitted with the field closed and the search
    level pushed.
- `search(query)` keeps its behaviour: it drops any earlier search level from the selected tab's
  stack, with everything opened from it, and pushes a level for
  `MediaId.MEDIA_ID_SEARCH_FROM_APP` titled with the query. It stays a public method of the
  model, without the `override` that `BrowseSearch` required (REQ-007), because
  `JourneyNavigation.search` calls it.
- Whether "exactly one state" holds is checked by a test; if `search` and the flag change cannot
  share one emission without restructuring `push`, planning chooses the smallest change that
  does, and the field must never be shown closed with the old stack.
- Only if planning places the typed text in the model (REQ-003): `MainScreenState` also gains
  `searchText: String`, empty when the model is created and documented in the class KDoc, and
  `MainScreenModel` gains a `@MainThread` `onSearchTextChange(text: String)` (or a name planning
  picks) that stores the text and emits, and does nothing while the field is closed.
  `closeSearch()`, a successful `submitSearch` and `close()` set it back to empty in the same
  emission that clears the open flag; an empty or blank `submitSearch` leaves it as it is.
  `submitSearch(text)` keeps its parameter: the field hands over the text it shows, which is the
  stored text.

### REQ-002: back order with the field open

- `MainActivity` keeps deciding back in one place, `mSettings.screens.backThen(mModel::back)`:
  the `ScreenStack` first, then the model.
- `MainScreenModel.back()` checks, in this order: Station details open → back to Now playing;
  Now playing open → close it; the field open → close it; else pop one level of the selected tab.
  Each of the first three returns true. The last returns false at the tab's root, as today.
- The player screens come before the field because they cover the main screen: with Now playing
  opened from the mini player while the field is open, the first back closes Now playing and the
  second closes the field. (The design's section 2 said "closes an open field before anything
  else" and its section 4 said "Now playing first and the field second"; this order resolves the
  two, and section 4 is the one the design asked planning to keep.)
- The `back()` KDoc names the new step.
- Settings, Sleep timer, Equalizer and About cannot be opened while the field is open, because
  the overflow is hidden (REQ-004), so the `ScreenStack` is empty whenever the field is open,
  unless a test pushes onto it directly.

### REQ-003: the field across tab changes, recreation and screen close

- Changing the tab while the field is open leaves it open. A submitted search runs on whichever
  tab is selected at submission, as the dialog's did.
- The open flag lives in the model, so it survives an Activity recreation as the tabs and stacks
  do.
- The typed text lasts as long as the field is open. It survives Now playing or Station details
  covering the main screen, tab changes and Activity recreation. It is forgotten only when the
  field closes: by back (REQ-002), by its arrow, by a successful submit, or by
  `MainScreenModel.close()`. An empty or blank submit does not close the field and keeps the text.
- Each opening after a close starts with an empty field.
- The text must survive the field leaving the composition, which happens whenever a player screen
  replaces the main screen. It is held in one of two places, and planning picks which:
  - the model, as `MainScreenState.searchText` with the operation of REQ-001 and the action of
    REQ-006; `MainScreenModelTest` then covers it (REQ-010); or
  - state hoisted above the point where the player screens replace the main screen, saved across
    recreation (`rememberSaveable` at that level, for example), and cleared by every way the
    field closes, including `close()` and back.

  It must not live only in the field's own `rememberSaveable`, nor in any state that is composed
  only while the main screen is shown.
- The text and the open flag have the same lifetime: whenever the field is drawn open, it shows
  the text typed since it was opened. `MainScreenModel` is a process-wide singleton, so the open
  flag also survives a new `MainActivity` instance started while the process lives (for example
  after the task was removed while the service kept playing). Saved instance state does not reach
  a new Activity instance, so hoisted state meets this rule only if planning shows how it keeps
  the text in that case; if it cannot, planning picks the model.
- `MainScreenModel.close()` (the `ScreenClose` path, which the sleep timer and the
  notification's close action take) clears the open flag together with the stacks and the player
  screen, and the text goes with it. Clearing the app data ("Clear cache" in Settings) does not
  take this path and is not changed by this build.

### REQ-004: the top bar while the field is open

- While `isSearchOpen` is false, `MainTopBar` draws the bar as today: title, a back arrow when
  `canGoBack`, the search icon (`main.search`) and the overflow.
- While `isSearchOpen` is true, `MainTopBar` draws, from the console-design tokens of
  `ConsoleTopBar` (`topBarHeight`, the status-bar inset, its background and its icon button):
  - as navigation, a back arrow tagged `main.search.close`, labelled with the existing back
    content description, whose tap calls `onCloseSearch()`;
  - no title;
  - the `SearchField` (REQ-005), tagged `main.search.field`, filling the space between the arrow
    and the bar's end;
  - no actions: neither the search icon nor the overflow.
- When the field appears, a `FocusRequester` focuses it, which raises the soft keyboard. A
  rotation with the field open focuses it again.
- Planning checks whether `ConsoleTopBar` with an empty title can hold the field in its title
  space without a second set of padding. If it cannot, the open bar is a `Row` built from the same
  tokens; either way nothing under `console-design/` is edited, and the open bar has the same
  height, inset and background as the closed one.
- `MainScreenTags` gains `SEARCH_FIELD = "main.search.field"` and
  `SEARCH_CLOSE = "main.search.close"`.

### REQ-005: `SearchField`

- `SearchField` is an app-local composable in `:app`, beside `MonoField`, because
  `ConsoleTextField` takes no keyboard options (Q1 = a, D3). Its KDoc says why it exists and that
  it goes once `ConsoleTextField` takes keyboard options and a placeholder (REQ-009), as
  `MonoField`'s does. Whether it shares a package with `MonoField` (`view/settings`) or sits in
  `view/main` is a planning decision; if it moves `MonoField` into a shared package, that is
  allowed.
- It is drawn from the same tokens as `ConsoleTextField`: `Console.type` body style, `surface1`
  background, 1 dp `divider` border, medium shape, accent cursor. Its text colour is the colour
  `ConsoleTextField` uses for its value.
- It is single-line, sets `KeyboardOptions(imeAction = ImeAction.Search)`, and its
  `KeyboardActions(onSearch = ...)` hands the current text to its caller. It has no clear button,
  no suggestions and no trailing icon.
- While its text is empty it shows the hint "Search" in `Console.colors.textTertiary`, in the
  same type style as the value (Q2 = a, D4). The hint disappears when the first character is
  typed and returns when the text is emptied. The hint is a string resource; reusing
  `main_search` ("Search") is allowed. The hint is not a floating label: it never moves or
  shrinks.
- `SearchField` is stateless: it takes the text and its change callback from its caller, so that
  it renders in a screenshot from a fixed value. The text's owner is the one chosen under REQ-003,
  not a `rememberSaveable` inside `MainTopBar` or `SearchField`; `MainTopBar` passes the text and
  the callback through.

### REQ-006: actions and activity wiring

- `MainScreenActions.onSearch()` is replaced by `onOpenSearch()`, `onSubmitSearch(text: String)`
  and `onCloseSearch()`. Nothing named `onSearch` remains in `MainScreenActions`.
- `MainActivity` implements them by calling `mModel.openSearch()`,
  `mModel.submitSearch(text)` and `mModel.closeSearch()`. System back with the field open reaches
  `closeSearch` through `back()` (REQ-002), not through `onCloseSearch`.
- `MainTopBar` takes `isSearchOpen` from `MainScreenState`. No other screen state is added, except
  `searchText` if the model holds the text.
- Only if the model holds the text (REQ-003): `MainScreenActions` also gains
  `onSearchTextChange(text: String)` (or the name planning picks in REQ-001), which `MainActivity`
  implements by calling the model's operation; `MainTopBar` takes the text from
  `MainScreenState.searchText` and hands `SearchField`'s changes to that action. The text is
  cleared by the model's `closeSearch`, successful `submitSearch` and `close`, not by the
  activity.
- Every implementation and stub of `MainScreenActions` (`MainActivity`, `MainScreenFixtures` and
  any other test double) follows the new interface.

### REQ-007: deleted classes and code

- Deleted: `SearchDialog`, `BaseDialogFragment`, the whole of `common-ui`'s `UiUtils.kt`
  (`clearDialogs`, `View.findButton`, `View.findEditText`), `MainActivity.showDialog` with the
  imports only it and `onSearch` used, `BrowseSearch`, `BrowseSearchDependency`,
  `DependencyRegistryCommonUi.injectBrowseSearch`, and `JourneyDialogs`.
- `MainScreenModel` no longer implements `BrowseSearch` (D2).
- Before deleting `UiUtils.kt`, planning confirms that `clearDialogs`, `findButton` and
  `findEditText` have no caller outside `SearchDialog` and `MainActivity`; a caller found later
  is moved, not kept by restoring the file.
- The `UiUtils` and `UiUtilsKt` exclusion rows in `gradle/pure-core-coverage.tsv` are deleted,
  and so is any other row naming a deleted class: the gate fails on an exclusion whose class is
  no longer in the coverage reports.
- If `shared/view/dialog/` is empty after the deletions, the directory goes with them.
- `MainActivity`'s KDoc no longer says it launches the search dialog.

### REQ-008: deleted resources, keep rule and stale KDocs

- Deleted: `common-ui/src/main/res/layout/dialog_search.xml`; the strings `search_description`,
  `empty_search_msg` and `search_label` in `common-ui/src/main/res/values/strings.xml`; and
  `search_label` in `common/src/main/res/values/strings.xml`. No `values-*` folder holds a
  translation of them today; planning confirms that, and that each string has no other user,
  before it goes.
- `main_search` stays: it labels the search icon and may serve as the hint.
- The `BaseDialogFragment` keep rule and its comment in `app/proguard-rules.pro` are deleted. No
  other rule is changed. Planning confirms that no other code in the release build loads a
  dialog by class name; with that confirmed, no release-build check on a device is required by
  this deletion.
- KDocs that describe the dialog are corrected: `MediaResourcesManagerTest`'s reference to
  `SearchDialog`, and `JourneyNavigation`'s note on "what the search field does", which becomes
  true and is kept or reworded to name the field.

### REQ-009: follow-up beads for `ConsoleTextField`

- The build files one bead in the console-design rig (prefix `cds`) asking for
  `keyboardOptions`, `keyboardActions` and a placeholder on `ConsoleTextField`, naming
  FreeNetRadio's `SearchField` and `MonoField` as the reason.
- The build files one bead in this rig (`fnr`) to bump the `console-design` submodule to the
  commit that adds them and delete `SearchField` and `MonoField` in favour of
  `ConsoleTextField`. It has a `discovered-from` edge to fnr-baige and is blocked on the
  console-design bead where the tracker can express a cross-rig block; where it cannot, the bead's
  description names the console-design bead id.
- Neither bead is worked in this build. Nothing under `console-design/` is edited.

### REQ-010: JVM tests and the coverage gate

`MainScreenModelTest` (`:common-ui`) gains cases for:

- `openSearch()` sets `isSearchOpen`; a second `openSearch()` emits nothing new.
- `closeSearch()` clears it and leaves `snapshot()` unchanged.
- `submitSearch("  jazz  ")` pushes one `MEDIA_ID_SEARCH_FROM_APP` level titled `jazz` on the
  selected tab and closes the field, in one emitted state.
- `submitSearch("")` and `submitSearch("   ")` change nothing: the field stays open and the
  stacks are unchanged.
- A second submitted search replaces the first, as `search` does today.
- `back()` with the field open closes it, returns true and keeps the stack.
- `back()` with Now playing and the field open closes Now playing first, then the field, then
  pops the tab.
- A tab change with the field open keeps it open, and a submit then searches on the new tab.
- `close()` with the field open clears it.

Only if the model holds the text (REQ-003), it also gains cases for:

- `onSearchTextChange("ja")` with the field open sets `searchText`; with the field closed it
  changes nothing.
- The text survives a tab change, and opening and closing Now playing (and Station details) with
  the field open.
- The text is cleared by `closeSearch()`, by a successful `submitSearch`, by `close()` and by
  `back()` closing the field; after each, a reopened field has an empty `searchText`.
- An empty or blank `submitSearch` keeps the text.

`MainScreenModel` stays listed in `gradle/pure-core-coverage.tsv` and passes
`verifyPureCoreCoverage`. A new class that the gate checks is listed or excluded with a rule,
and the rows of deleted classes are removed (REQ-007).
The existing `MainScreenModelTest` cases for `search` keep passing, unchanged except where they
named `BrowseSearch`.

### REQ-011: screenshots

- New Roborazzi cases in `app/src/test`, dark and light, of the main screen with the field open:
  empty, showing the hint; and with typed text. The keyboard is not drawn under Robolectric; the
  baselines show the field focused without it.
- Existing baselines are not expected to change. Any that do are re-recorded, checked by eye, and
  named in the review with the reason.
- New baselines are committed with the change that causes them.

### REQ-012: instrumented journeys

A new `SearchJourneyTest` in `app/src/androidTest`, run on an offline, cleared emulator, with
these cases:

- Tap `main.search`, type `fixture` into `main.search.field`, perform the IME action. Then: the
  selected tab's stack ends in `MEDIA_ID_SEARCH_FROM_APP`, the top bar shows `fixture`, and
  `main.search.field` is gone.
- Tap `main.search` and perform the IME action on the empty field. Then: the stacks are as before
  and `main.search.field` is still shown.
- Open the field and close it with system back; open it again and close it with
  `main.search.close`. Each time the field is gone and the stacks are as before, and the reopened
  field is empty.
- With a station playing from the offline fixture, as `NowPlayingJourneyTest`'s `launchPlaying`
  sets it up: open the field and type `fixture`; tap the mini player to open Now playing over it;
  press back.
  Then: Now playing is gone, `main.search.field` is shown and holds `fixture`, unchanged.
- Open the field and type `fixture`; recreate the Activity. Then: `main.search.field` is shown
  and holds `fixture`.

The search runs offline, so the results are whatever the offline provider gives; the test asserts
the navigation, not the results. `JourneyNavigationTest` and `NowPlayingJourneyTest` keep pushing
searches through the model with `JourneyNavigation.search`. No journey uses `JourneyDialogs`.

### REQ-013: verification commands and visual review

- `./gradlew test assembleDebug :app:assembleDebugAndroidTest` passes.
- `./gradlew check` passes, including `verifyPureCoreCoverage` and `:app:verifyRoborazziDebug`.
  Filtered test runs and the coverage gate run as separate Gradle calls.
- `./gradlew :app:connectedDebugAndroidTest` passes on an emulator with Wi-Fi and data disabled
  and the app's data cleared, on the device `ANDROID_SERIAL` names when it is set.
- `git grep -I DialogFragment -- app common common-ui` finds nothing, and none of the names
  listed in TS-4 appears as a whole word in a tracked text file (`git grep -I -w`) outside
  `docs/build/` reports that describe earlier builds. `-I` skips binaries: the historical APKs
  under `app/store/` contain these names and are never build inputs. `-w` keeps a longer name
  that contains one of them from counting.
- The owner reviews the new baselines in dark and light against `console-design/DESIGN.md` and
  `console-design/design-reference/png/`.

## Example Mapping

**Rule: the search icon opens the field (REQ-001, REQ-004).**

- Favourites at its root → tap the search icon → the bar shows a back arrow and an empty field
  with "Search" in `textTertiary`, no title, no search icon, no overflow; the keyboard is up.
- The field is open → the list under it still shows Favourites.

**Rule: a submit trims, and only a non-empty query searches (REQ-001).**

- Type `  jazz  ` → search key → the field closes; the tab shows a level titled `jazz` for
  `MEDIA_ID_SEARCH_FROM_APP`; the bar shows `jazz` with a back arrow.
- Empty field → search key → nothing changes; no toast; the field stays open.
- Field holding three spaces → search key → the same as empty.
- A search for `jazz` is showing → open the field, type `rock`, submit → the `jazz` level is
  replaced by `rock`; back from `rock` goes to the level the `jazz` search was made from.

**Rule: back closes what covers the screen first (REQ-002).**

- Field open → back → the field closes; the list is unchanged.
- Field open with `ja` typed, mini player tapped → Now playing covers the screen → back → Now
  playing closes and the open field is shown with `ja` still in it (REQ-003) → back → the field
  closes → back → the tab pops, or the screen is left at its root.
- Field closed, search level showing → back → the search level pops, as today.

**Rule: the field keeps its state while open, and only then (REQ-003).**

- Field open with `ja` typed → rotate → the field is open with `ja`, focused.
- Field open with `ja` typed → Now playing, then Station details, then back twice → the field is
  open with `ja`.
- Field open with `ja` typed → arrow → the field closes → search icon → the field opens empty.
- Field open with `ja` typed → back → the field closes → search icon → the field opens empty.
- Field open with `ja` typed → search key → the search for `ja` runs and the field closes →
  search icon → the field opens empty.
- Field open with `ja` typed on Favourites → tap Browse → the field is still open with `ja` →
  type `zz`, submit → the search for `jazz` is pushed on Browse.
- Field holding three spaces → search key → nothing changes; the field still holds the spaces.
- Field open with `ja` typed → the sleep timer ends (or the notification's close is tapped) → the
  field is closed with the stacks reset → search icon → the field opens empty.

## Acceptance Criteria

- **AC-1.** Search runs from the top bar field as REQ-001 - REQ-006 describe: the icon opens the
  field with the keyboard up, the search action searches a trimmed, non-empty query, an empty
  query does nothing, back and the arrow close the field; and the search journeys of REQ-012 pass
  on it.
- **AC-2.** `SearchDialog`, `dialog_search`, `BaseDialogFragment`, `UiUtils.clearDialogs`,
  `MainActivity.showDialog` and `JourneyDialogs` are deleted, with the other code, resources and
  rules of REQ-007 and REQ-008, and nothing references them (TS-4).
- **AC-3.** The JVM and Roborazzi tests of REQ-010 and REQ-011 exist and pass, and
  `MainScreenModel` stays covered by the pure-core gate.
- **AC-4.** The two follow-up beads of REQ-009 are filed.
- **AC-5.** `./gradlew test assembleDebug :app:assembleDebugAndroidTest` and `./gradlew check`
  pass, the instrumented journeys pass on an offline, cleared emulator, and the owner has
  reviewed the new Roborazzi baselines in dark and light against DESIGN.md (REQ-013).

## Out Of Scope

- Search suggestions, history, search-as-you-type, or a clear button in the field.
- Changing what a search finds, how the service answers it, or how its results look.
- Search from Now playing or from the settings screens; they have no search icon today.
- Retiring `MonoField` or `SearchField`, and any change in the console-design repository: they
  are the follow-up beads of REQ-009.
- Android Auto, `OpenRadioService`, the browse tree, the `MediaId`s and the stored settings.
- A navigation library, bottom sheets, or a Search destination on the `ScreenStack` (approach C).
- Keeping the open field or its text across process death. The model does not survive it, and
  whichever owner REQ-003 picks for the text is not required to.
- Adding test dependencies without the owner's agreement.

## Open Questions

None for the owner: Q0-Q2 and D1-D4 are answered at gate fnr-bnjbv, and REQ-002 and REQ-003 are
decided at gate fnr-g7k87 (the player screens close before the field; the text is kept while the
field is open). Points left to planning, where the behaviour is fixed and only the mechanism is
open:

- REQ-003: whether the model holds the text (`searchText`, with the REQ-001 operation, the REQ-006
  action and the REQ-010 cases) or state hoisted above the player screens holds it, subject to
  the same-lifetime rule of REQ-003.
- REQ-004: whether `ConsoleTopBar` with an empty title can hold the field without doubled
  padding, or the open bar is a `Row` from the same tokens.
- REQ-001: how `submitSearch` emits one state for closing the field and pushing the level.
- REQ-005: the package `SearchField` lives in, and whether the hint reuses `main_search`.
- REQ-009: whether the tracker can hold a `blocks` edge from a `cds` bead to an `fnr` bead, or
  the `fnr` bead names its blocker in its description.
