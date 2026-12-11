package hangman.controller.game

import hangman.model.difficulty.Difficulty
import hangman.model.factory.{GameConfiguration, GameFactory}
import hangman.model.GameModel
import hangman.model.scoreboard.{ScoreEntry, ScoreManager, Scoreboard}
import hangman.model.user.User

class StandardGameTemplate(
    private val model: GameModel,
    private val user: User,
    private val difficulty: Difficulty,
    private val scoreboard: Scoreboard,
    private val scoreManager: ScoreManager,
    private val gameFactory: GameFactory = GameFactory
) extends GameTemplate {
  private var configuration: Option[GameConfiguration] = None
  private var score: Int = 0

  override protected def selectUser(): User = user

  override protected def selectDifficulty(): Difficulty = difficulty

  override protected def initialiseGame(selectedDifficulty: Difficulty): GameConfiguration = {
    val newConfiguration = gameFactory.create(selectedDifficulty)
    configuration = Some(newConfiguration)
    scoreManager.startRound(user, selectedDifficulty)
    model.startGame(
      newConfiguration.wordStrategy.selectWord(),
      newConfiguration.attemptLimit
    )
    newConfiguration
  }

  override protected def play(config: GameConfiguration): Unit =
    if !model.currentState.isPlaying then
      throw new IllegalStateException("The standard game must be played after it is initialised.")

  override protected def calculateScore(config: GameConfiguration): Int = {
    score =
      if model.currentState.isWon then model.currentState.attemptsLeft * config.scoreMultiplier
      else 0
    score
  }

  override protected def updateScoreboard(
      selectedUser: User,
      config: GameConfiguration
  ): Unit =
    if model.currentState.isWon then
      scoreboard.add(ScoreEntry(selectedUser, score, config.difficulty))

  def currentConfiguration: Option[GameConfiguration] = configuration

  def finishRound(): Int =
    configuration match {
      case Some(config) =>
        val result = calculateScore(config)
        updateScoreboard(user, config)
        result
      case None =>
        throw new IllegalStateException("The game must be initialised before finishing.")
    }
}
