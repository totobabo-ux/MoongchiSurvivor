package com.game.moongchisurvivors.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

open class Enemy(var pos: Vec2) {
    open var speed = 63f
    open var maxHp = 20f
    open var hp = 20f
    open var damage = 7f
    open var xpValue = 5
    var contactCooldown = 0f
    private val contactInterval = 1.0f
    var alive = true
    var killRegistered = false

    open fun update(dt: Float, engine: GameEngine) {
        if (!alive) return
        val dir = pos.dirTo(engine.player.pos)
        pos.x += dir.x * speed * dt
        pos.y += dir.y * speed * dt
        applyContactDamage(dt, engine, 14f)
    }

    protected fun applyContactDamage(dt: Float, engine: GameEngine, radius: Float) {
        if (contactCooldown > 0f) contactCooldown -= dt
        if (pos.distTo(engine.player.pos) < radius && contactCooldown <= 0f && !engine.player.dead) {
            engine.player.takeDamage(damage)
            engine.sound.playPlayerHit()
            contactCooldown = contactInterval
        }
    }

    fun takeDamage(amount: Float) {
        hp -= amount
        if (hp <= 0f) alive = false
    }

    open fun draw(canvas: Canvas, paint: Paint, eng: GameEngine) {
        val sx = eng.wx(pos.x)
        val sy = eng.wy(pos.y)
        val s = eng.scale
        paint.style = Paint.Style.FILL

        // Body
        paint.color = Color.rgb(220, 40, 40)
        canvas.drawCircle(sx, sy, 14f * s, paint)

        // Eyes
        paint.color = Color.rgb(255, 220, 0)
        canvas.drawCircle(sx - 5 * s, sy - 4 * s, 3f * s, paint)
        canvas.drawCircle(sx + 5 * s, sy - 4 * s, 3f * s, paint)
        paint.color = Color.BLACK
        canvas.drawCircle(sx - 5 * s, sy - 4 * s, 1.5f * s, paint)
        canvas.drawCircle(sx + 5 * s, sy - 4 * s, 1.5f * s, paint)

        // Mouth
        paint.color = Color.rgb(180, 20, 20)
        canvas.drawArc(
            sx - 6 * s, sy + 2 * s, sx + 6 * s, sy + 10 * s,
            0f, 180f, false, paint
        )

        // HP bar
        val barW = 28f * s
        val barH = 3f * s
        val barX = sx - barW / 2
        val barY = sy - 20f * s
        paint.color = Color.rgb(80, 0, 0)
        canvas.drawRect(barX, barY, barX + barW, barY + barH, paint)
        paint.color = Color.rgb(255, 60, 60)
        canvas.drawRect(barX, barY, barX + barW * (hp / maxHp).coerceIn(0f, 1f), barY + barH, paint)
    }
}
