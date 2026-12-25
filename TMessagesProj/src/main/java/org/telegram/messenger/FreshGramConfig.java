package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.config.Prefs;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * FreshGram's own preferences, adapted from PulsixGram's ExteraConfig.
 * The Pulse keys are stored now so the feature code can read them as it is ported.
 */
public final class FreshGramConfig {

    private static final String CONFIG_NAME = "freshgramconfig";

    public static final String LEAD_DEVELOPER = "LoadLibraly";
    public static final String PROJECT_CHANNEL = "freshram";
    public static final String PROJECT_CHAT = "FreshRamChat";
    public static final List<Supporter> SUPPORTERS = Collections.unmodifiableList(Arrays.asList(
            new Supporter("Stint11", "самый главный фембой")
    ));

    public enum TitleText {
        DIALOG_NAME,
        ACCOUNT,
        APP_NAME
    }

    public enum TabIconsMode {
        ICONS_AND_TITLES,
        TITLES_ONLY,
        ICONS_ONLY
    }

    public enum TabCounterMode {
        ALL,
        UNMUTED,
        HIDDEN
    }

    public enum DividerStyle {
        HIDDEN,
        LINE,
        SEGMENTS
    }

    public enum GlassOutlineStyle {
        GLARE,
        SOLID,
        HIDDEN
    }

    public enum HeaderBlurStyle {
        DEFAULT,
        PROGRESSIVE,
        FADE
    }

    // FreshGram: anti-ads
    public static final Prefs.BoolPref hideSponsored = new Prefs.BoolPref("hideSponsored", false);
    public static final Prefs.BoolPref hidePremiumUpsell = new Prefs.BoolPref("hidePremiumUpsell", false);
    public static final Prefs.BoolPref feedAdsEnabled = new Prefs.BoolPref("feedAdsEnabled", true);

    // Pulse: general
    /** 0 off, 1 fast, 2 extreme. */
    public static final Prefs.IntPref downloadSpeedBoost = new Prefs.IntPref("downloadSpeedBoost", 0);
    public static final Prefs.BoolPref uploadSpeedBoost = new Prefs.BoolPref("uploadSpeedBoost", false);
    public static final Prefs.BoolPref hidePhoneNumber = new Prefs.BoolPref("hidePhoneNumber", false);
    /** 0 hide, 1 Telegram API, 2 Bot API. */
    public static final Prefs.IntPref showIdAndDc = new Prefs.IntPref("showIdAndDc", 0);
    public static final Prefs.BoolPref formatTimeWithSeconds = new Prefs.BoolPref("formatTimeWithSeconds", false);
    public static final Prefs.BoolPref disableNumberRounding = new Prefs.BoolPref("disableNumberRounding", false);

    // FreshGram: security
    public static final Prefs.BoolPref disableScreenshots = new Prefs.BoolPref("disableScreenshots", false);
    public static final Prefs.BoolPref extraLockEnabled = new Prefs.BoolPref("extraLockEnabled", false);
    public static final Prefs.StringPref extraLockHash = new Prefs.StringPref("extraLockHash", "");
    public static final Prefs.BoolPref extraLockOnResume = new Prefs.BoolPref("extraLockOnResume", true);
    public static final Prefs.BoolPref fakePasscodeEnabled = new Prefs.BoolPref("fakePasscodeEnabled", false);
    public static final Prefs.StringPref fakePasscodeHash = new Prefs.StringPref("fakePasscodeHash", "");
    public static volatile boolean fakePasscodeActive = false;

