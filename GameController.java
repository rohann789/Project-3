
/**
 * Controls the 2048 game by connecting the
 * GameModel and ConsoleView classes.
 *
 * @author Rohan
 * @version Nov 13, 2026
 */
public class GameController {

    /** Shown when the player types an unrecognized command. */
    public static final String INVALID_MESSAGE =
        "Invalid command. Use W, A, S, D to move, U to undo, "
            + "R to restart, or Q to quit.";
    /** Shown when the player presses U before making any move. */
    public static final String NOTHING_TO_UNDO_MESSAGE =
        "Nothing to undo yet.";
    /** Shown when the player chooses to keep playing after 2048. */
    public static final String ENDLESS_MESSAGE =
        "Endless mode: keep going until no moves are left!";
    /** Shown when the player quits or chooses to stop after 2048. */
    public static final String THANKS_MESSAGE = "Thanks for playing!";
    /** Shown under the first board of a new game. */
    public static final String WELCOME_MESSAGE =
        "Welcome to 2048! Use W, A, S, D to move tiles. "
            + "Enter U to undo, R to restart, or Q to quit.";
    /** Shown when a move doesn't change the board. */
    public static final String NO_MOVE_MESSAGE =
        "No tiles moved. Try another direction.";

    private GameModel model;
    private ConsoleView view;

    /**
     * Creates the game controller.
     *
     * @param model the game model
     * @param view the console view
     */
    public GameController(GameModel model, ConsoleView view) {
        if (model == null || view == null) {
            throw new IllegalArgumentException(
                "Model and view cannot be null");
        }

        this.model = model;
        this.view = view;
    }

    /**
     * Starts the game and keeps running until the player loses, quits,
     * runs out of input, or wins and chooses to stop. The player can
     * restart during play. Each game offers endless mode on its first win.
     */
    public void startGame() {
        resetGame();

        boolean keepPlayingAfterWin = false;

        while (!model.isGameOver()) {
            // Ask only once, the first time the player reaches 2048.
            if (model.isWon() && !keepPlayingAfterWin) {
                view.displayWin();
                if (!view.shouldContinue()) {
                    view.displayMessage(THANKS_MESSAGE);
                    return;
                }
                keepPlayingAfterWin = true;
                displayGame(ENDLESS_MESSAGE);
            }

            String input = view.getInput();

            // Stop if input has ended.
            if (input == null) {
                view.displayMessage("Game ended.");
                return;
            }

            String command = input.trim();
            if (command.equalsIgnoreCase("Q")) {
                view.displayMessage(THANKS_MESSAGE);
                return;
            }
            if (command.equalsIgnoreCase("R")) {
                resetGame();
                keepPlayingAfterWin = false;
            }
            else {
                processMove(command);
            }
        }

        // A winning move can also fill the board; show the win in that case.
        if (model.isWon() && !keepPlayingAfterWin) {
            view.displayWin();
        }
        else {
            view.displayGameOver();
        }
    }

    /**
     * Resets the model and displays the starting board and controls.
     */
    private void resetGame() {
        model.initializeBoard();
        displayGame(WELCOME_MESSAGE);
    }

    /**
     * Checks the player's input before passing it to the model. Every
     * command, valid or not, redraws the screen so the newest message
     * always sits right under the current board.
     *
     * @param input the player's command
     */
    public void processMove(String input) {
        if (input == null) {
            displayGame("Invalid input.");
            return;
        }

        String direction = input.trim().toUpperCase();

        if (direction.equals("W") || direction.equals("A")
            || direction.equals("S") || direction.equals("D")) {
            handleMove(direction);
        }
        else if (direction.equals("U")) {
            handleUndo();
        }
        else {
            displayGame(INVALID_MESSAGE);
        }
    }

    /**
     * Undoes the last move and redraws the board, or redraws it with a
     * message saying there is nothing to undo.
     */
    public void handleUndo() {
        if (model.undo()) {
            displayGame(null);
        }
        else {
            displayGame(NOTHING_TO_UNDO_MESSAGE);
        }
    }

    /**
     * Moves the tiles and redraws the screen. If the board didn't change,
     * the redraw includes a message saying so.
     *
     * @param direction the movement direction
     */
    public void handleMove(String direction) {
        boolean moved = model.moveTiles(direction);

        if (moved) {
            displayGame(null);
        }
        else {
            displayGame(NO_MOVE_MESSAGE);
        }
    }

    /**
     * Clears the screen, then shows the current board, the score and,
     * if there is one, a message underneath.
     *
     * @param message the message to show under the score, or null for none
     */
    private void displayGame(String message) {
        view.clearScreen();
        view.displayBoard(model.getBoard());
        view.displayScore(model.getScore());
        if (message != null) {
            view.displayMessage(message);
        }
    }
}
