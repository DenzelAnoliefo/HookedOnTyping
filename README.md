# HookedOnTyping

A fishing typing game for kids, made by Group 6 for CS2212 at Western University (Fall 2026). Type words to catch fish, earn coins, upgrade equipment, and progress through fishing stages. Parents and teachers can manage accounts and review typing statistics.

## Requirements

- JDK 23 or newer (a JDK includes the Java compiler).
- Apache Maven 3.9 or newer.
- JavaFX 23.0.1 for the desktop interface.
- Gson 2.11.0 for JSON save files.
- JUnit Jupiter 5.11.4 for tests.

Maven downloads the libraries automatically on the first build, which requires internet access. Gameplay uses local files and does not require an internet connection. The delivery target is Windows 11.

## Windows setup and build

1. Install a Windows JDK version 23 or newer, for example from [Eclipse Temurin](https://adoptium.net/temurin/releases/). Choose the package matching your computer's processor.
2. Download the binary ZIP for Maven 3.9 or newer from [Apache Maven](https://maven.apache.org/download.cgi) and extract it, for example under `C:\Tools`.
3. In Windows, search for **Edit the system environment variables**, open **Environment Variables**, and set `JAVA_HOME` to the JDK installation folder (not its `bin` folder). Add `%JAVA_HOME%\bin` and the extracted Maven folder's `bin` directory to your user `Path`.
4. Open a new PowerShell window and check the installations:

   ```powershell
   java -version
   javac -version
   mvn -version
   ```

   Java and the Java version reported by Maven must be 23 or newer.
5. Extract the project ZIP into a writable folder. In PowerShell, enter that folder, replacing the example path below with your own:

   ```powershell
   cd "C:\Projects\HookedOnTyping"
   ```

   This folder must contain `pom.xml`.
6. Compile the application and run its tests:

   ```powershell
   mvn clean package
   ```

   Wait for `BUILD SUCCESS`. Compiled classes and resources are in `target/classes`.

## Run the game with Maven

From the project folder:

```powershell
mvn javafx:run
```

## Run the compiled game on Windows

The current build does not produce a standalone executable JAR. Use the compiled classes with their runtime libraries instead.

After building on Windows, copy the runtime libraries into the output folder:

```powershell
mvn dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/lib
```

From the project folder, launch the compiled game without recompiling:

```powershell
java -cp "target/classes;target/lib/*" hookedontyping.ui.Launcher
```

For a compiled Windows delivery, include both `target/classes` and `target/lib`, preserving those paths. The recipient needs the JDK but does not need Maven to use this launch command when both folders are supplied. Prepare these libraries on Windows: JavaFX includes platform-specific files, so libraries copied on a Mac are not a substitute for a Windows runtime package.

## Accounts and parental PIN

The parental PIN is **2212**. It is required for **Create Account**, **Forgot Password**, and **Parent/Teacher Controls**. It is the same on every computer and cannot be changed in the game.

On a fresh installation, choose **Create Account**, enter the PIN, and create a username and password. Then log in with that account. For a local test, you can create username `DemoPlayer` with password `Fishing123`; these are suggested credentials, not a preinstalled account. The default password rule requires at least four characters without spaces.

Open **Parent/Teacher Controls** from the Main Menu and enter **2212** to view player progress and statistics, reset statistics or high scores, and manage the password rule. These controls are part of the same application; no separate installation is needed. Use **Forgot Password** to reset a player's password after entering the PIN.

## How to play

1. Log in, then choose **Start New Game** to start the last-played stage from its beginning, or **Select Stage** to choose an unlocked stage.
2. Use the **Up** and **Down** arrow keys to move the fishing line. Type the displayed words to catch fish before they escape. Correctly typed letters change colour.
3. Watch your score, lives, time, and words per minute at the top of the screen.
4. Press **1** for Double Points or **2** for Freeze Water when the corresponding power-up is available.
5. After a stage, use the results screen to retry, return, or continue when offered. Use **Quit** to leave a stage early.
6. Spend earned coins in the **Shop** on rod and bait upgrades. Open the **Fish Collection Book** to view your catches, and **High Scores** to view the shared rankings.
7. Open **Instructions** for illustrated help. Buttons can be selected with the mouse or keyboard using Tab and Enter; labelled shortcuts are available on screens.

## Saved data

Run the game from the project folder so saved data stays in its `data` subfolder. Accounts, progress, statistics, and shared scores are stored in `data/game-data.json`. The game also keeps a backup and preserves damaged saves in `data/recovery` when possible.

To start fresh, close the game and move the entire `data` folder somewhere safe before restarting. This removes all existing accounts and progress from the active game, so keep the moved folder if you want to restore them later.

This checkout does not include a prepared example save. A sample player save with statistics and its actual login details still needs to be included in the final delivery. Creating `DemoPlayer` manually does not replace that submission requirement.

## Tests and Javadoc

Run the active JUnit tests:

```powershell
mvn test
```

Tests in `old-tests-for-reference` are reference files and are not part of the active test suite.

Generate the HTML API documentation:

```powershell
mvn javadoc:javadoc
```

The output is normally in `target/reports/apidocs` (some plugin versions use `target/site/apidocs`). Open the generated `index.html` in a browser. Include the generated documentation in the delivery ZIP or a separate Javadoc ZIP.

## Troubleshooting

- **Java or Maven is not recognised:** check `JAVA_HOME` and `Path`, then open a new terminal.
- **Java release 23 is not supported:** use `mvn -version` to check which JDK Maven is using.
- **Libraries cannot download:** check your internet connection and rerun the build.
- **JavaFX or class-loading errors:** use the full classpath command above and Windows runtime libraries for a Windows machine.
- **Saving fails:** run from a writable extracted project folder, not inside the ZIP or a protected system folder.

## Where things are

- `src/main/java/hookedontyping/model`: game logic and saving.
- `src/main/java/hookedontyping/ui`: JavaFX screens.
- `src/main/resources`: word lists, styles, and bundled images.
- `src/main/resources/hookedontyping/ui/app.css`: screen colours and fonts.
- `src/test/java`: active JUnit tests.
- `pom.xml`: build settings and library versions.
