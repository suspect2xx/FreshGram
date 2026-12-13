package com.pulsixgram.messenger.preferences.utils

import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.Components.BulletinFactory

class SettingsRegistry private constructor() {
    fun onSettingNotFound(fragment: BaseFragment?) {
        if (fragment != null) {
            BulletinFactory.of(fragment).createErrorBulletin("Setting not found $SHRUG_MAN").show()
        }
    }

    companion object {
        const val SHRUG_MAN = "¯\\_(ツ)_/¯"
        const val deeplinkPrefix = "freshgram_settings"
        const val deeplinkPluginIdQueryKey = "plugin"
        const val deeplinkSettingQueryKey = "setting"
        private val instance = SettingsRegistry()

        @JvmStatic
        fun markAsNewFeature(key: String): Boolean = false

        @JvmStatic
        fun getInstance(): SettingsRegistry = instance
    }
}
