package hangman.view

import hangman.common.GameInput
import hangman.difficulty.Difficulty
import hangman.model.{GameEvent, GameState, GameUpdate}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import java.io.{ByteArrayInputStream, ByteArrayOutputStream}
import java.nio.charset.StandardCharsets

class ConsoleUITest extends AnyWordSpec with Matchers {
  private val ignoreInput: GameInput => Boolean = _ => false

  "ConsoleUI" should {
    "show a welcome update" in {
      val output = new ByteArrayOutputStream
      Console.withOut(output) {
        new ConsoleUI(ignoreInput).update(
          GameUpdate(
            GameState("hangman", Set.empty, 6, 6),
            Some(GameEvent.GameStarted)
          )
        )
      }
      val text = output.toString(StandardCharsets.UTF_8)
      text should include("Welcome to Hangman!")
      text should include("Guess one letter at a time. Type 'quit' to exit.")
    }

    "render an observed game state" in {
      val output = new ByteArrayOutputStream
      val state = GameState("cat", Set('c', 'x'), 4, 6)
      Console.withOut(output) { new ConsoleUI(ignoreInput).update(GameUpdate(state)) }
      val text = output.toString(StandardCharsets.UTF_8)
      text should include("Word: c _ _")
      text should include("Guessed letters: c, x")
      text should include("Attempts left: 4")
    }

    "render every domain event as console text" in {
      val state = GameState("cat", Set.empty, 4, 6)
      val expectedMessages = Map(
        GameEvent.GameStarted -> "Welcome to Hangman!",
        GameEvent.InvalidInput -> "Please enter a valid letter.",
        GameEvent.Won -> "You won! The word was 'cat'.",
        GameEvent.GameOver -> "Game over! The word was 'cat'.",
        GameEvent.Quit -> "Game ended by player."
      )

      expectedMessages.foreach { case (event, expectedMessage) =>
        val output = new ByteArrayOutputStream
        Console.withOut(output) {
          new ConsoleUI(ignoreInput).update(GameUpdate(state, Some(event)))
        }
        output.toString(StandardCharsets.UTF_8) should include(expectedMessage)
      }
    }

    "send normalized input to the callback and stop when it returns false" in {
      val input = new ByteArrayInputStream("  a  \n".getBytes(StandardCharsets.UTF_8))
      var received: Option[GameInput] = None
      val ui = new ConsoleUI(gameInput => {
        received = Some(gameInput)
        false
      })

      Console.withIn(input) { ui.startInput() }
      received shouldBe Some(GameInput.Guess('a'))
    }

    "show the input prompt before reading a guess" in {
      val input = new ByteArrayInputStream("a\n".getBytes(StandardCharsets.UTF_8))
      val output = new ByteArrayOutputStream
      val ui = new ConsoleUI(_ => false)

      Console.withIn(input) {
        Console.withOut(output) {
          ui.startInput()
        }
      }

      output.toString(StandardCharsets.UTF_8) should include("Enter a letter: ")
    }

    "send invalid input to the callback" in {
      val input = new ByteArrayInputStream("ab\n".getBytes(StandardCharsets.UTF_8))
      var received: Option[GameInput] = None
      val ui = new ConsoleUI(gameInput => {
        received = Some(gameInput)
        false
      })

      Console.withIn(input) { ui.startInput() }
      received shouldBe Some(GameInput.Invalid)
    }

    "continue reading while the callback accepts input" in {
      val input = new ByteArrayInputStream("a\nquit\n".getBytes(StandardCharsets.UTF_8))
      var received = List.empty[GameInput]
      val ui = new ConsoleUI(gameInput => {
        received = received :+ gameInput
        received.size < 2
      })

      Console.withIn(input) { ui.startInput() }
      received shouldBe List(GameInput.Guess('a'), GameInput.Quit)
    }

    "show the final hangman drawing" in {
      new ConsoleUI(ignoreInput).hangmanDrawing(GameState("cat", Set.empty, 0, 6)) should include("|   / \\")
    }

    "show the correct drawing for each number of wrong guesses" in {
      val ui = new ConsoleUI(ignoreInput)
      val expectedStages = Map(
        6 -> "|-------\n      |\n      |\n      |\n      |-------",
        5 -> "|    O",
        4 -> "|    |",
        3 -> "|   /|",
        2 -> "|   /|\\",
        1 -> "|   /",
        0 -> "|   / \\"
      )

      expectedStages.foreach { case (attemptsLeft, expectedStage) =>
        ui.hangmanDrawing(GameState("cat", Set.empty, attemptsLeft, 6)) should include(expectedStage)
      }
    }

    "clamp excessive wrong guesses to the final drawing" in {
      val ui = new ConsoleUI(ignoreInput)
      val finalDrawing = ui.hangmanDrawing(GameState("cat", Set.empty, 0, 6))

      ui.hangmanDrawing(GameState("cat", Set.empty, -4, 6)) shouldBe finalDrawing
    }

    "treat end-of-input as quit" in {
      val input = new ByteArrayInputStream(Array.emptyByteArray)
      var received: Option[GameInput] = None

      val ui = new ConsoleUI(gameInput => {
        received = Some(gameInput)
        false
      })

      Console.withIn(input) {
        ui.startInput()
      }

      received shouldBe Some(GameInput.Quit)
    }

    "collect player name and difficulty at session start" in {
      val input = new ByteArrayInputStream("Ada\neasy\nquit\n".getBytes(StandardCharsets.UTF_8))
      var received = Vector.empty[GameInput]
      val ui = new ConsoleUI(gameInput => {
        received = received :+ gameInput
        gameInput != GameInput.Quit
      })

      Console.withIn(input) {
        ui.startSession()
      }

      received should contain(GameInput.Start("Ada", Difficulty.Easy))
      received should contain(GameInput.Quit)
    }

    "stop the session when the name is quit" in {
      val input = new ByteArrayInputStream("quit\n".getBytes(StandardCharsets.UTF_8))
      var received: Option[GameInput] = None
      val ui = new ConsoleUI(gameInput => {
        received = Some(gameInput)
        false
      })

      Console.withIn(input) { ui.startSession() }
      received shouldBe Some(GameInput.Quit)
    }

    "use medium difficulty for unknown difficulty input" in {
      val input = new ByteArrayInputStream("Ada\nexpert\nquit\n".getBytes(StandardCharsets.UTF_8))
      var received = Vector.empty[GameInput]
      val ui = new ConsoleUI(gameInput => {
        received = received :+ gameInput
        gameInput != GameInput.Quit
      })

      Console.withIn(input) { ui.startSession() }
      received should contain(GameInput.Start("Ada", Difficulty.Medium))
    }

    "recognize yes and y as continue answers" in {
      var ui: ConsoleUI = null
      val input = new ByteArrayInputStream(
        "Ada\neasy\nc\nyes".getBytes(StandardCharsets.UTF_8)
      )
      var received = Vector.empty[GameInput]
      ui = new ConsoleUI(gameInput => {
        received = received :+ gameInput
        gameInput match {
          case GameInput.Guess(_) =>
            ui.update(GameUpdate(
              GameState("c", Set('c'), 8, 8),
              Some(GameEvent.Won)
            ))
            false
          case GameInput.Continue =>
            false
          case _ =>
            false
        }
      })

      Console.withIn(input) { ui.startSession() }

      received should contain(GameInput.Continue)
    }

    "recognize no and unknown answers as ending the session" in {
      var ui: ConsoleUI = null
      val input = new ByteArrayInputStream(
        "Ada\neasy\nc\nno".getBytes(StandardCharsets.UTF_8)
      )
      var received = Vector.empty[GameInput]
      ui = new ConsoleUI(gameInput => {
        received = received :+ gameInput
        gameInput match {
          case GameInput.Guess(_) =>
            ui.update(GameUpdate(
              GameState("c", Set('c'), 8, 8),
              Some(GameEvent.Won)
            ))
            true
          case GameInput.Quit =>
            false
          case _ =>
            false
        }
      })

      Console.withIn(input) { ui.startSession() }
      received should contain(GameInput.Quit)
    }

    "recognize only yes and y replay answers" in {
      val ui = new ConsoleUI(ignoreInput)
      ui.isContinueAnswer("yes") shouldBe true
      ui.isContinueAnswer("y") shouldBe true
      ui.isContinueAnswer("no") shouldBe false
      ui.isContinueAnswer("") shouldBe false
      ui.shouldPromptForContinue(Some(GameEvent.Won)) shouldBe true
      ui.shouldPromptForContinue(Some(GameEvent.GameOver)) shouldBe false
      ui.shouldPromptForContinue(None) shouldBe false
    }

    "render no scoreboard heading when the list is empty" in {
      val output = new ByteArrayOutputStream
      val ui = new ConsoleUI(ignoreInput, () => Vector.empty)
      val input = new ByteArrayInputStream("Ada\neasy\nquit\n".getBytes(StandardCharsets.UTF_8))

      Console.withIn(input) {
        Console.withOut(output) {
          ui.startSession()
        }
      }

      output.toString(StandardCharsets.UTF_8) should not include "Scoreboard:"
    }

    "render a scoreboard heading when entries exist" in {
      val output = new ByteArrayOutputStream
      val ui = new ConsoleUI(
        ignoreInput,
        () => Vector(hangman.scoreboard.ScoreEntry(
          hangman.user.User("Ada"),
          12,
          Difficulty.Hard
        ))
      )
      val input = new ByteArrayInputStream("Ada\neasy\nquit\n".getBytes(StandardCharsets.UTF_8))

      Console.withIn(input) {
        Console.withOut(output) {
          ui.startSession()
        }
      }

      val text = output.toString(StandardCharsets.UTF_8)
      text should include("Scoreboard:")
      text should include("Ada: 12 (Hard)")
    }

  }
}
