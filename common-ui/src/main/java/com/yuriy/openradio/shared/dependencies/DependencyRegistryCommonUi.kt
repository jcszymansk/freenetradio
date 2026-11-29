/*
 * Copyright 2022 The "Open Radio" Project. Author: Chernyshov Yuriy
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

package com.yuriy.openradio.shared.dependencies

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaLibraryInfo
import androidx.media3.common.util.UnstableApi
import com.yuriy.openradio.shared.model.eq.EqualizerLayer
import com.yuriy.openradio.shared.model.logging.LoggingLayer
import com.yuriy.openradio.shared.model.logging.LoggingLayerImpl
import com.yuriy.openradio.shared.model.media.MediaResourcesManager
import com.yuriy.openradio.shared.model.media.RadioStation
import com.yuriy.openradio.shared.model.media.RadioStationManagerLayer
import com.yuriy.openradio.shared.model.net.NetworkLayer
import com.yuriy.openradio.shared.model.source.SourcesLayer
import com.yuriy.openradio.shared.model.storage.DeviceLocalsStorage
import com.yuriy.openradio.shared.model.storage.FavoritesStorage
import com.yuriy.openradio.shared.model.storage.FileStoreManager
import com.yuriy.openradio.shared.model.storage.LatestRadioStationStorage
import com.yuriy.openradio.shared.model.storage.LocationStorage
import com.yuriy.openradio.shared.model.storage.NetworkSettingsStorage
import com.yuriy.openradio.shared.model.storage.StorageManagerLayer
import com.yuriy.openradio.shared.model.storage.StorageManagerLayerImpl
import com.yuriy.openradio.shared.model.timer.SleepTimerModel
import com.yuriy.openradio.shared.permission.PermissionChecker
import com.yuriy.openradio.shared.presenter.eq.EqualizerModel
import com.yuriy.openradio.shared.presenter.main.CountrySetting
import com.yuriy.openradio.shared.presenter.main.CountrySettingImpl
import com.yuriy.openradio.shared.presenter.main.FavoriteLookup
import com.yuriy.openradio.shared.presenter.main.LastPlayedStation
import com.yuriy.openradio.shared.presenter.main.MainScreenModel
import com.yuriy.openradio.shared.presenter.main.NowPlayingTracker
import com.yuriy.openradio.shared.presenter.main.ScreenClose
import com.yuriy.openradio.shared.presenter.screen.ScreenStack
import com.yuriy.openradio.shared.presenter.settings.BluetoothPermission
import com.yuriy.openradio.shared.presenter.settings.BufferBounds
import com.yuriy.openradio.shared.presenter.settings.CountryList
import com.yuriy.openradio.shared.presenter.settings.DiagnosticsModel
import com.yuriy.openradio.shared.presenter.settings.SettingsModel
import com.yuriy.openradio.shared.presenter.settings.SourceChoiceModel
import com.yuriy.openradio.shared.presenter.settings.StationTransferModel
import com.yuriy.openradio.shared.presenter.settings.StreamBufferingModel
import com.yuriy.openradio.shared.presenter.settings.UserAgentModel
import com.yuriy.openradio.shared.presenter.settings.aboutRows
import com.yuriy.openradio.shared.presenter.settings.appVersion
import com.yuriy.openradio.shared.presenter.station.ImagePermission
import com.yuriy.openradio.shared.presenter.station.LocalStations
import com.yuriy.openradio.shared.presenter.station.StationActionsModel
import com.yuriy.openradio.shared.presenter.station.StationFormModel
import com.yuriy.openradio.shared.presenter.timer.SleepTimerScreenModel
import com.yuriy.openradio.shared.service.location.LocationService
import com.yuriy.openradio.shared.utils.AppUtils
import com.yuriy.openradio.shared.view.dialog.AddEditStationDialogPresenter
import com.yuriy.openradio.shared.view.dialog.AddEditStationDialogPresenterImpl
import com.yuriy.openradio.shared.view.dialog.BaseAddEditStationDialog
import com.yuriy.openradio.shared.view.dialog.EditStationDialog
import com.yuriy.openradio.shared.view.dialog.EditStationPresenter
import com.yuriy.openradio.shared.view.dialog.EditStationPresenterImpl
import com.yuriy.openradio.shared.view.dialog.RemoveStationDialog
import com.yuriy.openradio.shared.view.dialog.RemoveStationDialogPresenter
import com.yuriy.openradio.shared.view.dialog.RemoveStationDialogPresenterImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.util.concurrent.atomic.AtomicBoolean

object DependencyRegistryCommonUi :
    NetworkLayerDependency, LocationStorageDependency, FavoritesStorageDependency,
    DeviceLocalsStorageDependency, EqualizerLayerDependency, RadioStationManagerLayerDependency,
    NetworkSettingsStorageDependency, SourcesLayerDependency,
    LatestRadioStationStorageDependency, SleepTimerModelDependency {

    private const val MAIN_SCREEN_CLIENT = "MainScreen"

    private lateinit var sEditStationPresenter: EditStationPresenter
    private lateinit var sRemoveStationDialogPresenter: RemoveStationDialogPresenter
    private lateinit var sAddEditStationDialogPresenter: AddEditStationDialogPresenter
    private lateinit var sStorageManagerLayer: StorageManagerLayer
    private lateinit var sNetworkLayer: NetworkLayer
    private lateinit var sLocationStorage: LocationStorage
    private lateinit var sFavoritesStorage: FavoritesStorage
    private lateinit var sDeviceLocalsStorage: DeviceLocalsStorage
    private lateinit var sNetworkSettingsStorage: NetworkSettingsStorage
    private lateinit var sEqualizerLayer: EqualizerLayer
    private lateinit var sRadioStationManagerLayer: RadioStationManagerLayer
    private lateinit var sSourcesLayer: SourcesLayer
    private lateinit var sLoggingLayer: LoggingLayer
    private lateinit var sFileStoraManager: FileStoreManager
    private lateinit var sMainScreenModel: MainScreenModel
    private lateinit var sCountrySetting: CountrySetting
    private lateinit var sLatestRadioStationStorage: LatestRadioStationStorage
    private lateinit var sSettingsModels: SettingsModels
    private lateinit var sScreenClose: ScreenClose
    private lateinit var sSleepTimerModel: SleepTimerModel

    @Volatile
    private var sInit = AtomicBoolean(false)

    /**
     * Init with application's context only!
     */
    @OptIn(UnstableApi::class)
    fun init(context: Context) {
        if (sInit.get()) {
            return
        }
        DependencyRegistryCommon.injectNetworkLayer(this)
        DependencyRegistryCommon.injectLocationStorage(this)
        DependencyRegistryCommon.injectFavoritesStorage(this)
        DependencyRegistryCommon.injectDeviceLocalsStorage(this)
        DependencyRegistryCommon.injectEqualizerLayer(this)
        DependencyRegistryCommon.injectRadioStationManagerLayer(this)
        DependencyRegistryCommon.injectNetworkSettingsStorage(this)
        DependencyRegistryCommon.injectSourcesLayer(this)
        DependencyRegistryCommon.injectLatestRadioStationStorage(this)
        DependencyRegistryCommon.injectSleepTimerModel(this)
        sLoggingLayer = LoggingLayerImpl(context)
        val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        val nowPlaying = NowPlayingTracker(
            // A recreated service always adopts the latest station (OpenRadioService.onCreate),
            // so a play request resumes it whenever there is one.
            LastPlayedStation { sLatestRadioStationStorage.get() },
            FavoriteLookup { sFavoritesStorage.isFavorite(it) },
            uiScope
        )
        sMainScreenModel = MainScreenModel(
            { listener -> MediaResourcesManager(context, MAIN_SCREEN_CLIENT, listener) },
            sSourcesLayer,
            { sNetworkLayer.checkConnectivityAndNotify(context) },
            nowPlaying,
            uiScope
        )
        sCountrySetting = CountrySettingImpl(sLocationStorage, sMainScreenModel, uiScope)
        sEditStationPresenter = EditStationPresenterImpl(
            sFavoritesStorage,
            sDeviceLocalsStorage
        )
        sStorageManagerLayer = StorageManagerLayerImpl(
            sFavoritesStorage,
            sDeviceLocalsStorage
        )
        sRemoveStationDialogPresenter = RemoveStationDialogPresenterImpl(
            context,
            sRadioStationManagerLayer
        )
        sAddEditStationDialogPresenter = AddEditStationDialogPresenterImpl(
            context,
            sRadioStationManagerLayer
        )
        sFileStoraManager = FileStoreManager()

        // Last, because FileStoreManager's own init reads sStorageManagerLayer through
        // injectStorageManagerLayer: building this block earlier, or moving the manager's
        // construction earlier, makes every app start throw UninitializedPropertyAccessException.
        val screens = ScreenStack()
        val version = appVersion(
            AppUtils.getApplicationVersion(context),
            AppUtils.getApplicationVersionCode(context)
        )
        val notices = ToastNotices(context)
        val buffers = BufferStoreImpl(context)
        val userAgentStore = UserAgentStoreImpl(context)
        val bounds = BufferBounds(
            context.resources.getInteger(com.yuriy.openradio.R.integer.min_buffer_val),
            context.resources.getInteger(com.yuriy.openradio.R.integer.max_buffer_val)
        )
        sSettingsModels = SettingsModels(
            screens = screens,
            settings = SettingsModel(
                GeneralSettingsImpl(context, sNetworkSettingsStorage),
                buffers,
                userAgentStore,
                sCountrySetting,
                CountryList { LocationService.getCountriesWithLocation(context).toList() },
                sSourcesLayer,
                sMainScreenModel.serviceCommander,
                BluetoothPermission {
                    AppUtils.hasVersionS() && !PermissionChecker.isBluetoothConnectGranted(context)
                },
                screens,
                version,
                uiScope
            ),
            source = SourceChoiceModel(sSourcesLayer, AppRestartImpl(context), screens),
            buffering = StreamBufferingModel(buffers, bounds, screens),
            userAgent = UserAgentModel(userAgentStore, screens),
            diagnostics = DiagnosticsModel(sLoggingLayer, notices, screens, uiScope),
            transfers = StationTransferModel(
                StationFilesImpl(context, sFileStoraManager), notices, uiScope
            ),
            about = aboutRows(version, MediaLibraryInfo.VERSION),
            equalizer = EqualizerModel(sEqualizerLayer, screens),
            sleepTimer = SleepTimerScreenModel(sSleepTimerModel, screens, notices),
            stationActions = StationActionsModel(
                context,
                sRadioStationManagerLayer,
                sMainScreenModel.serviceCommander,
                sMainScreenModel,
                uiScope
            ),
            stationForm = StationFormModel(
                context,
                sRadioStationManagerLayer,
                object : LocalStations {
                    override fun station(mediaId: String): RadioStation =
                        sDeviceLocalsStorage[mediaId]

                    override fun isFavorite(station: RadioStation): Boolean =
                        sFavoritesStorage.isFavorite(station)
                },
                sMainScreenModel.serviceCommander,
                screens,
                notices,
                ToastStationNotices(context),
                ImagePermission { !PermissionChecker.isExternalStorageGranted(context) },
                LocationService.COUNTRY_CODE_TO_NAME.values.sorted().distinct(),
                AppUtils.predefinedCategories().toList(),
                uiScope
            ),
        )
        // Closing the app (the notification's close action, the sleep timer) must not leave a
        // settings screen to open on next time, as it leaves no tab drilled down.
        sScreenClose = ScreenClose {
            screens.clear()
            sMainScreenModel.close()
        }

        sInit.set(true)
    }

    override fun configureWith(sourcesLayer: SourcesLayer) {
        sSourcesLayer = sourcesLayer
    }

    override fun configureWith(networkLayer: NetworkLayer) {
        sNetworkLayer = networkLayer
    }

    override fun configureWith(locationStorage: LocationStorage) {
        sLocationStorage = locationStorage
    }

    override fun configureWith(favoritesStorage: FavoritesStorage) {
        sFavoritesStorage = favoritesStorage
    }

    override fun configureWith(deviceLocalsStorage: DeviceLocalsStorage) {
        sDeviceLocalsStorage = deviceLocalsStorage
    }

    override fun configureWith(equalizerLayer: EqualizerLayer) {
        sEqualizerLayer = equalizerLayer
    }

    override fun configureWith(radioStationManagerLayer: RadioStationManagerLayer) {
        sRadioStationManagerLayer = radioStationManagerLayer
    }

    override fun configureWith(networkSettingsStorage: NetworkSettingsStorage) {
        sNetworkSettingsStorage = networkSettingsStorage
    }

    override fun configureWith(latestRadioStationStorage: LatestRadioStationStorage) {
        sLatestRadioStationStorage = latestRadioStationStorage
    }

    override fun configureWith(sleepTimerModel: SleepTimerModel) {
        sSleepTimerModel = sleepTimerModel
    }

    fun injectMainScreenModel(dependency: MainScreenModelDependency) {
        dependency.configureWith(sMainScreenModel)
    }

    fun injectBrowseSearch(dependency: BrowseSearchDependency) {
        dependency.configureWith(sMainScreenModel)
    }

    fun injectBrowseReload(dependency: BrowseReloadDependency) {
        dependency.configureWith(sMainScreenModel)
    }

    fun injectSettingsModels(dependency: SettingsModelsDependency) {
        dependency.configureWith(sSettingsModels)
    }

    fun injectScreenClose(dependency: ScreenCloseDependency) {
        dependency.configureWith(sScreenClose)
    }

    fun injectCountrySetting(dependency: CountrySettingDependency) {
        dependency.configureWith(sCountrySetting)
    }

    fun injectStorageManagerLayer(dependency: StorageManagerDependency) {
        dependency.configureWith(sStorageManagerLayer)
    }

    fun injectFileStoreManager(dependency: FileStoreManagerDependency) {
        dependency.configureWith(sFileStoraManager)
    }

    fun inject(dependency: EditStationDialog) {
        dependency.configureWith(sEditStationPresenter)
    }

    fun inject(dependency: RemoveStationDialog) {
        dependency.configureWith(sRemoveStationDialogPresenter)
    }

    fun inject(dependency: BaseAddEditStationDialog) {
        dependency.configureWith(sAddEditStationDialogPresenter)
    }

    fun injectServiceCommander(dependency: ServiceCommanderDependency) {
        dependency.configureWith(sMainScreenModel.serviceCommander)
    }
}
