# Project 3 — 2048 (Group 51)


A console version of 2048 built with MVC. The model (`GameModel` + `TileDeque`) handles the board and rules, the view (`ConsoleView`) prints the board and reads input, and the controller (`GameController`, started by `GameLauncher`) connects them. Each row or column is processed through a deque so the tiles closest to the direction of movement are handled first.

**Controls:** W, A, S, D move the tiles (any capitalization). **U undoes your last move.** Press **R** to start a new game or **Q** to quit during play. Press Enter after each command. When you reach 2048 you can choose to keep playing.

## How to compile and run

All files are in the repo root. The tests need `student.jar` from CS2-Support; the game itself doesn't.

### Play the game

In Eclipse: right-click `GameLauncher.java` → **Run As → Java Application**.

From a terminal, in the repo folder:

```bash
javac GameLauncher.java GameController.java GameModel.java TileDeque.java ConsoleView.java
```

```bash
java GameLauncher
```

> The screen clears after every command, so you only ever see the current board, the score and the latest message. This works in macOS Terminal, Linux and Windows Terminal. The Eclipse console ignores the clear code, so there blank lines push the old board out of view instead. Use a real terminal for the demo.

### Run the tests

In Eclipse: right-click any `*Test.java` file → **Run As → JUnit Test**.

From a terminal (replace `path/to/student.jar` with yours):

```bash
javac -cp path/to/student.jar *.java
```

```bash
java -cp .:path/to/student.jar org.junit.runner.JUnitCore TileDequeTest GameModelTest GameControllerTest ConsoleViewTest
```

| Test class | Tests | What it covers |
|---|---|---|
| `TileDequeTest` | 39 | Every deque method (normal + bad input), merging from both ends, interleaved adds and removes, and the row/column helper in all four directions |
| `GameModelTest` | 30 | Every Test Plan case, plus 8 tests for the undo feature's model methods (`undo()`, `canUndo()`) |
| `GameControllerTest` | 35 | Input validation, moves, the game loop, undo, endless mode, restart, and quit |
| `ConsoleViewTest` | 14 | Board printing, messages, reading commands, and the keep-playing question, using hard-coded boards and fake input |

`TileDequeTest` and `GameModelTest` test the model only: they never create a view, controller, or Scanner. **All 118 tests pass.**

### Run the view on its own

`ConsoleViewDemo` prints hard-coded boards and every message without the model or controller: right-click it → **Run As → Java Application**, or `java ConsoleViewDemo` after compiling.

## What we built

### The MVP

A playable 4x4 2048 in the console:

- **Moves and merges:** W, A, S, D slide every tile toward that edge. Matching tiles merge, and each tile merges only once per move, so [2,2,4] becomes [4,4], not [8].
- **Tile spawning:** a 2 (90%) or 4 (10%) appears in a random empty cell after each move, but only if the move changed the board.
- **Score:** each merge adds the new tile's value. The score shows under the board after every move.
- **Win and loss:** reaching 2048 wins. The game is lost only when the board is full *and* no neighbors match.
- **Bad input:** anything other than W, A, S, D, U, R or Q is rejected with a message, including empty lines, extra characters and words like `undo`. The board doesn't change, and the game never crashes, even if the input stream ends.

**The queue:** `TileDeque` wraps an `ArrayDeque<Integer>`. For each move, `GameModel` loads every row or column into it (`loadLine`), merges from the front for A/W or from the back for D/S (`mergeTiles`), and writes it back to the board (`writeLine`). One helper handles all four directions.

### The D4 change feature: undo

Pressing **U** puts the board and score back to how they were before the last move, including removing the tile that appeared. You can undo several moves in a row. Moves that changed nothing are never saved, so U never undoes a move that didn't happen. It's built from `GameModel.undo()`/`canUndo()` and two history stacks, plus a U command in `GameController`.

### System diagram

```mermaid
flowchart LR
    Player(["Player<br/>(keyboard + console)"])

    subgraph VIEW["View"]
        CV["<b>ConsoleView</b><br/>getInput()<br/>shouldContinue()<br/>displayBoard() · displayScore()<br/>displayMessage() · displayWin()<br/>displayGameOver() · clearScreen()"]
    end

    subgraph CONTROLLER["Controller"]
        GL["<b>GameLauncher</b><br/>main()"]
        GC["<b>GameController</b><br/>startGame()<br/>processMove() · handleMove()<br/>handleUndo()"]
    end

    subgraph MODEL["Model"]
        GM["<b>GameModel</b><br/>board · score · undo history<br/>moveTiles() · undo()<br/>isWon() · isGameOver()<br/>getBoard() · getScore()"]
        TD["<b>TileDeque</b><br/>ArrayDeque of Integers<br/>loadLine() · mergeTiles()<br/>writeLine() · processLine()"]
    end

    Player -- "types W/A/S/D/U, Y/N" --> CV
    CV -- "prints board + messages" --> Player
    CV -- "command string" --> GC
    GC -- "board, score, messages" --> CV
    GC -- "moveTiles(dir) / undo()" --> GM
    GM -- "board copy, score, won/over" --> GC
    GM -- "one row or column at a time" --> TD
    GL -. creates .-> CV
    GL -. creates .-> GC
    GL -. creates .-> GM
```

