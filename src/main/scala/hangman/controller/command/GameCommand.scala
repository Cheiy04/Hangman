package hangman.controller.command

import scala.util.Try

trait GameCommand {
  def execute(): Try[Boolean]
  def undo(): Try[Unit]
  def canUndo: Boolean
}
