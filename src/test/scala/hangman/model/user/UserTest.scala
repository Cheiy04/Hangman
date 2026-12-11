package hangman.model.user

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class UserTest extends AnyWordSpec with Matchers {
  "User" should {
    "trim its display name" in {
      User("  Ada  ").displayName shouldBe "Ada"
    }

    "reject an empty name" in {
      val error = the[IllegalArgumentException] thrownBy User("   ")
      error.getMessage should include("User name cannot be empty.")
    }
  }

  "InMemoryUserRepository" should {
    "save and find users" in {
      val repository = new InMemoryUserRepository
      repository.save(User("Ada"))
      repository.find("Ada").map(_.displayName) shouldBe Some("Ada")
    }
  }
}
