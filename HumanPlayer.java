package othello;

/**
 * Human player
 */
public class HumanPlayer implements Player {

    private Referee referee;
    private Board board;
    private int color;

    /**
     * Stores the needed move
     * @param referee the referee to tell when the turn is over
     * @param board the board to place pieces on
     * @param color the color of this player's pieces
     */
    public HumanPlayer(Referee referee, Board board, int color) {
        this.referee = referee;
        this.board = board;
        this.color = color;
    }

    /**
     * Show the valid move
     */
    @Override
    public void makeMove() {
        this.board.listen(this, this.color);
    }

    /**
     * Invalid move are ignored, and valid move are shown
     * @param row the row of the clicked square
     * @param col the column of the clicked square
     */
    public void onSquareClicked(int row, int col) {
        if (this.board.isValidMove(row, col, this.color)) {
            // Stop listening first so extra clicks cannot make a second move.
            this.board.unlisten();
            this.board.makeMove(row, col, this.color);
            this.referee.turnOver();
        }
    }
}
