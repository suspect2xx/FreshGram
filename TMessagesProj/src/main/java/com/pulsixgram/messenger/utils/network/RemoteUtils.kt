package com.pulsixgram.messenger.utils.network

import org.telegram.messenger.MessagesStorage
import org.telegram.tgnet.ConnectionsManager
import org.telegram.tgnet.TLObject
import org.telegram.tgnet.TLRPC

object RemoteUtils {
    @JvmStatic
    @JvmOverloads
    fun searchMessages(
        account: Int,
        limit: Int,
        query: String,
        filter: TLRPC.MessagesFilter,
        callback: (TLRPC.messages_Messages?, TLRPC.TL_error?) -> Unit,
        delayMs: Long = 0L
    ) {
        val req = TLRPC.TL_messages_searchGlobal()
        req.q = query
        req.filter = filter
        req.limit = limit
        req.offset_peer = TLRPC.TL_inputPeerEmpty()
        ConnectionsManager.getInstance(account).sendRequest(req) { response: TLObject?, error: TLRPC.TL_error? ->
            if (response is TLRPC.messages_Messages) {
                MessagesStorage.getInstance(account).putUsersAndChats(response.users, response.chats, true, true)
                callback(response, error)
            } else {
                callback(null, error)
            }
        }
    }
}
