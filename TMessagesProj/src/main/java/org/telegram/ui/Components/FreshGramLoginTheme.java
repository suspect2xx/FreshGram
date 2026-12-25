package org.telegram.ui.Components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Build;
import android.util.SparseIntArray;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.viewpager.widget.ViewPager;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.ui.ActionBar.Theme;

import java.util.Arrays;

/**
 * Material 3 Monet theme helper for FreshGram's intro and login screens (adapted from materialless).
 * On Android 12+ (API 31+), reads system Monet palette colors for light/dark mode.
 */
public class FreshGramLoginTheme {

    public static boolean isEnabled() {
        return true;
    }

    private static final int SURFACE = 0;
    private static final int ON_SURFACE = 1;
    private static final int ON_SURFACE_VARIANT = 2;
    private static final int PRIMARY = 3;
    private static final int ON_PRIMARY = 4;
    private static final int CONTAINER_HIGH = 5;
    private static final int OUTLINE_VARIANT = 6;
    private static final int ERROR = 7;
    private static final int PRIMARY_PRESSED = 8;
    private static final int SELECTOR = 9;
    private static final int LINK_SELECT = 10;
    private static final int CONTAINER = 11;
    private static final int ROLE_COUNT = 12;

    private static final int[] cache = new int[ROLE_COUNT];
    private static final boolean[] cached = new boolean[ROLE_COUNT];
    private static boolean cacheDark;
    private static volatile boolean active;
    private static SparseIntArray keyRole;

