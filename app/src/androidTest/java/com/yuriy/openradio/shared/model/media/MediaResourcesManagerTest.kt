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

package com.yuriy.openradio.shared.model.media

import android.content.Context
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.yuriy.openradio.shared.model.media.MediaStream.Companion.BIT_RATE_DEFAULT
import com.yuriy.openradio.shared.model.net.UrlLayerRadioBrowserImpl
import com.yuriy.openradio.shared.model.storage.cache.api.InMemoryApiCache
import com.yuriy.openradio.shared.model.storage.cache.api.PersistentApiCache
import com.yuriy.openradio.shared.model.storage.cache.api.PersistentApiDb
import com.yuriy.openradio.shared.service.OpenRadioService
import com.yuriy.openradio.shared.service.ServiceBrowser
import com.yuriy.openradio.shared.service.ServiceStorages
import com.yuriy.openradio.shared.service.assertRadioBrowserIsBound
import com.yuriy.openradio.shared.utils.AppUtils
import com.yuriy.openradio.testing.UNREACHABLE_ORIGIN
import com.yuriy.openradio.testing.onMainThread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

@UnstableApi
@RunWith(AndroidJUnit4::class)
class MediaResourcesManagerTest {

    private lateinit var mContext: Context

    /**
     * The service's own storages, because the service is what answers these browses. Clearing a
     * parallel instance would wipe the files and leave the service's cached favorites and latest
     * station in place, and a service started after that would adopt the cached station.
     */
    private lateinit var mStorages: ServiceStorages

    private lateinit var mApiCache: PersistentApiCache

    private var mResourcesManager: MediaResourcesManager? = null

    @Before
    fun setUp() {
        mContext = InstrumentationRegistry.getInstrumentation().targetContext
        mStorages = ServiceStorages(mContext)
        mApiCache = PersistentApiCache(mContext, PersistentApiDb.DATABASE_DEFAULT_FILE_NAME)
        clearState()
        ServiceBrowser.invalidateTheBrowseTree()
    }

    @After
    fun tearDown() {
        mResourcesManager?.let { manager -> onMainThread(manager::clean) }
        clearState()
    }

    /**
     * A persistent hit is promoted into the in-memory cache, whose map is static, so the search
     * fixture would otherwise keep answering for every later class that searches the same query.
     */
    private fun clearState() {
        mApiCache.clear()
        InMemoryApiCache().clear()
        mStorages.clear()
    }

    @Test
    fun addingFirstLocalRefreshesRootSubscription() {
        val manager = connectedManager()
        val results = LinkedBlockingQueue<ChildrenResult>()

        manager.subscribe(MediaId.MEDIA_ID_ROOT, subscription(results))

        val initial = awaitChildren(results) { true }
        assertFalse("Initial root load failed", initial.error)
        assertTrue("Initial root load must replace the spinner state", initial.replace)
        assertFalse(initial.containsLocals())

        val station = RadioStation.makeDefaultInstance(mStorages.locals.getId())
        station.name = "Regression station"
        station.setVariant(BIT_RATE_DEFAULT, "$UNREACHABLE_ORIGIN/stream")
        station.isLocal = true
        mStorages.locals.add(station)

        val commandSent = runBlocking(Dispatchers.Main) {
            manager.sendCommand(OpenRadioService.CMD_UPDATE_TREE, Bundle())
        }
        assertTrue("Browse-tree update command was not sent", commandSent)

        val refreshed = awaitChildren(results, ChildrenResult::containsLocals)
        assertFalse("Root refresh failed", refreshed.error)
        assertTrue("Root refresh must replace existing rows", refreshed.replace)
    }

    /**
     * The phone's search, end to end over a real connection: the top bar's search field pushes
     * [MediaId.MEDIA_ID_SEARCH_FROM_APP] onto the browse stack through
     * `com.yuriy.openradio.shared.presenter.main.MainScreenModel.submitSearch`, and the model's
     * `search` hands it straight to [MediaResourcesManager.subscribe] with the query bundle, which
     * is what is reproduced here.
     *
     * Nothing in the service browses that id, so the manager has to answer it with `getSearchResult`
     * instead: the ids that come back carry the `search:` prefix only
     * [com.yuriy.openradio.shared.model.media.item.MediaItemSearchFromService] adds.
     *
     * The provider response is seeded into the Room API cache, keyed the way
     * [com.yuriy.openradio.shared.model.ModelLayerImpl] keys it, so nothing leaves the device.
     */
    @Test
    fun searchingFromTheAppIsAnsweredWithTaggedStations() {
        val manager = connectedManager()
        assertRadioBrowserIsBound(rootIds(manager))
        mApiCache.put(searchUrl(SEARCH_QUERY), SEARCH_RESPONSE)
        val results = LinkedBlockingQueue<ChildrenResult>()

        manager.subscribe(
            MediaId.MEDIA_ID_SEARCH_FROM_APP,
            subscription(results),
            bundle = AppUtils.makeSearchQueryBundle(SEARCH_QUERY)
        )

        val loaded = awaitChildren(results) { it.parentId == MediaId.MEDIA_ID_SEARCH_FROM_APP }
        assertFalse("Search from the app failed", loaded.error)
        assertTrue("Search results must replace whatever the list showed", loaded.replace)
        assertEquals(
            listOf(MediaId.makeSearchId(SEARCH_STATION_ID)),
            loaded.children.map { it.mediaId }
        )
        assertEquals(SEARCH_STATION_NAME, loaded.children.single().mediaMetadata.title)
    }