    // FreshGram: bottom navigation pill customization
    public static final Prefs.BoolPref bottomBarTransparent = new Prefs.BoolPref("bottomBarTransparent", true);
    public static final Prefs.BoolPref bottomBarFrost = new Prefs.BoolPref("bottomBarFrost", false);
    public static final Prefs.BoolPref bottomBarSnow = new Prefs.BoolPref("bottomBarSnow", false);
    public static final Prefs.IntPref bottomBarSnowSpeed = new Prefs.IntPref("bottomBarSnowSpeed", 50);
    public static final Prefs.IntPref bottomBarSnowDensity = new Prefs.IntPref("bottomBarSnowDensity", 50);
    public static final Prefs.BoolPref bottomBarHideLabels = new Prefs.BoolPref("bottomBarHideLabels", false);
    public static final Prefs.BoolPref bottomBarQuickAccountSwitch = new Prefs.BoolPref("bottomBarQuickAccountSwitch", false);
    public static final Prefs.StringPref bottomBarTabOrder = new Prefs.StringPref("bottomBarTabOrder", "0,1,2,3");
    public static final Prefs.BoolPref bottomBarShowAllTabs = new Prefs.BoolPref("bottomBarShowAllTabs", true);
    public static final Prefs.BoolPref bottomBarShowChats = new Prefs.BoolPref("bottomBarShowChats", true);
    public static final Prefs.BoolPref bottomBarShowContacts = new Prefs.BoolPref("bottomBarShowContacts", true);
    public static final Prefs.BoolPref bottomBarShowSettings = new Prefs.BoolPref("bottomBarShowSettings", true);
    public static final Prefs.BoolPref bottomBarShowCalls = new Prefs.BoolPref("bottomBarShowCalls", false);
    public static final Prefs.BoolPref bottomBarShowProfile = new Prefs.BoolPref("bottomBarShowProfile", true);

    // FreshGram: player
    public static final Prefs.BoolPref md3Player = new Prefs.BoolPref("md3Player", true);
    public static final Prefs.BoolPref opaqueMiniPlayer = new Prefs.BoolPref("opaqueMiniPlayer", true);

    // FreshGram: chat bars & buttons
    public static final Prefs.BoolPref chatBarsLiquidGlass = new Prefs.BoolPref("chatBarsLiquidGlass", true);
    public static final Prefs.BoolPref chatBarsTransparent = new Prefs.BoolPref("chatBarsTransparent", true);
    public static final Prefs.IntPref chatBarsOpacity = new Prefs.IntPref("chatBarsOpacity", 55);
    public static final Prefs.IntPref chatBarsScale = new Prefs.IntPref("chatBarsScale", 100);

    // FreshGram: chats & confirmations
    public static final Prefs.BoolPref confirmCall = new Prefs.BoolPref("confirmCall", false);
    public static final Prefs.BoolPref confirmSticker = new Prefs.BoolPref("confirmSticker", false);
    public static final Prefs.BoolPref confirmGif = new Prefs.BoolPref("confirmGif", false);
    public static final Prefs.BoolPref confirmVoice = new Prefs.BoolPref("confirmVoice", false);
    public static final Prefs.IntPref stickerSize = new Prefs.IntPref("stickerSize", 14);
    public static final Prefs.BoolPref hideKeyboardOnScroll = new Prefs.BoolPref("hideKeyboardOnScroll", false);
    public static final Prefs.BoolPref jumpToNextChannel = new Prefs.BoolPref("jumpToNextChannel", true);

    // FreshGram: performance presets / storage / downloads
    /** 0 custom, 1 battery, 2 balanced, 3 speed. */
    public static final Prefs.IntPref litePreset = new Prefs.IntPref("litePreset", 0);
    public static final Prefs.BoolPref cacheAutoClean = new Prefs.BoolPref("cacheAutoClean", false);
    public static final Prefs.IntPref cacheMaxSizeMb = new Prefs.IntPref("cacheMaxSizeMb", 2048);
    public static final Prefs.IntPref cacheMaxAgeDays = new Prefs.IntPref("cacheMaxAgeDays", 30);
    public static final Prefs.BoolPref cacheCleanVideo = new Prefs.BoolPref("cacheCleanVideo", true);
    public static final Prefs.BoolPref cacheCleanDocs = new Prefs.BoolPref("cacheCleanDocs", true);
    public static final Prefs.BoolPref cacheCleanAudio = new Prefs.BoolPref("cacheCleanAudio", true);
    public static final Prefs.BoolPref cacheCleanImages = new Prefs.BoolPref("cacheCleanImages", true);
    public static final Prefs.BoolPref deferDownloadsCharging = new Prefs.BoolPref("deferDownloadsCharging", false);
    public static final Prefs.BoolPref deferDownloadsWifi = new Prefs.BoolPref("deferDownloadsWifi", false);
    public static final Prefs.BoolPref disableAutoDownload = new Prefs.BoolPref("disableAutoDownload", false);
    public static final Prefs.BoolPref lazyStickerPacks = new Prefs.BoolPref("lazyStickerPacks", false);

