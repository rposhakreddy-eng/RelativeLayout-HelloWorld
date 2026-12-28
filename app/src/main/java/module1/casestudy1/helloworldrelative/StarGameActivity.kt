package module1.casestudy1.helloworldrelative

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

/**
 * Star Catcher: a reaction game. Wait for the star, then catch it as
 * fast as you can. Five rounds, lowest average time wins.
 */
class StarGameActivity : AppCompatActivity() {
    private val handler = Handler(Looper.getMainLooper())
    private var round = 0
    private var totalMs = 0L
    private var waiting = false
    private var ready = false
    private var shownAt = 0L
    private var pending: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_star)
        Ui.setup(this)
        val name = intent.getStringExtra("name") ?: "Friend"
        val score = findViewById<TextView>(R.id.starScore)
        val status = findViewById<TextView>(R.id.starStatus)
        val progress = findViewById<ProgressBar>(R.id.starProgress)
        val pad = findViewById<Button>(R.id.starPad)
        val reset = findViewById<Button>(R.id.starReset)
        Ui.styleButton(pad); Ui.styleButton(reset)

        fun rank(avg: Long): String = when {
            avg < 300 -> "LEGENDARY reflexes, $name! 🏆"
            avg < 450 -> "Super fast! 🔥"
            avg < 650 -> "Great reactions! ⚡"
            avg < 900 -> "Nice catching! 👍"
            else -> "Keep practising, $name! 💪"
        }

        fun startRound() {
            waiting = true; ready = false
            score.text = "⏳"
            status.text = "Round ${round + 1} of 5 — wait for the star…"
            pad.text = "Wait for it… 👀"
            val task = Runnable {
                waiting = false; ready = true
                shownAt = SystemClock.elapsedRealtime()
                score.text = "⭐"
                status.text = "NOW, $name! Catch the star!"
                pad.text = "⭐ CATCH!"
                score.animate().scaleX(1.25f).scaleY(1.25f).setDuration(120)
                    .withEndAction { score.animate().scaleX(1f).scaleY(1f).setDuration(120).start() }.start()
            }
            pending = task
            handler.postDelayed(task, Random.nextLong(1200, 3200))
        }

        pad.setOnClickListener {
            when {
                waiting -> {
                    pending?.let { handler.removeCallbacks(it) }
                    waiting = false
                    score.text = "🙈"
                    status.text = "Too soon, $name! Wait for the star, then catch it."
                    pad.text = "▶ Try this round again"
                }
                ready -> {
                    ready = false
                    val ms = SystemClock.elapsedRealtime() - shownAt
                    totalMs += ms; round++
                    progress.progress = round
                    score.text = "$ms ms"
                    if (round >= 5) {
                        val avg = totalMs / 5
                        status.text = "Finished! Average $avg ms — ${rank(avg)}"
                        pad.text = "↺ Play Again"
                        round = 0; totalMs = 0L
                    } else {
                        status.text = "Caught in $ms ms! ${5 - round} round(s) left."
                        pad.text = "▶ Next round"
                    }
                }
                else -> {
                    if (round == 0) progress.progress = 0
                    startRound()
                }
            }
        }
        reset.setOnClickListener {
            pending?.let { handler.removeCallbacks(it) }
            waiting = false; ready = false; round = 0; totalMs = 0L
            score.text = "⭐"; progress.progress = 0
            status.text = "Wait for the star to appear, then catch it as fast as you can! 5 rounds."
            pad.text = "▶ Start"
        }
    }

    override fun onDestroy() {
        pending?.let { handler.removeCallbacks(it) }
        super.onDestroy()
    }
}
