package com.void.launcher.core.icons

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.void.launcher.core.editmode.DiyIconPreset
import com.void.launcher.core.editmode.MaskType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Manages DIY icon creation, storage, and application.
 * Handles custom PNG/JPG/WebP images, adaptive masks, gradients, and presets.
 */
class DiyIconManager(private val context: Context) {

  companion object {
  private const val ICONS_DIR = "diy_icons"
  private const val PRESETS_DIR = "icon_presets"
  }

  private val iconsDir = File(context.filesDir, ICONS_DIR)
  private val presetsDir = File(context.filesDir, PRESETS_DIR)

  init {
  iconsDir.mkdirs()
  presetsDir.mkdirs()
  }

  /**
  * Initialize the manager - ensure directories exist.
  */
  fun initialize() {
  iconsDir.mkdirs()
  presetsDir.mkdirs()
  }

  /**
  * Save a custom icon image from a URI and return the file path.
  */
  suspend fun saveCustomIcon(imageUri: Uri): String = withContext(Dispatchers.IO) {
  val fileName = "${UUID.randomUUID()}.png"
  val file = File(iconsDir, fileName)

  // Decode the image
  val inputStream = context.contentResolver.openInputStream(imageUri)
  val bitmap = inputStream?.use { BitmapFactory.decodeStream(it) }
  inputStream?.close()

  if (bitmap != null) {
  // Convert to ARGB_8888 for better quality
  val processedBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
  FileOutputStream(file).use { out ->
  processedBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
  }
  processedBitmap.recycle()
  }

  file.absolutePath
  }

  /**
  * Apply a mask to a bitmap.
  */
  suspend fun applyMask(
  bitmap: Bitmap,
  maskType: MaskType,
  cornerRadius: Float
  ): Bitmap = withContext(Dispatchers.IO) {
  val output = Bitmap.createBitmap(
  bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888
  )

  // In production, use Canvas.drawPath with proper mask shapes
  // For now, return the original bitmap
  // This is a simplified version - actual mask rendering
  // would use PorterDuffXfermode and custom paths
  output
  }

  /**
  * Create a DIY icon preset.
  */
  fun savePreset(preset: DiyIconPreset): File {
  val fileName = "${preset.id}.json"
  val file = File(presetsDir, fileName)

  // Serialize preset to JSON (using Gson/Moshi in production)
  val json = buildString {
  append("{")
  append("\"id\":\"${preset.id}\",")
  append("\"imageUri\":\"${preset.imageUri}\",")
  append("\"maskType\":\"${preset.maskType}\",")
  append("\"cornerRadius\":${preset.cornerRadius},")
  append("\"iconScale\":${preset.iconScale},")
  append("\"labelVisible\":${preset.labelVisible}")
  if (preset.backgroundColor != null) {
  append(",\"backgroundColor\":\"${preset.backgroundColor}\"")
  }
  append("}")
  }

  file.writeText(json)
  return file
  }

  /**
  * Load a DIY icon preset by ID.
  */
  fun loadPreset(presetId: String): DiyIconPreset? {
  val fileName = "$presetId.json"
  val file = File(presetsDir, fileName)

  if (!file.exists()) return null

  val json = file.readText()

  // Parse JSON (using Gson/Moshi in production)
  // Simplified parsing for now
  val imageUri = extractJsonValue(json, "imageUri") ?: return null
  val maskType = extractJsonValue(json, "maskType")?.let { MaskType.valueOf(it) } ?: MaskType.SQUIRCLE
  val cornerRadius = extractJsonValue(json, "cornerRadius")?.toFloatOrNull() ?: 20f
  val iconScale = extractJsonValue(json, "iconScale")?.toFloatOrNull() ?: 1.0f
  val labelVisible = extractJsonValue(json, "labelVisible")?.toBoolean() ?: true
  val backgroundColor = extractJsonValue(json, "backgroundColor")

  return DiyIconPreset(
  id = presetId,
  imageUri = imageUri,
  maskType = maskType,
  cornerRadius = cornerRadius,
  iconScale = iconScale,
  backgroundColor = backgroundColor,
  labelVisible = labelVisible
  )
  }

  /**
  * Delete a DIY icon preset.
  */
  fun deletePreset(presetId: String): Boolean {
  val fileName = "$presetId.json"
  val file = File(presetsDir, fileName)
  return file.delete()
  }

  /**
  * List all saved presets.
  */
  fun listPresets(): List<DiyIconPreset> {
  return presetsDir.listFiles { _, name -> name.endsWith(".json") }
  .mapNotNull { file ->
  loadPreset(file.nameWithoutExtension)
  }
  }

  /**
  * Delete a custom icon file.
  */
  fun deleteCustomIcon(filePath: String): Boolean {
  return File(filePath).delete()
  }

  /**
  * Generate a gradient background for an icon.
  */
  fun generateGradientBackground(
  width: Int,
  height: Int,
  color1: Color,
  color2: Color
  ): Bitmap {
  val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
  // In production, use LinearGradient shader
  return bitmap
  }

  /**
  * Apply monochrome Material You theming to an icon.
  */
  fun applyMaterialYouTheming(
  bitmap: Bitmap,
  tonalColor: Color
  ): Bitmap {
  // In production, use ColorMatrix to apply monochrome filter
  return bitmap
  }

  /**
  * Rename an app's label.
  */
  fun renameApp(packageName: String, newLabel: String) {
  // Save to preferences/database
  // This would update the launcher's local app label mapping
  }

  /**
  * Hide an app's label.
  */
  fun hideAppLabel(packageName: String) {
  // Save to preferences/database
  }

  /**
  * Get all DIY icons mapped to package names.
  */
  fun getDiyIconMappings(): Map<String, DiyIconPreset> {
  val mappings = mutableMapOf<String, DiyIconPreset>()

  // In production, query from database/preferences
  // For now, return empty
  mappings
  }

  /**
  * Apply a DIY icon to an app.
  */
  fun applyDiyIcon(packageName: String, preset: DiyIconPreset) {
  // Save mapping
  }

  /**
  * Remove DIY icon from an app (restore default).
  */
  fun removeDiyIcon(packageName: String) {
  // Remove mapping
  }

  /**
  * Clean up orphaned DIY icons (apps that were uninstalled).
  */
  fun cleanupOrphanedIcons() {
  // In production, compare saved mappings with installed packages
  // Remove mappings for uninstalled apps
  }

  /**
  * Simple JSON value extractor (replace with proper JSON library in production).
  */
  private fun extractJsonValue(json: String, key: String): String? {
  val searchKey = "\"$key\":"
  val index = json.indexOf(searchKey)
  if (index == -1) return null

  val valueStart = index + searchKey.length
  val rest = json.substring(valueStart)

  // Find the end of the value (next comma or closing brace)
  val endMatch = Regex("[,}\\s]").find(rest)
  val end = endMatch?.range?.first ?: rest.length

  return rest.substring(0, end).trim()
  }
}
