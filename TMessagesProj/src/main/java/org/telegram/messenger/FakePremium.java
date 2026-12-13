package org.telegram.messenger;

import org.telegram.tgnet.TLRPC;

/**
 * Local-only cosmetic "premium" rendering, ported from PulsixGram.
 * Nothing here touches the server: it changes drawing on this device only.
 */
public final class FakePremium {

    private FakePremium() {
    }

    public static boolean isVisualEnabled() {
        return FreshGramConfig.fakePremiumVisual.get();
    }

    public static boolean isFakePremium(long userId, int account) {
        if (!FreshGramConfig.fakePremiumVisual.get()) {
            return false;
        }
        if (FreshGramConfig.fakePremiumAllUsers.get()) {
            return userId > 0;
        }
        try {
            final long selfId = UserConfig.getInstance(account).getClientUserId();
            return selfId != 0 && userId == selfId;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isFakePremium(TLRPC.User user, int account) {
        return user != null && isFakePremium(user.id, account);
    }

    public static boolean isCrownEnabled() {
        return FreshGramConfig.fakePremiumVisual.get() && FreshGramConfig.fakePremiumCrown.get();
    }

    public static boolean isFrameEnabled() {
        return FreshGramConfig.fakePremiumVisual.get() && FreshGramConfig.fakePremiumFrame.get();
    }

    public static boolean isGradientEnabled() {
        return FreshGramConfig.fakePremiumVisual.get() && FreshGramConfig.fakePremiumGradient.get();
    }

    public static boolean isEmojiEnabled() {
        return FreshGramConfig.fakePremiumVisual.get() && FreshGramConfig.fakePremiumEmoji.get();
    }

    public static Long getEmojiStatusId() {
        if (!isVisualEnabled()) {
            return null;
        }
        final long id = FreshGramConfig.fakePremiumEmojiStatus.get();
        return id != 0 ? id : null;
    }
}
