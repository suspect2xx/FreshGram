package com.pulsixgram.messenger.utils.text

import android.text.SpannableStringBuilder
import android.text.style.ClickableSpan
import android.view.View
import org.telegram.messenger.AndroidUtilities
import org.telegram.ui.ActionBar.BaseFragment

object LocaleUtils {
    @JvmStatic
    fun createCopySpan(fragment: BaseFragment?): String {
        return org.telegram.messenger.LocaleController.getString(org.telegram.messenger.R.string.Copy)
    }

    @JvmStatic
    fun fullyFormatText(text: CharSequence?, fragment: BaseFragment?, onDismiss: Runnable?): CharSequence {
        return AndroidUtilities.replaceTags(text?.toString() ?: "")
    }

    @JvmStatic
    fun fullyFormatText(text: CharSequence?, vararg args: Any?): CharSequence {
        return AndroidUtilities.replaceTags(text?.toString() ?: "")
    }

    @JvmStatic
    fun formatWithUsernames(text: CharSequence?, fragment: BaseFragment?, onDismiss: Runnable?): CharSequence {
        return SpannableStringBuilder(text ?: "")
    }

    @JvmStatic
    fun formatWithUsernames(text: CharSequence?, vararg args: Any?): CharSequence {
        return SpannableStringBuilder(text ?: "")
    }

    @JvmStatic
    fun formatWithHtmlURLs(text: CharSequence?, vararg args: Any?): CharSequence {
        return AndroidUtilities.replaceTags(text?.toString() ?: "")
    }

    @JvmStatic
    fun applyNewSpan(text: CharSequence?): CharSequence {
        return text ?: ""
    }

    @JvmStatic
    fun replaceArrows(context: android.content.Context?, text: CharSequence?, iconRes: Int): SpannableStringBuilder {
        val result = org.telegram.messenger.AndroidUtilities.replaceArrows(text ?: "", true)
        return if (result is SpannableStringBuilder) result else SpannableStringBuilder(result ?: "")
    }
}
