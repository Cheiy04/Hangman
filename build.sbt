ThisBuild / scalaVersion := "3.5.2"
ThisBuild / scalacOptions ++= Seq("-encoding", "UTF-8")

lazy val root = (project in file("."))
  .settings(
    name := "Hangman",
    libraryDependencies ++= Seq(
      "org.scalatest" %% "scalatest" % "3.2.20" % Test,
      "org.scalafx" %% "scalafx" % "27.0.0-R39",
      "org.scalamock" %% "scalamock" % "7.6.3" % Test
    ),
    Compile / mainClass := Some("hangman.controller.Hangman")
  )
