# Scare vs Laugh Touchdown

![Java](https://img.shields.io/badge/Java-17-orange) ![JavaFX](https://img.shields.io/badge/JavaFX-21-blue) ![Build](https://img.shields.io/badge/build-Maven-green) ![Tests](https://img.shields.io/badge/tests-JUnit%205-brightgreen)

A two-player board game written in Java with a JavaFX interface. You play a monster against a computer opponent. One of you is a Scarer and the other is a Laugher. You race across a 100-cell board and try to reach the last cell with enough energy.

It started as a group project for an Object-Oriented Programming course (CSEN 401) at the German University in Cairo. The game engine was built over two milestones, and the JavaFX interface was the third.

## Screenshots

These are real screenshots of the running game.

**Start screen**

![Start screen](docs/start-screen.png)

**Board in the middle of a game**

![Board](docs/board.png)

**Card popup**

![Card popup](docs/card-popup.png)

## How the game works

- The board has 100 cells laid out as a 10 x 10 snake (it turns around at the end of each row).
- Each turn you can use your power-up (it costs 500 energy), then roll the dice.
- You win by standing on cell 99 with at least 1000 energy.

| Cell | What it does |
|---|---|
| Door | Gives energy if the door has your role, takes it if not. Stationed monsters on your team get the same change. Each door works once. |
| Card | Draws a card from a shuffled deck. |
| Conveyor belt | Moves you forward. |
| Contaminated sock | Moves you back and costs 100 energy. |
| Monster cell | Same role as the monster there: you use your power-up for free. Different role: if you have more energy, the energy difference moves to that monster. |

| Monster | Movement | Energy | Power-up |
|---|---|---|---|
| Dasher | Moves 2x the dice roll | Normal | Moves 3x for 3 turns |
| Dynamo | Normal | Energy changes are doubled | Freezes the opponent for a turn |
| MultiTasker | Moves half the roll | +200 on every energy change | Moves at normal speed for 2 turns |
| Schemer | Normal | +10 on every energy change | Steals 10 energy from every other monster |

Cards: Swapper, Shield, Energy Steal, Start Over and Confusion.

## Interface

The GUI shows the board with all 100 cells, both monsters with their role, energy, position and status, the dice result, the card that was drawn, a turn log, and a win screen. Invalid actions open a popup and do not stop the game.

## How it is built

The code is split into the engine and the GUI. The engine has no JavaFX in it, so it can be tested alone.

```
game.engine      Game, Board, Constants, Role
game.engine.cells      Door, card, conveyor, sock and monster cells
game.engine.monsters   Monster and its four subclasses
game.engine.cards      The five card types
game.engine.dataloader Reads the CSV files
game.gui         JavaFX views and the controller (MVC style)
```

Game data is read from `cards.csv`, `cells.csv` and `monsters.csv` in the project root. The interface is made with code and CSS strings only. There are no image or sound files.

## How to run

You need JDK 17 or newer and Maven. Run it from the project root, because the CSV files are loaded by relative path.

```
mvn javafx:run
```

> Maven downloads JavaFX 21 the first time.

## How to test

```
mvn test
```

There are 20 JUnit 5 tests for the engine. They cover monster movement and passives, shields, energy limits, power-ups, turn switching, frozen turns and the win rule. GitHub Actions runs them on every push.

## My part

This was a group project and I worked on all parts of it, the engine and the GUI. For this repo I moved it to Maven, added the tests and CI, and fixed the bugs listed below.

The JavaFX GUI was written with a lot of help from Claude (an AI assistant).

## Changes after the course

- The dice number shown in the GUI was a separate random number, not the real roll. It now shows the real one.
- The card popup could fail when the deck ran out and was reshuffled. It now reads the card that was really drawn.
- A frozen player's turn did not pass to the other player. It does now.
- The "Not Enough Energy" popup showed the wrong required amount. It now shows 500.
- The start window can now be resized.
- The sample data uses original names instead of the ones from the course.

## Known limits

- Only one game mode: you against the computer. The computer just rolls, it has no strategy.
- Board state is stored in static fields, so only one game can run at a time.
- The GUI has no automated tests.
- The program must be started from the project root.
- The game window is 1280 x 980, so the bottom panel is cut off on a short screen.
