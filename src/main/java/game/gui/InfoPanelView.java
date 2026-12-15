package game.gui;

import game.engine.monsters.Monster;
import game.engine.cards.Card;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;

public class InfoPanelView {

    private VBox  root;

    private Label turnNumberLabel;
    private Label currentMonsterLabel;
    private Label opponentMonsterLabel;
    private Label diceLabel;
    private Label cardNameLabel;
    private Label cardEffectLabel;
    private VBox  cardBox;
    private Label freezeLabel;
    private VBox       logBox;
    private ScrollPane logScroll;
    private int turnNumber = 1;
    
    public InfoPanelView() {
        buildUI();
    }

    private void buildUI() {
        root = new VBox(10);
        root.setPadding(new Insets(12));
        root.setStyle(
            "-fx-background-color: #1a1a2e;" +
            "-fx-border-color: #333355;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-min-width: 220px;" +
            "-fx-max-width: 220px;"
        );

        Label title = new Label("📊  Game Info");
        title.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #f0c040;"
        );

        turnNumberLabel = new Label("Turn: 1");
        turnNumberLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #ffffff;" +
            "-fx-padding: 4 8 4 8;" +
            "-fx-background-color: #2a2a4e;" +
            "-fx-background-radius: 4;"
        );

        Label playerTitle = new Label("Current Turn:");
        playerTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #888899;");

        currentMonsterLabel = new Label("—");
        currentMonsterLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #f0c040;" +
            "-fx-wrap-text: true;"
        );
        currentMonsterLabel.setWrapText(true);

        Label opponentTitle = new Label("Opponent:");
        opponentTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #888899;");

        opponentMonsterLabel = new Label("—");
        opponentMonsterLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #00ccff;" +
            "-fx-wrap-text: true;"
        );
        opponentMonsterLabel.setWrapText(true);

        Label diceTitle = new Label("Last Dice Roll:");
        diceTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #888899;");

        diceLabel = new Label("—");
        diceLabel.setStyle(
            "-fx-font-size: 22px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #f0c040;"
        );

        freezeLabel = new Label("");
        freezeLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #88ddff;" +
            "-fx-padding: 6 10 6 10;" +
            "-fx-background-color: #0a2a3a;" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: #2288aa;" +
            "-fx-border-radius: 6;"
        );
        freezeLabel.setWrapText(true);
        freezeLabel.setMaxWidth(200);
        freezeLabel.setVisible(false);
        freezeLabel.setManaged(false);

        Label cardTitle = new Label("Card Drawn:");
        cardTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #888899;");

        cardNameLabel = new Label("");
        cardNameLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #88ffaa;"
        );
        cardNameLabel.setWrapText(true);

        cardEffectLabel = new Label("");
        cardEffectLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #aaffcc;" +
            "-fx-wrap-text: true;"
        );
        cardEffectLabel.setWrapText(true);
        cardEffectLabel.setMaxWidth(200);

        cardBox = new VBox(4, cardTitle, cardNameLabel, cardEffectLabel);
        cardBox.setPadding(new Insets(8));
        cardBox.setStyle(
            "-fx-background-color: #0a2a1a;" +
            "-fx-border-color: #1a6b3c;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;"
        );
        cardBox.setVisible(false);
        cardBox.setManaged(false);

        Label logTitle = new Label("📜  Event Log");
        logTitle.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #888899;" +
            "-fx-padding: 6 0 2 0;"
        );

        logBox = new VBox(4);
        logBox.setPadding(new Insets(4));

        logScroll = new ScrollPane(logBox);
        logScroll.setFitToWidth(true);
        logScroll.setPrefHeight(180);
        logScroll.setStyle(
            "-fx-background-color: #0d0d1a;" +
            "-fx-border-color: #333355;" +
            "-fx-border-radius: 4;"
        );
        logScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        root.getChildren().addAll(
            title,
            turnNumberLabel,
            makeSeparator(),
            playerTitle,
            currentMonsterLabel,
            opponentTitle,
            opponentMonsterLabel,
            makeSeparator(),
            diceTitle,
            diceLabel,
            freezeLabel,
            makeSeparator(),
            cardBox,
            logTitle,
            logScroll
        );
    }

    public void updateTurn(Monster current, Monster opponent, boolean isPlayerTurn) {
        turnNumberLabel.setText("Turn: " + turnNumber);

        String currentColor = isPlayerTurn ? "#f0c040" : "#00ccff";
        String oppColor     = isPlayerTurn ? "#00ccff" : "#f0c040";

        currentMonsterLabel.setText(
            (isPlayerTurn ? "⚔ " : "🤖 ") +
            current.getName() + " (" + current.getRole() + ")"
        );
        currentMonsterLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + currentColor + ";" +
            "-fx-wrap-text: true;"
        );

        opponentMonsterLabel.setText(
            opponent.getName() + " (" + opponent.getRole() + ")"
        );
        opponentMonsterLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + oppColor + ";" +
            "-fx-wrap-text: true;"
        );

        hideFreezeIndicator();
        hideCard();
        diceLabel.setText("—");
    }

    public void showDiceResult(int roll) {
        String[] faces = {"", "⚀", "⚁", "⚂", "⚃", "⚄", "⚅"};
        diceLabel.setText(faces[roll] + "  " + roll);
        addLog("🎲 Rolled: " + roll);
    }

    public void showCardDrawn(String monsterName, Card card) {
        cardNameLabel.setText("🃏 " + card.getName());
        cardEffectLabel.setText(card.getDescription());
        cardBox.setVisible(true);
        cardBox.setManaged(true);
        addLog("🃏 " + monsterName + " drew: " + card.getName());
    }

    public void hideCard() {
        cardBox.setVisible(false);
        cardBox.setManaged(false);
        cardNameLabel.setText("");
        cardEffectLabel.setText("");
    }

    public void showFreezeIndicator(String monsterName) {
        freezeLabel.setText("❄  " + monsterName + " is FROZEN!\nTurn skipped.");
        freezeLabel.setVisible(true);
        freezeLabel.setManaged(true);
        addLog("❄ " + monsterName + " turn skipped (Frozen)");
    }

    public void hideFreezeIndicator() {
        freezeLabel.setVisible(false);
        freezeLabel.setManaged(false);
    }

    public void incrementTurn() {
        turnNumber++;
        turnNumberLabel.setText("Turn: " + turnNumber);
    }

    public void addLog(String message) {
        Label entry = new Label("• " + message);
        entry.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-text-fill: #aaaacc;" +
            "-fx-wrap-text: true;"
        );
        entry.setWrapText(true);
        entry.setMaxWidth(200);
        logBox.getChildren().add(0, entry); 
    }

    private javafx.scene.control.Separator makeSeparator() {
        javafx.scene.control.Separator sep = new javafx.scene.control.Separator();
        sep.setStyle("-fx-background-color: #333355;");
        return sep;
    }

    public VBox getRoot() { return root; }
}
