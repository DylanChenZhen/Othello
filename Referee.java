package othello;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Runs the turn taking
 */
public class Referee {

    private Board board;
    private Player[] players; // Indexed by color; null until settings are applied.
    private int currentColor;
    private Timeline timeline;
    private Label scoreLabel;
    private Label turnLabel;
    private VBox labelPane;

    /**
     * Sets up the labels and the timeline, then waits for players.
     * @param board the board the game is played on
     */
    public Referee(Board board) {
        this.board = board;
        this.scoreLabel = new Label();
        this.turnLabel = new Label();
        this.labelPane = new VBox(Constants.LABEL_SPACING, this.scoreLabel, this.turnLabel);
        this.labelPane.setAlignment(Pos.CENTER);

        this.timeline = new Timeline(new KeyFrame(Duration.seconds(Constants.MOVE_DELAY),
                (ActionEvent event) -> this.startTurn()));
        this.timeline.setCycleCount(Timeline.INDEFINITE);
        this.reset();
    }

    /**
     * Call player to take turn
     */
    private void startTurn() {
        this.timeline.stop();
        this.players[this.currentColor].makeMove();
    }

    /**
     * Update the label after a turn is over
     */
    public void turnOver() {
        int opponent = this.board.getOpponent(this.currentColor);
        this.updateScore();
        if (this.board.isGameOver()) {
            this.announceWinner();
        } else {
            if (this.board.hasValidMove(opponent)) {
                this.currentColor = opponent;
                this.showTurn("");
            } else {
                this.showTurn(Constants.PLAYER_NAMES[opponent] + " has no moves.\n");
            }
            this.timeline.play();
        }
    }

    /**
     * Swaps in new players and carries on from the current board, so this
     * both starts a new game and changes the players in the middle of one.
     * @param whitePlayer the player placing white pieces
     * @param blackPlayer the player placing black pieces
     */
    public void setPlayers(Player whitePlayer, Player blackPlayer) {
        // Cancel the old player's turn in case it was a human waiting to click.
        this.timeline.stop();
        this.board.unlisten();
        this.players = new Player[] {whitePlayer, blackPlayer};
        if (!this.board.isGameOver()) {
            this.showTurn("");
            this.timeline.play();
        }
    }

    /**
     * Stops the game and puts the board and labels back to the start.
     */
    public void reset() {
        this.timeline.stop();
        this.board.unlisten();
        this.board.reset();
        this.players = null;
        this.currentColor = Constants.WHITE;
        this.updateScore();
        this.turnLabel.setText("Press Apply Settings to start");
    }

    /**
     * Shows whose turn it is.
     * @param prefix text to show before the turn, such as a skipped-turn notice
     */
    private void showTurn(String prefix) {
        this.turnLabel.setText(prefix + "Turn: " + Constants.PLAYER_NAMES[this.currentColor]);
    }

    /**
     * Shows how many pieces each player has on the board.
     */
    private void updateScore() {
        this.scoreLabel.setText(
                Constants.PLAYER_NAMES[Constants.WHITE] + ": "
                + this.board.countPieces(Constants.WHITE) + "\n"
                + Constants.PLAYER_NAMES[Constants.BLACK] + ": "
                + this.board.countPieces(Constants.BLACK));
    }

    /**
     * Shows who won, which is whoever has more pieces once nobody can move.
     */
    private void announceWinner() {
        int whiteCount = this.board.countPieces(Constants.WHITE);
        int blackCount = this.board.countPieces(Constants.BLACK);
        if (whiteCount == blackCount) {
            this.turnLabel.setText("Game over: it's a tie!");
        } else {
            int winner = Constants.BLACK;
            if (whiteCount > blackCount) {
                winner = Constants.WHITE;
            }
            this.turnLabel.setText("Game over: " + Constants.PLAYER_NAMES[winner] + " wins!");
        }
    }

    /**
     * Returns the score and turn labels so they can be added to the menu.
     * @return the pane holding both labels
     */
    public Pane getLabelPane() {
        return this.labelPane;
    }
}
