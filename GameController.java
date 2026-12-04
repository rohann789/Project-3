
/**
 * Controls the 2048 game by connecting the
 * GameModel and ConsoleView classes.
 *
 * @author Rohan
 * @version Nov 13, 2026
 */
public class GameController {

    /** Shown when the player types something other than W, A, S, D, or U. */
    public static final String INVALID_MESSAGE =
        "Invalid move. Please enter W, A, S, D, or U to undo.";
    /** Shown when the player presses U before making any move. */
    public static final String NOTHING_TO_UNDO_MESSAGE =
        "Nothing to undo yet.";
    /** Shown when the player chooses to keep playing after 2048. */
    public static final String ENDLESS_MESSAGE =
        "Endless mode: keep going until no moves are left!";
    /** Shown when the player chooses to stop after 2048. */
    public static final String THANKS_MESSAGE = "Thanks for playing!";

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
     * Starts the game and keeps running until the player loses, the input
     * ends, or the player wins and chooses to stop. When the player first
     * reaches 2048 they are asked whether to keep playing (endless mode).
     */
    public void startGame() {
        model.initializeBoard();

        view.displayMessage("Welcome to 2048!");
        view.displayMessage(
            "Use W, A, S, D to move tiles. Enter U to undo your last move.");

        displayGame();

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
                view.displayMessage(ENDLESS_MESSAGE);
            }

            String input = view.getInput();

            // Stop if input has ended.
            if (input == null) {
                view.displayMessage("Game ended.");
                return;
            }

            processMove(input);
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
     * Checks the player's input before
     * passing it to the model.
     *
     * @param input the player's command
     */
    public void processMove(String input) {
        if (input == null) {
            view.displayMessage("Invalid input.");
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
            view.displayMessage(INVALID_MESSAGE);
        }
    }

    /**
     * Undoes the last move and redraws the board, or tells the player
     * there is nothing to undo.
     */
    public void handleUndo() {
        if (model.undo()) {
            displayGame();
        }
        else {
            view.displayMessage(NOTHING_TO_UNDO_MESSAGE);
        }
    }

    /**
     * Moves the tiles and updates the screen
     * if the board changed.
     *
     * @param direction the movement direction
     */
    public void handleMove(String direction) {
        boolean moved = model.moveTiles(direction);

        if (moved) {
            displayGame();
        }
        else {
            view.displayMessage(
                "No tiles moved. Try another direction.");
        }
    }

    /**
     * Displays the current board and score.
     */
    private void displayGame() {
        view.clearScreen();
        view.displayBoard(model.getBoard());
        view.displayScore(model.getScore());
    }
}
