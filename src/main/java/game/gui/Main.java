package game.gui;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    public void start(Stage primaryStage) {
        new StartView(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
