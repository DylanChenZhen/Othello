package othello;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * This start the JavaFX and setup the window.
 * The PaneOrganizer will be in charge of everything that being rendered.
 */
public class App extends Application {

    /**
     * Setup code
     * @param stage the application's main window
     */
    @Override
    public void start(Stage stage) {
        PaneOrganizer organizer = new PaneOrganizer();
        Scene scene = new Scene(organizer.getRoot());
        stage.setTitle("Othello");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] argv) {
        // Launch is inherited from Application
        launch(argv);
    }
}
