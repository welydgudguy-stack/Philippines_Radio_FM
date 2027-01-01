package com.example.radio

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

@JsonClass(generateAdapter = true)
data class RadioBrowserStationDto(
  val name: String? = null,
  val url_resolved: String? = null,
  val url: String? = null,
  val tags: String? = null,
  val state: String? = null,
  val language: String? = null,
  val favicon: String? = null,
  val bitrate: Int? = null,
  val votes: Int? = null,
)

class RadioRepository(
  private val context: Context,
) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

  private val stationListType = Types.newParameterizedType(List::class.java, RadioStation::class.java)
  private val stationListAdapter = moshi.adapter<List<RadioStation>>(stationListType)

  private val clipListType = Types.newParameterizedType(List::class.java, OfflineClip::class.java)
  private val clipListAdapter = moshi.adapter<List<OfflineClip>>(clipListType)

  private val dtoListType = Types.newParameterizedType(List::class.java, RadioBrowserStationDto::class.java)
  private val dtoListAdapter = moshi.adapter<List<RadioBrowserStationDto>>(dtoListType)

  private val client = OkHttpClient.Builder()
    .connectTimeout(10, TimeUnit.SECONDS)
    .readTimeout(12, TimeUnit.SECONDS)
    .followRedirects(true)
    .followSslRedirects(true)
    .build()

  private val mirrors = listOf(
    "https://de1.api.radio-browser.info",
    "https://at1.api.radio-browser.info",
    "https://nl1.api.radio-browser.info",
  )

  fun getCuratedStations(): List<RadioStation> = listOf(
    RadioStation(
      id = "ph0",
      name = "DZMM Radyo Patrol 630",
      frequency = "630 AM",
      city = "Manila",
      tag = "DZMM 630",
      searchQuery = "DZMM Radyo Patrol 630",
      isCurated = true,
    ),
    RadioStation(
      id = "ph1",
      name = "ABS-CBN Radio",
      frequency = "Online",
      city = "Philippines",
      tag = "ABS-CBN",
      searchQuery = "MOR Philippines",
      isCurated = true,
    ),
    RadioStation(
      id = "ph2",
      name = "Love Radio 90.7",
      frequency = "90.7 FM",
      city = "Manila",
      tag = "LOVE 90.7",
      searchQuery = "90.7 Love Radio Manila",
      url = "https://azura.loveradio.com.ph/listen/love_radio_manila/radio.mp3",
      fallbackUrls = listOf("https://22283.live.streamtheworld.com/LOVERADIO_MNL_SC"),
      isCurated = true,
      resolved = true,
    ),
    RadioStation(
      id = "ph3",
      name = "Easy Rock 96.3",
      frequency = "96.3 FM",
      city = "Manila",
      tag = "EASY ROCK",
      searchQuery = "96.3 Easy Rock Manila",
      url = "https://azura.easyrock.com.ph/listen/easy_rock_manila/radio.mp3",
      fallbackUrls = listOf("https://22243.live.streamtheworld.com/EASYROCK_MNL_SC"),
      isCurated = true,
      resolved = true,
    ),
    RadioStation(
      id = "ph4",
      name = "RX 93.1",
      frequency = "93.1 FM",
      city = "Metro Manila",
      tag = "RX 93.1",
      searchQuery = "Monster RX 93.1 Manila",
      isCurated = true,
    ),
    RadioStation(
      id = "ph5",
      name = "DZRH",
      frequency = "News & Talk",
      city = "Manila",
      tag = "DZRH",
      searchQuery = "DZRH Manila",
      url = "https://azura.dzrh.com.ph/listen/dzrh_manila/radio.mp3",
      isCurated = true,
      resolved = true,
    ),
    RadioStation(
      id = "ph6",
      name = "Magic 89.9",
      frequency = "89.9 FM",
      city = "Manila",
      tag = "MAGIC 89.9",
      searchQuery = "Magic 89.9 Manila",
      isCurated = true,
    ),
    RadioStation(
      id = "ph7",
      name = "Barangay LS 97.1",
      frequency = "97.1 FM",
      city = "Manila",
      tag = "BARANGAY",
      searchQuery = "Barangay LS 97.1 Manila",
      isCurated = true,
    ),
    RadioStation(
      id = "ph8",
      name = "Mellow 94.7",
      frequency = "94.7 FM",
      city = "Manila",
      tag = "MELLOW",
      searchQuery = "Mellow 94.7 Manila",
      isCurated = true,
    ),
  )

  fun loadCachedStations(): List<RadioStation> {
    val raw = prefs.getString(KEY_STATIONS_CACHE, null)
    if (!raw.isNullOrBlank()) {
      runCatching {
        val cached = stationListAdapter.fromJson(raw)
        if (!cached.isNullOrEmpty()) return cached
      }
    }
    return getCuratedStations()
  }

  fun saveCachedStations(stations: List<RadioStation>) {
    runCatching {
      prefs.edit().putString(KEY_STATIONS_CACHE, stationListAdapter.toJson(stations)).apply()
    }
  }

  fun loadFavorites(): Set<String> = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()

  fun saveFavorites(favorites: Set<String>) {
    prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply()
  }

  fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK_THEME, false)

  fun setDarkTheme(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
  }

  fun isOfflineModeEnabled(): Boolean = prefs.getBoolean(KEY_OFFLINE_MODE, true)

  fun setOfflineModeEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_OFFLINE_MODE, enabled).apply()
  }

  fun loadSavedClips(): List<OfflineClip> {
    val raw = prefs.getString(KEY_OFFLINE_CLIPS, null) ?: return emptyList()
    return runCatching {
      val parsed = clipListAdapter.fromJson(raw).orEmpty()
      parsed.filter { File(it.filePath).let { f -> f.exists() && f.length() > 0L } }
        .sortedByDescending { it.savedAtMillis }
    }.getOrDefault(emptyList())
  }

  fun saveClips(clips: List<OfflineClip>) {
    runCatching {
      prefs.edit().putString(KEY_OFFLINE_CLIPS, clipListAdapter.toJson(clips)).apply()
    }
  }

  fun isNetworkAvailable(): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }

  suspend fun fetchPhilippinesCatalog(existingStations: List<RadioStation>): List<RadioStation> =
    withContext(Dispatchers.IO) {
      val apiStations = queryDirectoryByCountry("Philippines")
      if (apiStations.isEmpty()) {
        return@withContext existingStations.ifEmpty { getCuratedStations() }
      }

      val curatedBase = existingStations.filter { it.isCurated }.ifEmpty { getCuratedStations() }
      val usedNames = curatedBase.map { it.name.lowercase() }.toMutableSet()

      // Enrich curated stations with matching live API stream URLs & fallbacks
      val enrichedCurated = curatedBase.map { curated ->
        val matches = apiStations.filter { dto ->
          val dtoName = dto.name.orEmpty().lowercase()
          val keywords = curatedKeywords(curated)
          keywords.any { kw -> dtoName.contains(kw) }
        }
        val candidateUrls = matches.mapNotNull { cleanStreamUrl(it.url_resolved ?: it.url) }
          .distinct()
        val combinedFallbacks = (listOf(curated.url) + curated.fallbackUrls + candidateUrls)
          .filter { it.isNotBlank() }
          .distinct()
        val bestUrl = combinedFallbacks.firstOrNull().orEmpty()
        val restFallbacks = combinedFallbacks.drop(1)
        val favicon = curated.favicon.ifBlank { matches.firstOrNull()?.favicon.orEmpty() }
        curated.copy(
          url = bestUrl,
          fallbackUrls = restFallbacks,
          favicon = favicon,
          resolved = bestUrl.isNotBlank(),
        )
      }

      val extraApiStations = mutableListOf<RadioStation>()
      apiStations.forEachIndexed { index, dto ->
        val name = dto.name?.trim().orEmpty()
        val streamUrl = cleanStreamUrl(dto.url_resolved ?: dto.url)
        if (name.isNotBlank() && streamUrl != null && usedNames.add(name.lowercase())) {
          val freq = dto.tags?.split(",")?.firstOrNull()?.trim()?.takeIf { it.isNotBlank() } ?: "Live Radio"
          val city = dto.state?.trim()?.takeIf { it.isNotBlank() }
            ?: dto.language?.trim()?.takeIf { it.isNotBlank() }?.replaceFirstChar { it.uppercase() }
            ?: "Philippines"
          val tag = name.uppercase()
            .replace(Regex("[^A-Z0-9 .]"), "")
            .trim()
            .take(10)
            .ifBlank { "PH FM" }
          extraApiStations.add(
            RadioStation(
              id = "api_$index",
              name = name,
              frequency = freq,
              city = city,
              tag = tag,
              searchQuery = name,
              url = streamUrl,
              favicon = dto.favicon.orEmpty(),
              isCurated = false,
              resolved = true,
            ),
          )
        }
      }

      val merged = enrichedCurated + extraApiStations
      saveCachedStations(merged)
      merged
    }

  suspend fun resolveStreamCandidates(station: RadioStation): List<String> = withContext(Dispatchers.IO) {
    val candidates = mutableListOf<String>()
    if (station.url.isNotBlank()) candidates.add(station.url)
    candidates.addAll(station.fallbackUrls.filter { it.isNotBlank() })

    val queries = (listOf(station.searchQuery, station.name) + curatedSearchAliases(station))
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .distinct()

    for (q in queries) {
      val hits = searchDirectory(q)
      hits.mapNotNull { cleanStreamUrl(it.url_resolved ?: it.url) }.forEach { url ->
        if (url !in candidates) candidates.add(url)
      }
      if (candidates.size >= 5) break
    }

    candidates.distinct()
  }

  private fun queryDirectoryByCountry(country: String): List<RadioBrowserStationDto> {
    val encoded = URLEncoder.encode(country, "UTF-8")
    for (mirror in mirrors) {
      val url = "$mirror/json/stations/bycountry/$encoded?hidebroken=true&order=votes&reverse=true&limit=120"
      val result = executeDirectoryRequest(url)
      if (result.isNotEmpty()) return result
    }
    return emptyList()
  }

  private fun searchDirectory(query: String): List<RadioBrowserStationDto> {
    val encodedQuery = URLEncoder.encode(query, "UTF-8")
    for (mirror in mirrors) {
      val url = "$mirror/json/stations/search?name=$encodedQuery&country=Philippines&hidebroken=true&limit=10&order=votes&reverse=true"
      val result = executeDirectoryRequest(url)
      if (result.isNotEmpty()) return result
    }
    return emptyList()
  }

  private fun executeDirectoryRequest(url: String): List<RadioBrowserStationDto> {
    return try {
      val request = Request.Builder()
        .url(url)
        .header("User-Agent", "PhilippinesRadioFM/1.0 (Android)")
        .build()
      client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) return emptyList()
        val body = response.body?.string().orEmpty()
        if (body.isBlank()) return emptyList()
        dtoListAdapter.fromJson(body).orEmpty()
      }
    } catch (e: Exception) {
      Log.w(TAG, "Radio directory call failed ($url): ${e.message}")
      emptyList()
    }
  }

  private fun cleanStreamUrl(raw: String?): String? {
    val trimmed = raw?.trim().orEmpty()
    return if (trimmed.startsWith("https://", true) || trimmed.startsWith("http://", true)) {
      trimmed
    } else {
      null
    }
  }

  private fun curatedKeywords(station: RadioStation): List<String> = when (station.id) {
    "ph0" -> listOf("dzmm", "teleradyo", "radyo patrol")
    "ph1" -> listOf("mor ", "abs-cbn", "myx")
    "ph2" -> listOf("love radio", "90.7", "dzmb")
    "ph3" -> listOf("easy rock", "96.3", "dwrk")
    "ph4" -> listOf("rx 93.1", "monster", "dwrx")
    "ph5" -> listOf("dzrh")
    "ph6" -> listOf("magic 89.9", "dwtm")
    "ph7" -> listOf("barangay ls", "97.1", "dwls")
    "ph8" -> listOf("mellow 94.7", "dwll", "mellow")
    else -> listOf(station.name.lowercase())
  }

  private fun curatedSearchAliases(station: RadioStation): List<String> = when (station.id) {
    "ph0" -> listOf("DZMM", "TeleRadyo", "Radyo 630")
    "ph1" -> listOf("MOR Entertainment", "MOR 101.9", "ABS-CBN")
    "ph2" -> listOf("Love Radio", "DZMB", "90.7")
    "ph3" -> listOf("Easy Rock", "DWRK", "96.3")
    "ph4" -> listOf("Monster RX", "RX 93.1", "DWRX")
    "ph5" -> listOf("DZRH")
    "ph6" -> listOf("Magic 89.9", "DWTM")
    "ph7" -> listOf("Barangay LS", "DWLS", "97.1")
    "ph8" -> listOf("Mellow 94.7", "DWLL", "Mellow Touch")
    else -> emptyList()
  }

  companion object {
    private const val TAG = "RadioRepository"
    private const val PREFS_NAME = "philippines_radio_fm_prefs"
    private const val KEY_STATIONS_CACHE = "cached_stations_json"
    private const val KEY_FAVORITES = "favorite_station_ids"
    private const val KEY_DARK_THEME = "dark_theme_enabled"
    private const val KEY_OFFLINE_MODE = "offline_mode_enabled"
    private const val KEY_OFFLINE_CLIPS = "offline_clips_json"
  }
}
