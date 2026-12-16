package com.void.launcher.core.editmode

import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Manages the Jiggle Edit Mode (VoidLauncher / iOS style).
 * Long-press empty space to enter jiggle mode with Cancel/Done top bar.
 */
class JiggleEditMode {

  private val _isEditMode = MutableStateFlow(false)
  val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

  private val _editModeType = MutableStateFlow(EditModeType.IDLE)
  val editModeType: StateFlow<EditModeType> = _editModeType.asStateFlow()

  private val _pendingChanges = MutableStateFlow<List<AppGridItem>>(emptyList())
  val pendingChanges: StateFlow<List<AppGridItem>> = _pendingChanges.asStateFlow()

  private val _draggingItem = MutableStateFlow<AppGridItem?>(null)
  val draggingItem: StateFlow<AppGridItem?> = _draggingItem.asStateFlow()

  private val _dragOffset = MutableStateFlow(Offset.Zero)
  val dragOffset: StateFlow<Offset> = _dragOffset.asStateFlow()

  private val _wobbleItems = mutableSetOf<String>()
  val wobbleItems: Set<String> = _wobbleItems

  private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

  /**
  * Enter jiggle edit mode.
  */
  fun enterEditMode() {
  _isEditMode.value = true
  _editModeType.value = EditModeType.EDITING
  // Copy current grid state for pending changes
  }

  /**
  * Exit edit mode and discard all changes (Cancel).
  */
  fun cancelEditMode() {
  _isEditMode.value = false
  _editModeType.value = EditModeType.IDLE
  _pendingChanges.value = emptyList()
  _draggingItem.value = null
  _dragOffset.value = Offset.Zero
  _wobbleItems.clear()
  }

  /**
  * Exit edit mode and save all changes (Done).
  */
  fun saveEditMode() {
  _isEditMode.value = false
  _editModeType.value = EditModeType.IDLE
  // Save pending changes to persistent storage
  _pendingChanges.value = emptyList()
  _draggingItem.value = null
  _dragOffset.value = Offset.Zero
  _wobbleItems.clear()
  }

  /**
  * Start dragging an icon.
  */
  fun startDrag(item: AppGridItem) {
  if (!_isEditMode.value) return
  _draggingItem.value = item
  _wobbleItems.add(item.id)
  }

  /**
  * Update drag offset.
  */
  fun updateDragOffset(offset: Offset) {
  _dragOffset.value = offset
  }

  /**
  * End dragging and snap to nearest grid position.
  */
  fun endDrag() {
  _draggingItem.value = null
  _dragOffset.value = Offset.Zero
  // Calculate new grid position based on final offset
  }

  /**
  * Remove an app from the grid (Uninstall / Remove).
  */
  fun removeApp(packageName: String) {
  // Trigger uninstall intent
  // _pendingChanges.value = _pendingChanges.value.filter { it.packageName != packageName }
  }

  /**
  * Check if a specific item is being dragged.
  */
  fun isDragging(itemId: String): Boolean {
  return _draggingItem.value?.id == itemId
  }

  /**
  * Get the wobble animation value for a specific item.
  */
  fun getWobbleAnimation(itemId: String): Float {
  if (!_wobbleItems.contains(itemId)) return 0f
  // Return a sine wave value for wobble effect
  return sin(System.currentTimeMillis().toFloat() / 200f) * 3f
  }

  /**
  * Check if edit mode is active.
  */
  fun isActive(): Boolean {
  return _isEditMode.value
  }
}

/**
 * Represents an app icon on the home screen grid.
 */
data class AppGridItem(
  val id: String,
  val packageName: String,
  val componentName: String,
  val appName: String,
  val iconResId: Int = 0,
  val customIconUri: String? = null,
  val label: String,
  val gridRow: Int,
  val gridCol: Int,
  val isSystemApp: Boolean = false,
  val diyIconPreset: DiyIconPreset? = null
)

/**
 * DIY Icon Preset saved by the user.
 */
data class DiyIconPreset(
  val id: String,
  val imageUri: String,
  val maskType: MaskType = MaskType.SQUIRCLE,
  val cornerRadius: Float = 20f,
  val iconScale: Float = 1.0f,
  val backgroundColor: String? = null,
  val labelVisible: Boolean = true
)

/**
 * Icon mask types for DIY icons.
 */
enum class MaskType {
  SQUIRCLE, CIRCLE, ROUNDED_SQUARE, TEARDROP, NONE
}

/**
 * Edit mode state types.
 */
enum class EditModeType {
  IDLE, EDITING, DRAGGING, UNINSTALL_CONFIRM
}

/**
 * Composable state holder for Jiggle Mode animations.
 */
@Composable
fun rememberJiggleState(isEditMode: Boolean): JiggleAnimationState {
  val wobble by animateFloatAsState(
  targetValue = if (isEditMode) 1f else 0f,
  animationSpec = tween(durationMillis = 300, easing = EaseOutCubic),
  label = "wobble"
  )

  return remember(isEditMode) {
  JiggleAnimationState(wobble = wobble)
  }
}

/**
 * Animation state for jiggle mode.
 */
data class JiggleAnimationState(
  val wobble: Float
) {
  /**
  * Returns the offset for wobble animation.
  */
  fun getWobbleOffset(time: Long): IntOffset {
  if (wobble <= 0f) return IntOffset(0, 0)
  val angle = time.toFloat() / 150f
  return IntOffset(
  (sin(angle) * 2f * wobble).toInt(),
  (cos(angle * 0.7f) * 1f * wobble).toInt()
  )
  }
}

/**
 * Top bar composable for Jiggle Edit Mode with Cancel/Done buttons.
 */
@Composable
fun EditModeTopBar(
  isEditMode: Boolean,
  onCancel: () -> Unit,
  onDone: () -> Unit,
  modifier: Modifier = Modifier
) {
  AnimatedVisibility(
  visible = isEditMode,
  enter = slideInVertically { -it } + fadeIn(),
  exit = slideOutVertically { -it } + fadeOut()
  ) {
  Row(
  modifier = modifier
  .fillMaxWidth()
  .padding(horizontal = 16.dp, vertical = 8.dp),
  horizontalArrangement = Arrangement.SpaceBetween,
  verticalAlignment = Alignment.CenterVertically
  ) {
  TextButton(onClick = onCancel) {
  Text("Cancel", color = MaterialTheme.colorScheme.error)
  }

  Spacer(modifier = Modifier.weight(1f))

  Text(
  text = "Edit Home Screen",
  fontWeight = FontWeight.Medium,
  color = MaterialTheme.colorScheme.onSurface
  )

  Spacer(modifier = Modifier.weight(1f))

  Button(onClick = onDone) {
  Text("Done")
  }
  }
  }
}
