package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.SimpleTextView;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeDescription;
import org.telegram.ui.Components.AppleHelloView;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RLottieDrawable;
import org.telegram.ui.Components.RLottieImageView;
import org.telegram.ui.Components.ScaleStateListAnimator;
import org.telegram.ui.Components.SimpleThemeDescription;

import java.util.ArrayList;
import java.util.Collections;

public class IntroActivity extends BaseFragment implements NotificationCenter.NotificationCenterDelegate {

    private static final int APPLE_BLUE = 0xFF007AFF;

    private FrameLayout frameContainerView;
    private LinearLayout helloStepLayout;
    private LinearLayout languageStepLayout;
    private AppleHelloView helloView;
    private TextView helloSubtitleView;
    private TextView tapToSkipView;
    private TextView helloContinueButton;
    private TextView langTitleView;
    private TextView langSubtitleView;
    private TextView langBackView;
    private LinearLayout languageCardsContainer;
    private TextView startMessagingButton;
    private RLottieDrawable darkThemeDrawable;

    private int currentStep = 0;
    private boolean isOnLogout;
    private boolean startPressed;
    private int lastDarkThemeColor;

    private final ArrayList<LanguageCard> languageCards = new ArrayList<>();

    private static class LanguageCard {
        final LocaleController.LocaleInfo info;
        final FrameLayout root;
        final TextView title;
        final TextView subtitle;
        final ImageView check;

        LanguageCard(LocaleController.LocaleInfo info, FrameLayout root, TextView title, TextView subtitle, ImageView check) {
            this.info = info;
            this.root = root;
            this.title = title;
            this.subtitle = subtitle;
            this.check = check;
        }
    }

