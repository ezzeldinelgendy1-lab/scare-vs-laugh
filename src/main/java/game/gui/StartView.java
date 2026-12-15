package game.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

public class StartView {

    private Stage stage;
    private StartController controller;

    private ToggleGroup sideToggleGroup;
    private Button startButton;
    private Label statusLabel;

    public StartView(Stage stage) {
        this.stage = stage;
        this.controller = new StartController(this, stage);
        buildUI();
    }

    private void buildUI() {
       
        VBox root = new VBox(30);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(50));
        root.setStyle(
            "-fx-background-color: #0d0d1a;" 
        );

        Label title = new Label("DoorDasH");
        title.setStyle(
            "-fx-font-size: 52px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #f0c040;" +  
            "-fx-effect: dropshadow(gaussian, #f0c04088, 20, 0.5, 0, 0);"
        );

        Label subtitle = new Label("Scare vs Laugh Touchdown");
        subtitle.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-text-fill: #aaaacc;" +
            "-fx-font-style: italic;"
        );

        Label sideLabel = new Label("Choose Your Side:");
        sideLabel.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #ffffff;"
        );

        sideToggleGroup = new ToggleGroup();

        RadioButton scarerBtn = new RadioButton("👻  SCARER");
        scarerBtn.setToggleGroup(sideToggleGroup);
        scarerBtn.setUserData("SCARER");
        scarerBtn.setStyle(styleRadioButton("#8855ff")); // purple for Scarer

        RadioButton laugherBtn = new RadioButton("😂  LAUGHER");
        laugherBtn.setToggleGroup(sideToggleGroup);
        laugherBtn.setUserData("LAUGHER");
        laugherBtn.setStyle(styleRadioButton("#ff8800")); // orange for Laugher

        HBox sideBox = new HBox(40, scarerBtn, laugherBtn);
        sideBox.setAlignment(Pos.CENTER);

        
        statusLabel = new Label("");
        statusLabel.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #ff5555;"
        );

        startButton = new Button("▶  Start Game");
        startButton.setStyle(
            "-fx-background-color: #f0c040;" +
            "-fx-text-fill: #0d0d1a;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 40 12 40;" +
            "-fx-background-radius: 30;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, #f0c04088, 10, 0.4, 0, 2);"
        );

        startButton.setOnMouseEntered(e -> startButton.setStyle(
            "-fx-background-color: #ffd966;" +
            "-fx-text-fill: #0d0d1a;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 40 12 40;" +
            "-fx-background-radius: 30;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, #f0c040bb, 16, 0.5, 0, 3);"
        ));
        startButton.setOnMouseExited(e -> startButton.setStyle(
            "-fx-background-color: #f0c040;" +
            "-fx-text-fill: #0d0d1a;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 40 12 40;" +
            "-fx-background-radius: 30;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, #f0c04088, 10, 0.4, 0, 2);"
        ));

        startButton.setOnAction(e -> controller.handleStart());

        TitledPane instructionsPane = buildInstructionsPane();

        root.getChildren().addAll(
            title,
            subtitle,
            new Separator(),
            sideLabel,
            sideBox,
            statusLabel,
            startButton,
            new Separator(),
            instructionsPane
        );

        for (javafx.scene.Node node : root.getChildren()) {
            if (node instanceof Separator) {
                ((Separator) node).setStyle("-fx-background-color: #333355;");
            }
        }

        Scene scene = new Scene(root, 700, 750);
        stage.setTitle("DoorDasH: Scare vs Laugh Touchdown");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
    }

    private TitledPane buildInstructionsPane() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        content.setStyle("-fx-background-color: #1a1a2e;");

        String[] instructions = {
            "🎯  Objective: Be the first monster to reach cell 100 with the highest energy.",
            "🎲  Each turn: optionally activate your powerup, then roll the dice.",
            "👣  Move your monster forward by the dice result.",
            "🚪  Door Cells: gain energy if your role matches the door type.",
            "🃏  Card Cells: draw a card and apply its effect.",
            "👾  Monster Cells: interact with the stationed monster.",
            "🌀  Conveyor Belts: get pushed forward or backward.",
            "🧦  Contamination Socks: swap roles with your opponent.",
            "⚡  Powerups: each monster type has a unique special ability.",
            "🛡️  Shields block incoming energy loss once.",
            "❄️  Freeze skips your next turn.",
            "🔀  Confusion swaps your role temporarily.",
            "🏆  Win by reaching or passing cell 100 first!"
        };

        for (String line : instructions) {
            Label lbl = new Label(line);
            lbl.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #ccccee;" +
                "-fx-padding: 2 0 2 0;"
            );
            lbl.setWrapText(true);
            content.getChildren().add(lbl);
        }

        TitledPane pane = new TitledPane("📖  How to Play", content);
        pane.setExpanded(false); 
        pane.setStyle(
            "-fx-text-fill: #f0c040;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-color: #1a1a2e;" +
            "-fx-border-color: #333355;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );
        return pane;
    }

    private String styleRadioButton(String color) {
        return
            "-fx-font-size: 16px;" +
            "-fx-text-fill: " + color + ";" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;";
    }

   

    public ToggleGroup getSideToggleGroup() {
        return sideToggleGroup;
    }

    public void setStatusMessage(String message) {
        statusLabel.setText(message);
    }

    public Stage getStage() {
        return stage;
    }
}
