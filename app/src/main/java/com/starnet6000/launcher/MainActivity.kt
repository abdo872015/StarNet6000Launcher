package com.starnet6000.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.starnet6000.launcher.model.AppItem
import com.starnet6000.launcher.model.AppLanguage
import com.starnet6000.launcher.model.LauncherThemeStyle
import com.starnet6000.launcher.ui.RemoteShortcutAction
import com.starnet6000.launcher.ui.StbLauncherScreen
import com.starnet6000.launcher.ui.StbViewModel
import com.starnet6000.launcher.ui.i18n.LocalStbStrings
import com.starnet6000.launcher.ui.i18n.stbStringsFor
import com.starnet6000.launcher.ui.theme.StarNet6000Theme

class MainActivity : ComponentActivity() {

    companion object {
        const val EXTRA_FROM_BOOT = "extra_from_boot"
    }

    private val viewModel: StbViewModel by viewModels()
    private val remoteShortcutState = mutableStateOf(0 to RemoteShortcutAction.NONE)
    private var shortcutCounter = 0

    private val voiceSearchLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.updateSearchQuery(spoken)
            }
        }
    }

    private val packageWatcher = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshApps()
        }
    }

    private val usbStorageWatcher = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshHardware()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        registerWatchers()
        val fromBoot = intent?.getBooleanExtra(EXTRA_FROM_BOOT, false) ?: false

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val strings = stbStringsFor(uiState.settings.language)
            val layoutDir = if (uiState.settings.language == AppLanguage.ARABIC) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            CompositionLocalProvider(
                LocalStbStrings provides strings,
                LocalLayoutDirection provides layoutDir
            ) {
                StarNet6000Theme {
                    StbLauncherScreen(
                        uiState = uiState,
                        startedFromBoot = fromBoot,
                        remoteShortcutEvent = remoteShortcutState.value,
                        onSetUserName = viewModel::setUserName,
                        onSelectPrayerCity = viewModel::setPrayerCity,
                        onSelectTheme = viewModel::setThemeStyle,
                        onToggleReduceMotion = viewModel::toggleReduceMotion,
                        onSelectGuideStyle = viewModel::setGuideStyle,
                        onSelectColorPreset = viewModel::setColorPreset,
                        onSelectFontChoice = viewModel::setFontChoice,
                        onToggleSatellite = viewModel::toggleSatellite,
                        onSelectEpgFilter = viewModel::setEpgMediaFilter,
                        onCustomEpgUrlChange = viewModel::setCustomEpgUrl,
                        onTmdbKeyChange = viewModel::setTmdbApiKey,
                        onSyncEpgNow = viewModel::syncEpgNow,
                        onToggleLeague = viewModel::toggleLeague,
                        onToggleFavoriteClub = viewModel::toggleFavoriteClub,
                        onSyncMatchesNow = viewModel::syncMatchesNow,
                        onUpdateVisibleElements = viewModel::updateVisibleElements,
                        onSelectMovie = viewModel::selectMovie,
                        onSelectMatch = viewModel::selectMatch,
                        onPlayRadio = viewModel::playRadioStation,
                        onStopRadio = viewModel::stopRadio,
                        onSelectDrawerCategory = viewModel::selectDrawerCategory,
                        onQueryChange = viewModel::updateSearchQuery,
                        onLaunchApp = ::launchApp,
                        onAppNotBound = {
                            Toast.makeText(this, strings.notBoundToast, Toast.LENGTH_LONG).show()
                        },
                        onBindRole = { role, pkg ->
                            viewModel.bindHubApp(role, pkg)
                            Toast.makeText(this, "${strings.roleLabel(role)} ✓", Toast.LENGTH_SHORT).show()
                        },
                        onToggleAutoBootDvb = viewModel::toggleAutoBootToDvb,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onMoveFavorite = viewModel::moveFavorite,
                        onHideApp = viewModel::hideApp,
                        onOpenAppInfo = ::openAppInfo,
                        onUninstallApp = ::uninstallApp,
                        onBoostRam = {
                            viewModel.boostMemory { freedMb ->
                                Toast.makeText(this, strings.boostRamResult(freedMb), Toast.LENGTH_SHORT).show()
                            }
                        },
                        onVoiceSearch = { launchVoiceSearch(strings.voiceNotAvailable) },
                        onSelectLanguage = viewModel::setLanguage,
                        onOpenAndroidSettings = ::openAndroidSettings
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(packageWatcher) }
        runCatching { unregisterReceiver(usbStorageWatcher) }
        super.onDestroy()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val numberTheme = when (keyCode) {
            KeyEvent.KEYCODE_1 -> LauncherThemeStyle.TICKET
            KeyEvent.KEYCODE_2 -> LauncherThemeStyle.THEATER
            KeyEvent.KEYCODE_3 -> LauncherThemeStyle.PAPER_CUT
            KeyEvent.KEYCODE_4 -> LauncherThemeStyle.STADIUM
            KeyEvent.KEYCODE_5 -> LauncherThemeStyle.KIOSK
            KeyEvent.KEYCODE_6 -> LauncherThemeStyle.STREET_SIGNS
            KeyEvent.KEYCODE_7 -> LauncherThemeStyle.CINEMA_REEL
            KeyEvent.KEYCODE_8 -> LauncherThemeStyle.RAMADAN
            KeyEvent.KEYCODE_9 -> LauncherThemeStyle.ARCH
            KeyEvent.KEYCODE_0 -> LauncherThemeStyle.SIMPLE
            else -> null
        }
        if (numberTheme != null) {
            viewModel.setThemeStyle(numberTheme)
            return true
        }

        val action = when (keyCode) {
            KeyEvent.KEYCODE_GUIDE -> RemoteShortcutAction.GUIDE_OPEN
            KeyEvent.KEYCODE_TV,
            KeyEvent.KEYCODE_PROG_RED -> RemoteShortcutAction.RED_DVB
            KeyEvent.KEYCODE_PROG_GREEN -> RemoteShortcutAction.GREEN_IPTV
            KeyEvent.KEYCODE_PROG_YELLOW,
            KeyEvent.KEYCODE_SEARCH -> RemoteShortcutAction.YELLOW_APPS
            KeyEvent.KEYCODE_PROG_BLUE -> RemoteShortcutAction.BLUE_SETTINGS
            KeyEvent.KEYCODE_INFO -> RemoteShortcutAction.INFO_HW
            KeyEvent.KEYCODE_MEDIA_AUDIO_TRACK -> RemoteShortcutAction.RADIO_OPEN
            else -> null
        }
        if (action != null) {
            shortcutCounter += 1
            remoteShortcutState.value = shortcutCounter to action
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun registerWatchers() {
        val pkgFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(this, packageWatcher, pkgFilter, ContextCompat.RECEIVER_NOT_EXPORTED)

        val usbFilter = IntentFilter().apply {
            addAction(Intent.ACTION_MEDIA_MOUNTED)
            addAction(Intent.ACTION_MEDIA_UNMOUNTED)
            addAction(Intent.ACTION_MEDIA_EJECT)
            addAction(Intent.ACTION_MEDIA_REMOVED)
            addDataScheme("file")
        }
        ContextCompat.registerReceiver(this, usbStorageWatcher, usbFilter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    private fun launchApp(app: AppItem) {
        runCatching { startActivity(app.launchIntent) }
            .onFailure { Toast.makeText(this, app.label, Toast.LENGTH_SHORT).show() }
    }

    private fun openAppInfo(packageName: String) {
        runCatching {
            startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }

    private fun uninstallApp(packageName: String) {
        runCatching {
            startActivity(
                Intent(Intent.ACTION_DELETE).apply {
                    data = Uri.parse("package:$packageName")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }

    private fun openAndroidSettings() {
        runCatching { startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    private fun launchVoiceSearch(errMsg: String) {
        runCatching {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            }
            voiceSearchLauncher.launch(intent)
        }.onFailure {
            Toast.makeText(this, errMsg, Toast.LENGTH_SHORT).show()
        }
    }
}
