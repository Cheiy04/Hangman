[![Coverage Status](https://coveralls.io/repos/github/Cheiy04/Hangman/badge.svg?branch=Adrian)](https://coveralls.io/github/Cheiy04/Hangman?branch=Adrian)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=Cheiy04_Hangman&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=Cheiy04_Hangman)

This is the Repo for the Hangman-Game Project for our Software Engineering class 3rd semester. Project is by Ei Phu Eain and Adrian Chege.

## Gameplay

The console asks for a player name and an Easy, Medium, or Hard difficulty before a game starts.

- `Easy`: 8 attempts and a 1x score multiplier.
- `Medium`: 6 attempts and a 2x score multiplier.
- `Hard`: 4 attempts and a 3x score multiplier.
- After a win, the player can continue with another word at the same difficulty.
- Score entries are ranked by score and displayed when the session ends.

## Architecture

The application keeps its MVC and Observer structure and adds:

- Strategy: difficulty-specific word-selection classes.
- Factory: creation of the attempt limit, multiplier, and word strategy for a difficulty.
- State: `NotStarted`, `Playing`, `Won`, `Lost`, and `Quit` lifecycle states.
- Template Method: a reusable standard-game setup and execution sequence.
- User: player identity and an in-memory repository.
- Scoreboard: score entries, score ranking, and Observer-based score updates.
