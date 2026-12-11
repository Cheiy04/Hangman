package hangman.view.ScalaFX

import hangman.controller.{Controller, Difficulty, GameInput, GameViewEvent, GameViewState, GameViewUpdate, ScoreViewEntry, UiObserver}
import hangman.view.ConsoleUI
import javafx.application.Platform
import scalafx.application.JFXApp3
import scalafx.geometry.{Insets, Pos}
import scalafx.scene.{Node, Scene}
import scalafx.scene.control.{Alert, Button, Label, RadioButton, TextField, ToggleGroup}
import scalafx.scene.layout.{BorderPane, HBox, TilePane, VBox}
import scalafx.scene.paint.Color
import scalafx.scene.text.Font
import java.util.concurrent.{ExecutionException, FutureTask}
import scala.util.{Failure, Success}

object HangmanGUI extends JFXApp3 with UiObserver {
  private var configuredController: Option[Controller] = None
  private var configuredConsole: Option[ConsoleUI] = None

  def launch(controller: Controller, consoleUI: Option[ConsoleUI], args: Array[String]): Unit = {
    configuredController = Some(controller)
    configuredConsole = consoleUI
    main(args)
  }

  private def gameController: Controller =
    configuredController.getOrElse(
      throw new IllegalStateException("Configure the Hangman controller before launching the GUI.")
    )

  def handleConsoleInput(input: GameInput): Boolean = {
    val task = new FutureTask[Boolean](() =>
      (input match {
        case GameInput.Start(_, _) if lastState.nonEmpty => Success(true)
        case _ => gameController.handleInput(input)
      }) match {
        case Success(continue) => continue
        case Failure(error) =>
          System.err.println(s"Unable to process input: ${error.getMessage}")
          false
      }
    )
    if Platform.isFxApplicationThread then task.run()
    else Platform.runLater(task)

    try task.get()
    catch {
      case interrupted: InterruptedException =>
        Thread.currentThread().interrupt()
        false
      case error: ExecutionException =>
        throw new IllegalStateException("Unable to process console input on the JavaFX thread.", error.getCause)
    }
  }

  private lazy val page = new BorderPane
  private lazy val playerNameField = new TextField {
    promptText = "Your name"
    style = inputStyle
    maxWidth = 360
  }
  private lazy val difficultyGroup = new ToggleGroup
  private lazy val statusLabel = new Label {
    style = " -fx-font-size: 17px; -fx-text-fill: #d9e2f2;"
    wrapText = true
  }
  private lazy val maskedWordLabel = new Label {
    style = "-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;"
    font = Font("Monospaced", 34)
  }
  private lazy val hangmanLabel = new Label {
    style = "-fx-text-fill: #f6bd60;"
    font = Font("Monospaced", 25)
  }
  private lazy val guessedLettersLabel = new Label {
    style = "-fx-font-size: 15px; -fx-text-fill: #aab8cf;"
  }
  private lazy val attemptsLabel = new Label {
    style = "-fx-font-size: 17px; -fx-text-fill: #f6bd60;"
  }
  private val alphabetButtons = scala.collection.mutable.Map.empty[Char, Button]
  private lazy val undoButton = new Button("Undo")
  private lazy val continueButton = new Button("Next word")
  private lazy val playAgainButton = new Button("Play again")
  private var lastState: Option[GameViewState] = None

  private val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toVector
  private val hangmanStages = Vector(
    "  +---+\n  |   |\n      |\n      |\n      |\n=========",
    "  +---+\n  |   |\n  O   |\n      |\n      |\n=========",
    "  +---+\n  |   |\n  O   |\n  |   |\n      |\n=========",
    "  +---+\n  |   |\n  O   |\n /|   |\n      |\n=========",
    "  +---+\n  |   |\n  O   |\n /|\\  |\n      |\n=========",
    "  +---+\n  |   |\n  O   |\n /|\\  |\n /    |\n=========",
    "  +---+\n  |   |\n  O   |\n /|\\  |\n / \\  |\n========="
  )

  override def start(): Unit = {
    gameController.addObserver(this)
    undoButton.onAction = _ => submit(GameInput.Undo)
    continueButton.onAction = _ => submit(GameInput.Continue)
    playAgainButton.onAction = _ => showSetup()
    stage = new JFXApp3.PrimaryStage {
      title = "Hangman"
      minWidth = 900
      minHeight = 650
      scene = new Scene(1120, 780) {
        fill = Color.web("#111827")
        content = page
      }
    }
    showWelcome()
    configuredConsole.foreach { consoleUI =>
      val consoleThread = new Thread(() => consoleUI.startSession(), "hangman-tui")
      consoleThread.setDaemon(true)
      consoleThread.start()
    }
  }

