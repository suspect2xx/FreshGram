package org.telegram.ui.Components;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Emoji;
import org.telegram.messenger.FreshGramConfig;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.utils.ViewOutlineProviderImpl;
import org.telegram.ui.ActionBar.SimpleTextView;
import org.telegram.ui.ActionBar.Theme;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;

@SuppressLint("ViewConstructor")
public class NowPlayingCard extends FrameLayout implements NotificationCenter.NotificationCenterDelegate {

    private static final int CARD_CONTENT_PADDING_DP = 12;

    private static final float[] NOW_PLAYING_PATTERN = new float[]{
            -5.5f, 20f, 20f, 0.350f,
            -5.5f, -20f, 20f, 0.350f,
            -36f, -42f, 22f, 0.375f,
            -36f, 0f, 25f, 0.425f,
            -36f, 42f, 22f, 0.375f,
            -70f, 22f, 23f, 0.350f,
            -70f, -22f, 23f, 0.350f,
            -99f, 46f, 21f, 0.275f,
            -99f, 0f, 22f, 0.325f,
            -99f, -46f, 21f, 0.275f,
            -128f, -23f, 20f, 0.225f,
            -128f, 23f, 20f, 0.225f
    };

    private final Theme.ResourcesProvider resourcesProvider;
    private final FrameLayout cardLayout;
    private final BackupImageView imageView;
    private final SimpleTextView nameView;
    private final SimpleTextView artistView;
    private final SimpleTextView albumView;
    private final ImageView playPauseButton;
    private final PlayPauseDrawable playPauseDrawable;
    private final AnimatedEmojiDrawable.SwapAnimatedEmojiDrawable emoji;

    private NowPlayingCardData nowPlayingCardData;
    private long currentDocId = -1L;

