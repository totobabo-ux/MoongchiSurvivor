package com.game.moongchisurvivors.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class Weapon(private val player: Player) {
    var fireRate = 1.2f
    var bulletCount = 1
    val detectRadius = 400f

    private var fireTimer = 0f
    private var orbCount = 0
    private var orbAngle = 0f
    private val orbRadius = 70f
    private var orbDamageTimer = 0f
    private val orbDamageInterval = 0.4f
    private val orbDamage = 15f

    private var hasBoomerang = false
    private var boomerangTimer = 0f
    private val boomerangInterval = 3f

    fun update(dt: Float, engine: GameEngine) {
        fireTimer -= dt
        if (fireTimer <= 0f) {
            fire(engine)
            fireTimer = fireRate
        }

        if (orbCount > 0) {
            orbAngle += dt * 2f
            orbDamageTimer -= dt
            if (orbDamageTimer <= 0f) {
                orbDamageTimer = orbDamageInterval
                orbHitEnemies(engine)
            }
        }

        if (hasBoomerang) {
            boomerangTimer -= dt
            if (boomerangTimer <= 0f) {
                boomerangTimer = boomerangInterval
                fireBoomerang(engine)
            }
        }
    }

    private fun fire(engine: GameEngine) {
        val targets = nearestEnemies(bulletCount, engine)
        if (targets.isEmpty()) return

        for (i in 0 until bulletCount) {
            val target = targets[minOf(i, targets.size - 1)]
            val baseDir = player.pos.dirTo(target.pos)
            val spread = if (i >= targets.size) (Math.random().toFloat() - 0.5f) * 0.21f else 0f
            val cs = cos(spread); val sn = sin(spread)
            val dir = Vec2(baseDir.x * cs - baseDir.y * sn, baseDir.x * sn + baseDir.y * cs)
            engine.bullets.add(Bullet(Vec2(player.pos.x, player.pos.y), dir))
        }
        engine.sound.playShoot()
    }

    private fun orbHitEnemies(engine: GameEngine) {
        for (i in 0 until orbCount) {
            val a = orbAngle + PI.toFloat() * 2f * i / orbCount
            val ox = player.pos.x + cos(a) * orbRadius
            val oy = player.pos.y + sin(a) * orbRadius
            val orbPos = Vec2(ox, oy)
            for (e in engine.enemies) {
                if (e.alive && orbPos.distSqTo(e.pos) < 28f * 28f) {
                    e.takeDamage(orbDamage)
                }
            }
        }
    }

    private fun fireBoomerang(engine: GameEngine) {
        val target = nearestEnemies(1, engine).firstOrNull()
        val dir = if (target != null) player.pos.dirTo(target.pos) else Vec2.RIGHT
        engine.boomerangs.add(Boomerang(Vec2(player.pos.x, player.pos.y), dir, player))
    }

    private fun nearestEnemies(count: Int, engine: GameEngine): List<Enemy> {
        val radiusSq = detectRadius * detectRadius
        return engine.enemies
            .filter { it.alive && player.pos.distSqTo(it.pos) < radiusSq }
            .sortedBy { player.pos.distSqTo(it.pos) }
            .take(count)
    }

    fun draw(canvas: Canvas, paint: Paint, eng: GameEngine) {
        if (orbCount == 0) return
        paint.style = Paint.Style.FILL
        for (i in 0 until orbCount) {
            val a = orbAngle + PI.toFloat() * 2f * i / orbCount
            val wx = player.pos.x + cos(a) * orbRadius
            val wy = player.pos.y + sin(a) * orbRadius
            val sx = eng.wx(wx)
            val sy = eng.wy(wy)
            val s = eng.scale
            paint.color = Color.argb(230, 102, 153, 255)
            canvas.drawCircle(sx, sy, 12f * s, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f * s
            paint.color = Color.argb(230, 179, 230, 255)
            canvas.drawCircle(sx, sy, 12f * s, paint)
            paint.style = Paint.Style.FILL
        }
    }

    fun upgradeFireRate() { fireRate = maxOf(0.3f, fireRate - 0.15f) }
    fun upgradeBulletCount() { bulletCount++ }
    fun addOrb() { orbCount++ }
    fun addBoomerang() {
        hasBoomerang = true
        boomerangTimer = 0.01f
    }
}
