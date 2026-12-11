package hangman.controller

import hangman.model.GameState

enum GameViewEvent {
  case GameStarted
  case InvalidInput
  case Won
  case GameOver
  case Quit
  case Undo
  case NothingToUndo
}

case class GameViewState(
    word: String,
    maskedWord: String,
    guessedLetters: Set[Char],
    attemptsLeft: Int,
    maxAttempts: Int
)

case class GameViewUpdate(state: GameViewState, event: Option[GameViewEvent] = None)

case class ScoreViewEntry(playerName: String, score: Int, difficulty: String)

trait UiObserver {
  def update(update: GameViewUpdate): Unit
}

object GameViewState {
  def from(state: GameState): GameViewState =
    GameViewState(
      state.word,
      state.maskedWord,
      state.guessedWords,
      state.attemptsLeft,
      state.maxAttempts
    )
}