    @Override
    public boolean onFragmentCreate() {
        MessagesController.getGlobalMainSettings().edit().putLong("intro_crashed_time", System.currentTimeMillis()).apply();
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.reloadInterface);
        return true;
    }

    @Override
    public View createView(Context context) {
        actionBar.setAddToContainer(false);

        frameContainerView = new FrameLayout(context);

        // Step 0: Apple Hello screen
        helloStepLayout = new LinearLayout(context);
        helloStepLayout.setOrientation(LinearLayout.VERTICAL);
        helloStepLayout.setGravity(Gravity.CENTER_HORIZONTAL);
        helloStepLayout.setPadding(dp(24), dp(24), dp(24), dp(28));
        helloStepLayout.setOnClickListener(v -> {
            if (helloView != null && !helloView.isAnimationDone()) {
                helloView.skipToEnd();
            }
        });

        View topSpacer = new View(context);
        helloStepLayout.addView(topSpacer, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1.0f));

        helloView = new AppleHelloView(context);
        helloView.setOnFinishedListener(() -> {
            if (tapToSkipView != null) {
                tapToSkipView.animate().alpha(0f).setDuration(220).start();
            }
        });
        helloStepLayout.addView(helloView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 145, Gravity.CENTER_HORIZONTAL));

        helloSubtitleView = new TextView(context);
        helloSubtitleView.setText(LocaleController.getString(R.string.AppleHelloSubtitle));
        helloSubtitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 17);
        helloSubtitleView.setGravity(Gravity.CENTER);
        helloStepLayout.addView(helloSubtitleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 14, 0, 0));

        tapToSkipView = new TextView(context);
        tapToSkipView.setText(LocaleController.getString(R.string.AppleTapToSkip));
        tapToSkipView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        tapToSkipView.setGravity(Gravity.CENTER);
        helloStepLayout.addView(tapToSkipView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 8, 0, 0));

        View bottomSpacer = new View(context);
        helloStepLayout.addView(bottomSpacer, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1.0f));

        helloContinueButton = createApplePillButton(context, LocaleController.getString(R.string.AppleContinue));
        helloContinueButton.setOnClickListener(v -> {
            if (helloView != null && !helloView.isAnimationDone()) {
                helloView.skipToEnd();
            }
            switchToStep(1);
        });
        helloStepLayout.addView(helloContinueButton, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 52, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 12));

        frameContainerView.addView(helloStepLayout, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        // Step 1: Apple-style Language Picker
        languageStepLayout = new LinearLayout(context);
        languageStepLayout.setOrientation(LinearLayout.VERTICAL);
        languageStepLayout.setPadding(dp(20), dp(12), dp(20), dp(28));
        languageStepLayout.setVisibility(View.GONE);
        languageStepLayout.setAlpha(0f);

        FrameLayout langTopBar = new FrameLayout(context);
        langBackView = new TextView(context);
        langBackView.setText(LocaleController.getString(R.string.Back));
        langBackView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        langBackView.setTypeface(AndroidUtilities.bold());
        langBackView.setPadding(dp(4), dp(8), dp(12), dp(8));
        langBackView.setOnClickListener(v -> switchToStep(0));
        langTopBar.addView(langBackView, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.LEFT | Gravity.CENTER_VERTICAL));
        languageStepLayout.addView(langTopBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 44));

        langTitleView = new TextView(context);
        langTitleView.setText(LocaleController.getString(R.string.AppleChooseLanguage));
        langTitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 28);
        langTitleView.setTypeface(AndroidUtilities.bold());
        langTitleView.setGravity(Gravity.CENTER);
        languageStepLayout.addView(langTitleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 8, 8, 8, 0));

        langSubtitleView = new TextView(context);
        langSubtitleView.setText(LocaleController.getString(R.string.AppleChooseLanguageSubtitle));
        langSubtitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        langSubtitleView.setGravity(Gravity.CENTER);
        languageStepLayout.addView(langSubtitleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 12, 6, 12, 16));

        ScrollView langScroll = new ScrollView(context);
        langScroll.setVerticalScrollBarEnabled(false);
        languageCardsContainer = new LinearLayout(context);
        languageCardsContainer.setOrientation(LinearLayout.VERTICAL);
        langScroll.addView(languageCardsContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        languageStepLayout.addView(langScroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1.0f, 0, 0, 0, 14));

        buildLanguageCards(context);

        startMessagingButton = createApplePillButton(context, LocaleController.getString(R.string.AppleContinue));
        startMessagingButton.setOnClickListener(v -> {
            if (startPressed) {
                return;
            }
            startPressed = true;
            presentFragment(new LoginActivity().setIntroView(frameContainerView, startMessagingButton), true);
        });
        languageStepLayout.addView(startMessagingButton, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 52, Gravity.CENTER_HORIZONTAL, 4, 0, 4, 12));

        frameContainerView.addView(languageStepLayout, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        // Top-right Day/Night toggle (kept clean for Apple light/dark parity)
        RLottieImageView themeIconView = new RLottieImageView(context);
        FrameLayout themeFrameLayout = new FrameLayout(context);
        themeFrameLayout.addView(themeIconView, LayoutHelper.createFrame(28, 28, Gravity.CENTER));
        darkThemeDrawable = new RLottieDrawable(R.raw.sun, dp(28), dp(28), true, null);
        darkThemeDrawable.setPlayInDirectionOfCustomEndFrame(true);
        darkThemeDrawable.beginApplyLayerColors();
        darkThemeDrawable.commitApplyLayerColors();
        darkThemeDrawable.setCustomEndFrame(Theme.getCurrentTheme().isDark() ? darkThemeDrawable.getFramesCount() - 1 : 0);
        darkThemeDrawable.setCurrentFrame(Theme.getCurrentTheme().isDark() ? darkThemeDrawable.getFramesCount() - 1 : 0, false);
        themeIconView.setAnimation(darkThemeDrawable);
        themeFrameLayout.setOnClickListener(v -> {
            if (DialogsActivity.switchingTheme) return;
            DialogsActivity.switchingTheme = true;
            boolean toDark = !Theme.isCurrentThemeDark();
            Theme.ThemeInfo themeInfo = Theme.getTheme(toDark ? "Night" : "Blue");
            Theme.selectedAutoNightType = Theme.AUTO_NIGHT_TYPE_NONE;
            Theme.saveAutoNightThemeConfig();
            Theme.cancelAutoNightThemeCallbacks();
            darkThemeDrawable.setCustomEndFrame(toDark ? darkThemeDrawable.getFramesCount() - 1 : 0);
            themeIconView.playAnimation();
            int[] pos = new int[2];
            themeIconView.getLocationInWindow(pos);
            pos[0] += themeIconView.getMeasuredWidth() / 2;
            pos[1] += themeIconView.getMeasuredHeight() / 2;
            NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.needSetDayNightTheme, themeInfo, false, pos, -1, toDark, themeIconView);
        });
        frameContainerView.addView(themeFrameLayout, LayoutHelper.createFrame(48, 48, Gravity.TOP | Gravity.RIGHT, 0, 8, 8, 0));

        fragmentView = frameContainerView;
        updateColors(false);
        return frameContainerView;
    }

    private TextView createApplePillButton(Context context, String text) {
        TextView btn = new TextView(context);
        ScaleStateListAnimator.apply(btn, .02f, 1.08f);
        btn.setText(text);
        btn.setGravity(Gravity.CENTER);
        btn.setTypeface(AndroidUtilities.bold());
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        btn.setTextColor(Color.WHITE);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(APPLE_BLUE);
        bg.setCornerRadius(dp(26));
        btn.setBackground(bg);
        return btn;
    }

    private void buildLanguageCards(Context context) {
        languageCardsContainer.removeAllViews();
        languageCards.clear();

        ArrayList<LocaleController.LocaleInfo> list = new ArrayList<>();
        ArrayList<LocaleController.LocaleInfo> all = LocaleController.getInstance().languages;
        String[] priorityCodes = new String[]{"ru", "en", "uk", "be", "kk", "de", "fr", "es", "it", "pt_br", "tr"};
        for (String code : priorityCodes) {
            for (LocaleController.LocaleInfo info : all) {
                if (info != null && code.equalsIgnoreCase(info.shortName) && !list.contains(info)) {
                    list.add(info);
                }
            }
        }
        for (LocaleController.LocaleInfo info : all) {
            if (info != null && !list.contains(info)) {
                list.add(info);
            }
            if (list.size() >= 18) {
                break;
            }
        }

        for (int idx = 0; idx < list.size(); idx++) {
            final LocaleController.LocaleInfo info = list.get(idx);
            FrameLayout card = new FrameLayout(context);
            card.setPadding(dp(18), dp(14), dp(18), dp(14));

            LinearLayout textCol = new LinearLayout(context);
            textCol.setOrientation(LinearLayout.VERTICAL);

            TextView title = new TextView(context);
            title.setText(info.name);
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
            title.setTypeface(AndroidUtilities.bold());
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

            TextView sub = new TextView(context);
            sub.setText(info.nameEnglish);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            sub.setSingleLine(true);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(sub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));

            card.addView(textCol, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.LEFT | Gravity.CENTER_VERTICAL, 0, 0, 32, 0));

            ImageView check = new ImageView(context);
            check.setImageResource(R.drawable.msg_select);
            card.addView(check, LayoutHelper.createFrame(22, 22, Gravity.RIGHT | Gravity.CENTER_VERTICAL));

            LanguageCard holder = new LanguageCard(info, card, title, sub, check);
            languageCards.add(holder);

            card.setOnClickListener(v -> {
                LocaleController.getInstance().applyLanguage(info, true, false, false, true, currentAccount, null);
                refreshTextsAndCards();
            });

            languageCardsContainer.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            if (idx < list.size() - 1) {
                View divider = new View(context);
                divider.setTag("apple_divider");
                languageCardsContainer.addView(divider, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 1, 18, 0, 0, 0));
            }
        }
        refreshLanguageCardStyles();
    }

    private void refreshTextsAndCards() {
        if (helloSubtitleView != null) {
            helloSubtitleView.setText(LocaleController.getString(R.string.AppleHelloSubtitle));
        }
        if (tapToSkipView != null) {
            tapToSkipView.setText(LocaleController.getString(R.string.AppleTapToSkip));
        }
        if (helloContinueButton != null) {
            helloContinueButton.setText(LocaleController.getString(R.string.AppleContinue));
        }
        if (langBackView != null) {
            langBackView.setText(LocaleController.getString(R.string.Back));
        }
        if (langTitleView != null) {
            langTitleView.setText(LocaleController.getString(R.string.AppleChooseLanguage));
        }
        if (langSubtitleView != null) {
            langSubtitleView.setText(LocaleController.getString(R.string.AppleChooseLanguageSubtitle));
        }
        if (startMessagingButton != null) {
            startMessagingButton.setText(LocaleController.getString(R.string.AppleContinue));
        }
        refreshLanguageCardStyles();
    }

    private void refreshLanguageCardStyles() {
        final LocaleController.LocaleInfo current = LocaleController.getInstance().getCurrentLocaleInfo();
        final boolean dark = Theme.isCurrentThemeDark();
        final int groupBg = dark ? 0xFF1C1C1E : Color.WHITE;
        final int dividerColor = dark ? 0xFF2C2C2E : 0xFFE5E5EA;
        final int titleColor = dark ? Color.WHITE : 0xFF111111;
        final int subColor = dark ? 0xFFA1A1AA : 0xFF6B7280;

        if (languageCardsContainer != null) {
            GradientDrawable groupDrawable = new GradientDrawable();
            groupDrawable.setColor(groupBg);
            groupDrawable.setCornerRadius(dp(18));
            languageCardsContainer.setBackground(groupDrawable);
            for (int i = 0; i < languageCardsContainer.getChildCount(); i++) {
                View child = languageCardsContainer.getChildAt(i);
                if ("apple_divider".equals(child.getTag())) {
                    child.setBackgroundColor(dividerColor);
                }
            }
        }

        for (LanguageCard card : languageCards) {
            final boolean selected = current != null && current.shortName != null && current.shortName.equals(card.info.shortName);
            card.root.setBackgroundColor(Color.TRANSPARENT);
            card.title.setTextColor(selected ? APPLE_BLUE : titleColor);
            card.subtitle.setTextColor(subColor);
            card.check.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
            card.check.setColorFilter(new PorterDuffColorFilter(APPLE_BLUE, PorterDuff.Mode.SRC_IN));
        }
    }

    private void switchToStep(int step) {
        if (currentStep == step || helloStepLayout == null || languageStepLayout == null) {
            return;
        }
        currentStep = step;
        final View hiding = step == 1 ? helloStepLayout : languageStepLayout;
        final View showing = step == 1 ? languageStepLayout : helloStepLayout;
        final float outShift = step == 1 ? -dp(28) : dp(28);
        final float inShift = step == 1 ? dp(28) : -dp(28);

        hiding.animate().cancel();
        showing.animate().cancel();

        showing.setVisibility(View.VISIBLE);
        showing.setAlpha(0f);
        showing.setTranslationX(inShift);
        showing.animate().alpha(1f).translationX(0f).setDuration(260).start();

        hiding.animate().alpha(0f).translationX(outShift).setDuration(200).setListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                hiding.setVisibility(View.GONE);
                hiding.setTranslationX(0f);
            }
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        startPressed = false;
        if (currentStep == 0 && helloView != null) {
            helloView.startAnimation();
        }
        AndroidUtilities.lockOrientation(getParentActivity(), ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
    }

    @Override
    public void onPause() {
        super.onPause();
        AndroidUtilities.unlockOrientation(getParentActivity());
    }

    @Override
    public boolean hasForceLightStatusBar() {
        return !Theme.isCurrentThemeDark();
    }

    @Override
    public void onFragmentDestroy() {
        super.onFragmentDestroy();
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.reloadInterface);
        MessagesController.getGlobalMainSettings().edit().putLong("intro_crashed_time", 0).apply();
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        if (id == NotificationCenter.reloadInterface) {
            refreshTextsAndCards();
        }
    }

    public IntroActivity setOnLogout() {
        isOnLogout = true;
        return this;
    }

    @Override
    public AnimatorSet onCustomTransitionAnimation(boolean isOpen, Runnable callback) {
        if (isOnLogout) {
            AnimatorSet set = new AnimatorSet().setDuration(50);
            set.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    callback.run();
                }
            });
            return set;
        }
        return null;
    }

    @Override
    public ArrayList<ThemeDescription> getThemeDescriptions() {
        return SimpleThemeDescription.createThemeDescriptions(() -> updateColors(true), Theme.key_windowBackgroundWhite,
                Theme.key_windowBackgroundWhiteBlueText4, Theme.key_featuredStickers_addButton,
                Theme.key_featuredStickers_buttonText, Theme.key_windowBackgroundWhiteBlackText);
    }

    private void updateColors(boolean fromTheme) {
        if (fragmentView == null) {
            return;
        }
        final boolean dark = Theme.isCurrentThemeDark();
        fragmentView.setBackgroundColor(dark ? Color.BLACK : 0xFFF2F2F7);
        final int primaryText = dark ? Color.WHITE : 0xFF111111;
        final int secondaryText = dark ? 0xFFA1A1AA : 0xFF6B7280;

        if (helloSubtitleView != null) {
            helloSubtitleView.setTextColor(secondaryText);
        }
        if (tapToSkipView != null) {
            tapToSkipView.setTextColor(secondaryText);
        }
        if (langTitleView != null) {
            langTitleView.setTextColor(primaryText);
        }
        if (langSubtitleView != null) {
            langSubtitleView.setTextColor(secondaryText);
        }
        if (langBackView != null) {
            langBackView.setTextColor(APPLE_BLUE);
        }
        if (darkThemeDrawable != null) {
            darkThemeDrawable.setColorFilter(new PorterDuffColorFilter(APPLE_BLUE, PorterDuff.Mode.SRC_IN));
        }
        refreshLanguageCardStyles();
    }

    @Override
    public void onThemeColorsChanged() {
        updateColors(true);
    }

    @Override
    public boolean isLightStatusBar() {
        return !Theme.isCurrentThemeDark();
    }
}
