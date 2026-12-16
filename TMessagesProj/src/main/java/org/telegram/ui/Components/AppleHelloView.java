package org.telegram.ui.Components;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import android.view.animation.PathInterpolator;

import org.telegram.messenger.AndroidUtilities;

/**
 * Cursive iPhone-style "hello" stroke with a Liquid Glass effect directly on the lettering.
 */
public class AppleHelloView extends View {

    private final Path sourcePath;
    private final PathMeasure pathMeasure;
    private final float totalLength;
    private final RectF pathBounds = new RectF();
    private final Path segmentPath = new Path();
    private final Path scaledPath = new Path();
    private final Matrix scaleMatrix = new Matrix();

    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint specularPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private ValueAnimator strokeAnimator;
    private float progress = 0f;
    private int lastWidth = -1;
    private Runnable onFinishedListener;

    public AppleHelloView(Context context) {
        super(context);
        setLayerType(LAYER_TYPE_SOFTWARE, null);

        sourcePath = buildHelloPath();
        sourcePath.computeBounds(pathBounds, true);
        pathMeasure = new PathMeasure(sourcePath, false);
        totalLength = pathMeasure.getLength();

        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setStrokeJoin(Paint.Join.ROUND);
        glowPaint.setStrokeWidth(AndroidUtilities.dpf2(12f));
        glowPaint.setMaskFilter(new BlurMaskFilter(AndroidUtilities.dp(10), BlurMaskFilter.Blur.NORMAL));

        bodyPaint.setStyle(Paint.Style.STROKE);
        bodyPaint.setStrokeCap(Paint.Cap.ROUND);
        bodyPaint.setStrokeJoin(Paint.Join.ROUND);
        bodyPaint.setStrokeWidth(AndroidUtilities.dpf2(6.5f));

        specularPaint.setStyle(Paint.Style.STROKE);
        specularPaint.setStrokeCap(Paint.Cap.ROUND);
        specularPaint.setStrokeJoin(Paint.Join.ROUND);
        specularPaint.setStrokeWidth(AndroidUtilities.dpf2(1.8f));
        specularPaint.setColor(0x88FFFFFF);
        specularPaint.setMaskFilter(new BlurMaskFilter(AndroidUtilities.dpf2(0.8f), BlurMaskFilter.Blur.NORMAL));
    }

    public void setOnFinishedListener(Runnable listener) {
        this.onFinishedListener = listener;
    }

    public boolean isAnimationDone() {
        return progress >= 0.99f;
    }

    public void startAnimation() {
        if (strokeAnimator != null) {
            strokeAnimator.cancel();
        }
        progress = 0f;
        strokeAnimator = ValueAnimator.ofFloat(0f, 1f);
        strokeAnimator.setDuration(2200L);
        strokeAnimator.setInterpolator(new PathInterpolator(0.4f, 0f, 0.2f, 1f));
        strokeAnimator.addUpdateListener(anim -> {
            progress = (float) anim.getAnimatedValue();
            invalidate();
            if (progress >= 0.99f && onFinishedListener != null) {
                Runnable r = onFinishedListener;
                onFinishedListener = null;
                r.run();
            }
        });
        strokeAnimator.start();
    }

