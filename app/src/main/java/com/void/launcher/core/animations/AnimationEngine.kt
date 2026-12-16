package com.void.launcher.core.animations

import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.void.launcher.core.animations.AnimationPreset.Companion.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Animation & Visual Effects Engine
 * Provides configurable animation presets, spring physics, and particle effects.
 */
class AnimationEngine {

  private val _presetFlow = MutableStateFlow(AnimationPreset.IOS_MORPH)
  val presetFlow: StateFlow<AnimationPreset> = _presetFlow.asStateFlow()

  private val _speedMultiplier = MutableStateFlow(1.0f)
  val speedMultiplier: StateFlow<Float> = _speedMultiplier.asStateFlow()

  private val _springStiffness = MutableStateFlow(100f)
  val springStiffness: StateFlow<Float> = _springStiffness.asStateFlow()

  private val _springDamping = MutableStateFlow(0.8f)
  val springDamping: StateFlow<Float> = _springDamping.asStateFlow()

  private val _customPresets = MutableStateFlow<List<AnimationPreset>>(emptyList())
  val customPresets: StateFlow<List<AnimationPreset>> = _customPresets.asStateFlow()

  /**
  * Apply animation speed multiplier to a duration in milliseconds.
  */
  fun applySpeedMultiplier(durationMs: Long): Long {
  val multiplier = _speedMultiplier.value
  return (durationMs / multiplier).toLong().coerceIn(50L, 2000L)
  }

  /**
  * Create a SpringSpec based on current stiffness and damping settings.
  */
  fun createSpringSpec(): SpringSpec<Float> {
  val stiffness = _springStiffness.value
  val damping = _springDamping.value
  return SpringSpec(
  stiffness = stiffness,
  dampingRatio = damping,
  visibilityThreshold = 0.01f
  )
  }

  /**
  * Save a custom animation preset.
  */
  fun saveCustomPreset(preset: AnimationPreset) {
  val current = _customPresets.value.toMutableList()
  current.add(preset)
  _customPresets.value = current
  }

  /**
  * Delete a custom animation preset by ID.
  */
  fun deleteCustomPreset(presetId: String) {
  _customPresets.value = _customPresets.value.filter { it.id != presetId }
  }

  /**
  * Set the active animation preset.
  */
  fun setPreset(preset: AnimationPreset) {
  _presetFlow.value = preset
  }

  /**
  * Set animation speed multiplier (0.3x to 2.0x).
  */
  fun setSpeedMultiplier(multiplier: Float) {
  _speedMultiplier.value = multiplier.coerceIn(0.3f, 2.0f)
  }

  /**
  * Set spring stiffness (50f to 500f).
  */
  fun setSpringStiffness(stiffness: Float) {
  _springStiffness.value = stiffness.coerceIn(50f, 500f)
  }

  /**
  * Set spring damping ratio (0.1 to 1.5).
  */
  fun setSpringDamping(damping: Float) {
  _springDamping.value = damping.coerceIn(0.1f, 1.5f)
  }
}

/**
 * Animation Preset representing a configurable animation style.
 */
data class AnimationPreset(
  val id: String,
  val name: String,
  val type: AnimationType,
  val category: AnimationCategory,
  val entryScale: Float = 1.0f,
  val exitScale: Float = 1.0f,
  val rotationAngle: Float = 0f,
  val alphaFade: Float = 1.0f,
  val directionalOffset: Offset = Offset.Zero,
  val particleEffect: ParticleEffect? = null,
  val bezierCurve: CubicBezier? = null,
  val isBuiltIn: Boolean = true
) {
  enum class AnimationType {
  IOS_MORPH, ZOOM_FADE, SLIDE_UP, FLIP, INSTANT,
  CUBE_3D, DEPTH_STACK, PARALLAX_SLIDE, CYLINDER, ACCORDION, CLASSIC
  }

  enum class AnimationCategory {
  APP_LAUNCH, APP_CLOSE, PAGE_TRANSITION, HOME_SWIPE
  }

  enum class ParticleEffect {
  NONE, GLASS_RIPPLE, NEON_GLOW_TRAIL, SPARKLE_BURST, MAGNETIC_PULL, PARALLAX_TILT
  }

  data class CubicBezier(
  val p1x: Float = 0.25f,
  val p1y: Float = 0.1f,
  val p2x: Float = 0.25f,
  val p2y: Float = 1.0f
  )

  companion object {
  // Built-in presets
  val IOS_MORPH = AnimationPreset(
  id = "ios_morph",
  name = "iOS 27 Morph",
  type = AnimationType.IOS_MORPH,
  category = AnimationCategory.APP_LAUNCH,
  entryScale = 0.8f,
  exitScale = 0.8f,
  alphaFade = 0.0f,
  isBuiltIn = true
  )

  val ZOOM_FADE = AnimationPreset(
  id = "zoom_fade",
  name = "Zoom Fade",
  type = AnimationType.ZOOM_FADE,
  category = AnimationCategory.APP_LAUNCH,
  entryScale = 0.5f,
  exitScale = 1.5f,
  alphaFade = 0.0f,
  isBuiltIn = true
  )

  val SLIDE_UP = AnimationPreset(
  id = "slide_up",
  name = "Slide Up",
  type = AnimationType.SLIDE_UP,
  category = AnimationCategory.APP_LAUNCH,
  directionalOffset = Offset(0f, 100f),
  alphaFade = 0.0f,
  isBuiltIn = true
  )

  val FLIP = AnimationPreset(
  id = "flip",
  name = "Flip",
  type = AnimationType.FLIP,
  category = AnimationCategory.APP_LAUNCH,
  rotationAngle = 180f,
  isBuiltIn = true
  )

  val INSTANT = AnimationPreset(
  id = "instant",
  name = "Instant",
  type = AnimationType.INSTANT,
  category = AnimationCategory.APP_LAUNCH,
  isBuiltIn = true
  )

  val CUBE_3D = AnimationPreset(
  id = "cube_3d",
  name = "Cube 3D",
  type = AnimationType.CUBE_3D,
  category = AnimationCategory.PAGE_TRANSITION,
  rotationAngle = 90f,
  isBuiltIn = true
  )

  val DEPTH_STACK = AnimationPreset(
  id = "depth_stack",
  name = "Depth Stack",
  type = AnimationType.DEPTH_STACK,
  category = AnimationCategory.PAGE_TRANSITION,
  entryScale = 0.9f,
  exitScale = 0.7f,
  isBuiltIn = true
  )

  val PARALLAX_SLIDE = AnimationPreset(
  id = "parallax_slide",
  name = "Parallax Slide",
  type = AnimationType.PARALLAX_SLIDE,
  category = AnimationCategory.PAGE_TRANSITION,
  directionalOffset = Offset(200f, 0f),
  entryScale = 0.95f,
  isBuiltIn = true
  )

  val CYLINDER = AnimationPreset(
  id = "cylinder",
  name = "Cylinder",
  type = AnimationType.CYLINDER,
  category = AnimationCategory.PAGE_TRANSITION,
  rotationAngle = 60f,
  isBuiltIn = true
  )

  val ACCORDION = AnimationPreset(
  id = "accordion",
  name = "Accordion",
  type = AnimationType.ACCORDION,
  category = AnimationCategory.PAGE_TRANSITION,
  directionalOffset = Offset(0f, 0f),
  entryScale = 1.0f,
  isBuiltIn = true
  )

  val CLASSIC = AnimationPreset(
  id = "classic",
  name = "Classic",
  type = AnimationType.CLASSIC,
  category = AnimationCategory.PAGE_TRANSITION,
  isBuiltIn = true
  )

  val ALL_BUILTIN = listOf(
  IOS_MORPH, ZOOM_FADE, SLIDE_UP, FLIP, INSTANT,
  CUBE_3D, DEPTH_STACK, PARALLAX_SLIDE, CYLINDER, ACCORDION, CLASSIC
  )
  }
}

