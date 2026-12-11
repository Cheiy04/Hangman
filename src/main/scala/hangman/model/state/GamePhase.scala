package hangman.model.state

import hangman.model.{GameEvent, GameState}

trait GamePhase {
  def name: String
  def isPlaying: Boolean = false
  def start(word: String, attempts: Int): (GamePhase, GameState)
  def guess(state: GameState, letter: Char): (GamePhase, GameState, Option[GameEvent])
  def quit(state: GameState): (GamePhase, Option[GameEvent])
}

object NotStartedState extends GamePhase {
  override def name: String = "NotStarted"

  override def start(word: String, attempts: Int): (GamePhase, GameState) =
    (PlayingState, GameState(word, Set.empty, attempts, attempts))

  override def guess(state: GameState, letter: Char): (GamePhase, GameState, Option[GameEvent]) =
    (this, state, None)

  override def quit(state: GameState): (GamePhase, Option[GameEvent]) =
    (QuitState, None)
}

object PlayingState extends GamePhase {
  override def name: String = "Playing"
  override def isPlaying: Boolean = true

  override def start(word: String, attempts: Int): (GamePhase, GameState) =
    (this, GameState(word, Set.empty, attempts, attempts))

  override def guess(state: GameState, letter: Char): (GamePhase, GameState, Option[GameEvent]) = {
    val next = state.guess(letter)
    if next == state then
      (this, next, None)
    else if next.isWon then
      (WonState, next, Some(GameEvent.Won))
    else if next.isGameOver then
      (LostState, next, Some(GameEvent.GameOver))
    else
      (this, next, None)
  }

  override def quit(state: GameState): (GamePhase, Option[GameEvent]) =
    (QuitState, Some(GameEvent.Quit))
}

object WonState extends GamePhase {
  override def name: String = "Won"
  override def start(word: String, attempts: Int): (GamePhase, GameState) =
    (PlayingState, GameState(word, Set.empty, attempts, attempts))
  override def guess(state: GameState, letter: Char): (GamePhase, GameState, Option[GameEvent]) =
    (this, state, None)
  override def quit(state: GameState): (GamePhase, Option[GameEvent]) =
    (QuitState, Some(GameEvent.Quit))
}

object LostState extends GamePhase {
  override def name: String = "Lost"
  override def start(word: String, attempts: Int): (GamePhase, GameState) =
    (PlayingState, GameState(word, Set.empty, attempts, attempts))
  override def guess(state: GameState, letter: Char): (GamePhase, GameState, Option[GameEvent]) =
    (this, state, None)
  override def quit(state: GameState): (GamePhase, Option[GameEvent]) =
    (QuitState, Some(GameEvent.Quit))
}

object QuitState extends GamePhase {
  override def name: String = "Quit"
  override def start(word: String, attempts: Int): (GamePhase, GameState) =
    (PlayingState, GameState(word, Set.empty, attempts, attempts))
  override def guess(state: GameState, letter: Char): (GamePhase, GameState, Option[GameEvent]) =
    (this, state, None)
  override def quit(state: GameState): (GamePhase, Option[GameEvent]) =
    (this, Some(GameEvent.Quit))
}
