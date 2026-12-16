package com.void.launcher.core.controlcenter

import android.content.Context
import android.media.AudioManager
import android.provider.Settings
import android.provider.Settings.SettingNotFoundException
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * VoidLauncher Control Center - iOS 27 / VoidLauncher hybrid design.
 * Swipe down from top-right to reveal glass-morphism control panel.
 */
class ControlCenter(private val context: Context) {

  private val _isVisible = MutableStateFlow(false)
  val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

  private val _brightnessLevel = MutableStateFlow(0.5f)
  val brightnessLevel: StateFlow<Float> = _brightnessLevel.asStateFlow()

  private val _volumeLevel = MutableStateFlow(0.5f)
  val volumeLevel: StateFlow<Float> = _volumeLevel.asStateFlow()

  private val _wifiEnabled = MutableStateFlow(true)
  val wifiEnabled: StateFlow<Boolean> = _wifiEnabled.asStateFlow()

  private val _mobileDataEnabled = MutableStateFlow(true)
  val mobileDataEnabled: StateFlow<Boolean> = _mobileDataEnabled.asStateFlow()

  private val _bluetoothEnabled = MutableStateFlow(false)
  val bluetoothEnabled: StateFlow<Boolean> = _bluetoothEnabled.asStateFlow()

  private val _airplaneModeEnabled = MutableStateFlow(false)
  val airplaneModeEnabled: StateFlow<Boolean> = _airplaneModeEnabled.asStateFlow()

  private val _darkModeEnabled = MutableStateFlow(false)
  val darkModeEnabled: StateFlow<Boolean> = _darkModeEnabled.asStateFlow()

  private val _autoRotateEnabled = MutableStateFlow(false)
  val autoRotateEnabled: StateFlow<Boolean> = _autoRotateEnabled.asStateFlow()

  private val _flashlightEnabled = MutableStateFlow(false)
  val flashlightEnabled: StateFlow<Boolean> = _flashlightEnabled.asStateFlow()

  private val _screenRecording = MutableStateFlow(false)
  val screenRecording: StateFlow<Boolean> = _screenRecording.asStateFlow()

  private val _nowPlayingTitle = MutableStateFlow("")
  val nowPlayingTitle: StateFlow<String> = _nowPlayingTitle.asStateFlow()

  private val _nowPlayingArtist = MutableStateFlow("")
  val nowPlayingArtist: StateFlow<String> = _nowPlayingArtist.asStateFlow()

  private val _customToggles = MutableStateFlow<List<CustomToggle>>(emptyList())
  val customToggles: StateFlow<List<CustomToggle>> = _customToggles.asStateFlow()

  private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

  init {
  initializeBrightness()
  initializeVolume()
  initializeConnectivity()
  initializeMediaSession()
  }

  private fun initializeBrightness() {
  try {
  val currentBrightness = Settings.System.getInt(
  context.contentResolver,
  Settings.System.SCREEN_BRIGHTNESS
  )
  _brightnessLevel.value = (currentBrightness / 255f).coerceIn(0f, 1f)
  } catch (e: SettingNotFoundException) {
  _brightnessLevel.value = 0.5f
  }
  }

