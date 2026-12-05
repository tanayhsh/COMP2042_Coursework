# Snake Game – COMP2042 Coursework

## GitHub
https://github.com/tanayhsh/COMP2042_Coursework

## Compilation Instructions
### Requirements
- **JDK 21 or newer** (the project compiles with `release 21`; tested with JDK 25)
- No separate JavaFX install needed: JavaFX 25.0.1 and JUnit 5 are downloaded automatically by Maven
- Internet connection needed for first time, so Maven can download dependencies

### Run in IntelliJ IDEA
1. **File → Open** and select the project folder (the one containing `pom.xml`)
2. Wait for Maven to finish importing (progress bar at the bottom right)
3. Make sure the project SDK is JDK 21 or newer: **File → Project Structure → Project → SDK**
4. Run the game: open the **Maven** panel (on right side) → **Plugins → javafx → javafx:run**
    (or right click `src/main/java/com/comp2042/Main.java` → **Run 'Main.main()'**)

### Run the tests in intelliJ
Right click `src/test/java` → **Run 'Tests in java"**

### Run from command line
Open a terminal in the project folder, then:

| System | Run the game | Run the tests |
|---|---|---|
| Windows (PowerShell) | `.\mvnw javafx:run` | `.\mvnw test` |
| Windows (Command Prompt) | `mvnw javafx:run` | `mvnw test` |
| macOS / Linux | `./mvnw javafx:run` | `./mvnw test` |

The Maven wrapper (`mvnw`) is included, so Maven does not need to be installed. On macOS / Linux, if you get "permission denied", run `chmod +x mvnw` once first.

