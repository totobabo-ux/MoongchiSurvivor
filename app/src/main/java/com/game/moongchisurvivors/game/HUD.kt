package com.game.moongchisurvivors.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

class HUD(private val engine: GameEngine) {
    // State mirrored from player/game
    var hp = 100f
    var maxHp = 100f
    var xp = 0
    var xpToNext = 20
    var level = 1
    var elapsed = 0f
    var kills = 0
    var score = 0
    var flashTime = 0f
    var bossWarnTime = 0f

    private var bossWarningActive = false
    private var bossWarningTimer = 0f

    // Upgrade panel
    var levelUpChoices: List<String> = emptyList()

    // Buttons (screen rects for tap detection)
    val pauseBtnRect = RectF()
    val levelUpBtnRects = Array(3) { RectF() }
    val gameOverRestartRect = RectF()
    val gameOverHomeRect = RectF()
    val resumeBtnRect = RectF()
    val pauseRestartRect = RectF()
    val pauseHomeRect = RectF()
    val stageClearSkillRects = Array(3) { RectF() }
    var stageClearSkillChoices: List<String> = emptyList()

    fun showBossWarning() {
        bossWarningActive = true
        bossWarningTimer = 3f
    }

    fun draw(canvas: Canvas, paint: Paint) {
        val w = engine.screenW.toFloat()
        val h = engine.screenH.toFloat()
        val s = engine.scale

        // Hit flash overlay
        if (flashTime > 0f) {
            val alpha = (flashTime * 2.5f * 255).toInt().coerceIn(0, 128)
            paint.color = Color.argb(alpha, 255, 0, 0)
            canvas.drawRect(0f, 0f, w, h, paint)
        }

        // HP bar — taller to match font scale
        drawBar(canvas, paint, 16f * s, 20f * s, w - 110f * s, 22f * s,
            hp / maxHp, Color.rgb(180, 20, 20), Color.rgb(255, 60, 60), "HP")

        // XP bar
        drawBar(canvas, paint, 16f * s, 48f * s, w - 110f * s, 12f * s,
            xp.toFloat() / xpToNext, Color.rgb(30, 60, 30), Color.rgb(80, 220, 80), "")

        // Level
        paint.color = Color.WHITE
        paint.textSize = 26f * s
        canvas.drawText("Lv.$level", w - 100f * s, 38f * s, paint)

        // Timer
        val mins = (elapsed / 60).toInt()
        val secs = (elapsed % 60).toInt()
        paint.textSize = 26f * s
        paint.color = Color.WHITE
        canvas.drawText("%d:%02d".format(mins, secs), w / 2 - 26f * s, 38f * s, paint)

        // Stats
        paint.textSize = 26f * s
        paint.color = Color.argb(200, 200, 200, 200)
        canvas.drawText("킬: $kills  점수: $score", 16f * s, 76f * s, paint)

        // Stage progress
        paint.textSize = 26f * s
        if (!engine.stageBossSpawned) {
            paint.color = Color.argb(200, 150, 200, 255)
            canvas.drawText("Stage ${engine.stage}  ${engine.stageKillCount}/${engine.stageKillQuota} 처치", 16f * s, 104f * s, paint)
            val barW = w * 0.55f
            val ratio = (engine.stageKillCount.toFloat() / engine.stageKillQuota).coerceIn(0f, 1f)
            paint.color = Color.argb(80, 50, 100, 200)
            canvas.drawRect(16f * s, 108f * s, 16f * s + barW, 116f * s, paint)
            paint.color = Color.argb(200, 100, 160, 255)
            canvas.drawRect(16f * s, 108f * s, 16f * s + barW * ratio, 116f * s, paint)
        } else {
            paint.color = Color.argb(220, 255, 100, 100)
            canvas.drawText("Stage ${engine.stage}  BOSS 처치!", 16f * s, 104f * s, paint)
        }

        // Pause button
        val pbSize = 46f * s
        pauseBtnRect.set(w - pbSize - 8f * s, 8f * s, w - 8f * s, pbSize + 8f * s)
        paint.color = Color.argb(160, 60, 60, 80)
        canvas.drawRoundRect(pauseBtnRect, 8f * s, 8f * s, paint)
        paint.color = Color.WHITE
        paint.textSize = 26f * s
        canvas.drawText("II", w - pbSize / 2 - 8f * s - 8f * s, 40f * s, paint)

        // Boss warning
        if (bossWarningActive) {
            bossWarningTimer -= 0.016f  // approximate
            val t = (bossWarningTimer / 3f).coerceIn(0f, 1f)
            val alpha = (Math.sin(t * Math.PI * 6) * t * 255).toInt().coerceIn(0, 255)
            paint.color = Color.argb(alpha, 255, 50, 50)
            paint.textSize = 30f * s
            canvas.drawText("⚠ BOSS 등장!", w / 2 - 60f * s, h / 2 - 40f * s, paint)
            if (bossWarningTimer <= 0f) bossWarningActive = false
        }
    }