    /**
     * The service answers a node it has no command for with an error code. The manager used to
     * hand that on as an empty list, so a screen could not tell a failed load from an empty node.
     */
    @Test
    fun aNodeTheServiceCannotBrowseIsReportedAsAnError() {
        val manager = connectedManager()
        val results = LinkedBlockingQueue<ChildrenResult>()

        manager.subscribe(UNKNOWN_NODE, subscription(results))

        val answer = awaitChildren(results) { it.parentId == UNKNOWN_NODE }
        assertTrue("A node the service cannot browse was answered as a list", answer.error)
    }

    /**
     * @return the ids [manager] is offered at the root, which show the provider the service bound.
     */
    private fun rootIds(manager: MediaResourcesManager): List<String> {
        val results = LinkedBlockingQueue<ChildrenResult>()
        manager.subscribe(MediaId.MEDIA_ID_ROOT, subscription(results))
        return awaitChildren(results) { it.parentId == MediaId.MEDIA_ID_ROOT }.children.map { it.mediaId }
    }

    /**
     * The cache key is the provider URL, which [UrlLayerRadioBrowserImpl] builds before any DNS
     * mirror is resolved, so it can be reproduced here without touching the network.
     */
    private fun searchUrl(query: String): String {
        return UrlLayerRadioBrowserImpl().getSearchUrl(query).toString()
    }

    private fun connectedManager(): MediaResourcesManager {
        val connected = CountDownLatch(1)
        val manager = MediaResourcesManager(
            mContext,
            javaClass.simpleName,
            object : MediaResourceManagerListener {
                override fun onConnected() {
                    connected.countDown()
                }

                override fun onPlaybackStateChanged(state: PlaybackState) = Unit

                override fun onMetadataChanged(metadata: MediaMetadata) = Unit
            }
        )
        mResourcesManager = manager
        assertTrue("Media browser did not connect", connected.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
        return manager
    }

    private fun subscription(results: LinkedBlockingQueue<ChildrenResult>): MediaItemsSubscription {
        return object : MediaItemsSubscription {
            override fun onChildrenLoaded(
                parentId: String,
                children: List<MediaItem>,
                replace: Boolean
            ) {
                results.add(ChildrenResult(parentId, children, replace, false))
            }

            override fun onError(parentId: String) {
                results.add(ChildrenResult(parentId, emptyList(), false, true))
            }
        }
    }

    private fun awaitChildren(
        results: LinkedBlockingQueue<ChildrenResult>,
        predicate: (ChildrenResult) -> Boolean
    ): ChildrenResult {
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(TIMEOUT_SECONDS)
        while (System.nanoTime() < deadline) {
            val remaining = deadline - System.nanoTime()
            val result = results.poll(remaining, TimeUnit.NANOSECONDS) ?: break
            if (predicate(result)) {
                return result
            }
        }
        throw AssertionError("Expected media children callback was not received")
    }

    private data class ChildrenResult(
        val parentId: String,
        val children: List<MediaItem>,
        val replace: Boolean,
        val error: Boolean
    ) {
        fun containsLocals(): Boolean {
            return parentId == MediaId.MEDIA_ID_ROOT &&
                children.any { it.mediaId == MediaId.MEDIA_ID_LOCAL_RADIO_STATIONS_LIST }
        }
    }

    private companion object {
        const val TIMEOUT_SECONDS = 10L

        /**
         * A parent id no browse command answers, so the service replies with an error code.
         */
        const val UNKNOWN_NODE = "__NO_SUCH_NODE__"

        /**
         * The service files a search under its query string in the browse tree and never
         * invalidates it, so this query is owned by this case alone.
         */
        const val SEARCH_QUERY = "Jazz & Blues, searched from the app"

        const val SEARCH_STATION_ID = "app-search-station"

        const val SEARCH_STATION_NAME = "Seeded App Search Station"

        val SEARCH_RESPONSE = """
            [{
              "stationuuid": "$SEARCH_STATION_ID",
              "name": "$SEARCH_STATION_NAME",
              "country": "Poland",
              "countrycode": "PL",
              "bitrate": 128,
              "lastcheckok": 1,
              "url": "$UNREACHABLE_ORIGIN/stream",
              "url_resolved": "$UNREACHABLE_ORIGIN/resolved"
            }]
        """.trimIndent()
    }
}
