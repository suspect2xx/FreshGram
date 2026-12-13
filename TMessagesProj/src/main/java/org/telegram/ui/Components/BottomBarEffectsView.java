package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;

import org.telegram.messenger.FreshGramConfig;
import org.telegram.ui.DialogsActivity;

import java.util.Random;

/**
 * Draws frost/ice rim & crystals and falling/accumulating snow onto the bottom navigation pill.
 */
public class BottomBarEffectsView extends View {

    private static final int MAX_FLAKES = 70;
    private static final int HEAP_BUCKETS = 48;

    private final View targetPill;
    private final View targetWrapper;

    private final Random random = new Random();
    private final Paint frostFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frostRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint frostCrystalPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint snowFlakePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint snowHeapPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF pillRect = new RectF();
    private final Path clipPath = new Path();
    private final Path snowHeapPath = new Path();

    private final float[] flakeX = new float[MAX_FLAKES];
    private final float[] flakeY = new float[MAX_FLAKES];
    private final float[] flakeRadius = new float[MAX_FLAKES];
    private final float[] flakeSpeed = new float[MAX_FLAKES];
    private final float[] flakePhase = new float[MAX_FLAKES];
    private final int[] flakeAlpha = new int[MAX_FLAKES];
    private boolean flakesInitialized;

    private final float[] snowHeap = new float[HEAP_BUCKETS];
    private long lastFrameTime;

    public BottomBarEffectsView(Context context, View targetPill, View targetWrapper) {
        super(context);
        this.targetPill = targetPill;
        this.targetWrapper = targetWrapper;
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

        frostRimPaint.setStyle(Paint.Style.STROKE);
        frostRimPaint.setStrokeWidth(dpf2(1.4f));

        frostCrystalPaint.setStyle(Paint.Style.STROKE);
        frostCrystalPaint.setStrokeCap(Paint.Cap.ROUND);
        frostCrystalPaint.setStrokeWidth(dpf2(1.0f));
        frostCrystalPaint.setColor(0x99E3F6FF);

        snowFlakePaint.setStyle(Paint.Style.FILL);
        snowHeapPaint.setStyle(Paint.Style.FILL);
        snowHeapPaint.setColor(0xEEFFFFFF);
    }

    public void updateSettings() {
        final boolean frost = FreshGramConfig.bottomBarFrost.get();
        final boolean snow = FreshGramConfig.bottomBarSnow.get();
        if (!snow) {
            java.util.Arrays.fill(snowHeap, 0f);
            flakesInitialized = false;
        }
        setVisibility((frost || snow) ? VISIBLE : GONE);
        lastFrameTime = 0;
        invalidate();
    }

    private void initFlakes(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        for (int i = 0; i < MAX_FLAKES; i++) {
            resetFlake(i, width, true);
        }
        flakesInitialized = true;
    }

    private void resetFlake(int i, int width, boolean randomY) {
        flakeX[i] = random.nextFloat() * Math.max(1, width);
        flakeY[i] = randomY ? -random.nextFloat() * Math.max(1, getHeight()) : -dp(8) - random.nextFloat() * dp(40);
        flakeRadius[i] = dpf2(1.4f + random.nextFloat() * 2.4f);
        flakeSpeed[i] = 0.7f + random.nextFloat() * 0.75f;
        flakePhase[i] = random.nextFloat() * 6.28318f;
        flakeAlpha[i] = 140 + random.nextInt(115);
    }

