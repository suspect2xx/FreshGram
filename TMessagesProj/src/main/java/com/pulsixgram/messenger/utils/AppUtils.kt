package com.pulsixgram.messenger.utils

import org.telegram.messenger.FileLog
import org.telegram.tgnet.tl.TL_iv
import java.io.PrintWriter
import java.io.StringWriter

object AppUtils {
    @JvmStatic
    fun compareVersions(operator: String, version1: String?, version2: String?): Boolean {
        val cmp = compareVersionValues(version1 ?: "0", version2 ?: "0")
        return when (operator) {
            "==" -> cmp == 0
            ">" -> cmp > 0
            "<" -> cmp < 0
            ">=" -> cmp >= 0
            "<=" -> cmp <= 0
            else -> throw IllegalArgumentException("Unsupported operator: $operator")
        }
    }

    @JvmStatic
    fun compareVersions(operator: String, version1: Int, version2: Int): Boolean {
        val cmp = version1.compareTo(version2)
        return when (operator) {
            "==" -> cmp == 0
            ">" -> cmp > 0
            "<" -> cmp < 0
            ">=" -> cmp >= 0
            "<=" -> cmp <= 0
            else -> throw IllegalArgumentException("Unsupported operator: $operator")
        }
    }

    @JvmStatic
    fun compareVersionValues(version1: String, version2: String): Int {
        val parts1 = version1.replace(Regex("[^0-9.]"), "").split('.').filter { it.isNotEmpty() }
        val parts2 = version2.replace(Regex("[^0-9.]"), "").split('.').filter { it.isNotEmpty() }
        val maxLen = maxOf(parts1.size, parts2.size)
        for (i in 0 until maxLen) {
            val v1 = parts1.getOrNull(i)?.toIntOrNull() ?: 0
            val v2 = parts2.getOrNull(i)?.toIntOrNull() ?: 0
            if (v1 != v2) return v1.compareTo(v2)
        }
        return 0
    }

    @JvmStatic
    fun stackTraceToString(t: Throwable?): String {
        if (t == null) return ""
        val sw = StringWriter()
        t.printStackTrace(PrintWriter(sw))
        return sw.toString()
    }

    @JvmStatic
    fun log(t: Throwable?) {
        if (t != null) FileLog.e(t)
    }

    @JvmStatic
    fun log(msg: String?) {
        if (msg != null) FileLog.d(msg)
    }

    @JvmStatic
    fun log(msg: String?, t: Throwable?) {
        if (msg != null && t != null) FileLog.e(msg, t)
        else if (t != null) FileLog.e(t)
        else if (msg != null) FileLog.d(msg)
    }
}

object IntentsController {
    const val PLUGIN_REPOSITORY_LINK = "addpluginrepo"
    const val PLUGIN_REPOSITORY_QUERY_CHANNEL = "channel"
    const val PLUGIN_REPOSITORY_QUERY_KEY = "channel"
    const val PLUGIN_REPOSITORY_GIT_QUERY = "url"
    const val PLUGIN_REPOSITORY_GIT_QUERY_KEY = "url"
}

object MarkdownUtils {
    @JvmStatic
    fun appendPreformattedBlocks(
        blocks: MutableList<TL_iv.PageBlock>,
        text: String,
        language: String?,
        maxLength: Int
    ) {
        if (text.isEmpty()) return
        var i = 0
        while (i < text.length) {
            val end = minOf(text.length, i + maxLength)
            val block = TL_iv.pageBlockPreformatted().apply {
                this.text = TL_iv.textPlain().apply { this.text = text.substring(i, end) }
                this.language = language ?: ""
            }
            blocks.add(block)
            i = end
        }
    }
}
