package game.gui;

import game.engine.Role;
import game.engine.monsters.*;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class WinView {

    public WinView(Stage stage, Monster winner, Monster player, Monster opponent) {
        buildUI(stage, winner, player, opponent);
    }

    private void buildUI(Stage stage, Monster winner,
                         Monster player, Monster opponent) {

        boolean playerWon  = winner == player;
        String  roleIcon   = winner.getOriginalRole() == Role.SCARER ? "👻" : "😂";
        String  roleName   = winner.getOriginalRole().toString();
        String  typeIcon   = getTypeIcon(winner);
        String  accentColor = playerWon ? "#f0c040" : "#00ccff";
        String  bgColor     = playerWon ? "#1a1400" : "#001a1a";

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #0a0a14;");

        VBox particles = buildParticles(accentColor);
        root.getChildren().add(particles);

        VBox content = new VBox(24);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(50));
        content.setMaxWidth(600);

        Label gameOverLbl = new Label(playerWon ? "🏆  VICTORY!" : "💀  GAME OVER");
        gameOverLbl.setStyle(
            "-fx-font-size: 52px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + accentColor + ";" +
            "-fx-effect: dropshadow(gaussian," + accentColor + "88,30,0.6,0,0);"
        );

        Label winnerIconLbl = new Label(roleIcon + "  " + typeIcon);
        winnerIconLbl.setStyle("-fx-font-size: 56px;");

        Label winnerNameLbl = new Label(winner.getName());
        winnerNameLbl.setStyle(
            "-fx-font-size: 36px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #ffffff;" +
            "-fx-effect: dropshadow(gaussian,#ffffff44,10,0.3,0,0);"
        );

        Label winnerRoleLbl = new Label(roleName + " — " + getTypeName(winner));
        winnerRoleLbl.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-text-fill: " + accentColor + ";" +
            "-fx-font-style: italic;"
        );

        Label wonLbl = new Label(playerWon
            ? "Your monster won the game!"
            : "Your opponent's monster won the game!");
        wonLbl.setStyle("-fx-font-size: 15px; -fx-text-fill: #aaaacc;");

        HBox energyBox = buildEnergyBox(player, opponent, accentColor);

        Button returnBtn = new Button("↩  Return to Start");
        returnBtn.setStyle(
            "-fx-background-color: " + accentColor + ";" +
            "-fx-text-fill: #0d0d1a;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 36 12 36;" +
            "-fx-background-radius: 30;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian," + accentColor + "88,12,0.4,0,2);"
        );
        returnBtn.setOnMouseEntered(e -> returnBtn.setStyle(
            "-fx-background-color: #ffffff;" +
            "-fx-text-fill: #0d0d1a;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 36 12 36;" +
            "-fx-background-radius: 30;" +
            "-fx-cursor: hand;"
        ));
        returnBtn.setOnMouseExited(e -> returnBtn.setStyle(
            "-fx-background-color: " + accentColor + ";" +
            "-fx-text-fill: #0d0d1a;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 36 12 36;" +
            "-fx-background-radius: 30;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian," + accentColor + "88,12,0.4,0,2);"
        ));
        returnBtn.setOnAction(e -> new StartView(stage));

        VBox card = new VBox(16,
            gameOverLbl,
            winnerIconLbl,
            winnerNameLbl,
            winnerRoleLbl,
            wonLbl,
            energyBox,
            returnBtn
        );
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));
        card.setMaxWidth(560);
        card.setStyle(
            "-fx-background-color: " + bgColor + ";" +
            "-fx-border-color: " + accentColor + ";" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 16;" +
            "-fx-background-radius: 16;" +
            "-fx-effect: dropshadow(gaussian," + accentColor + "44,40,0.3,0,0);"
        );

        content.getChildren().add(card);
        root.getChildren().add(content);

        Scene scene = new Scene(root, 700, 700);
        stage.setTitle("DoorDasH — Game Over");
        stage.setScene(scene);
        stage.show();

        playEntryAnimation(card, gameOverLbl, winnerIconLbl, accentColor);
    }

    private HBox buildEnergyBox(Monster player, Monster opponent, String accentColor) {
        HBox box = new HBox(20);
        box.setAlignment(Pos.CENTER);

        VBox playerBox   = buildEnergyCard(player,   "You",      accentColor);
        VBox opponentBox = buildEnergyCard(opponent,  "Opponent", "#888899");

        Label vsLbl = new Label("VS");
        vsLbl.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #555566;"
        );

        box.getChildren().addAll(playerBox, vsLbl, opponentBox);
        return box;
    }

    private VBox buildEnergyCard(Monster m, String label, String color) {
        VBox box = new VBox(6);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(12, 20, 12, 20));
        box.setStyle(
            "-fx-background-color: #12122a;" +
            "-fx-border-color: " + color + "44;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );

        Label labelLbl = new Label(label);
        labelLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #666677;");

        Label nameLbl = new Label(m.getName());
        nameLbl.setStyle(
            "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + color + ";"
        );

        Label roleLbl = new Label(
            (m.getOriginalRole() == Role.SCARER ? "👻" : "😂") +
            "  " + m.getOriginalRole()
        );
        roleLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #888899;");

        Label energyLbl = new Label("⚡ " + m.getEnergy());
        energyLbl.setStyle(
            "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + color + ";"
        );

        box.getChildren().addAll(labelLbl, nameLbl, roleLbl, energyLbl);
        return box;
    }

    private void playEntryAnimation(VBox card, Label title,
                                    Label icon, String accentColor) {
        card.setOpacity(0);
        card.setTranslateY(60);

        FadeTransition fade = new FadeTransition(Duration.millis(700), card);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(700), card);
        slide.setFromY(60);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition entry = new ParallelTransition(fade, slide);
        entry.play();

        ScaleTransition pulse = new ScaleTransition(Duration.millis(900), icon);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.15);
        pulse.setToY(1.15);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.setInterpolator(Interpolator.EASE_BOTH);

        entry.setOnFinished(e -> pulse.play());

        RotateTransition titleWobble = new RotateTransition(Duration.millis(120), title);
        titleWobble.setFromAngle(-2);
        titleWobble.setToAngle(2);
        titleWobble.setCycleCount(6);
        titleWobble.setAutoReverse(true);
        titleWobble.setDelay(Duration.millis(750));
        titleWobble.play();
    }

    private VBox buildParticles(String accentColor) {
        Pane pane = new Pane();
        pane.setMouseTransparent(true);

        Color color = Color.web(accentColor, 0.3);

        for (int i = 0; i < 18; i++) {
            double size   = 4 + Math.random() * 10;
            double startX = Math.random() * 700;
            double startY = Math.random() * 700;

            Circle c = new Circle(size / 2, color);
            c.setLayoutX(startX);
            c.setLayoutY(startY);
            pane.getChildren().add(c);

            TranslateTransition tt = new TranslateTransition(
                Duration.millis(3000 + Math.random() * 4000), c
            );
            tt.setFromY(0);
            tt.setToY(-(300 + Math.random() * 300));
            tt.setCycleCount(Animation.INDEFINITE);
            tt.setDelay(Duration.millis(Math.random() * 3000));
            tt.setInterpolator(Interpolator.LINEAR);

            FadeTransition ft = new FadeTransition(
                Duration.millis(3000 + Math.random() * 4000), c
            );
            ft.setFromValue(0.6);
            ft.setToValue(0);
            ft.setCycleCount(Animation.INDEFINITE);
            ft.setDelay(Duration.millis(Math.random() * 3000));

            tt.play();
            ft.play();
        }

        VBox wrapper = new VBox(pane);
        wrapper.setPrefSize(700, 700);
        return wrapper;
    }

    private String getTypeIcon(Monster m) {
        if (m instanceof Dasher)      return "💨";
        if (m instanceof Dynamo)      return "⚡";
        if (m instanceof MultiTasker) return "🔄";
        if (m instanceof Schemer)     return "🎭";
        return "❓";
    }

    private String getTypeName(Monster m) {
        if (m instanceof Dasher)      return "Dasher";
        if (m instanceof Dynamo)      return "Dynamo";
        if (m instanceof MultiTasker) return "MultiTasker";
        if (m instanceof Schemer)     return "Schemer";
        return "Unknown";
    }
}