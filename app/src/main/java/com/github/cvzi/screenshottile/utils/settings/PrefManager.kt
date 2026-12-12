package com.github.cvzi.screenshottile.utils.settings

import android.content.Context
import android.content.res.Resources
import android.graphics.Point
import android.graphics.Rect
import android.net.Uri
import android.util.Log
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.preference.PreferenceManager
import com.github.cvzi.screenshottile.PackageNameFilterMode
import com.github.cvzi.screenshottile.R
import com.github.cvzi.screenshottile.utils.Sound.Companion.defaultAudioSink
import com.github.cvzi.screenshottile.utils.adapters.FileNameSuggestion
import com.github.cvzi.screenshottile.utils.adapters.RecentFolder
import java.io.File
import java.util.Date

/**
 * Created by ipcjs on 2017/8/17.
 * Changes by cuzi (cuzi@openmail.cc)
 */

class PrefManager(private val context: Context) {
    companion object {
        const val TAG = "PrefManager.kt"
        const val POST_ACTION_SAVE_TO_STORAGE = "saveToStorage"
        const val POST_ACTION_SHOW_TOAST = "showToast"
        const val POST_ACTION_SHOW_NOTIFICATION = "showNotification"
        const val POST_ACTION_PLAY_TONE = "playTone"
        const val POST_ACTION_OPEN_IN_POST = "openInPost"
        const val POST_ACTION_OPEN_IN_POST_CROP = "openInPostCrop"
        const val POST_ACTION_OPEN_IN_PHOTO_EDITOR = "openInPhotoEditor"
        const val POST_ACTION_OPEN_IN_EXTERNAL_EDITOR = "openInExternalEditor"
        const val POST_ACTION_OPEN_IN_EXTERNAL_VIEWER = "openInExternalViewer"
        const val POST_ACTION_OPEN_SHARE = "openShare"
        const val POST_ACTION_COPY_TO_CLIPBOARD = "copyToClipboard"
        val POST_ACTIONS = arrayOf(
            POST_ACTION_SAVE_TO_STORAGE,
            POST_ACTION_SHOW_TOAST,
            POST_ACTION_SHOW_NOTIFICATION,
            POST_ACTION_PLAY_TONE,
            POST_ACTION_COPY_TO_CLIPBOARD,
            // The following are exclusive in the sense that only the first selected will be run
            POST_ACTION_OPEN_IN_POST,
            POST_ACTION_OPEN_IN_POST_CROP,
            POST_ACTION_OPEN_IN_PHOTO_EDITOR,
            POST_ACTION_OPEN_IN_EXTERNAL_EDITOR,
            POST_ACTION_OPEN_IN_EXTERNAL_VIEWER,
            POST_ACTION_OPEN_SHARE
        )

        const val POST_ACTIONS_DEFAULT = "saveToStorage,showToast,showNotification"
        const val HISTORY_DELIMITER = "~///////~"
        const val HISTORY_ITEM_DELIMITER = "~////~"
    }

    private val pref = PreferenceManager.getDefaultSharedPreferences(context)

    init {
        migrateAutoCropPreferences()
    }

    private fun migrateAutoCropPreferences() {
        val migrationKey = "auto_crop_orientation_migrated"
        if (pref.getBoolean(migrationKey, false)) return

        val oldEnabledKey = context.getString(R.string.pref_key_auto_crop_enabled)
        val oldMargins = listOf(
            R.string.pref_key_auto_crop_left,
            R.string.pref_key_auto_crop_top,
            R.string.pref_key_auto_crop_right,
            R.string.pref_key_auto_crop_bottom
        )
        val newMargins = listOf(
            listOf(
                R.string.pref_key_auto_crop_portrait_left,
                R.string.pref_key_auto_crop_portrait_top,
                R.string.pref_key_auto_crop_portrait_right,
                R.string.pref_key_auto_crop_portrait_bottom
            ),
            listOf(
                R.string.pref_key_auto_crop_landscape_left,
                R.string.pref_key_auto_crop_landscape_top,
                R.string.pref_key_auto_crop_landscape_right,
                R.string.pref_key_auto_crop_landscape_bottom
            )
        )
        pref.edit(commit = true) {
            for (newEnabledRes in listOf(
                R.string.pref_key_auto_crop_portrait_enabled,
                R.string.pref_key_auto_crop_landscape_enabled
            )) {
                val newKey = context.getString(newEnabledRes)
                if (!pref.contains(newKey)) {
                    putBoolean(newKey, pref.getBoolean(oldEnabledKey, false))
                }
            }
            for (newMarginKeys in newMargins) {
                for ((oldRes, newRes) in oldMargins.zip(newMarginKeys)) {
                    val newKey = context.getString(newRes)
                    if (!pref.contains(newKey)) {
                        putString(newKey, pref.getString(context.getString(oldRes), "0"))
                    }
                }
            }
            putBoolean(migrationKey, true)
        }
    }

