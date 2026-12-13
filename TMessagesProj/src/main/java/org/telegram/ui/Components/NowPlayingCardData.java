package org.telegram.ui.Components;

import android.graphics.Bitmap;
import android.graphics.Color;

import androidx.core.graphics.ColorUtils;
import androidx.palette.graphics.Palette;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.ImageReceiver;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class NowPlayingCardData {

    public interface Callback {
        void onDataLoaded(NowPlayingCardData data);
    }

    public final String trackName;
    public final List<String> artists;
    public final String albumName;
    public final String coverUrl;
    public final String previewUrl;
    public final String songUrl;
    public final String platform;
    public final Integer backgroundColor;
    public final Integer accentColor;
    public final Bitmap coverBitmap;
    public final ImageLocation imageLocation;
    public final MessageObject playingMessage;
    public long userEmoji = -1L;

    public NowPlayingCardData(
            String trackName,
            List<String> artists,
            String albumName,
            String coverUrl,
            String previewUrl,
            String songUrl,
            String platform,
            Integer backgroundColor,
            Integer accentColor,
            Bitmap coverBitmap,
            ImageLocation imageLocation,
            MessageObject playingMessage
    ) {
        this.trackName = trackName;
        this.artists = artists;
        this.albumName = albumName;
        this.coverUrl = coverUrl;
        this.previewUrl = previewUrl;
        this.songUrl = songUrl;
        this.platform = platform;
        this.backgroundColor = backgroundColor;
        this.accentColor = accentColor;
        this.coverBitmap = coverBitmap;
        this.imageLocation = imageLocation;
        this.playingMessage = playingMessage;
    }

    public NowPlayingCardData withColors(Integer backgroundColor, Integer accentColor, Bitmap coverBitmap, ImageLocation imageLocation) {
        NowPlayingCardData copy = new NowPlayingCardData(
                trackName, artists, albumName, coverUrl, previewUrl, songUrl, platform,
                backgroundColor, accentColor, coverBitmap, imageLocation, playingMessage
        );
        copy.userEmoji = this.userEmoji;
        return copy;
    }

    public static void create(NowPlayingCardData base, TLRPC.Document doc, Callback callback) {
        ImageLocation imageLocation = null;
        if (doc != null) {
            TLRPC.PhotoSize thumb = FileLoader.getClosestPhotoSizeWithSize(doc.thumbs, 1000);
            if (thumb != null) {
                imageLocation = ImageLocation.getForDocument(thumb, doc);
            }
        }
        if (imageLocation == null && base.coverUrl != null && !base.coverUrl.isEmpty()) {
            imageLocation = ImageLocation.getForPath(base.coverUrl);
        }
        if (imageLocation == null) {
            AndroidUtilities.runOnUIThread(() -> callback.onDataLoaded(base.withColors(null, null, null, null)));
            return;
        }

        final ImageLocation finalLocation = imageLocation;
        final ImageReceiver imageReceiver = new ImageReceiver(null);
        final AtomicBoolean completed = new AtomicBoolean(false);
        final Runnable[] timeoutHolder = new Runnable[1];

        Runnable finish = null;
        final java.util.function.Consumer<NowPlayingCardData> deliver = result -> {
            if (!completed.compareAndSet(false, true)) {
                return;
            }
            if (timeoutHolder[0] != null) {
                AndroidUtilities.cancelRunOnUIThread(timeoutHolder[0]);
            }
            imageReceiver.setDelegate(null);
            imageReceiver.onDetachedFromWindow();
            callback.onDataLoaded(result);
        };

        timeoutHolder[0] = () -> deliver.accept(base.withColors(null, null, null, finalLocation));

        AndroidUtilities.runOnUIThread(() -> {
            imageReceiver.onAttachedToWindow();
            imageReceiver.setDelegate((receiver, set, thumb, memCache) -> {
                if (set && !thumb) {
                    final Bitmap bitmap = receiver.getBitmap();
                    Utilities.themeQueue.postRunnable(() -> {
                        int[] colors = extractColors(bitmap);
                        Integer bg = colors != null ? colors[0] : null;
                        Integer accent = colors != null ? colors[1] : null;
                        AndroidUtilities.runOnUIThread(() ->
                                deliver.accept(base.withColors(bg, accent, bitmap, finalLocation))
                        );
                    });
                }
            });
            AndroidUtilities.runOnUIThread(timeoutHolder[0], 15000);
            imageReceiver.setImage(finalLocation, null, null, null, null, 0);
        });
    }

    private static int[] extractColors(Bitmap bitmap) {
        if (bitmap == null || bitmap.isRecycled()) {
            return null;
        }
        Palette palette = Palette.from(bitmap).generate();
        int extractedColor = 0;
        if (palette.getDarkVibrantSwatch() != null) {
            extractedColor = palette.getDarkVibrantSwatch().getRgb();
        } else if (palette.getMutedSwatch() != null) {
            extractedColor = palette.getMutedSwatch().getRgb();
        } else if (palette.getDarkMutedSwatch() != null) {
            extractedColor = palette.getDarkMutedSwatch().getRgb();
        } else if (palette.getDominantSwatch() != null) {
            extractedColor = palette.getDominantSwatch().getRgb();
        } else {
            extractedColor = AndroidUtilities.getDominantColor(bitmap);
        }

        double contrast = ColorUtils.calculateContrast(Color.WHITE, extractedColor);
        int adjustedColor;
        if (contrast > 15.0) {
            adjustedColor = adjustHsl(extractedColor, 2f);
        } else if (contrast < 10.0) {
            adjustedColor = adjustHsl(extractedColor, 0.5f);
        } else {
            adjustedColor = extractedColor;
        }

        if (ColorUtils.calculateContrast(Color.WHITE, adjustedColor) < 3.0) {
            adjustedColor = ColorUtils.blendARGB(adjustedColor, Color.BLACK, 0.3f);
        }

        float[] hsl = new float[3];
        ColorUtils.colorToHSL(adjustedColor, hsl);
        float targetLum;
        if (hsl[2] <= 0.25f) {
            targetLum = 2f;
        } else if (hsl[2] <= 0.5f) {
            targetLum = 1.5f;
        } else if (hsl[2] <= 0.75f) {
            targetLum = 1.0f;
        } else {
            targetLum = 0.5f;
        }
        int accentColor = adjustHsl(adjustedColor, targetLum);
        return new int[]{adjustedColor, accentColor};
    }

    public static int adjustHsl(int color, float luminance) {
        float[] hsl = new float[3];
        ColorUtils.colorToHSL(color, hsl);
        hsl[2] = Math.min(1.0f, hsl[2] * luminance);
        return ColorUtils.HSLToColor(hsl);
    }
}