    private fun drawBar(
        canvas: Canvas, paint: Paint,
        x: Float, y: Float, w: Float, h: Float,
        ratio: Float, bgColor: Int, fgColor: Int, label: String
    ) {
        paint.color = bgColor
        canvas.drawRect(x, y, x + w, y + h, paint)
        paint.color = fgColor
        canvas.drawRect(x, y, x + w * ratio.coerceIn(0f, 1f), y + h, paint)
        if (label.isNotEmpty()) {
            paint.color = Color.WHITE
            paint.textSize = h * 0.9f
            canvas.drawText(label, x + 4f, y + h - 1f, paint)
        }
    }

    fun drawLevelUp(canvas: Canvas, paint: Paint) {
        val w = engine.screenW.toFloat()
        val h = engine.screenH.toFloat()
        val s = engine.scale
        val panW = 420f * s
        val panH = 420f * s
        val panX = (w - panW) / 2
        val panY = (h - panH) / 2

        paint.color = Color.argb(230, 15, 10, 30)
        canvas.drawRoundRect(panX, panY, panX + panW, panY + panH, 18f * s, 18f * s, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.5f * s
        paint.color = Color.rgb(160, 90, 240)
        canvas.drawRoundRect(panX, panY, panX + panW, panY + panH, 18f * s, 18f * s, paint)
        paint.style = Paint.Style.FILL

        paint.color = Color.rgb(220, 180, 255)
        paint.textSize = 28f * s
        canvas.drawText("레벨 업! 강화를 선택하세요", panX + 24f * s, panY + 42f * s, paint)

        for (i in levelUpChoices.indices) {
            val btnX = panX + 24f * s
            val btnY = panY + 72f * s + i * 106f * s
            val btnW = panW - 48f * s
            val btnH = 88f * s
            levelUpBtnRects[i].set(btnX, btnY, btnX + btnW, btnY + btnH)
            paint.color = Color.rgb(50, 20, 80)
            canvas.drawRoundRect(levelUpBtnRects[i], 12f * s, 12f * s, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f * s
            paint.color = Color.rgb(160, 90, 240)
            canvas.drawRoundRect(levelUpBtnRects[i], 12f * s, 12f * s, paint)
            paint.style = Paint.Style.FILL
            paint.color = Color.WHITE
            paint.textSize = 26f * s
            canvas.drawText(levelUpChoices[i], btnX + 18f * s, btnY + btnH / 2 + 8f * s, paint)
        }
    }

    fun drawStageClear(canvas: Canvas, paint: Paint) {
        val w = engine.screenW.toFloat()
        val h = engine.screenH.toFloat()
        val s = engine.scale

        paint.color = Color.argb(160, 0, 0, 0)
        canvas.drawRect(0f, 0f, w, h, paint)

        val panW = 460f * s
        val panH = 520f * s
        val panX = (w - panW) / 2f
        val panY = (h - panH) / 2f

        paint.color = Color.argb(235, 5, 20, 10)
        canvas.drawRoundRect(panX, panY, panX + panW, panY + panH, 16f * s, 16f * s, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f * s
        paint.color = Color.rgb(60, 200, 100)
        canvas.drawRoundRect(panX, panY, panX + panW, panY + panH, 16f * s, 16f * s, paint)
        paint.style = Paint.Style.FILL

        // Title
        paint.color = Color.rgb(120, 255, 150)
        paint.textSize = 39f * s
        canvas.drawText("Stage ${engine.stage} Clear!", panX + 20f * s, panY + 50f * s, paint)

        // Stats
        val mins = (elapsed / 60).toInt()
        val secs = (elapsed % 60).toInt()
        paint.color = Color.WHITE
        paint.textSize = 24f * s
        canvas.drawText("킬: $kills  점수: $score  %d:%02d".format(mins, secs), panX + 20f * s, panY + 84f * s, paint)

        // HP recovery
        paint.color = Color.rgb(100, 255, 120)
        paint.textSize = 24f * s
        canvas.drawText("HP 30% 회복!", panX + 20f * s, panY + 114f * s, paint)

        // Divider
        paint.color = Color.argb(100, 80, 200, 100)
        canvas.drawRect(panX + 10f * s, panY + 128f * s, panX + panW - 10f * s, panY + 130f * s, paint)

        // Skill section title
        paint.color = Color.rgb(180, 255, 200)
        paint.textSize = 27f * s
        canvas.drawText("패시브 스킬 선택", panX + 20f * s, panY + 158f * s, paint)

        // Skill buttons
        for (i in stageClearSkillChoices.indices) {
            val btnX = panX + 14f * s
            val btnY = panY + 170f * s + i * 108f * s
            val btnW = panW - 28f * s
            val btnH = 96f * s
            stageClearSkillRects[i].set(btnX, btnY, btnX + btnW, btnY + btnH)

            paint.color = Color.rgb(10, 40, 20)
            canvas.drawRoundRect(stageClearSkillRects[i], 8f * s, 8f * s, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.5f * s
            paint.color = Color.rgb(60, 180, 90)
            canvas.drawRoundRect(stageClearSkillRects[i], 8f * s, 8f * s, paint)
            paint.style = Paint.Style.FILL

            val skillKey = stageClearSkillChoices[i]
            val skillDesc = GameEngine.PASSIVE_SKILLS.find { it.key == skillKey }?.desc ?: ""

            paint.color = Color.WHITE
            paint.textSize = 27f * s
            canvas.drawText(skillKey, btnX + 12f * s, btnY + 36f * s, paint)
            paint.color = Color.argb(200, 160, 220, 170)
            paint.textSize = 22f * s
            canvas.drawText(skillDesc, btnX + 12f * s, btnY + 68f * s, paint)
        }
    }

    fun drawPause(canvas: Canvas, paint: Paint) {
        val w = engine.screenW.toFloat()
        val h = engine.screenH.toFloat()
        val s = engine.scale
        val panW = 260f * s
        val panH = 220f * s
        val panX = (w - panW) / 2
        val panY = (h - panH) / 2

        paint.color = Color.argb(220, 15, 10, 30)
        canvas.drawRoundRect(panX, panY, panX + panW, panY + panH, 16f * s, 16f * s, paint)

        paint.color = Color.WHITE
        paint.textSize = 26f * s
        canvas.drawText("일시정지", panX + panW / 2 - 30f * s, panY + 40f * s, paint)

        drawPanelBtn(canvas, paint, panX + 30f * s, panY + 60f * s, panW - 60f * s, 40f * s, "계속하기", resumeBtnRect, s)
        drawPanelBtn(canvas, paint, panX + 30f * s, panY + 116f * s, panW - 60f * s, 40f * s, "다시 시작", pauseRestartRect, s)
        drawPanelBtn(canvas, paint, panX + 30f * s, panY + 168f * s, panW - 60f * s, 40f * s, "홈으로", pauseHomeRect, s)
    }

    fun drawGameOver(canvas: Canvas, paint: Paint, isBest: Boolean) {
        val w = engine.screenW.toFloat()
        val h = engine.screenH.toFloat()
        val s = engine.scale
        val panW = 450f * s
        val panH = 510f * s
        val panX = (w - panW) / 2
        val panY = (h - panH) / 2

        paint.color = Color.argb(230, 10, 5, 20)
        canvas.drawRoundRect(panX, panY, panX + panW, panY + panH, 16f * s, 16f * s, paint)

        paint.color = Color.rgb(255, 80, 80)
        paint.textSize = 45f * s
        canvas.drawText("게임 오버", panX + panW / 2 - 63f * s, panY + 58f * s, paint)

        val mins = (elapsed / 60).toInt()
        val secs = (elapsed % 60).toInt()
        paint.color = Color.WHITE
        paint.textSize = 25f * s
        canvas.drawText("생존: %d:%02d  킬: %d  점수: %d".format(mins, secs, kills, score),
            panX + 20f * s, panY + 104f * s, paint)

        if (isBest) {
            paint.color = Color.rgb(255, 215, 0)
            paint.textSize = 30f * s
            canvas.drawText("🏆 신기록!", panX + panW / 2 - 45f * s, panY + 146f * s, paint)
        }

        val bm = engine.scores
        paint.color = Color.argb(180, 180, 180, 180)
        paint.textSize = 24f * s
        canvas.drawText("— 최고 기록 —", panX + 20f * s, panY + 190f * s, paint)
        canvas.drawText("점수: ${bm.bestScore}  킬: ${bm.bestKills}  생존: ${bm.bestTimeStr()}",
            panX + 20f * s, panY + 220f * s, paint)

        drawPanelBtn(canvas, paint, panX + 30f * s, panY + 264f * s, panW - 60f * s, 66f * s, "다시 시작", gameOverRestartRect, s)
        drawPanelBtn(canvas, paint, panX + 30f * s, panY + 348f * s, panW - 60f * s, 66f * s, "홈으로", gameOverHomeRect, s)
    }

    private fun drawPanelBtn(canvas: Canvas, paint: Paint, x: Float, y: Float, w: Float, h: Float, text: String, rect: RectF, s: Float) {
        rect.set(x, y, x + w, y + h)
        paint.color = Color.rgb(60, 30, 100)
        canvas.drawRoundRect(rect, 8f * s, 8f * s, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f * s
        paint.color = Color.rgb(140, 80, 220)
        canvas.drawRoundRect(rect, 8f * s, 8f * s, paint)
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        paint.textSize = 18f * s
        canvas.drawText(text, x + 16f * s, y + h / 2 + 5f * s, paint)
    }
}