    // Pulse: API
    public static final Prefs.BoolPref apiEnabled = new Prefs.BoolPref("apiEnabled", true);
    public static final Prefs.StringPref apiBaseUrl = new Prefs.StringPref("apiBaseUrl", "");

    // Pulse: ad blocking
    public static final Prefs.BoolPref enableAdBlock = new Prefs.BoolPref("enableAdBlock", true);
    public static final Prefs.IntPref adBlockedCount = new Prefs.IntPref("adBlockedCount", 0);

    // Pulse: appearance
    public static final Prefs.FloatPref avatarCorners = new Prefs.FloatPref("avatarCorners", 28f);
    public static final Prefs.BoolPref singleCornerRadius = new Prefs.BoolPref("singleCornerRadius", false);

    public static final Prefs.BoolPref forceSnow = new Prefs.BoolPref("forceSnow", false);
    public static final Prefs.BoolPref hideActionBarStatus = new Prefs.BoolPref("hideActionBarStatus", false);
    public static final Prefs.BoolPref centerTitle = new Prefs.BoolPref("centerTitle", false);
    public static final Prefs.BoolPref hideStories = new Prefs.BoolPref("hideStories", false);
    public static final Prefs.BoolPref hideFloatingButton = new Prefs.BoolPref("hideFloatingButton", false);
    public static final Prefs.BoolPref hideSearchBar = new Prefs.BoolPref("hideSearchBar", false);
    public static final Prefs.BoolPref senderMiniAvatars = new Prefs.BoolPref("senderMiniAvatars", false);
    public static final Prefs.IntPref titleText = new Prefs.IntPref("titleText", TitleText.DIALOG_NAME.ordinal());

    public static final Prefs.IntPref tabIcons = new Prefs.IntPref("tabIcons", TabIconsMode.TITLES_ONLY.ordinal());
    public static final Prefs.IntPref tabCounter = new Prefs.IntPref("tabCounter", TabCounterMode.ALL.ordinal());
    public static final Prefs.BoolPref hideAllChats = new Prefs.BoolPref("hideAllChats", false);

    public static final Prefs.BoolPref useSystemFonts = new Prefs.BoolPref("useSystemFonts", false);
    public static final Prefs.BoolPref useSystemEmoji = new Prefs.BoolPref("useSystemEmoji", false);

    public static final Prefs.BoolPref newLoadingStyle = new Prefs.BoolPref("newLoadingStyle", true);
    public static final Prefs.BoolPref newSliderStyle = new Prefs.BoolPref("newSliderStyle", true);
    public static final Prefs.BoolPref newSwitchStyle = new Prefs.BoolPref("newSwitchStyle", true);
    public static final Prefs.BoolPref newChatHeaderStyle = new Prefs.BoolPref("newChatHeaderStyle", false);
    public static final Prefs.BoolPref newBottomNavigationStyle = new Prefs.BoolPref("newBottomNavigationStyle", false);
    public static final Prefs.BoolPref newFabStyle = new Prefs.BoolPref("newFabStyle", false);
    public static final Prefs.BoolPref newProfileStyle = new Prefs.BoolPref("newProfileStyle", false);
    public static final Prefs.BoolPref newPlayerStyle = new Prefs.BoolPref("newPlayerStyle", false);
    public static final Prefs.BoolPref newSearchStyle = new Prefs.BoolPref("newSearchStyle", false);
    public static final Prefs.BoolPref squareFab = new Prefs.BoolPref("squareFab", true);

    public static final Prefs.BoolPref gooeyAvatarAnimation = new Prefs.BoolPref("gooeyAvatarAnimation", true);
    public static final Prefs.BoolPref customThemes = new Prefs.BoolPref("customThemes", true);

    public static final int DEFAULT_SECTION_RADIUS_DP = 20;
    public static final int SECTION_RADIUS_MAX_DP = 28;

    public static final Prefs.FloatPref sectionRadius = new Prefs.FloatPref("sectionRadius", DEFAULT_SECTION_RADIUS_DP);
    public static final Prefs.BoolPref sectionsSeparatedHeaders = new Prefs.BoolPref("sectionsSeparatedHeaders", false);
    public static final Prefs.IntPref dividerStyle = new Prefs.IntPref("dividerStyle", DividerStyle.LINE.ordinal());

