package com.game.moongchisurvivors.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.cos
import kotlin.math.sin

class Particle(x: Float, y: Float, scale: Float) {
    var pos = Vec2(x, y)
    private val angle = Math.random().toFloat() * Math.PI.toFloat() * 2f
    private val spd = (80f + Math.random().toFloat() * 120f) * scale
    private val vel = Vec2(cos(angle) * spd, sin(angle) * spd)
    private var life = 0.4f + Math.random().toFloat() * 0.3f
    private val maxLife = life
    var alive = true
    private val r = 200 + (Math.random() * 55).toInt()
    private val g = (Math.random() * 80).toInt()

    fun update(dt: Float) {
        pos.x += vel.x * dt
        pos.y += vel.y * dt
        vel.x *= 0.92f
        vel.y *= 0.92f
        life -= dt
        if (life <= 0f) alive = false
    }

    fun draw(canvas: Canvas, paint: Paint, eng: GameEngine) {
        val alpha = (life / maxLife * 255).toInt().coerceIn(0, 255)
        paint.color = Color.argb(alpha, r, g, 0)
        paint.style = Paint.Style.FILL
        canvas.drawCircle(eng.wx(pos.x), eng.wy(pos.y), 4f * eng.scale, paint)
    }
}
