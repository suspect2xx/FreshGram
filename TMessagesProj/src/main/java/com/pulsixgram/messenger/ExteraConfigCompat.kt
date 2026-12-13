package com.pulsixgram.messenger

import android.app.Activity
import android.content.SharedPreferences
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FreshGramConfig

val preferences: SharedPreferences by lazy {
    ApplicationLoader.applicationContext.getSharedPreferences("freshconfig", Activity.MODE_PRIVATE)
}

val editor: SharedPreferences.Editor
    get() = preferences.edit()

var pluginsEngine: Boolean
    get() = preferences.getBoolean("pluginsEngine", true)
    set(value) { editor.putBoolean("pluginsEngine", value).apply() }

var pluginsDevMode: Boolean
    get() = preferences.getBoolean("pluginsDevMode", false)
    set(value) { editor.putBoolean("pluginsDevMode", value).apply() }

var pluginsSafeMode: Boolean
    get() = preferences.getBoolean("pluginsSafeMode", false)
    set(value) { editor.putBoolean("pluginsSafeMode", value).apply() }

var pluginsCompactView: Boolean
    get() = preferences.getBoolean("pluginsCompactView", false)
    set(value) { editor.putBoolean("pluginsCompactView", value).apply() }

var pluginsUnknownSources: Boolean
    get() = preferences.getBoolean("pluginsUnknownSources", false)
    set(value) { editor.putBoolean("pluginsUnknownSources", value).apply() }

var pluginsStaticAnalysis: Boolean
    get() = preferences.getBoolean("pluginsStaticAnalysis", true)
    set(value) { editor.putBoolean("pluginsStaticAnalysis", value).apply() }

var pluginsDisableArtOpts: Boolean
    get() = preferences.getBoolean("pluginsDisableArtOpts", false)
    set(value) { editor.putBoolean("pluginsDisableArtOpts", value).apply() }

var pluginsPySdkAutoUpdate: Boolean
    get() = preferences.getBoolean("pluginsPySdkAutoUpdate", true)
    set(value) { editor.putBoolean("pluginsPySdkAutoUpdate", value).apply() }

var pluginsPySdkBetaVersions: Boolean
    get() = preferences.getBoolean("pluginsPySdkBetaVersions", false)
    set(value) { editor.putBoolean("pluginsPySdkBetaVersions", value).apply() }

var pinnedPlugins: Set<String>
    get() = preferences.getStringSet("pinnedPlugins", emptySet()) ?: emptySet()
    set(value) { editor.putStringSet("pinnedPlugins", value).apply() }

var sdkUpdateScheduleTimestamp: Long
    get() = preferences.getLong("sdkUpdateScheduleTimestamp", 0L)
    set(value) { editor.putLong("sdkUpdateScheduleTimestamp", value).apply() }

val sectionsSeparatedHeaders: Boolean
    get() = FreshGramConfig.sectionsSeparatedHeaders.get()

@JvmOverloads
fun getAvatarCorners(size: Float = 56f, isForum: Boolean = false, isRounded: Boolean = false): Int {
    return FreshGramConfig.getAvatarCorners(size, false, 0, true)
}

fun getSectionRadiusDp(): Int {
    return FreshGramConfig.getSectionRadiusDp().toInt()
}

object TabIconsMode {
    const val DEFAULT = 0
    const val ICONS_AND_TITLES = 1
}

const val PLACEHOLDERS = "UtyaDuck"

object ExteraConfig {
    @JvmStatic
    val pluginsSafeMode: Boolean
        get() = com.pulsixgram.messenger.pluginsSafeMode

    @JvmStatic
    val pluginsEngine: Boolean
        get() = com.pulsixgram.messenger.pluginsEngine

    @JvmStatic
    val pluginsDevMode: Boolean
        get() = com.pulsixgram.messenger.pluginsDevMode

    @JvmStatic
    fun setUpdateScheduleTimestamp(ts: Long) {
        editor.putLong("updateScheduleTimestamp", ts).apply()
    }
}
