package game.gui;

import game.engine.monsters.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;


public class ActionPanelView {

  
    private static final String BTN_POWERUP_READY =
        "-fx-background-color: #8855ff;" +
        "-fx-text-fill: white;" +
        "-fx-font-size: 14px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 24 10 24;" +
        "-fx-background-radius: 24;" +
        "-fx-cursor: hand;";

    private static final String BTN_POWERUP_USED =
        "-fx-background-color: #444444;" +
        "-fx-text-fill: #888888;" +
        "-fx-font-size: 14px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 24 10 24;" +
        "-fx-background-radius: 24;" +
        "-fx-cursor: default;";

    private static final String BTN_ROLL_READY =
        "-fx-background-color: #f0c040;" +
        "-fx-text-fill: #0d0d1a;" +
        "-fx-font-size: 15px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 32 10 32;" +
        "-fx-background-radius: 24;" +
        "-fx-cursor: hand;";

    private static final String BTN_ROLL_DISABLED =
        "-fx-background-color: #333322;" +
        "-fx-text-fill: #666644;" +
        "-fx-font-size: 15px;" +
        "-fx-font-weight: bold;" +
        "-fx-padding: 10 32 10 32;" +
        "-fx-background-radius: 24;" +
        "-fx-cursor: default;";

    private Button powerupBtn;
    private Button rollBtn;
    private Label  diceResultLabel;
    private Label  statusLabel;
    private Label  monsterTypeIcon;
    private Label  monsterTypeName;
    private Label  monsterTypeDesc;
    private Label  currentTurnLabel;

    private HBox root;

    private boolean powerupUsedThisTurn = false;
    private boolean rolled              = false;

    public ActionPanelView() {
        buildUI();
    }

    private void buildUI() {

        monsterTypeIcon = new Label("❓");
        monsterTypeIcon.setStyle("-fx-font-size: 36px;");

        monsterTypeName = new Label("Monster Type");
        monsterTypeName.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #f0c040;"
        );