    private float getPillTopYAt(float x, float left, float top, float right, float radius) {
        if (x < left || x > right) {
            return Float.MAX_VALUE;
        }
        final float leftCx = left + radius;
        final float rightCx = right - radius;
        if (x < leftCx) {
            final float dx = leftCx - x;
            final float dy = (float) Math.sqrt(Math.max(0f, radius * radius - dx * dx));
            return top + radius - dy;
        } else if (x > rightCx) {
            final float dx = x - rightCx;
            final float dy = (float) Math.sqrt(Math.max(0f, radius * radius - dx * dx));
            return top + radius - dy;
        }
        return top;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        final boolean frost = FreshGramConfig.bottomBarFrost.get();
        final boolean snow = FreshGramConfig.bottomBarSnow.get();
        if (!frost && !snow) {
            return;
        }
        if (targetPill == null || targetWrapper == null || targetPill.getWidth() <= 0 || targetPill.getHeight() <= 0) {
            return;
        }
        if (targetWrapper.getVisibility() != VISIBLE || targetWrapper.getAlpha() <= 0.02f) {
            return;
        }

        final float pad = dp(DialogsActivity.MAIN_TABS_MARGIN);
        final float left = targetWrapper.getX() + targetPill.getX() + pad;
        final float top = targetWrapper.getY() + targetPill.getY() + pad;
        final float right = targetWrapper.getX() + targetPill.getX() + targetPill.getWidth() - pad;
        final float bottom = targetWrapper.getY() + targetPill.getY() + targetPill.getHeight() - pad;
        if (right <= left || bottom <= top) {
            return;
        }
        final float radius = dp(DialogsActivity.MAIN_TABS_HEIGHT / 2f);
        pillRect.set(left, top, right, bottom);

        final int save = canvas.save();
        final float wrapperAlpha = targetWrapper.getAlpha();

        if (frost) {
            drawFrost(canvas, radius, wrapperAlpha);
        }

        if (snow) {
            drawSnow(canvas, left, top, right, radius, wrapperAlpha);
            postInvalidateOnAnimation();
        }

        canvas.restoreToCount(save);
    }

