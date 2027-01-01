package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.radio.PlaybackStatus
import com.example.radio.RadioUiState
import com.example.ui.components.EqualizerBars
import com.example.ui.components.FlagStripeRadioArt
import com.example.ui.components.SubScreenBackHeader
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandHeart
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandSuccess
import com.example.ui.theme.RadioTheme

@Composable
fun PlayerScreen(
  state: RadioUiState,
  onBack: () -> Unit,
  onToggleFavorite: (String) -> Unit,
  onTogglePlayPause: () -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onVolumeChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = RadioTheme.colors
  val station = state.activeStation
  val isFavorite = station != null && state.favorites.contains(station.id)
  val isPlaying = state.playbackStatus == PlaybackStatus.PlayingLive ||
    state.playbackStatus == PlaybackStatus.PlayingOffline
  val isConnecting = state.playbackStatus == PlaybackStatus.Connecting

  Column(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 15.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    SubScreenBackHeader(
      title = stringResource(R.string.now_playing),
      onBack = onBack,
      trailingContent = {
        IconButton(
          onClick = { if (station != null) onToggleFavorite(station.id) },
          modifier = Modifier.testTag("player_favorite_button"),
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = stringResource(R.string.cd_favorite),
            tint = BrandHeart,
            modifier = Modifier.size(26.dp),
          )
        }
      },
    )

    // Deep blue hero card
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .shadow(elevation = 8.dp, shape = RoundedCornerShape(25.dp))
        .clip(RoundedCornerShape(25.dp))
        .background(
          Brush.linearGradient(colors = listOf(Color(0xFF092CAA), BrandNavy)),
        ),
    ) {
      Canvas(modifier = Modifier.matchParentSize()) {
        val center = Offset(size.width * 0.12f, size.height * 0.04f)
        listOf(82.dp, 112.dp, 144.dp).forEachIndexed { idx, radius ->
          drawCircle(
            color = Color.White.copy(alpha = if (idx == 0) 0.12f else 0.05f),
            radius = radius.toPx(),
            center = center,
            style = Stroke(width = if (idx == 0) 1.5.dp.toPx() else 14.dp.toPx()),
          )
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        FlagStripeRadioArt(
          label = when {
            state.isPlayingOfflineClip -> "OFFLINE"
            station != null -> station.tag.ifBlank { station.name.take(8) }
            else -> "PH\nRADIO"
          },
          size = 158.dp,
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
          text = when {
            station == null -> "Select a station"
            state.isPlayingOfflineClip -> "${station.name} · Offline"
            else -> station.name
          },
          color = Color.White,
          style = MaterialTheme.typography.titleLarge,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = when {
            state.isPlayingOfflineClip -> "Saved playback · No internet required"
            station != null -> "${station.city} · Philippines 🇵🇭"
            else -> "Philippines 🇵🇭"
          },
          color = Color(0xFFDCE5FF),
          style = MaterialTheme.typography.bodyMedium,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(14.dp))

        EqualizerBars(
          isAnimating = isPlaying,
          modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
        ) {
          Surface(
            modifier = Modifier
              .size(50.dp)
              .testTag("player_prev_button")
              .clip(CircleShape)
              .clickable(onClick = onPrevious),
            shape = CircleShape,
            color = Color(0xFF0649DB),
            shadowElevation = 4.dp,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.SkipPrevious,
                contentDescription = stringResource(R.string.cd_previous_station),
                tint = Color.White,
                modifier = Modifier.size(28.dp),
              )
            }
          }

          Box(
            modifier = Modifier
              .size(72.dp)
              .testTag("player_play_pause_button")
              .shadow(elevation = 8.dp, shape = CircleShape)
              .clip(CircleShape)
              .background(Brush.linearGradient(colors = listOf(BrandCyan, BrandBlue)))
              .clickable(onClick = onTogglePlayPause),
            contentAlignment = Alignment.Center,
          ) {
            if (isConnecting) {
              CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 3.dp,
                modifier = Modifier.size(30.dp),
              )
            } else {
              Icon(
                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = stringResource(R.string.cd_play_pause),
                tint = Color.White,
                modifier = Modifier.size(38.dp),
              )
            }
          }

          Surface(
            modifier = Modifier
              .size(50.dp)
              .testTag("player_next_button")
              .clip(CircleShape)
              .clickable(onClick = onNext),
            shape = CircleShape,
            color = Color(0xFF0649DB),
            shadowElevation = 4.dp,
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.SkipNext,
                contentDescription = stringResource(R.string.cd_next_station),
                tint = Color.White,
                modifier = Modifier.size(28.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = "Volume",
            tint = Color.White,
            modifier = Modifier.size(20.dp),
          )
          Slider(
            value = state.volume,
            onValueChange = onVolumeChange,
            colors = SliderDefaults.colors(
              thumbColor = Color.White,
              activeTrackColor = Color.White,
              inactiveTrackColor = Color.White.copy(alpha = 0.28f),
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("player_volume_slider"),
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
          shape = RoundedCornerShape(20.dp),
          color = Color.White.copy(alpha = 0.14f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(
                  when (state.playbackStatus) {
                    PlaybackStatus.PlayingOffline -> BrandSuccess
                    PlaybackStatus.PlayingLive -> BrandRed
                    PlaybackStatus.Connecting -> BrandCyan
                    else -> Color.White.copy(alpha = 0.5f)
                  },
                ),
            )
            Text(
              text = when {
                state.isRecordingClip && state.playbackStatus == PlaybackStatus.PlayingLive ->
                  "Live Radio · Saving offline clip"
                state.playbackStatus == PlaybackStatus.PlayingLive -> "Live Radio"
                state.playbackStatus == PlaybackStatus.PlayingOffline -> "Offline playback"
                state.playbackStatus == PlaybackStatus.Connecting -> "Connecting…"
                state.playbackStatus == PlaybackStatus.Paused -> "Paused"
                state.playbackStatus == PlaybackStatus.Error -> "Stream unavailable"
                else -> "Ready to play"
              },
              color = Color.White,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }

    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, extended.line),
      shadowElevation = 2.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.audio_stream),
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = state.streamStatusMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = extended.muted,
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Icon(
          imageVector = Icons.Filled.Radio,
          contentDescription = null,
          tint = BrandBlue,
          modifier = Modifier.size(26.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}
