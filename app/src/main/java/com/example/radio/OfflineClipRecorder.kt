package com.example.radio

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Taps a live HTTP/Icecast/Shoutcast radio stream (MP3/AAC/OGG) and saves up to
 * [MAX_DURATION_MS] or [MAX_BYTES] directly to internal app storage so users can
 * replay stations completely offline from the Offline tab.
 */
class OfflineClipRecorder(
  private val context: Context,
) {
  private val client = OkHttpClient.Builder()
    .connectTimeout(12, TimeUnit.SECONDS)
    .readTimeout(15, TimeUnit.SECONDS)
    .followRedirects(true)
    .followSslRedirects(true)
    .build()

  private val clipsDir: File
    get() = File(context.filesDir, "offline_clips").apply {
      if (!exists()) mkdirs()
    }

  suspend fun recordClip(
    station: RadioStation,
    streamUrl: String,
    existingClipForStation: OfflineClip?,
  ): OfflineClip? = withContext(Dispatchers.IO) {
    if (streamUrl.isBlank() || streamUrl.contains(".m3u8", ignoreCase = true) || streamUrl.contains(".pls", ignoreCase = true)) {
      Log.d(TAG, "Skipping direct clip capture for playlist URL: $streamUrl")
      return@withContext null
    }

    val request = Request.Builder()
      .url(streamUrl)
      .header("User-Agent", "PhilippinesRadioFM/1.0 (Android)")
      .header("Icy-MetaData", "0")
      .build()

    val tempFile = File(clipsDir, "tmp_${UUID.randomUUID()}.audio")
    try {
      client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
          Log.w(TAG, "Stream tap HTTP ${response.code} for ${station.name}")
          return@withContext null
        }

        val contentType = response.header("Content-Type").orEmpty().lowercase()
        if (contentType.contains("mpegurl") || contentType.contains("html") || contentType.contains("json")) {
          Log.d(TAG, "Skipping non-raw-audio content type: $contentType")
          return@withContext null
        }

        val extension = when {
          contentType.contains("aac") || streamUrl.contains(".aac", ignoreCase = true) -> "aac"
          contentType.contains("ogg") || streamUrl.contains(".ogg", ignoreCase = true) -> "ogg"
          else -> "mp3"
        }

        val body = response.body ?: return@withContext null
        val input = body.byteStream()
        val buffer = ByteArray(8192)
        var totalBytes = 0L
        val startedAt = System.currentTimeMillis()

        FileOutputStream(tempFile).use { output ->
          while (currentCoroutineContext().isActive) {
            val elapsed = System.currentTimeMillis() - startedAt
            if (elapsed >= MAX_DURATION_MS || totalBytes >= MAX_BYTES) break

            val read = input.read(buffer)
            if (read <= 0) break

            output.write(buffer, 0, read)
            totalBytes += read
          }
          output.flush()
        }

        if (totalBytes < MIN_VALID_BYTES) {
          tempFile.delete()
          return@withContext null
        }

        val elapsedSeconds = ((System.currentTimeMillis() - startedAt) / 1000L)
          .toInt()
          .coerceAtLeast(1)

        val clipId = "clip_${station.id}_${System.currentTimeMillis()}"
        val finalFile = File(clipsDir, "$clipId.$extension")
        if (!tempFile.renameTo(finalFile)) {
          tempFile.copyTo(finalFile, overwrite = true)
          tempFile.delete()
        }

        // Remove previous clip for the same station to keep storage tidy
        if (existingClipForStation != null) {
          runCatching { File(existingClipForStation.filePath).delete() }
        }

        return@withContext OfflineClip(
          id = clipId,
          stationId = station.id,
          stationName = station.name,
          frequency = station.frequency,
          city = station.city,
          filePath = finalFile.absolutePath,
          sizeBytes = finalFile.length(),
          durationSeconds = elapsedSeconds,
          savedAtMillis = System.currentTimeMillis(),
        )
      }
    } catch (cancel: CancellationException) {
      tempFile.delete()
      throw cancel
    } catch (e: Exception) {
      Log.w(TAG, "Offline clip capture failed for ${station.name}: ${e.message}")
      tempFile.delete()
      return@withContext null
    }
  }

  fun deleteClipFile(clip: OfflineClip) {
    runCatching {
      val file = File(clip.filePath)
      if (file.exists()) file.delete()
    }
  }

  companion object {
    private const val TAG = "OfflineClipRecorder"
    private const val MAX_DURATION_MS = 60_000L
    private const val MAX_BYTES = 1_500_000L
    private const val MIN_VALID_BYTES = 24_000L
  }
}
