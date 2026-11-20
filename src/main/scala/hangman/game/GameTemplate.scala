package hangman.game

import hangman.difficulty.Difficulty
import hangman.factory.GameConfiguration
import hangman.user.User

trait GameTemplate {
  final def execute(): Unit = {
    val user = selectUser()
    val difficulty = selectDifficulty()
    val configuration = initialiseGame(difficulty)
    play(configuration)
    calculateScore(configuration)
    updateScoreboard(user, configuration)
  }

  protected def selectUser(): User
  protected def selectDifficulty(): Difficulty
  protected def initialiseGame(difficulty: Difficulty): GameConfiguration
  protected def play(configuration: GameConfiguration): Unit
  protected def calculateScore(configuration: GameConfiguration): Int
  protected def updateScoreboard(user: User, configuration: GameConfiguration): Unit
}