        monsterTypeDesc = new Label("");
        monsterTypeDesc.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #aaaacc;" +
            "-fx-wrap-text: true;"
        );
        monsterTypeDesc.setWrapText(true);
        monsterTypeDesc.setMaxWidth(180);

        VBox typeCard = new VBox(4, monsterTypeIcon, monsterTypeName, monsterTypeDesc);
        typeCard.setAlignment(Pos.CENTER_LEFT);
        typeCard.setPadding(new Insets(10, 16, 10, 16));
        typeCard.setStyle(
            "-fx-background-color: #1a1a2e;" +
            "-fx-border-color: #333355;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-min-width: 200px;"
        );

        currentTurnLabel = new Label("Your Turn");
        currentTurnLabel.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #ffffff;"
        );

      
        powerupBtn = new Button("⚡ Activate Powerup");
        powerupBtn.setStyle(BTN_POWERUP_READY);
        powerupBtn.setDisable(false);

        rollBtn = new Button("🎲 Roll Dice");
        rollBtn.setStyle(BTN_ROLL_READY);

        diceResultLabel = new Label("");
        diceResultLabel.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-text-fill: #f0c040;" +
            "-fx-font-weight: bold;"
        );

        statusLabel = new Label("Choose to activate powerup or roll the dice.");
        statusLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #aaaacc;" +
            "-fx-wrap-text: true;"
        );
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(260);

        VBox actionBox = new VBox(10,
            currentTurnLabel,
            powerupBtn,
            rollBtn,
            diceResultLabel,
            statusLabel
        );
        actionBox.setAlignment(Pos.CENTER_LEFT);
        actionBox.setPadding(new Insets(10, 20, 10, 20));
        actionBox.setStyle(
            "-fx-background-color: #12122a;" +
            "-fx-border-color: #333355;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );

        root = new HBox(20, typeCard, actionBox);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(12));
        root.setStyle("-fx-background-color: #0d0d1a;");
    }

    public void updateMonsterTypeCard(Monster current) {
        if (current instanceof Dasher) {
            monsterTypeIcon.setText("💨");
            monsterTypeName.setText("Dasher");
            monsterTypeDesc.setText(
                "Moves 2× every turn.\n" +
                "Powerup: Momentum Rush — moves 3× for 3 turns."
            );
        } else if (current instanceof Dynamo) {
            monsterTypeIcon.setText("⚡");
            monsterTypeName.setText("Dynamo");
            monsterTypeDesc.setText(
                "Energy gains are doubled.\n" +
                "Powerup: Freeze the opponent — skips their next turn."
            );
        } else if (current instanceof MultiTasker) {
            monsterTypeIcon.setText("🔄");
            monsterTypeName.setText("MultiTasker");
            monsterTypeDesc.setText(
                "Gets +200 energy bonus on every gain.\n" +
                "Powerup: Focus Mode — moves at normal speed for 2 turns."
            );
        } else if (current instanceof Schemer) {
            monsterTypeIcon.setText("🎭");
            monsterTypeName.setText("Schemer");
            monsterTypeDesc.setText(
                "Gets +10 energy on every change.\n" +
                "Powerup: Chain Attack — steals energy from opponent & stationed monsters."
            );
        } else {
            monsterTypeIcon.setText("❓");
            monsterTypeName.setText("Unknown Type");
            monsterTypeDesc.setText("");
        }
    }

    public void resetForNewTurn(Monster current, boolean isPlayerTurn) {
        powerupUsedThisTurn = false;
        rolled              = false;

        updateMonsterTypeCard(current);

        String turnText = isPlayerTurn ? "⚔  Your Turn" : "🤖  Opponent's Turn";
        currentTurnLabel.setText(turnText);
        currentTurnLabel.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + (isPlayerTurn ? "#f0c040" : "#00ccff") + ";"
        );

        powerupBtn.setDisable(!isPlayerTurn);
        rollBtn.setDisable(!isPlayerTurn);
        powerupBtn.setStyle(isPlayerTurn ? BTN_POWERUP_READY : BTN_POWERUP_USED);
        rollBtn.setStyle(isPlayerTurn ? BTN_ROLL_READY : BTN_ROLL_DISABLED);

        diceResultLabel.setText("");
        statusLabel.setText(isPlayerTurn
            ? "Choose to activate powerup or roll the dice."
            : "Waiting for opponent's turn..."
        );
    }

    public void showDiceResult(int roll) {
        String[] faces = {"", "⚀", "⚁", "⚂", "⚃", "⚄", "⚅"};
        diceResultLabel.setText(faces[roll] + "  " + roll);
        rolled = true;

        rollBtn.setDisable(true);
        rollBtn.setStyle(BTN_ROLL_DISABLED);
        powerupBtn.setDisable(true);
        powerupBtn.setStyle(BTN_POWERUP_USED);
    }

    public void markPowerupUsed() {
        powerupUsedThisTurn = true;
        powerupBtn.setDisable(true);
        powerupBtn.setStyle(BTN_POWERUP_USED);
        powerupBtn.setText("✓ Powerup Activated");
    }

    public void setStatus(String message) {
        statusLabel.setText(message);
    }

    public void setStatusError(String message) {
        statusLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #ff5555;" +
            "-fx-wrap-text: true;"
        );
        statusLabel.setText(message);
    }

    public void setStatusOk(String message) {
        statusLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #55ff88;" +
            "-fx-wrap-text: true;"
        );
        statusLabel.setText(message);
    }

    public Button getPowerupBtn()   {
    	return powerupBtn; 
    }
    public Button getRollBtn()      { 
    	return rollBtn; 
    }
    public HBox   getRoot()         { 
    	return root;
    }
    public boolean isPowerupUsed()  {
    	return powerupUsedThisTurn;
    }
    public boolean isRolled()       {
    	return rolled; 
    }
}
