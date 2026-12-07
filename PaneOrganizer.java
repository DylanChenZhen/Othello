package othello;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;

/**
 * The class that handle the window
 * The board will be in the center while the control menu lay on the right.
 */
public class PaneOrganizer {

    private BorderPane root;

    /**
     * Create the board
     */
    public PaneOrganizer() {
        this.root = new BorderPane();

        Pane boardPane = new Pane();
        boardPane.setPrefSize(Constants.BOARD_WIDTH, Constants.BOARD_WIDTH);
        this.root.setCenter(boardPane);

        SetupGame game = new SetupGame(boardPane);
        Controls controls = new Controls(game);
        this.root.setRight(controls.getPane());
    }

    /**
     * Returns the root pane for the application scene.
     * @return the layout containing the board and the controls
     */
    public BorderPane getRoot() {
        return this.root;
    }
}
