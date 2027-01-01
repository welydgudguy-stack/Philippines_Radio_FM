package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.radio.PlaybackStatus
import com.example.radio.RadioStation
import com.example.radio.RadioUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StationCard
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.RadioTheme

@Composable
fun HomeScreen(
  state: RadioUiState,
  onSearchChange: (String) -> Unit,
  onPlayStation: (RadioStation) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = RadioTheme.colors
  val savedStationIds = state.savedClips.map { it.stationId }.toSet()
  val query = state.searchQuery.trim()
  val filtered = if (query.isBlank()) {
    state.stations
  } else {
    state.stations.filter {
      "${it.name} ${it.city} ${it.frequency}".contains(query, ignoreCase = true)
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("search_stations_input"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.line),
        shadowElevation = 2.dp,
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = extended.muted,
            modifier = Modifier.size(20.dp),
          )
          BasicTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
              color = MaterialTheme.colorScheme.onSurface,
            ),
            cursorBrush = SolidColor(BrandBlueLight),
            modifier = Modifier
              .weight(1f)
              .padding(vertical = 8.dp),
            decorationBox = { innerTextField ->
              if (state.searchQuery.isEmpty()) {
                Text(
                  text = stringResource(R.string.search_stations_hint),
                  style = MaterialTheme.typography.bodyLarge,
                  color = extended.muted,
                )
              }
              innerTextField()
            },
          )
          if (state.searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchChange("") },
              modifier = Modifier.testTag("clear_search_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Clear search",
                tint = extended.muted,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.popular_stations),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "${filtered.size} stations",
            style = MaterialTheme.typography.labelSmall,
            color = extended.muted,
          )
          if (state.isLoadingCatalog) {
            CircularProgressIndicator(
              strokeWidth = 2.dp,
              color = BrandBlueLight,
              modifier = Modifier
                .padding(horizontal = 12.dp)
                .size(16.dp),
            )
          } else {
            IconButton(
              onClick = onRefresh,
              modifier = Modifier.testTag("refresh_stations_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "Refresh stations",
                tint = BrandBlueLight,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }

    if (filtered.isEmpty()) {
      item {
        EmptyStateView(
          emoji = "📻",
          title = "No stations found",
          subtitle = "Try another search term or refresh the Philippines station catalog.",
        )
      }
    } else {
      items(filtered, key = { it.id }) { station ->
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
    }

    item {
      Text(
        text = stringResource(R.string.broadcaster_notice),
        style = MaterialTheme.typography.labelSmall,
        color = extended.muted,
        modifier = Modifier.padding(horizontal = 2.dp, vertical = 10.dp),
      )
      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
fun FavoritesScreen(
  state: RadioUiState,
  onPlayStation: (RadioStation) -> Unit,
  onToggleFavorite: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val savedStationIds = state.savedClips.map { it.stationId }.toSet()
  val favStations = state.stations.filter { state.favorites.contains(it.id) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      Text(
        text = "♥ ${stringResource(R.string.my_favorites)}",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(bottom = 4.dp),
      )
    }

    if (favStations.isEmpty()) {
      item {
        EmptyStateView(
          emoji = "📻",
          title = "No favorites yet",
          subtitle = "Tap the heart icon on any Philippine radio station to pin it here.",
        )
      }
    } else {
      items(favStations, key = { it.id }) { station ->
        val isActive = state.activeStation?.id == station.id
        StationCard(
          station = station,
          isFavorite = true,
          isSavedOffline = savedStationIds.contains(station.id),
          isActive = isActive,
          isPlaying = state.playbackStatus == PlaybackStatus.PlayingLive ||
            state.playbackStatus == PlaybackStatus.PlayingOffline,
          isConnecting = state.playbackStatus == PlaybackStatus.Connecting,
          onPlay = { onPlayStation(station) },
          onToggleFavorite = { onToggleFavorite(station.id) },
        )
      }
    }
  }
}
