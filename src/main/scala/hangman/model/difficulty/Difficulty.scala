package hangman.model.difficulty

enum Difficulty(val attemptLimit: Int, val scoreMultiplier: Int) {
  case Easy extends Difficulty(8, 1)
  case Medium extends Difficulty(6, 2)
  case Hard extends Difficulty(4, 3)

  override def toString: String = productPrefix
}
