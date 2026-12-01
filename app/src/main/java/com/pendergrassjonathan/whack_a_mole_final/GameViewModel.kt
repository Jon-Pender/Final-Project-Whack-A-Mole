package com.pendergrassjonathan.whack_a_mole_final

import androidx.lifecycle.ViewModel

const val GAME_LENGTH_MS = 30_000L

// Survives screen rotation. Anything the game needs to remember lives here.
class GameViewModel : ViewModel() {
    var score = 0
    var activeMole = -1               // index of the cell showing the mole, or -1
    var playing = false               // is a round in progress?
    var hasPlayed = false             // has at least one round finished? (for the button text)
    var timeLeftMs = GAME_LENGTH_MS   // time left when the round is paused or idle
    var deadline = 0L                 // SystemClock.elapsedRealtime() when the round ends
}
