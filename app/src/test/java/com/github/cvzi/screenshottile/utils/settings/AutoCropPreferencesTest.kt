package com.github.cvzi.screenshottile.utils.settings

import android.content.Context
import android.graphics.Rect
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.cvzi.screenshottile.R
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [30])
class AutoCropPreferencesTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun clearPreferences() {
        PreferenceManager.getDefaultSharedPreferences(context).edit().clear().commit()
    }

    @Test
    fun legacyCropSettingsAreCopiedToBothOrientationsOnce() {
        val pref = PreferenceManager.getDefaultSharedPreferences(context)
        pref.edit()
            .putBoolean(context.getString(R.string.pref_key_auto_crop_enabled), true)
            .putString(context.getString(R.string.pref_key_auto_crop_left), "10")
            .putString(context.getString(R.string.pref_key_auto_crop_top), "20")
            .putString(context.getString(R.string.pref_key_auto_crop_right), "30")
            .putString(context.getString(R.string.pref_key_auto_crop_bottom), "40")
            .commit()

        val settings = PrefManager(context)
        assertThat(settings.autoCropPortraitEnabled).isTrue()
        assertThat(settings.autoCropLandscapeEnabled).isTrue()
        assertThat(settings.autoCropPortraitLeft).isEqualTo(10)
        assertThat(settings.autoCropPortraitTop).isEqualTo(20)
        assertThat(settings.autoCropPortraitRight).isEqualTo(30)
        assertThat(settings.autoCropPortraitBottom).isEqualTo(40)
        assertThat(settings.autoCropLandscapeLeft).isEqualTo(10)
        assertThat(settings.autoCropLandscapeTop).isEqualTo(20)
        assertThat(settings.autoCropLandscapeRight).isEqualTo(30)
        assertThat(settings.autoCropLandscapeBottom).isEqualTo(40)
        assertThat(settings.autoCropRect(100, 200)).isEqualTo(Rect(10, 20, 70, 160))
        assertThat(settings.autoCropRect(200, 100)).isEqualTo(Rect(10, 20, 170, 60))

        settings.autoCropLandscapeEnabled = false
        settings.autoCropPortraitTop = 5
        assertThat(settings.autoCropRect(200, 100)).isNull()
        assertThat(settings.autoCropRect(100, 200)).isEqualTo(Rect(10, 5, 70, 160))

        val reloaded = PrefManager(context)
        assertThat(reloaded.autoCropLandscapeEnabled).isFalse()
        assertThat(reloaded.autoCropPortraitTop).isEqualTo(5)
        assertThat(reloaded.autoCropLandscapeTop).isEqualTo(20)
    }
}