    private void drawFrost(Canvas canvas, float radius, float alphaMul) {
        frostFillPaint.setShader(new LinearGradient(
                pillRect.left, pillRect.top, pillRect.left, pillRect.bottom,
                new int[]{
                        applyAlpha(0x36E6F7FF, alphaMul),
                        applyAlpha(0x0CBBE7FF, alphaMul),
                        applyAlpha(0x24D8F2FF, alphaMul)
                },
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(pillRect, radius, radius, frostFillPaint);

        frostRimPaint.setShader(new LinearGradient(
                pillRect.left, pillRect.top, pillRect.left, pillRect.bottom,
                new int[]{
                        applyAlpha(0xB8F2FBFF, alphaMul),
                        applyAlpha(0x389AD8F8, alphaMul),
                        applyAlpha(0x88DFF4FF, alphaMul)
                },
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(pillRect, radius, radius, frostRimPaint);

        clipPath.reset();
        clipPath.addRoundRect(pillRect, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);
        final float w = pillRect.width();
        final float h = pillRect.height();
        final Random frostRng = new Random(1337L);
        frostCrystalPaint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 140; i++) {
            final float rx = frostRng.nextFloat();
            final float edgeBias = frostRng.nextBoolean() ? (frostRng.nextFloat() * frostRng.nextFloat() * 0.28f) : (1f - frostRng.nextFloat() * frostRng.nextFloat() * 0.28f);
            final float px = pillRect.left + rx * w;
            final float py = pillRect.top + edgeBias * h;
            final float r = dpf2(0.55f + frostRng.nextFloat() * 1.15f);
            final int a = (int) ((28 + frostRng.nextInt(55)) * alphaMul);
            frostCrystalPaint.setColor((a << 24) | 0xE6F7FF);
            canvas.drawCircle(px, py, r, frostCrystalPaint);
        }
        canvas.restore();
    }

    private void drawSnow(Canvas canvas, float left, float top, float right, float radius, float alphaMul) {
        final int w = getWidth();
        final int h = getHeight();
        if (!flakesInitialized) {
            initFlakes(w, h);
        }

        final long now = SystemClock.uptimeMillis();
        final float dt = lastFrameTime == 0 ? 0.016f : Math.min(0.05f, (now - lastFrameTime) / 1000f);
        lastFrameTime = now;

        final float speedScale = 0.4f + (FreshGramConfig.bottomBarSnowSpeed.get() / 100f) * 2.2f;
        final int activeCount = Math.max(8, Math.round(MAX_FLAKES * (FreshGramConfig.bottomBarSnowDensity.get() / 100f)));
        final float pillWidth = Math.max(1f, right - left);
        final float maxHeap = dp(6.5f);

        // Gently melt accumulated snow so it stays natural
        for (int b = 0; b < HEAP_BUCKETS; b++) {
            if (snowHeap[b] > 0f) {
                snowHeap[b] = Math.max(0f, snowHeap[b] - dt * dp(0.35f));
            }
        }

        for (int i = 0; i < activeCount; i++) {
            flakePhase[i] += dt * 2.4f;
            flakeY[i] += dp(58f) * flakeSpeed[i] * speedScale * dt;
            flakeX[i] += (float) Math.sin(flakePhase[i]) * dp(16f) * dt;

            if (flakeX[i] < 0) flakeX[i] += w;
            if (flakeX[i] > w) flakeX[i] -= w;

            final float surfaceY = getPillTopYAt(flakeX[i], left, top, right, radius);
            if (surfaceY != Float.MAX_VALUE && flakeY[i] >= surfaceY - dp(1) && flakeY[i] <= surfaceY + dp(10)) {
                int bucket = (int) ((flakeX[i] - left) / pillWidth * HEAP_BUCKETS);
                bucket = Math.max(0, Math.min(HEAP_BUCKETS - 1, bucket));
                final float add = flakeRadius[i] * 0.55f;
                snowHeap[bucket] = Math.min(maxHeap, snowHeap[bucket] + add);
                if (bucket > 0) snowHeap[bucket - 1] = Math.min(maxHeap, snowHeap[bucket - 1] + add * 0.5f);
                if (bucket < HEAP_BUCKETS - 1) snowHeap[bucket + 1] = Math.min(maxHeap, snowHeap[bucket + 1] + add * 0.5f);
                resetFlake(i, w, false);
                continue;
            }

            if (flakeY[i] > h + dp(10)) {
                resetFlake(i, w, false);
                continue;
            }

            snowFlakePaint.setColor(0xFFFFFFFF);
            snowFlakePaint.setAlpha((int) (flakeAlpha[i] * alphaMul));
            canvas.drawCircle(flakeX[i], flakeY[i], flakeRadius[i], snowFlakePaint);
        }

        // Draw accumulated snowdrift along the top contour of the pill
        snowHeapPath.reset();
        final float startX = left + radius * 0.35f;
        final float endX = right - radius * 0.35f;
        final float span = Math.max(1f, endX - startX);
        snowHeapPath.moveTo(startX, getPillTopYAt(startX, left, top, right, radius) + dp(1));
        for (int b = 0; b < HEAP_BUCKETS; b++) {
            final float bx = startX + span * (b / (float) (HEAP_BUCKETS - 1));
            final float by = getPillTopYAt(bx, left, top, right, radius);
            snowHeapPath.lineTo(bx, by - snowHeap[b]);
        }
        for (int b = HEAP_BUCKETS - 1; b >= 0; b--) {
            final float bx = startX + span * (b / (float) (HEAP_BUCKETS - 1));
            final float by = getPillTopYAt(bx, left, top, right, radius);
            snowHeapPath.lineTo(bx, by + dp(1.5f));
        }
        snowHeapPath.close();
        snowHeapPaint.setAlpha((int) (235 * alphaMul));
        canvas.drawPath(snowHeapPath, snowHeapPaint);
    }

    private static int applyAlpha(int color, float factor) {
        final int a = (int) (((color >>> 24) & 0xFF) * factor);
        return (a << 24) | (color & 0x00FFFFFF);
    }
}
