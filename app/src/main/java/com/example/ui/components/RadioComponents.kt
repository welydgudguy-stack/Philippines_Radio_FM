package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.radio.PlaybackStatus
import com.example.radio.RadioScreen
import com.example.radio.RadioStation
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBright
import com.example.ui.theme.BrandBlueDeep
import com.example.ui.theme.BrandBlueLight
import com.example.ui.theme.BrandBottomNav
import com.example.ui.theme.BrandEqBottom
import com.example.ui.theme.BrandEqTop
import com.example.ui.theme.BrandFlagYellow
import com.example.ui.theme.BrandHeart
import com.example.ui.theme.BrandNavActive
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandSuccess
import com.example.ui.theme.RadioTheme

@Composable
fun RadioTopBar(
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(bottomStart = 27.dp, bottomEnd = 27.dp))
      .background(
        Brush.linearGradient(
          colors = listOf(BrandBlueDeep, BrandBlueBright),
        ),
      ),
  ) {
    // Decorative concentric signal rings matching the HTML design
    Canvas(modifier = Modifier.matchParentSize()) {
      val center = Offset(size.width * 0.92f, size.height * 0.12f)
      listOf(72.dp, 98.dp, 126.dp).forEachIndexed { idx, radius ->
        drawCircle(
          color = Color.White.copy(alpha = if (idx == 0) 0.16f else 0.08f),
          radius = radius.toPx(),
          center = center,
          style = Stroke(width = if (idx == 0) 1.5.dp.toPx() else 12.dp.toPx()),
        )
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(horizontal = 20.dp, vertical = 18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          modifier = Modifier.size(44.dp),
          shape = CircleShape,
          color = Color.White,
          shadowElevation = 4.dp,
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(text = "🇵🇭", fontSize = 24.sp)
          }
        }
        Column {
          Text(
            text = stringResource(R.string.brand_line_1),
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium.copy(
              fontSize = 19.sp,
              lineHeight = 21.sp,
            ),
          )
          Text(
            text = stringResource(R.string.brand_line_2),
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium.copy(
              fontSize = 19.sp,
              lineHeight = 21.sp,
            ),
          )
        }
      }

      Surface(
        modifier = Modifier
          .testTag("theme_toggle_button")
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(30.dp))
          .clickable(role = Role.Button, onClick = onToggleTheme),
        shape = RoundedCornerShape(30.dp),
        color = BrandNavy,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.LightMode,
            contentDescription = null,
            tint = if (!isDarkTheme) BrandFlagYellow else Color.White.copy(alpha = 0.55f),
            modifier = Modifier.size(18.dp),
          )
          Icon(
            imageVector = Icons.Filled.DarkMode,
            contentDescription = stringResource(R.string.cd_toggle_theme),
            tint = if (isDarkTheme) BrandFlagYellow else Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
fun SubScreenBackHeader(
  title: String,
  onBack: () -> Unit,
  trailingContent: @Composable (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 4.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("back_button"),
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(BrandNavy),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.cd_back),
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }
    trailingContent?.invoke()
  }
}

