package com.pulsixgram.messenger

import com.pulsixgram.messenger.plugins.PluginsController
import com.pulsixgram.messenger.utils.chats.ChatUtils
import org.telegram.messenger.MessageObject
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.Components.MediaActionDrawable
import java.io.File

object ExteraFileHandler {

    @JvmStatic
    fun getFileIcon(file: File?, fileName: String?, fileMessage: MessageObject?): Int {
        return MediaActionDrawable.ICON_FILE
    }

    @JvmStatic
    fun open(fragment: BaseFragment, messageObject: MessageObject?): Boolean {
        val fileName = messageObject?.documentName ?: return false
        val path = ChatUtils.getInstance().getPathToMessage(messageObject)
        if (path.isNullOrEmpty()) {
            return false
        }
        return open(fragment, File(path), fileName, messageObject, messageObject)
    }

    @JvmStatic
    fun open(fragment: BaseFragment, file: File, fileName: String?, source: MessageObject?): Boolean {
        return open(fragment, file, fileName, null, source)
    }

    private fun open(
        fragment: BaseFragment,
        file: File,
        fileName: String?,
        fileMessage: MessageObject?,
        source: MessageObject?
    ): Boolean {
        if (fileName.isNullOrEmpty()) return false
        val path = file.absolutePath
        if (PluginsController.isPlugin(file, fileMessage)) {
            if (source != null) {
                PluginsController.getInstance().showInstallDialog(fragment, source, path)
            } else {
                PluginsController.getInstance().showInstallDialog(fragment, path)
            }
            return true
        }
        return false
    }
}
