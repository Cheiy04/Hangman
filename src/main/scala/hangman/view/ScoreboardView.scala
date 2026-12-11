package hangman.view

import hangman.controller.ScoreViewEntry

object ScoreboardView {
  def show(entries: Vector[ScoreViewEntry]): Unit =
    entries.foreach(entry =>
      println(s"${entry.playerName}: ${entry.score} (${entry.difficulty})")
    )
}