    public static final Prefs.IntPref glassOutlineStyle = new Prefs.IntPref("glassOutlineStyle", GlassOutlineStyle.GLARE.ordinal());
    public static final Prefs.BoolPref glassMessageMenu = new Prefs.BoolPref("glassMessageMenu", false);
    public static final Prefs.IntPref headerBlurStyle = new Prefs.IntPref("headerBlurStyle", HeaderBlurStyle.DEFAULT.ordinal());

    private FreshGramConfig() {
    }

    public static SharedPreferences getPreferences() {
        final Context context = ApplicationLoader.applicationContext;
        if (context == null) {
            throw new IllegalStateException("ApplicationLoader.applicationContext is not initialized");
        }
        return context.getSharedPreferences(CONFIG_NAME, Context.MODE_PRIVATE);
    }

    public static TitleText getTitleText() {
        return enumByOrdinal(TitleText.values(), titleText.get(), TitleText.DIALOG_NAME);
    }

    public static TabIconsMode getTabIconsMode() {
        return enumByOrdinal(TabIconsMode.values(), tabIcons.get(), TabIconsMode.TITLES_ONLY);
    }

    public static TabCounterMode getTabCounterMode() {
        return enumByOrdinal(TabCounterMode.values(), tabCounter.get(), TabCounterMode.ALL);
    }

    public static DividerStyle getDividerStyle() {
        return enumByOrdinal(DividerStyle.values(), dividerStyle.get(), DividerStyle.LINE);
    }

    public static GlassOutlineStyle getGlassOutlineStyle() {
        return enumByOrdinal(GlassOutlineStyle.values(), glassOutlineStyle.get(), GlassOutlineStyle.GLARE);
    }

    public static HeaderBlurStyle getHeaderBlurStyle() {
        return enumByOrdinal(HeaderBlurStyle.values(), headerBlurStyle.get(), HeaderBlurStyle.DEFAULT);
    }

    public static float getSectionRadiusDp() {
        final float value = sectionRadius.get();
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            return DEFAULT_SECTION_RADIUS_DP;
        }
        return Math.max(0f, Math.min(SECTION_RADIUS_MAX_DP, value));
    }

    /**
     * Avatar corner radius in pixels, matching PulsixGram's geometry:
     * the slider is a fraction of the avatar size, 28 means fully round.
     */
    public static int getAvatarCorners(float size, boolean px, int type, boolean allowSingle) {
        final float corners = avatarCorners.get();
        if (corners <= 0f) {
            return 0;
        }
        float radius = corners * size / 56.0f;
        if (!px) {
            radius = AndroidUtilities.dp(radius);
        }
        if (!singleCornerRadius.get() || !allowSingle) {
            if (type == 1) { // AvatarDrawable.AVATAR_TYPE_FORUM
                radius = ((int) radius * 42) >> 6;
            } else if (type == 2) { // AvatarDrawable.AVATAR_TYPE_COMMUNITY
                radius = radius * 40 / 72;
            }
        }
        return (int) radius;
    }

    public static int getAvatarCorners(float size) {
        return getAvatarCorners(size, false, 0, true);
    }

    public static int getAvatarCorners(float size, boolean px) {
        return getAvatarCorners(size, px, 0, true);
    }

    private static <E> E enumByOrdinal(E[] values, int ordinal, E fallback) {
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : fallback;
    }

    public static String hashPin(String pin) {
        if (pin == null) {
            return "";
        }
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(pin.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format(java.util.Locale.US, "%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(pin.hashCode());
        }
    }

    public static boolean isExtraLockActive() {
        final String saved = extraLockHash.get();
        return extraLockEnabled.get() && saved != null && !saved.isEmpty();
    }

    public static boolean verifyExtraPin(String pin) {
        final String saved = extraLockHash.get();
        return saved != null && !saved.isEmpty() && saved.equals(hashPin(pin));
    }

    public static boolean verifyFakePin(String pin) {
        if (!fakePasscodeEnabled.get()) {
            return false;
        }
        final String saved = fakePasscodeHash.get();
        return saved != null && !saved.isEmpty() && saved.equals(hashPin(pin));
    }

    public static final class Supporter {

        public final String username;
        public final String note;

        public Supporter(String username, String note) {
            this.username = username;
            this.note = note;
        }
    }
}
