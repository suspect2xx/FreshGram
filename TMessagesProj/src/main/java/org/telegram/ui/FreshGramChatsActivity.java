package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.view.View;

import org.telegram.messenger.FreshGramConfig;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.Components.SwipeGestureSettingsView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

public class FreshGramChatsActivity extends FreshGramBasePreferencesActivity {

    private static final int ITEM_SWIPE_ACTION = 1;
    private static final int ITEM_CONFIRM_CALL = 2;
    private static final int ITEM_CONFIRM_STICKER = 3;
    private static final int ITEM_CONFIRM_GIF = 4;
    private static final int ITEM_CONFIRM_VOICE = 5;
    private static final int ITEM_STICKER_SIZE = 6;
    private static final int ITEM_HIDE_KEYBOARD_SCROLL = 7;
    private static final int ITEM_JUMP_NEXT_CHANNEL = 8;

    private static final int[] STICKER_SIZES = new int[]{8, 11, 14, 17, 20};

    private boolean needsRebuild;

    @Override
    public void onFragmentDestroy() {
        if (needsRebuild && parentLayout != null) {
            parentLayout.rebuildAllFragmentViews(false, false);
        }
        super.onFragmentDestroy();
    }

    @Override
    protected CharSequence getTitle() {
        return getString(R.string.ChatsPreferences);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        final CharSequence[] swipeOptions = getSwipeOptions();
        final int currentSwipe = Math.max(0, Math.min(swipeOptions.length - 1, SharedConfig.getChatSwipeAction(currentAccount)));

        items.add(UItem.asHeader(getString(R.string.ChatListSwipeAction)));
        items.add(buttonItem(ITEM_SWIPE_ACTION, getString(R.string.ChatListSwipeAction), swipeOptions[currentSwipe]));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(getString(R.string.ConfirmationsHeader)));
        items.add(switchItem(ITEM_CONFIRM_CALL, R.string.ConfirmCall, FreshGramConfig.confirmCall.get()));
        items.add(switchItem(ITEM_CONFIRM_STICKER, R.string.ConfirmSticker, FreshGramConfig.confirmSticker.get()));
        items.add(switchItem(ITEM_CONFIRM_GIF, R.string.ConfirmGif, FreshGramConfig.confirmGif.get()));
        items.add(switchItem(ITEM_CONFIRM_VOICE, R.string.ConfirmVoice, FreshGramConfig.confirmVoice.get()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(getString(R.string.ChatsBehaviorHeader)));
        items.add(buttonItem(ITEM_STICKER_SIZE, getString(R.string.StickerSize), getStickerSizeLabel()));
        items.add(switchItem(ITEM_HIDE_KEYBOARD_SCROLL, R.string.HideKeyboardOnScroll, FreshGramConfig.hideKeyboardOnScroll.get()));
        items.add(switchItem(ITEM_JUMP_NEXT_CHANNEL, R.string.JumpToNextChannel, FreshGramConfig.jumpToNextChannel.get()));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ITEM_SWIPE_ACTION: {
                final CharSequence[] swipeOptions = getSwipeOptions();
                final int current = Math.max(0, Math.min(swipeOptions.length - 1, SharedConfig.getChatSwipeAction(currentAccount)));
                showChoices(getString(R.string.ChatListSwipeAction), swipeOptions, current, index -> {
                    SharedConfig.updateChatListSwipeSetting(index);
                    refresh();
                });
                break;
            }
            case ITEM_CONFIRM_CALL:
                FreshGramConfig.confirmCall.set(!FreshGramConfig.confirmCall.get());
                refresh();
                break;
            case ITEM_CONFIRM_STICKER:
                FreshGramConfig.confirmSticker.set(!FreshGramConfig.confirmSticker.get());
                refresh();
                break;
            case ITEM_CONFIRM_GIF:
                FreshGramConfig.confirmGif.set(!FreshGramConfig.confirmGif.get());
                refresh();
                break;
            case ITEM_CONFIRM_VOICE:
                FreshGramConfig.confirmVoice.set(!FreshGramConfig.confirmVoice.get());
                refresh();
                break;
            case ITEM_STICKER_SIZE: {
                final CharSequence[] labels = new CharSequence[]{
                        getString(R.string.StickerSizeSmall),
                        getString(R.string.StickerSizeMedium),
                        getString(R.string.StickerSizeDefault),
                        getString(R.string.StickerSizeLarge),
                        getString(R.string.StickerSizeExtraLarge)
                };
                int currentIdx = 2;
                final int cur = FreshGramConfig.stickerSize.get();
                for (int i = 0; i < STICKER_SIZES.length; i++) {
                    if (STICKER_SIZES[i] == cur) {
                        currentIdx = i;
                        break;
                    }
                }
                showChoices(getString(R.string.StickerSize), labels, currentIdx, index -> {
                    FreshGramConfig.stickerSize.set(STICKER_SIZES[index]);
                    needsRebuild = true;
                    refresh();
                });
                break;
            }
            case ITEM_HIDE_KEYBOARD_SCROLL:
                FreshGramConfig.hideKeyboardOnScroll.set(!FreshGramConfig.hideKeyboardOnScroll.get());
                refresh();
                break;
            case ITEM_JUMP_NEXT_CHANNEL:
                FreshGramConfig.jumpToNextChannel.set(!FreshGramConfig.jumpToNextChannel.get());
                refresh();
                break;
            default:
                break;
        }
    }

    private CharSequence[] getSwipeOptions() {
        return new CharSequence[]{
                getString(R.string.SwipeSettingsPin),
                getString(R.string.SwipeSettingsRead),
                getString(R.string.SwipeSettingsArchive),
                getString(R.string.SwipeSettingsMute),
                getString(R.string.SwipeSettingsDelete),
                getString(R.string.SwipeSettingsFolders)
        };
    }

    private CharSequence getStickerSizeLabel() {
        final int cur = FreshGramConfig.stickerSize.get();
        if (cur <= 9) return getString(R.string.StickerSizeSmall);
        if (cur <= 12) return getString(R.string.StickerSizeMedium);
        if (cur <= 15) return getString(R.string.StickerSizeDefault);
        if (cur <= 18) return getString(R.string.StickerSizeLarge);
        return getString(R.string.StickerSizeExtraLarge);
    }
}
