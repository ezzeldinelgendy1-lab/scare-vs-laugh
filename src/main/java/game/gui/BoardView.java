package game.gui;

import game.engine.Board;
import game.engine.Constants;
import game.engine.Role;
import game.engine.cells.*;
import game.engine.monsters.*;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class BoardView {

    private static final String COLOR_NORMAL          = "#2a2a3e";
    private static final String COLOR_DOOR_SCARER     = "#6a0dad";
    private static final String COLOR_DOOR_LAUGHER    = "#b84c00";
    private static final String COLOR_DOOR_ACTIVATED  = "#222222"; // greyed out + strikethrough
    private static final String COLOR_CARD            = "#1a6b3c";
    private static final String COLOR_MONSTER_CELL    = "#8b0000";
    private static final String COLOR_CONVEYOR        = "#1a4a6b";
    private static final String COLOR_SOCK            = "#4a4a00";
    private static final String COLOR_BORDER          = "#444466";
    private static final String COLOR_BORDER_ACTIVE   = "#ffdd44"; // glowing border on events
    private static final String COLOR_INDEX           = "#888899";
    private static final String COLOR_PLAYER          = "#f0c040";
    private static final String COLOR_OPPONENT        = "#00ccff";

    private static final int CELL_SIZE = 68;

    private GridPane     gridPane;
    private StackPane[][] cellPanes;
    private Board        board;

    private Label[][] overlayLabels;

    private int[] lastEnergy;

    public BoardView(Board board) {
        this.board         = board;
        this.cellPanes     = new StackPane[Constants.BOARD_ROWS][Constants.BOARD_COLS];
        this.overlayLabels = new Label[Constants.BOARD_ROWS][Constants.BOARD_COLS];
        this.lastEnergy    = new int[Constants.BOARD_SIZE];
        this.gridPane      = new GridPane();
        buildBoard();
    }

    private void buildBoard() {
        gridPane.setHgap(2);
        gridPane.setVgap(2);
        gridPane.setPadding(new Insets(8));
        gridPane.setStyle("-fx-background-color: #0d0d1a;");

        Cell[][] cells = board.getBoardCells();

        for (int row = 0; row < Constants.BOARD_ROWS; row++) {
            for (int col = 0; col < Constants.BOARD_COLS; col++) {
                Cell cell  = cells[row][col];
                int  index = rowColToIndex(row, col);

                StackPane pane = makeCellPane(cell, index, null, null);
                cellPanes[row][col] = pane;

                Label overlay = new Label("");
                overlay.setStyle(
                    "-fx-font-size: 11px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: white;" +
                    "-fx-background-color: rgba(0,0,0,0.7);" +
                    "-fx-padding: 2 4 2 4;" +
                    "-fx-background-radius: 4;"
                );
                overlay.setVisible(false);
                overlayLabels[row][col] = overlay;
                pane.getChildren().add(overlay);
                StackPane.setAlignment(overlay, Pos.BOTTOM_CENTER);

                int displayRow = Constants.BOARD_ROWS - 1 - row;
                gridPane.add(pane, col, displayRow);
            }
        }
    }

    private StackPane makeCellPane(Cell cell, int index,
                                   Monster player, Monster opponent) {
        StackPane pane = new StackPane();
        pane.setPrefSize(CELL_SIZE, CELL_SIZE);
        pane.setMinSize(CELL_SIZE, CELL_SIZE);
        pane.setMaxSize(CELL_SIZE, CELL_SIZE);

        boolean isPlayer   = player   != null && player.getPosition()   == index;
        boolean isOpponent = opponent != null && opponent.getPosition()  == index;

        pane.setStyle(buildCellStyle(cell, isPlayer, isOpponent, false));
        pane.getChildren().add(buildContent(cell, index, isPlayer, isOpponent,
                                            player, opponent));

        Tooltip tip = new Tooltip(buildTooltip(cell, index));
        Tooltip.install(pane, tip);

        return pane;
    }

    private String buildCellStyle(Cell cell, boolean isPlayer,
                                   boolean isOpponent, boolean highlight) {
        String bg     = getBgColor(cell, isPlayer, isOpponent);
        String border = highlight ? COLOR_BORDER_ACTIVE : COLOR_BORDER;
        int    bw     = highlight ? 2 : 1;

        return "-fx-background-color: " + bg + ";" +
               "-fx-border-color: "     + border + ";" +
               "-fx-border-width: "     + bw + ";" +
               "-fx-border-radius: 4;"  +
               "-fx-background-radius: 4;";
    }

    private VBox buildContent(Cell cell, int index,
                               boolean isPlayer, boolean isOpponent,
                               Monster player, Monster opponent) {
        VBox box = new VBox(1);
        box.setAlignment(Pos.TOP_CENTER);
        box.setPadding(new Insets(3));

        String idxColor = (isPlayer || isOpponent) ? "#0d0d1a" : COLOR_INDEX;
        Label idxLbl = new Label(String.valueOf(index));
        idxLbl.setStyle(
            "-fx-font-size: 9px; -fx-font-weight: bold;" +
            "-fx-text-fill: " + idxColor + ";"
        );
        box.getChildren().add(idxLbl);

        if (isPlayer || isOpponent) {
            Monster m    = isPlayer ? player : opponent;
            String  icon = isPlayer ? "P" : "O";

            Label monLbl = new Label(icon);
            monLbl.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold;" +
                "-fx-text-fill: #0d0d1a;"
            );
            Label typeLbl = new Label(typeIcon(m));
            typeLbl.setStyle("-fx-font-size: 10px;");
            Label eLbl = new Label("⚡" + m.getEnergy());
            eLbl.setStyle(
                "-fx-font-size: 9px; -fx-font-weight: bold;" +
                "-fx-text-fill: #0d0d1a;"
            );
            box.getChildren().addAll(monLbl, typeLbl, eLbl);
            return box;
        }

        if (cell instanceof DoorCell) {
            DoorCell door = (DoorCell) cell;
            boolean  act  = door.isActivated();

            Label iconLbl = new Label(door.getRole() == Role.SCARER ? "👻" : "😂");
            iconLbl.setStyle("-fx-font-size: 13px;" +
                (act ? "-fx-opacity: 0.4;" : ""));

            Label eLbl = new Label("E:" + door.getEnergy());
            eLbl.setStyle(
                "-fx-font-size: 10px; -fx-font-weight: bold;" +
                "-fx-text-fill: " + (act ? "#666666" : "#ffdd88") + ";"
            );

            box.getChildren().addAll(iconLbl, eLbl);

            if (act) {
                Label usedLbl = new Label("✓ USED");
                usedLbl.setStyle(
                    "-fx-font-size: 8px; -fx-font-weight: bold;" +
                    "-fx-text-fill: #888888;" +
                    "-fx-background-color: #111111;" +
                    "-fx-padding: 1 3 1 3;" +
                    "-fx-background-radius: 3;"
                );
                box.getChildren().add(usedLbl);
            }
            return box;
        }

        if (cell instanceof CardCell) {
            Label iconLbl = new Label("🃏");
            iconLbl.setStyle("-fx-font-size: 14px;");
            int remaining = Board.getCards().size();
            Label countLbl = new Label(remaining + " cards");
            countLbl.setStyle("-fx-font-size: 8px; -fx-text-fill: #88ffaa;");
            box.getChildren().addAll(iconLbl, countLbl);
            return box;
        }

        if (cell instanceof MonsterCell) {
            MonsterCell mc        = (MonsterCell) cell;
            Monster     stationed = mc.getCellMonster();

            Label iconLbl = new Label("👾");
            iconLbl.setStyle("-fx-font-size: 13px;");
            box.getChildren().add(iconLbl);

            if (stationed != null) {
                String shortName = stationed.getName().length() > 6
                        ? stationed.getName().substring(0, 6) + "."
                        : stationed.getName();
                Label nameLbl = new Label(typeIcon(stationed) + " " + shortName);
                nameLbl.setStyle(
                    "-fx-font-size: 8px; -fx-font-weight: bold;" +
                    "-fx-text-fill: #ffaaaa; -fx-wrap-text: true;"
                );
                Label roleLbl = new Label(
                    stationed.getRole() == Role.SCARER ? "👻" : "😂"
                );
                roleLbl.setStyle("-fx-font-size: 9px;");
                Label eLbl = new Label("⚡" + stationed.getEnergy());
                eLbl.setStyle("-fx-font-size: 8px; -fx-text-fill: #ffaaaa;");
                box.getChildren().addAll(nameLbl, roleLbl, eLbl);
            }
            return box;
        }

        if (cell instanceof ConveyorBelt) {
            Label iconLbl = new Label("🌀");
            iconLbl.setStyle("-fx-font-size: 14px;");
            Label lbl = new Label("Belt");
            lbl.setStyle("-fx-font-size: 9px; -fx-text-fill: #88bbff;");
            box.getChildren().addAll(iconLbl, lbl);
            return box;
        }

        if (cell instanceof ContaminationSock) {
            Label iconLbl = new Label("🧦");
            iconLbl.setStyle("-fx-font-size: 14px;");
            Label lbl = new Label("Sock");
            lbl.setStyle("-fx-font-size: 9px; -fx-text-fill: #dddd88;");
            box.getChildren().addAll(iconLbl, lbl);
            return box;
        }

        Label dot = new Label("·");
        dot.setStyle("-fx-font-size: 16px; -fx-text-fill: #555566;");
        box.getChildren().add(dot);
        return box;
    }

    private String buildTooltip(Cell cell, int index) {
        String base = "Cell " + index + " — ";
        if (cell instanceof DoorCell) {
            DoorCell d = (DoorCell) cell;
            return base + d.getRole() + " Door | Energy: " + d.getEnergy() +
                   (d.isActivated() ? " | ACTIVATED (exhausted)" : " | Available");
        }
        if (cell instanceof CardCell)
            return base + "Card Cell | Cards left: " + Board.getCards().size();
        if (cell instanceof MonsterCell) {
            MonsterCell mc = (MonsterCell) cell;
            Monster m = mc.getCellMonster();
            return base + "Monster Cell | " +
                   (m != null ? m.getName() + " (" + m.getRole() + ") ⚡" + m.getEnergy() : "Empty");
        }
        if (cell instanceof ConveyorBelt)  return base + "Conveyor Belt";
        if (cell instanceof ContaminationSock) return base + "Contamination Sock";
        return base + "Normal Cell";
    }

    public void refresh(Monster player, Monster opponent) {
        Cell[][] cells = board.getBoardCells();

        int[] newEnergy = snapshotEnergies(player, opponent);

        for (int row = 0; row < Constants.BOARD_ROWS; row++) {
            for (int col = 0; col < Constants.BOARD_COLS; col++) {
                Cell      cell  = cells[row][col];
                int       index = rowColToIndex(row, col);
                StackPane pane  = cellPanes[row][col];
                Label     overlay = overlayLabels[row][col];

                boolean isPlayer   = player   != null && player.getPosition()   == index;
                boolean isOpponent = opponent != null && opponent.getPosition()  == index;

                pane.setStyle(buildCellStyle(cell, isPlayer, isOpponent, false));

                pane.getChildren().clear();
                pane.getChildren().add(
                    buildContent(cell, index, isPlayer, isOpponent, player, opponent)
                );
                pane.getChildren().add(overlay);
                overlay.setVisible(false);

                Tooltip tip = new Tooltip(buildTooltip(cell, index));
                Tooltip.install(pane, tip);
            }
        }

        showEnergyChanges(player, opponent, newEnergy);

        lastEnergy = newEnergy;
    }

    public void showEnergyChanges(Monster player, Monster opponent, int[] newEnergy) {
        if (player != null) {
            int oldE = lastEnergy[player.getPosition()];
            int newE = player.getEnergy();
            int diff = newE - oldE;
            if (diff != 0 && oldE != 0) {
                showEnergyOverlay(player.getPosition(), diff, false);
            }
        }

        if (opponent != null) {
            int oldE = lastEnergy[opponent.getPosition()];
            int newE = opponent.getEnergy();
            int diff = newE - oldE;
            if (diff != 0 && oldE != 0) {
                showEnergyOverlay(opponent.getPosition(), diff, false);
            }
        }
    }

    public void showEnergyOverlay(int cellIndex, int delta, boolean shieldBlocked) {
        int[] rc    = indexToRowCol(cellIndex);
        int   row   = rc[0];
        int   col   = rc[1];
        Label lbl   = overlayLabels[row][col];

        if (shieldBlocked) {
            lbl.setText("🛡 Blocked!");
            lbl.setStyle(
                "-fx-font-size: 11px; -fx-font-weight: bold;" +
                "-fx-text-fill: #88ddff;" +
                "-fx-background-color: rgba(0,40,80,0.85);" +
                "-fx-padding: 2 4 2 4; -fx-background-radius: 4;"
            );
        } else {
            String sign  = delta > 0 ? "+" : "";
            String color = delta > 0 ? "#55ff88" : "#ff5555";
            lbl.setText(sign + delta + " ⚡");
            lbl.setStyle(
                "-fx-font-size: 11px; -fx-font-weight: bold;" +
                "-fx-text-fill: " + color + ";" +
                "-fx-background-color: rgba(0,0,0,0.75);" +
                "-fx-padding: 2 4 2 4; -fx-background-radius: 4;"
            );
        }

        lbl.setVisible(true);

        FadeTransition ft = new FadeTransition(Duration.seconds(2), lbl);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setOnFinished(e -> lbl.setVisible(false));
        ft.play();
    }

    public void showShieldBlock(int cellIndex) {
        showEnergyOverlay(cellIndex, 0, true);
    }

    private int[] snapshotEnergies(Monster player, Monster opponent) {
        int[] snap = new int[Constants.BOARD_SIZE];
        if (player   != null) snap[player.getPosition()]   = player.getEnergy();
        if (opponent != null) snap[opponent.getPosition()]  = opponent.getEnergy();
        for (Monster m : Board.getStationedMonsters()) {
            if (m.getPosition() < Constants.BOARD_SIZE)
                snap[m.getPosition()] = m.getEnergy();
        }
        return snap;
    }

    private String getBgColor(Cell cell, boolean isPlayer, boolean isOpponent) {
        if (isPlayer && isOpponent) return "#888800";
        if (isPlayer)   return COLOR_PLAYER;
        if (isOpponent) return COLOR_OPPONENT;

        if (cell instanceof DoorCell) {
            DoorCell door = (DoorCell) cell;
            if (door.isActivated()) return COLOR_DOOR_ACTIVATED;
            return door.getRole() == Role.SCARER
                    ? COLOR_DOOR_SCARER : COLOR_DOOR_LAUGHER;
        }
        if (cell instanceof CardCell)           return COLOR_CARD;
        if (cell instanceof MonsterCell)        return COLOR_MONSTER_CELL;
        if (cell instanceof ConveyorBelt)       return COLOR_CONVEYOR;
        if (cell instanceof ContaminationSock)  return COLOR_SOCK;
        return COLOR_NORMAL;
    }

    private int[] indexToRowCol(int index) {
        int cols = Constants.BOARD_COLS;
        int row  = index / cols;
        int col  = index % cols;
        if (row % 2 == 1) col = cols - 1 - col;
        return new int[]{row, col};
    }

    private int rowColToIndex(int row, int col) {
        int cols        = Constants.BOARD_COLS;
        int adjustedCol = (row % 2 == 1) ? (cols - 1 - col) : col;
        return row * cols + adjustedCol;
    }

    private String typeIcon(Monster m) {
        if (m instanceof Dasher)      return "💨";
        if (m instanceof Dynamo)      return "⚡";
        if (m instanceof MultiTasker) return "🔄";
        if (m instanceof Schemer)     return "🎭";
        return "❓";
    }

    public GridPane getGridPane() { return gridPane; }

    public static VBox buildLegend() {
        VBox legend = new VBox(6);
        legend.setPadding(new Insets(10));
        legend.setStyle(
            "-fx-background-color: #1a1a2e;" +
            "-fx-border-color: #333355;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-max-width: 170px;"
        );

        Label title = new Label("Cell Types");
        title.setStyle(
            "-fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-text-fill: #f0c040;"
        );
        legend.getChildren().add(title);

        Object[][] entries = {
            {COLOR_NORMAL,          "·",  "Normal"},
            {COLOR_DOOR_SCARER,     "👻", "Scarer Door"},
            {COLOR_DOOR_LAUGHER,    "😂", "Laugher Door"},
            {COLOR_DOOR_ACTIVATED,  "✓",  "Door (Used)"},
            {COLOR_CARD,            "🃏", "Card Cell"},
            {COLOR_MONSTER_CELL,    "👾", "Monster Cell"},
            {COLOR_CONVEYOR,        "🌀", "Conveyor Belt"},
            {COLOR_SOCK,            "🧦", "Contam. Sock"},
            {COLOR_PLAYER,          "P",  "Your Monster"},
            {COLOR_OPPONENT,        "O",  "Opponent"},
        };

        for (Object[] e : entries) {
            HBox row = new HBox(6);
            row.setAlignment(Pos.CENTER_LEFT);
            Label box = new Label("  ");
            box.setStyle(
                "-fx-background-color: " + e[0] + ";" +
                "-fx-min-width: 16px; -fx-min-height: 13px;" +
                "-fx-border-color: #555577; -fx-border-width: 1;" +
                "-fx-border-radius: 2; -fx-background-radius: 2;"
            );
            Label icon = new Label((String) e[1]);
            icon.setStyle("-fx-font-size: 10px;");
            Label name = new Label((String) e[2]);
            name.setStyle("-fx-font-size: 10px; -fx-text-fill: #ccccee;");
            row.getChildren().addAll(box, icon, name);
            legend.getChildren().add(row);
        }

        Label effectsTitle = new Label("Indicators");
        effectsTitle.setStyle(
            "-fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-text-fill: #f0c040; -fx-padding: 6 0 0 0;"
        );
        legend.getChildren().add(effectsTitle);

        String[][] indicators = {
            {"+N ⚡", "#55ff88", "Energy gained"},
            {"-N ⚡", "#ff5555", "Energy lost"},
            {"🛡 Blocked!", "#88ddff", "Shield blocked"},
        };

        for (String[] ind : indicators) {
            HBox row = new HBox(6);
            row.setAlignment(Pos.CENTER_LEFT);
            Label badge = new Label(ind[0]);
            badge.setStyle(
                "-fx-font-size: 9px; -fx-font-weight: bold;" +
                "-fx-text-fill: " + ind[1] + ";" +
                "-fx-background-color: rgba(0,0,0,0.5);" +
                "-fx-padding: 1 3 1 3; -fx-background-radius: 3;"
            );
            Label desc = new Label(ind[2]);
            desc.setStyle("-fx-font-size: 10px; -fx-text-fill: #aaaacc;");
            row.getChildren().addAll(badge, desc);
            legend.getChildren().add(row);
        }

        return legend;
    }
}
