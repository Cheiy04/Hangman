package hangman.model.difficulty

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import scala.util.Random

class DifficultyTest extends AnyWordSpec with Matchers {
  "Difficulty strategies" should {
    "select exact easy, medium and hard word categories" in {
      val easyWords = (0 until 100).map(seed =>
        new EasyWordStrategy(new Random(seed)).selectWord()
      ).toSet
      val mediumWords = (0 until 100).map(seed =>
        new MediumWordStrategy(new Random(seed)).selectWord()
      ).toSet
      val hardWords = (0 until 100).map(seed =>
        new HardWordStrategy(new Random(seed)).selectWord()
      ).toSet

      easyWords shouldBe Set("cat", "sun", "book", "tree", "moon")
      mediumWords shouldBe Set("hangman", "computer", "holiday", "garden", "library")
      hardWords shouldBe Set("architecture", "polymorphism", "development", "asynchronous", "encyclopedia")
    }

    "select only easy words" in {
      val strategy = new EasyWordStrategy(new Random(1))
      Vector.fill(20)(strategy.selectWord()).forall(_.length <= 5) shouldBe true
    }

    "select only medium words" in {
      val strategy = new MediumWordStrategy(new Random(1))
      Vector.fill(20)(strategy.selectWord()).forall(word => word.length > 5 && word.length <= 8) shouldBe true
    }

    "select hard words" in {
      val strategy = new HardWordStrategy(new Random(1))
      Vector.fill(20)(strategy.selectWord()).forall(_.length >= 11) shouldBe true
    }

    "provide difficulty-specific attempt limits" in {
      Difficulty.Easy.attemptLimit should be > Difficulty.Medium.attemptLimit
      Difficulty.Medium.attemptLimit should be > Difficulty.Hard.attemptLimit
    }
  }
}
