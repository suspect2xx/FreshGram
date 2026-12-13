package com.pulsixgram.messenger.utils.chats

import org.telegram.messenger.FileLoader
import org.telegram.messenger.MessageObject
import java.io.File

class ChatUtils private constructor() {
    fun getPathToMessage(messageObject: MessageObject?): String? {
        if (messageObject == null) return null
        val path = messageObject.messageOwner?.attachPath
        if (!path.isNullOrEmpty() && File(path).exists()) {
            return path
        }
        val loader = FileLoader.getInstance(messageObject.currentAccount)
        val msgFile = loader.getPathToMessage(messageObject.messageOwner)
        if (msgFile != null && msgFile.exists()) {
            return msgFile.absolutePath
        }
        val doc = messageObject.document ?: return null
        val docFile = loader.getPathToAttach(doc, true)
        return if (docFile != null && docFile.exists()) docFile.absolutePath else null
    }

    companion object {
        private val instance = ChatUtils()

        @JvmStatic
        fun getInstance(): ChatUtils = instance
    }
}