The view and the model never talk directly: everything passes through `GameController`. `ConsoleView` keeps no copy of the board; it only prints what the controller hands it.

### What changed from the spec, and why

| Area | Spec (D2) | Final build | Why |
|---|---|---|---|
| Input handling | A separate `InputHandler` class read and validated input | Removed. `ConsoleView.getInput()` reads input and `GameController.processMove()` validates it | `InputHandler` duplicated the view's job, and it crashed when the input ended. Keeping all validation in the controller let us add U and Y/N in one place. |
| TileDeque | `addTile`, `removeTile`, `removeLastTile`, `mergeTiles(boolean)`, `getTiles`, `clear`, `peekTile`, `isEmpty` | All of those, plus `getMergeScore()`, `size()`, and the row/column helper `loadLine`/`writeLine`/`processLine` | `mergeTiles` returns nothing and merging doesn't change the tile total, so the model needed `getMergeScore()` to know the points. One helper for all four directions replaced four direction-specific versions (Revised Scope #3). |
| Invalid directions | Method Signatures said `moveTiles("P")` returns false; the Test Plan said it throws | Throws `IllegalArgumentException` | The two sections disagreed. We followed the Test Plan, and the controller only ever passes valid directions. |
| ConsoleView | `displayBoard`, `displayGameOver`, `displayWin`, `getInput`, `displayMessage` | All of those, plus `clearScreen()`, `displayScore(int)`, and `shouldContinue()` | Clearing the screen came from TA feedback, the class design said the view shows the score, and endless mode needed a Y/N question. |
| GameModel | No undo | `undo()`, `canUndo()`, and undo history | The D4 change feature. |
| GameController | Ends on a win | Asks "keep playing?" on the first win and supports U, R, and Q | Endless mode, undo, restart, and quit. |
| No double merge | Revised Scope #4: a `justMerged` flag | The merge loop removes both tiles of a pair as soon as they merge | Same result without a flag, because a merged tile is never looked at again. |

### Stretch goals

| Goal | Result |
|---|---|
| Score display | ✅ **Reached.** Shown after every move. |
| Undo | ✅ **Reached.** It was the D4 change feature. |
| Endless mode | ✅ **Reached.** On the first win the game asks "Do you want to keep playing? (Y/N)". Y keeps going until no moves are left; N ends the game. |
| Quit / new game | ✅ **Reached.** During play, Q quits and R starts a new game. Restarting calls `initializeBoard()` to reset the board, score, and undo history. The new game offers endless mode on its first win. |
| High score file | ❌ **Dropped.** Needs file I/O and error handling for little gameplay value. |
| Replay | ❌ **Dropped.** Needs every move saved plus a playback screen; undo covers the useful part. |

## The 3-minute lightning demo

Run `GameLauncher` in a real terminal (not Eclipse) so the screen clears. Every member speaks at least once. The rows follow our slide deck ([slides/Group51-Lightning-Demo.pdf](slides/Group51-Lightning-Demo.pdf)), one slide per row.

| Time | What we show | Speaker |
|---|---|---|
| 0:00–0:15 | **Cover:** who we are and what the game is | Arrush |
| 0:15–0:35 | **What we built:** the MVP rules, especially "each tile merges once per move" (2 2 2 2 becomes 4 4, not 8) | Rohan |
| 0:35–1:00 | **How the classes fit together:** the MVC diagram and what changed from our spec | Wyatt |
| 1:00–1:20 | **Undo and endless mode:** real before/after output of U, and the endless-mode Scanner fix | Matthew |
| 1:20–2:20 | **Live demo:** Try `wa` to show an invalid command. Make a merge, undo it with U, restart with R, and quit with Q. Run the JUnit tests (118 passing) and point at the win, endless-mode, undo, restart, and quit tests. | Rohan drives, the team narrates |
| 2:20–2:40 | **Looking back:** what went well, what cost us time, and what we'd change | Wyatt |
| 2:40–3:00 | **GenAI:** why our tests failed in Eclipse and what the prompts taught us, then questions | Arrush |

