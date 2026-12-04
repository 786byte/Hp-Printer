package app.quickprint

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.View
import android.widget.TextView

/** Design tokens: a dark, glossy look with a violet → pink accent. */
object T {
    val bg = Color.parseColor("#0A0A10")
    val card = Color.parseColor("#14141E")
    val cardStroke = Color.parseColor("#23233A")
    val field = Color.parseColor("#1C1C2A")
    val fieldStroke = Color.parseColor("#2C2C44")
    val text = Color.parseColor("#F4F3FF")
    val sub = Color.parseColor("#A5A3C2")
    val faint = Color.parseColor("#6E6C8C")
    val accent = Color.parseColor("#A78BFA")
    val violet = Color.parseColor("#7C5CFF")
    val pink = Color.parseColor("#FF5CAA")
    val orange = Color.parseColor("#FF9A5C")
    val good = Color.parseColor("#34D399")
    val warn = Color.parseColor("#FBBF24")
    val bad = Color.parseColor("#F87171")
    val gradient = intArrayOf(violet, Color.parseColor("#B04CFF"), pink)

    fun rounded(color: Int, radius: Float, stroke: Int = 0, strokeColor: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
            if (stroke > 0) setStroke(stroke, strokeColor)
        }

    fun gradient(radius: Float, colors: IntArray = gradient): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors).apply { cornerRadius = radius }

    /** Adds a touch ripple on top of [content]. */
    fun ripple(content: Drawable, radius: Float): RippleDrawable =
        RippleDrawable(ColorStateList.valueOf(Color.argb(60, 255, 255, 255)), content, rounded(Color.WHITE, radius))

    /** Paints a TextView's text with the accent gradient. */
    fun gradientText(tv: TextView) {
        tv.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            val t = v as TextView
            val w = t.paint.measureText(t.text.toString())
            t.paint.shader = LinearGradient(0f, 0f, w, 0f, intArrayOf(Color.WHITE, accent, pink), null, Shader.TileMode.CLAMP)
            t.invalidate()
        }
    }
}

/** A rounded progress bar: used for ink tanks and the queue. [level] is 0–100, or -1 for unknown. */
class Bar(ctx: Context) : View(ctx) {
    var level = 0
        set(v) { field = v; invalidate() }
    var colors: IntArray = intArrayOf(T.violet, T.pink)
        set(v) { field = v; invalidate() }
    private val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = T.field }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    override fun onDraw(c: Canvas) {
        val r = height / 2f
        rect.set(0f, 0f, width.toFloat(), height.toFloat())
        c.drawRoundRect(rect, r, r, track)
        if (level <= 0) return
        val w = width * level.coerceIn(0, 100) / 100f
        rect.set(0f, 0f, maxOf(w, height.toFloat()), height.toFloat())
        val cs = if (colors.size == 1) intArrayOf(colors[0], colors[0]) else colors
        fill.shader = LinearGradient(0f, 0f, rect.right, 0f, cs, null, Shader.TileMode.CLAMP)
        c.drawRoundRect(rect, r, r, fill)
    }
}
