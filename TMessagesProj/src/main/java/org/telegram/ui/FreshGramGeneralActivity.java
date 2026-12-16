package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.view.View;

import org.telegram.messenger.FreshGramConfig;
import org.telegram.messenger.LiteMode;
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
    private static final int ITEM_LITE_PRESET = 7;
    private static final int ITEM_CACHE_AUTO_CLEAN = 8;
    private static final int ITEM_CACHE_MAX_SIZE = 9;
    private static final int ITEM_CACHE_MAX_AGE = 10;

    private static final int[] CACHE_SIZES_MB = new int[]{512, 1024, 2048, 5120, 10240};
    private static final int[] CACHE_AGES_DAYS = new int[]{3, 7, 14, 30};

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

        final CharSequence[] presetOptions = getPresetOptions();
        final int presetIndex = Math.max(0, Math.min(3, FreshGramConfig.litePreset.get()));
        items.add(UItem.asHeader(getString(R.string.PerformanceAndCacheHeader)));
        items.add(buttonItem(ITEM_LITE_PRESET, getString(R.string.LitePreset), presetOptions[presetIndex]));
        items.add(switchItem(ITEM_CACHE_AUTO_CLEAN, R.string.CacheAutoClean, FreshGramConfig.cacheAutoClean.get()));
        if (FreshGramConfig.cacheAutoClean.get()) {
            items.add(buttonItem(ITEM_CACHE_MAX_SIZE, getString(R.string.CacheMaxSize), formatCacheSize(FreshGramConfig.cacheMaxSizeMb.get())));
            items.add(buttonItem(ITEM_CACHE_MAX_AGE, getString(R.string.CacheMaxAge), FreshGramConfig.cacheMaxAgeDays.get() + " " + getString(R.string.DaysCountShort)));
        }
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
            case ITEM_LITE_PRESET:
                showChoices(getString(R.string.LitePreset), getPresetOptions(), Math.max(0, Math.min(3, FreshGramConfig.litePreset.get())), index -> {
                    FreshGramConfig.litePreset.set(index);
                    if (index == 1) {
                        LiteMode.setAllFlags(LiteMode.PRESET_LOW);
                    } else if (index == 2) {
                        LiteMode.setAllFlags(LiteMode.PRESET_MEDIUM);
                    } else if (index == 3) {
                        LiteMode.setAllFlags(LiteMode.PRESET_HIGH);
                    }
                    refresh();
                });
                break;
            case ITEM_CACHE_AUTO_CLEAN:
                FreshGramConfig.cacheAutoClean.set(!FreshGramConfig.cacheAutoClean.get());
                refresh();
                break;
            case ITEM_CACHE_MAX_SIZE: {
                final CharSequence[] labels = new CharSequence[]{"512 MB", "1 GB", "2 GB", "5 GB", "10 GB"};
                int curIdx = 2;
                final int cur = FreshGramConfig.cacheMaxSizeMb.get();
                for (int i = 0; i < CACHE_SIZES_MB.length; i++) {
                    if (CACHE_SIZES_MB[i] == cur) {
                        curIdx = i;
                        break;
                    }
                }
                showChoices(getString(R.string.CacheMaxSize), labels, curIdx, index -> {
                    FreshGramConfig.cacheMaxSizeMb.set(CACHE_SIZES_MB[index]);
                    refresh();
                });
                break;
            }
            case ITEM_CACHE_MAX_AGE: {
                final CharSequence[] labels = new CharSequence[CACHE_AGES_DAYS.length];
                int curIdx = 3;
                final int cur = FreshGramConfig.cacheMaxAgeDays.get();
                for (int i = 0; i < CACHE_AGES_DAYS.length; i++) {
                    labels[i] = CACHE_AGES_DAYS[i] + " " + getString(R.string.DaysCountShort);
                    if (CACHE_AGES_DAYS[i] == cur) {
                        curIdx = i;
                    }
                }
                showChoices(getString(R.string.CacheMaxAge), labels, curIdx, index -> {
                    FreshGramConfig.cacheMaxAgeDays.set(CACHE_AGES_DAYS[index]);
                    refresh();
                });
                break;
            }
            default:
                break;
        }
    }

    private CharSequence[] getPresetOptions() {
        return new CharSequence[]{
                getString(R.string.LitePresetCustom),
                getString(R.string.LitePresetBattery),
                getString(R.string.LitePresetBalanced),
                getString(R.string.LitePresetSpeed)
        };
    }

    private String formatCacheSize(int mb) {
        if (mb >= 1024) {
            return (mb / 1024) + " GB";
        }
        return mb + " MB";
    }
}
