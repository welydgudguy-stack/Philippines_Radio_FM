package com.example

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.radio.RadioScreen
import com.example.radio.RadioViewModel
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.RadioBottomBar
import com.example.ui.components.RadioTopBar
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CountriesScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OfflineScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

  private val viewModel: RadioViewModel by viewModels()

  private lateinit var appUpdateManager: AppUpdateManager
  private val updateDownloadedState = MutableStateFlow(false)

  private val flexibleUpdateLauncher = registerForActivityResult(
    ActivityResultContracts.StartIntentSenderForResult(),
  ) { result ->
    if (result.resultCode != RESULT_OK) {
      Log.d(TAG, "Flexible in-app update flow cancelled or failed (code=${result.resultCode})")
    }
  }

  private val installStateUpdatedListener = InstallStateUpdatedListener { state ->
    when (state.installStatus()) {
      InstallStatus.DOWNLOADED -> {
        Log.i(TAG, "Flexible update downloaded and ready to install.")
        updateDownloadedState.value = true
      }
      InstallStatus.INSTALLED -> {
        updateDownloadedState.value = false
      }
      else -> Unit
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    initPlayInAppUpdates()

    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val isUpdateDownloaded by updateDownloadedState.collectAsStateWithLifecycle()
      val snackbarHostState = remember { SnackbarHostState() }

      LaunchedEffect(uiState.message) {
        val msg = uiState.message
        if (!msg.isNullOrBlank()) {
          snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
          viewModel.clearMessage()
        }
      }

      LaunchedEffect(isUpdateDownloaded) {
        if (isUpdateDownloaded) {
          val result = snackbarHostState.showSnackbar(
            message = getString(R.string.update_downloaded),
            actionLabel = getString(R.string.update_restart),
            duration = SnackbarDuration.Indefinite,
          )
          if (result == SnackbarResult.ActionPerformed) {
            appUpdateManager.completeUpdate()
          }
        }
      }

      MyApplicationTheme(darkTheme = uiState.isDarkTheme) {
        PhilippinesRadioApp(
          uiState = uiState,
          snackbarHostState = snackbarHostState,
          onToggleTheme = viewModel::toggleTheme,
          onNavigate = viewModel::navigateTo,
          onBack = viewModel::navigateBack,
          onSearchChange = viewModel::updateSearchQuery,
          onRefreshCatalog = viewModel::refreshCatalog,
          onPlayStation = { station, preferOffline ->
            viewModel.playStation(station, preferOfflineIfAvailable = preferOffline)
          },
          onToggleFavorite = viewModel::toggleFavorite,
          onTogglePlayPause = viewModel::togglePlayPause,
          onPrevious = viewModel::playPreviousStation,
          onNext = viewModel::playNextStation,
          onVolumeChange = viewModel::setVolume,
          onToggleOfflineMode = viewModel::toggleOfflineMode,
          onPlayOfflineClip = { clip -> viewModel.playOfflineClip(clip) },
          onDeleteOfflineClip = viewModel::deleteOfflineClip,
          onCheckForUpdate = { checkForAppUpdate(userInitiated = true) },
          onRateApp = ::openPlayStoreForRating,
          onShareApp = ::shareApp,
        )
      }
    }
  }

  override fun onResume() {
    super.onResume()
    if (!::appUpdateManager.isInitialized) return
    appUpdateManager.appUpdateInfo
      .addOnSuccessListener { info ->
        if (info.installStatus() == InstallStatus.DOWNLOADED) {
          updateDownloadedState.value = true
        }
      }
      .addOnFailureListener { error ->
        Log.d(TAG, "In-app update resume check skipped: ${error.message}")
      }
  }

  override fun onDestroy() {
    if (::appUpdateManager.isInitialized) {
      appUpdateManager.unregisterListener(installStateUpdatedListener)
    }
    super.onDestroy()
  }

  private fun initPlayInAppUpdates() {
    appUpdateManager = AppUpdateManagerFactory.create(this)
    appUpdateManager.registerListener(installStateUpdatedListener)
    checkForAppUpdate(userInitiated = false)
  }

  private fun checkForAppUpdate(userInitiated: Boolean) {
    if (userInitiated) {
      viewModel.showToast(getString(R.string.update_checking))
    }
    val appUpdateInfoTask = appUpdateManager.appUpdateInfo
    appUpdateInfoTask
      .addOnSuccessListener { appUpdateInfo ->
        if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
          updateDownloadedState.value = true
          return@addOnSuccessListener
        }

        val isUpdateAvailable = appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
        val isFlexibleAllowed = appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)

        if (isUpdateAvailable && isFlexibleAllowed) {
          try {
            val options = AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
            appUpdateManager.startUpdateFlowForResult(
              appUpdateInfo,
              flexibleUpdateLauncher,
              options,
            )
          } catch (e: Exception) {
            Log.w(TAG, "Unable to launch flexible update flow: ${e.message}")
          }
        } else if (userInitiated) {
          viewModel.showToast(getString(R.string.update_up_to_date))
        }
      }
      .addOnFailureListener { error ->
        Log.d(TAG, "Play Store update check unavailable: ${error.message}")
        if (userInitiated) {
          viewModel.showToast(getString(R.string.update_up_to_date))
        }
      }
  }

  private fun shareApp() {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
      putExtra(
        Intent.EXTRA_TEXT,
        "Listen to live and offline Philippine radio stations with ${getString(R.string.app_name)}: https://play.google.com/store/apps/details?id=$packageName",
      )
    }
    runCatching {
      startActivity(Intent.createChooser(shareIntent, "Share ${getString(R.string.app_name)}"))
    }
  }

  private fun openPlayStoreForRating() {
    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
    val webIntent = Intent(
      Intent.ACTION_VIEW,
      Uri.parse("https://play.google.com/store/apps/details?id=$packageName"),
    )
    try {
      startActivity(marketIntent)
    } catch (_: ActivityNotFoundException) {
      runCatching { startActivity(webIntent) }
    }
  }

  companion object {
    private const val TAG = "MainActivity"
  }
}

