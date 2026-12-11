package hangman.controller.command

import hangman.model.{GameModel, GameSnapshot}

import scala.util.Try

final class GuessCommand(model: GameModel, letter: Char) extends GameCommand {
  private var previousState: Option[GameSnapshot] = None

  override def execute(): Try[Boolean] =
    Try {
      val snapshot = model.snapshot.get
      val nextState = model.guess(letter)
      if nextState != snapshot.state then previousState = Some(snapshot)
      nextState.isPlaying
    }
    

  override def undo(): Try[Unit] =
    previousState match {
      case Some(snapshot) =>
        Try(model.restore(snapshot)).map { _ => previousState = None }
      case None =>
        scala.util.Failure(new IllegalStateException("This guess cannot be undone."))
    }

  override def canUndo: Boolean = previousState.nonEmpty
}
