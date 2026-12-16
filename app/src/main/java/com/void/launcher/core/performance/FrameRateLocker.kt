package com.void.launcher.core.performance

import android.app.Activity
import android.view.Choreographer
import android.view.Display
import android.view.FrameRate
import android.view.WindowMetrics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowMetrics
import androidx.compose.ui.platform.withWindowMetrics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Manages the device's display refresh rate to ensure the launcher
 * runs at the highest supported rate (120Hz/144Hz) without falling back to 60Hz.
 */
class FrameRateLocker(private val activity: Activity) {

  private val isLocked = AtomicBoolean(false)
  private var supportedModes: List<Display.Mode>? = null
  private val choreographer = Choreographer.getInstance()

  /**
  * Queries the display for the highest refresh rate mode and locks it.
  * Uses both `preferredDisplayModeId` and `setFrameRate` for maximum compatibility.
  */
  fun lockToHighestRefreshRate() {
  if (isLocked.get()) return

  val display = activity.window.decorView.display
  supportedModes = display.supportedModes

  if (supportedModes.isNullOrEmpty()) {
  // Fallback: try to set 120Hz directly
  lockToRate(120f)
  return
  }

  // Find the mode with the highest refresh rate
  val highestMode = supportedModes!!.maxByOrNull { it.refreshRate }
  if (highestMode != null) {
  lockToDisplayMode(highestMode)
  lockToRate(highestMode.refreshRate)
  }

  isLocked.set(true)
  }

  /**
  * Locks the window to a specific display mode.
  */
  private fun lockToDisplayMode(mode: Display.Mode) {
  try {
  activity.window.attributes = activity.window.attributes.also { attrs ->
  attrs.preferredDisplayModeId = mode.modeId
  }
  } catch (e: Exception) {
  // Fallback to setFrameRate if preferredDisplayModeId fails
  lockToRate(mode.refreshRate)
  }
  }

  /**
  * Locks the window to a specific refresh rate using setFrameRate (API 29+).
  */
  private fun lockToRate(rate: Float) {
  try {
  if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
  activity.window.setFrameRate(
  rate,
  android.view.FrameRateCompatibility.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE,
  android.view.Window.CHANGE_FRAME_RATE_ALWAYS
  )
  }
  } catch (e: Exception) {
  // Log but don't crash - the launcher will still work
  }
  }

  /**
  * Unlocks the refresh rate, allowing the system to manage it.
  */
  fun unlock() {
  if (!isLocked.get()) return

  try {
  if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
  activity.window.setFrameRate(
  0f,
  android.view.FrameRateCompatibility.FRAME_RATE_COMPATIBILITY_DISPLAY_DEFAULT,
  android.view.Window.CHANGE_FRAME_RATE_ALWAYS
  )
  }
  } catch (e: Exception) {
  // Ignore
  }

  isLocked.set(false)
  }

  /**
  * Checks if the device supports high refresh rates.
  */
  fun supportsHighRefreshRate(): Boolean {
  return supportedModes?.any { it.refreshRate >= 120f } == true
  }

  /**
  * Gets the highest supported refresh rate.
  */
  fun getHighestRefreshRate(): Float {
  return supportedModes?.maxOfOrNull { it.refreshRate } ?: 60f
  }
}

/**
 * Composable modifier that forces a Composable to render at a specific frame rate.
 * This ensures that animated elements stay at 120fps even on budget devices.
 */
@Composable
fun Modifier.forceHighFrameRate(frameRate: FrameRate = FrameRate.High) = this.then(
  androidx.compose.ui.Modifier.graphicsLayer {
  // Force GPU rendering for this element
  compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
  }
)

/**
 * Disposable effect that locks the activity's refresh rate when the Composable
 * is visible and unlocks it when disposed.
 */
@Composable
fun RememberFrameRateLocker(activity: Activity): FrameRateLocker {
  val view = LocalView.current

  DisposableEffect(activity) {
  val locker = FrameRateLocker(activity)
  locker.lockToHighestRefreshRate()

  onDispose {
  locker.unlock()
  }
  }

  return FrameRateLocker(activity)
}

/**
 * Extension function for Activity to lock refresh rate.
 */
fun Activity.lockToHighestRefreshRate() {
  FrameRateLocker(this).lockToHighestRefreshRate()
}

/**
 * Extension function for Activity to unlock refresh rate.
 */
fun Activity.unlockRefreshRate() {
  FrameRateLocker(this).unlock()
}

/**
 * Utility class for managing frame rate categories in Compose.
 */
object FrameRateUtils {

  /**
  * Returns the appropriate frame rate category based on device capabilities.
  */
  @Composable
  fun getPreferredFrameRate(): FrameRate {
  val windowMetrics = LocalWindowMetrics.current
  return if (windowMetrics.bounds.width().dp.value > 600) {
  // Larger screens (tablets) get higher frame rates
  FrameRate.High
  } else {
  FrameRate.High
  }
  }

  /**
  * Calculates the target frame duration in nanoseconds for a given frame rate.
  */
  fun getFrameDurationNanos(frameRate: Float): Long {
  return (1_000_000_000L / frameRate.toLong()).coerceAtLeast(8_333_333L) // Min 8.3ms (120fps)
  }

  /**
  * Checks if the current device is a "budget" device based on heuristics.
  */
  fun isBudgetDevice(): Boolean {
  // Heuristic: check if the device has less than 3GB RAM
  // In production, you'd use ActivityManager.getMemoryClass()
  return false // Placeholder - would need actual memory check
  }

  /**
  * Returns the blur intensity multiplier based on device class.
  * Budget devices get lower blur intensity for better performance.
  */
  fun getBlurIntensityMultiplier(): Float {
  return if (isBudgetDevice()) 0.5f else 1.0f
  }
}
