package hangman.model.factory

import hangman.model.difficulty.{Difficulty, EasyWordStrategy, HardWordStrategy, MediumWordStrategy, WordSelectionStrategy}

case class GameConfiguration(
    difficulty: Difficulty,
    wordStrategy: WordSelectionStrategy,
    attemptLimit: Int,
    scoreMultiplier: Int
)

trait GameFactory {
  def create(difficulty: Difficulty): GameConfiguration
}

object GameFactory extends GameFactory {
  override def create(difficulty: Difficulty): GameConfiguration =
    difficulty match {
      case Difficulty.Easy =>
        GameConfiguration(difficulty, new EasyWordStrategy, Difficulty.Easy.attemptLimit, Difficulty.Easy.scoreMultiplier)
      case Difficulty.Medium =>
        GameConfiguration(difficulty, new MediumWordStrategy, Difficulty.Medium.attemptLimit, Difficulty.Medium.scoreMultiplier)
      case Difficulty.Hard =>
        GameConfiguration(difficulty, new HardWordStrategy, Difficulty.Hard.attemptLimit, Difficulty.Hard.scoreMultiplier)
    }
}
