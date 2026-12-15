package game.gui;

import javafx.scene.control.Toggle;
import javafx.stage.Stage;

public class StartController {

    private StartView view;
    private Stage stage;

    public StartController(StartView view, Stage stage) {
        this.view = view;
        this.stage = stage;
    }

   
    public void handleStart() {
        Toggle selected = view.getSideToggleGroup().getSelectedToggle();

       
        if (selected == null) {
            view.setStatusMessage("⚠  Please choose a side before starting!");
            return;
        }

        String chosenSide = (String) selected.getUserData(); 
        view.setStatusMessage(""); 
        GameView gameView = new GameView(stage, chosenSide);
    }
}
