package com.game.moongchisurvivors.game

import android.content.Context

class ScoreManager(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("vs_scores", Context.MODE_PRIVATE)

    var bestScore = prefs.getInt("score", 0)
        private set
    var bestKills = prefs.getInt("kills", 0)
        private set
    var bestTime = prefs.getFloat("time", 0f)
        private set

    fun submit(score: Int, time: Float, kills: Int): Boolean {
        val isBest = score > bestScore
        if (isBest) {
            bestScore = score
            bestKills = kills
            bestTime = time
            prefs.edit()
                .putInt("score", score)
                .putInt("kills", kills)
                .putFloat("time", time)
                .apply()
        }
        return isBest
    }

    fun bestTimeStr(): String {
        val m = (bestTime / 60).toInt()
        val s = (bestTime % 60).toInt()
        return "%d:%02d".format(m, s)
    }
}
