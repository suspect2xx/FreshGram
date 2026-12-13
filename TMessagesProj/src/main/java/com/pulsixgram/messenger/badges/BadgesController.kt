package com.pulsixgram.messenger.badges

import org.telegram.tgnet.TLObject

data class BadgeDTO(val documentId: Long)

object BadgesController {
    @JvmField
    val TRUSTED_BADGE = BadgeDTO(5373001317042101552L)

    @JvmStatic
    fun getBadge(obj: TLObject?): BadgeDTO? = null

    @JvmStatic
    fun hasBadge(obj: TLObject? = null): Boolean = false

    @JvmStatic
    fun isTrusted(id: Long): Boolean = false

    @JvmStatic
    fun isExtera(id: Long): Boolean = false
}
