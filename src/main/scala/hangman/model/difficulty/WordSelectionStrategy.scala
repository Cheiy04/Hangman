package hangman.model.difficulty

import scala.util.Random

trait WordSelectionStrategy {
  def selectWord(): String
}

class EasyWordStrategy(random: Random = Random) extends WordSelectionStrategy {
  private val words = Vector("cat", "sun", "book", "tree", "moon")
  override def selectWord(): String = words(random.nextInt(words.length))
}

class MediumWordStrategy(random: Random = Random) extends WordSelectionStrategy {
  private val words = Vector("hangman", "computer", "holiday", "garden", "library")
  override def selectWord(): String = words(random.nextInt(words.length))
}

class HardWordStrategy(random: Random = Random) extends WordSelectionStrategy {
  private val words = Vector("architecture", "polymorphism", "development", "asynchronous", "encyclopedia")
  override def selectWord(): String = words(random.nextInt(words.length))
}
