Whack-A-Mole: tap the mole before it disappears. 30 seconds, +1 point on hit, -1 point on miss.

How to play: Tap on the circle that contains the mole. Tapping on a circle with a mole adds a point, tapping on an empty circle subtracts a point. 30 seconds to play.

Challenges implemented:
1) Restart - "Play again" on the endgame screen and "Restart" in the app bar. "startGame()" in MainActivity.kt.
2) Rotation - State of game is kept on rotation. GameViewModel.kt keeps game state. "onStop()" and "onStart()" pause & resume the timer and separate layout files for portrait and landscape modes.
3) Second Screen - ResultsActivity.kt receives the score through an Intent extra and returns a result to MainActivity for "Play again"
4) Array/Database Display - Leaderboard ListView is fed by Leaderboard.kt; updates when a score is saved. Top 5 scores are displayed.
5) Text Entry - Name field on the results screen; name goes onto leaderboard and in share message.
7) App Bar - Restart button in main_menu.xml.
8) Implicit Intent - ACTION_SEND share button in ResultsActivity.kt
10) Localization - Spanish translation. res/values-es/strings.xml in Project View.
14) Animation - Mole pop-in with bounce through popIn().
16) Touch-Reactive Animation - Mole shrinks and fades with whack through whack().
17) Icon - Launcher icons in res/mipmap-* in Project View (all folders that begin with "mipmap")
18) Dynamic Text - Score and timer labels, and Start button changes to "Play again".

Built in Kotlin for Android 7.0 using Android Studio Qauil 4 2026.1.4 for Android 7.0. Tested on the built-in emulator.

<img width="367" height="781" alt="Screenshot 2026-11-30 215924" src="https://github.com/user-attachments/assets/2c6a1aeb-9928-4526-88f5-3cb42b9623dd" />

<img width="965" height="465" alt="Screenshot 2026-11-30 205648" src="https://github.com/user-attachments/assets/bb15a612-4f18-48fa-b810-250ac1a8021a" />
