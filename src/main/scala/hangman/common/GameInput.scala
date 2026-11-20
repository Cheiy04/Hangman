package hangman.common

import hangman.difficulty.Difficulty

enum GameInput {
  case Start(userName: String, difficulty: Difficulty)
  case Guess(letter: Char)
  case Continue
  case Quit
  case Invalid
}