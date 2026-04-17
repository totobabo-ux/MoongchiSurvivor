package com.game.moongchisurvivors

import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.game.moongchisurvivors.game.ScoreManager

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        refreshScores()

        findViewById<Button>(R.id.startBtn).setOnClickListener {
            startActivity(Intent(this, GameActivity::class.java))
        }

        val am = getSystemService(AUDIO_SERVICE) as AudioManager
        val volBar = findViewById<SeekBar>(R.id.volumeBar)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        volBar.max = max
        volBar.progress = cur
        volBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, p: Int, f: Boolean) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, p, 0)
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })
    }

    override fun onResume() {
        super.onResume()
        refreshScores()
    }

    private fun refreshScores() {
        val s = ScoreManager(this)
        val tv = findViewById<TextView>(R.id.bestScoreText)
        if (s.bestScore > 0) {
            tv.text = "최고 점수: ${s.bestScore}\n킬: ${s.bestKills}  생존: ${s.bestTimeStr()}"
        } else {
            tv.text = "아직 기록 없음"
        }
    }
}
