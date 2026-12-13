package com.pulsixgram.messenger.preferences

import android.content.Context
import android.view.View
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.FreshGramBasePreferencesActivity

abstract class BasePreferencesActivity : FreshGramBasePreferencesActivity() {

    override fun useSimpleActionBar(): Boolean = false

    protected open val pinnedHeaderHeight: Float
        get() = 0f

    protected open val pinnedHeaderMargin: Float
        get() = 0f

    protected open val pinnedHeaderGap: Float
        get() = 0f

    protected open fun createPinnedHeader(context: Context): View? = null

    protected open fun createPinnedHeader(
        context: Context,
        glassFactory: org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory
    ): View? = createPinnedHeader(context)

    protected open fun needHideTitle(): Boolean = false

    protected open fun showShareLinkAlert(link: String?, savedRes: Int, userRes: Int, chatsRes: Int) {
        if (!link.isNullOrEmpty()) {
            org.telegram.messenger.AndroidUtilities.addToClipboard(link)
            BulletinFactory.of(this).createCopyLinkBulletin().show()
        }
    }

    protected open fun showCopyLinkOptions(view: View?, link: String?) {
        showCopyLinkOptions(link)
    }

    protected open fun showCopyLinkOptions(link: String?) {
        if (!link.isNullOrEmpty()) {
            org.telegram.messenger.AndroidUtilities.addToClipboard(link)
            BulletinFactory.of(this).createCopyLinkBulletin().show()
        }
    }

    protected open fun showRestartBulletin() {
        BulletinFactory.of(this).createSimpleBulletin(
            org.telegram.messenger.R.raw.info,
            "Restart FreshGram to apply changes"
        ).show()
    }

    protected open fun markAsNewFeature(key: String?) {}

    protected open fun scrollToItem(id: Int) {}

    protected fun uButton(
        id: Int,
        text: CharSequence,
        icon: Int = 0,
        subtext: CharSequence? = null,
        linkAlias: String? = null
    ): UItem {
        val item = if (icon != 0) UItem.asButton(id, icon, text) else UItem.asButton(id, text)
        if (subtext != null) {
            item.subtext = subtext
        }
        return item
    }
}