    public NowPlayingCard(Context context, Theme.ResourcesProvider resourcesProvider) {
        super(context);
        this.resourcesProvider = resourcesProvider;
        setClickable(false);
        setWillNotDraw(false);

        cardLayout = new FrameLayout(context) {
            @Override
            protected void dispatchDraw(Canvas canvas) {
                if (nowPlayingCardData != null) {
                    int accent = nowPlayingCardData.accentColor != null
                            ? nowPlayingCardData.accentColor
                            : getThemedColor(Theme.key_windowBackgroundWhiteBlackText);
                    emoji.setColor(accent);
                    drawNowPlayingPattern(
                            canvas, emoji, getWidth(), getHeight(),
                            nowPlayingCardData.coverBitmap == null ? 0.4f : 1f
                    );
                }
                super.dispatchDraw(canvas);
            }
        };

        GradientDrawable cardDrawable = new GradientDrawable() {
            @Override
            protected void onBoundsChange(Rect r) {
                super.onBoundsChange(r);
                setGradientRadius(r.width() * 2f);
            }
        };
        cardDrawable.setCornerRadius(dpf2(FreshGramConfig.getSectionRadiusDp()));
        cardLayout.setBackground(cardDrawable);
        cardLayout.setClipToOutline(true);
        cardLayout.setOutlineProvider(ViewOutlineProviderImpl.fromDrawable(cardDrawable));
        cardLayout.setClickable(true);
        ScaleStateListAnimator.apply(cardLayout, 0.035f, 1.5f);
        addView(cardLayout, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        emoji = new AnimatedEmojiDrawable.SwapAnimatedEmojiDrawable(
                cardLayout, false, dp(20), AnimatedEmojiDrawable.CACHE_TYPE_ALERT_PREVIEW_STATIC
        );

        LinearLayout contentLayout = new LinearLayout(context);
        contentLayout.setOrientation(LinearLayout.HORIZONTAL);
        cardLayout.addView(contentLayout, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.FILL,
                CARD_CONTENT_PADDING_DP, CARD_CONTENT_PADDING_DP,
                CARD_CONTENT_PADDING_DP, CARD_CONTENT_PADDING_DP
        ));

        imageView = new BackupImageView(context);
        imageView.setClipToOutline(true);
        final float coverRadius = getCoverCornerRadius();
        imageView.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), coverRadius);
            }
        });
        contentLayout.addView(imageView, LayoutHelper.createLinear(64, 64, Gravity.LEFT | Gravity.CENTER_VERTICAL, 0, 0, 12, 0));

        LinearLayout textLayout = new LinearLayout(context);
        textLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.addView(textLayout, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL));

        nameView = new SimpleTextView(context);
        nameView.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        nameView.setTextColor(Color.WHITE);
        nameView.setTextSize(16);
        nameView.setTypeface(AndroidUtilities.bold());
        NotificationCenter.listenEmojiLoading(nameView);
        textLayout.addView(nameView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 22));

        artistView = new SimpleTextView(context);
        artistView.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        artistView.setTypeface(android.graphics.Typeface.DEFAULT);
        artistView.setTextSize(14);
        artistView.setTextColor(Color.WHITE);
        artistView.setAlpha(0.65f);
        NotificationCenter.listenEmojiLoading(artistView);
        textLayout.addView(artistView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 19, 0f, 2f, 0f, 0f));

        albumView = new SimpleTextView(context);
        albumView.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        albumView.setTypeface(android.graphics.Typeface.DEFAULT);
        albumView.setTextSize(14);
        albumView.setTextColor(Color.WHITE);
        albumView.setAlpha(0.65f);
        NotificationCenter.listenEmojiLoading(albumView);
        textLayout.addView(albumView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 19, 0f, 2f, 0f, 0f));

        playPauseDrawable = new PlayPauseDrawable(16);
        playPauseDrawable.setPause(false);
        playPauseDrawable.setColor(Color.WHITE);

        playPauseButton = new ImageView(context);
        ScaleStateListAnimator.apply(playPauseButton);
        playPauseButton.setScaleType(ImageView.ScaleType.CENTER);
        playPauseButton.setImageDrawable(playPauseDrawable);
        playPauseButton.setOnClickListener(v -> onPlayPauseClick());
        contentLayout.addView(playPauseButton, LayoutHelper.createLinear(36, 36, Gravity.CENTER_VERTICAL, 8, 0, 4, 0));
    }

    private float getCoverCornerRadius() {
        return dpf2(Math.max(8f, FreshGramConfig.getSectionRadiusDp() - CARD_CONTENT_PADDING_DP));
    }

    public void set(NowPlayingCardData cardData) {
        this.nowPlayingCardData = cardData;
        artistView.setText(null);
        nameView.setText(null);
        albumView.setText(null);

        if (cardData.artists == null || cardData.artists.isEmpty()) {
            artistView.setText(LocaleController.getString(R.string.AudioUnknownArtist));
        } else {
            artistView.setText(TextUtils.join(", ", cardData.artists));
        }
        nameView.setText(Emoji.replaceEmoji(cardData.trackName, nameView.getPaint().getFontMetricsInt(), false));

        boolean showAlbum = !TextUtils.isEmpty(cardData.albumName) && !TextUtils.equals(cardData.trackName, cardData.albumName);
        albumView.setVisibility(showAlbum ? View.VISIBLE : View.GONE);
        if (showAlbum) {
            albumView.setText(Emoji.replaceEmoji(cardData.albumName, albumView.getPaint().getFontMetricsInt(), false));
        }

        setPadding(dp(12), 0, dp(12), 0);

        Drawable bg = cardLayout.getBackground();
        if (bg instanceof GradientDrawable) {
            GradientDrawable gd = (GradientDrawable) bg;
            gd.mutate();
            gd.setDither(true);
            gd.setGradientType(GradientDrawable.RADIAL_GRADIENT);
            gd.setGradientCenter(1.0f, 0.5f);
            int bgColor = cardData.backgroundColor != null
                    ? cardData.backgroundColor
                    : getThemedColor(Theme.key_windowBackgroundWhite);
            int secondaryColor = cardData.backgroundColor != null
                    ? NowPlayingCardData.adjustHsl(bgColor, 1.5f)
                    : bgColor;
            gd.setColors(new int[]{bgColor, secondaryColor});
        }

        int btnColor = cardData.accentColor != null
                ? cardData.accentColor
                : getThemedColor(Theme.key_featuredStickers_addButton);
        playPauseButton.setBackground(Theme.createCircleDrawable(dp(36), btnColor));
        playPauseButton.setVisibility(View.VISIBLE);
        updatePlayPauseState();

        long targetDocId = cardData.userEmoji > 0 ? cardData.userEmoji : NowPlayingHelper.EMOJI_MUSIC;
        if (targetDocId != currentDocId) {
            currentDocId = targetDocId;
            emoji.set(currentDocId, true);
        }

        cardLayout.setOnClickListener(v -> onSavedMusicClick());

        if (cardData.imageLocation != null) {
            Drawable thumbDrawable = cardData.coverBitmap != null
                    ? new BitmapDrawable(getContext().getResources(), cardData.coverBitmap)
                    : null;
            imageView.setImage(cardData.imageLocation, null, thumbDrawable, 0, null);
            int textColor = cardData.coverBitmap != null
                    ? Color.WHITE
                    : getThemedColor(Theme.key_windowBackgroundWhiteBlackText);
            artistView.setTextColor(textColor);
            nameView.setTextColor(textColor);
            albumView.setTextColor(textColor);
        } else {
            imageView.setImageResource(R.drawable.nocover_small, getThemedColor(Theme.key_player_button));
            int textColor = getThemedColor(Theme.key_windowBackgroundWhiteBlackText);
            artistView.setTextColor(textColor);
            nameView.setTextColor(textColor);
            albumView.setTextColor(textColor);
        }

        invalidate();
    }

    private void updatePlayPauseState() {
        MessageObject playing = MediaController.getInstance().getPlayingMessageObject();
        boolean isThisPlaying = false;
        if (playing != null && !MediaController.getInstance().isMessagePaused() && nowPlayingCardData != null) {
            if (nowPlayingCardData.playingMessage != null) {
                isThisPlaying = playing.getId() == nowPlayingCardData.playingMessage.getId()
                        && playing.getDialogId() == nowPlayingCardData.playingMessage.getDialogId();
            } else {
                isThisPlaying = TextUtils.equals(playing.getMusicTitle(), nowPlayingCardData.trackName);
            }
        }
        playPauseDrawable.setPause(isThisPlaying, true);
    }

    private static void drawNowPlayingPattern(Canvas canvas, Drawable pattern, float w, float h, float alpha) {
        if (alpha <= 0.0f) {
            return;
        }
        for (int i = 0; i < NOW_PLAYING_PATTERN.length; i += 4) {
            float x = NOW_PLAYING_PATTERN[i];
            float y = NOW_PLAYING_PATTERN[i + 1];
            float size = NOW_PLAYING_PATTERN[i + 2];
            float thisAlpha = NOW_PLAYING_PATTERN[i + 3];
            float half = dpf2(size) / 2.0f;
            pattern.setBounds(
                    (int) (w + dpf2(x) - half),
                    (int) (h / 2f + dpf2(y) - half),
                    (int) (w + dpf2(x) + half),
                    (int) (h / 2f + dpf2(y) + half)
            );
            pattern.setAlpha((int) (0xFF * alpha * thisAlpha));
            pattern.draw(canvas);
        }
    }

    private int getThemedColor(int key) {
        return Theme.getColor(key, resourcesProvider);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        emoji.attach();
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.messagePlayingPlayStateChanged);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.messagePlayingDidStart);
        NotificationCenter.getGlobalInstance().addObserver(this, NotificationCenter.messagePlayingDidReset);
        updatePlayPauseState();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        emoji.detach();
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.messagePlayingPlayStateChanged);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.messagePlayingDidStart);
        NotificationCenter.getGlobalInstance().removeObserver(this, NotificationCenter.messagePlayingDidReset);
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        updatePlayPauseState();
    }

    protected void onSavedMusicClick() {
    }

    protected void onPlayPauseClick() {
        onSavedMusicClick();
    }
}
