package com.game.moongchisurvivors.game

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.game.moongchisurvivors.MainActivity

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback {

    private lateinit var engine: GameEngine
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var gameThread: Thread? = null
    @Volatile private var running = false
    private var surfaceReady = false

    // Pending tap for UI buttons (read by game thread, written by UI thread)
    @Volatile private var tapX = -1f
    @Volatile private var tapY = -1f

    init {
        holder.addCallback(this)
        isFocusable = true
    }

    override fun surfaceCreated(h: SurfaceHolder) {
        val w = width.takeIf { it > 0 } ?: 720
        val hh = height.takeIf { it > 0 } ?: 1280
        engine = GameEngine(w, hh, context)
        surfaceReady = true
        resume()
    }

    override fun surfaceChanged(h: SurfaceHolder, f: Int, w: Int, ht: Int) {
        if (w > 0 && ht > 0 && ::engine.isInitialized &&
            (w != engine.screenW || ht != engine.screenH)) {
            engine.resize(w, ht)
        }
    }

    override fun surfaceDestroyed(h: SurfaceHolder) {
        pause()
        surfaceReady = false
    }

    fun pause() {
        running = false
        gameThread?.join(500)
        gameThread = null
    }

    fun resume() {
        if (!surfaceReady) return
        running = true
        gameThread = Thread { loop() }.also { it.start() }
    }

    fun handleBack() {
        if (::engine.isInitialized) {
            when (engine.state) {
                GameEngine.State.PLAYING -> engine.state = GameEngine.State.PAUSED
                GameEngine.State.PAUSED -> engine.state = GameEngine.State.PLAYING
                else -> {}
            }
        }
    }

    private fun loop() {
        var lastTime = System.nanoTime()
        while (running) {
            val now = System.nanoTime()
            val dt = ((now - lastTime) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastTime = now

            // Handle tap
            val tx = tapX; val ty = tapY
            if (tx >= 0f) {
                handleTap(tx, ty)
                tapX = -1f; tapY = -1f
            }

            engine.update(dt)

            val canvas = holder.lockCanvas() ?: continue
            try {
                canvas.drawColor(Color.BLACK)
                engine.draw(canvas, paint)
                engine.drawOverlay(canvas, paint)
            } finally {
                holder.unlockCanvasAndPost(canvas)
            }

            // ~60 FPS cap
            val elapsed = System.nanoTime() - now
            val sleepMs = (16_666_667L - elapsed) / 1_000_000L
            if (sleepMs > 0) Thread.sleep(sleepMs)
        }
    }

    private fun handleTap(tx: Float, ty: Float) {
        val hud = engine.hud
        when (engine.state) {
            GameEngine.State.PLAYING -> {
                if (hud.pauseBtnRect.contains(tx, ty)) {
                    engine.state = GameEngine.State.PAUSED
                }
            }
            GameEngine.State.PAUSED -> {
                when {
                    hud.resumeBtnRect.contains(tx, ty) -> engine.state = GameEngine.State.PLAYING
                    hud.pauseRestartRect.contains(tx, ty) -> restartGame()
                    hud.pauseHomeRect.contains(tx, ty) -> goHome()
                }
            }
            GameEngine.State.LEVEL_UP -> {
                for (i in hud.levelUpChoices.indices) {
                    if (hud.levelUpBtnRects[i].contains(tx, ty)) {
                        engine.applyUpgrade(hud.levelUpChoices[i])
                        break
                    }
                }
            }
            GameEngine.State.STAGE_CLEAR -> {
                for (i in hud.stageClearSkillChoices.indices) {
                    if (hud.stageClearSkillRects[i].contains(tx, ty)) {
                        engine.applyPassiveSkill(hud.stageClearSkillChoices[i])
                        break
                    }
                }
            }
            GameEngine.State.GAME_OVER -> {
                when {
                    hud.gameOverRestartRect.contains(tx, ty) -> restartGame()
                    hud.gameOverHomeRect.contains(tx, ty) -> goHome()
                }
            }
        }
    }

    private fun restartGame() {
        val w = engine.screenW; val h = engine.screenH
        engine = GameEngine(w, h, context)
    }

    private fun goHome() {
        running = false
        post {
            context.startActivity(Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            })
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!::engine.isInitialized) return true

        val actionIndex = event.actionIndex
        val isUIState = engine.state != GameEngine.State.PLAYING

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val tx = event.getX(actionIndex)
                val ty = event.getY(actionIndex)
                if (isUIState) {
                    tapX = tx; tapY = ty
                } else if (engine.hud.pauseBtnRect.contains(tx, ty)) {
                    // Pause button tap: register as UI tap, don't activate joystick
                    tapX = tx; tapY = ty
                } else {
                    engine.joystick.onTouchEvent(event)
                }
            }
            else -> engine.joystick.onTouchEvent(event)
        }
        return true
    }
}
