package com.game.moongchisurvivors.game

import kotlin.math.sqrt

data class Vec2(var x: Float = 0f, var y: Float = 0f) {
    operator fun plus(o: Vec2) = Vec2(x + o.x, y + o.y)
    operator fun minus(o: Vec2) = Vec2(x - o.x, y - o.y)
    operator fun times(s: Float) = Vec2(x * s, y * s)

    fun length() = sqrt(x * x + y * y)
    fun lengthSq() = x * x + y * y

    fun normalized(): Vec2 {
        val len = length()
        return if (len > 0.001f) Vec2(x / len, y / len) else Vec2(0f, 0f)
    }

    fun distTo(o: Vec2) = (this - o).length()
    fun distSqTo(o: Vec2) = (this - o).lengthSq()
    fun dirTo(o: Vec2) = (o - this).normalized()

    fun set(ox: Float, oy: Float) { x = ox; y = oy }
    fun setFrom(o: Vec2) { x = o.x; y = o.y }

    companion object {
        val ZERO get() = Vec2(0f, 0f)
        val RIGHT get() = Vec2(1f, 0f)
    }
}
