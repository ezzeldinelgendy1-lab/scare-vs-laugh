package game.engine;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import game.engine.exceptions.InvalidMoveException;
import game.engine.exceptions.OutOfEnergyException;
import game.engine.monsters.Monster;

class GameTest {

    @Test
    void gameStartsWithOppositeRolesAndPlayerFirst() throws IOException {
        Game g = new Game(Role.SCARER);
        assertEquals(Role.SCARER, g.getPlayer().getRole());
        assertEquals(Role.LAUGHER, g.getOpponent().getRole());
        assertSame(g.getPlayer(), g.getCurrent());
        assertEquals(0, g.getPlayer().getPosition());
        assertEquals(0, g.getOpponent().getPosition());
    }

    @Test
    void boardHasHundredCellsWithTheRightSpecialCells() throws IOException {
        Game g = new Game(Role.LAUGHER);
        int count = 0;
        for (int r = 0; r < Constants.BOARD_ROWS; r++)
            for (int c = 0; c < Constants.BOARD_COLS; c++) {
                assertNotNull(g.getBoard().getBoardCells()[r][c]);
                count++;
            }
        assertEquals(Constants.BOARD_SIZE, count);
        assertEquals(6, Board.getStationedMonsters().size());
    }

    @Test
    void deckHasTheFullSetOfCards() throws IOException {
        new Game(Role.SCARER);
        assertEquals(Board.getOriginalCards().size(), Board.getCards().size());
        assertFalse(Board.getCards().isEmpty());
    }

    @Test
    void playTurnSwitchesCurrentMonsterAndRecordsRoll() throws IOException, InvalidMoveException {
        Game g = new Game(Role.SCARER);
        Monster first = g.getCurrent();
        g.playTurn();
        assertNotSame(first, g.getCurrent());
        assertTrue(g.getLastRoll() >= 1 && g.getLastRoll() <= 6);
    }

    @Test
    void frozenMonsterSkipsItsTurnAndIsUnfrozen() throws IOException, InvalidMoveException {
        Game g = new Game(Role.SCARER);
        Monster first = g.getCurrent();
        first.setFrozen(true);
        g.playTurn();
        assertFalse(first.isFrozen());
        assertEquals(0, first.getPosition());
        assertNotSame(first, g.getCurrent());
    }

    @Test
    void powerupFailsWhenEnergyIsBelowTheCost() throws IOException {
        Game g = new Game(Role.SCARER);
        assertTrue(g.getCurrent().getEnergy() < Constants.POWERUP_COST);
        assertThrows(OutOfEnergyException.class, () -> g.usePowerup());
    }

    @Test
    void powerupCostsEnergy() throws IOException, OutOfEnergyException {
        Game g = new Game(Role.SCARER);
        Monster m = g.getCurrent();
        m.setEnergy(5000);
        int before = m.getEnergy();
        g.usePowerup();
        assertTrue(m.getEnergy() < before);
    }

    @Test
    void noWinnerAtTheStart() throws IOException {
        Game g = new Game(Role.SCARER);
        assertNull(g.getWinner());
    }

    @Test
    void winnerNeedsLastCellAndEnoughEnergy() throws IOException {
        Game g = new Game(Role.SCARER);
        Monster p = g.getPlayer();
        p.setPosition(Constants.WINNING_POSITION);
        assertNull(g.getWinner());
        p.setEnergy(0);
        p.setEnergy(Constants.WINNING_ENERGY * 2);
        assertSame(p, g.getWinner());
    }
}
