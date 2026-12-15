package game.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class InvalidActionView {

    public static void show(Stage owner, String title, String reason) {
        Stage popup = new Stage();
        popup.initOwner(owner);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);

        Label iconLabel = new Label("⚠");
        iconLabel.setStyle(
            "-fx-font-size: 40px;" +
            "-fx-text-fill: #ff5555;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #ff5555;"
        );

        Label reasonLabel = new Label(reason);
        reasonLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #ccccee;" +
            "-fx-wrap-text: true;" +
            "-fx-text-alignment: center;"
        );
        reasonLabel.setWrapText(true);
        reasonLabel.setMaxWidth(320);

        Label hintLabel = new Label("Please choose a different action to continue.");
        hintLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #888899;" +
            "-fx-wrap-text: true;" +
            "-fx-text-alignment: center;"
        );
        hintLabel.setWrapText(true);
        hintLabel.setMaxWidth(320);

        Button okBtn = new Button("OK  —  Go Back");
        okBtn.setStyle(
            "-fx-background-color: #ff5555;" +
            "-fx-text-fill: #ffffff;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 8 28 8 28;" +
            "-fx-background-radius: 20;" +
            "-fx-cursor: hand;"
        );
        okBtn.setOnAction(e -> popup.close());

        okBtn.setOnMouseEntered(e -> okBtn.setStyle(
            "-fx-background-color: #ff7777;" +
            "-fx-text-fill: #ffffff;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 8 28 8 28;" +
            "-fx-background-radius: 20;" +
            "-fx-cursor: hand;"
        ));
        okBtn.setOnMouseExited(e -> okBtn.setStyle(
            "-fx-background-color: #ff5555;" +
            "-fx-text-fill: #ffffff;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 8 28 8 28;" +
            "-fx-background-radius: 20;" +
            "-fx-cursor: hand;"
        ));

        VBox content = new VBox(14,
            iconLabel,
            titleLabel,
            reasonLabel,
            hintLabel,
            okBtn
        );
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(30));
        content.setStyle(
            "-fx-background-color: #0d0d1a;" +
            "-fx-border-color: #ff5555;" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;"
        );

        Scene scene = new Scene(content, 400, 320);
        scene.setFill(null);
        popup.setScene(scene);
        popup.centerOnScreen();
        popup.showAndWait();
    }
}
