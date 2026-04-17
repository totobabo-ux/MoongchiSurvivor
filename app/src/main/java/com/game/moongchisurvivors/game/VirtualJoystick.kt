package com.game.moongchisurvivors.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent

class VirtualJoystick(screenW: Int, screenH: Int) {
    var direction = Vec2()
        private set

    private var deadZone = screenW * 0.03f
    private var maxRadius = screenW * 0.12f
    private var baseRadius = screenW * 0.08f

    private var activePointerId = -1
    private var baseX = 0f
    private var baseY = 0f
    private var stickX = 0f
    private var stickY = 0f
    private var active = false

    fun resize(w: Int, h: Int) {
        deadZone   = w * 0.03f
        maxRadius  = w * 0.12f
        baseRadius = w * 0.08f
        active = false
        activePointerId = -1
        direction.set(0f, 0f)
    }

    fun onTouchEvent(event: MotionEvent): Boolean {
        val actionIndex = event.actionIndex
        val pointerId = event.getPointerId(actionIndex)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val tx = event.getX(actionIndex)
                val ty = event.getY(actionIndex)
                if (!active) {
                    activePointerId = pointerId
                    baseX = tx; baseY = ty
                    stickX = tx; stickY = ty
                    active = true
                    updateDir()
                }
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    if (event.getPointerId(i) == activePointerId) {
                        stickX = event.getX(i)
                        stickY = event.getY(i)
                        updateDir()
                        break
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                if (pointerId == activePointerId) {
                    active = false
                    activePointerId = -1
                    direction.set(0f, 0f)
                }
            }
        }
        return true
    }

    private fun updateDir() {
        val dx = stickX - baseX
        val dy = stickY - baseY
        val dist = Vec2(dx, dy).length()
        if (dist < deadZone) {
            direction.set(0f, 0f)
        } else {
            val clamped = minOf(dist, maxRadius)
            direction.set(dx / dist * (clamped / maxRadius), dy / dist * (clamped / maxRadius))
        }
    }

    fun draw(canvas: Canvas, paint: Paint) {
        if (!active) return
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = Color.argb(80, 255, 255, 255)
        canvas.drawCircle(baseX, baseY, maxRadius, paint)

        paint.style = Paint.Style.FILL
        paint.color = Color.argb(120, 200, 200, 255)
        val sx = baseX + direction.x * maxRadius
        val sy = baseY + direction.y * maxRadius
        canvas.drawCircle(sx, sy, baseRadius, paint)

        paint.style = Paint.Style.STROKE
        paint.color = Color.argb(160, 255, 255, 255)
        canvas.drawCircle(sx, sy, baseRadius, paint)

        paint.style = Paint.Style.FILL
    }
}