## What went well and what didn't

Individual writeups by [Arrush](writeups/arrush.md), [Matthew](writeups/matthew.md), and [Rohan](writeups/rohan.md).

### What "separation of concerns" means to us now vs. Week 10

In Week 10, our spec described MVC as a pipeline: the model does "the queue and complicated movement logic … in the background," and the view gets "the ASCII version of the updated board state." Separation of concerns meant **which class does which job**, and our class design said each class "will have 1 overall task." Not everyone was even there yet: Matthew wrote that at the start he "had no idea what an MVC even was or did."

Now we think of it as **which class is allowed to know what**. `ConsoleView` never holds the board; it prints whatever copy `GameController` hands it. `GameModel` never reads input or prints. `getBoard()` returns a copy, so nothing outside the model can change the board by accident. Most of our bugs and fixes in this project came from someone crossing one of those lines, or from a line we hadn't drawn clearly.

### Where keeping the model and view apart paid off

- **We built in parallel, as the integration plan said.** `TileDeque` and the model tests (69 of them) passed before `GameModel`, `ConsoleView` or `GameController` existed. `GameModelTest` builds every board with `GameModel(int[][] startBoard, Random rng)` and a fixed seed, so it never needs a screen or a keyboard. When Rohan's `GameModel` landed in D3, it plugged straight into tests that were already waiting for it.
- **The view could be tested alone.** `ConsoleViewDemo` and `ConsoleViewTest` use hard-coded boards, so the board's look was settled before the game could even run.
- **The controller could be tested without playing.** `GameControllerTest` swaps in a `FakeModel` and `FakeView`, so we can test "reach 2048, then answer N" or "the input ends mid-game" in milliseconds, instead of playing to 2048 by hand.
- **Undo was cheap.** Our D3 Next Steps predicted it would touch only `GameModel` and `GameController`, and leave `TileDeque` and `ConsoleView.displayBoard` alone. That's exactly what happened.
- **Restart reused the model's setup.** The controller calls `initializeBoard()` to reset the board, score, and undo history. It resets its own endless-mode flag so the player can make that choice again after the next win.

### Where MVC felt like overhead, and how we handled it

- **Two classes for one job.** The D2 spec had both `InputHandler` and `ConsoleView.getInput()` reading input. Once `GameController.processMove()` validated every command, `InputHandler` had nothing left to do, and it crashed when the input ended. Matthew, who wrote it, removed it and its tests in D5. Keeping validation in one place made U and Y/N one-line additions.
- **Asking a question takes three classes.** Endless mode needs the player's answer after a win. Matthew's first instinct was a model method, but he "was pretty sure you aren’t supposed to use the model to get input." The question moved to the view as `shouldContinue()`. Its first version made its own `Scanner`, though, which fought the view's existing one for the player's input and crashed the game after a win. We fixed it by giving the view exactly one `Scanner`. In other words, we drew the boundary *inside* the view too.
- **Tests that knew too much.** The controller tests checked error messages word for word, so when undo changed the invalid-input message in D4, they broke. We moved the messages into constants (`GameController.INVALID_MESSAGE`, `NOTHING_TO_UNDO_MESSAGE`) that the controller and tests share.
- **Fakes that inherited too much.** `FakeModel` and `FakeView` *extend* the real classes, so any method a fake doesn't override runs the real code. When endless mode added `shouldContinue()` to `ConsoleView`, the fake view didn't override it. Two controller tests then tried to read the real keyboard and failed. We added the override, but the real lesson is about the design (below).
- **Private methods made public for testing.** Our spec said `processMove` and `handleMove` would be private. They're public so the controller tests can call them directly, which makes the controller's surface bigger than it needs to be.

### What adding undo revealed, and what we'd draw differently

Undo showed that our model's state is **spread across fields**. The board and the score are separate, so undo needed two stacks that must always stay in step, and `initializeBoard()` has to reset both. Endless mode showed the same thing in the controller: "has the player already chosen to keep playing?" is game state, but it ended up as a local flag in `startGame()`'s loop. "Ask once after the first win" and "a winning move that also fills the board" are rules that belong to neither the model nor the view.

If we drew the system diagram again, we would:

1. **Put the game's state in one object.** A small `GameState` (board + score) would make undo a single stack, "new game" one assignment, and save/load possible later.
2. **Put the "won, now keep playing?" rule in the model.** A `GameModel.continueAfterWin()` would make the controller's loop a simple "until game over," and the model tests could cover it.
3. **Give the model and view interfaces.** If `GameController` used a `Game` interface and a `GameView` interface, the test fakes would implement them instead of extending the real classes. A fake missing a method would then fail to compile, instead of quietly running real keyboard code.
4. **Keep `TileDeque` about tiles only.** The row/column helper lives in `TileDeque` so it could be tested before `GameModel` existed. That means the deque knows about whole boards and W/A/S/D. It belongs in `GameModel`.

