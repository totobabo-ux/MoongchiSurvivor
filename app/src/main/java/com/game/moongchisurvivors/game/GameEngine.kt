package com.game.moongchisurvivors.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

class GameEngine(var screenW: Int, var screenH: Int, ctx: Context) {
    var scale = screenW / 720f

    val player = Player(0f, 0f)
    val enemies = mutableListOf<Enemy>()
    val bullets = mutableListOf<Bullet>()
    val boomerangs = mutableListOf<Boomerang>()
    val chickens = mutableListOf<Chicken>()
    val particles = mutableListOf<Particle>()

    val weapon = Weapon(player)
    val spawner = SpawnManager()
    val sound = SoundManager()
    val scores = ScoreManager(ctx)
    val hud = HUD(this)
    val joystick = VirtualJoystick(screenW, screenH)

    enum class State { PLAYING, PAUSED, LEVEL_UP, GAME_OVER, STAGE_CLEAR }
    var state = State.PLAYING

    var elapsed = 0f
    var kills = 0
    var score = 0
    var bossAlive = false
    var bossWarnTime = 0f
    private var chickenTimer = 15f
    private var gameOverHandled = false
    var isNewBest = false

    var stage = 1
    val stageKillQuota get() = (stage * 15).coerceAtMost(60)
    var stageKillCount = 0
    var stageBossSpawned = false
    private var stageClearPending = false

    val camX get() = player.pos.x
    val camY get() = player.pos.y

    fun wx(worldX: Float) = (worldX - camX) * scale + screenW / 2f
    fun wy(worldY: Float) = (worldY - camY) * scale + screenH / 2f

    init {
        setupCallbacks()
    }

    private fun setupCallbacks() {
        player.onDied = {
            if (!gameOverHandled) {
                gameOverHandled = true
                isNewBest = scores.submit(score, elapsed, kills)
                state = State.GAME_OVER
            }
        }
        player.onHpChanged = { cur, max -> hud.hp = cur; hud.maxHp = max }
        player.onXpChanged = { cur, needed -> hud.xp = cur; hud.xpToNext = needed }
        player.onLeveledUp = { lv ->
            hud.level = lv
            if (!player.dead) {
                hud.levelUpChoices = UPGRADES.shuffled().take(3)
                state = State.LEVEL_UP
                sound.playLevelUp()
            }
        }
        player.onHitFlash = { hud.flashTime = 0.18f }
    }

    fun update(dt: Float) {
        if (state != State.PLAYING) return

        if (stageClearPending) {
            stageClearPending = false
            hud.stageClearSkillChoices = PASSIVE_SKILLS.map { it.key }.shuffled().take(3)
            state = State.STAGE_CLEAR
            return
        }

        elapsed += dt
        hud.elapsed = elapsed
        hud.kills = kills
        hud.score = score

        player.inputDir = joystick.direction
        player.update(dt)

        weapon.update(dt, this)
        spawner.update(dt, this)

        // Enemies
        val deadEnemies = mutableListOf<Enemy>()
        enemies.forEach { e ->
            if (e.alive) e.update(dt, this)
            if (!e.alive && !e.killRegistered) {
                e.killRegistered = true
                deadEnemies.add(e)
            }
        }
        for (e in deadEnemies) {
            kills++
            score += e.xpValue * 10
            player.addXp(e.xpValue)
            sound.playEnemyDie()
            repeat(5) { particles.add(Particle(e.pos.x, e.pos.y, scale)) }
            if (player.lifesteal > 0f) {
                player.hp = minOf(player.hp + player.lifesteal, player.maxHp)
                player.onHpChanged?.invoke(player.hp, player.maxHp)
            }
            if (e is Boss) {
                bossAlive = false
                stageClearPending = true
            } else {
                stageKillCount++
            }
        }
        if (!stageBossSpawned && stageKillCount >= stageKillQuota && !bossAlive) {
            spawner.spawnStageBoss(stage, this)
            stageBossSpawned = true
        }
        enemies.removeAll { !it.alive }

        // Bullets
        bullets.forEach { it.update(dt, enemies, sound) }
        bullets.removeAll { !it.alive }

        // Boomerangs
        boomerangs.forEach { it.update(dt, enemies) }
        boomerangs.removeAll { !it.alive }

        // Chickens
        chickenTimer -= dt
        if (chickenTimer <= 0f) {
            chickenTimer = 15f
            val angle = Math.random().toFloat() * Math.PI.toFloat() * 2f
            val dist = 150f + Math.random().toFloat() * 150f
            chickens.add(Chicken(Vec2(
                player.pos.x + cos(angle) * dist,
                player.pos.y + sin(angle) * dist
            )))
        }
        chickens.forEach { it.update(player) }
        chickens.removeAll { !it.alive }

        // Particles
        particles.forEach { it.update(dt) }
        particles.removeAll { !it.alive }

        // Flash decay
        if (hud.flashTime > 0f) hud.flashTime -= dt
        if (bossWarnTime > 0f) bossWarnTime -= dt
    }