@Composable
fun StationCard(
  station: RadioStation,
  isFavorite: Boolean,
  isSavedOffline: Boolean,
  isActive: Boolean,
  isPlaying: Boolean,
  isConnecting: Boolean,
  onPlay: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = RadioTheme.colors
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("station_card_${station.id}")
      .clip(RoundedCornerShape(19.dp))
      .clickable(onClick = onPlay),
    shape = RoundedCornerShape(19.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (isActive) 1.5.dp else 1.dp,
      color = if (isActive) BrandBlueLight else extended.line,
    ),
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
          .background(Brush.linearGradient(colors = listOf(BrandBlue, BrandRed))),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = station.tag.ifBlank { station.name.take(8).uppercase() },
          color = Color.White,
          fontSize = 11.sp,
          fontWeight = FontWeight.Black,
          lineHeight = 12.sp,
          textAlign = TextAlign.Center,
          maxLines = 2,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = station.name,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (isSavedOffline) {
            Icon(
              imageVector = Icons.Filled.OfflinePin,
              contentDescription = "Available offline",
              tint = BrandSuccess,
              modifier = Modifier.size(16.dp),
            )
          }
        }
        Text(
          text = "📍 ${station.city} · ${station.frequency}",
          style = MaterialTheme.typography.labelSmall,
          color = extended.muted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(
        onClick = onToggleFavorite,
        modifier = Modifier.testTag("fav_button_${station.id}"),
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
          contentDescription = stringResource(R.string.cd_favorite),
          tint = BrandHeart,
          modifier = Modifier.size(22.dp),
        )
      }

      IconButton(
        onClick = onPlay,
        modifier = Modifier.testTag("play_button_${station.id}"),
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .shadow(elevation = 4.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(if (isActive && isPlaying) BrandRed else BrandBlueLight),
          contentAlignment = Alignment.Center,
        ) {
          if (isActive && isConnecting) {
            CircularProgressIndicator(
              color = Color.White,
              strokeWidth = 2.dp,
              modifier = Modifier.size(18.dp),
            )
          } else {
            Icon(
              imageVector = if (isActive && isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
              contentDescription = stringResource(R.string.cd_play_station),
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun FlagStripeRadioArt(
  label: String,
  size: Dp = 158.dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .size(size)
      .rotate(-2f)
      .shadow(elevation = 14.dp, shape = RoundedCornerShape(34.dp))
      .clip(RoundedCornerShape(34.dp))
      .background(Color.White)
      .padding(5.dp)
      .clip(RoundedCornerShape(29.dp))
      .background(
        Brush.linearGradient(
          colorStops = arrayOf(
            0.0f to BrandFlagYellow,
            0.30f to BrandFlagYellow,
            0.31f to BrandBlue,
            0.68f to BrandBlue,
            0.69f to BrandRed,
            1.0f to BrandRed,
          ),
        ),
      ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      color = Color.White,
      fontSize = if (size > 140.dp) 26.sp else 24.sp,
      lineHeight = if (size > 140.dp) 30.sp else 28.sp,
      fontWeight = FontWeight.Black,
      fontStyle = FontStyle.Italic,
      textAlign = TextAlign.Center,
      maxLines = 2,
      modifier = Modifier.padding(horizontal = 12.dp),
    )
  }
}

@Composable
fun EqualizerBars(
  isAnimating: Boolean,
  modifier: Modifier = Modifier,
) {
  val baseHeights = listOf(18f, 30f, 43f, 24f, 51f, 35f, 56f, 29f, 45f, 22f, 38f, 18f)
  val infinite = rememberInfiniteTransition(label = "eq_transition")

  Row(
    modifier = modifier.height(58.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.Bottom,
  ) {
    baseHeights.forEachIndexed { index, target ->
      val animFraction by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
          animation = tween(
            durationMillis = 420 + (index % 4) * 140,
            easing = FastOutSlowInEasing,
          ),
          repeatMode = RepeatMode.Reverse,
        ),
        label = "eq_bar_$index",
      )
      val barHeight = if (isAnimating) (target * animFraction).dp else (target * 0.55f).dp
      Box(
        modifier = Modifier
          .width(7.dp)
          .height(barHeight.coerceAtLeast(8.dp))
          .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
          .background(Brush.verticalGradient(colors = listOf(BrandEqTop, BrandEqBottom))),
      )
    }
  }
}

@Composable
fun OfflineModeSwitch(
  checked: Boolean,
  onCheckedChange: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val trackColor by animateColorAsState(
    targetValue = if (checked) BrandSuccess else Color(0xFF9BA5BD),
    label = "switch_track",
  )
  val thumbOffset by animateDpAsState(
    targetValue = if (checked) 28.dp else 0.dp,
    label = "switch_thumb",
  )

  Box(
    modifier = modifier
      .testTag("offline_mode_switch")
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(25.dp))
      .clickable(role = Role.Switch, onClick = onCheckedChange),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .width(62.dp)
        .height(34.dp)
        .clip(RoundedCornerShape(25.dp))
        .background(trackColor)
        .padding(4.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      Box(
        modifier = Modifier
          .offset(x = thumbOffset)
          .size(26.dp)
          .shadow(2.dp, CircleShape)
          .clip(CircleShape)
          .background(Color.White),
      )
    }
  }
}

@Composable
fun MiniPlayerBar(
  station: RadioStation,
  status: PlaybackStatus,
  isOfflineClip: Boolean,
  onOpenPlayer: () -> Unit,
  onTogglePlayPause: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isPlaying = status == PlaybackStatus.PlayingLive || status == PlaybackStatus.PlayingOffline
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 6.dp)
      .testTag("mini_player_bar")
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onOpenPlayer),
    shape = RoundedCornerShape(18.dp),
    color = BrandNavy,
    shadowElevation = 6.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(Brush.linearGradient(listOf(BrandBlue, BrandRed))),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Radio,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = if (isOfflineClip) "${station.name} · Offline" else station.name,
          color = Color.White,
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = when (status) {
            PlaybackStatus.Connecting -> "Connecting…"
            PlaybackStatus.PlayingLive -> "● Live Radio"
            PlaybackStatus.PlayingOffline -> "● Offline playback"
            PlaybackStatus.Paused -> "Paused"
            PlaybackStatus.Error -> "Stream unavailable"
            PlaybackStatus.Idle -> "Ready"
          },
          color = Color(0xFFDCE5FF),
          style = MaterialTheme.typography.labelSmall,
          maxLines = 1,
        )
      }

      IconButton(
        onClick = onTogglePlayPause,
        modifier = Modifier.testTag("mini_player_toggle"),
      ) {
        if (status == PlaybackStatus.Connecting) {
          CircularProgressIndicator(
            color = Color.White,
            strokeWidth = 2.dp,
            modifier = Modifier.size(20.dp),
          )
        } else {
          Icon(
            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = stringResource(R.string.cd_play_pause),
            tint = Color.White,
            modifier = Modifier.size(26.dp),
          )
        }
      }
    }
  }
}