## What we learned about using GenAI

### What GenAI let us do that we couldn't have done otherwise

- **Build and test the model before the rest of the team's code existed.** Claude (Claude Code) wrote `TileDeque` and all of `GameModelTest` from our spec before Rohan had written `GameModel`. To check that the tests were right, it wrote a throwaway `GameModel` from the spec, ran all 58 tests against it, and then deleted it. That let the model, view and controller be built at the same time, as our integration plan wanted.
- **Catch problems in our own spec.** While writing the tests, it noticed our spec contradicted itself: the Method Signatures section says `moveTiles("P")` returns false, but the Test Plan says it throws. We would likely have found that only when Rohan's code failed the tests.
- **Check the real program, not just the code.** It played the game with scripted input, typing bad moves, U, and Y/N after a win. That's how we found that the first version of endless mode never accepted Y or N and crashed after a win, even though it compiled and looked fine.
- **Grade our work against each rubric** before submitting, which caught things like a test file with stray lines that stopped the whole project compiling (D4).

### How our approach shifted across the three projects

| Project | How we used GenAI | What our GenAI notes said we learned |
|---|---|---|
| **Project 1** (Planner) | A chat assistant turned our test plan into JUnit tests. Debugging was "never handed to GenAI. We traced failures ourselves." | "Generated tests check what the code does, not what the spec says." A generated test for `cleanUpAssignments` passed while the code deleted unfinished work due today, which our spec said not to do. By the end we gave it "one of our own documents, like the test plan," asked "for one specific thing," and checked the result against the spec. |
| **Project 2** (Chore Planner) | Used throughout: spec drafts, code, tests, and the README. | We checked every GenAI change ourselves: compiling with all warnings, running all 127 tests, and comparing scripted runs with the spec's examples. When a GenAI test expected the wrong value, we worked out the right answer by hand. |
| **Project 3** (2048) | Some of us used a chat assistant (ChatGPT for `GameModel`, `GameController`, `InputHandlerTest`). Arrush used an **agent**, Claude Code, that works directly in our repo: it cloned the repos, wrote whole classes and tests, ran them, played the game, fixed bugs, and reviewed our work against each rubric. | For the first time we handed GenAI **debugging**, not just writing. That worked when we described the symptom and went badly when we told it what to do instead (see below). |

The shift: in Project 1 GenAI wrote things and we checked them. In Project 3 it also ran and checked things itself. That made it much faster, but it also meant that **what it checked** mattered as much as what it wrote.

### What went well

