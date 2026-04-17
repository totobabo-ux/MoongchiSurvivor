package com.game.moongchisurvivors.game

import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class SpawnManager {
    private var spawnTimer = 0f
    private val baseInterval = 2.6f
    private val minInterval = 0.6f
    private val spawnRadius = 480f

    fun reset() {
        spawnTimer = 0f
    }

    fun update(dt: Float, engine: GameEngine) {
        val wave = engine.stage - 1

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            spawnWave(wave, engine)
            spawnTimer = maxOf(minInterval, baseInterval - wave * 0.15f)
        }
    }

    fun spawnStageBoss(stage: Int, engine: GameEngine) {
        val wave = stage - 1
        val angle = Math.random().toFloat() * Math.PI.toFloat() * 2f
        val pos = Vec2(
            engine.player.pos.x + cos(angle) * spawnRadius,
            engine.player.pos.y + sin(angle) * spawnRadius
        )
        val b = Boss(pos).apply {
            maxHp *= (1f + wave * 0.5f)
            hp = maxHp
            damage *= (1f + wave * 0.2f)
        }
        engine.enemies.add(b)
        engine.bossAlive = true
        engine.bossWarnTime = 3f
        engine.sound.playBossAppear()
        engine.hud.showBossWarning()
    }

    private fun spawnWave(wave: Int, engine: GameEngine) {
        var count = (1 + wave).coerceIn(1, 8)
        if (wave >= 2 && Math.random() < 0.08) {
            count = (count * 2).coerceIn(1, 16)
        }
        repeat(count) { spawnOne(wave, engine) }
    }

    private fun spawnOne(wave: Int, engine: GameEngine) {
        val angle = Math.random().toFloat() * Math.PI.toFloat() * 2f
        val pos = Vec2(
            engine.player.pos.x + cos(angle) * spawnRadius,
            engine.player.pos.y + sin(angle) * spawnRadius
        )
        val e = Enemy(pos).apply {
            maxHp *= (1f + wave * 0.30f)
            hp = maxHp
            speed *= min(1f + wave * 0.07f, 1.9f)
            damage *= (1f + wave * 0.12f)
            xpValue += wave * 2
        }
        engine.enemies.add(e)
    }
}
