package game.gui;

import game.engine.Game;
import game.engine.Board;
import game.engine.Constants;
import game.engine.cards.Card;
import game.engine.exceptions.InvalidMoveException;
import game.engine.exceptions.OutOfEnergyException;
import game.engine.monsters.Monster;

import javafx.application.Platform;

import java.util.ArrayList;

public class GameController {

    private Game             game;
    private GameView         gameView;
    private BoardView        boardView;
    private ActionPanelView  actionPanel;
    private InfoPanelView    infoPanel;
    private MonsterPanelView playerPanel;
    private MonsterPanelView opponentPanel;

    public GameController(Game game, GameView gameView,
                          BoardView boardView, ActionPanelView actionPanel,
                          InfoPanelView infoPanel,
                          MonsterPanelView playerPanel,
                          MonsterPanelView opponentPanel) {
        this.game          = game;
        this.gameView      = gameView;
        this.boardView     = boardView;
        this.actionPanel   = actionPanel;
        this.infoPanel     = infoPanel;
        this.playerPanel   = playerPanel;
        this.opponentPanel = opponentPanel;
        wireButtons();
        startTurn();
    }

    private void wireButtons() {
        actionPanel.getPowerupBtn().setOnAction(e -> handlePowerup());
        actionPanel.getRollBtn().setOnAction(e -> handleRoll());
    }

    private int     snapPlayerEnergy()   { return game.getPlayer().getEnergy(); }
    private int     snapOpponentEnergy() { return game.getOpponent().getEnergy(); }
    private boolean snapPlayerShield()   { return game.getPlayer().isShielded(); }
    private boolean snapOpponentShield() { return game.getOpponent().isShielded(); }


    private Card detectCardDrawn() {
        return Board.getLastDrawnCard();
    }

    private void refreshAll() {
        boardView.refresh(game.getPlayer(), game.getOpponent());
        playerPanel.refresh(game.getPlayer());
        opponentPanel.refresh(game.getOpponent());
    }

    private void detectAndShowChanges(int prevPE, int prevOE,
                                       boolean prevPS, boolean prevOS) {
        Monster player   = game.getPlayer();
        Monster opponent = game.getOpponent();

        int playerDiff   = player.getEnergy()  - prevPE;
        int opponentDiff = opponent.getEnergy() - prevOE;

        if (playerDiff != 0) {
            boardView.showEnergyOverlay(player.getPosition(), playerDiff, false);
            infoPanel.addLog("⚡ " + player.getName() + " energy " +
                (playerDiff > 0 ? "+" : "") + playerDiff + " → " + player.getEnergy());
        }
        if (prevPS && !player.isShielded()) {
            boardView.showShieldBlock(player.getPosition());
            infoPanel.addLog("🛡 " + player.getName() + "'s shield blocked damage!");
            actionPanel.setStatusOk("🛡 Shield blocked an energy loss!");
        }
        if (opponentDiff != 0) {
            boardView.showEnergyOverlay(opponent.getPosition(), opponentDiff, false);
            infoPanel.addLog("⚡ " + opponent.getName() + " energy " +
                (opponentDiff > 0 ? "+" : "") + opponentDiff + " → " + opponent.getEnergy());
        }
        if (prevOS && !opponent.isShielded()) {
            boardView.showShieldBlock(opponent.getPosition());
            infoPanel.addLog("🛡 " + opponent.getName() + "'s shield blocked damage!");
        }
    }

    private void handlePowerup() {
        if (actionPanel.isRolled()) {
            InvalidActionView.show(gameView.getStage(),
                "Powerup Already Rolled",
                "You cannot activate your powerup after rolling the dice.\n\n" +
                "Powerup must be used BEFORE rolling.");
            actionPanel.setStatusError("⚠ Cannot use powerup after rolling.");
            return;
        }

        int     prevPE = snapPlayerEnergy();
        int     prevOE = snapOpponentEnergy();
        boolean prevPS = snapPlayerShield();
        boolean prevOS = snapOpponentShield();

        try {
            game.usePowerup();
            actionPanel.markPowerupUsed();
            actionPanel.setStatusOk("✓ Powerup activated! Now roll the dice.");
            infoPanel.addLog("⚡ " + game.getCurrent().getName() + " used powerup!");
            detectAndShowChanges(prevPE, prevOE, prevPS, prevOS);
            refreshAll();

        } catch (OutOfEnergyException ex) {
            InvalidActionView.show(gameView.getStage(),
                "Not Enough Energy",
                "You need more energy to activate your powerup.\n\n" +
                "Current energy: " + game.getCurrent().getEnergy() + "\n" +
                "Required: " + Constants.POWERUP_COST);
            actionPanel.setStatusError("⚠ Not enough energy for powerup.");
        }
    }

