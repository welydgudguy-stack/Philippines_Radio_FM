package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.radio.PlaybackStatus
import com.example.radio.RadioScreen
import com.example.radio.RadioStation
import com.example.radio.RadioUiState
import com.example.ui.components.FlagStripeRadioArt
import com.example.ui.components.StationCard
import com.example.ui.components.SubScreenBackHeader
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandGold
import com.example.ui.theme.RadioTheme

@Composable
fun SettingsScreen(
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  onNavigate: (RadioScreen) -> Unit,
  onCheckForUpdate: () -> Unit,
  onRateApp: () -> Unit,
  onShareApp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showPrivacyDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 15.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = "⚙️ ${stringResource(R.string.settings_title)}",
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
      modifier = Modifier.padding(bottom = 4.dp),
    )

    SettingsRowCard(
      title = "App Theme",
      subtitle = if (isDarkTheme) "Dark mode active" else "Light mode active",
      testTag = "settings_theme_row",
      onClick = onToggleTheme,
      trailing = {
        Surface(
          modifier = Modifier.size(38.dp),
          shape = CircleShape,
          color = BrandBlueLight,
        ) {
          Icon(
            imageVector = if (isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
            contentDescription = stringResource(R.string.cd_toggle_theme),
            tint = Color.White,
            modifier = Modifier.padding(9.dp),
          )
        }
      },
    )

    SettingsRowCard(
      title = "Browse by Country",
      subtitle = "Philippines 🇵🇭",
      testTag = "settings_countries_row",
      onClick = { onNavigate(RadioScreen.Countries) },
      trailing = {
        Icon(
          imageVector = Icons.Filled.Public,
          contentDescription = null,
          tint = BrandBlueLight,
        )
      },
    )

    SettingsRowCard(
      title = "Language",
      subtitle = "English",
      testTag = "settings_language_row",
      onClick = {},
      trailing = {
        Icon(
          imageVector = Icons.Filled.Language,
          contentDescription = null,
          tint = RadioTheme.colors.muted,
        )
      },
    )

    SettingsRowCard(
      title = "Check for Updates",
      subtitle = "Google Play In-App Updates",
      testTag = "settings_update_row",
      onClick = onCheckForUpdate,
      trailing = {
        Icon(
          imageVector = Icons.Filled.SystemUpdate,
          contentDescription = null,
          tint = BrandBlueLight,
        )
      },
    )

    SettingsRowCard(
      title = "About App",
      subtitle = stringResource(R.string.app_name),
      testTag = "settings_about_row",
      onClick = { onNavigate(RadioScreen.About) },
      trailing = {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
          contentDescription = null,
          tint = RadioTheme.colors.muted,
        )
      },
    )

    SettingsRowCard(
      title = "Privacy Policy",
      subtitle = "Privacy information",
      testTag = "settings_privacy_row",
      onClick = { showPrivacyDialog = true },
      trailing = {
        Icon(
          imageVector = Icons.Filled.Info,
          contentDescription = null,
          tint = RadioTheme.colors.muted,
        )
      },
    )

    SettingsRowCard(
      title = "Rate App",
      subtitle = "Enjoying the radio?",
      testTag = "settings_rate_row",
      onClick = onRateApp,
      trailing = {
        Icon(
          imageVector = Icons.Filled.Star,
          contentDescription = null,
          tint = BrandGold,
        )
      },
    )

    SettingsRowCard(
      title = "Share App",
      subtitle = "Share ${stringResource(R.string.app_name)}",
      testTag = "settings_share_row",
      onClick = onShareApp,
      trailing = {
        Icon(
          imageVector = Icons.Filled.Share,
          contentDescription = null,
          tint = BrandBlueLight,
        )
      },
    )

    Spacer(modifier = Modifier.height(14.dp))
  }

  if (showPrivacyDialog) {
    AlertDialog(
      onDismissRequest = { showPrivacyDialog = false },
      title = { Text("Privacy Policy") },
      text = {
        Text(
          "Your favorite stations, theme preference, and saved offline audio clips are stored strictly locally on this device. No personal account or data tracking is required to listen to Philippines Radio FM.",
        )
      },
      confirmButton = {
        TextButton(onClick = { showPrivacyDialog = false }) {
          Text("OK")
        }
      },
    )
  }
}

@Composable
private fun SettingsRowCard(
  title: String,
  subtitle: String,
  testTag: String,
  onClick: () -> Unit,
  trailing: @Composable () -> Unit,
) {
  val extended = RadioTheme.colors
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag(testTag)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extended.line),
    shadowElevation = 2.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = extended.muted,
        )
      }
      trailing()
    }
  }
}

@Composable
fun AboutScreen(
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = RadioTheme.colors
  Column(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 15.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    SubScreenBackHeader(
      title = stringResource(R.string.about_title),
      onBack = onBack,
    )

    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(25.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, extended.line),
      shadowElevation = 3.dp,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        FlagStripeRadioArt(
          label = "🇵🇭\n📻",
          size = 130.dp,
        )
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.about_tagline),
          style = MaterialTheme.typography.bodyMedium,
          color = extended.muted,
          textAlign = TextAlign.Center,
        )
      }
    }

    InfoCard(
      label = stringResource(R.string.developer_label),
      value = stringResource(R.string.developer_name),
      icon = Icons.Filled.Email,
    )
    InfoCard(
      label = stringResource(R.string.contact_label),
      value = stringResource(R.string.contact_email),
      icon = Icons.Filled.Email,
    )
    InfoCard(
      label = stringResource(R.string.version_label),
      value = stringResource(R.string.version_value),
      icon = Icons.Filled.Info,
    )
  }
}

@Composable
private fun InfoCard(
  label: String,
  value: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
  val extended = RadioTheme.colors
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
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = BrandBlueLight,
        modifier = Modifier.size(20.dp),
      )
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = value,
          style = MaterialTheme.typography.labelSmall,
          color = extended.muted,
        )
      }
    }
  }
}

@Composable
fun CountriesScreen(
  state: RadioUiState,
  onBack: () -> Unit,
  onPlayStation: (RadioStation) -> Unit,
  onToggleFavorite: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = RadioTheme.colors
  val savedStationIds = state.savedClips.map { it.stationId }.toSet()

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 15.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      SubScreenBackHeader(
        title = stringResource(R.string.browse_by_country),
        onBack = onBack,
      )
    }

    item {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.line),
      ) {
        Text(
          text = "🇵🇭 ${state.selectedCountry} (default)",
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(16.dp),
        )
      }
      Text(
        text = stringResource(R.string.country_notice),
        style = MaterialTheme.typography.labelSmall,
        color = extended.muted,
        modifier = Modifier.padding(horizontal = 2.dp, vertical = 8.dp),
      )
      Text(
        text = stringResource(R.string.philippines_stations),
        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 4.dp),
      )
    }

    items(state.stations, key = { "country_${it.id}" }) { station ->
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
}
