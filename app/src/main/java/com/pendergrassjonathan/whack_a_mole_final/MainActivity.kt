package com.pendergrassjonathan.whack_a_mole_final


import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Menu
import android.view.MenuItem
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    companion object {
        private const val MOLE_INTERVAL_MS = 800L
        private const val MOLE_TEXT = "\uD83D\uDC39" // hamster emoji
    }

    // All game state lives in the ViewModel so it survives rotation.
    private val vm: GameViewModel by viewModels()

    private lateinit var scoreText: TextView
    private lateinit var timeText: TextView
    private lateinit var startButton: Button
    private lateinit var cells: List<Button>

    private val handler = Handler(Looper.getMainLooper())
    private var gameTimer: CountDownTimer? = null

    private val resultsLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) startGame()   // "Play Again" was tapped
        }

    // Runs every MOLE_INTERVAL_MS while the game is on.
    private val moleRunnable = object : Runnable {
        override fun run() {
            showRandomMole()
            handler.postDelayed(this, MOLE_INTERVAL_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        scoreText = findViewById(R.id.score_text)
        timeText = findViewById(R.id.time_text)
        startButton = findViewById(R.id.start_button)

        cells = listOf(
            R.id.cell0, R.id.cell1, R.id.cell2,
            R.id.cell3, R.id.cell4, R.id.cell5,
            R.id.cell6, R.id.cell7, R.id.cell8
        ).map { findViewById<Button>(it) }

        cells.forEachIndexed { index, button ->
            button.setOnClickListener { onCellTapped(index) }
        }

        startButton.setOnClickListener { startGame() }

        // Rebuild the screen from saved state. This runs again after every rotation.
        updateScore()
        timeText.text = getString(R.string.time_format, secondsLeft(vm.timeLeftMs))
        if (vm.hasPlayed) startButton.text = getString(R.string.play_again)
        startButton.isEnabled = !vm.playing
    }

    // ---------- Game flow ----------

    private fun startGame() {
        handler.removeCallbacks(moleRunnable)   // never run two mole loops at once
        vm.score = 0
        vm.activeMole = -1
        vm.playing = true
        vm.timeLeftMs = GAME_LENGTH_MS
        clearBoard()
        updateScore()
        startButton.isEnabled = false

        handler.post(moleRunnable)
        startTimer(vm.timeLeftMs)
    }

    // Starts (or restarts) the countdown for the given amount of time.
    private fun startTimer(durationMs: Long) {
        gameTimer?.cancel()
        vm.deadline = SystemClock.elapsedRealtime() + durationMs
        gameTimer = object : CountDownTimer(durationMs, 1_000L) {
            override fun onTick(msLeft: Long) {
                timeText.text = getString(R.string.time_format, secondsLeft(msLeft))
            }

            override fun onFinish() {
                timeText.text = getString(R.string.time_format, 0)
                endGame()
            }
        }.start()
    }

    private fun endGame() {
        vm.playing = false
        vm.hasPlayed = true
        vm.timeLeftMs = 0L
        vm.activeMole = -1
        handler.removeCallbacks(moleRunnable)
        gameTimer?.cancel()
        clearBoard()

        startButton.text = getString(R.string.play_again)
        startButton.isEnabled = true

        resultsLauncher.launch(ResultsActivity.newIntent(this, vm.score))
    }

    // Picks the clock back up after a rotation or after returning to the app.
    private fun resumeGame() {
        startButton.isEnabled = false
        if (vm.activeMole != -1) {
            cells[vm.activeMole].text = MOLE_TEXT
        }
        handler.postDelayed(moleRunnable, MOLE_INTERVAL_MS)
        startTimer(vm.timeLeftMs)
    }

    // Leaving the screen (including a rotation) pauses the round and saves the time left.
    override fun onStop() {
        super.onStop()
        if (vm.playing) {
            vm.timeLeftMs = (vm.deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        }
        handler.removeCallbacks(moleRunnable)
        gameTimer?.cancel()
    }

    override fun onStart() {
        super.onStart()
        if (vm.playing) resumeGame()
    }

    // ---------- Moles ----------

    private fun showRandomMole() {
        if (vm.activeMole != -1) {
            resetCell(cells[vm.activeMole])
        }
        var next: Int
        do {
            next = Random.nextInt(cells.size)
        } while (next == vm.activeMole)

        vm.activeMole = next
        popIn(cells[next])
    }

    private fun onCellTapped(index: Int) {
        if (!vm.playing) return

        if (index == vm.activeMole) {
            vm.score++
            whack(cells[index])
            vm.activeMole = -1          // so the same mole can't be whacked twice
        } else {
            vm.score--
        }
        updateScore()
    }

    // ---------- Animations ----------

    // Puts a cell back to its normal, empty look (and stops any animation on it).
    private fun resetCell(cell: Button) {
        cell.animate().cancel()
        cell.text = ""
        cell.scaleX = 1f
        cell.scaleY = 1f
        cell.alpha = 1f
    }

    // #14: the mole bounces up from small to full size.
    private fun popIn(cell: Button) {
        cell.animate().cancel()
        cell.text = MOLE_TEXT
        cell.alpha = 1f
        cell.scaleX = 0.3f
        cell.scaleY = 0.3f
        cell.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(200)
            .setInterpolator(OvershootInterpolator())
            .start()
    }

    // #16: when the player whacks the mole, it shrinks and fades, then the cell resets.
    private fun whack(cell: Button) {
        cell.animate().cancel()
        cell.animate()
            .scaleX(0f)
            .scaleY(0f)
            .alpha(0f)
            .setDuration(150)
            .withEndAction { resetCell(cell) }
            .start()
    }

    // ---------- Helpers ----------

    private fun clearBoard() {
        cells.forEach { resetCell(it) }
    }

    private fun updateScore() {
        scoreText.text = getString(R.string.score_format, vm.score)
    }

    // Rounds up so the clock shows 30 at the start and 1 until it hits 0.
    private fun secondsLeft(ms: Long): Long = (ms + 999) / 1000

    // ---------- App bar ----------

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_restart -> {
                startGame()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