### Notes
- High scores are saved to `.snakegame/highscores.properties` in your home folder:
  - Windows: `C:\Users\<name>\.snakegame\`
  - macOS: `/Users/<name>/.snakegame/` (hidden folder: press `Cmd+Shift+.` in Finder to show it)

  Delete this file to reset the scores.
- If running `Main` directly in IntelliJ reports missing JavaFX runtime components, use the `javafx:run` Maven goal instead

## Implemented and Working Properly
### Controls
| Key | Action |
|---|---|
| Arrow keys | Move (only 90° turns; the snake starts facing left, so the first move can be left, up or down) |
| `P` | Pause / resume (shows PAUSED; input is blocked while paused) |
| `M` | Mute / unmute sound (shows MUTED) |
| `TAB` | Restart the current game |
| `ESC` | Return to the main menu |
| `+` / `=` / numpad `+` | Enter fullscreen |
| `-` / numpad `-` | Exit fullscreen |

### Features
- **Weighted coin spawning:** red coins appear about 80% of the time; gold, blue, rainbow and silver are rarer. Silver only appears while no silver obstacles are on the board (map walls don't count), and blue never appears on Easy.
- **Game stops on a win:** the game loop stops as soon as the board is filled.
- **Difficulty selection:** a dropdown on the menu offers Easy (walls wrap), Normal and Hard (faster), with a description and personal best underneath. Previously the difficulty was hard coded and Easy and Hard were unreachable.
- **Powerups toggle:** a menu checkbox turns special coins on or off; with power ups off, only red coins spawn.
- **Menu settings are remembered:** after pressing ESC to return to the menu, the chosen difficulty, map and powerup setting are still selected.
- **Coin sound:** eating a coin plays a sound, using the previously unused `coinSound.wav`. Press `M` to mute or unmute; a MUTED label appears in the top right corner while sound is off. The mute setting stays the same after restarting with TAB.
- **Map select:** six playable maps chosen from a dropdown on the menu: Open (classic), Pillars, Corridors, Box, Rooms and Maze. Map walls are drawn black and are permanent; obstacles from silver coins are drawn grey and are cleared on restart. Silver coins still appear on every map.
- **High scores per difficulty and map:** each difficulty and map combination keeps its own best score, so a Maze score never competes with an Open score.

## Implemented but Not Working Properly
- **Obstacle safe zone and wrapping:** the safe zone uses grid distance, so it doesn't account for border wrapping. An obstacle can still appear just across a border when the snake is about to wrap.
-  **Fullscreen only works during a game:** `+` / `-` switch fullscreen in the game window, but the main menu doesn't respond to them because only the game scene has the key handler.

## Features Not Implemented
- **Smooth (60 FPS) movement:** considered, but left out due to time and the risk of new rendering bugs.
- **Combo score multiplier:** eating coins quickly one after another would build a ×2 or ×3 multiplier. Left out to avoid changing scoring and high scores late in development.
- **Timed power-ups:** rainbow and blue effects would expire after a few seconds with a visual countdown. Left out due to time; effects currently last until the next coin.

## New Java Classes
| Class | Location | Purpose |
|---|---|---|
| EntityManager | `com.comp2042.view.EntityManager` | Loads and holds all snake and coin images so model classes contain no JavaFX code |
| CoinType | `com.comp2042.model.CoinType` | Enum identifying each coin kind so the view can choose the matching image |
| Direction | `com.comp2042.model.Direction` | Enum for the four movement directions. Each value stores its x/y offset and the entity rotation angle, and `isOpposite()` detects reversals. Replaces the `'U'/'D'/'L'/'R'` chars and hard coded degree values |
| Difficulty | `com.comp2042.model.Difficulty` | Enum for Easy, Normal and Hard. Each value stores its display name, speed, whether borders wrap, and a description for the menu. Replaces the `'E'/'N'/'H'` chars |
| RedCoin | `com.comp2042.model.coin.RedCoin` | The standard coin (5 points, no effect). Previously the base `Coin` class doubled as the red coin |
| CoinEffectContext | `com.comp2042.model.coin.CoinEffectContext` | Interface giving coins access to only what their effects need (snake, obstacles, game, speed bonus). Implemented by `GameController` |
| CoinFactory | `com.comp2042.model.coin.CoinFactory` | Creates the next coin using a weighted random choice; replaces the `ran == 1`, `ran == 2`… chain in `GameController` |
| Sound | `com.comp2042.view.Sound` | Loads the coin sound once with `AudioClip` and plays it when a coin is eaten; handles muting. Fails with a clear error if the sound file is missing. Keeps audio out of the controller and model |
| HighScore | `com.comp2042.model.HighScore` | Holds the best score for every difficulty and map combination (keys like `NORMAL.MAZE`); `submit()` updates a record only for a strictly higher score and reports whether it was new. Pure logic, no file access |
| HighScoreFile | `com.comp2042.savedata.HighScoreFile` | Loads and saves `HighScore` as a `Properties` file in the user's home folder; a missing file loads as zeros, damaged entries are ignored, and save failures print a warning instead of crashing the game |
| GameMap | `com.comp2042.model.GameMap` | Enum of the six maps. Each map is drawn as 20 lines of text (`#` = wall, `.` = empty) and parsed into wall positions; invalid layouts are rejected with a clear error. Adding a map means drawing one more layout |

## Modified Java Classes

