package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.os.Build;
import android.view.View;

import org.telegram.messenger.FreshGramConfig;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

/**
 * Port of PulsixGram's Appearance tab. App icon/icon pack, App Navigation and
 * Pill Stack screens are not part of this build; every other row is wired.
 */
public class FreshGramAppearanceActivity extends FreshGramBasePreferencesActivity {

    private boolean needsRebuild;

    private static final int ITEM_AVATAR_CORNERS = 1;
    private static final int ITEM_SINGLE_CORNER_RADIUS = 2;
    private static final int ITEM_FORCE_SNOW = 3;
    private static final int ITEM_HIDE_ACTION_BAR_STATUS = 4;
    private static final int ITEM_CENTER_TITLE = 5;
    private static final int ITEM_HIDE_STORIES = 6;
    private static final int ITEM_HIDE_FLOATING_BUTTON = 7;
    private static final int ITEM_HIDE_SEARCH_BAR = 8;
    private static final int ITEM_SENDER_MINI_AVATARS = 9;
    private static final int ITEM_ACTION_BAR_TITLE = 10;
    private static final int ITEM_TAB_ICONS = 11;
    private static final int ITEM_TAB_COUNTER = 12;
    private static final int ITEM_HIDE_ALL_CHATS = 13;
    private static final int ITEM_USE_SYSTEM_FONTS = 14;
    private static final int ITEM_USE_SYSTEM_EMOJI = 15;
    private static final int ITEM_MD3_LOADING = 16;
    private static final int ITEM_MD3_SLIDER = 17;
    private static final int ITEM_MD3_SWITCH = 18;
    private static final int ITEM_MD3_CHAT_HEADER = 19;
    private static final int ITEM_MD3_FAB = 20;
    private static final int ITEM_GOOEY = 21;
    private static final int ITEM_CUSTOM_THEMES = 22;
    private static final int ITEM_SECTION_RADIUS = 23;
    private static final int ITEM_SEPARATED_HEADERS = 24;
    private static final int ITEM_DIVIDER_STYLE = 25;
    private static final int ITEM_GLASS_OUTLINE = 26;
    private static final int ITEM_GLASS_MESSAGE_MENU = 27;
    private static final int ITEM_HEADER_BLUR = 28;
    private static final int ITEM_CHAT_BARS_LIQUID_GLASS = 29;
    private static final int ITEM_CHAT_BARS_TRANSPARENT = 30;
    private static final int ITEM_CHAT_BARS_SCALE = 31;
    private static final int ITEM_CHAT_BARS_OPACITY = 32;

    @Override
    public void onFragmentDestroy() {
        if (needsRebuild && parentLayout != null) {
            parentLayout.rebuildAllFragmentViews(false, false);
        }
        super.onFragmentDestroy();
    }

