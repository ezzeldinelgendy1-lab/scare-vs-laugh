package game.gui;

import game.engine.cards.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class CardDrawnView {

   
    public static void show(Stage owner, Card card, String monsterName) {

        Stage popup = new Stage();
        popup.initOwner(owner);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);
        popup.setTitle("Card Drawn!");

        String typeIcon   = getTypeIcon(card);
        String typeName   = getTypeName(card);
        String typeColor  = getTypeColor(card);
        String effectText = getEffectText(card);
        boolean isLucky   = card.isLucky();

        Label luckyBadge = new Label(isLucky ? "✨ Lucky Card!" : "💀 Unlucky Card!");
        luckyBadge.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + (isLucky ? "#55ff88" : "#ff5555") + ";" +
            "-fx-background-color: " + (isLucky ? "#0a2a1a" : "#2a0a0a") + ";" +
            "-fx-padding: 4 12 4 12;" +
            "-fx-background-radius: 12;"
        );

        Label drawnBy = new Label("🃏  " + monsterName + " drew a card!");
        drawnBy.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #aaaacc;"
        );

        Label cardIcon = new Label(typeIcon);
        cardIcon.setStyle("-fx-font-size: 48px;");

        Label cardName = new Label(card.getName());
        cardName.setStyle(
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + typeColor + ";"
        );

        Label cardType = new Label(typeName);
        cardType.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: " + typeColor + ";" +
            "-fx-background-color: #1a1a2e;" +
            "-fx-padding: 3 10 3 10;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: " + typeColor + ";" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;"
        );

        Label descLabel = new Label(card.getDescription());
        descLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #ccccee;" +
            "-fx-wrap-text: true;" +
            "-fx-text-alignment: center;"
        );
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(340);

        Label effectLabel = new Label(effectText);
        effectLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + typeColor + ";" +
            "-fx-wrap-text: true;" +
            "-fx-text-alignment: center;" +
            "-fx-background-color: #12122a;" +
            "-fx-padding: 8 16 8 16;" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: " + typeColor + "44;" +
            "-fx-border-radius: 6;"
        );
        effectLabel.setWrapText(true);
        effectLabel.setMaxWidth(340);

        Button okBtn = new Button("OK  —  Continue");
        okBtn.setStyle(
            "-fx-background-color: " + typeColor + ";" +
            "-fx-text-fill: #0d0d1a;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 32 10 32;" +
            "-fx-background-radius: 24;" +
            "-fx-cursor: hand;"
        );
        okBtn.setOnAction(e -> popup.close());

        VBox content = new VBox(12,
            drawnBy,
            luckyBadge,
            cardIcon,
            cardName,
            cardType,
            new javafx.scene.control.Separator(),
            descLabel,
            effectLabel,
            okBtn
        );
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(28));
        content.setStyle(
            "-fx-background-color: #0d0d1a;" +
            "-fx-border-color: " + typeColor + ";" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;"
        );
        content.setMaxWidth(400);

        Scene scene = new Scene(content, 420, 480);
        scene.setFill(null);
        popup.setScene(scene);
        popup.centerOnScreen();
        popup.showAndWait();
    }

    private static String getTypeIcon(Card card) {
        if (card instanceof ConfusionCard)   return "🔀";
        if (card instanceof EnergyStealCard) return "⚡";
        if (card instanceof ShieldCard)      return "🛡";
        if (card instanceof StartOverCard)   return "🔄";
        if (card instanceof SwapperCard)     return "🔃";
        return "🃏";
    }

    private static String getTypeName(Card card) {
        if (card instanceof ConfusionCard)   return "Confusion Card";
        if (card instanceof EnergyStealCard) return "Energy Steal Card";
        if (card instanceof ShieldCard)      return "Shield Card";
        if (card instanceof StartOverCard)   return "Start Over Card";
        if (card instanceof SwapperCard)     return "Swap Card";
        return "Mystery Card";
    }

    private static String getTypeColor(Card card) {
        if (card instanceof ConfusionCard)   return "#ff88ff"; // pink
        if (card instanceof EnergyStealCard) return "#ffaa33"; // orange
        if (card instanceof ShieldCard)      return "#44aaff"; // blue
        if (card instanceof StartOverCard)   return "#ff5555"; // red
        if (card instanceof SwapperCard)     return "#55ff88"; // green
        return "#f0c040";
    }

    private static String getEffectText(Card card) {
        if (card instanceof ConfusionCard) {
            ConfusionCard c = (ConfusionCard) card;
            return "🔀 Both monsters swap roles for " +
                   c.getDuration() + " turn(s)!";
        }
        if (card instanceof EnergyStealCard) {
            EnergyStealCard c = (EnergyStealCard) card;
            return "⚡ Steals " + c.getEnergy() +
                   " energy from the opponent!";
        }
        if (card instanceof ShieldCard) {
            return "🛡 You are now shielded!\n" +
                   "The next energy loss will be blocked.";
        }
        if (card instanceof StartOverCard) {
            StartOverCard c = (StartOverCard) card;
            return c.isLucky()
                ? "🔄 Opponent is sent back to cell 0!"
                : "🔄 You are sent back to cell 0!";
        }
        if (card instanceof SwapperCard) {
            return "🔃 If you are behind the opponent,\n" +
                   "your positions are swapped!";
        }
        return "Effect applied!";
    }
}
