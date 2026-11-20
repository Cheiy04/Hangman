package hangman.view

import hangman.scoreboard.ScoreEntry

object ScoreboardView {
  def show(entries: Vector[ScoreEntry]): Unit =
    entries.foreach(entry =>
      println(s"${entry.user.displayName}: ${entry.score} (${entry.difficulty})")
    )
}