  override def update(update: GameViewUpdate): Unit = {
    lastState = Some(update.state)
    refreshGame(update.state)
    page.top = scoreboardHeader()
    update.event.foreach {
      case GameViewEvent.GameStarted =>
        statusLabel.text = "Choose a letter to reveal the hidden word."
        showGame()
      case GameViewEvent.InvalidInput =>
        statusLabel.text = "Please choose an available letter."
      case GameViewEvent.Won =>
        statusLabel.text = s"You won! The word was ${update.state.word.toUpperCase}."
      case GameViewEvent.GameOver =>
        statusLabel.text = s"Game over! The word was ${update.state.word.toUpperCase}."
      case GameViewEvent.Undo =>
        statusLabel.text = "Your last guess was undone."
      case GameViewEvent.NothingToUndo =>
        statusLabel.text = "There are no guesses to undo."
      case GameViewEvent.Quit =>
        statusLabel.text = "Game ended."
    }
  }

  private def showWelcome(): Unit = {
    val title = heading("Welcome to Hangman")
    val subtitle = secondaryText("Pick a letter, uncover the word, and avoid the hangman.")
    page.top = null
    page.center = centeredCard(
      title,
      subtitle,
      new VBox(16) {
        alignment = Pos.Center
        children = Seq(
          primaryButton("How to play") { showInstructions() },
          secondaryButton("Start game") { showSetup() }
        )
      }
    )
  }

  private def showInstructions(): Unit = {
    page.top = null
    page.center = centeredCard(
      heading("How to play"),
      secondaryText("Guess the hidden word one letter at a time."),
      new VBox(12) {
        maxWidth = 560
        children = Seq(
          instruction("1", "Choose a letter using the on-screen keyboard."),
          instruction("2", "Correct guesses reveal every matching letter."),
          instruction("3", "Each wrong guess adds a part to the hangman."),
          instruction("4", "Solve the word before you run out of attempts."),
          instruction("5", "Use Undo to take back your most recent guess.")
        )
      },
      secondaryButton("Back") { showWelcome() }
    )
  }

  private def showSetup(): Unit = {
    val easy = difficultyButton("Easy", Difficulty.Easy)
    val medium = difficultyButton("Medium", Difficulty.Medium)
    val hard = difficultyButton("Hard", Difficulty.Hard)
    medium.selected = true

    page.top = null
    page.center = centeredCard(
      heading("Set up your game"),
      secondaryText("Enter your name and choose a difficulty."),
      new VBox(14) {
        alignment = Pos.Center
        children = Seq(
          new Label("Player name") {
            style = "-fx-text-fill: #d9e2f2; -fx-font-size: 15px;"
          },
          playerNameField,
          new Label("Difficulty") {
            style = "-fx-text-fill: #d9e2f2; -fx-font-size: 15px;"
          },
          new HBox(18) {
            alignment = Pos.Center
            children = Seq(easy, medium, hard)
          },
          primaryButton("Start playing") {
            val name = playerNameField.text.value.trim
            if name.isEmpty then
              showError("Enter your name before starting the game.")
            else
              submit(GameInput.Start(name, selectedDifficulty))
          },
          secondaryButton("Back") { showWelcome() }
        )
      }
    )
  }

  private def showGame(): Unit = {
    page.top = scoreboardHeader()
    page.center = new VBox(22) {
      padding = Insets(25, 34, 30, 34)
      children = Seq(
        new HBox(28) {
          alignment = Pos.Center
          children = Seq(
            new VBox(15) {
              alignment = Pos.Center
              minWidth = 360
              padding = Insets(22)
              style = cardStyle
              children = Seq(hangmanLabel, attemptsLabel)
            },
            new VBox(18) {
              alignment = Pos.Center
              maxWidth = 540
              padding = Insets(22)
              style = cardStyle
              children = Seq(
                new Label("CHOOSE A LETTER") {
                  style = "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #91a4c1;"
                },
                alphabetKeyboard(),
                guessedLettersLabel
              )
            }
          )
        },
        new VBox(12) {
          alignment = Pos.Center
          padding = Insets(18)
          style = cardStyle
          children = Seq(maskedWordLabel, statusLabel)
        },
        new HBox(12) {
          alignment = Pos.Center
          children = Seq(
            undoButton,
            continueButton,
            playAgainButton,
            secondaryButton("Back to menu") {
              submit(GameInput.Quit)
              showWelcome()
            }
          )
        }
      )
    }
    lastState.foreach(refreshGame)
  }

  private def scoreboardHeader(): Node =
    new VBox(7) {
      padding = Insets(15, 25, 15, 25)
      style = "-fx-background-color: #1b2638;"
      children = Seq(
        new Label("TOP SCORES") {
          style = "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #91a4c1;"
        },
        new HBox(12) {
          children = scoreEntries(gameController.topScores(5))
        }
      )
    }

  private def scoreEntries(entries: Vector[ScoreViewEntry]): Seq[Node] =
    if entries.isEmpty then
      Seq(secondaryText("No scores yet — be the first to win!"))
    else
      entries.map { entry =>
        new Label(s"${entry.playerName}  |  ${entry.score} pts  |  ${entry.difficulty}") {
          style = "-fx-text-fill: #f8fafc; -fx-font-size: 13px; -fx-background-color: #26364d; -fx-background-radius: 8; -fx-padding: 7 11 7 11;"
        }
      }

