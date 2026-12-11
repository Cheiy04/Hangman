package hangman.model.state

import hangman.model.GameState
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GamePhaseTest extends AnyWordSpec with Matchers {
  "Game phases" should {
    "expose stable phase names" in {
      NotStartedState.name shouldBe "NotStarted"
      PlayingState.name shouldBe "Playing"
      WonState.name shouldBe "Won"
      LostState.name shouldBe "Lost"
      QuitState.name shouldBe "Quit"
      NotStartedState.isPlaying shouldBe false
      PlayingState.isPlaying shouldBe true
      WonState.isPlaying shouldBe false
      LostState.isPlaying shouldBe false
      QuitState.isPlaying shouldBe false
    }

    "start in the playing phase" in {
      val (phase, state) = NotStartedState.start("cat", 6)
      phase shouldBe PlayingState
      state.isPlaying shouldBe true
    }

    "move to won after the final correct guess" in {
      val state = GameState("cat", Set('c', 'a'), 6, 6)
      val (phase, next, event) = PlayingState.guess(state, 't')
      phase shouldBe WonState
      next.isWon shouldBe true
      event shouldBe defined
    }

    "move to lost after the final wrong guess" in {
      val state = GameState("cat", Set.empty, 1, 6)
      val (phase, next, event) = PlayingState.guess(state, 'z')
      phase shouldBe LostState
      next.isGameOver shouldBe true
      event shouldBe defined
    }

    "move to quit" in {
      val (phase, event) = PlayingState.quit(GameState("cat", Set.empty, 6, 6))
      phase shouldBe QuitState
      event shouldBe defined
    }

    "keep the playing phase for an unchanged guess" in {
      val state = GameState("cat", Set('c'), 6, 6)
      val (phase, next, event) = PlayingState.guess(state, 'C')
      phase shouldBe PlayingState
      next shouldBe state
      event shouldBe None
    }

    "reject actions that are not valid outside the playing phase" in {
      val state = GameState("cat", Set('c', 'a', 't'), 6, 6)
      WonState.guess(state, 'x') shouldBe ((WonState, state, None))
      LostState.guess(state, 'x') shouldBe ((LostState, state, None))
      QuitState.guess(state, 'x') shouldBe ((QuitState, state, None))
      NotStartedState.guess(state, 'x') shouldBe ((NotStartedState, state, None))
    }

    "restart and quit terminal phases explicitly" in {
      val state = GameState("cat", Set.empty, 6, 6)
      WonState.start("dog", 4)._1 shouldBe PlayingState
      LostState.start("dog", 4)._1 shouldBe PlayingState
      QuitState.start("dog", 4)._1 shouldBe PlayingState
      NotStartedState.quit(state)._1 shouldBe QuitState
      WonState.quit(state)._1 shouldBe QuitState
      LostState.quit(state)._1 shouldBe QuitState
      QuitState.quit(state)._1 shouldBe QuitState
    }
  }
}
