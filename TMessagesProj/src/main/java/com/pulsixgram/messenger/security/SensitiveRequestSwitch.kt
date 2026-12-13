package com.pulsixgram.messenger.security

object SensitiveRequestSwitch {
    const val STATE_DISABLED = 0
    const val STATE_ENABLED = 1
    const val STATE_PENDING = 2
    const val STATE_ENFORCED = 3

    @JvmStatic
    fun getState(): Int = STATE_ENABLED

    @JvmStatic
    fun formatDisableAt(): String = ""

    @JvmStatic
    fun requestDisable(fragment: org.telegram.ui.ActionBar.BaseFragment? = null, callback: Runnable? = null) {
        callback?.run()
    }

    @JvmStatic
    fun enforce() {}
}
