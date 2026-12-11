package hangman.view

import hangman.controller.ScoreViewEntry
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets

class ScoreboardViewTest extends AnyWordSpec with Matchers {
  "ScoreboardView" should {
    "render ranked score entries" in {
      val output = new ByteArrayOutputStream
      Console.withOut(output) {
        ScoreboardView.show(Vector(
          ScoreViewEntry("Ada", 12, "Hard")
        ))
      }

      output.toString(StandardCharsets.UTF_8) should include("Ada: 12 (Hard)")
    }
  }
}
