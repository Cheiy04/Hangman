package hangman.controller

import hangman.model.factory.{GameConfiguration, GameFactory}
import hangman.model.{GameEvent, GameModel, GameUpdate}
import hangman.model.difficulty.{Difficulty as ModelDifficulty}
import hangman.model.observer.Observer
import hangman.model.scoreboard.{ScoreManager, Scoreboard}
import hangman.model.state.WonState
import hangman.model.user.{InMemoryUserRepository, User, UserRepository}
import hangman.controller.command.{CommandInvoker, GuessCommand}

import scala.util.Try

class Controller(
    private val model: GameModel,
    private val word: String,
    private val maxAttempts: Int = 6,
    private val gameFactory: GameFactory = GameFactory,
    private val userRepository: UserRepository = new InMemoryUserRepository,
    private val scoreboard: Scoreboard = new Scoreboard,
    scoreManager: Option[ScoreManager] = None
) extends Observer[GameUpdate] {
  private val activeScoreManager =
    scoreManager.getOrElse(new ScoreManager(scoreboard))
  private val commandInvoker = new CommandInvoker
  private var user: Option[User] = None
  private var configuration: Option[GameConfiguration] = None
  private var observers: Set[UiObserver] = Set.empty

  model.addObserver(this)

  def addObserver(observer: UiObserver): Unit =
    observers += observer

  def removeObserver(observer: UiObserver): Unit =
    observers -= observer

  def startGame(): Unit = {
    commandInvoker.clear()
    model.startGame(word, maxAttempts)
  }

  def startSession(userName: String, difficulty: Difficulty): Unit = {
    val modelDifficulty = toModelDifficulty(difficulty)
    val newUser = userRepository.find(userName).getOrElse(User(userName))
    userRepository.save(newUser)
    user = Some(newUser)
    val newConfiguration = gameFactory.create(modelDifficulty)
    configuration = Some(newConfiguration)
    activeScoreManager.startRound(newUser, modelDifficulty)
    commandInvoker.clear()
    model.startGame(newConfiguration.wordStrategy.selectWord(), newConfiguration.attemptLimit)
  }

  private def continueGame(): Try[Unit] =
    Try {
      (configuration, model.currentPhase) match {
        case (Some(config), WonState) =>
          commandInvoker.clear()
          model.startGame(config.wordStrategy.selectWord(), config.attemptLimit)
        case (None, _) =>
          throw new IllegalStateException("A game session must be started before continuing.")
        case (_, _) =>
          throw new IllegalStateException("A new word can only be selected after winning.")
      }
    }

  def topScores(limit: Int = 10): Vector[ScoreViewEntry] =
    scoreboard.top(limit).map(entry =>
      ScoreViewEntry(entry.user.displayName, entry.score, entry.difficulty.toString)
    )

  override def update(update: GameUpdate): Unit = {
    activeScoreManager.record(update)
    val event = update.event.map {
      case GameEvent.GameStarted => GameViewEvent.GameStarted
      case GameEvent.InvalidInput => GameViewEvent.InvalidInput
      case GameEvent.Won => GameViewEvent.Won
      case GameEvent.GameOver => GameViewEvent.GameOver
      case GameEvent.Quit => GameViewEvent.Quit
      case GameEvent.Undo => GameViewEvent.Undo
    }
    val viewUpdate = GameViewUpdate(GameViewState.from(update.state), event)
    observers.foreach(_.update(viewUpdate))
  }

  def handleInput(input: GameInput): Try[Boolean] = {
    input match {
      case GameInput.Start(userName, difficulty) =>
        Try(startSession(userName, difficulty)).map(_ => true)

      case GameInput.Guess(letter) =>
        commandInvoker.execute(new GuessCommand(model, letter))

      case GameInput.Undo =>
        commandInvoker.undo().flatMap {
          case Some(_) => Try(model.currentState.isPlaying)
          case None =>
            model.snapshot
              .toRight(new IllegalStateException("The game has not been started."))
              .toTry
              .map { snapshot =>
                val update = GameViewUpdate(
                  GameViewState.from(snapshot.state),
                  Some(GameViewEvent.NothingToUndo)
                )
                observers.foreach(_.update(update))
                snapshot.state.isPlaying
              }
        }

      case GameInput.Continue =>
        continueGame().map(_ => true)

      case GameInput.Quit =>
        Try {
          model.quit()
          false
        }

      case GameInput.Invalid =>
        Try {
          model.invalidInput()
          model.currentState.isPlaying
        }
    }
  }

  private def toModelDifficulty(difficulty: Difficulty): ModelDifficulty =
    difficulty match {
      case Difficulty.Easy => ModelDifficulty.Easy
      case Difficulty.Medium => ModelDifficulty.Medium
      case Difficulty.Hard => ModelDifficulty.Hard
    }
}
