package com.game.moongchisurvivors.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path

class Boss(pos: Vec2) : Enemy(pos) {
    override var speed = 55f
    override var maxHp = 800f
    override var hp = 800f
    override var damage = 25f
    override var xpValue = 100

    private val chargeSpeed = 320f
    private val chargeDuration = 0.55f
    private var chargeTimer = 4f + Math.random().toFloat() * 3f
    private var chargeTimeLeft = 0f
    private var chargeDir = Vec2()
    private var charging = false

    override fun update(dt: Float, engine: GameEngine) {
        if (!alive) return
        if (charging) {
            pos.x += chargeDir.x * chargeSpeed * dt
            pos.y += chargeDir.y * chargeSpeed * dt
            chargeTimeLeft -= dt
            if (chargeTimeLeft <= 0f) charging = false
        } else {
            val dir = pos.dirTo(engine.player.pos)
            pos.x += dir.x * speed * dt
            pos.y += dir.y * speed * dt
            chargeTimer -= dt
            if (chargeTimer <= 0f && !engine.player.dead) {
                charging = true
                chargeDir = pos.dirTo(engine.player.pos)
                chargeTimeLeft = chargeDuration
                chargeTimer = 4f + Math.random().toFloat() * 3f
            }
        }
        applyContactDamage(dt, engine, 30f)
    }

    override fun draw(canvas: Canvas, paint: Paint, eng: GameEngine) {
        val sx = eng.wx(pos.x)
        val sy = eng.wy(pos.y)
        val s = eng.scale
        paint.style = Paint.Style.FILL

        when (eng.stage % 3) {
            1    -> drawBulldog(canvas, paint, sx, sy, s)
            2    -> drawShepherd(canvas, paint, sx, sy, s)
            else -> drawWolf(canvas, paint, sx, sy, s)
        }

        // HP bar
        val barW = 72f * s
        val barH = 7f * s
        val barX = sx - barW / 2f
        val barY = sy - 64f * s
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(40, 0, 0)
        canvas.drawRect(barX, barY, barX + barW, barY + barH, paint)
        val barColor = when (eng.stage % 3) {
            1    -> Color.rgb(220,  80,  30)
            2    -> Color.rgb(200, 120,  20)
            else -> Color.rgb(160,  40, 200)
        }
        paint.color = barColor
        canvas.drawRect(barX, barY, barX + barW * (hp / maxHp).coerceIn(0f, 1f), barY + barH, paint)

        val label = when (eng.stage % 3) { 1 -> "불독 BOSS"; 2 -> "셰퍼드 BOSS"; else -> "늑대 BOSS" }
        paint.textSize = 11f * s
        paint.color = Color.WHITE
        canvas.drawText(label, sx - 28f * s, barY - 5f * s, paint)
    }

