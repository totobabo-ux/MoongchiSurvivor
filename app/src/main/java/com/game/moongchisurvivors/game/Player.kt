package com.game.moongchisurvivors.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path

class Player(x: Float, y: Float) {
    var pos = Vec2(x, y)
    var speed = 260f
    var maxHp = 100f
    var hp = 100f
    var xp = 0
    var level = 1
    var xpToNext = 20
    var dead = false
    var inputDir = Vec2()
    private var hitFlash = 0f

    // Passive skill stats
    var hpRegen = 0f
    var lifesteal = 0f
    var damageReduction = 0f
    var xpMultiplier = 1f

    var onDied: (() -> Unit)? = null
    var onHpChanged: ((Float, Float) -> Unit)? = null
    var onLeveledUp: ((Int) -> Unit)? = null
    var onXpChanged: ((Int, Int) -> Unit)? = null
    var onHitFlash: (() -> Unit)? = null

    fun update(dt: Float) {
        if (dead) return
        val len = inputDir.length()
        if (len > 0.001f) {
            val n = if (len > 1f) inputDir.normalized() else inputDir
            pos.x += n.x * speed * dt
            pos.y += n.y * speed * dt
        }
        if (hitFlash > 0f) hitFlash -= dt
        if (hpRegen > 0f && hp < maxHp) {
            hp = minOf(hp + hpRegen * dt, maxHp)
            onHpChanged?.invoke(hp, maxHp)
        }
    }

    fun takeDamage(amount: Float) {
        if (dead) return
        hp -= amount * (1f - damageReduction)
        hitFlash = 0.15f
        onHitFlash?.invoke()
        onHpChanged?.invoke(hp, maxHp)
        if (hp <= 0f) {
            dead = true
            onDied?.invoke()
        }
    }

    fun addXp(amount: Int) {
        xp += if (xpMultiplier > 1f) (amount * xpMultiplier).toInt() else amount
        onXpChanged?.invoke(xp, xpToNext)
        while (xp >= xpToNext) {
            xp -= xpToNext
            level++
            xpToNext = (xpToNext * 1.3f).toInt()
            onLeveledUp?.invoke(level)
            onXpChanged?.invoke(xp, xpToNext)
        }
    }

