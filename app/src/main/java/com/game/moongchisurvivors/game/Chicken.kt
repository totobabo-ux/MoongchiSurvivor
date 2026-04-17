package com.game.moongchisurvivors.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path

class Chicken(var pos: Vec2) {
    var alive = true

    fun update(player: Player) {
        if (!alive) return
        if (pos.distTo(player.pos) < 18f) {
            val heal = player.maxHp * 0.3f
            player.hp = minOf(player.hp + heal, player.maxHp)
            player.onHpChanged?.invoke(player.hp, player.maxHp)
            alive = false
        }
    }

    fun draw(canvas: Canvas, paint: Paint, eng: GameEngine) {
        val sx = eng.wx(pos.x)
        val sy = eng.wy(pos.y)
        val s = eng.scale
        paint.style = Paint.Style.FILL

        // Body
        paint.color = Color.rgb(255, 230, 180)
        canvas.drawCircle(sx, sy, 12f * s, paint)

        // Head
        canvas.drawCircle(sx + 8 * s, sy - 8 * s, 7f * s, paint)

        // Beak
        paint.color = Color.rgb(255, 160, 0)
        canvas.drawPath(Path().apply {
            moveTo(sx + 13 * s, sy - 8 * s); lineTo(sx + 18 * s, sy - 6 * s)
            lineTo(sx + 13 * s, sy - 4 * s); close()
        }, paint)

        // Eye
        paint.color = Color.BLACK
        canvas.drawCircle(sx + 10 * s, sy - 10 * s, 1.5f * s, paint)

        // Wings
        paint.color = Color.rgb(220, 180, 120)
        canvas.drawPath(Path().apply {
            moveTo(sx - 8 * s, sy - 4 * s); lineTo(sx - 16 * s, sy - 2 * s)
            lineTo(sx - 14 * s, sy + 8 * s); lineTo(sx - 4 * s, sy + 6 * s); close()
        }, paint)

        // Heal indicator
        paint.color = Color.argb(180, 80, 255, 80)
        paint.textSize = 10f * s
        canvas.drawText("+HP", sx - 8 * s, sy - 18 * s, paint)
    }
}
