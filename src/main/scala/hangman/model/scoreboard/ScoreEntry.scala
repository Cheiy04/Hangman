package hangman.model.scoreboard

import hangman.model.difficulty.Difficulty
import hangman.model.user.User

case class ScoreEntry(user: User, score: Int, difficulty: Difficulty)
