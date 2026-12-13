package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.view.View;

import org.telegram.messenger.FreshGramConfig;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

public class FreshGramGeneralActivity extends FreshGramBasePreferencesActivity {

    private static final int ITEM_DOWNLOAD_BOOST = 1;
    private static final int ITEM_UPLOAD_BOOST = 2;
    private static final int ITEM_HIDE_PHONE = 3;
    private static final int ITEM_SHOW_ID_DC = 4;
    private static final int ITEM_TIME_SECONDS = 5;
    private static final int ITEM_DISABLE_ROUNDING = 6;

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
        return getString(R.string.General);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        final CharSequence[] boostOptions = new CharSequence[]{
                getString(R.string.DownloadSpeedBoostOff),
                getString(R.string.DownloadSpeedBoostOn),
                getString(R.string.DownloadSpeedBoostExtreme)
        };
        final CharSequence[] idOptions = new CharSequence[]{
                getString(R.string.ShowIdAndDcHide),
                "Telegram API",
                "Bot API"
        };

        final int dlBoost = Math.max(0, Math.min(2, FreshGramConfig.downloadSpeedBoost.get()));
        final int idMode = Math.max(0, Math.min(2, FreshGramConfig.showIdAndDc.get()));

        items.add(UItem.asHeader(getString(R.string.General)));
        items.add(buttonItem(ITEM_DOWNLOAD_BOOST, getString(R.string.DownloadSpeedBoost), boostOptions[dlBoost]));
        items.add(switchItem(ITEM_UPLOAD_BOOST, R.string.UploadSpeedBoost, FreshGramConfig.uploadSpeedBoost.get()));
        items.add(UItem.asShadow(null));

        items.add(switchItem(ITEM_HIDE_PHONE, R.string.HidePhoneNumber, FreshGramConfig.hidePhoneNumber.get()));
        items.add(buttonItem(ITEM_SHOW_ID_DC, getString(R.string.ShowIdAndDc), idOptions[idMode]));
        items.add(switchItem(ITEM_TIME_SECONDS, R.string.FormatTimeWithSeconds, FreshGramConfig.formatTimeWithSeconds.get()));
        items.add(switchItem(ITEM_DISABLE_ROUNDING, R.string.DisableNumberRounding, FreshGramConfig.disableNumberRounding.get()));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ITEM_DOWNLOAD_BOOST:
                showChoices(getString(R.string.DownloadSpeedBoost), new CharSequence[]{
                        getString(R.string.DownloadSpeedBoostOff),
                        getString(R.string.DownloadSpeedBoostOn),
                        getString(R.string.DownloadSpeedBoostExtreme)
                }, Math.max(0, Math.min(2, FreshGramConfig.downloadSpeedBoost.get())), index -> {
                    FreshGramConfig.downloadSpeedBoost.set(index);
                    refresh();
                });
                break;
            case ITEM_UPLOAD_BOOST:
                FreshGramConfig.uploadSpeedBoost.set(!FreshGramConfig.uploadSpeedBoost.get());
                refresh();
                break;
            case ITEM_HIDE_PHONE:
                FreshGramConfig.hidePhoneNumber.set(!FreshGramConfig.hidePhoneNumber.get());
                needsRebuild = true;
                refresh();
                break;
            case ITEM_SHOW_ID_DC:
                showChoices(getString(R.string.ShowIdAndDc), new CharSequence[]{
                        getString(R.string.ShowIdAndDcHide),
                        "Telegram API",
                        "Bot API"
                }, Math.max(0, Math.min(2, FreshGramConfig.showIdAndDc.get())), index -> {
                    FreshGramConfig.showIdAndDc.set(index);
                    needsRebuild = true;
                    refresh();
                });
                break;
            case ITEM_TIME_SECONDS:
                FreshGramConfig.formatTimeWithSeconds.set(!FreshGramConfig.formatTimeWithSeconds.get());
                LocaleController.getInstance().recreateFormatters();
                needsRebuild = true;
                refresh();
                break;
            case ITEM_DISABLE_ROUNDING:
                FreshGramConfig.disableNumberRounding.set(!FreshGramConfig.disableNumberRounding.get());
                needsRebuild = true;
                refresh();
                break;
            default:
                break;
        }
    }
}
