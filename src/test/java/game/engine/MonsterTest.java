package game.engine;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import game.engine.monsters.*;

class MonsterTest {

    @Test
    void dasherMovesDoubleThenTripleWithMomentum() {
        Dasher d = new Dasher("D", "d", Role.SCARER, 100);
        d.move(3);
        assertEquals(6, d.getPosition());

        Dasher e = new Dasher("E", "e", Role.SCARER, 100);
        e.executePowerupEffect(null);
        e.move(3);
        assertEquals(9, e.getPosition());
        assertEquals(2, e.getMomentumTurns());
    }

    @Test
    void multiTaskerMovesHalfUnlessFocusModeIsOn() {
        MultiTasker m = new MultiTasker("M", "m", Role.LAUGHER, 100);
        m.move(4);
        assertEquals(2, m.getPosition());

        MultiTasker f = new MultiTasker("F", "f", Role.LAUGHER, 100);
        f.executePowerupEffect(null);
        f.move(4);
        assertEquals(4, f.getPosition());
    }

    @Test
    void multiTaskerGetsBonusOnEveryEnergyChange() {
        MultiTasker m = new MultiTasker("M", "m", Role.LAUGHER, 100);
        m.setEnergy(100);
        assertEquals(100 + Constants.MULTITASKER_BONUS, m.getEnergy());
    }

    @Test
    void dynamoDoublesEnergyChange() {
        Dynamo d = new Dynamo("D", "d", Role.SCARER, 100);
        d.setEnergy(110);
        assertEquals(120, d.getEnergy());
        d.setEnergy(100);
        assertEquals(80, d.getEnergy());
    }

    @Test
    void dynamoPowerupFreezesOpponent() {
        Dynamo d = new Dynamo("D", "d", Role.SCARER, 600);
        Dasher o = new Dasher("O", "o", Role.LAUGHER, 100);
        d.executePowerupEffect(o);
        assertTrue(o.isFrozen());
    }

    @Test
    void schemerGetsStealBonusOnEnergyChange() {
        Schemer s = new Schemer("S", "s", Role.SCARER, 100);
        s.setEnergy(100);
        assertEquals(100 + Constants.SCHEMER_STEAL, s.getEnergy());
    }

    @Test
    void shieldBlocksOneLossThenBreaks() {
        Dasher d = new Dasher("D", "d", Role.SCARER, 100);
        d.setShielded(true);
        d.alterEnergy(-50);
        assertEquals(100, d.getEnergy());
        assertFalse(d.isShielded());
        d.alterEnergy(-50);
        assertEquals(50, d.getEnergy());
    }

    @Test
    void shieldDoesNotBlockGains() {
        Dasher d = new Dasher("D", "d", Role.SCARER, 100);
        d.setShielded(true);
        d.alterEnergy(30);
        assertEquals(130, d.getEnergy());
        assertTrue(d.isShielded());
    }

    @Test
    void energyNeverGoesBelowZero() {
        Dasher d = new Dasher("D", "d", Role.SCARER, 20);
        d.alterEnergy(-500);
        assertEquals(0, d.getEnergy());
    }

    @Test
    void positionWrapsAroundTheBoard() {
        Dasher d = new Dasher("D", "d", Role.SCARER, 20);
        d.setPosition(98);
        d.setPosition(d.getPosition() + 5);
        assertEquals(3, d.getPosition());
    }

    @Test
    void confusionWearsOffAndRestoresRole() {
        Dasher d = new Dasher("D", "d", Role.SCARER, 20);
        d.setRole(Role.LAUGHER);
        d.setConfusionTurns(1);
        assertTrue(d.isConfused());
        d.decrementConfusion();
        assertFalse(d.isConfused());
        assertEquals(Role.SCARER, d.getRole());
    }
}
