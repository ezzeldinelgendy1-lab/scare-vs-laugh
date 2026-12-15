package game.gui;

import game.engine.Game;
import game.engine.Role;
import game.engine.Board;
import game.engine.monsters.Monster;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;


public class GameView {

    private Stage              stage;
    private Game               game;
    private BoardView          boardView;
    private ActionPanelView    actionPanel;
    private InfoPanelView      infoPanel;
    private MonsterPanelView   playerPanel;
    private MonsterPanelView   opponentPanel;
    private GameController     controller;

    public GameView(Stage stage, String chosenSide) {
        this.stage = stage;

        try {
            Role role = chosenSide.equals("SCARER") ? Role.SCARER : Role.LAUGHER;
            this.game = new Game(role);
        } catch (Exception e) {
            showError("Failed to load game: " + e.getMessage());
            return;
        }

        buildUI();
    }

    private void buildUI() {

        int deckSize = Board.getCards().size();
        Label deckLabel = new Label("🃏  Card Deck: " + deckSize + " shuffled cards ready");
        deckLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #88ffaa;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 6 14 6 14;" +
            "-fx-background-color: #1a3a2a;" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: #2a6a4a;" +
            "-fx-border-radius: 6;"
        );
        HBox deckBar = new HBox(deckLabel);
        deckBar.setAlignment(Pos.CENTER_LEFT);
        deckBar.setPadding(new Insets(6, 12, 6, 12));
        deckBar.setStyle("-fx-background-color: #0d0d1a;");

        boardView = new BoardView(game.getBoard());
        boardView.refresh(game.getPlayer(), game.getOpponent());

        playerPanel   = new MonsterPanelView(true);
        opponentPanel = new MonsterPanelView(false);

        playerPanel.refresh(game.getPlayer());
        opponentPanel.refresh(game.getOpponent());

        VBox legend = BoardView.buildLegend();

        infoPanel = new InfoPanelView();

        VBox leftCol = new VBox(10, playerPanel.getRoot(), legend);
        leftCol.setAlignment(Pos.TOP_LEFT);

        VBox rightCol = new VBox(10, opponentPanel.getRoot(), infoPanel.getRoot());
        rightCol.setAlignment(Pos.TOP_LEFT);

        HBox boardArea = new HBox(12, leftCol, boardView.getGridPane(), rightCol);
        boardArea.setAlignment(Pos.TOP_CENTER);
        boardArea.setPadding(new Insets(8, 12, 4, 12));
        boardArea.setStyle("-fx-background-color: #0d0d1a;");

        actionPanel = new ActionPanelView();

        VBox root = new VBox(0, deckBar, boardArea, actionPanel.getRoot());
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #0d0d1a;");

        Scene scene = new Scene(root, 1280, 980);
        stage.setTitle("DoorDasH — Game");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();

        controller = new GameController(game, this, boardView,
                actionPanel, infoPanel, playerPanel, opponentPanel);
    }

    public void showWinScreen(Monster winner) {
        new WinView(stage, winner, game.getPlayer(), game.getOpponent());
    }

    private void showError(String msg) {
        Label err = new Label(msg);
        err.setStyle("-fx-text-fill: #ff5555; -fx-font-size: 16px;");
        Scene scene = new Scene(new StackPane(err), 400, 200);
        stage.setScene(scene);
        stage.show();
    }

    public Game             getGame()          { return game; }
    public BoardView        getBoardView()      { return boardView; }
    public ActionPanelView  getActionPanel()    { return actionPanel; }
    public InfoPanelView    getInfoPanel()      { return infoPanel; }
    public MonsterPanelView getPlayerPanel()    { return playerPanel; }
    public MonsterPanelView getOpponentPanel()  { return opponentPanel; }
    public Stage            getStage()          { return stage; }
}
