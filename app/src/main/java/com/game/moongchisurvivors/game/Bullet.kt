package com.game.moongchisurvivors.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

class Bullet(var pos: Vec2, private val dir: Vec2, val damage: Float = 20f) {
    private val speed = 500f
    private var age = 0f
    private val lifetime = 1.2f
    var alive = true

    fun update(dt: Float, enemies: List<Enemy>, sound: SoundManager) {
        if (!alive) return
        pos.x += dir.x * speed * dt
        pos.y += dir.y * speed * dt
        age += dt
        if (age >= lifetime) { alive = false; return }

        for (e in enemies) {
            if (!e.alive) continue
            if (pos.distSqTo(e.pos) < 20f * 20f) {
                e.takeDamage(damage)
                sound.playHit()
                alive = false
                return
            }
        }
    }

    fun draw(canvas: Canvas, paint: Paint, eng: GameEngine) {
        val sx = eng.wx(pos.x)
        val sy = eng.wy(pos.y)
        val s = eng.scale
        paint.style = Paint.Style.FILL

        paint.color = Color.argb(77, 153, 26, 255)
        canvas.drawCircle(sx, sy, 10f * s, paint)
        paint.color = Color.rgb(191, 38, 255)
        canvas.drawCircle(sx, sy, 7f * s, paint)
        paint.color = Color.rgb(242, 178, 255)
        canvas.drawCircle(sx, sy, 4f * s, paint)

        // Cross rays
        paint.color = Color.argb(128, 204, 77, 255)
        paint.strokeWidth = 1.5f * s
        paint.style = Paint.Style.STROKE
        canvas.drawLine(sx - 9 * s, sy, sx + 9 * s, sy, paint)
        canvas.drawLine(sx, sy - 9 * s, sx, sy + 9 * s, paint)
        paint.style = Paint.Style.FILL
    }
}
