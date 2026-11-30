/*
 * Copyright 2026 The "FreeNetRadio" Project.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.yuriy.openradio.shared.presenter.main

import androidx.media3.common.MediaMetadata
import com.yuriy.openradio.shared.model.media.MediaId
import com.yuriy.openradio.shared.model.source.Source
import com.yuriy.openradio.shared.service.OpenRadioService
import com.yuriy.openradio.shared.service.OpenRadioStore
import com.yuriy.openradio.shared.utils.AppUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MainScreenModelTest {

    // --- tabs and stacks ---------------------------------------------------------------------

    @Test
    fun aConnectedModelShowsFavLoadingAndSubscribesIt() {
        val m = ModelUnderTest().startAndConnect()

        assertEquals(Tab.FAV, m.state.selectedTab)
        assertEquals(ListContent.Loading, m.state.content)
        assertEquals(FAV, m.client.lastSubscription().parentId)
        assertNull(m.state.title)
        assertFalse(m.state.canGoBack)
    }

    @Test
    fun radioBrowserOffersSixTabsAndWebRadioFour() {
        assertEquals(Tab.entries.toList(), ModelUnderTest(Source.RADIO_BROWSER).startAndConnect().state.tabs)
        assertEquals(
            listOf(Tab.FAV, Tab.MINE, Tab.COUNTRY, Tab.GENRE),
            ModelUnderTest(Source.WEB_RADIO).startAndConnect().state.tabs
        )
    }

    @Test
    fun aHiddenTabCannotBeSelected() {
        val m = ModelUnderTest(Source.WEB_RADIO).startAndConnect()

        m.model.selectTab(Tab.POPULAR)

        assertEquals(Tab.FAV, m.state.selectedTab)
    }

    @Test
    fun favAndMineAreTabsEvenWhenTheRootOmitsThem() {
        val m = ModelUnderTest().startAndConnect()
        m.client.answerFetch(MediaId.MEDIA_ID_ROOT, listOf(category(MediaId.MEDIA_ID_COUNTRIES_LIST)))

        assertTrue(Tab.FAV in m.state.tabs)
        assertTrue(Tab.MINE in m.state.tabs)
    }

    @Test
    fun selectingATabSubscribesItsRoot() {
        val m = ModelUnderTest().startAndConnect()

        m.model.selectTab(Tab.GENRE)

        assertEquals(Tab.GENRE, m.state.selectedTab)
        assertEquals(GENRES, m.client.lastSubscription().parentId)
    }

    @Test
    fun openingACountryPushesItWithItsNameAndABackArrow() {
        val m = countriesShown()

        m.model.open(POLAND)

        assertEquals(POLAND, m.client.lastSubscription().parentId)
        assertEquals("Poland", m.state.title)
        assertTrue(m.state.canGoBack)
        assertEquals(Tab.COUNTRY, m.state.selectedTab)
    }

    @Test
    fun backPopsOneLevelAndAsksForTheParentAgain() {
        val m = countriesShown()
        m.model.open(POLAND)

        assertTrue(m.model.back())

        assertEquals(COUNTRIES, m.client.lastSubscription().parentId)
        assertNull(m.state.title)
        assertFalse(m.state.canGoBack)
        assertEquals("The level keeps its rows while they are asked for again", listOf(POLAND), m.rowIds())
        assertTrue(m.state.isRefreshing)
    }

    @Test
    fun backAtATabsRootLeavesTheStackAlone() {
        val m = ModelUnderTest().startAndConnect()

        assertFalse(m.model.back())
        assertEquals(listOf(FAV), m.model.snapshot().stacks.getValue(Tab.FAV))
    }

    @Test
    fun reselectingTheTabPopsToItsRoot() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.GENRE)
        m.client.answer(GENRES, listOf(category(JAZZ, "Jazz")))
        m.model.open(JAZZ)

        m.model.selectTab(Tab.GENRE)

        assertEquals(listOf(GENRES), m.model.snapshot().stacks.getValue(Tab.GENRE))
        assertEquals(GENRES, m.client.lastSubscription().parentId)
    }

    @Test
    fun eachTabKeepsItsOwnStackAndPosition() {
        val m = countriesShown()
        m.model.open(POLAND)
        m.client.answer(POLAND, listOf(station("pl-1"), station("pl-2")))
        m.model.rememberScroll(m.state.levelKey, ScrollPosition(1, 7))

        m.model.selectTab(Tab.FAV)
        m.model.selectTab(Tab.COUNTRY)

        assertEquals("Poland", m.state.title)
        assertEquals(listOf("pl-1", "pl-2"), m.rowIds())
        assertEquals(ScrollPosition(1, 7), m.state.scroll)
        assertEquals(POLAND, m.client.lastSubscription().parentId)
    }

    @Test
    fun aLevelComesBackAtTheScrollPositionItWasLeftAt() {
        val m = countriesShown()
        m.model.rememberScroll(m.state.levelKey, ScrollPosition(12, 3))
        m.model.open(POLAND)

        m.model.back()

        assertEquals(ScrollPosition(12, 3), m.state.scroll)
    }

    @Test
    fun offlineARowTapDoesNothing() {
        val m = countriesShown()
        m.online = false
        val asked = m.client.subscriptions.size

        m.model.open(POLAND)

        assertEquals(asked, m.client.subscriptions.size)
        assertFalse(m.state.canGoBack)
    }

    @Test
    fun offlineTheTabsStillSwitch() {
        val m = ModelUnderTest().startAndConnect()
        m.online = false

        m.model.selectTab(Tab.MINE)

        assertEquals(MINE, m.client.lastSubscription().parentId)
    }

    @Test
    fun tappingAStationPlaysItFromTheShownNode() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.MINE)
        m.client.answer(MINE, listOf(station("s1")))

        m.model.open("s1")

        assertEquals(listOf("s1" to MINE), m.client.plays)
    }

    // --- shown-node filtering ------------------------------------------------------------------

    @Test
    fun aRefreshOfTheNodeLeftByGoingBackDoesNotReplaceTheParent() {
        val m = countriesShown()
        m.model.open(POLAND)
        m.client.answer(POLAND, listOf(station("pl-1")))

        m.model.back()
        m.client.answer(COUNTRIES, listOf(category(POLAND, "Poland"), category(AUSTRIA, "Austria")))
        m.client.answer(POLAND, emptyList())

        assertEquals(listOf(POLAND, AUSTRIA), m.rowIds())
    }

    @Test
    fun aRefreshThatArrivesBeforeTheParentDoesNotOutliveIt() {
        val m = countriesShown()
        m.model.open(POLAND)

        m.model.back()
        m.client.answer(POLAND, listOf(station("pl-1")))
        m.client.answer(COUNTRIES, listOf(category(AUSTRIA, "Austria")))

        assertEquals(listOf(AUSTRIA), m.rowIds())
    }

    @Test
    fun anAnswerForAnotherTabIsDropped() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.MINE)

        m.client.answer(FAV, listOf(station("fav-1")))

        assertEquals(ListContent.Loading, m.state.content)
        m.model.selectTab(Tab.FAV)
        assertEquals("FAV never accepted the answer that came while MINE was shown", ListContent.Loading, m.state.content)
    }

    @Test
    fun aLatePageOfTheNodeLeftIsNotAppendedToTheShownList() {
        val m = countriesShown()
        m.model.open(POLAND)
        m.client.answer(POLAND, listOf(station("a")))
        m.model.loadMore()

        m.model.back()
        m.client.answer(COUNTRIES, listOf(category(POLAND, "Poland")))
        m.client.answer(POLAND, listOf(station("b")), replace = false)

        assertEquals(listOf(POLAND), m.rowIds())
    }

    @Test
    fun anErrorCountsOnlyForTheShownNode() {
        val m = countriesShown()
        m.model.open(POLAND)
        m.model.back()

        m.client.fail(POLAND)

        assertEquals(listOf(POLAND), m.rowIds())
        m.model.selectTab(Tab.GENRE)
        m.client.fail(GENRES)
        assertEquals(ListContent.Error, m.state.content)
    }

    @Test
    fun answersAfterStopAreDropped() {
        val m = ModelUnderTest().startAndConnect()
        val client = m.client

        m.model.stop()
        client.answer(FAV, listOf(station("s1")))

        assertTrue(client.cleaned)
        assertEquals(ListContent.Loading, m.state.content)
    }

    @Test
    fun aRestartKeepsTheStacksAndAsksForTheShownNodeAgain() {
        val m = polandShown(listOf(station("a")))
        m.model.loadMore()
        val before = m.model.snapshot()
        val first = m.client

        m.model.stop()
        assertFalse("A page asked of the old client is not waited for", m.state.isLoadingPage)
        assertFalse(m.state.isRefreshing)
        m.startAndConnect()

        assertTrue(first !== m.client)
        assertEquals(before, m.model.snapshot())
        assertEquals("Poland", m.state.title)
        assertEquals(FakeLibraryClient.Request(POLAND, 0, NO_QUERY), m.client.lastSubscription())
        assertEquals(listOf("a"), m.rowIds())
        assertTrue(m.state.isRefreshing)
        m.client.answer(POLAND, listOf(station("a")))
        m.model.loadMore()
        assertEquals(FakeLibraryClient.Request(POLAND, 1, NO_QUERY), m.client.lastSubscription())
    }

    @Test
    fun aRestartUnderAProviderWithoutTheSelectedTabFallsBackToFav() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.POPULAR)

        m.model.stop()
        m.sources.source = Source.WEB_RADIO
        m.startAndConnect()

        assertEquals(Tab.FAV, m.state.selectedTab)
        assertEquals(listOf(Tab.FAV, Tab.MINE, Tab.COUNTRY, Tab.GENRE), m.state.tabs)
        assertEquals(FAV, m.client.lastSubscription().parentId)
    }

    // --- replace and append --------------------------------------------------------------------

    @Test
    fun aRefreshOfTheShownNodeReplacesItsRows() {
        val m = polandShown(listOf(station("a"), station("b")))

        m.client.answer(POLAND, listOf(station("c")))

        assertEquals(listOf("c"), m.rowIds())
    }

    @Test
    fun aRequestedPageIsAppended() {
        val m = polandShown(listOf(station("a"), station("b")))
        m.model.loadMore()

        m.client.answer(POLAND, listOf(station("c")), replace = false)

        assertEquals(listOf("a", "b", "c"), m.rowIds())
        assertFalse(m.state.isLoadingPage)
    }

    @Test
    fun aPageNobodyAskedForIsDropped() {
        val m = polandShown(listOf(station("a")))

        m.client.answer(POLAND, listOf(station("b")), replace = false)

        assertEquals(listOf("a"), m.rowIds())
    }

    @Test
    fun anEmptyPageEndsPagingAndKeepsTheRows() {
        val m = polandShown(listOf(station("a"), station("b")))
        m.model.loadMore()
        m.client.answer(POLAND, emptyList(), replace = false)
        val asked = m.client.subscriptions.size

        m.model.loadMore()

        assertEquals(listOf("a", "b"), m.rowIds())
        assertEquals("No page is asked for past the end", asked, m.client.subscriptions.size)
    }

    @Test
    fun anEmptyFirstAnswerShowsTheTabsEmptyLine() {
        val m = ModelUnderTest().startAndConnect()
        m.client.answer(FAV, emptyList())
        assertEquals(ListContent.Empty(EmptyKind.NO_FAVORITES), m.state.content)

        m.model.selectTab(Tab.MINE)
        m.client.answer(MINE, emptyList())
        assertEquals(ListContent.Empty(EmptyKind.NO_STATIONS), m.state.content)

        m.model.selectTab(Tab.GENRE)
        m.client.answer(GENRES, emptyList())
        assertEquals(ListContent.Empty(EmptyKind.NOTHING_FOUND), m.state.content)
    }

    // --- paging --------------------------------------------------------------------------------

    @Test
    fun loadMoreAsksForTheNextPageOfARefreshableNode() {
        val m = polandShown(listOf(station("a")))

        m.model.loadMore()

        assertEquals(FakeLibraryClient.Request(POLAND, 1, NO_QUERY), m.client.lastSubscription())
        assertTrue(m.state.isLoadingPage)
    }

    @Test
    fun noSecondPageIsAskedForWhileOneIsInFlight() {
        val m = polandShown(listOf(station("a")))
        m.model.loadMore()
        val asked = m.client.subscriptions.size

        m.model.loadMore()

        assertEquals(asked, m.client.subscriptions.size)
    }

    @Test
    fun anAppendedPageMovesLoadMoreToTheFollowingPage() {
        val m = polandShown(listOf(station("a")))
        m.model.loadMore()
        m.client.answer(POLAND, listOf(station("b")), replace = false)

        m.model.loadMore()

        assertEquals(FakeLibraryClient.Request(POLAND, 2, NO_QUERY), m.client.lastSubscription())
    }

    @Test
    fun aFailedPageIsAskedForAgainByTheNextLoadMore() {
        val m = polandShown(listOf(station("a")))
        m.model.loadMore()
        m.client.fail(POLAND)
        assertFalse(m.state.isLoadingPage)

        m.model.loadMore()

        assertEquals(FakeLibraryClient.Request(POLAND, 1, NO_QUERY), m.client.lastSubscription())
        m.client.answer(POLAND, listOf(station("b")), replace = false)
        assertEquals(listOf("a", "b"), m.rowIds())
    }

    @Test
    fun aNodeThatDoesNotPageIsNotAskedForMore() {
        val m = ModelUnderTest().startAndConnect()
        m.client.answer(FAV, listOf(station("a")))
        val asked = m.client.subscriptions.size

        m.model.loadMore()

        assertEquals(asked, m.client.subscriptions.size)
    }

    // --- error and reload ----------------------------------------------------------------------

    @Test
    fun aFailedFirstLoadIsAnErrorAndReloadAsksAgain() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.POPULAR)
        m.client.fail(POPULAR)
        assertEquals(ListContent.Error, m.state.content)

        m.model.reload()

        assertEquals(ListContent.Loading, m.state.content)
        assertEquals(POPULAR, m.client.lastSubscription().parentId)
        m.client.answer(POPULAR, listOf(station("p1")))
        assertEquals(listOf("p1"), m.rowIds())
    }

    @Test
    fun aFailedRefreshKeepsTheRows() {
        val m = polandShown(listOf(station("a")))
        m.model.reload()

        m.client.fail(POLAND)

        assertEquals(listOf("a"), m.rowIds())
        assertFalse(m.state.isRefreshing)
    }

    // --- search --------------------------------------------------------------------------------

    @Test
    fun searchPushesOntoTheSelectedTabWithTheQueryAsTitle() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.GENRE)

        m.model.search("rock")

        assertEquals(FakeLibraryClient.Request(MediaId.MEDIA_ID_SEARCH_FROM_APP, 0, "rock"), m.client.lastSubscription())
        assertEquals("rock", m.state.title)
        assertTrue(m.state.canGoBack)
        assertEquals(listOf(GENRES, MediaId.MEDIA_ID_SEARCH_FROM_APP), m.model.snapshot().stacks.getValue(Tab.GENRE))
    }

    @Test
    fun backFromSearchReturnsWhereTheSearchStarted() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.GENRE)
        m.model.search("rock")

        m.model.back()

        assertEquals(GENRES, m.client.lastSubscription().parentId)
        assertNull(m.state.title)
    }

    @Test
    fun aSecondSearchReplacesTheFirst() {
        val m = ModelUnderTest().startAndConnect()
        m.model.search("rock")

        m.model.search("jazz")

        assertEquals(listOf(FAV, MediaId.MEDIA_ID_SEARCH_FROM_APP), m.model.snapshot().stacks.getValue(Tab.FAV))
        assertEquals("jazz", m.state.title)
    }

    @Test
    fun aSecondSearchAlsoDropsWhatWasOpenedFromTheFirst() {
        val m = ModelUnderTest().startAndConnect()
        m.model.search("rock")
        m.client.answer(MediaId.MEDIA_ID_SEARCH_FROM_APP, listOf(category(JAZZ, "Jazz")))
        m.model.open(JAZZ)

        m.model.search("blues")

        assertEquals(listOf(FAV, MediaId.MEDIA_ID_SEARCH_FROM_APP), m.model.snapshot().stacks.getValue(Tab.FAV))
        m.model.back()
        assertEquals(FAV, m.client.lastSubscription().parentId)
    }

    @Test
    fun aLateAnswerForAnEarlierSearchDoesNotReplaceTheShownSearch() {
        val m = ModelUnderTest().startAndConnect()
        m.model.search("rock")
        m.model.search("jazz")

        m.client.answerSearch("rock", listOf(station("rock-1")))

        assertEquals("jazz", m.state.title)
        assertEquals(ListContent.Loading, m.state.content)

        m.client.answerSearch("jazz", listOf(station("jazz-1")))

        assertEquals(listOf("jazz-1"), m.rowIds())
    }

    @Test
    fun aLateErrorForAnEarlierSearchDoesNotFailTheShownSearch() {
        val m = ModelUnderTest().startAndConnect()
        m.model.search("rock")
        m.model.search("jazz")

        m.client.failSearch("rock")

        assertEquals(ListContent.Loading, m.state.content)
    }

    @Test
    fun anAnswerForAnotherTabsSearchIsNotShownOnTheSelectedTab() {
        val m = ModelUnderTest().startAndConnect()
        m.model.search("rock")
        m.model.selectTab(Tab.GENRE)
        m.model.search("jazz")
        m.model.selectTab(Tab.FAV)

        m.client.answerSearch("jazz", listOf(station("jazz-1")))

        assertEquals("rock", m.state.title)
        assertEquals(ListContent.Loading, m.state.content)

        m.client.answerSearch("rock", listOf(station("rock-1")))

        assertEquals(listOf("rock-1"), m.rowIds())

        m.model.selectTab(Tab.GENRE)

        assertEquals("jazz", m.state.title)
        assertEquals(
            "GENRE's search never took the answer that came while FAV was shown",
            ListContent.Loading,
            m.state.content
        )
    }

    // --- the search field ----------------------------------------------------------------------

    @Test
    fun theSearchFieldStartsClosedAndEmpty() {
        val m = ModelUnderTest().startAndConnect()

        assertFalse(m.state.isSearchOpen)
        assertEquals("", m.state.searchText)
    }

    @Test
    fun openSearchOpensTheFieldAndASecondOpenPublishesNothing() {
        val m = ModelUnderTest().startAndConnect()

        m.model.openSearch()

        assertTrue(m.state.isSearchOpen)
        assertEquals(emptyList<MainScreenState>(), m.statesDuring { m.model.openSearch() })
    }

    @Test
    fun closeSearchClosesTheFieldAndLeavesTheTabsAsTheyWere() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.GENRE)
        m.model.search("rock")
        m.model.openSearch()
        val before = m.model.snapshot()

        m.model.closeSearch()

        assertFalse(m.state.isSearchOpen)
        assertEquals(before, m.model.snapshot())
        assertEquals(emptyList<MainScreenState>(), m.statesDuring { m.model.closeSearch() })
    }

    @Test
    fun aSubmitTrimsTheQueryPushesItAndClosesTheFieldInOneState() {
        val m = ModelUnderTest().startAndConnect()
        m.model.openSearch()

        val states = m.statesDuring { m.model.submitSearch("  jazz  ") }

        assertEquals(1, states.size)
        assertFalse(states.single().isSearchOpen)
        assertEquals("jazz", states.single().title)
        assertTrue(states.single().canGoBack)
        assertEquals(listOf(FAV, MediaId.MEDIA_ID_SEARCH_FROM_APP), m.model.snapshot().stacks.getValue(Tab.FAV))
        assertEquals(
            FakeLibraryClient.Request(MediaId.MEDIA_ID_SEARCH_FROM_APP, 0, "jazz"),
            m.client.lastSubscription()
        )
    }

    @Test
    fun anEmptyOrBlankSubmitChangesNothing() {
        for (blank in listOf("", "   ")) {
            val m = ModelUnderTest().startAndConnect()
            m.model.openSearch()
            val before = m.model.snapshot()
            val asked = m.client.subscriptions.size

            val states = m.statesDuring { m.model.submitSearch(blank) }

            assertEquals("submitSearch(\"$blank\") published", emptyList<MainScreenState>(), states)
            assertTrue("submitSearch(\"$blank\") closed the field", m.state.isSearchOpen)
            assertEquals("submitSearch(\"$blank\") changed the snapshot", before, m.model.snapshot())
            assertEquals("submitSearch(\"$blank\") asked the client", asked, m.client.subscriptions.size)
        }
    }

    @Test
    fun aSecondSubmittedSearchReplacesTheFirst() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.GENRE)
        m.model.openSearch()
        m.model.submitSearch("jazz")
        m.model.openSearch()

        m.model.submitSearch("rock")

        assertEquals(
            listOf(GENRES, MediaId.MEDIA_ID_SEARCH_FROM_APP),
            m.model.snapshot().stacks.getValue(Tab.GENRE)
        )
        assertEquals("rock", m.state.title)
        m.model.back()
        assertEquals(GENRES, m.client.lastSubscription().parentId)
    }

    @Test
    fun aSubmitOrATextChangeWithTheFieldClosedDoesNothing() {
        val m = ModelUnderTest().startAndConnect()
        val before = m.model.snapshot()

        val states = m.statesDuring {
            m.model.submitSearch("jazz")
            m.model.changeSearchText("ja")
        }

        assertEquals(emptyList<MainScreenState>(), states)
        assertEquals(before, m.model.snapshot())
        assertEquals("", m.state.searchText)
    }

    @Test
    fun backWithTheFieldOpenClosesItAndKeepsTheStack() {
        val m = ModelUnderTest().startAndConnect()
        m.model.search("rock")
        m.model.openSearch()
        val before = m.model.snapshot()

        assertTrue(m.model.back())

        assertFalse(m.state.isSearchOpen)
        assertEquals(before, m.model.snapshot())
    }

    @Test
    fun backClosesNowPlayingThenTheFieldThenPopsTheTab() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.search("rock")
        m.model.openSearch()
        m.model.openNowPlaying()

        assertTrue(m.model.back())
        assertEquals(PlayerScreen.NONE, m.state.playerScreen)
        assertTrue(m.state.isSearchOpen)

        assertTrue(m.model.back())
        assertFalse(m.state.isSearchOpen)
        assertEquals(
            listOf(FAV, MediaId.MEDIA_ID_SEARCH_FROM_APP),
            m.model.snapshot().stacks.getValue(Tab.FAV)
        )

        assertTrue(m.model.back())
        assertEquals(listOf(FAV), m.model.snapshot().stacks.getValue(Tab.FAV))
    }

    @Test
    fun theFieldStaysOpenAcrossATabChangeAndSearchesTheNewTab() {
        val m = ModelUnderTest().startAndConnect()
        m.model.openSearch()

        m.model.selectTab(Tab.GENRE)
        assertTrue(m.state.isSearchOpen)
        m.model.submitSearch("jazz")

        assertEquals(
            listOf(GENRES, MediaId.MEDIA_ID_SEARCH_FROM_APP),
            m.model.snapshot().stacks.getValue(Tab.GENRE)
        )
        assertEquals(listOf(FAV), m.model.snapshot().stacks.getValue(Tab.FAV))
    }

    @Test
    fun closeShutsTheFieldWithTheScreen() {
        val m = ModelUnderTest().startAndConnect()
        m.model.openSearch()
        m.model.changeSearchText("ja")

        m.model.close()

        assertFalse(m.state.isSearchOpen)
        assertEquals("", m.state.searchText)
    }

    @Test
    fun typedTextIsStoredWhileTheFieldIsOpen() {
        val m = ModelUnderTest().startAndConnect()
        m.model.openSearch()

        m.model.changeSearchText("ja")

        assertEquals("ja", m.state.searchText)
        assertEquals(emptyList<MainScreenState>(), m.statesDuring { m.model.changeSearchText("ja") })
    }

    @Test
    fun theTextOutlivesATabChangeNowPlayingAndStationDetails() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.openSearch()
        m.model.changeSearchText("ja")
        m.model.selectTab(Tab.GENRE)
        m.model.openNowPlaying()
        m.model.openStationDetails()

        m.model.back()
        m.model.back()

        assertEquals(PlayerScreen.NONE, m.state.playerScreen)
        assertTrue(m.state.isSearchOpen)
        assertEquals("ja", m.state.searchText)
    }

    @Test
    fun everyWayTheFieldClosesForgetsTheTextAndAReopenedFieldIsEmpty() {
        val closers = linkedMapOf<String, (MainScreenModel) -> Unit>(
            "closeSearch" to { it.closeSearch() },
            "submitSearch" to { it.submitSearch("ja") },
            "close" to { it.close() },
            "back" to { it.back() },
        )

        for ((name, close) in closers) {
            val m = ModelUnderTest().startAndConnect()
            m.model.openSearch()
            m.model.changeSearchText("ja")

            close(m.model)

            assertFalse("$name left the field open", m.state.isSearchOpen)
            assertEquals("$name kept the text", "", m.state.searchText)
            m.model.openSearch()
            assertEquals("$name left the text for a reopened field", "", m.state.searchText)
        }
    }

    @Test
    fun aBlankSubmitKeepsTheText() {
        val m = ModelUnderTest().startAndConnect()
        m.model.openSearch()
        m.model.changeSearchText("   ")

        m.model.submitSearch("   ")

        assertTrue(m.state.isSearchOpen)
        assertEquals("   ", m.state.searchText)
    }

    /**
     * The model is a process singleton, so a rotation, which stops and starts it, finds the field
     * open with what was typed.
     */
    @Test
    fun theOpenFieldAndItsTextOutliveTheActivity() {
        val m = ModelUnderTest().startAndConnect()
        m.model.openSearch()
        m.model.changeSearchText("ja")

        m.model.stop()
        m.startAndConnect()

        assertTrue(m.state.isSearchOpen)
        assertEquals("ja", m.state.searchText)
    }

    // --- COUNTRY and YOUR COUNTRY --------------------------------------------------------------

    @Test
    fun theUsersCountryComesFirstUnderYourCountry() {
        val m = countriesShown(rootHasCountry = true)

        assertEquals(
            listOf(
                "section:YOUR_COUNTRY",
                MediaId.MEDIA_ID_COUNTRY_STATIONS,
                "section:ALL_COUNTRIES",
                POLAND
            ),
            m.rowIds()
        )
    }

    @Test
    fun withoutTheRootsCountryItemTheCountriesStandAlone() {
        val m = countriesShown(rootHasCountry = false)

        assertEquals(listOf(POLAND), m.rowIds())
    }

    @Test
    fun anEmptyCountriesListStillShowsYourCountry() {
        val m = ModelUnderTest().startAndConnect()
        m.client.answerFetch(MediaId.MEDIA_ID_ROOT, listOf(category(MediaId.MEDIA_ID_COUNTRY_STATIONS, "Poland")))
        m.model.selectTab(Tab.COUNTRY)

        m.client.answer(COUNTRIES, emptyList())

        assertEquals(listOf("section:YOUR_COUNTRY", MediaId.MEDIA_ID_COUNTRY_STATIONS), m.rowIds())
    }

    @Test
    fun tappingYourCountryDrillsIntoTheCountrysStations() {
        val m = countriesShown(rootHasCountry = true)

        m.model.open(MediaId.MEDIA_ID_COUNTRY_STATIONS)

        assertEquals(MediaId.MEDIA_ID_COUNTRY_STATIONS, m.client.lastSubscription().parentId)
        assertEquals("Poland", m.state.title)
    }

    @Test
    fun yourCountryIsOnlyOnCountrysRoot() {
        val m = countriesShown(rootHasCountry = true)
        m.model.open(POLAND)

        m.client.answer(POLAND, listOf(station("pl-1")))

        assertEquals(listOf("pl-1"), m.rowIds())
    }

    @Test
    fun refreshRootReadsTheCountryItemAgain() {
        val m = countriesShown(rootHasCountry = true)

        m.model.refreshRoot()
        m.client.answerFetch(MediaId.MEDIA_ID_ROOT, emptyList())

        assertEquals(listOf(POLAND), m.rowIds())
    }

    // --- favourites, long-press, FAB -----------------------------------------------------------

    @Test
    fun theHeartMarksAStationAndTellsTheService() {
        val m = polandShown(listOf(station("a", favorite = false)))

        m.model.toggleFavorite("a")

        assertTrue((m.rows().single() as RowState.Station).isFavorite)
        assertEquals(OpenRadioService.CMD_MARK_FAVORITE, m.client.commands.last().first)
        assertEquals("The heart does not play", emptyList<Pair<String, String>>(), m.client.plays)
    }

    @Test
    fun theHeartUnmarksAMarkedStation() {
        val m = polandShown(listOf(station("a", favorite = true)))

        m.model.toggleFavorite("a")

        assertFalse((m.rows().single() as RowState.Station).isFavorite)
        assertEquals(OpenRadioService.CMD_UNMARK_FAVORITE, m.client.commands.last().first)
    }

    @Test
    fun aFreshAnswerWinsOverTheHeartsOwnFlip() {
        val m = polandShown(listOf(station("a", favorite = false)))
        m.model.toggleFavorite("a")

        m.client.answer(POLAND, listOf(station("a", favorite = false)))

        assertFalse((m.rows().single() as RowState.Station).isFavorite)
    }

    @Test
    fun mineRowsOfferEditRemoveAndTheMovesThatApply() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.MINE)
        m.client.answer(MINE, listOf(station("s1"), station("s2"), station("s3")))

        assertEquals(
            listOf(
                setOf(RowAction.EDIT, RowAction.REMOVE, RowAction.MOVE_DOWN),
                setOf(RowAction.EDIT, RowAction.REMOVE, RowAction.MOVE_UP, RowAction.MOVE_DOWN),
                setOf(RowAction.EDIT, RowAction.REMOVE, RowAction.MOVE_UP),
            ),
            m.rows().map { (it as RowState.Station).menu },
        )
    }

    @Test
    fun favRowsOfferMovesOnlyEvenForALocalStation() {
        val m = ModelUnderTest().startAndConnect()
        m.client.answer(FAV, listOf(station("x"), station("local")))

        assertEquals(
            listOf(setOf(RowAction.MOVE_DOWN), setOf(RowAction.MOVE_UP)),
            m.rows().map { (it as RowState.Station).menu },
        )
    }

    @Test
    fun aSingleFavoriteRowHasNoMenu() {
        val m = ModelUnderTest().startAndConnect()
        m.client.answer(FAV, listOf(station("x")))

        assertTrue((m.rows().single() as RowState.Station).menu.isEmpty())
    }

    @Test
    fun aMoveGoesToTheNeighboursPositionInTheShownNode() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.MINE)
        m.client.answer(MINE, listOf(station("s1"), station("s2"), station("s3")))

        assertEquals(MoveTarget("s2", MINE, 2), m.model.moveTarget("s2", MoveDirection.DOWN))
        assertEquals(MoveTarget("s2", MINE, 0), m.model.moveTarget("s2", MoveDirection.UP))
    }

    @Test
    fun noMoveAppliesAtTheEndsForUnknownRowsOrInNodesThatCannotBeSorted() {
        val m = ModelUnderTest().startAndConnect()
        m.model.selectTab(Tab.MINE)
        m.client.answer(MINE, listOf(station("s1"), station("s2")))

        assertNull(m.model.moveTarget("s1", MoveDirection.UP))
        assertNull(m.model.moveTarget("s2", MoveDirection.DOWN))
        assertNull(m.model.moveTarget("nope", MoveDirection.UP))

        m.model.selectTab(Tab.POPULAR)
        m.client.answer(POPULAR, listOf(station("p1"), station("p2")))
        assertNull(m.model.moveTarget("p1", MoveDirection.DOWN))
    }

    @Test
    fun addIsOfferedOnMineOnly() {
        val m = ModelUnderTest().startAndConnect()
        assertFalse(m.state.showAddFab)

        m.model.selectTab(Tab.MINE)
        assertTrue(m.state.showAddFab)

        m.model.search("rock")
        assertFalse("The FAB follows the node on top, not the tab", m.state.showAddFab)
    }

    // --- now playing and station details (REQ-001 to REQ-003, REQ-007, REQ-015) ---------------

    @Test
    fun theMiniPlayerOpensNowPlayingForTheStationShown() {
        val m = ModelUnderTest().startAndConnect().play()

        m.model.openNowPlaying()

        assertEquals(PlayerScreen.NOW_PLAYING, m.state.playerScreen)
        assertEquals("Arrow Classic Rock", m.state.nowPlaying!!.name)
    }

    @Test
    fun withNoStationNowPlayingStaysShut() {
        val m = ModelUnderTest().startAndConnect()

        m.model.openNowPlaying()

        assertEquals(PlayerScreen.NONE, m.state.playerScreen)
        assertNull(m.state.nowPlaying)
    }

    @Test
    fun aVisitToNowPlayingLeavesTheTabsStacksAndScrollAsTheyWere() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.selectTab(Tab.GENRE)
        m.model.search("rock")
        m.client.answer(MediaId.MEDIA_ID_SEARCH_FROM_APP, listOf(station("a"), station("b")))
        m.model.rememberScroll(m.state.levelKey, ScrollPosition(1, 12))
        val before = m.model.snapshot()
        val asked = m.client.subscriptions.size

        m.model.openNowPlaying()
        m.model.closePlayer()

        assertEquals(before, m.model.snapshot())
        assertEquals(ScrollPosition(1, 12), m.state.scroll)
        assertEquals(listOf("a", "b"), m.rowIds())
        assertEquals("A visit asked the library again", asked, m.client.subscriptions.size)
    }

    @Test
    fun backClosesNowPlayingBeforeItPopsATab() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.search("rock")
        m.model.openNowPlaying()

        assertTrue(m.model.back())

        assertEquals(PlayerScreen.NONE, m.state.playerScreen)
        assertEquals(
            listOf(Tab.FAV.rootId, MediaId.MEDIA_ID_SEARCH_FROM_APP),
            m.model.snapshot().stacks.getValue(Tab.FAV)
        )
    }

    @Test
    fun backOnStationDetailsReturnsToNowPlaying() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.openNowPlaying()
        m.model.openStationDetails()
        assertEquals(PlayerScreen.STATION_DETAILS, m.state.playerScreen)

        assertTrue(m.model.back())

        assertEquals(PlayerScreen.NOW_PLAYING, m.state.playerScreen)
    }

    @Test
    fun stationDetailsOpensOnlyFromNowPlaying() {
        val m = ModelUnderTest().startAndConnect().play()

        m.model.openStationDetails()

        assertEquals(PlayerScreen.NONE, m.state.playerScreen)
    }

    @Test
    fun theChevronClosesStationDetailsAndNowPlayingTogether() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.openNowPlaying()
        m.model.openStationDetails()

        m.model.closePlayer()

        assertEquals(PlayerScreen.NONE, m.state.playerScreen)
        assertEquals(PlayerScreen.NONE, m.model.snapshot().player)
    }

    @Test
    fun closeShutsNowPlayingWithTheScreen() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.openNowPlaying()

        m.model.close()

        assertEquals(PlayerScreen.NONE, m.state.playerScreen)
    }

    @Test
    fun aServiceThatResumesNothingShutsNowPlaying() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.openNowPlaying()
        m.model.stop()

        m.startAndConnect()

        assertEquals(PlayerScreen.NONE, m.state.playerScreen)
        assertNull(m.state.miniPlayer)
    }

    /**
     * The model is a process singleton, so a rotation or a theme switch, which destroys the
     * activity and stops and starts the model, finds Station details where it was.
     */
    @Test
    fun theOpenPlayerScreenOutlivesTheActivity() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.openNowPlaying()
        m.model.openStationDetails()
        m.model.stop()

        m.model.start()
        m.client.currentMediaItem = station("s1", "Arrow Classic Rock")
        m.client.mediaMetadata = MediaMetadata.Builder().setTitle("Arrow Classic Rock").build()
        m.client.listener.onConnected()

        assertEquals(PlayerScreen.STATION_DETAILS, m.state.playerScreen)
    }

    @Test
    fun anotherStationKeepsNowPlayingOpenOnIt() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.openNowPlaying()
        m.model.openStationDetails()

        m.play("s2", "Capital FM", "")

        assertEquals(PlayerScreen.STATION_DETAILS, m.state.playerScreen)
        assertEquals("Capital FM", m.state.nowPlaying!!.name)
        assertEquals("s2", m.state.playingId)
    }

    @Test
    fun theNowPlayingHeartMarksAStationThatNoShownListHolds() {
        val m = ModelUnderTest().startAndConnect().play()
        m.client.answer(MediaId.MEDIA_ID_FAVORITES_LIST, emptyList())
        m.model.openNowPlaying()

        m.model.toggleCurrentFavorite()

        assertTrue(m.state.nowPlaying!!.isFavorite)
        assertEquals(OpenRadioService.CMD_MARK_FAVORITE, m.client.commands.last().first)
        assertEquals("s1", OpenRadioStore.extractMediaId(m.client.commands.last().second))
    }

    @Test
    fun theNowPlayingHeartShowsAtOnceOnTheStationsRow() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.selectTab(Tab.POPULAR)
        m.client.answer(MediaId.MEDIA_ID_POPULAR_STATIONS, listOf(station("s1"), station("s2")))
        m.model.openNowPlaying()

        m.model.toggleCurrentFavorite()

        assertEquals(listOf(true, false), m.rows().map { (it as RowState.Station).isFavorite })
    }

    @Test
    fun aRowHeartOfThePlayingStationShowsOnNowPlaying() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.selectTab(Tab.MINE)
        m.client.answer(MediaId.MEDIA_ID_LOCAL_RADIO_STATIONS_LIST, listOf(station("s1")))

        m.model.toggleFavorite("s1")
        m.model.openNowPlaying()

        assertTrue(m.state.nowPlaying!!.isFavorite)
    }

    @Test
    fun theHeartOfASearchResultRowIsTheStationsHeart() {
        val m = ModelUnderTest().startAndConnect().play()
        m.model.search("rock")
        m.client.answer(MediaId.MEDIA_ID_SEARCH_FROM_APP, listOf(station(MediaId.makeSearchId("s1"))))
        m.model.openNowPlaying()

        m.model.toggleCurrentFavorite()

        assertTrue((m.rows().single() as RowState.Station).isFavorite)
    }

    // --- helpers -------------------------------------------------------------------------------

    private fun countriesShown(rootHasCountry: Boolean = false): ModelUnderTest {
        val m = ModelUnderTest().startAndConnect()
        val root = if (rootHasCountry) listOf(category(MediaId.MEDIA_ID_COUNTRY_STATIONS, "Poland")) else emptyList()
        m.client.answerFetch(MediaId.MEDIA_ID_ROOT, root)
        m.model.selectTab(Tab.COUNTRY)
        m.client.answer(COUNTRIES, listOf(category(POLAND, "Poland")))
        return m
    }

    private fun polandShown(rows: List<androidx.media3.common.MediaItem>): ModelUnderTest {
        val m = countriesShown()
        m.model.open(POLAND)
        m.client.answer(POLAND, rows)
        return m
    }

    /**
     * Returns every state published while [action] ran, in order. The collector runs on
     * [Dispatchers.Unconfined], so it is resumed inside each publication; an equal state is not
     * published at all.
     */
    private fun ModelUnderTest.statesDuring(action: () -> Unit): List<MainScreenState> {
        val states = mutableListOf<MainScreenState>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            model.state.drop(1).collect { states.add(it) }
        }
        action()
        job.cancel()
        return states
    }

    private companion object {
        const val FAV = MediaId.MEDIA_ID_FAVORITES_LIST
        const val MINE = MediaId.MEDIA_ID_LOCAL_RADIO_STATIONS_LIST
        const val POPULAR = MediaId.MEDIA_ID_POPULAR_STATIONS
        const val COUNTRIES = MediaId.MEDIA_ID_COUNTRIES_LIST
        const val GENRES = MediaId.MEDIA_ID_ALL_CATEGORIES
        const val POLAND = MediaId.MEDIA_ID_COUNTRIES_LIST + "PL"
        const val AUSTRIA = MediaId.MEDIA_ID_COUNTRIES_LIST + "AT"
        const val JAZZ = MediaId.MEDIA_ID_CHILD_CATEGORIES + "jazz"

        /** What a request carries when its bundle holds no search query. */
        const val NO_QUERY = AppUtils.USE_CUR_SEARCH_QUERY
    }
}
