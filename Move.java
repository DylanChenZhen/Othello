package othello;

/**
 * A square the computer could play on, together with how good the computer
 * thinks that move is. A higher value is better for the player moving.
 */
public class Move {

    private int row;
    private int col;
    private int value;

    /**
     * Stores the square and value of a move.
     * @param row the row of the square
     * @param col the column of the square
     * @param value how good the move is for the player making it
     */
    public Move(int row, int col, int value) {
        this.row = row;
        this.col = col;
        this.value = value;
    }

    /**
     * Returns the row of this move's square.
     * @return the row index
     */
    public int getRow() {
        return this.row;
    }

    /**
     * Returns the column of this move's square.
     * @return the column index
     */
    public int getCol() {
        return this.col;
    }

    /**
     * Returns how good this move is for the player making it.
     * @return the value of the move
     */
    public int getValue() {
        return this.value;
    }
}
