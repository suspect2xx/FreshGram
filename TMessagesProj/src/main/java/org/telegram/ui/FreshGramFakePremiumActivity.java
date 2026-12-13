package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.view.View;

import org.telegram.messenger.FreshGramConfig;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

public class FreshGramFakePremiumActivity extends FreshGramBasePreferencesActivity {

    private static final int ITEM_VISUAL = 1;
    private static final int ITEM_CROWN = 2;
    private static final int ITEM_FRAME = 3;
    private static final int ITEM_GRADIENT = 4;
    private static final int ITEM_EMOJI = 5;
    private static final int ITEM_ALL_USERS = 6;

    @Override
    protected CharSequence getTitle() {
        return getString(R.string.PulseFakePremium);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(switchItem(ITEM_VISUAL, R.string.FakePremiumVisual, FreshGramConfig.fakePremiumVisual.get()));
        items.add(switchItem(ITEM_CROWN, R.string.FakePremiumCrown, FreshGramConfig.fakePremiumCrown.get()));
        items.add(switchItem(ITEM_FRAME, R.string.FakePremiumFrame, FreshGramConfig.fakePremiumFrame.get()));
        items.add(switchItem(ITEM_GRADIENT, R.string.FakePremiumGradient, FreshGramConfig.fakePremiumGradient.get()));
        items.add(switchItem(ITEM_EMOJI, R.string.FakePremiumEmoji, FreshGramConfig.fakePremiumEmoji.get()));
        items.add(switchItem(ITEM_ALL_USERS, R.string.FakePremiumAllUsers, FreshGramConfig.fakePremiumAllUsers.get()));
        items.add(UItem.asShadow(getString(R.string.FakePremiumInfo)));
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ITEM_VISUAL:
                FreshGramConfig.fakePremiumVisual.set(!FreshGramConfig.fakePremiumVisual.get());
                break;
            case ITEM_CROWN:
                FreshGramConfig.fakePremiumCrown.set(!FreshGramConfig.fakePremiumCrown.get());
                break;
            case ITEM_FRAME:
                FreshGramConfig.fakePremiumFrame.set(!FreshGramConfig.fakePremiumFrame.get());
                break;
            case ITEM_GRADIENT:
                FreshGramConfig.fakePremiumGradient.set(!FreshGramConfig.fakePremiumGradient.get());
                break;
            case ITEM_EMOJI:
                FreshGramConfig.fakePremiumEmoji.set(!FreshGramConfig.fakePremiumEmoji.get());
                break;
            case ITEM_ALL_USERS:
                FreshGramConfig.fakePremiumAllUsers.set(!FreshGramConfig.fakePremiumAllUsers.get());
                break;
            default:
                return;
        }
        getNotificationCenter().postNotificationName(NotificationCenter.currentUserPremiumStatusChanged);
        refresh();
    }
}
