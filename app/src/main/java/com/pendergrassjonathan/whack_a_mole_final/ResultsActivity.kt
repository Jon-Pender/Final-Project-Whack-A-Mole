package com.pendergrassjonathan.whack_a_mole_final

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ResultsActivity : AppCompatActivity() {

    companion object {
        private const val EXTRA_SCORE = "final_score"
        private const val STATE_SAVED = "saved"

        fun newIntent(context: Context, score: Int): Intent =
            Intent(context, ResultsActivity::class.java).putExtra(EXTRA_SCORE, score)
    }

    private lateinit var nameInput: EditText
    private lateinit var saveButton: Button
    private lateinit var adapter: ArrayAdapter<String>
    private var score = 0
    private var saved = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        score = intent.getIntExtra(EXTRA_SCORE, 0)
        findViewById<TextView>(R.id.results_text).text =
            getString(R.string.results_summary, score)

        nameInput = findViewById(R.id.name_input)
        saveButton = findViewById(R.id.save_button)
        saved = savedInstanceState?.getBoolean(STATE_SAVED) ?: false
        if (saved) lockSaveUi()

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf<String>())
        findViewById<ListView>(R.id.leaderboard_list).adapter = adapter
        showLeaderboard(Leaderboard.load(this))

        saveButton.setOnClickListener {
            val entries = Leaderboard.add(this, ScoreEntry(playerName(), score))
            showLeaderboard(entries)
            saved = true
            lockSaveUi()
        }

        findViewById<Button>(R.id.play_again_button).setOnClickListener {
            setResult(RESULT_OK)
            finish()
        }

        findViewById<Button>(R.id.share_button).setOnClickListener {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, playerName(), score))
            }
            startActivity(Intent.createChooser(send, getString(R.string.share_chooser)))
        }
    }

    private fun playerName(): String =
        nameInput.text.toString().trim().ifEmpty { getString(R.string.default_name) }

    private fun showLeaderboard(entries: List<ScoreEntry>) {
        adapter.clear()
        adapter.addAll(entries.mapIndexed { i, e ->
            getString(R.string.leaderboard_row, i + 1, e.name, e.score)
        })
    }

    private fun lockSaveUi() {
        nameInput.isEnabled = false
        saveButton.isEnabled = false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_SAVED, saved)
    }
}