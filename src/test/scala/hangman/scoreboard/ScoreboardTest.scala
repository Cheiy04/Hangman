package hangman.scoreboard

import hangman.difficulty.Difficulty
import hangman.model.{GameEvent, GameState, GameUpdate}
import hangman.user.User
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ScoreboardTest extends AnyWordSpec with Matchers {
  "Scoreboard" should {
    "rank entries by highest score" in {
      val scoreboard = new Scoreboard
      scoreboard.add(ScoreEntry(User("Ada"), 10, Difficulty.Easy))
      scoreboard.add(ScoreEntry(User("Grace"), 20, Difficulty.Hard))

      scoreboard.top().head.user.displayName shouldBe "Grace"
    }

    "return scores for one user" in {
      val scoreboard = new Scoreboard
      scoreboard.add(ScoreEntry(User("Ada"), 10, Difficulty.Easy))
      scoreboard.add(ScoreEntry(User("Grace"), 20, Difficulty.Hard))

      scoreboard.forUser("Ada").map(_.score) shouldBe Vector(10)
    }

    "reject a negative result limit" in {
      val scoreboard = new Scoreboard
      val error = the[IllegalArgumentException] thrownBy scoreboard.top(-1)
      error.getMessage should include("Scoreboard limit cannot be negative.")
      scoreboard.top(0) shouldBe empty
    }
  }

  "ScoreManager" should {
    "add a score when an observed game is won" in {
      val scoreboard = new Scoreboard
      val manager = new ScoreManager(scoreboard)
      manager.startRound(User("Ada"), Difficulty.Hard)

      manager.update(GameUpdate(
        GameState("cat", Set('c', 'a', 't'), 3, 4),
        Some(GameEvent.Won)
      ))

      scoreboard.top().head.score shouldBe 9
    }
  }
}
