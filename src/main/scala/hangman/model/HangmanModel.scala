package hangman.model

import hangman.state.{GamePhase, NotStartedState}

class HangmanModel extends GameModel {
  private var state: Option[GameState] = None
  private var phase: GamePhase = NotStartedState

  def currentState: GameState =
    state.getOrElse(throw new IllegalStateException("The game has not been started."))

  def startGame(word: String, maxGuesses: Int = 6): GameState = {
    val (newPhase, newState) = phase.start(word, maxGuesses)
    phase = newPhase
    state = Some(newState)
    notifyObservers(GameUpdate(newState, Some(GameEvent.GameStarted)))
    newState
  }

  def guess(letter: Char): GameState = {
    val (newPhase, newState, event) = phase.guess(currentState, letter)
    phase = newPhase
    if newState != currentState then
      state = Some(newState)
      notifyObservers(GameUpdate(newState, event))
    newState
  }

  def invalidInput(): Unit =
    if phase.isPlaying then
      notifyObservers(GameUpdate(currentState, Some(GameEvent.InvalidInput)))

  def quit(): Unit = {
    val (newPhase, event) = phase.quit(currentState)
    phase = newPhase
    event.foreach(value => notifyObservers(GameUpdate(currentState, Some(value))))
  }

  def currentPhase: GamePhase = phase

}
