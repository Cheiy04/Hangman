package hangman.controller

import hangman.model.difficulty.{Difficulty as ModelDifficulty}
import hangman.model.{GameModel, GameState, HangmanModel}
import hangman.model.state.NotStartedState
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ControllerTest extends AnyWordSpec with Matchers {
  private class StubModel extends GameModel {
    private var state: Option[GameState] = None

    override def currentState: GameState =
      state.getOrElse(throw new IllegalStateException("The game has not been started."))

    override def startGame(word: String, maxGuesses: Int): GameState = {
      val newState = GameState(word, Set.empty, maxGuesses, maxGuesses)
      state = Some(newState)
      newState
    }

    override def guess(letter: Char): GameState = {
      val newState = currentState.guess(letter)
      state = Some(newState)
      newState
    }

    override def invalidInput(): Unit = ()

    override def quit(): Unit = ()

    override def currentPhase = NotStartedState

    override def snapshot: Option[hangman.model.GameSnapshot] =
      state.map(current => hangman.model.GameSnapshot(current, NotStartedState))

    override def restore(snapshot: hangman.model.GameSnapshot): Unit =
      state = Some(snapshot.state)
  }

  "Controller" when {
    "started" should {
      "work with the model abstraction" in {
        val model = new StubModel
        val controller = new Controller(model, "a")

        controller.startGame()
        controller.handleInput(GameInput.Guess('a')).get shouldBe false
        model.currentState.isWon shouldBe true
      }

      "start a difficulty session and continue at the same difficulty" in {
        val model = new HangmanModel
        val controller = new Controller(model, "hangman")

        controller.handleInput(GameInput.Start("Ada", Difficulty.Hard)).get shouldBe true
        model.currentState.maxAttempts shouldBe ModelDifficulty.Hard.attemptLimit

        val word = model.currentState.word
        word.distinct.foreach(model.guess)
        model.currentState.isWon shouldBe true
        controller.handleInput(GameInput.Continue).get shouldBe true
        model.currentState.maxAttempts shouldBe ModelDifficulty.Hard.attemptLimit
      }

      "reject continuing before a session starts" in {
        val model = new HangmanModel
        val controller = new Controller(model, "hangman")

        controller.handleInput(GameInput.Continue).failed.get.getMessage shouldBe
          "A game session must be started before continuing."
      }

      "reject continuing before the current word is won" in {
        val model = new HangmanModel
        val controller = new Controller(model, "hangman")
        controller.handleInput(GameInput.Start("Ada", Difficulty.Easy))

        controller.handleInput(GameInput.Continue).failed.get.getMessage shouldBe
          "A new word can only be selected after winning."
      }

      "start the injected model without reading input" in {
        val model = new HangmanModel
        new Controller(model, "hangman").startGame()

        model.currentState.word shouldBe "hangman"
      }

      "handle invalid input and a win" in {
        val model = new HangmanModel
        val controller = new Controller(model, "a")
        controller.startGame()

        controller.handleInput(GameInput.Invalid).get shouldBe true
        controller.handleInput(GameInput.Guess('a')).get shouldBe false
        model.currentState.isWon shouldBe true
      }

      "announce game over" in {
        val model = new HangmanModel
        val controller = new Controller(model, "a", 1)
        controller.startGame()

        controller.handleInput(GameInput.Guess('z')).get shouldBe false
        model.currentState.isGameOver shouldBe true
      }

      "stop input processing when the player quits" in {
        val model = new HangmanModel
        val controller = new Controller(model, "a")
        controller.startGame()

        controller.handleInput(GameInput.Quit).get shouldBe false
      }

      "publish model updates to registered UI observers without exposing model types" in {
        val model = new HangmanModel
        val controller = new Controller(model, "cat")
        var updates = Vector.empty[GameViewUpdate]
        controller.addObserver(update => updates :+= update)

        controller.startGame()
        controller.handleInput(GameInput.Guess('c')).get

        updates.map(_.event) shouldBe Vector(
          Some(GameViewEvent.GameStarted),
          None
        )
        updates.last.state.maskedWord shouldBe "c _ _"
      }

      "remove UI observers" in {
        val model = new HangmanModel
        val controller = new Controller(model, "cat")
        var updates = Vector.empty[GameViewUpdate]
        val observer: UiObserver = update => updates :+= update
        controller.addObserver(observer)
        controller.removeObserver(observer)

        controller.startGame()

        updates shouldBe empty
      }

      "forward winning updates to score management and expose view-safe scores" in {
        val model = new HangmanModel
        val controller = new Controller(model, "cat")
        controller.handleInput(GameInput.Start("Ada", Difficulty.Hard)).get
        model.currentState.word.distinct.foreach(letter => controller.handleInput(GameInput.Guess(letter)).get)

        controller.topScores().head shouldBe ScoreViewEntry(
          "Ada",
          model.currentState.attemptsLeft * ModelDifficulty.Hard.scoreMultiplier,
          "Hard"
        )
      }

      "undo guesses in reverse order and restore the game phase" in {
        val model = new HangmanModel
        val controller = new Controller(model, "cat")
        var updates = Vector.empty[GameViewUpdate]
        controller.addObserver(update => updates :+= update)
        controller.startGame()
        controller.handleInput(GameInput.Guess('c')).get
        controller.handleInput(GameInput.Guess('x')).get

        controller.handleInput(GameInput.Undo).get shouldBe true
        model.currentState.guessedWords shouldBe Set('c')
        model.currentState.attemptsLeft shouldBe 6
        model.currentPhase shouldBe hangman.model.state.PlayingState
        updates.last.event shouldBe Some(GameViewEvent.Undo)

        controller.handleInput(GameInput.Undo).get shouldBe true
        model.currentState.guessedWords shouldBe empty
      }

      "undo a winning guess and remove its score" in {
        val model = new HangmanModel
        val controller = new Controller(model, "a")
        controller.handleInput(GameInput.Start("Ada", Difficulty.Easy)).get
        model.currentState.word.distinct.foreach { letter =>
          controller.handleInput(GameInput.Guess(letter)).get
        }
        model.currentState.isWon shouldBe true
        controller.topScores() should have size 1

        controller.handleInput(GameInput.Undo).get shouldBe true

        model.currentState.isPlaying shouldBe true
        controller.topScores() shouldBe empty
      }

      "report when there is no undoable command" in {
        val model = new HangmanModel
        val controller = new Controller(model, "cat")
        var updates = Vector.empty[GameViewUpdate]
        controller.addObserver(update => updates :+= update)
        controller.startGame()

        controller.handleInput(GameInput.Undo).get shouldBe true
        updates.last.event shouldBe Some(GameViewEvent.NothingToUndo)
      }

      "return a failed Try for a guess before the game starts" in {
        val controller = new Controller(new HangmanModel, "cat")

        controller.handleInput(GameInput.Guess('c')).failed.get.getMessage shouldBe
          "The game has not been started."
      }
    }
  }
}
