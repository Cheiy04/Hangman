package hangman.model.scoreboard

import hangman.model.difficulty.Difficulty
import hangman.model.{GameEvent, GameUpdate}
import hangman.model.user.User

class ScoreManager(scoreboard: Scoreboard) {
  private var currentUser: Option[User] = None
  private var currentDifficulty: Difficulty = Difficulty.Medium
  private var lastRecordedScore: Option[ScoreEntry] = None

  def startRound(user: User, difficulty: Difficulty): Unit = {
    currentUser = Some(user)
    currentDifficulty = difficulty
    lastRecordedScore = None
  }

  def record(update: GameUpdate): Unit =
    update.event match {
      case Some(GameEvent.Won) =>
        val score = update.state.attemptsLeft * currentDifficulty.scoreMultiplier
        currentUser.foreach { user =>
          val entry = ScoreEntry(user, score, currentDifficulty)
          scoreboard.add(entry)
          lastRecordedScore = Some(entry)
        }
      case Some(GameEvent.Undo) =>
        lastRecordedScore.foreach(scoreboard.remove)
        lastRecordedScore = None
      case _ => ()
    }
}