    private fun getCropMargin(key: Int): Int =
        pref.getString(context.getString(key), "0")?.toIntOrNull() ?: 0

    private fun setCropMargin(key: Int, value: Int) = pref.edit {
        putString(context.getString(key), value.toString())
    }

    private fun getBooleanRes(resId: Int, default: Boolean): Boolean {
        return try {
            context.resources.getBoolean(resId)
        } catch (e: Resources.NotFoundException) {
            default
        }
    }

    var delay: Int
        get() = pref.getString(
            context.getString(R.string.pref_key_delay),
            context.getString(R.string.setting_delay_value_default)
        )?.filter {
            it.isDigit()
        }?.toIntOrNull() ?: 0
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_delay),
                value.toString()
            )
        }

    var showCountDown: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_show_count_down), true)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_show_count_down),
                value
            )
        }

    var tapToCancelCountDown: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_cancel_count_down), true)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_cancel_count_down),
                value
            )
        }


    var tileLongPressAction: String
        get() = pref.getString(
            context.getString(R.string.pref_key_tile_long_press_action),
            context.getString(R.string.setting_tile_action_value_screenshot)
        ) ?: context.getString(R.string.setting_tile_action_value_options)
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_tile_long_press_action),
                value
            )
        }

    var useNative: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_use_native), false)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_use_native),
                value
            )
        }

    var useSystemDefaults: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_use_system_defaults), true)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_use_system_defaults),
                value
            )
        }

    var floatingButton: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_floating_button), false)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_floating_button),
                value
            )
        }

    var hideApp: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_hide_app), false)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_hide_app),
                value
            )
        }

    var fileFormat: String
        get() = pref.getString(
            context.getString(R.string.pref_key_file_format),
            context.getString(R.string.setting_file_format_value_default)
        ) ?: context.getString(R.string.setting_file_format_value_default)
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_file_format),
                value
            )
        }

    var formatQuality: Int
        get() = (pref.getString(context.getString(R.string.pref_key_format_quality), "-1")
            ?.toIntOrNull() ?: -1).coerceIn(-1, 100)
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_format_quality),
                value.coerceIn(-1, 100).toString()
            )
        }

    var broadcastSecret: String
        get() = pref.getString(
            context.getString(R.string.pref_key_broadcast_secret),
            context.getString(R.string.setting_broadcast_secret_value_default)
        ) ?: context.getString(R.string.setting_broadcast_secret_value_default)
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_broadcast_secret),
                if (value.trim().isEmpty()) {
                    context.getString(R.string.setting_broadcast_secret_value_default)
                } else {
                    value
                }
            )
        }

    var screenshotDirectory: String?
        get() {
            val defaultValue = context.getString(R.string.setting_storage_directory_value_default)
            val value = pref.getString(
                context.getString(R.string.pref_key_storage_directory),
                null
            )
            return if (value != defaultValue) {
                value
            } else {
                null
            }
        }
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_storage_directory),
                if (value.isNullOrBlank()) {
                    context.getString(R.string.setting_storage_directory_value_default)
                } else {
                    value
                }
            )
        }

    var fileNamePattern: String
        get() {
            val defaultValue = context.getString(R.string.setting_file_name_pattern_value_default)
            val value = pref.getString(
                context.getString(R.string.pref_key_file_name_pattern),
                defaultValue
            )
            return if (value.isNullOrBlank()) {
                this.fileNamePattern = defaultValue
                defaultValue
            } else {
                value
            }
        }
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_file_name_pattern),
                value.ifBlank {
                    context.getString(R.string.setting_file_name_pattern_value_default)
                }
            )
        }

    var screenshotCount: Int
        get() = pref.getString(
            context.getString(R.string.pref_key_screenshot_count),
            "0"
        )?.toIntOrNull() ?: 0
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_screenshot_count),
                value.toString()
            )
        }

    var returnIfAccessibilityServiceEnabled: String?
        get() = pref.getString(
            context.getString(R.string.pref_key_return_if_accessibility),
            null
        )
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_return_if_accessibility),
                value
            )
        }

    var returnIfVoiceInteractionServiceEnabled: String?
        get() = pref.getString(
            context.getString(R.string.pref_key_return_if_voice_interaction),
            null
        )
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_return_if_voice_interaction),
                value
            )
        }

    var floatingButtonHideAfter: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_floating_button_hide_after),
            false
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_floating_button_hide_after),
                value
            )
        }

    var floatingButtonShowClose: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_floating_button_show_close),
            false
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_floating_button_show_close),
                value
            )
        }

    var floatingButtonShowSettingsAfterMove: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_floating_button_show_settings_after_move),
            true
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_floating_button_show_settings_after_move),
                value
            )
        }

    var floatingButtonSnapToNotch: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_floating_button_snap_to_notch),
            false
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_floating_button_snap_to_notch),
                value
            )
        }

    var floatingButtonRequestScaleToNotch: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_floating_button_request_scale_to_notch),
            false
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_floating_button_request_scale_to_notch),
                value
            )
        }

    var floatingButtonCloseEmoji: String
        get() = pref.getString(
            context.getString(R.string.pref_key_floating_button_close_emoji),
            context.getString(R.string.close_buttons_default)
        ) ?: context.getString(R.string.close_buttons_default)
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_floating_button_close_emoji),
                value
            )
        }

    var floatingButtonScale: Int
        get() {
            val d = pref.getString(
                context.getString(R.string.pref_key_floating_button_scale),
                context.getString(R.string.setting_floating_button_scale_default)
            )?.filter {
                it.isDigit()
            }?.toIntOrNull() ?: 200
            return if (d > 0) d else 200
        }
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_floating_button_scale),
                value.toString()
            )
        }

    var floatingButtonAlpha: Float
        get() {
            val s = pref.getString(
                context.getString(R.string.pref_key_floating_button_alpha),
                context.getString(R.string.pref_floating_button_alpha_default)
            )?.replaceFirst(',', '.')?.filter {
                it.isDigit() || it == '.'
            }
            val f = s?.toFloatOrNull() ?: 1f
            return f.coerceIn(0f, 1f)
        }
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_floating_button_alpha),
                value.coerceIn(0f, 1f).toString()
            )
        }

    /**
     * Default to 50,150,1 to avoid having the floating button
     * stuck on the camera notch when it is added the first time
     * Data format: x1,y1,orientation1;x2,y2,orientation2;...
     * if the requested orientation is not available,
     * another pair is used or a default value
     */
    fun getFloatingButtonPositions(): MutableMap<Int, Point> {
        val positionsStr =
            pref.getString(context.getString(R.string.pref_key_floating_button_position), "") ?: ""
        val positionsParts = positionsStr.split(";")
        val resultMap = mutableMapOf<Int, Point>()
        for (positionStr in positionsParts) {
            if (positionStr.isBlank()) {
                continue
            }
            val parts = positionStr.split(",")
            when (parts.size) {
                2 -> {
                    // for backwards compatibility
                    val x = parts[0].toIntOrNull() ?: 50
                    val y = parts[1].toIntOrNull() ?: 150
                    resultMap[1] = Point(x, y)
                }

                3 -> {
                    val x = parts[0].toIntOrNull() ?: 50
                    val y = parts[1].toIntOrNull() ?: 150
                    val orientation = parts[2].toIntOrNull() ?: 1
                    resultMap[orientation] = Point(x, y)
                }

                else -> {
                    Log.e(TAG, "getFloatingButtonPositions parts.size != 3")
                }
            }
        }

        return resultMap
    }

    fun getFloatingButtonPosition(orientation: Int): Point {
        val map = getFloatingButtonPositions()
        return map[orientation] ?: if (map.isNotEmpty())
            map.values.first()
        else
            Point(50, 150)
    }

    fun setFloatingButtonPosition(point: Point, orientation: Int) {
        val map = getFloatingButtonPositions()
        map[orientation] = point
        val dataStr = map.map { "${it.value.x},${it.value.y},${it.key}" }.joinToString(";")
        pref.edit {
            putString(
                context.getString(R.string.pref_key_floating_button_position),
                dataStr
            )
        }
    }

    var floatingButtonShutter: Int
        get() = pref.getString(
            context.getString(R.string.pref_key_floating_button_shutter),
            "0"
        )?.filter {
            it.isDigit()
        }?.toIntOrNull() ?: 0
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_floating_button_shutter),
                value.toString()
            )
        }

    var floatingButtonDelay: Int
        get() = pref.getString(
            context.getString(R.string.pref_key_floating_button_delay),
            context.getString(R.string.setting_delay_value_default)
        )?.filter {
            it.isDigit()
        }?.toIntOrNull() ?: 0
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_floating_button_delay),
                value.toString()
            )
        }

    var floatingButtonAction: String
        get() = pref.getString(
            context.getString(R.string.pref_key_floating_action),
            context.getString(R.string.setting_floating_action_value_screenshot)
        ) ?: context.getString(R.string.setting_floating_action_value_screenshot)
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_floating_action),
                value
            )
        }

    var floatingButtonTapType: Int
        get() = pref.getInt(
            context.getString(R.string.pref_key_floating_tap_type),
            0
        )
        set(value) = pref.edit {
            putInt(
                context.getString(R.string.pref_key_floating_tap_type),
                value
            )
        }

    var floatingButtonMoveType: Int
        get() = pref.getInt(
            context.getString(R.string.pref_key_floating_move_type),
            0
        )
        set(value) = pref.edit {
            putInt(
                context.getString(R.string.pref_key_floating_move_type),
                value
            )
        }

    var floatingButtonColorTint: String?
        get() = pref.getString(
            context.getString(R.string.pref_key_floating_button_color_tint),
            null
        )
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_floating_button_color_tint),
                value ?: ""
            )
        }

    var floatingButtonWhenUnLocked: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_floating_button_when_unlocked),
            true
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_floating_button_when_unlocked),
                value
            )
        }

    var floatingButtonWhenLocked: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_floating_button_when_locked),
            true
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_floating_button_when_locked),
                value
            )
        }

    var floatingButtonWhenPortrait: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_floating_button_when_portrait),
            true
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_floating_button_when_portrait),
                value
            )
        }
    var floatingButtonWhenLandscape: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_floating_button_when_landscape),
            true
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_floating_button_when_landscape),
                value
            )
        }
    var floatingButtonWhenQuickSettings: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_floating_button_when_quick_settings),
            false
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_floating_button_when_quick_settings),
                value
            )
        }


    var voiceInteractionAction: String
        get() = pref.getString(
            context.getString(R.string.pref_key_voice_interaction_action),
            context.getString(R.string.setting_voice_interaction_action_value_provided)
        ) ?: context.getString(R.string.setting_voice_interaction_action_value_provided)
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_voice_interaction_action),
                value
            )
        }

    var tileAction: String
        get() = pref.getString(
            context.getString(R.string.pref_key_tile_action),
            context.getString(R.string.setting_tile_action_value_screenshot)
        ) ?: context.getString(R.string.setting_tile_action_value_screenshot)
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_tile_action),
                value
            )
        }

    var darkTheme: String
        get() = pref.getString(
            context.getString(R.string.pref_key_dark_theme),
            context.getString(R.string.setting_dark_theme_value_default)
        ) ?: context.getString(R.string.setting_dark_theme_value_default)
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_dark_theme),
                value
            )
        }

    var toasts: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_toasts), true)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_toasts),
                value
            )
        }

    var naggingToasts: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_nagging_toasts), true)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_nagging_toasts),
                value
            )
        }

    var successToasts: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_success_toasts), true)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_success_toasts),
                value
            )
        }

    var errorToasts: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_error_toasts), true)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_error_toasts),
                value
            )
        }

    var selectAreaShutterDelay: Long
        get() {
            val d = pref.getString(
                context.getString(R.string.pref_key_select_area_shutter_delay),
                context.getString(R.string.pref_select_area_shutter_delay_default)
            )?.toLongOrNull() ?: 0
            return if (d >= 0) d else 0
        }
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_select_area_shutter_delay),
                value.toString()
            )
        }

    var originalAfterPermissionDelay: Long
        get() {
            val d = pref.getString(
                context.getString(R.string.pref_key_original_after_permission_delay),
                context.getString(R.string.pref_original_after_permission_delay_default)
            )?.toLongOrNull() ?: 300
            return if (d >= 0) d else 0
        }
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_original_after_permission_delay),
                value.toString()
            )
        }

    var failedVirtualDisplayDelay: Long
        get() {
            val d = pref.getString(
                context.getString(R.string.pref_key_failed_virtual_display_delay),
                context.getString(R.string.pref_failed_virtual_display_delay_default)
            )?.toLongOrNull() ?: 0
            return if (d >= 0) d else 0
        }
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_failed_virtual_display_delay),
                value.toString()
            )
        }


    private var fileNamesRecent: Array<String>
        get() {
            return pref.getString(
                context.getString(R.string.pref_key_file_names_recent),
                ""
            )?.split("\n")?.filter { it.isNotBlank() }?.toTypedArray() ?: arrayOf()
        }
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_file_names_recent),
                value.joinToString("\n")
            )
        }

    private fun cleanFileName(name: String): String {
        return name.removeSuffix(".png")
            .removeSuffix(".gif")
            .removeSuffix(".jpg")
            .removeSuffix(".jpeg")
            .removeSuffix(".webp")
            .replace("\n", "")
    }

    fun addRecentFileName(name: String) {
        val cleanName = cleanFileName(name)
        fileNamesRecent = fileNamesRecent.toMutableList().apply {
            while (cleanName in this) {
                remove(cleanName)
            }
            add(0, cleanName)
        }.toTypedArray()
    }

    private fun removeRecentFileName(index: Int) {
        fileNamesRecent = fileNamesRecent.toMutableList().apply {
            if (index < size) {
                removeAt(index)
            }
        }.toTypedArray()
    }

    private var fileNamesStarred: Array<String>
        get() {
            return pref.getString(
                context.getString(R.string.pref_key_file_names_starred),
                ""
            )?.split("\n")?.filter { it.isNotBlank() }?.toTypedArray() ?: arrayOf()
        }
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_file_names_starred),
                value.joinToString("\n")
            )
        }

    fun addStarredFileName(name: String) {
        val cleanName = cleanFileName(name)
        if (cleanName !in fileNamesStarred) {
            fileNamesStarred += cleanName
        }
    }

    private fun removeStarredFileName(index: Int) {
        fileNamesStarred = fileNamesStarred.toMutableList().apply {
            if (index < size) {
                removeAt(index)
            }
        }.toTypedArray()
    }

    fun getFileNameSuggestions(): Array<FileNameSuggestion> {
        return (fileNamesStarred.mapIndexed { index, value ->
            FileNameSuggestion(value, true, index)
        } + fileNamesRecent.mapIndexed { index, value ->
            FileNameSuggestion(value, false, index)
        }).toTypedArray()
    }

    fun removeFileName(fileNameSuggestion: FileNameSuggestion) {
        return if (fileNameSuggestion.starred) {
            removeStarredFileName(fileNameSuggestion.dataIndex)
        } else {
            removeRecentFileName(fileNameSuggestion.dataIndex)
        }
    }


    private var recentFolders: Array<String>
        get() {
            return pref.getString(
                context.getString(R.string.pref_key_recent_folders),
                ""
            )?.split("\n\n")?.filter { it.isNotBlank() }?.toTypedArray() ?: arrayOf()
        }
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_recent_folders),
                value.joinToString("\n\n")
            )
        }


    private fun addRecentFolder(uriStr: String) {
        val clean = uriStr.replace("\n\n", "")
        recentFolders = recentFolders.toMutableList().apply {
            while (clean in this) {
                remove(clean)
            }
            add(0, clean)
        }.toTypedArray()
    }

    fun addRecentFolder(uri: Uri) {
        return addRecentFolder(uri.toString())
    }

    fun getRecentFolders(): Array<RecentFolder> {
        return (recentFolders.mapIndexed { index, value ->
            RecentFolder(value, index)
        }).toTypedArray()
    }

    fun removeRecentFolder(recentFolder: RecentFolder) {
        val index = recentFolder.dataIndex
        recentFolders = recentFolders.toMutableList().apply {
            if (index < size) {
                removeAt(index)
            }
        }.toTypedArray()
    }

    var notificationActions: MutableSet<String>
        get() = pref.getStringSet(
            context.getString(R.string.pref_key_notification_actions),
            context.resources.getStringArray(R.array.setting_notification_actions_default_values)
                .toMutableSet()
        ) ?: arrayOf(
            context.getString(R.string.setting_notification_action_share),
            context.getString(R.string.setting_notification_action_edit),
            context.getString(R.string.setting_notification_action_delete)
        ).toMutableSet()
        set(value) = pref.edit {
            putStringSet(context.getString(R.string.pref_key_notification_actions), value)
        }

    var postScreenshotActions: ArrayList<String>
        get() {
            val raw = pref.getString(
                context.getString(R.string.pref_key_post_screenshot_actions), POST_ACTIONS_DEFAULT
            ) ?: POST_ACTIONS_DEFAULT
            val result = ArrayList<String>()
            raw.split(",").forEach {
                val action = it.trim()
                if (action in POST_ACTIONS) {
                    result.add(action)
                }
            }
            return result
        }
        set(values) = pref.edit {
            putString(
                context.getString(R.string.pref_key_post_screenshot_actions),
                LinkedHashSet(values).joinToString(",")
            )
        }

    fun postScreenshotActionsReset() =
        pref.edit {
            putString(
                context.getString(R.string.pref_key_post_screenshot_actions),
                POST_ACTIONS_DEFAULT
            )
        }

    var autoCropPortraitEnabled: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_auto_crop_portrait_enabled),
            false
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_auto_crop_portrait_enabled),
                value
            )
        }

    var autoCropPortraitLeft: Int
        get() = getCropMargin(R.string.pref_key_auto_crop_portrait_left)
        set(value) = setCropMargin(R.string.pref_key_auto_crop_portrait_left, value)

    var autoCropPortraitTop: Int
        get() = getCropMargin(R.string.pref_key_auto_crop_portrait_top)
        set(value) = setCropMargin(R.string.pref_key_auto_crop_portrait_top, value)

    var autoCropPortraitRight: Int
        get() = getCropMargin(R.string.pref_key_auto_crop_portrait_right)
        set(value) = setCropMargin(R.string.pref_key_auto_crop_portrait_right, value)

    var autoCropPortraitBottom: Int
        get() = getCropMargin(R.string.pref_key_auto_crop_portrait_bottom)
        set(value) = setCropMargin(R.string.pref_key_auto_crop_portrait_bottom, value)

    var autoCropLandscapeEnabled: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_auto_crop_landscape_enabled), false)
        set(value) = pref.edit {
            putBoolean(context.getString(R.string.pref_key_auto_crop_landscape_enabled), value)
        }

    var autoCropLandscapeLeft: Int
        get() = getCropMargin(R.string.pref_key_auto_crop_landscape_left)
        set(value) = setCropMargin(R.string.pref_key_auto_crop_landscape_left, value)

    var autoCropLandscapeTop: Int
        get() = getCropMargin(R.string.pref_key_auto_crop_landscape_top)
        set(value) = setCropMargin(R.string.pref_key_auto_crop_landscape_top, value)

    var autoCropLandscapeRight: Int
        get() = getCropMargin(R.string.pref_key_auto_crop_landscape_right)
        set(value) = setCropMargin(R.string.pref_key_auto_crop_landscape_right, value)

    var autoCropLandscapeBottom: Int
        get() = getCropMargin(R.string.pref_key_auto_crop_landscape_bottom)
        set(value) = setCropMargin(R.string.pref_key_auto_crop_landscape_bottom, value)

    fun autoCropRect(width: Int, height: Int): Rect? {
        return if (width > height) {
            if (!autoCropLandscapeEnabled) null else Rect(
                autoCropLandscapeLeft,
                autoCropLandscapeTop,
                width - autoCropLandscapeRight,
                height - autoCropLandscapeBottom
            )
        } else {
            if (!autoCropPortraitEnabled) null else Rect(
                autoCropPortraitLeft,
                autoCropPortraitTop,
                width - autoCropPortraitRight,
                height - autoCropPortraitBottom
            )
        }
    }

    data class ScreenshotHistoryItem(val uri: Uri, val date: Date, val file: File?)

    var screenshotHistory: ArrayList<ScreenshotHistoryItem>
        get() {
            val result = ArrayList<ScreenshotHistoryItem>()
            try {
                val raw = pref.getString(
                    context.getString(R.string.pref_key_screenshot_history), ""
                ) ?: ""
                raw.split(HISTORY_DELIMITER).forEach {
                    if (it.isNotBlank()) {
                        val parts = it.split(HISTORY_ITEM_DELIMITER)
                        if (parts.size > 1) {
                            val uri = parts[0].toUri()
                            val date = Date(parts[1].toLong())
                            val file: File? = if (parts.size > 2) {
                                File(parts[2])
                            } else {
                                null
                            }
                            result.add(ScreenshotHistoryItem(uri, date, file))
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, e.stackTraceToString())
            }
            return result
        }
        set(values) {
            try {
                val size = values.size
                pref.edit {
                    putString(
                        context.getString(R.string.pref_key_screenshot_history),
                        values.filterIndexed { index, _ ->
                            // if more than 100 items, delete first 30 items
                            size < 100 || index > 30
                        }.joinToString(HISTORY_DELIMITER) {
                            if (it.file != null) {
                                "${
                                    it.uri.toString().replace(HISTORY_ITEM_DELIMITER, "")
                                }$HISTORY_ITEM_DELIMITER${
                                    it.date.time
                                }$HISTORY_ITEM_DELIMITER${
                                    it.file.toString().replace(HISTORY_ITEM_DELIMITER, "")
                                }"
                            } else {
                                "${
                                    it.uri.toString().replace(HISTORY_ITEM_DELIMITER, "")
                                }$HISTORY_ITEM_DELIMITER${
                                    it.date.time
                                }"
                            }
                        }
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, e.stackTraceToString())
            }
        }

    fun screenshotHistoryAdd(item: ScreenshotHistoryItem) {
        if (!keepScreenshotHistory) return
        val t = screenshotHistory
        t.add(item)
        screenshotHistory = t
    }

    fun screenshotHistoryRemove(uri: Uri) {
        screenshotHistory = ArrayList<ScreenshotHistoryItem>(screenshotHistory.filter {
            it.uri != uri
        })
    }

    fun screenshotHistoryRemove(file: File) {
        screenshotHistory = ArrayList<ScreenshotHistoryItem>(screenshotHistory.filter {
            it.file == null || it.file != file
        })
    }

    var keepAppDataMax: Int
        get() = pref.getString(
            context.getString(R.string.pref_key_keep_app_data_max),
            context.getString(R.string.pref_keep_app_data_max_default)
        )?.toIntOrNull() ?: 30
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_keep_app_data_max),
                value.toString()
            )
        }

    var keepScreenshotHistory: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_keep_screenshot_history), true)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_keep_screenshot_history),
                value
            )
        }

    var preventIfLocked: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_prevent_if_locked), false)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_prevent_if_locked),
                value
            )
        }

    var photoEditorOverwriteFile: Boolean
        get() = pref.getBoolean(context.getString(R.string.pref_key_pe_overwrite_file), false)
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_pe_overwrite_file),
                value
            )
        }

    var photoEditorAutoRotateLandscape: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_pe_auto_rotate_landscape),
            getBooleanRes(R.bool.pref_pe_auto_rotate_landscape_default, true)
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_pe_auto_rotate_landscape),
                value
            )
        }
    var soundNotificationSink: String
        get() = pref.getString(
            context.getString(R.string.pref_key_sound_notification_sink),
            defaultAudioSink
        ) ?: defaultAudioSink
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_sound_notification_sink),
                value
            )
        }

    /**
     * The tones from Sound.allTones are stored with prefix "tone:" e.g. "tone:CDMA_ABBR_ALERT"
     */
    var soundNotificationTone: String
        get() = pref.getString(
            context.getString(R.string.pref_key_sound_notification_tone),
            ""
        ) ?: ""
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_sound_notification_tone),
                value
            )
        }

    var soundNotificationDuration: Int
        get() = pref.getString(
            context.getString(R.string.pref_key_sound_notification_duration),
            "200"
        )?.toIntOrNull() ?: 200
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_sound_notification_duration),
                value.toString()
            )
        }

    var packageNameFilterList: ArrayList<String>
        get() {
            val raw = pref.getString(
                context.getString(R.string.pref_key_package_name_filter_list), ""
            ) ?: ""
            val result = ArrayList<String>()
            raw.split("////").forEach {
                val packageName = it.trim()
                if (packageName.isNotBlank()) {
                    result.add(packageName)
                }
            }
            return result
        }
        set(values) = pref.edit {
            putString(
                context.getString(R.string.pref_key_package_name_filter_list),
                LinkedHashSet(values).filter { !it.contains("////") }.joinToString("////")
            )
        }

    fun addPackageNameToFilterList(packageName: String) {
        val t = packageNameFilterList
        t.add(packageName)
        packageNameFilterList = t
    }

    var packageNameFilterEnabled: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_package_name_filter_enabled),
            false
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_package_name_filter_enabled),
                value
            )
        }

    var packageNameFilterMode: PackageNameFilterMode
        get() = PackageNameFilterMode.fromInt(
            pref.getString(
                context.getString(R.string.pref_key_package_name_filter_mode),
                "0"
            )?.toIntOrNull() ?: 0
        )
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_package_name_filter_mode),
                value.ordinal.toString()
            )
        }

    var userLanguages: String?
        get() = pref.getString(
            context.getString(R.string.pref_key_user_languages),
            null
        )
        set(value) = pref.edit {
            putString(
                context.getString(R.string.pref_key_user_languages),
                value
            )
        }

    fun resetFloatingButtonPosition(orientation: Int) {
        val map = getFloatingButtonPositions()
        map.remove(orientation)
        val dataStr = map.map { "${it.value.x},${it.value.y},${it.key}" }.joinToString(";")
        pref.edit {
            putString(
                context.getString(R.string.pref_key_floating_button_position),
                dataStr
            )
        }
    }

    var legacyRequestFullScreen: Boolean
        get() = pref.getBoolean(
            context.getString(R.string.pref_key_legacy_request_full_screen),
            false
        )
        set(value) = pref.edit {
            putBoolean(
                context.getString(R.string.pref_key_legacy_request_full_screen),
                value
            )
        }
}
