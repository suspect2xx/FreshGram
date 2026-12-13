package com.pulsixgram.messenger.utils.ui

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import org.telegram.messenger.AndroidUtilities.dp
import org.telegram.ui.ActionBar.Theme

object UIUtil {
    @JvmStatic
    fun createBottomFade(color: Int): Drawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(color and 0x00FFFFFF, color)
        )
    }
}

object ChatHeaderUiHelper {
    @JvmStatic
    fun setupGlassAvatarContainer(view: View?) {
    }

    @JvmStatic
    fun getAvatarContainerLeftMargin(isSettings: Boolean): Float = 56f
}

class AddButtonDrawable(context: android.content.Context) : Drawable() {
    var translateX: Float = 0f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Theme.getColor(Theme.key_featuredStickers_addButton)
        strokeWidth = dp(2f).toFloat()
        strokeCap = Paint.Cap.ROUND
    }

    fun updateColors(resourcesProvider: Theme.ResourcesProvider?) {
        paint.color = Theme.getColor(Theme.key_featuredStickers_addButton, resourcesProvider)
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val cx = b.exactCenterX()
        val cy = b.exactCenterY()
        val r = dp(7f).toFloat()
        canvas.drawLine(cx - r, cy, cx + r, cy, paint)
        canvas.drawLine(cx, cy - r, cx, cy + r, paint)
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    override fun getIntrinsicWidth(): Int = dp(24f)
    override fun getIntrinsicHeight(): Int = dp(24f)
}