@Composable
private fun PhilippinesRadioApp(
  uiState: com.example.radio.RadioUiState,
  snackbarHostState: SnackbarHostState,
  onToggleTheme: () -> Unit,
  onNavigate: (RadioScreen) -> Unit,
  onBack: () -> Unit,
  onSearchChange: (String) -> Unit,
  onRefreshCatalog: () -> Unit,
  onPlayStation: (com.example.radio.RadioStation, Boolean) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onTogglePlayPause: () -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onVolumeChange: (Float) -> Unit,
  onToggleOfflineMode: () -> Unit,
  onPlayOfflineClip: (com.example.radio.OfflineClip) -> Unit,
  onDeleteOfflineClip: (com.example.radio.OfflineClip) -> Unit,
  onCheckForUpdate: () -> Unit,
  onRateApp: () -> Unit,
  onShareApp: () -> Unit,
) {
  BackHandler(enabled = uiState.currentScreen != RadioScreen.Home) {
    onBack()
  }

  val showTopHeader = uiState.currentScreen != RadioScreen.Player && uiState.currentScreen != RadioScreen.About
  val showMiniPlayer = uiState.activeStation != null && uiState.currentScreen != RadioScreen.Player

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    Scaffold(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        AnimatedVisibility(visible = showTopHeader) {
          RadioTopBar(
            isDarkTheme = uiState.isDarkTheme,
            onToggleTheme = onToggleTheme,
          )
        }
      },
      bottomBar = {
        Column(modifier = Modifier.fillMaxWidth()) {
          AnimatedVisibility(visible = showMiniPlayer) {
            uiState.activeStation?.let { active ->
              MiniPlayerBar(
                station = active,
                status = uiState.playbackStatus,
                isOfflineClip = uiState.isPlayingOfflineClip,
                onOpenPlayer = { onNavigate(RadioScreen.Player) },
                onTogglePlayPause = onTogglePlayPause,
              )
            }
          }
          RadioBottomBar(
            currentScreen = uiState.currentScreen,
            onNavigate = onNavigate,
          )
        }
      },
    ) { innerPadding ->
      Crossfade(
        targetState = uiState.currentScreen,
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        label = "screen_crossfade",
      ) { screen ->
        when (screen) {
          RadioScreen.Home -> HomeScreen(
            state = uiState,
            onSearchChange = onSearchChange,
            onPlayStation = { onPlayStation(it, false) },
            onToggleFavorite = onToggleFavorite,
            onRefresh = onRefreshCatalog,
          )
          RadioScreen.Player -> PlayerScreen(
            state = uiState,
            onBack = onBack,
            onToggleFavorite = onToggleFavorite,
            onTogglePlayPause = onTogglePlayPause,
            onPrevious = onPrevious,
            onNext = onNext,
            onVolumeChange = onVolumeChange,
          )
          RadioScreen.Offline -> OfflineScreen(
            state = uiState,
            onBack = onBack,
            onToggleOfflineMode = onToggleOfflineMode,
            onPlayClip = onPlayOfflineClip,
            onDeleteClip = onDeleteOfflineClip,
            onPlayStation = { onPlayStation(it, true) },
            onToggleFavorite = onToggleFavorite,
          )
          RadioScreen.Favorites -> FavoritesScreen(
            state = uiState,
            onPlayStation = { onPlayStation(it, false) },
            onToggleFavorite = onToggleFavorite,
          )
          RadioScreen.Countries -> CountriesScreen(
            state = uiState,
            onBack = onBack,
            onPlayStation = { onPlayStation(it, false) },
            onToggleFavorite = onToggleFavorite,
          )
          RadioScreen.Settings -> SettingsScreen(
            isDarkTheme = uiState.isDarkTheme,
            onToggleTheme = onToggleTheme,
            onNavigate = onNavigate,
            onCheckForUpdate = onCheckForUpdate,
            onRateApp = onRateApp,
            onShareApp = onShareApp,
          )
          RadioScreen.About -> AboutScreen(onBack = onBack)
        }
      }
    }
  }
}