    fun draw(canvas: Canvas, paint: Paint, eng: GameEngine) {
        val sx = eng.wx(pos.x)
        val sy = eng.wy(pos.y)
        val s = eng.scale
        val flash = hitFlash > 0f
        paint.style = Paint.Style.FILL

        if (dead) {
            paint.color = Color.rgb(200, 195, 190)
            canvas.drawCircle(sx, sy - 8f * s, 18f * s, paint)
            paint.color = Color.rgb(50, 40, 35)
            paint.textSize = 12f * s
            canvas.drawText("x_x", sx - 12f * s, sy - 4f * s, paint)
            paint.style = Paint.Style.FILL
            return
        }

        val white    = if (flash) Color.rgb(255, 200, 200) else Color.rgb(255, 252, 248)
        val cream    = if (flash) Color.rgb(245, 185, 185) else Color.rgb(235, 220, 205)
        val pink     = if (flash) Color.rgb(255, 140, 140) else Color.rgb(255, 168, 185)
        val eyeColor = Color.rgb(22, 14, 10)
        val noseColor= if (flash) Color.rgb(130, 30, 30)  else Color.rgb(30, 18, 18)

        // --- TAIL (뒤쪽, 몸통 먼저 그리기 전에) ---
        paint.color = white
        canvas.drawCircle(sx + 19f * s, sy - 10f * s, 9f * s,  paint)
        canvas.drawCircle(sx + 15f * s, sy - 18f * s, 8f * s,  paint)
        canvas.drawCircle(sx + 8f  * s, sy - 23f * s, 7f * s,  paint)
        canvas.drawCircle(sx + 1f  * s, sy - 26f * s, 6f * s,  paint)

        // --- BODY (복슬복슬한 몸통) ---
        val by = sy + 2f * s
        val br = 17f * s
        paint.color = white
        for (i in 0 until 12) {
            val a = i * Math.PI * 2.0 / 12
            canvas.drawCircle(
                (sx + Math.cos(a) * br).toFloat(),
                (by + Math.sin(a) * br).toFloat(),
                9f * s, paint
            )
        }
        canvas.drawCircle(sx, by, br, paint)

        // --- 앞발 ---
        paint.color = white
        canvas.drawRoundRect(sx - 13f * s, by + 11f * s, sx - 5f * s, by + 23f * s, 4f * s, 4f * s, paint)
        canvas.drawRoundRect(sx + 5f  * s, by + 11f * s, sx + 13f * s, by + 23f * s, 4f * s, 4f * s, paint)
        paint.color = cream
        canvas.drawCircle(sx - 9f * s, by + 22f * s, 5f * s, paint)
        canvas.drawCircle(sx + 9f * s, by + 22f * s, 5f * s, paint)

        // --- HEAD (복슬복슬한 머리) ---
        val hy = sy - 29f * s
        val hr = 14f * s
        paint.color = white
        for (i in 0 until 10) {
            val a = i * Math.PI * 2.0 / 10
            canvas.drawCircle(
                (sx + Math.cos(a) * hr).toFloat(),
                (hy + Math.sin(a) * hr).toFloat(),
                7f * s, paint
            )
        }
        canvas.drawCircle(sx, hy, hr, paint)

        // --- 귀 (머리 위에 그리기) ---
        // 왼쪽 귀 외곽 (흰색)
        paint.color = white
        canvas.drawPath(Path().apply {
            moveTo(sx - 10f * s, hy - 10f * s)
            lineTo(sx - 16f * s, hy - 29f * s)
            lineTo(sx - 1f  * s, hy - 13f * s)
            close()
        }, paint)
        // 오른쪽 귀 외곽 (흰색)
        canvas.drawPath(Path().apply {
            moveTo(sx + 1f  * s, hy - 13f * s)
            lineTo(sx + 16f * s, hy - 29f * s)
            lineTo(sx + 10f * s, hy - 10f * s)
            close()
        }, paint)
        // 왼쪽 귀 내측 (핑크)
        paint.color = pink
        canvas.drawPath(Path().apply {
            moveTo(sx - 10f * s, hy - 12f * s)
            lineTo(sx - 13f * s, hy - 25f * s)
            lineTo(sx - 2f  * s, hy - 14f * s)
            close()
        }, paint)
        // 오른쪽 귀 내측 (핑크)
        canvas.drawPath(Path().apply {
            moveTo(sx + 2f  * s, hy - 14f * s)
            lineTo(sx + 13f * s, hy - 25f * s)
            lineTo(sx + 10f * s, hy - 12f * s)
            close()
        }, paint)

        // --- 주둥이 (볼록 나온 부분) ---
        paint.color = cream
        canvas.drawCircle(sx, hy + 7f * s, 8f * s, paint)

        // --- 눈 ---
        paint.color = eyeColor
        canvas.drawCircle(sx - 6f * s, hy - 1f * s, 3.5f * s, paint)
        canvas.drawCircle(sx + 6f * s, hy - 1f * s, 3.5f * s, paint)
        // 눈 하이라이트
        paint.color = Color.WHITE
        canvas.drawCircle(sx - 5f  * s, hy - 2.5f * s, 1.3f * s, paint)
        canvas.drawCircle(sx + 7f  * s, hy - 2.5f * s, 1.3f * s, paint)

        // --- 코 (세 원으로 버튼 코) ---
        paint.color = noseColor
        canvas.drawCircle(sx - 2.5f * s, hy + 5f * s, 2.8f * s, paint)
        canvas.drawCircle(sx + 2.5f * s, hy + 5f * s, 2.8f * s, paint)
        canvas.drawCircle(sx,             hy + 7f * s, 2.8f * s, paint)

        // --- 입 (미소 곡선) ---
        paint.style = Paint.Style.STROKE
        paint.color = noseColor
        paint.strokeWidth = 1.5f * s
        canvas.drawPath(Path().apply {
            moveTo(sx - 3f * s, hy + 11f * s)
            quadTo(sx, hy + 15f * s, sx + 3f * s, hy + 11f * s)
        }, paint)
        paint.style = Paint.Style.FILL
    }
}
