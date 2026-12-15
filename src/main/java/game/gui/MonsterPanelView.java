package game.gui;

import game.engine.Role;
import game.engine.monsters.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;

public class MonsterPanelView {

    private VBox  root;
    private Label nameLabel;
    private Label typeLabel;
    private Label originalRoleLabel;
    private Label currentRoleLabel;
    private Label confusionBanner;
    private Label energyLabel;
    private Label positionLabel;
    private VBox  statusBox;
    private boolean isPlayer;

    public MonsterPanelView(boolean isPlayer) {
        this.isPlayer = isPlayer;
        buildUI();
    }

    private void buildUI() {
        root = new VBox(5);
        root.setPadding(new Insets(10));
        root.setMinWidth(185);
        root.setMaxWidth(185);

        String borderColor = isPlayer ? "#f0c040" : "#00ccff";
        String headerText  = isPlayer ? "👤  Your Monster" : "🤖  Opponent";

        root.setStyle(
            "-fx-background-color: #1a1a2e;" +
            "-fx-border-color: " + borderColor + ";" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );

        Label header = new Label(headerText);
        header.setStyle(
            "-fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + borderColor + ";"
        );

        nameLabel = new Label("—");
        nameLabel.setStyle(
            "-fx-font-size: 15px; -fx-font-weight: bold;" +
            "-fx-text-fill: #ffffff; -fx-wrap-text: true;"
        );
        nameLabel.setWrapText(true);

        typeLabel = new Label("");
        typeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #aaaacc;");

        originalRoleLabel = new Label("—");
        originalRoleLabel.setStyle(
            "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #ccccee;"
        );

        currentRoleLabel = new Label("—");
        currentRoleLabel.setStyle(
            "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #ccccee;"
        );

        confusionBanner = new Label("🔀 CONFUSED — Role Swapped!");
        confusionBanner.setStyle(
            "-fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-text-fill: #ff55ff;" +
            "-fx-background-color: #2a002a;" +
            "-fx-padding: 4 8 4 8;" +
            "-fx-background-radius: 4;" +
            "-fx-border-color: #ff55ff;" +
            "-fx-border-radius: 4;" +
            "-fx-border-width: 1;"
        );
        confusionBanner.setWrapText(true);
        confusionBanner.setMaxWidth(165);
        confusionBanner.setVisible(false);
        confusionBanner.setManaged(false);

        energyLabel = new Label("—");
        energyLabel.setStyle(
            "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #f0c040;"
        );

        positionLabel = new Label("Cell —");
        positionLabel.setStyle(
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #88ddff;"
        );

        Label statusTitle = new Label("Status Effects:");
        statusTitle.setStyle("-fx-font-size: 10px; -fx-text-fill: #666677;");

        statusBox = new VBox(3);

        root.getChildren().addAll(
            header,
            new Separator(),
            nameLabel,
            typeLabel,
            new Separator(),
            small("Original Role:"),
            originalRoleLabel,
            small("Current Role:"),
            currentRoleLabel,
            confusionBanner,
            new Separator(),
            small("Energy:"),
            energyLabel,
            small("Position:"),
            positionLabel,
            new Separator(),
            statusTitle,
            statusBox
        );
    }

    public void refresh(Monster m) {
        if (m == null) return;

        nameLabel.setText(m.getName());
        typeLabel.setText(typeIcon(m) + "  " + typeName(m));

        originalRoleLabel.setText(roleIcon(m.getOriginalRole()) + "  " + m.getOriginalRole());
        originalRoleLabel.setStyle(
            "-fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + roleColor(m.getOriginalRole()) + ";"
        );

        boolean confused = m.isConfused() || m.getRole() != m.getOriginalRole();

        currentRoleLabel.setText(
            roleIcon(m.getRole()) + "  " + m.getRole() + (confused ? "  ⚠" : "")
        );
        currentRoleLabel.setStyle(
            "-fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + (confused ? "#ff55ff" : roleColor(m.getRole())) + ";"
        );

        if (confused) {
            confusionBanner.setText(
                "🔀 CONFUSED (" + m.getConfusionTurns() + " turn" +
                (m.getConfusionTurns() == 1 ? "" : "s") + " left) — Role Swapped!"
            );
            confusionBanner.setVisible(true);
            confusionBanner.setManaged(true);
            root.setStyle(
                "-fx-background-color: #1a001a;" +
                "-fx-border-color: #ff55ff;" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;"
            );
        } else {
            confusionBanner.setVisible(false);
            confusionBanner.setManaged(false);
            String borderColor = isPlayer ? "#f0c040" : "#00ccff";
            root.setStyle(
                "-fx-background-color: #1a1a2e;" +
                "-fx-border-color: " + borderColor + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;"
            );
        }

        energyLabel.setText("⚡ " + m.getEnergy());
        positionLabel.setText("Cell " + m.getPosition());

        statusBox.getChildren().clear();

        if (m.isShielded())
            statusBox.getChildren().add(statusLabel("🛡  Shielded", "#44aaff", "#0a1a3a"));

        if (confused)
            statusBox.getChildren().add(
                statusLabel("🔀  Confused (" + m.getConfusionTurns() + " turns)", "#ff88ff", "#2a0a2a")
            );

        if (m.isFrozen())
            statusBox.getChildren().add(statusLabel("❄  Frozen — Turn Skipped", "#88eeff", "#0a2a3a"));

        if (m instanceof Dasher) {
            Dasher d = (Dasher) m;
            if (d.getMomentumTurns() > 0)
                statusBox.getChildren().add(
                    statusLabel("💨  Momentum Rush (" + d.getMomentumTurns() + " turns)", "#88ff88", "#0a2a0a")
                );
        }

        if (m instanceof MultiTasker) {
            MultiTasker mt = (MultiTasker) m;
            if (mt.getNormalSpeedTurns() > 0)
                statusBox.getChildren().add(
                    statusLabel("🎯  Focus Mode (" + mt.getNormalSpeedTurns() + " turns)", "#ffdd88", "#2a2a0a")
                );
        }

        if (statusBox.getChildren().isEmpty()) {
            Label none = new Label("  None");
            none.setStyle("-fx-font-size: 11px; -fx-text-fill: #555566;");
            statusBox.getChildren().add(none);
        }
    }

    private Label small(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 10px; -fx-text-fill: #666677;");
        return l;
    }

    private Label statusLabel(String text, String textColor, String bgColor) {
        Label l = new Label(text);
        l.setStyle(
            "-fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + textColor + ";" +
            "-fx-background-color: " + bgColor + ";" +
            "-fx-padding: 3 8 3 8;" +
            "-fx-background-radius: 4;"
        );
        l.setWrapText(true);
        l.setMaxWidth(165);
        return l;
    }

    private String typeIcon(Monster m) {
        if (m instanceof Dasher)      return "💨";
        if (m instanceof Dynamo)      return "⚡";
        if (m instanceof MultiTasker) return "🔄";
        if (m instanceof Schemer)     return "🎭";
        return "❓";
    }

    private String typeName(Monster m) {
        if (m instanceof Dasher)      return "Dasher";
        if (m instanceof Dynamo)      return "Dynamo";
        if (m instanceof MultiTasker) return "MultiTasker";
        if (m instanceof Schemer)     return "Schemer";
        return "Unknown";
    }

    private String roleIcon(Role r) {
        return r == Role.SCARER ? "👻" : "😂";
    }

    private String roleColor(Role r) {
        return r == Role.SCARER ? "#bb88ff" : "#ff9944";
    }

    public VBox getRoot() { return root; }
}