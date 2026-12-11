package hangman.model

import hangman.model.state.GamePhase

case class GameSnapshot(state: GameState, phase: GamePhase)
