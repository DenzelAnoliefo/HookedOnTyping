# HookedOnTyping

A fishing typing game for kids, made by Group 6 for CS2212 at Western University (Fall 2026).

## What you need

- Java 23 or newer (JDK)
- Maven 3.9 or newer. JavaFX and Gson download automatically the first time you build.

## Run the game

From the project folder (the one with `pom.xml`):

```
mvn javafx:run
```

Saved data goes in the `data` folder inside the project folder. Delete that folder to start fresh.

## Parental PIN

The parental PIN is **2212**. The game asks for it when you open Create Account, Forgot Password or Parent/Teacher Controls. It's the same on every computer and can't be changed in the game.

## Run the tests

```
mvn test
```

## Where things are

- `src/main/java/hookedontyping/model`: game logic and saving (no JavaFX code)
- `src/main/java/hookedontyping/ui`: the screens. New screens extend `BaseScreen`; see its Javadoc for an example.
- `src/main/resources/hookedontyping/ui/app.css`: colours and fonts for every screen
