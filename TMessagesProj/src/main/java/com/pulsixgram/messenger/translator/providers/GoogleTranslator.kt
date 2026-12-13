package com.pulsixgram.messenger.translator.providers

import com.pulsixgram.messenger.translator.core.HttpTranslator

object GoogleTranslator : HttpTranslator() {
    @JvmStatic
    fun getInstance(): GoogleTranslator = this
}
