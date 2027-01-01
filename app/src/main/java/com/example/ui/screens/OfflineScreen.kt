package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.radio.OfflineClip
import com.example.radio.PlaybackStatus
import com.example.radio.RadioStation
import com.example.radio.RadioUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.OfflineModeSwitch
import com.example.ui.components.StationCard
import com.example.ui.components.SubScreenBackHeader
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandHeart
import com.example.ui.theme.BrandSuccess
import com.example.ui.theme.RadioTheme
import java.text.DateFormat
import java.util.Date

@Composable
fun OfflineScreen(
  state: RadioUiState,
  onBack: () -> Unit,
  onToggleOfflineMode: () -> Unit,
  onPlayClip: (OfflineClip) -> Unit,
  onDeleteClip: (OfflineClip) -> Unit,
  onPlayStation: (RadioStation) -> Unit,
  onToggleFavorite: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = RadioTheme.colors
  val savedStationIds = state.savedClips.map { it.stationId }.toSet()

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      SubScreenBackHeader(
        title = stringResource(R.string.offline_playback),
        onBack = onBack,
      )
    }

    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(138.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(
            if (extended.isDark) {
              Brush.verticalGradient(listOf(extended.waveBg, extended.waveBg))
            } else {
              Brush.verticalGradient(listOf(Color(0xFFEAF0FF), Color.White))
            },
          ),
        contentAlignment = Alignment.Center,
      ) {
        Text(text = "📻⬇️", fontSize = 62.sp)
      }
    }

    item {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = stringResource(R.string.offline_mode),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = stringResource(R.string.offline_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = extended.muted,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
    }

    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.line),
        shadowElevation = 2.dp,
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = stringResource(R.string.offline_mode),
              style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = if (state.isOfflineModeEnabled) "ON · Auto-saving clips" else "OFF",
              style = MaterialTheme.typography.labelSmall,
              color = if (state.isOfflineModeEnabled) BrandSuccess else extended.muted,
            )
          }
          OfflineModeSwitch(
            checked = state.isOfflineModeEnabled,
            onCheckedChange = onToggleOfflineMode,
          )
        }
      }
    }

    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        color = extended.infoBg,
        border = BorderStroke(1.dp, extended.infoBorder),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = extended.infoText,
            modifier = Modifier
              .padding(top = 2.dp)
              .size(18.dp),
          )
          Text(
            text = stringResource(R.string.offline_info),
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 12.sp,
              lineHeight = 18.sp,
            ),
            color = extended.infoText,
          )
        }
      }
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp, start = 2.dp, end = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.saved_for_offline),
          style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "${state.savedClips.size} clips",
          style = MaterialTheme.typography.labelSmall,
          color = extended.muted,
        )
      }
    }

    if (state.savedClips.isEmpty()) {
      item {
        EmptyStateView(
          emoji = "📻",
          title = "No offline recordings yet",
          subtitle = "Keep Offline Mode ON and play any station below. A clip saves automatically so you can replay it anytime without internet.",
        )
      }
    } else {
      items(state.savedClips, key = { it.id }) { clip ->
        SavedClipCard(
          clip = clip,
          onPlay = { onPlayClip(clip) },
          onDelete = { onDeleteClip(clip) },
        )
      }
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 10.dp, start = 2.dp, end = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Philippines Stations",
          style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = if (state.isOnline) "Tap to play & save" else "Offline",
          style = MaterialTheme.typography.labelSmall,
          color = extended.muted,
        )
      }
    }

    items(state.stations.take(20), key = { "offline_${it.id}" }) { station ->
      val isActive = state.activeStation?.id == station.id
      StationCard(
        station = station,
        isFavorite = state.favorites.contains(station.id),
        isSavedOffline = savedStationIds.contains(station.id),
        isActive = isActive,
        isPlaying = state.playbackStatus == PlaybackStatus.PlayingLive ||
          state.playbackStatus == PlaybackStatus.PlayingOffline,
        isConnecting = state.playbackStatus == PlaybackStatus.Connecting,
        onPlay = { onPlayStation(station) },
        onToggleFavorite = { onToggleFavorite(station.id) },
      )
    }

    item {
      Spacer(modifier = Modifier.height(14.dp))
    }
  }
}

@Composable
private fun SavedClipCard(
  clip: OfflineClip,
  onPlay: () -> Unit,
  onDelete: () -> Unit,
) {
  val extended = RadioTheme.colors
  val formattedDate = remember(clip.savedAtMillis) {
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(clip.savedAtMillis))
  }
  val sizeKb = (clip.sizeBytes / 1024L).coerceAtLeast(1L)

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("offline_clip_${clip.id}")
      .clip(RoundedCornerShape(19.dp))
      .clickable(onClick = onPlay),
    shape = RoundedCornerShape(19.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extended.line),
    shadowElevation = 2.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 11.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(52.dp)
          .clip(RoundedCornerShape(15.dp))
          .background(Brush.linearGradient(listOf(BrandSuccess, BrandBlue))),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.OfflinePin,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(26.dp),
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = clip.stationName,
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${clip.durationSeconds}s · ${sizeKb} KB · $formattedDate",
          style = MaterialTheme.typography.labelSmall,
          color = extended.muted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(
        onClick = onPlay,
        modifier = Modifier.testTag("play_clip_${clip.id}"),
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(BrandBlueLight),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = stringResource(R.string.cd_play_station),
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_clip_${clip.id}"),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = stringResource(R.string.cd_delete_clip),
          tint = BrandHeart,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}
