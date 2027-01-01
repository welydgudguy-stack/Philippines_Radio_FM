package com.example.radio

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import java.io.File
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RadioViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = RadioRepository(application)
  private val clipRecorder = OfflineClipRecorder(application)

  private val _uiState = MutableStateFlow(
    RadioUiState(
      stations = repository.loadCachedStations(),
      favorites = repository.loadFavorites(),
      isDarkTheme = repository.isDarkTheme(),
      isOfflineModeEnabled = repository.isOfflineModeEnabled(),
      savedClips = repository.loadSavedClips(),
      isOnline = repository.isNetworkAvailable(),
    ),
  )
  val uiState: StateFlow<RadioUiState> = _uiState.asStateFlow()

  private var controllerFuture: ListenableFuture<MediaController>? = null
  private var mediaController: MediaController? = null
  private var currentCandidates: List<String> = emptyList()
  private var currentCandidateIndex: Int = 0
  private var pendingRecordingStation: RadioStation? = null
  private var pendingRecordingUrl: String? = null
  private var recordingJob: Job? = null
  private var resolveJob: Job? = null

  private val playerListener = object : Player.Listener {
    override fun onPlaybackStateChanged(playbackState: Int) {
      val playingOffline = _uiState.value.isPlayingOfflineClip
      when (playbackState) {
        Player.STATE_BUFFERING -> {
          if (!playingOffline) {
            _uiState.update {
              it.copy(
                playbackStatus = PlaybackStatus.Connecting,
                streamStatusMessage = "Connecting to live stream…",
              )
            }
          }
        }
        Player.STATE_READY -> {
          val isPlaying = mediaController?.isPlaying == true || mediaController?.playWhenReady == true
          if (isPlaying) {
            _uiState.update {
              it.copy(
                playbackStatus = if (playingOffline) PlaybackStatus.PlayingOffline else PlaybackStatus.PlayingLive,
                streamStatusMessage = if (playingOffline) {
                  "Playing saved offline recording (no internet required)."
                } else {
                  "Connected to live stream."
                },
              )
            }
            if (!playingOffline) {
              maybeStartOfflineCapture()
            }
          }
        }
        Player.STATE_ENDED -> {
          if (playingOffline) {
            _uiState.update {
              it.copy(
                playbackStatus = PlaybackStatus.Paused,
                streamStatusMessage = "Offline clip finished. Tap play to replay.",
              )
            }
          }
        }
        Player.STATE_IDLE -> Unit
      }
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
      val playingOffline = _uiState.value.isPlayingOfflineClip
      if (isPlaying) {
        _uiState.update {
          it.copy(
            playbackStatus = if (playingOffline) PlaybackStatus.PlayingOffline else PlaybackStatus.PlayingLive,
            streamStatusMessage = if (playingOffline) {
              "Playing saved offline recording."
            } else {
              "Connected to live stream."
            },
          )
        }
        if (!playingOffline) {
          maybeStartOfflineCapture()
        }
      } else if (_uiState.value.playbackStatus == PlaybackStatus.PlayingLive ||
        _uiState.value.playbackStatus == PlaybackStatus.PlayingOffline
      ) {
        stopOfflineCapture()
        _uiState.update { it.copy(playbackStatus = PlaybackStatus.Paused) }
      }
    }

    override fun onPlayerError(error: PlaybackException) {
      Log.w(TAG, "Playback error: ${error.errorCodeName} - ${error.message}")
      val state = _uiState.value
      if (state.isPlayingOfflineClip) {
        _uiState.update {
          it.copy(
            playbackStatus = PlaybackStatus.Error,
            streamStatusMessage = "This offline clip could not be played.",
            message = "Offline recording playback failed.",
          )
        }
        return
      }

      // Automatically try the next candidate stream URL before falling back
      if (currentCandidateIndex + 1 < currentCandidates.size) {
        currentCandidateIndex++
        val nextUrl = currentCandidates[currentCandidateIndex]
        val station = state.activeStation
        if (station != null) {
          _uiState.update {
            it.copy(
              playbackStatus = PlaybackStatus.Connecting,
              streamStatusMessage = "Trying alternate live stream…",
            )
          }
          startExoPlayback(station, nextUrl, isOffline = false)
          return
        }
      }

      // Smart fallback: if a saved offline clip exists for this station, play it seamlessly!
      val station = state.activeStation
      val fallbackClip = station?.let { st ->
        state.savedClips.firstOrNull { it.stationId == st.id }
      }
      if (fallbackClip != null) {
        playOfflineClip(fallbackClip, navigateToPlayer = false, isAutoFallback = true)
        return
      }

      stopOfflineCapture()
      _uiState.update {
        it.copy(
          playbackStatus = PlaybackStatus.Error,
          streamStatusMessage = "Stream unavailable right now. Try another station or play a saved offline clip.",
          message = "Stream unavailable. Try another station.",
        )
      }
    }
  }

  init {
    connectMediaController()
    refreshCatalog()
  }

  private fun connectMediaController() {
    val context = getApplication<Application>()
    val token = SessionToken(context, ComponentName(context, RadioPlaybackService::class.java))
    controllerFuture = MediaController.Builder(context, token).buildAsync()
    controllerFuture?.addListener(
      {
        runCatching {
          val controller = controllerFuture?.get()
          mediaController = controller
          controller?.volume = _uiState.value.volume
          controller?.addListener(playerListener)
        }.onFailure { err ->
          Log.w(TAG, "Failed to bind MediaController: ${err.message}")
        }
      },
      ContextCompat.getMainExecutor(context),
    )
  }

  fun refreshCatalog() {
    viewModelScope.launch {
      val online = repository.isNetworkAvailable()
      _uiState.update { it.copy(isOnline = online, isLoadingCatalog = online) }
      if (!online) return@launch

      val updated = repository.fetchPhilippinesCatalog(_uiState.value.stations)
      _uiState.update {
        it.copy(
          stations = updated,
          isLoadingCatalog = false,
          isOnline = repository.isNetworkAvailable(),
        )
      }
    }
  }

  fun navigateTo(screen: RadioScreen) {
    _uiState.update { state ->
      val newStack = if (state.screenStack.lastOrNull() == screen) {
        state.screenStack
      } else {
        state.screenStack + screen
      }
      state.copy(currentScreen = screen, screenStack = newStack)
    }
  }

  fun navigateBack() {
    _uiState.update { state ->
      if (state.screenStack.size > 1) {
        val popped = state.screenStack.dropLast(1)
        state.copy(currentScreen = popped.last(), screenStack = popped)
      } else {
        state.copy(currentScreen = RadioScreen.Home, screenStack = listOf(RadioScreen.Home))
      }
    }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun toggleTheme() {
    val next = !_uiState.value.isDarkTheme
    repository.setDarkTheme(next)
    _uiState.update { it.copy(isDarkTheme = next) }
  }

  fun toggleFavorite(stationId: String) {
    val current = _uiState.value.favorites.toMutableSet()
    val added = if (current.contains(stationId)) {
      current.remove(stationId)
      false
    } else {
      current.add(stationId)
      true
    }
    repository.saveFavorites(current)
    _uiState.update {
      it.copy(
        favorites = current,
        message = if (added) "Added to favorites" else "Removed from favorites",
      )
    }
  }

  fun toggleOfflineMode() {
    val next = !_uiState.value.isOfflineModeEnabled
    repository.setOfflineModeEnabled(next)
    _uiState.update {
      it.copy(
        isOfflineModeEnabled = next,
        message = if (next) {
          "Offline mode ON — played stations save automatically for offline replay."
        } else {
          "Offline mode OFF"
        },
      )
    }
    if (next && _uiState.value.playbackStatus == PlaybackStatus.PlayingLive) {
      maybeStartOfflineCapture()
    } else if (!next) {
      stopOfflineCapture()
    }
  }

  fun playStation(station: RadioStation, preferOfflineIfAvailable: Boolean = false) {
    resolveJob?.cancel()
    stopOfflineCapture()

    val savedClip = _uiState.value.savedClips.firstOrNull { it.stationId == station.id }
    val online = repository.isNetworkAvailable()
    _uiState.update { it.copy(isOnline = online) }

    // Play saved offline clip immediately when offline OR when launched from Offline tab
    if (savedClip != null && (!online || preferOfflineIfAvailable)) {
      playOfflineClip(savedClip, navigateToPlayer = true, isAutoFallback = !online)
      return
    }

    if (!online) {
      _uiState.update {
        it.copy(
          activeStation = station,
          activeClip = null,
          isPlayingOfflineClip = false,
          playbackStatus = PlaybackStatus.Error,
          streamStatusMessage = "No internet connection. Play this station online once to save it for offline playback.",
          message = "No saved clip yet for ${station.name}.",
        )
      }
      navigateTo(RadioScreen.Player)
      return
    }

    _uiState.update {
      it.copy(
        activeStation = station,
        activeClip = null,
        isPlayingOfflineClip = false,
        playbackStatus = PlaybackStatus.Connecting,
        streamStatusMessage = "Looking up live stream…",
      )
    }
    navigateTo(RadioScreen.Player)

    resolveJob = viewModelScope.launch {
      val candidates = repository.resolveStreamCandidates(station)
      if (candidates.isEmpty()) {
        val fallbackClip = _uiState.value.savedClips.firstOrNull { it.stationId == station.id }
        if (fallbackClip != null) {
          playOfflineClip(fallbackClip, navigateToPlayer = false, isAutoFallback = true)
        } else {
          _uiState.update {
            it.copy(
              playbackStatus = PlaybackStatus.Error,
              streamStatusMessage = "No verified stream URL found for this station yet.",
              message = "No stream found. Try another station.",
            )
          }
        }
        return@launch
      }

      // Persist resolved URL back into station catalog
      val updatedStation = station.copy(
        url = candidates.first(),
        fallbackUrls = candidates.drop(1),
        resolved = true,
      )
      _uiState.update { state ->
        val updatedList = state.stations.map { if (it.id == station.id) updatedStation else it }
        repository.saveCachedStations(updatedList)
        state.copy(stations = updatedList, activeStation = updatedStation)
      }

      currentCandidates = candidates
      currentCandidateIndex = 0
      startExoPlayback(updatedStation, candidates.first(), isOffline = false)
    }
  }

  fun playOfflineClip(
    clip: OfflineClip,
    navigateToPlayer: Boolean = true,
    isAutoFallback: Boolean = false,
  ) {
    resolveJob?.cancel()
    stopOfflineCapture()

    val file = File(clip.filePath)
    if (!file.exists() || file.length() == 0L) {
      deleteOfflineClip(clip)
      _uiState.update { it.copy(message = "Saved clip file is missing.") }
      return
    }

    val matchingStation = _uiState.value.stations.firstOrNull { it.id == clip.stationId }
      ?: RadioStation(
        id = clip.stationId,
        name = clip.stationName,
        frequency = clip.frequency,
        city = clip.city,
        tag = "OFFLINE",
        searchQuery = clip.stationName,
        isCurated = false,
        resolved = true,
      )

    _uiState.update {
      it.copy(
        activeStation = matchingStation,
        activeClip = clip,
        isPlayingOfflineClip = true,
        playbackStatus = PlaybackStatus.PlayingOffline,
        streamStatusMessage = if (isAutoFallback) {
          "Playing saved offline clip automatically (no live connection)."
        } else {
          "Playing saved recording · No internet required."
        },
        message = if (isAutoFallback) "Switched to saved offline clip for ${clip.stationName}" else null,
      )
    }
    if (navigateToPlayer) navigateTo(RadioScreen.Player)

    startExoPlayback(matchingStation, Uri.fromFile(file).toString(), isOffline = true)
  }

  private fun startExoPlayback(station: RadioStation, uriString: String, isOffline: Boolean) {
    val controller = mediaController
    if (controller == null) {
      _uiState.update {
        it.copy(
          playbackStatus = PlaybackStatus.Error,
          streamStatusMessage = "Audio player is starting up. Please tap play again.",
        )
      }
      connectMediaController()
      return
    }

    pendingRecordingStation = if (isOffline) null else station
    pendingRecordingUrl = if (isOffline) null else uriString

    val metadata = MediaMetadata.Builder()
      .setTitle(if (isOffline) "${station.name} · Offline" else station.name)
      .setArtist("${station.city} · ${station.frequency}")
      .setAlbumTitle("Philippines Radio FM")
      .build()

    val mediaItem = MediaItem.Builder()
      .setUri(Uri.parse(uriString))
      .setMediaId(station.id)
      .setMediaMetadata(metadata)
      .build()

    controller.stop()
    controller.setMediaItem(mediaItem)
    controller.volume = _uiState.value.volume
    controller.prepare()
    controller.play()
  }

  fun togglePlayPause() {
    val controller = mediaController
    val state = _uiState.value
    if (state.activeStation == null && state.activeClip == null) {
      val first = state.stations.firstOrNull()
      if (first != null) {
        playStation(first)
      } else {
        _uiState.update { it.copy(message = "Choose a station first") }
      }
      return
    }

    if (controller == null) {
      connectMediaController()
      return
    }

    if (controller.isPlaying || state.playbackStatus == PlaybackStatus.Connecting) {
      controller.pause()
      stopOfflineCapture()
      _uiState.update { it.copy(playbackStatus = PlaybackStatus.Paused) }
    } else if (state.playbackStatus == PlaybackStatus.Error) {
      val clip = state.activeClip
      val station = state.activeStation
      if (clip != null) {
        playOfflineClip(clip, navigateToPlayer = false)
      } else if (station != null) {
        playStation(station)
      }
    } else {
      controller.play()
    }
  }

  fun playNextStation() {
    val list = _uiState.value.stations
    if (list.isEmpty()) return
    val currentId = _uiState.value.activeStation?.id
    val index = list.indexOfFirst { it.id == currentId }
    val next = list[(index + 1) % list.size]
    playStation(next, preferOfflineIfAvailable = _uiState.value.isPlayingOfflineClip && !_uiState.value.isOnline)
  }

  fun playPreviousStation() {
    val list = _uiState.value.stations
    if (list.isEmpty()) return
    val currentId = _uiState.value.activeStation?.id
    val index = list.indexOfFirst { it.id == currentId }
    val prevIndex = if (index <= 0) list.lastIndex else index - 1
    playStation(list[prevIndex], preferOfflineIfAvailable = _uiState.value.isPlayingOfflineClip && !_uiState.value.isOnline)
  }

  fun setVolume(volume: Float) {
    val clamped = volume.coerceIn(0f, 1f)
    mediaController?.volume = clamped
    _uiState.update { it.copy(volume = clamped) }
  }

  private fun maybeStartOfflineCapture() {
    val state = _uiState.value
    if (!state.isOfflineModeEnabled || state.isPlayingOfflineClip) return
    val station = pendingRecordingStation ?: return
    val streamUrl = pendingRecordingUrl ?: return
    if (recordingJob?.isActive == true && state.recordingStationId == station.id) return

    recordingJob?.cancel()
    recordingJob = viewModelScope.launch {
      _uiState.update { it.copy(isRecordingClip = true, recordingStationId = station.id) }
      val existing = _uiState.value.savedClips.firstOrNull { it.stationId == station.id }
      val savedClip = clipRecorder.recordClip(station, streamUrl, existing)
      if (savedClip != null) {
        val updated = (_uiState.value.savedClips.filterNot { it.stationId == station.id } + savedClip)
          .sortedByDescending { it.savedAtMillis }
        repository.saveClips(updated)
        _uiState.update {
          it.copy(
            savedClips = updated,
            isRecordingClip = false,
            recordingStationId = null,
            message = "Saved ${station.name} for offline playback",
          )
        }
      } else {
        _uiState.update { it.copy(isRecordingClip = false, recordingStationId = null) }
      }
    }
  }

  private fun stopOfflineCapture() {
    recordingJob?.cancel()
    recordingJob = null
    _uiState.update { it.copy(isRecordingClip = false, recordingStationId = null) }
  }

  fun deleteOfflineClip(clip: OfflineClip) {
    clipRecorder.deleteClipFile(clip)
    val updated = _uiState.value.savedClips.filterNot { it.id == clip.id }
    repository.saveClips(updated)
    _uiState.update {
      it.copy(
        savedClips = updated,
        message = "Offline clip deleted",
      )
    }
  }

  fun showToast(text: String) {
    _uiState.update { it.copy(message = text) }
  }

  fun clearMessage() {
    _uiState.update { it.copy(message = null) }
  }

  override fun onCleared() {
    resolveJob?.cancel()
    stopOfflineCapture()
    mediaController?.removeListener(playerListener)
    controllerFuture?.let { MediaController.releaseFuture(it) }
    super.onCleared()
  }

  companion object {
    private const val TAG = "RadioViewModel"
  }
}