  private fun initializeVolume() {
  val maxVolume = audioManager.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC)
  val currentVolume = audioManager.getStreamVolume(android.media.AudioManager.STREAM_MUSIC)
  _volumeLevel.value = if (maxVolume > 0) currentVolume.toFloat() / maxVolume.toFloat() else 0.5f
  }

  private fun initializeConnectivity() {
  // Initialize connectivity states from system settings
  // WiFi, Bluetooth states would be queried from ConnectivityManager and BluetoothAdapter
  }

  private fun initializeMediaSession() {
  // Initialize media session listener for Now Playing widget
  // This would use MediaSessionManager to detect active media sessions
  }

  fun toggleVisibility() {
  _isVisible.value = !_isVisible.value
  }

  fun show() {
  _isVisible.value = true
  }

  fun hide() {
  _isVisible.value = false
  }

  fun setBrightness(level: Float) {
  val clamped = level.coerceIn(0f, 1f)
  _brightnessLevel.value = clamped
  try {
  Settings.System.putInt(
  context.contentResolver,
  Settings.System.SCREEN_BRIGHTNESS,
  (clamped * 255).toInt()
  )
  } catch (e: Exception) {
  // Permission may be required
  }
  }

  fun setVolume(level: Float) {
  val clamped = level.coerceIn(0f, 1f)
  _volumeLevel.value = clamped
  val maxVolume = audioManager.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC)
  val targetVolume = (clamped * maxVolume).toInt()
  audioManager.setStreamVolume(
  android.media.AudioManager.STREAM_MUSIC,
  targetVolume,
  0
  )
  }

  fun toggleWifi() {
  _wifiEnabled.value = !_wifiEnabled.value
  // Toggle actual WiFi state
  }

  fun toggleMobileData() {
  _mobileDataEnabled.value = !_mobileDataEnabled.value
  // Toggle actual mobile data state
  }

  fun toggleBluetooth() {
  _bluetoothEnabled.value = !_bluetoothEnabled.value
  // Toggle actual Bluetooth state
  }

  fun toggleAirplaneMode() {
  _airplaneModeEnabled.value = !_airplaneModeEnabled.value
  try {
  Settings.Global.putInt(
  context.contentResolver,
  Settings.Global.AIRPLANE_MODE_ON,
  if (_airplaneModeEnabled.value) 1 else 0
  )
  } catch (e: Exception) {
  // Permission may be required
  }
  }

  fun toggleDarkMode() {
  _darkModeEnabled.value = !_darkModeEnabled.value
  // Toggle system dark mode
  }

  fun toggleAutoRotate() {
  _autoRotateEnabled.value = !_autoRotateEnabled.value
  try {
  Settings.System.putInt(
  context.contentResolver,
  Settings.System.ACCELEROMETER_ROTATION,
  if (_autoRotateEnabled.value) 1 else 0
  )
  } catch (e: Exception) {
  // Ignore
  }
  }

  fun toggleFlashlight() {
  _flashlightEnabled.value = !_flashlightEnabled.value
  // Toggle flashlight via CameraManager
  }

  fun toggleScreenRecording() {
  _screenRecording.value = !_screenRecording.value
  // Toggle screen recording via MediaProjection
  }

  fun addCustomToggle(toggle: CustomToggle) {
  val current = _customToggles.value.toMutableList()
  current.add(toggle)
  _customToggles.value = current
  }

  fun removeCustomToggle(toggleId: String) {
  _customToggles.value = _customToggles.value.filter { it.id != toggleId }
  }

  fun updateNowPlaying(title: String, artist: String) {
  _nowPlayingTitle.value = title
  _nowPlayingArtist.value = artist
  }
}

/**
 * Custom user-defined toggle for the Control Center.
 */
data class CustomToggle(
  val id: String,
  val name: String,
  val icon: String, // Resource name or emoji
  val action: String, // Intent action or custom action
  val isEnabled: Boolean = false
)

/**
 * Composable UI for the Control Center panel.
 */
@Composable
fun ControlCenterPanel(
  controlCenter: ControlCenter,
  modifier: Modifier = Modifier,
  onDismiss: () -> Unit = {}
) {
  val isVisible by controlCenter.isVisible.collectAsState()
  val brightness by controlCenter.brightnessLevel.collectAsState()
  val volume by controlCenter.volumeLevel.collectAsState()
  val wifi by controlCenter.wifiEnabled.collectAsState()
  val mobileData by controlCenter.mobileDataEnabled.collectAsState()
  val bluetooth by controlCenter.bluetoothEnabled.collectAsState()
  val airplaneMode by controlCenter.airplaneModeEnabled.collectAsState()
  val darkMode by controlCenter.darkModeEnabled.collectAsState()
  val flashlight by controlCenter.flashlightEnabled.collectAsState()
  val nowPlayingTitle by controlCenter.nowPlayingTitle.collectAsState()
  val nowPlayingArtist by controlCenter.nowPlayingArtist.collectAsState()
  val customToggles by controlCenter.customToggles.collectAsState()

  AnimatedVisibility(
  visible = isVisible,
  enter = slideInVertically(
  initialOffsetY = { it },
  animationSpec = tween(300)
  ),
  exit = slideOutVertically(
  targetOffsetY = { it },
  animationSpec = tween(300)
  )
  ) {
  ControlCenterContent(
  controlCenter = controlCenter,
  brightness = brightness,
  volume = volume,
  wifi = wifi,
  mobileData = mobileData,
  bluetooth = bluetooth,
  airplaneMode = airplaneMode,
  darkMode = darkMode,
  flashlight = flashlight,
  nowPlayingTitle = nowPlayingTitle,
  nowPlayingArtist = nowPlayingArtist,
  customToggles = customToggles,
  modifier = modifier,
  onDismiss = onDismiss
  )
  }
}

