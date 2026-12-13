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

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ITEM_TRANSPARENT:
                FreshGramConfig.bottomBarTransparent.set(!FreshGramConfig.bottomBarTransparent.get());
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
