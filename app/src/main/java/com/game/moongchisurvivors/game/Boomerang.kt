package com.game.moongchisurvivors.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path

class Boomerang(var pos: Vec2, private val dir: Vec2, private val player: Player) {
    private val speed = 380f
    private val maxDist = 300f
    private var traveled = 0f
    private var returning = false
    private val hit = mutableListOf<Enemy>()
    val damage = 25f
    var alive = true

    fun update(dt: Float, enemies: List<Enemy>) {
        if (!alive) return

        if (returning) {
            val toPlayer = player.pos - pos
            if (toPlayer.length() < 20f) { alive = false; return }
            val n = toPlayer.normalized()
            pos.x += n.x * speed * dt
            pos.y += n.y * speed * dt
        } else {
            pos.x += dir.x * speed * dt
            pos.y += dir.y * speed * dt
            traveled += speed * dt
            if (traveled >= maxDist) {
                returning = true
                hit.clear()
            }
        }

        for (e in enemies) {
            if (!e.alive || e in hit) continue
            if (pos.distSqTo(e.pos) < 32f * 32f) {
                e.takeDamage(damage)
                hit.add(e)
            }
        }
    }

    fun draw(canvas: Canvas, paint: Paint, eng: GameEngine) {
        val sx = eng.wx(pos.x)
        val sy = eng.wy(pos.y)
        val s = eng.scale
        paint.style = Paint.Style.FILL

        val wingL = Path().apply {
            moveTo(sx, sy); lineTo(sx - 6 * s, sy - 5 * s)
            lineTo(sx - 14 * s, sy - 3 * s); lineTo(sx - 18 * s, sy + 2 * s)
            lineTo(sx - 14 * s, sy + 5 * s); lineTo(sx - 6 * s, sy + 3 * s); close()
        }
        val wingR = Path().apply {
            moveTo(sx, sy); lineTo(sx + 6 * s, sy - 5 * s)
            lineTo(sx + 14 * s, sy - 3 * s); lineTo(sx + 18 * s, sy + 2 * s)
            lineTo(sx + 14 * s, sy + 5 * s); lineTo(sx + 6 * s, sy + 3 * s); close()
        }

        paint.color = Color.argb(242, 179, 191, 230)
        canvas.drawPath(wingL, paint)
        canvas.drawPath(wingR, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.2f * s
        paint.color = Color.rgb(102, 128, 204)
        canvas.drawPath(wingL, paint)
        canvas.drawPath(wingR, paint)
        paint.style = Paint.Style.FILL

        // Gem
        paint.color = Color.rgb(140, 0, 204)
        canvas.drawCircle(sx, sy, 4.5f * s, paint)
        paint.color = Color.rgb(230, 153, 255)
        canvas.drawCircle(sx, sy, 2.5f * s, paint)
        paint.color = Color.argb(204, 255, 255, 255)
        canvas.drawCircle(sx - s, sy - s, s, paint)
    }
}