@Composable
private fun ControlCenterContent(
  controlCenter: ControlCenter,
  brightness: Float,
  volume: Float,
  wifi: Boolean,
  mobileData: Boolean,
  bluetooth: Boolean,
  airplaneMode: Boolean,
  darkMode: Boolean,
  flashlight: Boolean,
  nowPlayingTitle: String,
  nowPlayingArtist: String,
  customToggles: List<CustomToggle>,
  modifier: Modifier = Modifier,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()

  Column(
  modifier = modifier
  .fillMaxWidth()
  .padding(16.dp)
  .clip(RoundedCornerShape(24.dp))
  .background(
  color = Color(0x99000000), // Semi-transparent dark
  shape = RoundedCornerShape(24.dp)
  )
  .padding(16.dp)
  ) {

  // Now Playing Widget
  if (nowPlayingTitle.isNotEmpty()) {
  NowPlayingWidget(
  title = nowPlayingTitle,
  artist = nowPlayingArtist,
  modifier = Modifier.fillMaxWidth()
  )
  Spacer(modifier = Modifier.height(12.dp))
  }

  // Connectivity Pill
  ConnectivityPill(
  wifi = wifi,
  mobileData = mobileData,
  bluetooth = bluetooth,
  airplaneMode = airplaneMode,
  onWifiToggle = { controlCenter.toggleWifi() },
  onMobileDataToggle = { controlCenter.toggleMobileData() },
  onBluetoothToggle = { controlCenter.toggleBluetooth() },
  onAirplaneModeToggle = { controlCenter.toggleAirplaneMode() }
  )

  Spacer(modifier = Modifier.height(16.dp))

  // Vertical Capsule Sliders
  Column(
  modifier = Modifier.fillMaxWidth(),
  horizontalAlignment = Alignment.CenterHorizontally
  ) {
  // Brightness Slider
  VerticalCapsuleSlider(
  value = brightness,
  onValueChange = { controlCenter.setBrightness(it) },
  icon = Icons.Default.BrightnessHigh,
  label = "Brightness"
  )

  Spacer(modifier = Modifier.height(12.dp))

  // Volume Slider
  VerticalCapsuleSlider(
  value = volume,
  onValueChange = { controlCenter.setVolume(it) },
  icon = Icons.Default.VolumeUp,
  label = "Volume"
  )
  }

  Spacer(modifier = Modifier.height(16.dp))

  // Quick Toggles Grid
  LazyVerticalGrid(
  columns = GridCells.Fixed(4),
  horizontalArrangement = Arrangement.spacedBy(8.dp),
  verticalArrangement = Arrangement.spacedBy(8.dp),
  modifier = Modifier.fillMaxWidth()
  ) {
  items(
  listOf(
  ToggleItem("Flashlight", Icons.Default.FlashlightOn, flashlight, { controlCenter.toggleFlashlight() }),
  ToggleItem("Dark Mode", Icons.Default.DarkMode, darkMode, { controlCenter.toggleDarkMode() }),
  ToggleItem("Auto Rotate", Icons.Default.Autorenew, false, { /* toggle */ }),
  ToggleItem("Screen Record", Icons.Default.ScreenLockPortrait, false, { /* toggle */ })
  ) + customToggles.map { toggle ->
  ToggleItem(toggle.name, Icons.Default.Circle, toggle.isEnabled, { /* custom action */ })
  }
  ) { item ->
  ToggleButton(item, context)
  }
  }

  Spacer(modifier = Modifier.height(16.dp))

  // Dismiss area
  Box(
  modifier = Modifier
  .fillMaxWidth()
  .height(48.dp)
  .clickable { onDismiss() }
  .background(Color.Transparent)
  )
  }
}

@Composable
private fun NowPlayingWidget(
  title: String,
  artist: String,
  modifier: Modifier = Modifier
) {
  Row(
  modifier = modifier
  .fillMaxWidth()
  .clip(RoundedCornerShape(16.dp))
  .background(Color(0x33FFFFFF))
  .padding(12.dp),
  verticalAlignment = Alignment.CenterVertically
  ) {
  // Album art placeholder
  Box(
  modifier = Modifier
  .size(40.dp)
  .clip(CircleShape)
  .background(Color.Gray)
  )

  Spacer(modifier = Modifier.width(12.dp))

  Column {
  Text(
  text = title,
  fontWeight = FontWeight.Bold,
  color = Color.White,
  fontSize = 14.sp
  )
  Text(
  text = artist,
  color = Color.White.copy(alpha = 0.7f),
  fontSize = 12.sp
  )
  }

  Spacer(modifier = Modifier.weight(1f))

  // Play/Pause button
  IconButton(onClick = { /* toggle play/pause */ }) {
  Icon(
  imageVector = Icons.Default.PlayArrow,
  contentDescription = "Play",
  tint = Color.White
  )
  }
  }
}

