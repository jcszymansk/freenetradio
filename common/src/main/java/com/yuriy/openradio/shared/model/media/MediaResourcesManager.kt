/*
 * Copyright 2017-2021 The "Open Radio" Project. Author: Chernyshov Yuriy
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

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.concurrent.futures.await
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaBrowser
import androidx.media3.session.MediaController
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.yuriy.openradio.shared.dependencies.DependencyRegistryCommon
import com.yuriy.openradio.shared.service.OpenRadioService
import com.yuriy.openradio.shared.utils.AppLogger
import com.yuriy.openradio.shared.utils.AppUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Created by Chernyshov Yurii
 * At Android Studio
 * On 29/06/17
 * E-Mail: chernyshov.yuriy@gmail.com
 */

/**
 *
 *
 * @param mListener Listener for the media resources events. Acts as proxy between this manager and callee Activity.
 */
@UnstableApi
class MediaResourcesManager(
    context: Context,
    className: String,
    private val mListener: MediaResourceManagerListener
) : MediaLibraryClient {
    /**
     * Tag string to use in logging message.
     */
    private val mClassName = "MdRsrcsMgr $className"

    /**
     * Browses media content offered by a [android.service.media.MediaBrowserService].
     */
    private var mMediaBrowser: MediaBrowser? = null

    private val mCoroutineContext = Dispatchers.Main
    private val mScope = CoroutineScope(mCoroutineContext + SupervisorJob())

    private val mPlayerListener = PlayerListener()

    private val mPlayer: Player? get() = mMediaBrowser

    private var mNowPlaying: MediaItem? = null
    private var mSubscribedParentId = AppUtils.EMPTY_STRING
    private var mSubscriptionCallback: MediaItemsSubscription? = null
    private val mShownSearch = ShownSearch()

    /**
     * Constructor.
     */
    init {
        mScope.launch {
            AppLogger.d("$mClassName start browser")
            mMediaBrowser =
                MediaBrowser.Builder(
                    context,
                    SessionToken(context, ComponentName(context, OpenRadioService::class.java))
                )
                    .setListener(BrowserListener())
                    .buildAsync()
                    .await()
            mMediaBrowser?.addListener(mPlayerListener)
            val root = mMediaBrowser?.getLibraryRoot(null)?.await()?.value
            AppLogger.d("$mClassName root '${root?.mediaId}'")
            mListener.onConnected()
        }
    }

    /**
     * @return the children of [parentId] on [page], or null when there is no browser, the service
     *   answered with an error code, or the request failed. An empty list is a real answer: a node
     *   with no children, or a page past the end.
     */
    private suspend fun fetch(parentId: String, page: Int = 0, bundle: Bundle = Bundle()): List<MediaItem>? {
        val browser = mMediaBrowser ?: return null
        val future = if (parentId == MediaId.MEDIA_ID_SEARCH_FROM_APP ||
            parentId == MediaId.MEDIA_ID_SEARCH_FROM_SERVICE
        ) {
            browser.getSearchResult(searchQuery(bundle), page, DependencyRegistryCommon.PAGE_SIZE, null)
        } else {
            browser.getChildren(parentId, page, DependencyRegistryCommon.PAGE_SIZE, null)
        }
        val result = try {
            future.await()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            AppLogger.e("$mClassName fetch of $parentId page $page failed", failure)
            return null
        }
        if (result.resultCode != LibraryResult.RESULT_SUCCESS) {
            AppLogger.w("$mClassName fetch of $parentId page $page answered ${result.resultCode}")
            return null
        }
        return result.value?.toList() ?: emptyList()
    }

    private fun deliver(
        callback: MediaItemsSubscription,
        parentId: String,
        children: List<MediaItem>?,
        replace: Boolean
    ) {
        if (children == null) {
            callback.onError(parentId)
        } else {
            callback.onChildrenLoaded(parentId, children, replace)
        }
    }

    /**
     * @return the query the service is asked for when searching with [bundle], which is also what
     *   it names when it tells of a changed result for that search.
     */
    private fun searchQuery(bundle: Bundle): String {
        val query = AppUtils.getSearchQueryFromBundle(bundle)
        // TODO: Investigate an empty search
        return if (query.trim().isEmpty()) "Jazz" else query
    }

    override suspend fun sendCommand(command: String, parameters: Bundle?): Boolean =
        sendCommand(command, parameters) { _, _ -> }

    override suspend fun sendCommand(
        command: String,
        parameters: Bundle?,
        resultCallback: ((Int, Bundle?) -> Unit)
    ): Boolean = if (mMediaBrowser?.isConnected == true) {
        val args = parameters ?: Bundle()
        mMediaBrowser?.sendCustomCommand(SessionCommand(command, args), args)?.await()?.let {
            resultCallback(it.resultCode, it.extras)
        }
        true
    } else {
        false
    }

    override fun clean() {
        mShownSearch.clear()
        mMediaBrowser?.let {
            it.removeListener(mPlayerListener)
            it.release()
        }
    }

    /**
     * Queries for information about the media items that are contained within the specified id and subscribes to
     * receive updates when they change.
     *
     * @param parentId The id of the parent media item whose list of children will be subscribed.
     * @param callback The callback to receive the list of children.
     */
    override fun subscribe(
        parentId: String,
        callback: MediaItemsSubscription?,
        page: Int,
        bundle: Bundle
    ) {
        AppLogger.i("$mClassName subscribe:$parentId, page:$page")
        if (callback == null) {
            AppLogger.e("$mClassName subscribe callback is null")
            return
        }
        mScope.launch {
            if (page != 0) {
                deliver(callback, parentId, fetch(parentId, page, bundle), false)
                return@launch
            }

            val browser = mMediaBrowser ?: return@launch
            if (mSubscribedParentId.isNotEmpty() && mSubscribedParentId != parentId) {
                browser.unsubscribe(mSubscribedParentId).await()
                mSubscribedParentId = AppUtils.EMPTY_STRING
                mSubscriptionCallback = null
            }
            if (parentId == MediaId.MEDIA_ID_SEARCH_FROM_APP ||
                parentId == MediaId.MEDIA_ID_SEARCH_FROM_SERVICE
            ) {
                mShownSearch.show(ShownSearch.Search(parentId, searchQuery(bundle), bundle, callback))
                deliver(callback, parentId, fetch(parentId, bundle = bundle), true)
                return@launch
            }
            mShownSearch.clear()
            if (mSubscribedParentId == parentId) {
                mSubscriptionCallback = callback
                deliver(callback, parentId, fetch(parentId, bundle = bundle), true)
                return@launch
            }

            mSubscribedParentId = parentId
            mSubscriptionCallback = callback
            browser.subscribe(parentId, null).await()
            deliver(callback, parentId, fetch(parentId, bundle = bundle), true)
        }
    }

    override fun fetchChildren(parentId: String, callback: MediaItemsSubscription) {
        AppLogger.i("$mClassName fetch once:$parentId")
        mScope.launch { deliver(callback, parentId, fetch(parentId), true) }
    }

    /**
     * Gets the root id.<br></br>
     * Note that the root id may become invalid or change when when the browser is disconnected.
     *
     * @return Root Id.
     */
    val root: String
        get() = mMediaBrowser?.getLibraryRoot(null)?.get()?.value?.mediaId ?: ""

    /**
     * @return Metadata.
     */
    override val mediaMetadata: MediaMetadata?
        get() = mPlayer?.mediaMetadata

    override val currentMediaItem: MediaItem?
        get() = mPlayer?.currentMediaItem

    override val playbackState: PlaybackState
        get() {
            val player = mPlayer ?: return PlaybackState()
            return PlaybackState(player.playbackState, player.playWhenReady)
        }

    private fun updateNowPlaying(player: Player?) {
        val mediaItem = player?.currentMediaItem ?: MediaItem.EMPTY
        if (mediaItem == MediaItem.EMPTY) {
            return
        }
        // Reload the complete item from the service.
        val mediaItemFuture = mMediaBrowser?.getItem(mediaItem.mediaId)
        mediaItemFuture?.addListener(
            { mNowPlaying = mediaItemFuture.get().value },
            MoreExecutors.directExecutor()
        )
    }

    /**
     *
     */
    override fun playFromMediaId(mediaItem: MediaItem, parentMediaId: String) {
        val player = mPlayer
        val isPrepared = player?.playbackState != Player.STATE_IDLE
        if (isPrepared && mediaItem.mediaId == mNowPlaying?.mediaId) {
            AppLogger.w(
                "Playable item ${mediaItem.mediaId} is active already"
            )
        } else {
            mScope.launch {
                val playlist = (fetch(parentMediaId) ?: emptyList())
                    .filter { it.mediaMetadata.isPlayable ?: false }
                    .toMutableList()
                if (playlist.isEmpty()) {
                    playlist.add(mediaItem)
                }
                val indexOf = playlist.indexOf(mediaItem)
                val startWindowIndex = if (indexOf >= 0) indexOf else 0
                player?.setMediaItems(
                    playlist, startWindowIndex, /* startPositionMs= */ C.TIME_UNSET
                )
                player?.prepare()
                player?.play()
            }
        }
    }

    override fun play() {
        mPlayer?.play()
    }

    private inner class BrowserListener : MediaBrowser.Listener {
        override fun onCustomCommand(
            controller: MediaController,
            command: SessionCommand,
            args: Bundle
        ): ListenableFuture<SessionResult> {
            AppLogger.d("TODO: BrowserListener Custom Command $command")
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }

        override fun onDisconnected(controller: MediaController) {
            AppLogger.d("TODO: BrowserListener Disconnected")
        }

        override fun onChildrenChanged(
            browser: MediaBrowser,
            parentId: String,
            itemCount: Int,
            params: MediaLibraryService.LibraryParams?
        ) {
            AppLogger.d("$mClassName children changed for $parentId, count:$itemCount")
            if (parentId != mSubscribedParentId) {
                return
            }
            val callback = mSubscriptionCallback ?: return
            mScope.launch {
                deliver(callback, parentId, fetch(parentId), true)
            }
        }

        override fun onSearchResultChanged(
            browser: MediaBrowser,
            query: String,
            itemCount: Int,
            params: MediaLibraryService.LibraryParams?
        ) {
            AppLogger.d("$mClassName search result changed for '$query', count:$itemCount")
            val search = mShownSearch.changed(query) ?: return
            mScope.launch {
                deliver(search.callback, search.parentId, fetch(search.parentId, bundle = search.bundle), true)
            }
        }
    }

    @UnstableApi
    private inner class PlayerListener : Player.Listener {

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            mListener.onMetadataChanged(mediaMetadata)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_READY -> {
                    updateNowPlaying(mPlayer)
                }
            }
        }

        override fun onEvents(player: Player, events: Player.Events) {
            if (events.contains(Player.EVENT_PLAY_WHEN_READY_CHANGED)
                || events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED)
                || events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)
            ) {
                mListener.onPlaybackStateChanged(PlaybackState(player.playbackState, player.playWhenReady))
                if (player.playbackState != Player.STATE_IDLE) {
                    //networkFailure.postValue(false)
                }
            }
        }

        override fun onPlayerErrorChanged(error: PlaybackException?) {
            when (error?.errorCode) {
                PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
                PlaybackException.ERROR_CODE_IO_INVALID_HTTP_CONTENT_TYPE,
                PlaybackException.ERROR_CODE_IO_CLEARTEXT_NOT_PERMITTED,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT -> {
                    //networkFailure.postValue(true)
                }
            }
        }
    }
}