- **Giving it our own documents.** The Project 1 lesson held up. Asking for one thing from our spec (`TileDeque`, then the Test Plan's tests) gave code that matched our signatures and passed on the first real `GameModel`.
- **Making it prove things.** All 118 tests passed after adding restart and quit. Scripted playthroughs through `GameLauncher` also covered a loss before 2048, a win followed by N, and a win followed by Y and an eventual loss in endless mode.
- **Transcripts as a record.** We exported the chat as PDFs, which made this section and our attribution table easy to write honestly.

### What went poorly: the tests that "worked" but didn't

From Nov 19 until Dec 3, **none of our JUnit tests ran in Eclipse.** Every test file showed an error on `import student.TestCase;`. The tests always passed when Claude ran them, so for two weeks we had two different answers to "do the tests work?"

**What happened:**
1. On Nov 19 the Eclipse project files were added to the repo for the first time. The `.classpath` Eclipse made used its own JUnit 3 library and was missing the **CS2-Support** project, which is where `student.TestCase` comes from.
2. Arrush asked Claude to fix the tests:
   > **Prompt:** "for the test cases, look at the other projects in documents/eclipse, and fix them"

   The prompt didn't say what was wrong. Claude didn't ask; it picked the meaning it could check. It compared our tests with our CS2114 labs, found style differences, and rewrote all five test classes:
   > **Output (excerpt):** "The labs share a consistent test style, and our tests break it in a few places … I'll rewrite all five test classes to match, keeping every test's logic the same."

   It reported "all 112 still pass." That was true from the command line, where it put `student.jar` on the classpath itself. It never opened the project the way Eclipse does, so it never saw the real problem. The restyle was worth doing, but it didn't fix anything we could see.
3. On Dec 3 Arrush described the **symptom** instead, with a screenshot of the red error marks:
   > **Prompt:** "all the tests don't work in the project"

   This time it compared our `.classpath` with Lab 08's and found the missing CS2-Support entry right away. **The fix was one line.**

**What made it worse:** we had already solved this exact problem in Project 2. That project's README says to add the `CS2-Support` project under Build Path. Neither we nor the AI looked back at our own notes.

**Smaller misses:**
- Claude's first tests broke a `student.TestCase` rule (no `assertEquals` on two `Integer` objects), so 5 failed on the first run. It caught and fixed this itself.
- It once said our compiled `.class` files were committed to the repo. They weren't, and it corrected itself in its next reply.
- When asked to update the README for D4, it replaced a teammate's reflection with its own version. That's the kind of change we should approve as a group, not let GenAI make alone.

### What we'd do differently

- **Describe the symptom, not the fix.** "All the tests don't work" plus a screenshot found the bug in one step. "Fix the test cases" got a 1,000-line restyle that left the real bug in place for two weeks.
- **Check in the environment we actually use.** "Passes in the terminal" isn't "passes in Eclipse." We should have run the tests in Eclipse ourselves after each GenAI change.
- **Reuse our own notes.** Our earlier projects' READMEs and GenAI notes already had answers we went looking for again.
- **Ask GenAI to ask.** When a request is vague, it should check what we mean before changing five files.

## Work Attribution

| File | Team member(s) | Contribution (how) | GenAI note |
|---|---|---|---|
| `TileDeque.java` | Arrush | Wrote it, including the row/column helper | Written with Claude (Claude Code) from our spec, then reviewed and tested |
| `TileDequeTest.java` | Arrush | Wrote the Test Plan tests, the helper tests, and the interleaved add/remove tests; restyled to match our CS2114 labs | Written with Claude (Claude Code) |
| `GameModel.java` | Rohan; Arrush (undo) | Rohan wrote the class from the Test Plan. Arrush added `undo()`, `canUndo()`, and the undo history in D4. | Rohan: help from ChatGPT. Arrush: undo written with Claude (Claude Code). |
| `GameModelTest.java` | Arrush | Wrote the Test Plan tests and the undo tests; restyled to match our labs | Written with Claude (Claude Code) |
| `GameController.java` | Rohan (original controller, restart, quit); Arrush (undo, endless-mode fix); Matthew (endless mode) | Rohan wrote the class. Arrush added undo in D4. Matthew added endless mode in D5, and Arrush restructured its game loop so the game asks once and shows game over at the end. Rohan added R and Q with Codex. | Rohan: ChatGPT assistance with the original controller and Codex for restart and quit. Arrush: written with Claude (Claude Code). <!-- TODO (Matthew): GenAI used for endless mode? --> |
| `GameControllerTest.java` | Rohan; Arrush | Rohan wrote the original tests with a fake model and view. Arrush fixed compile errors, added the undo and endless-mode tests, and restyled it to match our labs. Rohan added restart and quit coverage with Codex. | Codex added the restart and quit tests at Rohan's direction. Arrush's tests were written with Claude (Claude Code). |
| `ConsoleView.java` | Arrush, for Wyatt's part; Matthew (endless mode) | Written for Wyatt's part of the plan. Matthew added `shouldContinue()` in D5; Arrush fixed it to compare strings with `.equals` and reuse the view's Scanner. | Written with Claude (Claude Code). <!-- TODO (Wyatt): add if you reviewed or revised it --> |
| `ConsoleViewTest.java` | Arrush, for Wyatt's part | Written for Wyatt's part; Arrush added the `shouldContinue()` tests in D5 | Written with Claude (Claude Code) |
| `ConsoleViewDemo.java` | Arrush, for Wyatt's part | Written for Wyatt's part of the plan | Written with Claude (Claude Code) |
| `GameLauncher.java` | Matthew | Wrote the GameLauncher class from the D2 spec | No GenAI used |
| `README.md` | Arrush; Matthew; team | Arrush drafted it and wrote the D4 and D5 build sections. Matthew wrote the first D4 reflection and demo plan. The team wrote the D5 reflections. | Arrush's parts drafted with Claude (Claude Code), then edited |
| *(removed)* `InputHandler.java`, `InputHandlerTest.java` | Matthew | Matthew wrote them, then removed them in D5 because the controller does all validation | InputHandler: no GenAI. InputHandlerTest: written by ChatGPT. |

**GenAI since D4:** Claude (Claude Code) was used to build undo, fix the endless-mode bugs, write tests, restyle the tests to match our CS2114 labs, and draft this README. Rohan used Codex to add restart and quit, update the console prompts, add tests, and run scripted playthroughs. <!-- TODO: add any other GenAI use by teammates since D4. -->