    private void handleRoll() {
        Monster current = game.getCurrent();

        if (current.isFrozen()) {
            infoPanel.showFreezeIndicator(current.getName());
            actionPanel.setStatus("❄ " + current.getName() + " is frozen! Turn skipped.");
            try { game.playTurn(); } catch (InvalidMoveException ignored) {}
            infoPanel.incrementTurn();
            refreshAll();
            endTurn();
            return;
        }
        Board.clearLastDrawnCard();
        int     prevPE      = snapPlayerEnergy();
        int     prevOE      = snapOpponentEnergy();
        boolean prevPS      = snapPlayerShield();
        boolean prevOS      = snapOpponentShield();

        try {
            game.playTurn();
            int displayRoll = game.getLastRoll();

            infoPanel.showDiceResult(displayRoll);
            actionPanel.showDiceResult(displayRoll);

            Card drawnCard = detectCardDrawn();
            if (drawnCard != null) {
                infoPanel.showCardDrawn(current.getName(), drawnCard);
                infoPanel.addLog("🃏 " + current.getName() + " drew: " + drawnCard.getName());
                CardDrawnView.show(gameView.getStage(), drawnCard, current.getName());
            }

            infoPanel.addLog(current.getName() + " → Cell " + current.getPosition());
            detectAndShowChanges(prevPE, prevOE, prevPS, prevOS);
            refreshAll();

            Monster winner = game.getWinner();
            if (winner != null) {
                gameView.showWinScreen(winner);
                return;
            }

            infoPanel.incrementTurn();
            endTurn();

        } catch (InvalidMoveException ex) {
            InvalidActionView.show(gameView.getStage(),
                "Invalid Move",
                ex.getMessage() + "\n\n" +
                "The move was cancelled. Please roll again.");
            actionPanel.setStatusError("⚠ " + ex.getMessage());
            infoPanel.addLog("⚠ Invalid move: " + ex.getMessage());
            refreshAll();
        }
    }

    private void endTurn() { startTurn(); }

    private void startTurn() {
        Monster current  = game.getCurrent();
        Monster opponent = (current == game.getPlayer())
                           ? game.getOpponent() : game.getPlayer();
        boolean isPlayer = (current == game.getPlayer());

        actionPanel.resetForNewTurn(current, isPlayer);
        infoPanel.updateTurn(current, opponent, isPlayer);
        refreshAll();

        if (current.isFrozen()) {
            infoPanel.showFreezeIndicator(current.getName());
            actionPanel.setStatus("❄ " + current.getName() +
                " is frozen — click Roll to skip turn.");
        }

        if (!isPlayer) {
            actionPanel.setStatus("🤖 Opponent is thinking...");
            infoPanel.addLog("🤖 Opponent's turn...");

            new Thread(() -> {
                try { Thread.sleep(1200); }
                catch (InterruptedException ignored) {}

                Platform.runLater(() -> {
                    Monster opp = game.getCurrent();

                    if (opp.isFrozen()) {
                        infoPanel.showFreezeIndicator(opp.getName());
                        infoPanel.addLog("❄ " + opp.getName() + " frozen! Skipped.");
                        try { game.playTurn(); } catch (InvalidMoveException ignored) {}
                        infoPanel.incrementTurn();
                        refreshAll();
                        startTurn();
                        return;
                    }
        Board.clearLastDrawnCard();
                    int     prevPE      = snapPlayerEnergy();
                    int     prevOE      = snapOpponentEnergy();
                    boolean prevPS      = snapPlayerShield();
                    boolean prevOS      = snapOpponentShield();

                    try {
                        game.playTurn();
                        int displayRoll = game.getLastRoll();

                        infoPanel.showDiceResult(displayRoll);

                        Card drawnCard = detectCardDrawn();
                        if (drawnCard != null) {
                            infoPanel.showCardDrawn(opp.getName(), drawnCard);
                            infoPanel.addLog("🃏 Opponent drew: " + drawnCard.getName());
                            CardDrawnView.show(gameView.getStage(), drawnCard, opp.getName());
                        }

                        infoPanel.addLog("Opponent → Cell " + game.getOpponent().getPosition());
                        detectAndShowChanges(prevPE, prevOE, prevPS, prevOS);
                        refreshAll();

                        Monster winner = game.getWinner();
                        if (winner != null) {
                            gameView.showWinScreen(winner);
                            return;
                        }

                        infoPanel.incrementTurn();
                        startTurn();

                    } catch (InvalidMoveException ex) {
                        infoPanel.addLog("⚠ Opponent invalid move: " + ex.getMessage());
                        refreshAll();
                        infoPanel.incrementTurn();
                        startTurn();
                    }
                });
            }).start();
        }
    }
}