/**
 * Particle effect configuration for visual effects on tap/swipe.
 */
data class ParticleEffectConfig(
  val type: AnimationPreset.ParticleEffect,
  val color: Color = Color.White,
  val intensity: Float = 1.0f,
  val radius: Float = 50f,
  val particleCount: Int = 20
)

/**
 * Composable animation state holder for Jetpack Compose.
 */
@Composable
fun rememberAnimationState(
  preset: AnimationPreset = AnimationPreset.IOS_MORPH,
  speedMultiplier: Float = 1.0f,
  springStiffness: Float = 100f,
  springDamping: Float = 0.8f
): AnimationState {
  val springSpec = remember(springStiffness, springDamping) {
  SpringSpec<Float>(
  stiffness = springStiffness,
  dampingRatio = springDamping,
  visibilityThreshold = 0.01f
  )
  }

  val duration = remember(preset) {
  when (preset.type) {
  AnimationPreset.AnimationType.IOS_MORPH -> 400L
  AnimationPreset.AnimationType.ZOOM_FADE -> 350L
  AnimationPreset.AnimationType.SLIDE_UP -> 300L
  AnimationPreset.AnimationType.FLIP -> 500L
  AnimationPreset.AnimationType.INSTANT -> 0L
  AnimationPreset.AnimationType.CUBE_3D -> 400L
  AnimationPreset.AnimationType.DEPTH_STACK -> 350L
  AnimationPreset.AnimationType.PARALLAX_SLIDE -> 300L
  AnimationPreset.AnimationType.CYLINDER -> 400L
  AnimationPreset.AnimationType.ACCORDION -> 300L
  AnimationPreset.AnimationType.CLASSIC -> 250L
  }
  }

  val adjustedDuration = (duration / speedMultiplier).toLong().coerceIn(50L, 2000L)

  return remember(preset, adjustedDuration, springSpec) {
  AnimationState(
  preset = preset,
  duration = adjustedDuration,
  springSpec = springSpec
  )
  }
}

/**
 * Animation state that holds all parameters for a single animation.
 */
data class AnimationState(
  val preset: AnimationPreset,
  val duration: Long,
  val springSpec: SpringSpec<Float>
) {
  fun getEntryAnimation(): Animatable<Float, AnimationVector1D> {
  return when (preset.type) {
  AnimationPreset.AnimationType.IOS_MORPH -> Animatable(preset.entryScale)
  AnimationPreset.AnimationType.ZOOM_FADE -> Animatable(preset.entryScale)
  AnimationPreset.AnimationType.SLIDE_UP -> Animatable(preset.directionalOffset.y)
  AnimationPreset.AnimationType.FLIP -> Animatable(preset.rotationAngle)
  AnimationPreset.AnimationType.INSTANT -> Animatable(1f)
  AnimationPreset.AnimationType.CUBE_3D -> Animatable(preset.rotationAngle)
  AnimationPreset.AnimationType.DEPTH_STACK -> Animatable(preset.entryScale)
  AnimationPreset.AnimationType.PARALLAX_SLIDE -> Animatable(preset.directionalOffset.x)
  AnimationPreset.AnimationType.CYLINDER -> Animatable(preset.rotationAngle)
  AnimationPreset.AnimationType.ACCORDION -> Animatable(1f)
  AnimationPreset.AnimationType.CLASSIC -> Animatable(1f)
  }
  }
}