    // ── 불독 ─────────────────────────────────────────────────────────
    private fun drawBulldog(canvas: Canvas, paint: Paint, sx: Float, sy: Float, s: Float) {
        val base = if (charging) Color.rgb(215, 145, 75) else Color.rgb(178, 122, 65)
        val dark = Color.rgb(108, 68, 28)
        val jowl = Color.rgb(228, 168, 132)
        val nose = Color.rgb(26, 12, 6)

        // 몸통
        paint.color = base
        canvas.drawCircle(sx, sy + 4f * s, 22f * s, paint)

        // 뒷다리
        paint.color = dark
        canvas.drawRoundRect(sx - 16f * s, sy + 18f * s, sx - 7f * s,  sy + 28f * s, 3f * s, 3f * s, paint)
        canvas.drawRoundRect(sx + 7f  * s, sy + 18f * s, sx + 16f * s, sy + 28f * s, 3f * s, 3f * s, paint)

        // 처진 귀 (머리 뒤)
        paint.color = dark
        canvas.drawRoundRect(sx - 36f * s, sy - 28f * s, sx - 18f * s, sy - 2f * s, 8f * s, 8f * s, paint)
        canvas.drawRoundRect(sx + 18f * s, sy - 28f * s, sx + 36f * s, sy - 2f * s, 8f * s, 8f * s, paint)

        // 머리 (넓적)
        paint.color = base
        canvas.drawCircle(sx, sy - 18f * s, 21f * s, paint)

        // 앞다리
        paint.color = base
        canvas.drawRoundRect(sx - 22f * s, sy + 14f * s, sx - 10f * s, sy + 30f * s, 5f * s, 5f * s, paint)
        canvas.drawRoundRect(sx + 10f * s, sy + 14f * s, sx + 22f * s, sy + 30f * s, 5f * s, 5f * s, paint)

        // 볼살 (처진 볼)
        paint.color = jowl
        canvas.drawCircle(sx - 15f * s, sy - 8f * s, 10f * s, paint)
        canvas.drawCircle(sx + 15f * s, sy - 8f * s, 10f * s, paint)

        // 이마 주름
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.5f * s
        paint.color = dark
        canvas.drawArc(sx - 11f * s, sy - 34f * s, sx + 11f * s, sy - 23f * s, 0f, 180f, false, paint)
        paint.style = Paint.Style.FILL

        // 눈 (작고 찡그린)
        paint.color = Color.rgb(32, 16, 6)
        canvas.drawCircle(sx - 9f * s, sy - 24f * s, 3.5f * s, paint)
        canvas.drawCircle(sx + 9f * s, sy - 24f * s, 3.5f * s, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(sx - 8f  * s, sy - 25.5f * s, 1.2f * s, paint)
        canvas.drawCircle(sx + 10f * s, sy - 25.5f * s, 1.2f * s, paint)

        // 코 (넓적)
        paint.color = nose
        canvas.drawCircle(sx - 5f * s, sy - 12f * s, 6f * s, paint)
        canvas.drawCircle(sx + 5f * s, sy - 12f * s, 6f * s, paint)
        canvas.drawCircle(sx,           sy - 10f * s, 6f * s, paint)

        // 언더바이트 이빨
        paint.color = Color.rgb(242, 238, 222)
        canvas.drawRoundRect(sx - 13f * s, sy - 4f * s, sx - 6f * s,  sy + 3f * s, 2f * s, 2f * s, paint)
        canvas.drawRoundRect(sx - 3f  * s, sy - 4f * s, sx + 3f * s,  sy + 3f * s, 2f * s, 2f * s, paint)
        canvas.drawRoundRect(sx + 6f  * s, sy - 4f * s, sx + 13f * s, sy + 3f * s, 2f * s, 2f * s, paint)

        // 돌진 글로우
        if (charging) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 4f * s
            paint.color = Color.argb(160, 255, 110, 0)
            canvas.drawCircle(sx, sy - 18f * s, 24f * s, paint)
            paint.style = Paint.Style.FILL
        }
    }