    @Override
    protected CharSequence getTitle() {
        return getString(R.string.Appearance);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        final CharSequence[] titleTexts = new CharSequence[]{
                getString(R.string.ActionBarTitleName),
                getString(R.string.Username),
                getString(R.string.AppName)
        };
        final CharSequence[] tabIconOptions = new CharSequence[]{
                getString(R.string.TabTitleStyleTextWithIcons),
                getString(R.string.TabTitleStyleTextOnly),
                getString(R.string.TabTitleStyleIconsOnly)
        };
        final CharSequence[] tabCounterOptions = new CharSequence[]{
                getString(R.string.FilterAllChats),
                getString(R.string.TabCounterUnmuted),
                getString(R.string.BlurOff)
        };
        final CharSequence[] dividerOptions = new CharSequence[]{
                getString(R.string.DividerStyleHidden),
                getString(R.string.DividerStyleLine),
                getString(R.string.DividerStyleSegments)
        };
        final CharSequence[] glassOutlineOptions = new CharSequence[]{
                getString(R.string.GlassOutlineGlare),
                getString(R.string.GlassOutlineSolid),
                getString(R.string.GlassOutlineHidden)
        };
        final CharSequence[] headerBlurOptions = new CharSequence[]{
                getString(R.string.HeaderBlurDefault),
                getString(R.string.HeaderBlurProgressive),
                getString(R.string.HeaderBlurFade)
        };

        final UItem avatarCorners = UItem.asIntSlideView(0, 0,
                Math.round(FreshGramConfig.avatarCorners.get()), 28,
                value -> value == 0 ? getString(R.string.BlurOff) : value == 28 ? getString(R.string.PredictiveBackMax) : value + " dp",
                value -> {
                    FreshGramConfig.avatarCorners.set((float) value);
                    needsRebuild = true;
                    refresh();
                });
        avatarCorners.id = ITEM_AVATAR_CORNERS;
        avatarCorners.text = getString(R.string.AvatarCorners);
        items.add(avatarCorners);
        items.add(switchItem(ITEM_SINGLE_CORNER_RADIUS, R.string.SingleCornerRadius, FreshGramConfig.singleCornerRadius.get()));
        items.add(UItem.asShadow(getString(R.string.SingleCornerRadiusInfo)));

        items.add(UItem.asHeader(getString(R.string.ListOfChats)));
        final UItem forceSnow = switchItem(ITEM_FORCE_SNOW, R.string.ForceSnow, FreshGramConfig.forceSnow.get());
        forceSnow.subtext = getString(R.string.ForceSnowInfo);
        items.add(forceSnow);
        items.add(switchItem(ITEM_HIDE_ACTION_BAR_STATUS, R.string.HideActionBarStatus, FreshGramConfig.hideActionBarStatus.get()));
        items.add(switchItem(ITEM_CENTER_TITLE, R.string.CenterTitle, FreshGramConfig.centerTitle.get()));
        items.add(switchItem(ITEM_HIDE_STORIES, R.string.HideStories, FreshGramConfig.hideStories.get()));
        items.add(switchItem(ITEM_HIDE_FLOATING_BUTTON, R.string.HideFloatingButton, FreshGramConfig.hideFloatingButton.get()));
        items.add(switchItem(ITEM_HIDE_SEARCH_BAR, R.string.HideDialogsSearchBar, FreshGramConfig.hideSearchBar.get()));
        items.add(switchItem(ITEM_SENDER_MINI_AVATARS, R.string.SenderMiniAvatars, FreshGramConfig.senderMiniAvatars.get()));
        items.add(buttonItem(ITEM_ACTION_BAR_TITLE, getString(R.string.ActionBarTitle), titleTexts[FreshGramConfig.getTitleText().ordinal()]));
        items.add(UItem.asShadow(getString(R.string.ListOfChatsInfo)));

        items.add(UItem.asHeader(getString(R.string.Filters)));
        items.add(buttonItem(ITEM_TAB_ICONS, getString(R.string.TabTitleStyle), tabIconOptions[FreshGramConfig.getTabIconsMode().ordinal()]));
        items.add(buttonItem(ITEM_TAB_COUNTER, getString(R.string.TabCounter), tabCounterOptions[FreshGramConfig.getTabCounterMode().ordinal()]));
        items.add(switchItem(ITEM_HIDE_ALL_CHATS, org.telegram.messenger.LocaleController.formatString(R.string.HideAllChats, getString(R.string.FilterAllChats)), FreshGramConfig.hideAllChats.get()));
        items.add(UItem.asShadow(getString(R.string.FoldersInfo)));

        items.add(UItem.asHeader(getString(R.string.Appearance)));
        items.add(switchItem(ITEM_USE_SYSTEM_FONTS, R.string.UseSystemFonts, FreshGramConfig.useSystemFonts.get()));
        items.add(switchItem(ITEM_USE_SYSTEM_EMOJI, R.string.UseSystemEmoji, SharedConfig.useSystemEmoji));

        items.add(UItem.asHeader(getString(R.string.MaterialDesign3)));
        items.add(switchItem(ITEM_MD3_LOADING, R.string.NewLoadingStyle, FreshGramConfig.newLoadingStyle.get()));
        items.add(switchItem(ITEM_MD3_SLIDER, R.string.NewSliderStyle, FreshGramConfig.newSliderStyle.get()));
        items.add(switchItem(ITEM_MD3_SWITCH, R.string.NewSwitchStyle, FreshGramConfig.newSwitchStyle.get()));
        items.add(switchItem(ITEM_MD3_CHAT_HEADER, R.string.ChatHeader, FreshGramConfig.newChatHeaderStyle.get()));
        items.add(switchItem(ITEM_MD3_FAB, R.string.NewFabStyle, FreshGramConfig.newFabStyle.get()));
        items.add(switchItem(ITEM_GOOEY, R.string.GooeyAvatarAnimation, FreshGramConfig.gooeyAvatarAnimation.get()));
        items.add(switchItem(ITEM_CUSTOM_THEMES, R.string.CustomChatThemes, FreshGramConfig.customThemes.get()));
        items.add(UItem.asShadow(getString(R.string.CustomChatThemesInfo)));

        items.add(UItem.asHeader(getString(R.string.Sections)));
        final UItem sectionRadius = UItem.asIntSlideView(0, 0,
                Math.round(FreshGramConfig.getSectionRadiusDp()), FreshGramConfig.SECTION_RADIUS_MAX_DP,
                value -> value == 0 ? getString(R.string.BlurOff) : value == FreshGramConfig.SECTION_RADIUS_MAX_DP ? getString(R.string.PredictiveBackMax) : value + " dp",
                value -> {
                    FreshGramConfig.sectionRadius.set((float) value);
                    needsRebuild = true;
                    if (listView != null) {
                        listView.setSections();
                        listView.invalidateItemDecorations();
                    }
                    refresh();
                });
        sectionRadius.id = ITEM_SECTION_RADIUS;
        sectionRadius.text = getString(R.string.Sections);
        items.add(sectionRadius);
        final UItem separatedHeaders = switchItem(ITEM_SEPARATED_HEADERS, R.string.SeparateHeaders, FreshGramConfig.sectionsSeparatedHeaders.get());
        separatedHeaders.setEnabled(FreshGramConfig.getDividerStyle() != FreshGramConfig.DividerStyle.SEGMENTS);
        items.add(separatedHeaders);
        items.add(buttonItem(ITEM_DIVIDER_STYLE, getString(R.string.DividerStyle), dividerOptions[FreshGramConfig.getDividerStyle().ordinal()]));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(getString(R.string.BlurOptions)));
        items.add(buttonItem(ITEM_GLASS_OUTLINE, getString(R.string.GlassOutlineStyle), glassOutlineOptions[FreshGramConfig.getGlassOutlineStyle().ordinal()]));
        final UItem glassMessageMenu = switchItem(ITEM_GLASS_MESSAGE_MENU, R.string.GlassMessageMenu, FreshGramConfig.glassMessageMenu.get());
        glassMessageMenu.subtext = getString(R.string.GlassMessageMenuInfo);
        items.add(glassMessageMenu);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            items.add(buttonItem(ITEM_HEADER_BLUR, getString(R.string.HeaderBlurStyle), headerBlurOptions[FreshGramConfig.getHeaderBlurStyle().ordinal()]));
        }
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(getString(R.string.ChatBarsSection)));
        final UItem chatLiquidGlass = switchItem(ITEM_CHAT_BARS_LIQUID_GLASS, R.string.ChatBarsLiquidGlass, FreshGramConfig.chatBarsLiquidGlass.get());
        chatLiquidGlass.subtext = getString(R.string.ChatBarsLiquidGlassInfo);
        items.add(chatLiquidGlass);

        final UItem chatTransparent = switchItem(ITEM_CHAT_BARS_TRANSPARENT, R.string.ChatBarsTransparent, FreshGramConfig.chatBarsTransparent.get());
        chatTransparent.subtext = getString(R.string.ChatBarsTransparentInfo);
        items.add(chatTransparent);

        if (FreshGramConfig.chatBarsTransparent.get()) {
            final UItem chatOpacity = UItem.asIntSlideView(10, 5,
                    FreshGramConfig.chatBarsOpacity.get(), 100,
                    value -> value + "%",
                    value -> {
                        FreshGramConfig.chatBarsOpacity.set(value);
                        needsRebuild = true;
                    });
            chatOpacity.id = ITEM_CHAT_BARS_OPACITY;
            chatOpacity.text = getString(R.string.ChatBarsOpacity);
            items.add(chatOpacity);
        }

        final UItem chatScale = UItem.asIntSlideView(80, 5,
                FreshGramConfig.chatBarsScale.get(), 120,
                value -> value + "%",
                value -> {
                    FreshGramConfig.chatBarsScale.set(value);
                    needsRebuild = true;
                });
        chatScale.id = ITEM_CHAT_BARS_SCALE;
        chatScale.text = getString(R.string.ChatBarsScale);
        items.add(chatScale);
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        needsRebuild = true;
        switch (item.id) {
            case ITEM_SINGLE_CORNER_RADIUS:
                FreshGramConfig.singleCornerRadius.set(!FreshGramConfig.singleCornerRadius.get());
                refresh();
                break;
            case ITEM_FORCE_SNOW:
                FreshGramConfig.forceSnow.set(!FreshGramConfig.forceSnow.get());
                refresh();
                break;
            case ITEM_HIDE_ACTION_BAR_STATUS:
                FreshGramConfig.hideActionBarStatus.set(!FreshGramConfig.hideActionBarStatus.get());
                refresh();
                break;
            case ITEM_CENTER_TITLE:
                FreshGramConfig.centerTitle.set(!FreshGramConfig.centerTitle.get());
                refresh();
                break;
            case ITEM_HIDE_STORIES:
                FreshGramConfig.hideStories.set(!FreshGramConfig.hideStories.get());
                getNotificationCenter().postNotificationName(NotificationCenter.storiesEnabledUpdate);
                refresh();
                break;
            case ITEM_HIDE_FLOATING_BUTTON:
                FreshGramConfig.hideFloatingButton.set(!FreshGramConfig.hideFloatingButton.get());
                refresh();
                break;
            case ITEM_HIDE_SEARCH_BAR:
                FreshGramConfig.hideSearchBar.set(!FreshGramConfig.hideSearchBar.get());
                refresh();
                break;
            case ITEM_SENDER_MINI_AVATARS:
                FreshGramConfig.senderMiniAvatars.set(!FreshGramConfig.senderMiniAvatars.get());
                refresh();
                break;
            case ITEM_ACTION_BAR_TITLE:
                showChoices(getString(R.string.ActionBarTitle), new CharSequence[]{
                        getString(R.string.ActionBarTitleName),
                        getString(R.string.Username),
                        getString(R.string.AppName)
                }, FreshGramConfig.getTitleText().ordinal(), index -> {
                    FreshGramConfig.titleText.set(index);
                    getNotificationCenter().postNotificationName(NotificationCenter.currentUserPremiumStatusChanged);
                    refresh();
                });
                break;
            case ITEM_TAB_ICONS:
                showChoices(getString(R.string.TabTitleStyle), new CharSequence[]{
                        getString(R.string.TabTitleStyleTextWithIcons),
                        getString(R.string.TabTitleStyleTextOnly),
                        getString(R.string.TabTitleStyleIconsOnly)
                }, FreshGramConfig.getTabIconsMode().ordinal(), index -> {
                    FreshGramConfig.tabIcons.set(index);
                    getNotificationCenter().postNotificationName(NotificationCenter.dialogFiltersUpdated);
                    refresh();
                });
                break;
            case ITEM_TAB_COUNTER:
                showChoices(getString(R.string.TabCounter), new CharSequence[]{
                        getString(R.string.FilterAllChats),
                        getString(R.string.TabCounterUnmuted),
                        getString(R.string.BlurOff)
                }, FreshGramConfig.getTabCounterMode().ordinal(), index -> {
                    FreshGramConfig.tabCounter.set(index);
                    getNotificationCenter().postNotificationName(NotificationCenter.dialogFiltersUpdated);
                    refresh();
                });
                break;
            case ITEM_HIDE_ALL_CHATS:
                FreshGramConfig.hideAllChats.set(!FreshGramConfig.hideAllChats.get());
                getNotificationCenter().postNotificationName(NotificationCenter.dialogFiltersUpdated);
                getNotificationCenter().postNotificationName(NotificationCenter.mainUserInfoChanged);
                refresh();
                break;
            case ITEM_USE_SYSTEM_FONTS:
                FreshGramConfig.useSystemFonts.set(!FreshGramConfig.useSystemFonts.get());
                org.telegram.messenger.AndroidUtilities.clearTypefaceCache();
                refresh();
                break;
            case ITEM_USE_SYSTEM_EMOJI:
                SharedConfig.toggleUseSystemEmoji();
                refresh();
                break;
            case ITEM_MD3_LOADING:
                FreshGramConfig.newLoadingStyle.set(!FreshGramConfig.newLoadingStyle.get());
                refresh();
                break;
            case ITEM_MD3_SLIDER:
                FreshGramConfig.newSliderStyle.set(!FreshGramConfig.newSliderStyle.get());
                refresh();
                break;
            case ITEM_MD3_SWITCH:
                FreshGramConfig.newSwitchStyle.set(!FreshGramConfig.newSwitchStyle.get());
                refresh();
                break;
            case ITEM_MD3_CHAT_HEADER:
                FreshGramConfig.newChatHeaderStyle.set(!FreshGramConfig.newChatHeaderStyle.get());
                refresh();
                break;
            case ITEM_MD3_FAB:
                FreshGramConfig.newFabStyle.set(!FreshGramConfig.newFabStyle.get());
                refresh();
                break;
            case ITEM_GOOEY:
                FreshGramConfig.gooeyAvatarAnimation.set(!FreshGramConfig.gooeyAvatarAnimation.get());
                refresh();
                break;
            case ITEM_CUSTOM_THEMES:
                FreshGramConfig.customThemes.set(!FreshGramConfig.customThemes.get());
                refresh();
                break;
            case ITEM_SEPARATED_HEADERS:
                if (FreshGramConfig.getDividerStyle() == FreshGramConfig.DividerStyle.SEGMENTS) {
                    return;
                }
                FreshGramConfig.sectionsSeparatedHeaders.set(!FreshGramConfig.sectionsSeparatedHeaders.get());
                if (listView != null) {
                    listView.invalidateItemDecorations();
                }
                refresh();
                break;
            case ITEM_DIVIDER_STYLE:
                showChoices(getString(R.string.DividerStyle), new CharSequence[]{
                        getString(R.string.DividerStyleHidden),
                        getString(R.string.DividerStyleLine),
                        getString(R.string.DividerStyleSegments)
                }, FreshGramConfig.getDividerStyle().ordinal(), index -> {
                    FreshGramConfig.dividerStyle.set(index);
                    if (FreshGramConfig.getDividerStyle() == FreshGramConfig.DividerStyle.SEGMENTS) {
                        FreshGramConfig.sectionsSeparatedHeaders.set(true);
                    }
                    if (listView != null) {
                        listView.invalidate();
                        listView.invalidateItemDecorations();
                    }
                    refresh();
                });
                break;
            case ITEM_GLASS_OUTLINE:
                showChoices(getString(R.string.GlassOutlineStyle), new CharSequence[]{
                        getString(R.string.GlassOutlineGlare),
                        getString(R.string.GlassOutlineSolid),
                        getString(R.string.GlassOutlineHidden)
                }, FreshGramConfig.getGlassOutlineStyle().ordinal(), index -> {
                    FreshGramConfig.glassOutlineStyle.set(index);
                    refresh();
                });
                break;
            case ITEM_GLASS_MESSAGE_MENU:
                FreshGramConfig.glassMessageMenu.set(!FreshGramConfig.glassMessageMenu.get());
                if (FreshGramConfig.glassMessageMenu.get() && !SharedConfig.chatBlurEnabled()) {
                    org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity());
                    builder.setTitle(getString(R.string.GlassMessageMenu));
                    builder.setMessage(getString(R.string.GlassMessageMenuBlurOff));
                    builder.setPositiveButton(getString(R.string.Enable), (dialog, which) -> SharedConfig.toggleChatBlur());
                    builder.setNegativeButton(getString(R.string.Cancel), null);
                    builder.show();
                }
                refresh();
                break;
            case ITEM_HEADER_BLUR:
                showChoices(getString(R.string.HeaderBlurStyle), new CharSequence[]{
                        getString(R.string.HeaderBlurDefault),
                        getString(R.string.HeaderBlurProgressive),
                        getString(R.string.HeaderBlurFade)
                }, FreshGramConfig.getHeaderBlurStyle().ordinal(), index -> {
                    FreshGramConfig.headerBlurStyle.set(index);
                    refresh();
                });
                break;
            case ITEM_CHAT_BARS_LIQUID_GLASS:
                FreshGramConfig.chatBarsLiquidGlass.set(!FreshGramConfig.chatBarsLiquidGlass.get());
                refresh();
                break;
            case ITEM_CHAT_BARS_TRANSPARENT:
                FreshGramConfig.chatBarsTransparent.set(!FreshGramConfig.chatBarsTransparent.get());
                refresh();
                break;
            default:
                break;
        }
    }
}
