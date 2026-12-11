package othello;

/**
 * The different level determine how many move ahead the computer look
 */
public class ComputerPlayer implements Player {

    private Referee referee;
    private Board board;
    private int color;
    private int level;

    /**
     * Stores what the player needs in order to move.
     * @param referee the referee to tell when the turn is over
     * @param board the board to place pieces on
     * @param color the color of this player's pieces
     * @param level how many moves ahead to look
     */
    public ComputerPlayer(Referee referee, Board board, int color, int level) {
        this.referee = referee;
        this.board = board;
        this.color = color;
        this.level = level;
    }

    /**
     * Finds the best move, makes it on the real board, and ends the turn.
     */
    @Override
    public void makeMove() {
        Move bestMove = this.getBestMove(this.board, this.level, this.color);
        this.board.makeMove(bestMove.getRow(), bestMove.getCol(), this.color);
        this.referee.turnOver();
    }

    /**
     * recursive MiniMax method used by every level. It tries each valid
     * move on a copy of the board. At the last level it scores the copy with
     * the board weights; otherwise it asks what the opponent's best reply is
     * worth and negates it, because what is good for them is bad for me.
     * @param board the board to search from, which is never changed
     * @param level how many more moves to look ahead (1 is the base case)
     * @param color the player whose turn it is on this board
     * @return the best move for that player, with its value
     */
    private Move getBestMove(Board board, int level, int color) {
        int opponent = board.getOpponent(color);

        // A finished game is worth more (or less) than any unfinished board.
        if (board.isGameOver()) {
            int difference = board.countPieces(color) - board.countPieces(opponent);
            if (difference > 0) {
                return this.noSquareMove(Constants.WIN_VALUE);
            } else if (difference < 0) {
                return this.noSquareMove(-Constants.WIN_VALUE);
            }
            return this.noSquareMove(0);
        }

        // With no valid move the turn is skipped, so the opponent moves next.
        if (!board.hasValidMove(color)) {
            if (level == 1) {
                return this.noSquareMove(board.evaluate(color));
            }
            return this.noSquareMove(
                    -this.getBestMove(board, level - 1, opponent).getValue());
        }

        Move bestMove = null;
        for (int row = 0; row < Constants.BOARD_SIZE; row++) {
            for (int col = 0; col < Constants.BOARD_SIZE; col++) {
                if (board.isValidMove(row, col, color)) {
                    Board testBoard = new Board(board);
                    testBoard.makeMove(row, col, color);
                    int value;
                    if (level == 1) {
                        value = testBoard.evaluate(color);
                    } else {
                        value = -this.getBestMove(testBoard, level - 1, opponent).getValue();
                    }
                    if (bestMove == null || value >= bestMove.getValue()) {
                        bestMove = new Move(row, col, value);
                    }
                }
            }
        }
        return bestMove;
    }

    /**
     * Make a move that has a value
     * @param value how good the board is for the player
     * @return a move with a value but no square
     */
    private Move noSquareMove(int value) {
        return new Move(Constants.NO_SQUARE, Constants.NO_SQUARE, value);
    }
}
