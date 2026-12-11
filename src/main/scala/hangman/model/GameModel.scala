package hangman.model

import hangman.model.observer.Observable
import hangman.model.state.GamePhase

trait GameModel extends Observable[GameUpdate] {
  def currentState: GameState
  def startGame(word: String, maxGuesses: Int): GameState
  def guess(letter: Char): GameState
  def invalidInput(): Unit
  def quit(): Unit
  def currentPhase: GamePhase
  def snapshot: Option[GameSnapshot]
  def restore(snapshot: GameSnapshot): Unit
}
