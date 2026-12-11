package hangman.controller

import hangman.model.HangmanModel
import hangman.view.ConsoleUI
import hangman.view.ScalaFX.HangmanGUI

object Hangman {
  def main(args: Array[String]): Unit = {
    val consoleOnly = args.contains("--console") || args.exists(argument => !argument.startsWith("--"))
    val word = args.find(argument => !argument.startsWith("--")).getOrElse("hangman")
    val model = new HangmanModel
    val controller = new Controller(model, word)

    if consoleOnly then {
      val consoleUI = new ConsoleUI(
        input =>
          controller.handleInput(input).fold(
            error => {
              println(s"Unable to process input: ${error.getMessage}")
              false
            },
            identity
          ),
        () => controller.topScores()
      )
      controller.addObserver(consoleUI)
      consoleUI.startSession()
    } else {
      val consoleUI = new ConsoleUI(
        HangmanGUI.handleConsoleInput,
        () => controller.topScores()
      )
      controller.addObserver(consoleUI)
      HangmanGUI.launch(controller, Some(consoleUI), args.filterNot(_ == "--console"))
    }
  }
}
