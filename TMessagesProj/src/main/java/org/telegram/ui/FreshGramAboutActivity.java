package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import org.telegram.messenger.FreshGramConfig;
import org.telegram.messenger.FreshGramUpdateChecker;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalRecyclerView;

import java.util.ArrayList;

public class FreshGramAboutActivity extends BaseFragment {

    private static final int ITEM_LEAD_DEVELOPER = 1;
    private static final int ITEM_PROJECT_CHANNEL = 2;
    private static final int ITEM_PROJECT_CHAT = 3;
    private static final int ITEM_CHECK_UPDATES = 4;
    private static final int SUPPORTER_ID_BASE = 100;

    private UniversalRecyclerView listView;

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);

        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle(getString(R.string.AboutProject));
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout contentView = new FrameLayout(context);
        listView = new UniversalRecyclerView(this, this::fillItems, this::onClick, null);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        listView.adapter.setApplyBackground(false);
        contentView.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        fragmentView = contentView;
        return contentView;
    }

    private void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getString(R.string.AppName)));
        items.add(UItem.asShadow(getString(R.string.FreshGramAboutInfo)));
        items.add(UItem.asButton(ITEM_CHECK_UPDATES, getString(R.string.CheckForUpdates)));

        items.add(UItem.asHeader(getString(R.string.AboutProjectCommunity)));
        items.add(UItem.asButton(ITEM_PROJECT_CHANNEL, getString(R.string.AboutProjectChannel), "@" + FreshGramConfig.PROJECT_CHANNEL));
        items.add(UItem.asButton(ITEM_PROJECT_CHAT, getString(R.string.AboutProjectChat), "@" + FreshGramConfig.PROJECT_CHAT));

        items.add(UItem.asHeader(getString(R.string.AboutProjectDeveloper)));
        items.add(UItem.asButton(ITEM_LEAD_DEVELOPER, "@" + FreshGramConfig.LEAD_DEVELOPER));

        items.add(UItem.asHeader(getString(R.string.AboutProjectSupporters)));
        for (int i = 0; i < FreshGramConfig.SUPPORTERS.size(); i++) {
            final FreshGramConfig.Supporter supporter = FreshGramConfig.SUPPORTERS.get(i);
            items.add(UItem.asButton(SUPPORTER_ID_BASE + i, "@" + supporter.username));
            if (supporter.note != null && !supporter.note.isEmpty()) {
                items.add(UItem.asShadow(supporter.note));
            }
        }
        items.add(UItem.asShadow(null));
    }

    private void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ITEM_LEAD_DEVELOPER) {
            getMessagesController().openByUserName(FreshGramConfig.LEAD_DEVELOPER, this, 1);
        } else if (item.id == ITEM_CHECK_UPDATES) {
            FreshGramUpdateChecker.check(getParentActivity(), true);
        } else if (item.id == ITEM_PROJECT_CHANNEL) {
            getMessagesController().openByUserName(FreshGramConfig.PROJECT_CHANNEL, this, 1);
        } else if (item.id == ITEM_PROJECT_CHAT) {
            getMessagesController().openByUserName(FreshGramConfig.PROJECT_CHAT, this, 1);
        } else if (item.id >= SUPPORTER_ID_BASE) {
            final int index = item.id - SUPPORTER_ID_BASE;
            if (index >= 0 && index < FreshGramConfig.SUPPORTERS.size()) {
                getMessagesController().openByUserName(FreshGramConfig.SUPPORTERS.get(index).username, this, 1);
            }
        }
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
