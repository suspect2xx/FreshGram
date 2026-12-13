package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;

import java.util.ArrayList;

/**
 * Shared skeleton for FreshGram's preference screens.
 */
public abstract class FreshGramBasePreferencesActivity extends BaseFragment {

    protected UniversalRecyclerView listView;

    protected abstract CharSequence getTitle();

    protected abstract void fillItems(ArrayList<UItem> items, UniversalAdapter adapter);

    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        onClick(item, view, position, x, y);
    }

    protected void onClick(UItem item, View view, int position, float x, float y) {
    }

    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    protected void setPinnedHeaderVisible(boolean visible, boolean animated) {
    }

    protected void toggleBooleanSettingAndRefresh(UItem item, java.util.function.Consumer<Boolean> stateSetter) {
        boolean next = !item.checked;
        stateSetter.accept(next);
        item.setChecked(next);
        refresh();
    }

    protected UItem settingItem(int id, CharSequence text) {
        return UItem.asButton(id, text);
    }

    protected UItem settingItem(int id, int iconRes, CharSequence text) {
        return UItem.asButton(id, iconRes, text);
    }

    protected UItem uButton(int id, int iconRes, CharSequence text) {
        return UItem.asButton(id, iconRes, text);
    }

    protected UItem uButton(int id, CharSequence text) {
        return UItem.asButton(id, text);
    }

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);

        if (useSimpleActionBar()) {
            simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
            simpleActionBar.setTitle(getTitle());
            simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
                @Override
                public void onItemClick(int id) {
                    if (id == -1) {
                        finishFragment();
                    }
                }
            });
        } else if (actionBar != null) {
            actionBar.setBackButtonImage(R.drawable.ic_ab_back);
            actionBar.setTitle(getTitle());
            actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
                @Override
                public void onItemClick(int id) {
                    if (id == -1) {
                        finishFragment();
                    }
                }
            });
            actionBar.createMenu();
        }

        final FrameLayout contentView = new FrameLayout(context);
        listView = new UniversalRecyclerView(this, this::fillItems, this::onItemClick, this::onLongClick);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        listView.adapter.setApplyBackground(false);
        contentView.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        fragmentView = contentView;
        return contentView;
    }

    protected void refresh() {
        if (listView != null) {
            listView.adapter.update(true);
        }
    }

    protected final UItem switchItem(int id, int textRes, boolean checked) {
        return UItem.asSwitch(id, getString(textRes)).setChecked(checked);
    }

    protected final UItem switchItem(int id, CharSequence text, boolean checked) {
        return UItem.asSwitch(id, text).setChecked(checked);
    }

    protected final UItem buttonItem(int id, CharSequence text, CharSequence value) {
        return UItem.asButton(id, text, value);
    }

    protected final void showChoices(CharSequence title, CharSequence[] choices, int selected, ChoiceCallback callback) {
        final AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(title);
        builder.setItems(choices, (dialog, which) -> {
            dialog.dismiss();
            callback.onChoice(which);
        });
        builder.setNegativeButton(getString(R.string.Cancel), null);
        builder.show();
    }

    protected interface ChoiceCallback {
        void onChoice(int index);
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Nullable
    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }
}
