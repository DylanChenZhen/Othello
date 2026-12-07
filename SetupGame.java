package othello;

import javafx.scene.layout.Pane;

/**
 * The top-level logic class. It creates the board and the referee, and gives
 * the Controls simple methods for choosing the players and resetting the game.
 * This class creates the board and the methods for choosing the players/other game function.
 */
public class SetupGame {

    private Board board;
    private Referee referee;

    /**
     * Creates the visible board and the referee that runs the turns.
     * @param boardPane the pane the board is drawn on
     */
    public SetupGame(Pane boardPane) {
        this.board = new Board(boardPane);
        this.referee = new Referee(this.board);
    }

    /**
     * Create both players and put them in the care of the ref, which start the game.
     * @param whiteMode 0 for a human, 1-3 for a computer of different level
     * @param blackMode 0 for a human, 1-3 for a computer of different level
     */
    public void setPlayers(int whiteMode, int blackMode) {
        Player whitePlayer = this.createPlayer(whiteMode, Constants.WHITE);
        Player blackPlayer = this.createPlayer(blackMode, Constants.BLACK);
        this.referee.setPlayers(whitePlayer, blackPlayer);
    }

    /**
     * Makes one player. This is the only place that knows whether a player
     * is a human or a computer; everything else just uses the Player interface.
     * @param mode 0 for a human, 1-3 for a computer of that level
     * @param color the color of the pieces this player places
     * @return the new player
     */
    private Player createPlayer(int mode, int color) {
        if (mode == Constants.HUMAN_MODE) {
            return new HumanPlayer(this.referee, this.board, color);
        }
        return new ComputerPlayer(this.referee, this.board, color, mode);
    }

    /**
     * Back to the beginning
     */
    public void reset() {
        this.referee.reset();
    }

    /**
     * Reset label
     * @return the pane holding the referee's labels
     */
    public Pane getLabelPane() {
        return this.referee.getLabelPane();
    }
}
