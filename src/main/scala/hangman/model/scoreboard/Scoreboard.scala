package hangman.model.scoreboard

import scala.collection.mutable

class Scoreboard {
  private val entries: mutable.ArrayBuffer[ScoreEntry] = mutable.ArrayBuffer.empty

  def add(entry: ScoreEntry): Unit =
    entries.append(entry)

  def remove(entry: ScoreEntry): Boolean =
    val index = entries.lastIndexOf(entry)
    if index < 0 then false
    else {
      entries.remove(index)
      true
    }

  def top(limit: Int = 10): Vector[ScoreEntry] =
    require(limit >= 0, "Scoreboard limit cannot be negative.")
    entries.sortBy(entry => -entry.score).take(limit).toVector

  def forUser(userName: String): Vector[ScoreEntry] =
    entries.filter(_.user.displayName == userName).sortBy(entry => -entry.score).toVector
}
