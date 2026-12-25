package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.view.View;

import org.telegram.messenger.FreshGramConfig;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

public class FreshGramBottomBarActivity extends FreshGramBasePreferencesActivity {

    private static final int ITEM_TRANSPARENT = 1;
    private static final int ITEM_FROST = 2;
    private static final int ITEM_SNOW = 3;
    private static final int ITEM_SNOW_SPEED = 4;
    private static final int ITEM_SNOW_DENSITY = 5;
    private static final int ITEM_HIDE_LABELS = 6;
    private static final int ITEM_QUICK_ACCOUNT_SWITCH = 7;
    private static final int ITEM_TAB_ORDER = 8;
    private static final int ITEM_SHOW_ALL_TABS = 9;
    private static final int ITEM_SHOW_CHATS = 10;
    private static final int ITEM_SHOW_CONTACTS = 11;
    private static final int ITEM_SHOW_SETTINGS = 12;
    private static final int ITEM_SHOW_CALLS = 13;
    private static final int ITEM_SHOW_PROFILE = 14;

    @Override
    protected CharSequence getTitle() {
        return getString(R.string.BottomBarTitle);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getString(R.string.BottomBarTitle)));

        final UItem transparent = switchItem(ITEM_TRANSPARENT, R.string.BottomBarTransparent, FreshGramConfig.bottomBarTransparent.get());
        transparent.subtext = getString(R.string.BottomBarTransparentInfo);
        items.add(transparent);

        final UItem hideLabels = switchItem(ITEM_HIDE_LABELS, R.string.BottomBarHideLabels, FreshGramConfig.bottomBarHideLabels.get());
        hideLabels.subtext = getString(R.string.BottomBarHideLabelsInfo);
        items.add(hideLabels);

        final UItem quickSwitch = switchItem(ITEM_QUICK_ACCOUNT_SWITCH, R.string.BottomBarQuickAccountSwitch, FreshGramConfig.bottomBarQuickAccountSwitch.get());
        quickSwitch.subtext = getString(R.string.BottomBarQuickAccountSwitchInfo);
        items.add(quickSwitch);

        items.add(UItem.asButton(ITEM_TAB_ORDER, getString(R.string.BottomBarTabOrder), getTabOrderSummary()));

        items.add(UItem.asHeader(getString(R.string.BottomBarTabsSection)));
        final UItem showAll = switchItem(ITEM_SHOW_ALL_TABS, R.string.BottomBarShowAllTabs, FreshGramConfig.bottomBarShowAllTabs.get());
        showAll.subtext = getString(R.string.BottomBarShowAllTabsInfo);
        items.add(showAll);

        if (!FreshGramConfig.bottomBarShowAllTabs.get()) {
            items.add(switchItem(ITEM_SHOW_CHATS, R.string.MainTabsChats, FreshGramConfig.bottomBarShowChats.get()));
            items.add(switchItem(ITEM_SHOW_CONTACTS, R.string.MainTabsContacts, FreshGramConfig.bottomBarShowContacts.get()));
            items.add(switchItem(ITEM_SHOW_SETTINGS, R.string.Settings, FreshGramConfig.bottomBarShowSettings.get()));
            items.add(switchItem(ITEM_SHOW_CALLS, R.string.MainTabsCalls, FreshGramConfig.bottomBarShowCalls.get()));
            items.add(switchItem(ITEM_SHOW_PROFILE, R.string.MainTabsProfile, FreshGramConfig.bottomBarShowProfile.get()));
        }

        final UItem frost = switchItem(ITEM_FROST, R.string.BottomBarFrost, FreshGramConfig.bottomBarFrost.get());
        frost.subtext = getString(R.string.BottomBarFrostInfo);
        items.add(frost);

        final UItem snow = switchItem(ITEM_SNOW, R.string.BottomBarSnow, FreshGramConfig.bottomBarSnow.get());
        snow.subtext = getString(R.string.BottomBarSnowInfo);
        items.add(snow);

        if (FreshGramConfig.bottomBarSnow.get()) {
            final UItem speed = UItem.asIntSlideView(10, 10,
                    FreshGramConfig.bottomBarSnowSpeed.get(), 100,
                    value -> value + "%",
                    value -> {
                        FreshGramConfig.bottomBarSnowSpeed.set(value);
                        notifyBottomBarUpdated();
                    });
            speed.id = ITEM_SNOW_SPEED;
            speed.text = getString(R.string.BottomBarSnowSpeed);
            items.add(speed);

            final UItem density = UItem.asIntSlideView(10, 10,
                    FreshGramConfig.bottomBarSnowDensity.get(), 100,
                    value -> value + "%",
                    value -> {
                        FreshGramConfig.bottomBarSnowDensity.set(value);
                        notifyBottomBarUpdated();
                    });
            density.id = ITEM_SNOW_DENSITY;
            density.text = getString(R.string.BottomBarSnowDensity);
            items.add(density);
        }

        items.add(UItem.asShadow(getString(R.string.BottomBarInfo)));
    }

    private int[] parseTabOrder() {
        String raw = FreshGramConfig.bottomBarTabOrder.get();
        int[] defaults = new int[]{0, 1, 2, 3};
        if (raw == null || raw.isEmpty()) return defaults;
        String[] parts = raw.split(",");
        if (parts.length != 4) return defaults;
        int[] parsed = new int[4];
        boolean[] seen = new boolean[4];
        for (int i = 0; i < 4; i++) {
            try {
                int v = Integer.parseInt(parts[i].trim());
                if (v < 0 || v >= 4 || seen[v]) return defaults;
                seen[v] = true;
                parsed[i] = v;
            } catch (NumberFormatException e) {
                return defaults;
            }
        }
        return parsed;
    }

    private String getSlotTitle(int slot) {
        switch (slot) {
            case 0: return getString(R.string.MainTabsChats);
            case 1: return getString(R.string.MainTabsContacts);
            case 2: return getString(R.string.Settings);
            default: return getString(R.string.MainTabsProfile);
        }
    }

    private String getTabOrderSummary() {
        int[] order = parseTabOrder();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < order.length; i++) {
            if (i > 0) sb.append(" · ");
            sb.append(getSlotTitle(order[i]));
        }
        return sb.toString();
    }

    private void showTabOrderDialog() {
        if (getParentActivity() == null) return;
        final int[] order = parseTabOrder();
        final android.widget.LinearLayout container = new android.widget.LinearLayout(getParentActivity());
        container.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = org.telegram.messenger.AndroidUtilities.dp(16);
        container.setPadding(pad, org.telegram.messenger.AndroidUtilities.dp(8), pad, org.telegram.messenger.AndroidUtilities.dp(4));

        final Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            container.removeAllViews();
            for (int i = 0; i < 4; i++) {
                final int pos = i;
                android.widget.LinearLayout row = new android.widget.LinearLayout(getParentActivity());
                row.setOrientation(android.widget.LinearLayout.HORIZONTAL);
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.setPadding(0, org.telegram.messenger.AndroidUtilities.dp(6), 0, org.telegram.messenger.AndroidUtilities.dp(6));

                android.widget.TextView label = new android.widget.TextView(getParentActivity());
                label.setText((pos + 1) + ". " + getSlotTitle(order[pos]));
                label.setTextSize(16);
                label.setTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack));
                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                row.addView(label, lp);

                android.widget.TextView up = new android.widget.TextView(getParentActivity());
                up.setText("↑");
                up.setTextSize(18);
                up.setPadding(org.telegram.messenger.AndroidUtilities.dp(12), org.telegram.messenger.AndroidUtilities.dp(6), org.telegram.messenger.AndroidUtilities.dp(12), org.telegram.messenger.AndroidUtilities.dp(6));
                up.setAlpha(pos > 0 ? 1f : 0.3f);
                up.setEnabled(pos > 0);
                up.setOnClickListener(v -> {
                    int tmp = order[pos - 1];
                    order[pos - 1] = order[pos];
                    order[pos] = tmp;
                    rebuild[0].run();
                });
                row.addView(up);

                android.widget.TextView down = new android.widget.TextView(getParentActivity());
                down.setText("↓");
                down.setTextSize(18);
                down.setPadding(org.telegram.messenger.AndroidUtilities.dp(12), org.telegram.messenger.AndroidUtilities.dp(6), org.telegram.messenger.AndroidUtilities.dp(12), org.telegram.messenger.AndroidUtilities.dp(6));
                down.setAlpha(pos < 3 ? 1f : 0.3f);
                down.setEnabled(pos < 3);
                down.setOnClickListener(v -> {
                    int tmp = order[pos + 1];
                    order[pos + 1] = order[pos];
                    order[pos] = tmp;
                    rebuild[0].run();
                });
                row.addView(down);

                container.addView(row);
            }
        };
        rebuild[0].run();

        org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity());
        builder.setTitle(getString(R.string.BottomBarTabOrder));
        builder.setView(container);
        builder.setPositiveButton(getString(R.string.Save), (d, w) -> {
            FreshGramConfig.bottomBarTabOrder.set(order[0] + "," + order[1] + "," + order[2] + "," + order[3]);
            notifyBottomBarUpdated();
            refresh();
        });
        builder.setNeutralButton(getString(R.string.BottomBarTabOrderReset), (d, w) -> {
            FreshGramConfig.bottomBarTabOrder.set("0,1,2,3");
            notifyBottomBarUpdated();
            refresh();
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ITEM_TRANSPARENT:
                FreshGramConfig.bottomBarTransparent.set(!FreshGramConfig.bottomBarTransparent.get());
                notifyBottomBarUpdated();
                refresh();
                break;
            case ITEM_HIDE_LABELS:
                FreshGramConfig.bottomBarHideLabels.set(!FreshGramConfig.bottomBarHideLabels.get());
                notifyBottomBarUpdated();
                refresh();
                break;
            case ITEM_QUICK_ACCOUNT_SWITCH:
                FreshGramConfig.bottomBarQuickAccountSwitch.set(!FreshGramConfig.bottomBarQuickAccountSwitch.get());
                notifyBottomBarUpdated();
                refresh();
                break;
            case ITEM_TAB_ORDER:
                showTabOrderDialog();
                break;
            case ITEM_SHOW_ALL_TABS:
                FreshGramConfig.bottomBarShowAllTabs.set(!FreshGramConfig.bottomBarShowAllTabs.get());
                notifyBottomBarUpdated();
                refresh();
                break;
            case ITEM_SHOW_CHATS:
                FreshGramConfig.bottomBarShowChats.set(!FreshGramConfig.bottomBarShowChats.get());
                notifyBottomBarUpdated();
                refresh();
                break;
            case ITEM_SHOW_CONTACTS:
                FreshGramConfig.bottomBarShowContacts.set(!FreshGramConfig.bottomBarShowContacts.get());
                notifyBottomBarUpdated();
                refresh();
                break;
            case ITEM_SHOW_SETTINGS:
                FreshGramConfig.bottomBarShowSettings.set(!FreshGramConfig.bottomBarShowSettings.get());
                notifyBottomBarUpdated();
                refresh();
                break;
            case ITEM_SHOW_CALLS:
                FreshGramConfig.bottomBarShowCalls.set(!FreshGramConfig.bottomBarShowCalls.get());
                notifyBottomBarUpdated();
                refresh();
                break;
            case ITEM_SHOW_PROFILE:
                FreshGramConfig.bottomBarShowProfile.set(!FreshGramConfig.bottomBarShowProfile.get());
                notifyBottomBarUpdated();
                refresh();
                break;
            case ITEM_FROST:
                FreshGramConfig.bottomBarFrost.set(!FreshGramConfig.bottomBarFrost.get());
                notifyBottomBarUpdated();
                refresh();
                break;
            case ITEM_SNOW:
                FreshGramConfig.bottomBarSnow.set(!FreshGramConfig.bottomBarSnow.get());
                notifyBottomBarUpdated();
                refresh();
                break;
            default:
                break;
        }
    }

    private void notifyBottomBarUpdated() {
        getNotificationCenter().postNotificationName(NotificationCenter.mainUserInfoChanged);
    }
}
