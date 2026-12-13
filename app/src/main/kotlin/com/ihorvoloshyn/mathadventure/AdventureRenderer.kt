package com.ihorvoloshyn.mathadventure

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.view.MotionEvent
import android.view.View
import kotlin.math.max
import kotlin.math.min

/**
 * Fixed-camera 2.5D renderer. All scene and character artwork is supplied by
 * scalable Android vector drawables so it remains crisp across screen sizes.
 */
class AdventureRenderer(context: Context) : View(context) {
    private var stage = 0
    private var victory = false
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    private val house = artwork(R.drawable.house)
    private val village = artwork(R.drawable.village)
    private val forest = artwork(R.drawable.forest)
    private val clearing = artwork(R.drawable.battle_field)
    private val hero = artwork(R.drawable.knight)
    private val pet = artwork(R.drawable.pet)
    private val monster = artwork(R.drawable.monster)

    init { isClickable = true }

    fun setStage(value: Int) { stage = value.coerceIn(0, 4); invalidate() }
    fun setVictory(value: Boolean) { victory = value; invalidate() }
    fun setEquippedWeapon(visualId: String?) {}
    fun setHeroClass(value: String) {}
    override fun onTouchEvent(event: MotionEvent): Boolean = true

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        when (stage) {
            0 -> drawExplorationScene(canvas, house, w, h, showCharacters = true)
            1 -> drawExplorationScene(canvas, village, w, h, showCharacters = true)
            2 -> drawExplorationScene(canvas, forest, w, h, showCharacters = true)
            3, 4 -> drawBattleScene(canvas, w, h)
        }
    }

    private fun drawExplorationScene(
        canvas: Canvas,
        background: Drawable,
        w: Float,
        h: Float,
        showCharacters: Boolean
    ) {
        drawCover(canvas, background, RectF(0f, 0f, w, h))
        // A restrained foreground vignette gives the flat artwork depth without
        // introducing camera movement, 3D meshes, or procedural scenery.
        paint.color = 0x160D1B16
        canvas.drawRect(0f, h * .72f, w, h, paint)
        if (showCharacters) {
            val heroHeight = h * .34f
            val heroWidth = heroHeight * .70f
            val petHeight = h * .19f
            drawContain(canvas, hero, RectF(w * .18f, h * .63f, w * .18f + heroWidth, h * .63f + heroHeight))
            drawContain(canvas, pet, RectF(w * .18f + heroWidth * .72f, h * .77f, w * .18f + heroWidth * .72f + petHeight, h * .77f + petHeight))
        }
    }

    private fun drawBattleScene(canvas: Canvas, w: Float, h: Float) {
        drawCover(canvas, clearing, RectF(0f, 0f, w, h))
        paint.color = if (victory) 0x163B6B28 else 0x10000000
        canvas.drawRect(0f, 0f, w, h, paint)

        val ground = h * .82f
        val heroHeight = h * .43f
        val heroWidth = heroHeight * .70f
        val enemyHeight = h * .47f
        val enemyWidth = enemyHeight * .83f
        val petHeight = h * .20f

        drawContain(canvas, hero, RectF(w * .08f, ground - heroHeight, w * .08f + heroWidth, ground))
        drawContain(canvas, pet, RectF(w * .30f, ground - petHeight, w * .30f + petHeight, ground))
        drawContain(canvas, monster, RectF(w * .92f - enemyWidth, ground - enemyHeight, w * .92f, ground))

        if (victory) {
            paint.color = 0xFFFFE28A.toInt()
            val cx = w * .51f
            val cy = h * .30f
            for (i in 0 until 8) {
                val angle = i * (Math.PI / 4.0)
                val x = cx + kotlin.math.cos(angle).toFloat() * w * .075f
                val y = cy + kotlin.math.sin(angle).toFloat() * h * .075f
                canvas.drawCircle(x, y, max(2f, w * .004f), paint)
            }
        }
    }

    private fun artwork(id: Int): Drawable =
        requireNotNull(resources.getDrawable(id, context.theme)).mutate()

    private fun drawCover(canvas: Canvas, drawable: Drawable, destination: RectF) {
        val iw = drawable.intrinsicWidth.coerceAtLeast(1).toFloat()
        val ih = drawable.intrinsicHeight.coerceAtLeast(1).toFloat()
        val scale = max(destination.width() / iw, destination.height() / ih)
        val width = iw * scale
        val height = ih * scale
        val left = destination.centerX() - width / 2f
        val top = destination.centerY() - height / 2f
        drawDrawable(canvas, drawable, RectF(left, top, left + width, top + height))
    }

    private fun drawContain(canvas: Canvas, drawable: Drawable, destination: RectF) {
        val iw = drawable.intrinsicWidth.coerceAtLeast(1).toFloat()
        val ih = drawable.intrinsicHeight.coerceAtLeast(1).toFloat()
        val scale = min(destination.width() / iw, destination.height() / ih)
        val width = iw * scale
        val height = ih * scale
        val left = destination.centerX() - width / 2f
        val top = destination.bottom - height
        drawDrawable(canvas, drawable, RectF(left, top, left + width, top + height))
    }

    private fun drawDrawable(canvas: Canvas, drawable: Drawable, bounds: RectF) {
        drawable.bounds = Rect(
            bounds.left.toInt(),
            bounds.top.toInt(),
            bounds.right.toInt(),
            bounds.bottom.toInt()
        )
        drawable.draw(canvas)
    }
}