    // ── 셰퍼드 ───────────────────────────────────────────────────────
    private fun drawShepherd(canvas: Canvas, paint: Paint, sx: Float, sy: Float, s: Float) {
        val tan   = if (charging) Color.rgb(205, 135, 45) else Color.rgb(170, 108, 30)
        val black = Color.rgb(20, 16, 10)
        val light = Color.rgb(220, 182, 112)

        // 몸통
        paint.color = tan
        canvas.drawCircle(sx, sy + 4f * s, 22f * s, paint)

        // 등 검은 무늬
        paint.color = black
        canvas.drawCircle(sx, sy - 6f * s, 14f * s, paint)

        // 뒷다리
        paint.color = tan
        canvas.drawRoundRect(sx - 16f * s, sy + 18f * s, sx - 7f * s,  sy + 28f * s, 3f * s, 3f * s, paint)
        canvas.drawRoundRect(sx + 7f  * s, sy + 18f * s, sx + 16f * s, sy + 28f * s, 3f * s, 3f * s, paint)

        // 뾰족 귀 (머리 뒤)
        paint.color = tan
        canvas.drawPath(Path().apply {
            moveTo(sx - 13f * s, sy - 30f * s)
            lineTo(sx - 22f * s, sy - 54f * s)
            lineTo(sx - 2f  * s, sy - 34f * s)
            close()
        }, paint)
        canvas.drawPath(Path().apply {
            moveTo(sx + 2f  * s, sy - 34f * s)
            lineTo(sx + 22f * s, sy - 54f * s)
            lineTo(sx + 13f * s, sy - 30f * s)
            close()
        }, paint)
        // 귀 내측
        paint.color = light
        canvas.drawPath(Path().apply {
            moveTo(sx - 13f * s, sy - 32f * s)
            lineTo(sx - 19f * s, sy - 50f * s)
            lineTo(sx - 3f  * s, sy - 36f * s)
            close()
        }, paint)
        canvas.drawPath(Path().apply {
            moveTo(sx + 3f  * s, sy - 36f * s)
            lineTo(sx + 19f * s, sy - 50f * s)
            lineTo(sx + 13f * s, sy - 32f * s)
            close()
        }, paint)

        // 머리
        paint.color = tan
        canvas.drawCircle(sx, sy - 20f * s, 17f * s, paint)

        // 검은 이마·눈 주변
        paint.color = black
        canvas.drawCircle(sx, sy - 27f * s, 11f * s, paint)

        // 앞다리
        paint.color = tan
        canvas.drawRoundRect(sx - 22f * s, sy + 14f * s, sx - 10f * s, sy + 30f * s, 5f * s, 5f * s, paint)
        canvas.drawRoundRect(sx + 10f * s, sy + 14f * s, sx + 22f * s, sy + 30f * s, 5f * s, 5f * s, paint)

        // 주둥이 (밝은 갈색)
        paint.color = light
        canvas.drawCircle(sx, sy - 14f * s, 10f * s, paint)

        // 눈 (크고 날카로운)
        paint.color = Color.rgb(50, 32, 6)
        canvas.drawCircle(sx - 8f * s, sy - 22f * s, 4.5f * s, paint)
        canvas.drawCircle(sx + 8f * s, sy - 22f * s, 4.5f * s, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(sx - 7f  * s, sy - 23.5f * s, 1.5f * s, paint)
        canvas.drawCircle(sx + 9.5f * s, sy - 23.5f * s, 1.5f * s, paint)

        // 코
        paint.color = black
        canvas.drawCircle(sx - 4f * s, sy - 11f * s, 4.5f * s, paint)
        canvas.drawCircle(sx + 4f * s, sy - 11f * s, 4.5f * s, paint)
        canvas.drawCircle(sx,           sy - 9f  * s, 4.5f * s, paint)

        // 돌진 글로우
        if (charging) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 4f * s
            paint.color = Color.argb(160, 255, 140, 0)
            canvas.drawCircle(sx, sy - 20f * s, 20f * s, paint)
            paint.style = Paint.Style.FILL
        }
    }