  private def alphabetKeyboard(): TilePane = {
    alphabetButtons.clear()
    new TilePane {
      hgap = 8
      vgap = 8
      prefColumns = 7
      alignment = Pos.Center
      children = alphabet.map { letter =>
        val button = new Button(letter.toString) {
          minWidth = 48
          minHeight = 42
          style = keyStyle
          onAction = _ => submit(GameInput.Guess(letter.toLower))
        }
        alphabetButtons += letter.toLower -> button
        button
      }
    }
  }

  private def refreshGame(state: GameViewState): Unit = {
    maskedWordLabel.text = state.maskedWord
    val wrongGuesses = state.guessedLetters.count(letter => !state.word.toLowerCase.contains(letter.toLower))
    val stageIndex =
      if state.maxAttempts <= 0 then 0
      else ((wrongGuesses * (hangmanStages.length - 1) + state.maxAttempts - 1) / state.maxAttempts)
        .max(0)
        .min(hangmanStages.length - 1)
    hangmanLabel.text = hangmanStages(stageIndex)
    attemptsLabel.text = s"${state.attemptsLeft} attempts left"
    val guessed = state.guessedLetters.toVector.sorted.map(_.toUpper).mkString(" ")
    guessedLettersLabel.text = if guessed.isEmpty then "Guessed letters: --" else s"Guessed letters: $guessed"
    alphabetButtons.foreach { case (letter, button) =>
      val alreadyGuessed = state.guessedLetters.contains(letter)
      button.disable = alreadyGuessed || state.attemptsLeft == 0 || state.maskedWord.indexOf('_') < 0
      button.style = if alreadyGuessed then disabledKeyStyle else keyStyle
    }
    val finished = state.attemptsLeft == 0 || state.maskedWord.indexOf('_') < 0
    undoButton.disable = !state.guessedLetters.nonEmpty || finished
    continueButton.visible = lastState.nonEmpty && state.maskedWord.indexOf('_') < 0
    continueButton.managed = continueButton.visible.value
    playAgainButton.visible = finished
    playAgainButton.managed = playAgainButton.visible.value
  }

  private def centeredCard(content: Node*): VBox =
    new VBox(24) {
      alignment = Pos.Center
      padding = Insets(40)
      children = Seq(
        new VBox(10) {
          alignment = Pos.Center
          children = content.take(2)
        }
      ) ++ content.drop(2)
    }

  private def instruction(number: String, text: String): Node =
    new HBox(12) {
      alignment = Pos.CenterLeft
      padding = Insets(12)
      style = "-fx-background-color: #26364d; -fx-background-radius: 10;"
      children = Seq(
        new Label(number) {
          style = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #f6bd60;"
        },
        new Label(text) {
          wrapText = true
          style = "-fx-font-size: 15px; -fx-text-fill: #d9e2f2;"
        }
      )
    }

  private def difficultyButton(label: String, difficulty: Difficulty): RadioButton =
    new RadioButton(label) {
      toggleGroup = difficultyGroup
      style = "-fx-text-fill: #d9e2f2; -fx-font-size: 15px;"
      onAction = _ => selectedDifficulty = difficulty
    }

  private var selectedDifficulty: Difficulty = Difficulty.Medium

  private def heading(text: String): Label =
    new Label(text) {
      style = "-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;"
      wrapText = true
    }

  private def secondaryText(text: String): Label =
    new Label(text) {
      style = "-fx-font-size: 15px; -fx-text-fill: #aab8cf;"
      wrapText = true
    }

  private def primaryButton(text: String)(action: => Unit): Button =
    new Button(text) {
      minWidth = 190
      minHeight = 46
      style = "-fx-background-color: #f6bd60; -fx-text-fill: #172033; -fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 10;"
      onAction = _ => action
    }

  private def secondaryButton(text: String)(action: => Unit): Button =
    new Button(text) {
      minWidth = 130
      minHeight = 42
      style = "-fx-background-color: #334155; -fx-text-fill: #f8fafc; -fx-font-size: 14px; -fx-background-radius: 9;"
      onAction = _ => action
    }

  private def submit(input: GameInput): Unit =
    gameController.handleInput(input) match {
      case Success(_) => ()
      case Failure(error) =>
        showError(Option(error.getMessage).getOrElse(error.toString))
    }

  private def showError(message: String): Unit =
    new Alert(Alert.AlertType.Warning) {
      title = "Hangman"
      headerText = "Unable to continue"
      contentText = message
    }.showAndWait()

  private val inputStyle =
    "-fx-background-color: #26364d; -fx-text-fill: #f8fafc; -fx-prompt-text-fill: #91a4c1; -fx-font-size: 15px; -fx-background-radius: 8; -fx-padding: 12;"

  private val cardStyle =
    "-fx-background-color: #1b2638; -fx-background-radius: 14;"

  private val keyStyle =
    "-fx-background-color: #334155; -fx-text-fill: #f8fafc; -fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 8;"

  private val disabledKeyStyle =
    "-fx-background-color: #1f2937; -fx-text-fill: #65748b; -fx-font-size: 15px; -fx-font-weight: bold; -fx-background-radius: 8;"
}