    private static boolean monetAvailable() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ApplicationLoader.applicationContext != null;
    }

    public static boolean isActive() {
        return active;
    }

    public static void setActive(boolean value) {
        active = value && monetAvailable();
        invalidate();
    }

    public static synchronized void invalidate() {
        Arrays.fill(cached, false);
    }

    private static int sysColor(int resId, int fallback) {
        try {
            return ContextCompat.getColor(ApplicationLoader.applicationContext, resId);
        } catch (Throwable e) {
            return fallback;
        }
    }

    private static synchronized int compute(int role) {
        boolean dark = Theme.isCurrentThemeDark();
        if (dark != cacheDark) {
            Arrays.fill(cached, false);
            cacheDark = dark;
        }
        if (cached[role]) {
            return cache[role];
        }
        int c;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ApplicationLoader.applicationContext != null) {
            switch (role) {
                case SURFACE:
                    c = sysColor(dark ? android.R.color.system_neutral1_900 : android.R.color.system_neutral1_10, dark ? 0xFF141416 : 0xFFFAFAFA);
                    break;
                case ON_SURFACE:
                    c = sysColor(dark ? android.R.color.system_neutral1_100 : android.R.color.system_neutral1_900, dark ? 0xFFE6E1E5 : 0xFF1C1B1F);
                    break;
                case ON_SURFACE_VARIANT:
                    c = sysColor(dark ? android.R.color.system_neutral2_200 : android.R.color.system_neutral2_700, dark ? 0xFFCAC4D0 : 0xFF49454F);
                    break;
                case PRIMARY:
                    c = sysColor(dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600, dark ? 0xFF8AB4F8 : 0xFF1A73E8);
                    break;
                case ON_PRIMARY:
                    c = sysColor(dark ? android.R.color.system_accent1_800 : android.R.color.system_accent1_0, dark ? 0xFF002F65 : Color.WHITE);
                    break;
                case CONTAINER_HIGH:
                    c = sysColor(dark ? android.R.color.system_neutral2_800 : android.R.color.system_neutral2_100, dark ? 0xFF2B2930 : 0xFFECE6F0);
                    break;
                case CONTAINER:
                    c = sysColor(dark ? android.R.color.system_neutral2_900 : android.R.color.system_neutral2_50, dark ? 0xFF211F26 : 0xFFF3EDF7);
                    break;
                case OUTLINE_VARIANT:
                    c = sysColor(dark ? android.R.color.system_neutral2_700 : android.R.color.system_neutral2_200, dark ? 0xFF49454F : 0xFFCAC4D0);
                    break;
                case ERROR:
                    c = dark ? 0xFFF2B8B5 : 0xFFB3261E;
                    break;
                case PRIMARY_PRESSED:
                    c = ColorUtils.blendARGB(compute(PRIMARY), compute(ON_PRIMARY), 0.16f);
                    break;
                case SELECTOR:
                    c = ColorUtils.setAlphaComponent(compute(ON_SURFACE), 0x1F);
                    break;
                case LINK_SELECT:
                    c = ColorUtils.setAlphaComponent(compute(PRIMARY), 0x33);
                    break;
                default:
                    c = 0;
                    break;
            }
        } else {
            c = 0;
        }
        cache[role] = c;
        cached[role] = true;
        return c;
    }

    private static void initKeys() {
        SparseIntArray m = new SparseIntArray();
        m.put(Theme.key_windowBackgroundWhite, SURFACE);
        m.put(Theme.key_dialogBackground, CONTAINER_HIGH);
        m.put(Theme.key_windowBackgroundGray, SURFACE);
        m.put(Theme.key_actionBarDefault, SURFACE);
        m.put(Theme.key_actionBarDefaultTitle, ON_SURFACE);
        m.put(Theme.key_actionBarDefaultIcon, ON_SURFACE);
        m.put(Theme.key_dialogButton, PRIMARY);
        m.put(Theme.key_windowBackgroundWhiteBlackText, ON_SURFACE);
        m.put(Theme.key_dialogTextBlack, ON_SURFACE);
        m.put(Theme.key_windowBackgroundWhiteGrayText, ON_SURFACE_VARIANT);
        m.put(Theme.key_windowBackgroundWhiteGrayText6, ON_SURFACE_VARIANT);
        m.put(Theme.key_windowBackgroundWhiteHintText, ON_SURFACE_VARIANT);
        m.put(Theme.key_dialogTextGray2, ON_SURFACE_VARIANT);
        m.put(Theme.key_windowBackgroundWhiteValueText, PRIMARY);
        m.put(Theme.key_windowBackgroundWhiteBlueText4, PRIMARY);
        m.put(Theme.key_windowBackgroundWhiteBlueText2, PRIMARY);
        m.put(Theme.key_windowBackgroundWhiteLinkText, PRIMARY);
        m.put(Theme.key_windowBackgroundWhiteInputFieldActivated, PRIMARY);
        m.put(Theme.key_chats_actionBackground, PRIMARY);
        m.put(Theme.key_featuredStickers_addButton, PRIMARY);
        m.put(Theme.key_changephoneinfo_image2, PRIMARY);
        m.put(Theme.key_checkbox, PRIMARY);
        m.put(Theme.key_checkboxSquareBackground, PRIMARY);
        m.put(Theme.key_chats_actionIcon, ON_PRIMARY);
        m.put(Theme.key_featuredStickers_buttonText, ON_PRIMARY);
        m.put(Theme.key_checkboxSquareCheck, ON_PRIMARY);
        m.put(Theme.key_chats_actionPressedBackground, PRIMARY_PRESSED);
        m.put(Theme.key_featuredStickers_addButtonPressed, PRIMARY_PRESSED);
        m.put(Theme.key_windowBackgroundWhiteInputField, OUTLINE_VARIANT);
        m.put(Theme.key_checkboxSquareUnchecked, OUTLINE_VARIANT);
        m.put(Theme.key_listSelector, SELECTOR);
        m.put(Theme.key_chat_linkSelectBackground, LINK_SELECT);
        m.put(Theme.key_text_RedRegular, ERROR);
        m.put(Theme.key_text_RedBold, ERROR);
        keyRole = m;
    }

    public static int overrideColor(int key) {
        if (!active) {
            return 0;
        }
        if (keyRole == null) {
            initKeys();
        }
        int role = keyRole.get(key, -1);
        return role < 0 ? 0 : compute(role);
    }

    private static int get(int role, int fallbackKey) {
        if (monetAvailable()) {
            int c = compute(role);
            if (c != 0) {
                return c;
            }
        }
        return Theme.getColor(fallbackKey);
    }

    public static int background() { return get(SURFACE, Theme.key_windowBackgroundWhite); }
    public static int onSurface() { return get(ON_SURFACE, Theme.key_windowBackgroundWhiteBlackText); }
    public static int onSurfaceVariant() { return get(ON_SURFACE_VARIANT, Theme.key_windowBackgroundWhiteGrayText6); }
    public static int containerHigh() { return get(CONTAINER_HIGH, Theme.key_dialogBackground); }
    public static int outlineVariant() { return get(OUTLINE_VARIANT, Theme.key_windowBackgroundWhiteInputField); }
    public static int primary() { return get(PRIMARY, Theme.key_featuredStickers_addButton); }
    public static int onPrimary() { return get(ON_PRIMARY, Theme.key_featuredStickers_buttonText); }
    public static int pressedOverlay(int base) { return ColorUtils.setAlphaComponent(base, 0x2E); }

    /** Animated pill page indicator (active page stretches into a pill). */
    public static class PagesView extends BottomPagesView {
        private final int count;
        private float pos;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        public PagesView(Context context, ViewPager pager, int count) {
            super(context, pager, count);
            this.count = count;
        }

        @Override
        public void setPageOffset(int position, float offset) {
            pos = position + offset;
            super.setPageOffset(position, offset);
            invalidate();
        }

        @Override
        public void setCurrentPage(int page) {
            if (Math.abs(pos - page) > 1f) {
                pos = page;
            }
            super.setCurrentPage(page);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float d = AndroidUtilities.dp(9);
            float gap = AndroidUtilities.dp(8);
            float pill = AndroidUtilities.dp(30);
            float total = (count - 1) * gap;
            float[] w = new float[count];
            for (int i = 0; i < count; i++) {
                float f = Math.max(0f, 1f - Math.abs(pos - i));
                w[i] = d + (pill - d) * f;
                total += w[i];
            }
            int inactive = outlineVariant();
            int activeColor = primary();
            float x = (getMeasuredWidth() - total) / 2f;
            float cy = getMeasuredHeight() / 2f;
            for (int i = 0; i < count; i++) {
                float f = Math.max(0f, 1f - Math.abs(pos - i));
                paint.setColor(ColorUtils.blendARGB(inactive, activeColor, f));
                rect.set(x, cy - d / 2f, x + w[i], cy + d / 2f);
                canvas.drawRoundRect(rect, d / 2f, d / 2f, paint);
                x += w[i] + gap;
            }
        }
    }
}