@Composable
private fun ConnectivityPill(
  wifi: Boolean,
  mobileData: Boolean,
  bluetooth: Boolean,
  airplaneMode: Boolean,
  onWifiToggle: () -> Unit,
  onMobileDataToggle: () -> Unit,
  onBluetoothToggle: () -> Unit,
  onAirplaneModeToggle: () -> Unit
) {
  Row(
  modifier = Modifier
  .fillMaxWidth()
  .clip(RoundedCornerShape(24.dp))
  .background(Color(0x33FFFFFF))
  .padding(8.dp),
  horizontalArrangement = Arrangement.SpaceEvenly
  ) {
  ConnectivityPillButton(
  icon = Icons.Default.Wifi,
  isActive = wifi,
  onClick = onWifiToggle
  )
  ConnectivityPillButton(
  icon = Icons.Default.CellWifi,
  isActive = mobileData,
  onClick = onMobileDataToggle
  )
  ConnectivityPillButton(
  icon = Icons.Default.Bluetooth,
  isActive = bluetooth,
  onClick = onBluetoothToggle
  )
  ConnectivityPillButton(
  icon = Icons.Default.AirplanemodeActive,
  isActive = airplaneMode,
  onClick = onAirplaneModeToggle
  )
  }
}

@Composable
private fun ConnectivityPillButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  isActive: Boolean,
  onClick: () -> Unit
) {
  IconButton(
  onClick = onClick,
  modifier = Modifier.size(48.dp)
  ) {
  Icon(
  imageVector = icon,
  contentDescription = null,
  tint = if (isActive) Color.White else Color.White.copy(alpha = 0.5f),
  modifier = Modifier.size(24.dp)
  )
  }
}

@Composable
private fun VerticalCapsuleSlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String
) {
  var isDragging by remember { mutableStateOf(false) }

  Column(
  horizontalAlignment = Alignment.CenterHorizontally,
  modifier = Modifier.fillMaxWidth()
  ) {
  Text(
  text = label,
  color = Color.White.copy(alpha = 0.7f),
  fontSize = 12.sp,
  modifier = Modifier.padding(bottom = 8.dp)
  )

  Box(
  modifier = Modifier
  .fillMaxWidth()
  .height(200.dp)
  .clip(RoundedCornerShape(100.dp))
  .background(Color(0x33FFFFFF))
  .pointerInput(Unit) {
  detectVerticalDragGestures(
  onDragEnd = { isDragging = false },
  onVerticalDrag = { change, dragAmount ->
  isDragging = true
  val newValue = (value - dragAmount / 200f).coerceIn(0f, 1f)
  onValueChange(newValue)
  }
  )
  }
  ) {
  // Fill indicator
  Box(
  modifier = Modifier
  .fillMaxWidth()
  .fillMaxHeight(value)
  .align(Alignment.BottomCenter)
  .background(
  color = Color.White.copy(alpha = 0.3f),
  shape = RoundedCornerShape(100.dp)
  )
  )

  // Thumb
  if (isDragging) {
  Box(
  modifier = Modifier
  .size(40.dp)
  .align(Alignment.CenterVertically)
  .clip(CircleShape)
  .background(Color.White)
  )
  }
  }

  Text(
  text = "${(value * 100).toInt()}%",
  color = Color.White,
  fontSize = 14.sp,
  modifier = Modifier.padding(top = 8.dp)
  )
  }
}

private data class ToggleItem(
  val name: String,
  val icon: androidx.compose.ui.graphics.vector.ImageVector,
  val isActive: Boolean,
  val onClick: () -> Unit
)

@Composable
private fun ToggleButton(
  item: ToggleItem,
  context: Context
) {
  Column(
  horizontalAlignment = Alignment.CenterHorizontally,
  modifier = Modifier
  .size(64.dp)
  .clip(CircleShape)
  .background(
  color = if (item.isActive) Color.White.copy(alpha = 0.3f) else Color.Transparent,
  shape = CircleShape
  )
  .clickable { item.onClick() }
  .padding(8.dp)
  ) {
  Icon(
  imageVector = item.icon,
  contentDescription = item.name,
  tint = if (item.isActive) Color.White else Color.White.copy(alpha = 0.5f),
  modifier = Modifier.weight(1f)
  )
  }
}
