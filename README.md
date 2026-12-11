[![Coverage Status](https://coveralls.io/repos/github/Cheiy04/Hangman/badge.svg?branch=Adrian)](https://coveralls.io/github/Cheiy04/Hangman?branch=Adrian)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=Cheiy04_Hangman&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=Cheiy04_Hangman)

This is the Repo for the Hangman-Game Project for our Software Engineering class 3rd semester. Project is by Ei Phu Eain and Adrian Chege.

## Gameplay

The default application starts the ScalaFX interface and console TUI together. Both are observers of
the same controller and model: guesses and game-state changes made in either interface are reflected
in the other. The GUI includes a welcome page, instructions, player setup, a keyboard-driven game
screen, and the top scores.

Start both interfaces with `sbt run`. To use only the console interface, run `sbt "run --console"`.

- `Easy`: 8 attempts and a 1x score multiplier.
- `Medium`: 6 attempts and a 2x score multiplier.
- `Hard`: 4 attempts and a 3x score multiplier.
- After a win, the player can continue with another word at the same difficulty.
- Use Undo during a round to undo the most recent changed guess; repeated guesses are not added to undo history.
- Score entries are ranked by score; the GUI shows the top scores during play, while the console displays them when the session ends.

## Architecture

The application separates the three MVC packages: `hangman.model`, `hangman.view`, and
`hangman.controller`. The view depends on controller-facing inputs and view-update DTOs only;
it does not import model classes. The controller translates model updates into view updates and
forwards UI inputs to the model. The model remains observable, with the controller as its observer.

Supporting packages live inside their MVC layer (for example `model.difficulty`,
`model.scoreboard`, and `model.state`). Game-session orchestration, including the
Template Method implementation, lives under `controller.game`; it coordinates domain
services rather than representing game state. The project also uses:

- Strategy: difficulty-specific word-selection classes.
- Factory: creation of the attempt limit, multiplier, and word strategy for a difficulty.
- State: `NotStarted`, `Playing`, `Won`, `Lost`, and `Quit` lifecycle states.
- Template Method: a reusable standard-game setup and execution sequence.
- User: player identity and an in-memory repository.
- Scoreboard: score entries, score ranking, and score updates forwarded by the controller.
- Command: guess commands capture model snapshots and support undo through controller history.
- Error handling: controller actions return `Try`, while optional game snapshots and undo history use `Option`.
