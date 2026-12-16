package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.view.View;

import org.telegram.messenger.FreshGramConfig;
import org.telegram.messenger.R;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

public class FreshGramPreferencesActivity extends FreshGramBasePreferencesActivity {

    private static final int ITEM_ABOUT = 1;
    private static final int ITEM_APPEARANCE = 2;
    private static final int ITEM_CHATS = 3;
    private static final int ITEM_ADBLOCK = 4;
    private static final int ITEM_GENERAL = 5;
    private static final int ITEM_HIDE_SPONSORED = 6;
    private static final int ITEM_HIDE_PREMIUM_UPSELL = 7;
    private static final int ITEM_SECURITY = 10;
    private static final int ITEM_BOTTOM_BAR = 11;
    private static final int ITEM_PLUGINS = 12;

    @Override
    public boolean onFragmentCreate() {
        if (FreshGramConfig.fakePasscodeActive) {
            return false;
        }
        return super.onFragmentCreate();
    }

    @Override
    protected CharSequence getTitle() {
        return getString(R.string.FreshGramSettings);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("FreshGram"));
        items.add(UItem.asButton(ITEM_SECURITY, getString(R.string.Security)));
        items.add(UItem.asButton(ITEM_GENERAL, getString(R.string.General)));
        items.add(UItem.asButton(ITEM_CHATS, getString(R.string.ChatsPreferences)));
        items.add(UItem.asButton(ITEM_APPEARANCE, getString(R.string.Appearance)));
        items.add(UItem.asButton(ITEM_BOTTOM_BAR, getString(R.string.BottomBarTitle)));
        items.add(UItem.asButton(ITEM_PLUGINS, getString(R.string.Plugins)));
        items.add(switchItem(ITEM_ADBLOCK, R.string.BlockAds, FreshGramConfig.enableAdBlock.get()));
        items.add(UItem.asShadow(getString(R.string.FreshGramSettingsInfo)));

        items.add(UItem.asHeader(getString(R.string.PrivacyAndAntiAds)));
        items.add(switchItem(ITEM_HIDE_SPONSORED, R.string.HideSponsored, FreshGramConfig.hideSponsored.get()));
        items.add(switchItem(ITEM_HIDE_PREMIUM_UPSELL, R.string.HidePremiumUpsell, FreshGramConfig.hidePremiumUpsell.get()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asButton(ITEM_ABOUT, getString(R.string.AboutProject)));
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ITEM_ABOUT:
                presentFragment(new FreshGramAboutActivity());
                break;
            case ITEM_GENERAL:
                presentFragment(new FreshGramGeneralActivity());
                break;
            case ITEM_CHATS:
                presentFragment(new FreshGramChatsActivity());
                break;
            case ITEM_SECURITY:
                presentFragment(new FreshGramSecurityActivity());
                break;
            case ITEM_APPEARANCE:
                presentFragment(new FreshGramAppearanceActivity());
                break;
            case ITEM_BOTTOM_BAR:
                presentFragment(new FreshGramBottomBarActivity());
                break;
            case ITEM_PLUGINS:
                presentFragment(new com.pulsixgram.messenger.plugins.ui.PluginsActivity());
                break;
            case ITEM_ADBLOCK:
                org.telegram.messenger.adblock.backend.AdBlockManager.setEnabled(!FreshGramConfig.enableAdBlock.get(), null);
                refresh();
                break;
            case ITEM_HIDE_SPONSORED:
                FreshGramConfig.hideSponsored.set(!FreshGramConfig.hideSponsored.get());
                refresh();
                break;
            case ITEM_HIDE_PREMIUM_UPSELL:
                FreshGramConfig.hidePremiumUpsell.set(!FreshGramConfig.hidePremiumUpsell.get());
                refresh();
                break;
            default:
                break;
        }
    }
}
