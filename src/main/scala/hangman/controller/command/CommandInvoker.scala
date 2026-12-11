package hangman.controller.command

import scala.util.{Success, Try}

final class CommandInvoker {
  private var history: List[GameCommand] = Nil

  def execute(command: GameCommand): Try[Boolean] =
    command.execute().map { shouldContinue =>
      if command.canUndo then history = command :: history
      shouldContinue
    }

  def undo(): Try[Option[Unit]] =
    history.headOption match {
      case Some(command) =>
        command.undo().map { _ =>
          history = history.tail
          Some(())
        }
      case None =>
        Success(None)
    }

  def clear(): Unit =
    history = Nil
}
