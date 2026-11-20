package hangman.view

import hangman.common.GameInput
import hangman.difficulty.Difficulty
import hangman.scoreboard.ScoreEntry

import hangman.model.{GameEvent, GameState, GameUpdate}
import hangman.observer.Observer
import scala.io.StdIn

class ConsoleUI(
    onInput: GameInput => Boolean,
    scoreProvider: () => Vector[ScoreEntry] = () => Vector.empty
) extends Observer[GameUpdate] {
  private var lastEvent: Option[GameEvent] = None
  private val hangmanStages: Vector[String] = Vector(
    """
#      |-------
#      |
#      |
#      |
#      |-------
      """.stripMargin('#'),
    """
#      |-------
#      |    O
#      |
#      |
#      |-------
      """.stripMargin('#'),
    """
#      |-------
#      |    O
#      |    |
#      |
#      |-------
      """.stripMargin('#'),
    """
#      |-------
#      |    O
#      |   /|
#      |
#      |-------
      """.stripMargin('#'),
    """
#      |-------
#      |    O
#      |   /|\
#      |
#      |-------
      """.stripMargin('#'),
    """
#      |-------
#      |    O
#      |   /|\
#      |   /
#      |-------
      """.stripMargin('#'),
    """
#      |-------
#      |    O
#      |   /|\
#      |   / \
#      |-------
      """.stripMargin('#')
  )

  def startInput(): Unit =
    while (onInput(readInput())) {}

  def startSession(): Unit = {
    print("Enter your name: ")
    val name = Option(StdIn.readLine()).fold("Player")(_.trim)
    print("Choose difficulty (easy, medium, hard): ")
    val difficulty = parseDifficulty(Option(StdIn.readLine()).fold("medium")(_.trim))

    if name.equalsIgnoreCase("quit") then
      onInput(GameInput.Quit)
    else
      onInput(GameInput.Start(name, difficulty))
      var sessionActive = true
      while sessionActive do
        startInput()
        if shouldPromptForContinue(lastEvent) then
          print("Continue with another word? (yes/no): ")
          val answer = Option(StdIn.readLine()).fold("no")(_.trim.toLowerCase)
          if isContinueAnswer(answer) then
            onInput(GameInput.Continue)
          else
            onInput(GameInput.Quit)
            sessionActive = false
        else
          sessionActive = false
      showScoreboard()
  }

  private def readInput(): GameInput = {
    print("Enter a letter: ")
    val input = Option(StdIn.readLine()).fold("quit")(_.trim.toLowerCase)

    if (input == "quit") {
      GameInput.Quit
    } else if (input.length == 1 && input.head.isLetter) {
      GameInput.Guess(input.head)
    } else {
      GameInput.Invalid
    }
  }

  private def parseDifficulty(input: String): Difficulty =
    input.toLowerCase match {
      case "easy" => Difficulty.Easy
      case "hard" => Difficulty.Hard
      case _ => Difficulty.Medium
    }

  private[view] def isContinueAnswer(answer: String): Boolean =
    answer == "yes" || answer == "y"

  private[view] def shouldPromptForContinue(event: Option[GameEvent]): Boolean =
    event.contains(GameEvent.Won)

  private def showScoreboard(): Unit =
    val entries = scoreProvider()
    if entries.nonEmpty then
      println("Scoreboard:")
      ScoreboardView.show(entries)

  def hangmanDrawing(state: GameState): String = {
    val wrongGuesses = state.maxAttempts - state.attemptsLeft
    val index = wrongGuesses.max(0).min(hangmanStages.length - 1)
    hangmanStages(index)
  }

  private def showState(state: GameState): Unit = {
    println(hangmanDrawing(state))
    println(s"Word: ${state.maskedWord}")
    println(s"Guessed letters: ${state.guessedWords.mkString(", ")}")
    println(s"Attempts left: ${state.attemptsLeft}")
  }

  override def update(update: GameUpdate): Unit = {
    lastEvent = update.event
    showState(update.state)
    update.event.foreach(event => println(messageFor(event, update.state)))
  }

  private def messageFor(event: GameEvent, state: GameState): String =
    event match {
      case GameEvent.GameStarted =>
        "Welcome to Hangman!\nGuess one letter at a time. Type 'quit' to exit."
      case GameEvent.InvalidInput =>
        "Please enter a valid letter."
      case GameEvent.Won =>
        s"You won! The word was '${state.word}'."
      case GameEvent.GameOver =>
        s"Game over! The word was '${state.word}'."
      case GameEvent.Quit =>
        "Game ended by player."
    }
}
