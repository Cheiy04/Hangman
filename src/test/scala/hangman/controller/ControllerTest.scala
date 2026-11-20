package hangman.controller

import hangman.common.GameInput
import hangman.difficulty.Difficulty
import hangman.model.{GameModel, GameState, HangmanModel}
import hangman.state.NotStartedState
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
  }

  "Controller" when {
    "started" should {
      "work with the model abstraction" in {
        val model = new StubModel
        val controller = new Controller(model, "a")

        controller.startGame()
        controller.handleInput(GameInput.Guess('a')) shouldBe false
        model.currentState.isWon shouldBe true
      }

      "start a difficulty session and continue at the same difficulty" in {
        val model = new HangmanModel
        val controller = new Controller(model, "hangman")

        controller.handleInput(GameInput.Start("Ada", Difficulty.Hard)) shouldBe true
        model.currentState.maxAttempts shouldBe Difficulty.Hard.attemptLimit

        val word = model.currentState.word
        word.distinct.foreach(model.guess)
        model.currentState.isWon shouldBe true
        controller.handleInput(GameInput.Continue) shouldBe true
        model.currentState.maxAttempts shouldBe Difficulty.Hard.attemptLimit
      }

      "reject continuing before a session starts" in {
        val model = new HangmanModel
        val controller = new Controller(model, "hangman")

        the[IllegalStateException] thrownBy controller.handleInput(GameInput.Continue) should
          have message "A game session must be started before continuing."
      }

      "reject continuing before the current word is won" in {
        val model = new HangmanModel
        val controller = new Controller(model, "hangman")
        controller.handleInput(GameInput.Start("Ada", Difficulty.Easy))

        val error = the[IllegalStateException] thrownBy
          controller.handleInput(GameInput.Continue)
        error.getMessage shouldBe "A new word can only be selected after winning."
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

        controller.handleInput(GameInput.Invalid) shouldBe true
        controller.handleInput(GameInput.Guess('a')) shouldBe false
        model.currentState.isWon shouldBe true
      }

      "announce game over" in {
        val model = new HangmanModel
        val controller = new Controller(model, "a", 1)
        controller.startGame()

        controller.handleInput(GameInput.Guess('z')) shouldBe false
        model.currentState.isGameOver shouldBe true
      }

      "stop input processing when the player quits" in {
        val model = new HangmanModel
        val controller = new Controller(model, "a")
        controller.startGame()

        controller.handleInput(GameInput.Quit) shouldBe false
      }
    }
  }
}
