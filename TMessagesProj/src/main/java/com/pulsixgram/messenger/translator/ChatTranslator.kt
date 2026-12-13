package com.pulsixgram.messenger.translator

import com.pulsixgram.messenger.translator.core.HttpTranslator

object ChatTranslator {
    @JvmStatic
    fun translate(
        tag: Long,
        texts: List<String>,
        language: String?,
        callback: (List<String?>, Throwable?) -> Unit
    ) {
        callback(texts, null)
    }

    @JvmStatic
    fun translate(
        tag: Long,
        texts: List<String>,
        language: String?,
        translator: HttpTranslator?,
        callback: (List<String?>, Throwable?) -> Unit
    ) {
        callback(texts, null)
    }
}

object TranslatorUtils {
    interface TranslateCallback {
        fun onSuccess(translatedText: String?)
        fun onFailed()
    }

    @JvmStatic
    fun getCurrentTranslator(): Any? = null

    @JvmStatic
    fun translate(text: String, fromLang: String?, toLang: String?, callback: TranslateCallback) {
        callback.onSuccess(text)
    }

    @JvmStatic
    fun isLanguageSupported(lang: String?): Boolean = true

    @JvmStatic
    fun isRestrictedLanguage(lang: String?): Boolean = false

    @JvmStatic
    fun getResolvedTargetLanguageCode(): String {
        return org.telegram.messenger.LocaleController.getInstance().currentLocale?.language ?: "en"
    }
}
