package com.pulsixgram.messenger.translator.core

open class HttpTranslator {
    interface TranslateCallback {
        fun onSuccess(translation: String)
        fun onFailed(error: Throwable?)
    }

    fun translate(text: String, toLang: String?, callback: TranslateCallback) {
        callback.onSuccess(text)
    }
}