@Composable
fun RadioBottomBar(
  currentScreen: RadioScreen,
  onNavigate: (RadioScreen) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = BrandBottomNav,
    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
    shadowElevation = 10.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 8.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BottomNavItem(
        label = stringResource(R.string.nav_home),
        selected = currentScreen == RadioScreen.Home,
        icon = if (currentScreen == RadioScreen.Home) Icons.Filled.Home else Icons.Outlined.Home,
        tag = "nav_home",
        onClick = { onNavigate(RadioScreen.Home) },
        modifier = Modifier.weight(1f),
      )
      BottomNavItem(
        label = stringResource(R.string.nav_favorites),
        selected = currentScreen == RadioScreen.Favorites,
        icon = if (currentScreen == RadioScreen.Favorites) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
        tag = "nav_favorites",
        onClick = { onNavigate(RadioScreen.Favorites) },
        modifier = Modifier.weight(1f),
      )
      BottomNavItem(
        label = stringResource(R.string.nav_offline),
        selected = currentScreen == RadioScreen.Offline,
        icon = Icons.Filled.AirplanemodeActive,
        tag = "nav_offline",
        onClick = { onNavigate(RadioScreen.Offline) },
        modifier = Modifier.weight(1f),
      )
      BottomNavItem(
        label = stringResource(R.string.nav_settings),
        selected = currentScreen == RadioScreen.Settings || currentScreen == RadioScreen.About || currentScreen == RadioScreen.Countries,
        icon = if (currentScreen == RadioScreen.Settings) Icons.Filled.Settings else Icons.Outlined.Settings,
        tag = "nav_settings",
        onClick = { onNavigate(RadioScreen.Settings) },
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun BottomNavItem(
  label: String,
  selected: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .testTag(tag)
      .clip(RoundedCornerShape(15.dp))
      .background(if (selected) BrandNavActive else Color.Transparent)
      .clickable(onClick = onClick)
      .padding(vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (selected) Color.White else Color(0xFFE6EBFF),
      modifier = Modifier.size(22.dp),
    )
    Text(
      text = label,
      color = if (selected) Color.White else Color(0xFFE6EBFF),
      style = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      ),
      maxLines = 1,
    )
  }
}

@Composable
fun EmptyStateView(
  emoji: String,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp, vertical = 32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(text = emoji, fontSize = 64.sp)
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = RadioTheme.colors.muted,
      textAlign = TextAlign.Center,
    )
  }
}
