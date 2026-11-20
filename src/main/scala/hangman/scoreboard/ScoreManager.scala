package hangman.scoreboard

import hangman.difficulty.Difficulty
import hangman.model.{GameEvent, GameUpdate}
import hangman.observer.Observer
import hangman.user.User

class ScoreManager(scoreboard: Scoreboard) extends Observer[GameUpdate] {
  private var currentUser: Option[User] = None
  private var currentDifficulty: Difficulty = Difficulty.Medium

  def startRound(user: User, difficulty: Difficulty): Unit = {
    currentUser = Some(user)
    currentDifficulty = difficulty
  }

  override def update(update: GameUpdate): Unit =
    update.event match {
      case Some(GameEvent.Won) =>
        val score = update.state.attemptsLeft * currentDifficulty.scoreMultiplier
        currentUser.foreach(user => scoreboard.add(ScoreEntry(user, score, currentDifficulty)))
      case _ => ()
    }
}
