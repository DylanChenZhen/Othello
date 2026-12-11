package othello;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

/**
 * Sets up the game menu on the right of the window. The user picks a human
 * or a computer level for each color, then applies the settings, resets the
 * game, or quits. Controls only talks to the game through SetupGame.
 */
public class Controls {

    private SetupGame game;
    private VBox controlsPane;

    // Indexed by color, then by mode: 0 is human and 1-3 are computer levels.
    private RadioButton[][] modeButtons;

    /**
     * Builds the menu: instructions, the referee's labels, the player
     * choices, and the game buttons.
     * @param game the game that the menu controls
     */
    public Controls(SetupGame game) {
        this.game = game;

        this.controlsPane = new VBox(Constants.CONTROLS_SPACING);
        this.controlsPane.setPadding(new Insets(Constants.CONTROLS_PADDING));
        this.controlsPane.setAlignment(Pos.CENTER);

        this.controlsPane.getChildren().add(
                new Label("Select options, then press Apply Settings"));
        // The score and turn labels belong to the Referee, which keeps them updated.
        this.controlsPane.getChildren().add(this.game.getLabelPane());

        this.setupPlayersMenu();
        this.setupGameButtons();
    }

    /**
     * Returns the controls menu so the PaneOrganizer can add it to the root pane.
     * @return the pane holding the whole menu
     */
    public Pane getPane() {
        return this.controlsPane;
    }

    /**
     * Puts the White and Black player menus side by side.
     */
    private void setupPlayersMenu() {
        this.modeButtons = new RadioButton[Constants.COLOR_NAMES.length][];

        HBox playersMenu = new HBox(Constants.MENU_SPACING,
                this.createPlayerMenu(Constants.WHITE),
                this.createPlayerMenu(Constants.BLACK));
        playersMenu.setAlignment(Pos.CENTER);

        this.controlsPane.getChildren().add(playersMenu);
    }

    /**
     * Makes one color's menu: its name above one radio button per mode.
     * Human is selected to begin with.
     * @param color the color this menu chooses a player for
     * @return the menu for that color
     */
    private VBox createPlayerMenu(int color) {
        VBox playerMenu = new VBox(Constants.MENU_SPACING);
        playerMenu.setPrefWidth(Constants.CONTROLS_PANE_WIDTH / 2);
        playerMenu.setAlignment(Pos.CENTER);
        playerMenu.getChildren().add(new Label(Constants.COLOR_NAMES[color]));

        ToggleGroup toggleGroup = new ToggleGroup();
        RadioButton[] buttons = new RadioButton[Constants.MAX_COMPUTER_LEVEL + 1];
        for (int mode = 0; mode < buttons.length; mode++) {
            // Trailing spaces keep the buttons the same width so they line up.
            String text = "Computer " + mode + "  ";
            if (mode == Constants.HUMAN_MODE) {
                text = "Human         ";
            }
            buttons[mode] = new RadioButton(text);
            buttons[mode].setToggleGroup(toggleGroup);
            playerMenu.getChildren().add(buttons[mode]);
        }
        buttons[Constants.HUMAN_MODE].setSelected(true);
        this.modeButtons[color] = buttons;

        return playerMenu;
    }

    /**
     * Adds the Apply Settings, Reset and Quit buttons. None of them can take
     * keyboard focus.
     */
    private void setupGameButtons() {
        Button applySettingsButton = new Button("Apply Settings");
        applySettingsButton.setOnAction((ActionEvent e) -> this.applySettings());

        Button resetButton = new Button("Reset");
        resetButton.setOnAction((ActionEvent e) -> this.game.reset());

        Button quitButton = new Button("Quit");
        quitButton.setOnAction((ActionEvent e) -> Platform.exit());

        for (Button button : new Button[] {applySettingsButton, resetButton, quitButton}) {
            button.setFocusTraversable(false);
            this.controlsPane.getChildren().add(button);
        }
    }

    /**
     * Gives the game the mode selected for each color. This starts the game,
     * or continues it with the new players.
     */
    private void applySettings() {
        this.game.setPlayers(this.getSelectedMode(Constants.WHITE),
                this.getSelectedMode(Constants.BLACK));
    }

    /**
     * Finds which mode is selected in one color's menu.
     * @param color the color whose menu to check
     * @return 0 for a human, 1-3 for a computer of that level
     */
    private int getSelectedMode(int color) {
        RadioButton[] buttons = this.modeButtons[color];
        for (int mode = 0; mode < buttons.length; mode++) {
            if (buttons[mode].isSelected()) {
                return mode;
            }
        }
        return Constants.HUMAN_MODE;
    }
}
