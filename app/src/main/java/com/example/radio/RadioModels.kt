package com.example.radio

import com.squareup.moshi.JsonClass

enum class RadioScreen {
  Home,
  Player,
  Offline,
  Favorites,
  Countries,
  Settings,
  About,
}

@JsonClass(generateAdapter = true)
data class RadioStation(
  val id: String,
  val name: String,
  val frequency: String,
  val city: String,
  val tag: String,
  val searchQuery: String,
  val url: String = "",
  val fallbackUrls: List<String> = emptyList(),
  val favicon: String = "",
  val isCurated: Boolean = false,
  val resolved: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class OfflineClip(
  val id: String,
  val stationId: String,
  val stationName: String,
  val frequency: String,
  val city: String,
  val filePath: String,
  val sizeBytes: Long,
  val durationSeconds: Int,
  val savedAtMillis: Long,
)

enum class PlaybackStatus {
  Idle,
  Connecting,
  PlayingLive,
  PlayingOffline,
  Paused,
  Error,
}

data class RadioUiState(
  val currentScreen: RadioScreen = RadioScreen.Home,
  val screenStack: List<RadioScreen> = listOf(RadioScreen.Home),
  val stations: List<RadioStation> = emptyList(),
  val searchQuery: String = "",
  val favorites: Set<String> = emptySet(),
  val isDarkTheme: Boolean = false,
  val isOfflineModeEnabled: Boolean = true,
  val savedClips: List<OfflineClip> = emptyList(),
  val isRecordingClip: Boolean = false,
  val recordingStationId: String? = null,
  val activeStation: RadioStation? = null,
  val activeClip: OfflineClip? = null,
  val isPlayingOfflineClip: Boolean = false,
  val playbackStatus: PlaybackStatus = PlaybackStatus.Idle,
  val streamStatusMessage: String = "Choose a station to start listening.",
  val volume: Float = 0.8f,
  val isLoadingCatalog: Boolean = false,
  val isOnline: Boolean = true,
  val selectedCountry: String = "Philippines",
  val message: String? = null,
)