### Summary of changes
| Class | Changes | Reason |
|---|---|---|
| GameController | Fixed duplicate `ran == 1` in `newCoin()`; rewrote `valKey()` | Bug fixes (see below) |
| Obstacle | Spawn range changed to `0..x-1`; added duplicate position check | Bug fixes (see below) |
| Snake | Added obstacle check after every move in `move()` | Bug fix (see below) |
| GameController | Removed `calculateBonusScore()`, `legacyScoreMultiplier`, `coinSoundPath`, `unusedObstacleCount`; updated `drawGrid` calls | Dead code that was never executed; follows `GameView` refactor |
| Snake | Removed unused `headColor`/`bodyColor`; renamed `getDead()` to `isDead()` | Snake is drawn with images, so colours were dead code|
| Game | Removed duplicate `powerUp` assignment; renamed `multiplier` to `cellSize` | Redundant line; value is the pixel size of one grid cell |
| GameView | Merged duplicate `drawGrid` methods, removed unused `gc`, `a`, `b` params; `makeScene()` takes an `Obstacle` | DRY: rendering logic in one place |
| MainMenuController | Passes `obstacle` to `makeScene()` | Follows `GameView` refactor |
| ViewManager | Renamed `initalizeMainMenu()` to `initializeMainMenu()` | Spelling typo |
| All classes | Renamed `snek` to `snake` | Clear, descriptive naming |
| Snake | Removed all `Image`/`ImageView` fields and getters | makes Snake unit testable without JavaFX |
| Coin, GoldCoin, BlueCoin, RainbowCoin, SilverCoin | Removed `Image` fields and `getImage()`; added `getType()` returning a `CoinType` | each image now loads once instead of on every coin spawn |
| GameView | Uses `EntityManager` for all images | Rendering code now owns the visuals |
| Snake | `move()` now takes a `Direction`; four near identical `switch` cases (~50 lines) collapsed into one path; `borderControl()` renamed `isOutOfBounds()`; wrapping handled by a new `wrap()` method using `Math.floorMod` | DRY: movement logic exists once, so fixes apply to every direction; clearer names |
| GameController | Four way `if/else` on the key replaced by `snake.move(toDirection(key))` with a small `toDirection()` helper | Removes duplication; converts input to the model's own type at one point |
| Game | Constructor takes a `Difficulty` instead of a `char`; the `if / else if` difficulty block replaced by reading speed and border rules from the enum | Type safety: invalid difficulties can't compile; settings live with the difficulty they belong to |
| SnakeTest, GameTest | Updated to use `Direction` and `Difficulty`; added wrap in all directions and difficulty tests | Tests modified to match new behaviour |
| Coin | Made `abstract`; `getPoints()` and `getType()` are abstract; `protected` constructor; one shared `Random`; new `applyEffect(CoinEffectContext)` with a default of no effect | Every coin must be a specific kind and define its own points and type; effects belong to the coin, not the controller |
| GoldCoin, BlueCoin, RainbowCoin, SilverCoin | `@Override` on inherited methods; explicit point values; Blue, Rainbow and Silver override `applyEffect()` with their powerup | Polymorphism: each coin owns its own behaviour |
| GameController | `powerCoin()`: three `getClass().equals(...)` checks and a cast replaced by `coin.applyEffect(this)`; `newCoin()`: `ran` chain replaced by `coinFactory.create(...)`; implements `CoinEffectContext` | Open/Closed: new coin types need no controller changes |
| GameController | Timeline body extracted into `tick()`; game loop stops on a win; arrows ignored after the game ends; `P` toggles pause | Readability; bug fixes |
| GameView | PAUSED label with `showPaused()` | Pause feedback |
| Obstacle | `newObstacles()` returns how many obstacles it added | Lets callers reduce coins to win by exactly the number added |
| Game | Stores its `Difficulty` with `getDifficulty()` | Lets `CoinFactory` set spawn weights per difficulty |
| GameController | `key`/`lastKey` changed from `public static` to private per game fields; passed to `GameView.turnDir()` as parameters | Encapsulation: removes shared global state that any class could change |
| GameView | `turnDir()` takes the old and new direction as parameters; `turnArray` sized from `Game`; all fields private; new `attachTo(StackPane)`; fullscreen label sizing moved into `scaleToFullscreen()`; redundant `setFont` calls removed; snake body fetched once per frame | Removes the view's dependency on controllers; only GameView touches its own nodes; performance |
| MainMenuController | Uses `gameView.attachTo()`; unused `getxValue()`/`getyValue()` removed | Follows GameView encapsulation |
| ViewManager | Uses the `Stage` passed to `Main.start()`; throws a clear `IllegalStateException` if the menu FXML is missing; FXML path is a constant | Uses JavaFX's window as intended; fails clearly instead of a later NullPointerException |
| Main | Passes its `Stage` to `ViewManager` | Follows ViewManager change |
| Difficulty | Each value now has a `getDescription()` | The menu text lives with the rules it describes |
| GameController | Plays the coin sound when a coin is eaten; `M` toggles mute and updates the MUTED label | Audio feedback; the controller only reports the event, `Sound` handles playback and `GameView` handles display |
| GameView | MUTED label in the top right with `showMuted()`, added in `attachTo()` | Shows the player when sound is off |
| GameView | Tail rotation moved into a static `tailRotation(tail, next)` helper that handles border wrapping | Fixes the wrap bug; replaces a four branch `if/else` with one testable method |
| Game | `maxScore` renamed to `coinsToWin` (`getCoinsToWin()`, `reduceCoinsToWin()`) | Avoids confusion with the new high score feature: the value is the number of coins needed to fill the board, not a record |
| GameController | Takes `HighScore` and an `onNewHighScore` action; `recordScoreIfOver()` submits the score exactly once when the game ends and runs the action on a new record | Connects scoring to high scores; saving is injected rather than hard wired into the controller |
| GameView | Score label shows "Best"; NEW HIGH SCORE! label with `setBestScore()` and `showNewHighScore()` | Displays records in game |
| MainMenuController | Shows the best score for the selected difficulty, refreshed whenever the menu reappears; passes `Main.getHighScore()` and `Main::saveHighScore` to the game | Player sees their records before playing |
| Main | Loads high scores once at start up via `HighScoreFile.inUserHome()`; `getHighScore()` and `saveHighScore()` | One shared set of records for the whole app |
| Obstacle | Map walls and silver obstacles kept separately; `isBlocked()` checks both; `hasSpawned()` only counts silver obstacles; `reset()` keeps walls; never spawns on walls; getters return copies; `MAX_SPAWNED` constant | Permanent walls; silver still spawns on maps; encapsulation |
| Game | Takes a `GameMap`; coins to win reduced by wall count; rejects walled maps on non 20×20 boards | Winning stays possible; fails early on a bad setup |
| CoinFactory | Silver rule uses `hasSpawned()` instead of "any obstacles exist" | Otherwise map walls would stop silver appearing |
| Snake, Coin | Use `obstacle.isBlocked()` | One check covers walls and silver obstacles |
| GameView | Walls drawn black, silver obstacles grey | Player can tell permanent from temporary |
| HighScore, HighScoreFile | Scores keyed by difficulty and map (`NORMAL.MAZE`); old `NORMAL=` entries load as Open | Fair records per map without losing old saves |
| MainMenuController | Difficulty buttons replaced by a dropdown; new map dropdown; both filled from their enums; one `updateInfo()` refreshes descriptions and personal best | Six map buttons didn't fit; dropdowns grow automatically |
| Difficulty, GameMap | Display names and `toString()` | Dropdowns show "Normal" not `NORMAL` |
| MainMenu.fxml, styling.css | Two labelled dropdowns; layout moved up; toggle button styles removed | Menu UI |
| GameController | `lastKey` replaced by `movedKey` (direction of the last actual move); `valKey()` reuses `Direction.isOpposite()`; duplicate turn block removed| Fixes quick-turn reversal; one source of truth for turn rules |
| Resources | Removed unused `SnakeLogo.png`, `kenvector_future.ttf` and `green_button04.png` | Dead resources; nothing in the code or CSS used them |
| GameController | ESC uses `Main.getViewManager()` directly | Previously created an unused `MainMenuController` just to reach the view manager |
| Snake | Self-collision limit `> 4` named `MIN_LENGTH_TO_HIT_SELF` with an explanation | Magic number; investigated and confirmed correct (a snake shorter than 5 can't hit anything but its tail) |

### Bugs fixed
| Bug | Location | Cause | Fix |
|---|---|---|---|
| RainbowCoin never spawned | `GameController.newCoin()` | `ran == 1` was checked twice, so the second branch was unreachable | Changed the second check to `ran == 2` |
| Snake could reverse from UP to DOWN | `GameController.valKey()` | DOWN check compared against `DOWN` instead of `UP` | Rewrote so only 90° turns are accepted |
| Obstacles off grid / never in column 0 | `Obstacle.newObstacles()` | `rnd.nextInt(x) + 1` produced range `1..x` | Changed to `rnd.nextInt(x)` |
| Obstacles could stack on one cell | `Obstacle.newObstacles()` | No check against existing obstacles, which made `maxScore` inaccurate | Added `obstacles.contains(p)` check |
| Snake survived wrapping onto an obstacle | `Snake.move()` | Obstacle check ran before the border wrap, so the wrapped position was never checked | Added an obstacle check after every move |
| Obstacles could spawn directly in front of the snake | `Obstacle.newObstacles()` | Only the head cell itself was excluded | Added a safe zone: no obstacles within 3 moves of the head |
| maxScore off by one per obstacle | `Game.decMaxScore()` | Subtracted `num - 1` instead of `num`; could make winning impossible and freeze coin spawning | Subtract exactly one per obstacle |
| maxScore not restored on reset | `Game.resetScore()` | Only score and points were reset | Store `initialMaxScore` and restore it |
| Body segment left under head on death | `Snake.move()` | Head position added to body before death check | Remove the extra segment when the head is moved back |
| Turn entities left over after reset | `GameView.turnArray` | Array never cleared | Added `resetTurns()`, called from `reset()` |
| ESC left the game loop running and kept the old direction | `GameController.handle()` | Timeline not stopped; static `key`/`lastKey` not reset | Stop the animation and reset direction on ESC |
| Snake drawn too large in fullscreen | `GameView.drawHead()/drawBody()` | `fullScale` applied twice (`cellSize * fullScale * fullScale`) | Apply it once |
| `+` key rarely triggered fullscreen | `GameController.handle()` | `KeyCode.PLUS` only fires on some keyboards | Also accept `EQUALS`, `ADD`, and `SUBTRACT` for minus |
| Fullscreen hint said "Press ESC", which also returns to menu | `ViewManager.initGameStage()` | JavaFX default exit key clashed with the game's ESC | Hint now says "Press -"|
| Final frame not drawn on wall/obstacle death | `GameController` timeline | Redraw skipped unless the snake hit itself | Always redraw |
| Confusing scaling variable names | `GameView.scaleToFullscreen()` | `xScaling` used the screen height | Renamed to `heightScale`/`widthScale`, used `Math.min` |
| Unknown difficulty left the game frozen | `Game` constructor | Difficulty was a `char`; any value other than `'E'`, `'N'` or `'H'` matched no branch, leaving `speed` at 0 so the snake never moved | Replaced with the `Difficulty` enum, so only valid difficulties can be passed in, and the compiler enforces it |
| Game kept running after a win, showing YOU WON and GAME OVER together | `GameController` timeline | Loop never stopped on a win; label only updated on the next tick | Stop the animation and show the win label immediately; ignore arrows once the game has ended |
| `P` could pause but not resume; any arrow resumed and turned the snake | `GameController.handle()` | `P` called `animation.stop()` with no toggle | `P` toggles via `pause()`/`play()`, shows PAUSED, and blocks input while paused |
| Coins to win reduced by total obstacles, not obstacles added | `GameController.powerCoin()` | Passed `getObstacles().size()`; only correct because silver needs an empty board | `newObstacles()` returns how many it added, and only that is subtracted |
| Missing menu file caused a confusing crash | `ViewManager.initializeMainMenu()` | Load errors were printed and ignored, leaving `root` null, which crashed later in `new Scene(root)` | Throw an `IllegalStateException` naming the missing file |
| Head looked detached from the body after dying | `Snake.move()` | Direction was updated before the death check, so the head was drawn facing the obstacle even though it never moved | Restore the previous direction when the head is moved back on death |
| Tail flashed the wrong direction when wrapping across an edge | `GameView.drawBody()` | Tail rotation only checked for a neighbour 1 cell away, so wrapping to the opposite side missed every check and fell back to right | Updated tailRotation() to treat opposite edge segments as adjacent neighbours |
| Pressing right first made the snake move left | `GameController.handle()` | Any arrow key started the game, but right was then rejected as a reversal, so the snake kept its starting direction (left) | Only start the game when the pressed direction will actually be used |
| After TAB restart, the wrong direction was blocked | `GameController.reset()` | The new snake faces left, but the controller kept the previous game's direction, so it rejected the wrong key as a reversal | Reset `key` and `movedKey` to LEFT in `reset()` |
| Two quick turns could reverse the snake into itself | `GameController.valKey()` | Turns were checked against the requested direction, not the one the snake last moved in, so up then right while moving left was accepted | Turns are checked against `movedKey`, the direction of the last actual move, using `Direction.isOpposite()` |
| `mvnw` failed from the command line | `.mvn/wrapper/maven-wrapper.properties` | The wrapper's download URL used Maven version "3", which doesn't exist | Pointed it to Maven 3.9.9 |
| Score and messages hard to read on some maps | `styling.css`, `GameView` | Dark text was drawn directly over black map walls (e.g. Box) | Labels have a semi-transparent light background |
| Pixel fonts never loaded (menu and labels showed a default font) | `styling.css` `@font-face` | JavaFX can't load CSS font files from a path containing spaces | Fonts are loaded in `ViewManager` with `Font.loadFont()` |

### Refactoring rationale
The code is split by responsibility (MVC):

* **Model** (`model`, `model.coin`) holds the rules (movement, collisions, coins, maps, difficulty, high score records) and does no drawing, so it is unit-tested without a window.
* **Controller** (`GameController`, `MainMenuController`) turns input and menu choices into game actions and runs the game loop.
* **View** (`GameView`, `EntityManager`, `Sound`, `ViewManager`) handles drawing, images, audio and windows, and no longer reads controller fields.
* **Storage** (`HighScoreFile`) saves records, separate from the rules in `HighScore`.

Each coin applies its own effect through the small `CoinEffectContext` interface, and `CoinFactory` picks the next coin by weighted random choice. This replaced type checks and an `if/else` chain, so new coins need no controller changes (Open/Closed), any coin can stand in for `Coin` (Liskov), and coins depend on an interface, not `GameController` (Interface Segregation, Dependency Inversion), which also lets effects be tested with a fake.

Enums (`Direction`, `Difficulty`, `CoinType`, `GameMap`) replace magic characters and numbers. Maps are text layouts parsed by one method, and the menu dropdowns are built from the enums, so new options need no new logic. Randomness, file paths and saving are passed in, so tests can use seeded randomness and temporary folders.

### Package structure
| Package | Responsibility | Classes |
|---|---|---|
| `com.comp2042` | Entry point | Main |
| `com.comp2042.controller` | Input handling and game loop | GameController, MainMenuController |
| `com.comp2042.model` | Game logic and state| CoinType, Difficulty, Direction, Game, GameMap, HighScore, Obstacle, Snake|
| `com.comp2042.model.coin` | Coin types, their effects and how they are created| BlueCoin, Coin, CoinEffectContext, CoinFactory, GoldCoin, RainbowCoin, RedCoin, SilverCoin |
| `com.comp2042.savedata` | Saving and loading data between sessions | HighScoreFile |
| `com.comp2042.view` | Drawing, images and windows | EntityManager, GameView, Sound, ViewManager |


### Testing

#### Unit tests (JUnit 5)
| Test class | Package | What it covers |
|---|---|---|
| SnakeTest | `model` | Starting position; movement; wall death; wrapping in all four directions; obstacle death; wrap onto obstacle regression; no duplicate body segment under the head on death; head keeps its previous direction when a move kills the snake ; self collision on a long snake|
| ObstacleTest | `model` | Spawned obstacles stay inside the grid, never stack, and respect the safe zone around the head; reset clears silver obstacles but keeps map walls; walls don't count as spawned; silver obstacles never land on walls; `isBlocked()` covers walls and silver obstacles; `getObstacles()` returns a copy |
| GameTest | `model` | Coins to win calculation; one deducted per silver obstacle; reset restores it; win detection on small boards; difficulty speed and border settings; map walls reduce coins to win and reset keeps that deduction; Open is the default map; walled map on a non 20×20 board is rejected |
| DirectionTest | `model` | Opposite directions detected; perpendicular and same directions are not opposite; each direction moves exactly one cell |
| GameMapTest | `model` | Open has no walls and every other map does; walls inside the grid; starting area clear on every map; flood fill proves every free cell is reachable on every map; `getWalls()` returns a copy; layouts with the wrong size or unknown characters are rejected |
| HighScoreTest | `model` | Every difficulty and map starts at 0; a higher score is a new record; equal or lower is not; a first game of 0 is not a record; difficulties tracked separately; maps tracked separately; negative loaded values become 0 |
| CoinTest | `model.coin` | Every coin's points and type; coins never spawn on the snake, an obstacle or off the grid (1,000 placements) |
| CoinEffectTest | `model.coin` | Red and gold have no effect; rainbow requests the speed bonus; blue lets the snake wrap; silver spawns obstacles and reduces coins to win by the number added. Uses a fake `CoinEffectContext`, so no JavaFX is needed |
| CoinFactoryTest | `model.coin` | Red is about 80% over 10,000 seeded draws; every power up can spawn on Normal; silver never spawns once silver obstacles exist; silver can still spawn on a map with walls; blue never spawns on Easy; only red coins when powerups are off |
| HighScoreFileTest | `model` | Save then load round trip; missing file loads as zeros; damaged entries (text, negative numbers) ignored; missing folders created on save; different maps save and load separately; old save files without maps load as the Open map. Uses JUnit's `@TempDir`, so real scores are never touched |
| TailRotationTest | `model` | Tail points away from its neighbouring segment in all four directions, including across horizontal and vertical border wraps |

#### Manual tests
| Area | What was checked |
|---|---|
| Controls | Only 90° turns accepted; the first move can be left, up or down (right is ignored, as the snake starts facing left); P pauses/resumes and blocks input; TAB restarts with the correct direction; ESC returns to the menu with settings kept |
| Menu | Difficulty and map dropdowns show readable names; descriptions and personal best update when either changes; powerups checkbox works; choices kept after ESC |
| Maps | Each map's walls appear and kill the snake; coins never appear inside walls; silver obstacles are grey and never on walls; TAB clears silver obstacles but keeps walls; Box on Easy wraps only through the gaps |
| High scores | Best shown in the menu and in game; NEW HIGH SCORE! only on a strictly higher score; scores survive closing and reopening; a damaged save file doesn't crash the game |
| Sound | Coin sound plays; M mutes and shows MUTED; M again unmutes; no stutter when eating coins quickly |
| Display | Fullscreen with + / = / numpad + and back with -; labels resize; snake drawn at the right size; game over shows the final frame; win stops the game and shows only YOU WON |

## Unexpected Problems
- **Branching from an unmerged branch:** started a new branch before earlier ones were merged, so it was based on the original code. Recovered by stashing, merging branches in order, and re-applying the stash. Since then every branch is merged before the next is created.
- **Merge conflicts:** bug-fix and cleanup branches changed the same lines in `Obstacle.java` and `GameController.java`; resolved by combining both sides by hand and re-testing.
- **Self-reference in the `Timeline` initialiser:** `animation.stop()` couldn't be called inside the `Timeline`'s own lambda; extracting the body into `tick()` fixed it and made the game loop easier to read.
- **Regressions caught by tests:** during refactoring, unit tests caught three bugs before they reached `main`: coins spawning inside the snake, every coin turning red, and the tail facing the wrong way after a vertical wrap.
- **Menu styling:** the existing `.label` CSS rule sets every label to size 35 and the background is white, so new menu text was huge or invisible. Fixed with a dedicated `menuInfo` style.
- **Silver coins would have vanished on walled maps:** the original rule only spawned silver on an empty board, so map walls would have blocked it. Fixed by separating walls from silver obstacles; `CoinFactoryTest.silverCanSpawnOnAMapWithWalls` guards it.
- **Menu didn't fit six map buttons:** switched both difficulty and map to dropdowns, which also made the menu tidier and consistent.