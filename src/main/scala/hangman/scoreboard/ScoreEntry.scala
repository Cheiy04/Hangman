package hangman.scoreboard

import hangman.difficulty.Difficulty
import hangman.user.User

case class ScoreEntry(user: User, score: Int, difficulty: Difficulty)
