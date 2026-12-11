package hangman.controller.game

import hangman.model.difficulty.Difficulty
import hangman.model.HangmanModel
import hangman.model.scoreboard.{ScoreManager, Scoreboard}
import hangman.model.user.User
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class StandardGameTemplateTest extends AnyWordSpec with Matchers {
  "StandardGameTemplate" should {
    "initialise one standard game with the selected difficulty" in {
      val model = new HangmanModel
      val scoreboard = new Scoreboard
      val template = new StandardGameTemplate(
        model,
        User("Ada"),
        Difficulty.Hard,
        scoreboard,
        new ScoreManager(scoreboard)
      )

      template.execute()

      template.currentConfiguration.map(_.difficulty) shouldBe Some(Difficulty.Hard)
      model.currentState.maxAttempts shouldBe Difficulty.Hard.attemptLimit
      model.currentState.isPlaying shouldBe true
    }

    "calculate and record points after a won round" in {
      val model = new HangmanModel
      val scoreboard = new Scoreboard
      val template = new StandardGameTemplate(
        model,
        User("Ada"),
        Difficulty.Hard,
        scoreboard,
        new ScoreManager(scoreboard)
      )

      template.execute()
      val word = model.currentState.word
      word.distinct.foreach(model.guess)
      val points = template.finishRound()

      points shouldBe model.currentState.attemptsLeft * Difficulty.Hard.scoreMultiplier
      scoreboard.top().head.user.displayName shouldBe "Ada"
    }

    "calculate zero points after a lost round" in {
      val model = new HangmanModel
      val scoreboard = new Scoreboard
      val template = new StandardGameTemplate(
        model,
        User("Ada"),
        Difficulty.Hard,
        scoreboard,
        new ScoreManager(scoreboard)
      )

      template.execute()
      model.guess('z')

      val points = template.finishRound()
      points shouldBe 0
      scoreboard.top() shouldBe empty
    }

    "reject finishing before initialisation" in {
      val model = new HangmanModel
      val template = new StandardGameTemplate(
        model,
        User("Ada"),
        Difficulty.Easy,
        new Scoreboard,
        new ScoreManager(new Scoreboard)
      )

      val error = the[IllegalStateException] thrownBy template.finishRound()
      error.getMessage shouldBe "The game must be initialised before finishing."
    }

    "reject play after the game is already finished" in {
      val model = new HangmanModel
      val template = new ExposedStandardGameTemplate(
        model,
        User("Ada"),
        Difficulty.Easy,
        new Scoreboard,
        new ScoreManager(new Scoreboard)
      )

      val config = template.initialiseForTest(Difficulty.Easy)
      model.currentState.word.distinct.foreach(model.guess)

      val error = the[IllegalStateException] thrownBy template.playForTest(config)
      error.getMessage should include("after it is initialised")
    }
  }

  private class ExposedStandardGameTemplate(
      model: HangmanModel,
      user: User,
      difficulty: Difficulty,
      scoreboard: Scoreboard,
      scoreManager: ScoreManager
  ) extends StandardGameTemplate(model, user, difficulty, scoreboard, scoreManager) {
    def initialiseForTest(selected: Difficulty) = initialiseGame(selected)
    def playForTest(config: hangman.model.factory.GameConfiguration) = play(config)
  }
}
