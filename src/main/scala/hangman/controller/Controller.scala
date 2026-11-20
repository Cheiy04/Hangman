package hangman.controller

import hangman.common.GameInput
import hangman.difficulty.Difficulty
import hangman.factory.{GameConfiguration, GameFactory}
import hangman.model.{GameModel, HangmanModel}
import hangman.scoreboard.{ScoreManager, Scoreboard}
import hangman.state.WonState
import hangman.user.{InMemoryUserRepository, User, UserRepository}

class Controller(
    private val model: GameModel,
    private val word: String,
    private val maxAttempts: Int = 6,
    private val gameFactory: GameFactory = GameFactory,
    private val userRepository: UserRepository = new InMemoryUserRepository,
    private val scoreboard: Scoreboard = new Scoreboard,
    scoreManager: ScoreManager = null
) {
  private val activeScoreManager =
    Option(scoreManager).getOrElse(new ScoreManager(scoreboard))
  private var user: Option[User] = None
  private var configuration: Option[GameConfiguration] = None

  def scoreManagerObserver: ScoreManager = activeScoreManager

  def startGame(): Unit = {
    model.startGame(word, maxAttempts)
  }

  def startSession(userName: String, difficulty: Difficulty): Unit = {
    val newUser = userRepository.find(userName).getOrElse(User(userName))
    userRepository.save(newUser)
    user = Some(newUser)
    val newConfiguration = gameFactory.create(difficulty)
    configuration = Some(newConfiguration)
    activeScoreManager.startRound(newUser, difficulty)
    model.startGame(newConfiguration.wordStrategy.selectWord(), newConfiguration.attemptLimit)
  }

  def continueGame(): Unit =
    (configuration, model.currentPhase) match {
      case (Some(config), WonState) =>
        model.startGame(config.wordStrategy.selectWord(), config.attemptLimit)
      case (None, _) =>
        throw new IllegalStateException("A game session must be started before continuing.")
      case (_, _) =>
        throw new IllegalStateException("A new word can only be selected after winning.")
    }

  def topScores(limit: Int = 10) = scoreboard.top(limit)

  def handleInput(input: GameInput): Boolean = {
    input match {
      case GameInput.Start(userName, difficulty) =>
        startSession(userName, difficulty)
        true

      case GameInput.Guess(letter) =>
        model.guess(letter)
        model.currentState.isPlaying

      case GameInput.Continue =>
        continueGame()
        true

      case GameInput.Quit =>
        model.quit()
        false

      case GameInput.Invalid =>
        model.invalidInput()
        model.currentState.isPlaying
    }
  }
}
