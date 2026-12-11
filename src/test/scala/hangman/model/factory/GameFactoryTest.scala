package hangman.model.factory

import hangman.model.difficulty.{Difficulty, EasyWordStrategy, HardWordStrategy, MediumWordStrategy}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GameFactoryTest extends AnyWordSpec with Matchers {
  "GameFactory" should {
    "create easy configuration" in {
      val config = GameFactory.create(Difficulty.Easy)
      config.wordStrategy shouldBe a[EasyWordStrategy]
      config.attemptLimit shouldBe 8
    }

    "create medium configuration" in {
      val config = GameFactory.create(Difficulty.Medium)
      config.wordStrategy shouldBe a[MediumWordStrategy]
      config.attemptLimit shouldBe 6
    }

    "create hard configuration" in {
      val config = GameFactory.create(Difficulty.Hard)
      config.wordStrategy shouldBe a[HardWordStrategy]
      config.attemptLimit shouldBe 4
    }
  }
}