    public void skipToEnd() {
        if (isAnimationDone()) {
            return;
        }
        if (strokeAnimator != null) {
            strokeAnimator.cancel();
        }
        strokeAnimator = ValueAnimator.ofFloat(progress, 1f);
        strokeAnimator.setDuration(220L);
        strokeAnimator.addUpdateListener(anim -> {
            progress = (float) anim.getAnimatedValue();
            invalidate();
            if (progress >= 0.99f && onFinishedListener != null) {
                Runnable r = onFinishedListener;
                onFinishedListener = null;
                r.run();
            }
        });
        strokeAnimator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (strokeAnimator != null) {
            strokeAnimator.cancel();
            strokeAnimator = null;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        final int w = getWidth();
        final int h = getHeight();
        final float clamped = Math.max(0f, Math.min(1f, progress));
        if (clamped <= 0f || totalLength <= 0f || w <= 0 || h <= 0) {
            return;
        }

        if (lastWidth != w) {
            lastWidth = w;
            bodyPaint.setShader(new LinearGradient(
                    w * 0.1f, 0f, w * 0.9f, 0f,
                    new int[]{0xDD7DD3FC, 0xDD818CF8, 0xDDC084FC, 0xDD67E8F9},
                    null,
                    Shader.TileMode.CLAMP
            ));
            glowPaint.setShader(new LinearGradient(
                    w * 0.1f, 0f, w * 0.9f, 0f,
                    new int[]{0x6638BDF8, 0x666366F1, 0x66A855F7, 0x6622D3EE},
                    null,
                    Shader.TileMode.CLAMP
            ));
        }

        segmentPath.reset();
        pathMeasure.getSegment(0f, totalLength * clamped, segmentPath, true);

        final float bw = Math.max(1f, pathBounds.width());
        final float bh = Math.max(1f, pathBounds.height());
        final float padX = AndroidUtilities.dp(32);
        final float padY = AndroidUtilities.dp(16);
        final float scaleX = Math.max(0.1f, w - padX) / bw;
        final float scaleY = Math.max(0.1f, h - padY) / bh;
        final float uniformScale = Math.min(scaleX, scaleY);
        final float dx = (w - bw * uniformScale) * 0.5f - pathBounds.left * uniformScale;
        final float dy = (h - bh * uniformScale) * 0.5f - pathBounds.top * uniformScale;

        scaledPath.reset();
        scaledPath.addPath(segmentPath);
        scaleMatrix.reset();
        scaleMatrix.setScale(uniformScale, uniformScale);
        scaleMatrix.postTranslate(dx, dy);
        scaledPath.transform(scaleMatrix);

        canvas.drawPath(scaledPath, glowPaint);
        canvas.drawPath(scaledPath, bodyPaint);

        canvas.save();
        canvas.translate(0f, -AndroidUtilities.dpf2(1.1f));
        canvas.drawPath(scaledPath, specularPaint);
        canvas.restore();
    }

    private static Path buildHelloPath() {
        Path p = new Path();
        // 'h'
        p.moveTo(22f, 82f);
        p.cubicTo(30f, 56f, 44f, 18f, 36f, 14f);
        p.cubicTo(28f, 10f, 20f, 46f, 20f, 82f);
        p.cubicTo(24f, 64f, 36f, 50f, 46f, 52f);
        p.cubicTo(55f, 54f, 52f, 78f, 62f, 82f);

        // 'e'
        p.cubicTo(74f, 84f, 92f, 70f, 92f, 56f);
        p.cubicTo(92f, 46f, 76f, 46f, 72f, 60f);
        p.cubicTo(68f, 76f, 86f, 88f, 104f, 78f);

        // 'l'
        p.cubicTo(118f, 66f, 134f, 22f, 126f, 14f);
        p.cubicTo(118f, 8f, 110f, 52f, 114f, 78f);
        p.cubicTo(118f, 86f, 130f, 84f, 140f, 74f);

        // 'l'
        p.cubicTo(154f, 62f, 168f, 22f, 160f, 14f);
        p.cubicTo(152f, 8f, 144f, 52f, 148f, 78f);
        p.cubicTo(152f, 86f, 166f, 84f, 178f, 72f);

        // 'o'
        p.cubicTo(184f, 60f, 198f, 48f, 214f, 52f);
        p.cubicTo(228f, 56f, 228f, 80f, 210f, 84f);
        p.cubicTo(192f, 88f, 186f, 64f, 200f, 54f);
        p.cubicTo(212f, 46f, 230f, 64f, 248f, 62f);
        return p;
    }
}
