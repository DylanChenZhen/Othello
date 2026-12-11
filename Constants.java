package othello;

import javafx.scene.paint.Color;

/**
 * Stores the sizes, colors, and spacing used by the preview.
 */
public class Constants {

    public static final int WHITE = 0;
    public static final int BLACK = 1;
    public static final int EMPTY = -1;
    public static final int CONTROLS_PANE_WIDTH = 250;

    public static final int BOARD_SIZE = 8; // Squares per row and per column.
    public static final int SQUARE_SIZE = 70;
    public static final int PIECE_SIZE = 60;
    public static final int BOARD_WIDTH = BOARD_SIZE * SQUARE_SIZE;
    public static final double MOVE_DELAY = 0.5; // Seconds before each player moves.

    public static final Color SQUARE_COLOR = Color.SEAGREEN;
    public static final Color VALID_MOVE_COLOR = Color.KHAKI;
    public static final Color LINE_COLOR = Color.BLACK;

    // Both arrays are indexed by piece color, so WHITE is Ben and BLACK is Tom.
    public static final String[] PLAYER_NAMES = {"Ben (White)", "Tom (Black)"};
    public static final String[] PIECE_IMAGES = {"ben_othello_piece.png",
            "tom_othello_piece.png"};

    public static final String[] COLOR_NAMES = {"White", "Black"};

    public static final int HUMAN_MODE = 0; // Menu modes 1-3 are computer levels.
    public static final int MAX_COMPUTER_LEVEL = 3;
    public static final int LABEL_SPACING = 10;

    // Spacing for the controls menu on the right of the window.
    public static final int CONTROLS_PADDING = 10;
    public static final int CONTROLS_SPACING = 30;
    public static final int MENU_SPACING = 10;
    public static final int NO_SQUARE = -1; // Row and column of a move with no square.

    // Value of a finished game to its winner, larger than any sum of weights.
    public static final int WIN_VALUE = 100000;

    // Corners are the best squares and the squares next to them are the worst.
    public static final int[][] BOARD_WEIGHTS = {
            {200, -70, 30, 25, 25, 30, -70, 200},
            {-70, -100, -10, -10, -10, -10, -100, -70},
            {30, -10, 2, 2, 2, 2, -10, 30},
            {25, -10, 2, 2, 2, 2, -10, 25},
            {25, -10, 2, 2, 2, 2, -10, 25},
            {30, -10, 2, 2, 2, 2, -10, 30},
            {-70, -100, -10, -10, -10, -10, -100, -70},
            {200, -70, 30, 25, 25, 30, -70, 200}};
}
