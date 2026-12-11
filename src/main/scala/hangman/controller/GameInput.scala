package hangman.controller

enum Difficulty {
  case Easy
  case Medium
  case Hard
}

enum GameInput {
  case Start(userName: String, difficulty: Difficulty)
  case Guess(letter: Char)
  case Undo
  case Continue
  case Quit
  case Invalid
}