    // ── 늑대 ─────────────────────────────────────────────────────────
    private fun drawWolf(canvas: Canvas, paint: Paint, sx: Float, sy: Float, s: Float) {
        val gray  = if (charging) Color.rgb(158, 160, 175) else Color.rgb(100, 104, 118)
        val dark  = Color.rgb(42, 44, 52)
        val light = Color.rgb(202, 204, 212)

        // 몸통
        paint.color = gray
        canvas.drawCircle(sx, sy + 4f * s, 24f * s, paint)

        // 등 어두운 패치
        paint.color = dark
        canvas.drawCircle(sx, sy - 4f * s, 17f * s, paint)

        // 뒷다리
        paint.color = gray
        canvas.drawRoundRect(sx - 18f * s, sy + 18f * s, sx - 8f * s,  sy + 32f * s, 4f * s, 4f * s, paint)
        canvas.drawRoundRect(sx + 8f  * s, sy + 18f * s, sx + 18f * s, sy + 32f * s, 4f * s, 4f * s, paint)

        // 귀 (높고 날카로운)
        paint.color = gray
        canvas.drawPath(Path().apply {
            moveTo(sx - 13f * s, sy - 33f * s)
            lineTo(sx - 24f * s, sy - 58f * s)
            lineTo(sx - 2f  * s, sy - 37f * s)
            close()
        }, paint)
        canvas.drawPath(Path().apply {
            moveTo(sx + 2f  * s, sy - 37f * s)
            lineTo(sx + 24f * s, sy - 58f * s)
            lineTo(sx + 13f * s, sy - 33f * s)
            close()
        }, paint)
        // 귀 내측 (어두운)
        paint.color = dark
        canvas.drawPath(Path().apply {
            moveTo(sx - 13f * s, sy - 35f * s)
            lineTo(sx - 20f * s, sy - 54f * s)
            lineTo(sx - 3f  * s, sy - 38f * s)
            close()
        }, paint)
        canvas.drawPath(Path().apply {
            moveTo(sx + 3f  * s, sy - 38f * s)
            lineTo(sx + 20f * s, sy - 54f * s)
            lineTo(sx + 13f * s, sy - 35f * s)
            close()
        }, paint)

        // 머리
        paint.color = gray
        canvas.drawCircle(sx, sy - 22f * s, 17f * s, paint)

        // 이마 어두운
        paint.color = dark
        canvas.drawCircle(sx, sy - 28f * s, 12f * s, paint)

        // 앞다리
        paint.color = gray
        canvas.drawRoundRect(sx - 23f * s, sy + 14f * s, sx - 10f * s, sy + 32f * s, 5f * s, 5f * s, paint)
        canvas.drawRoundRect(sx + 10f * s, sy + 14f * s, sx + 23f * s, sy + 32f * s, 5f * s, 5f * s, paint)

        // 주둥이 (길고 좁은)
        paint.color = light
        canvas.drawCircle(sx, sy - 13f * s, 11f * s, paint)

        // 눈 (노랗게 빛나는)
        paint.color = Color.argb(70, 255, 220, 0)
        canvas.drawCircle(sx - 8f * s, sy - 24f * s, 9f * s, paint)
        canvas.drawCircle(sx + 8f * s, sy - 24f * s, 9f * s, paint)
        paint.color = Color.rgb(232, 192, 0)
        canvas.drawCircle(sx - 8f * s, sy - 24f * s, 5.5f * s, paint)
        canvas.drawCircle(sx + 8f * s, sy - 24f * s, 5.5f * s, paint)
        // 세로 동공
        paint.color = Color.rgb(6, 3, 0)
        canvas.drawCircle(sx - 8f * s, sy - 24f * s, 2.5f * s, paint)
        canvas.drawCircle(sx + 8f * s, sy - 24f * s, 2.5f * s, paint)

        // 코
        paint.color = dark
        canvas.drawCircle(sx - 4f * s, sy - 10f * s, 4.5f * s, paint)
        canvas.drawCircle(sx + 4f * s, sy - 10f * s, 4.5f * s, paint)
        canvas.drawCircle(sx,           sy - 8f  * s, 4.5f * s, paint)

        // 송곳니
        paint.color = Color.rgb(238, 233, 218)
        canvas.drawPath(Path().apply {
            moveTo(sx - 9f * s, sy - 5f * s)
            lineTo(sx - 6f * s, sy - 5f * s)
            lineTo(sx - 7.5f * s, sy + 2f * s)
            close()
        }, paint)
        canvas.drawPath(Path().apply {
            moveTo(sx + 6f * s, sy - 5f * s)
            lineTo(sx + 9f * s, sy - 5f * s)
            lineTo(sx + 7.5f * s, sy + 2f * s)
            close()
        }, paint)

        // 돌진 아우라 (보라빛)
        if (charging) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 4f * s
            paint.color = Color.argb(180, 130, 90, 255)
            canvas.drawCircle(sx, sy - 22f * s, 21f * s, paint)
            canvas.drawCircle(sx, sy + 4f  * s, 28f * s, paint)
            paint.style = Paint.Style.FILL
        }
    }
}