    fun draw(canvas: Canvas, paint: Paint) {
        drawBackground(canvas, paint)
        chickens.forEach { it.draw(canvas, paint, this) }
        player.draw(canvas, paint, this)
        weapon.draw(canvas, paint, this)
        enemies.forEach { it.draw(canvas, paint, this) }
        bullets.forEach { it.draw(canvas, paint, this) }
        boomerangs.forEach { it.draw(canvas, paint, this) }
        particles.forEach { it.draw(canvas, paint, this) }
        hud.draw(canvas, paint)
        joystick.draw(canvas, paint)
    }

    fun drawOverlay(canvas: Canvas, paint: Paint) {
        when (state) {
            State.LEVEL_UP -> hud.drawLevelUp(canvas, paint)
            State.PAUSED -> hud.drawPause(canvas, paint)
            State.GAME_OVER -> hud.drawGameOver(canvas, paint, isNewBest)
            State.STAGE_CLEAR -> hud.drawStageClear(canvas, paint)
            else -> {}
        }
    }

    private fun drawBackground(canvas: Canvas, paint: Paint) {
        val gridSize = 48f * scale

        // 어두운 단색 바닥
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(18, 20, 26)
        canvas.drawRect(0f, 0f, screenW.toFloat(), screenH.toFloat(), paint)

        // 얇은 선 격자 — 배경보다 아주 약간만 밝게
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.rgb(32, 36, 46)

        val offX = ((camX % gridSize) + gridSize) % gridSize
        var x = -offX
        while (x <= screenW) {
            canvas.drawLine(x, 0f, x, screenH.toFloat(), paint)
            x += gridSize
        }

        val offY = ((camY % gridSize) + gridSize) % gridSize
        var y = -offY
        while (y <= screenH) {
            canvas.drawLine(0f, y, screenW.toFloat(), y, paint)
            y += gridSize
        }

        paint.style = Paint.Style.FILL
    }

    fun resize(w: Int, h: Int) {
        screenW = w
        screenH = h
        scale = w / 720f
        joystick.resize(w, h)
    }

    fun startNextStage() {
        stage++
        stageKillCount = 0
        stageBossSpawned = false
        stageClearPending = false
        bossAlive = false
        enemies.clear()
        bullets.clear()
        boomerangs.clear()
        particles.clear()
        player.hp = minOf(player.hp + player.maxHp * 0.3f, player.maxHp)
        player.onHpChanged?.invoke(player.hp, player.maxHp)
        spawner.reset()
        state = State.PLAYING
    }

    fun applyPassiveSkill(key: String) {
        when (key) {
            "체력 재생" -> player.hpRegen += 3f
            "흡혈" -> player.lifesteal += 2f
            "철갑 방어" -> player.damageReduction = (player.damageReduction + 0.15f).coerceAtMost(0.60f)
            "경험치 증폭" -> player.xpMultiplier *= 1.3f
            "강인함" -> {
                player.maxHp += 60f
                player.hp = minOf(player.hp + 60f, player.maxHp)
                player.onHpChanged?.invoke(player.hp, player.maxHp)
            }
            "광전사" -> player.speed += 50f
        }
        startNextStage()
    }

    fun applyUpgrade(key: String) {
        when (key) {
            "발사 속도 UP" -> weapon.upgradeFireRate()
            "투사체 +1" -> weapon.upgradeBulletCount()
            "최대 HP +30" -> {
                player.maxHp += 30f
                player.hp = minOf(player.hp + 30f, player.maxHp)
                player.onHpChanged?.invoke(player.hp, player.maxHp)
            }
            "이동 속도 UP" -> player.speed += 30f
            "마법진 추가" -> weapon.addOrb()
            "부메랑 추가" -> weapon.addBoomerang()
        }
        state = State.PLAYING
    }

    companion object {
        val UPGRADES = listOf(
            "발사 속도 UP", "투사체 +1", "최대 HP +30",
            "이동 속도 UP", "마법진 추가", "부메랑 추가"
        )

        data class PassiveSkill(val key: String, val desc: String)

        val PASSIVE_SKILLS = listOf(
            PassiveSkill("체력 재생", "초당 3 HP 자동 회복"),
            PassiveSkill("흡혈", "적 처치 시 2 HP 회복"),
            PassiveSkill("철갑 방어", "받는 피해 15% 감소"),
            PassiveSkill("경험치 증폭", "경험치 획득 30% 증가"),
            PassiveSkill("강인함", "최대 HP 60 증가"),
            PassiveSkill("광전사", "이동 속도 50 증가")
        )
    }
}
