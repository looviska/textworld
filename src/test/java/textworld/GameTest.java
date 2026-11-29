package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static textworld.TestWorlds.newGame;
import static textworld.TestWorlds.run;
import static textworld.TestWorlds.runAll;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import textworld.exception.DoorLockedException;
import textworld.exception.GameOverException;
import textworld.exception.InvalidActionException;
import textworld.exception.ItemNotFoundException;
import textworld.exception.ItemNotPortableException;
import textworld.exception.MissingKeyException;
import textworld.exception.NoExitException;
import textworld.exception.NothingToUndoException;
import textworld.game.Game;
import textworld.game.GameEvent;

class GameTest {
    private Game game;

    @BeforeEach
    void setUp() {
        game = newGame();
    }

    @Test
    void startsInStartRoomWithEmptyHistory() {
        assertEquals("a", game.player().currentRoom().id());
        assertEquals(0, game.historySize());
        assertFalse(game.isFinished());
    }

    @Test
    void movingChangesRoomAndReportsEvents() {
        List<GameEvent> events = run(game, "север");
        assertEquals("b", game.player().currentRoom().id());
        assertInstanceOf(GameEvent.Moved.class, events.get(0));
        assertInstanceOf(GameEvent.RoomDescribed.class, events.get(1));
    }

    @Test
    void movingWithoutExitThrowsAndKeepsPosition() {
        assertThrows(NoExitException.class, () -> run(game, "запад"));
        assertEquals("a", game.player().currentRoom().id());
        assertEquals(0, game.historySize());
    }

    @Test
    void lockedDoorBlocksMovement() {
        run(game, "север");
        assertThrows(DoorLockedException.class, () -> run(game, "восток"));
        assertEquals("b", game.player().currentRoom().id());
    }

    @Test
    void unlockWithoutKeyThrows() {
        run(game, "север");
        assertThrows(MissingKeyException.class, () -> run(game, "открыть восток"));
    }

    @Test
    void unlockWithKeyOpensTheWay() {
        runAll(game, "взять ключ", "север", "открыть восток", "восток");
        assertEquals("c", game.player().currentRoom().id());
    }

    @Test
    void unlockingWhereNoExitOrAlreadyOpenThrows() {
        assertThrows(NoExitException.class, () -> run(game, "открыть вниз"));
        assertThrows(InvalidActionException.class, () -> run(game, "открыть север"));
    }

    @Test
    void takeMovesItemFromRoomToInventory() {
        List<GameEvent> events = run(game, "взять ключ");
        assertEquals(new GameEvent.ItemTaken("Ключ"), events.get(0));
        assertTrue(game.player().has("key"));
        assertTrue(game.player().currentRoom().findItem("key").isEmpty());
    }

    @Test
    void takingNonPortableItemThrows() {
        assertThrows(ItemNotPortableException.class, () -> run(game, "взять камень"));
        assertTrue(game.player().currentRoom().findItem("rock").isPresent());
    }

    @Test
    void takingMissingItemThrows() {
        assertThrows(ItemNotFoundException.class, () -> run(game, "взять меч"));
    }

    @Test
    void dropReturnsItemToRoom() {
        runAll(game, "взять ключ", "север", "бросить ключ");
        assertFalse(game.player().has("key"));
        assertTrue(game.player().currentRoom().findItem("key").isPresent());
    }

    @Test
    void droppingItemYouDoNotHaveThrows() {
        assertThrows(ItemNotFoundException.class, () -> run(game, "бросить ключ"));
    }

    @Test
    void queryCommandsDoNotEnterHistory() {
        runAll(game, "осмотреться", "инвентарь");
        assertEquals(0, game.historySize());
    }

    @Test
    void undoMove() {
        run(game, "север");
        game.undo();
        assertEquals("a", game.player().currentRoom().id());
    }

    @Test
    void undoTakePutsItemBack() {
        run(game, "взять ключ");
        game.undo();
        assertFalse(game.player().has("key"));
        assertTrue(game.player().currentRoom().findItem("key").isPresent());
    }

    @Test
    void undoDropTakesItemBack() {
        runAll(game, "взять ключ", "бросить ключ");
        game.undo();
        assertTrue(game.player().has("key"));
    }

    @Test
    void undoUnlockLocksAgain() {
        runAll(game, "взять ключ", "север", "открыть восток");
        game.undo();
        assertThrows(DoorLockedException.class, () -> run(game, "восток"));
    }

    @Test
    void undoGoesBackStepByStepInReverseOrder() {
        runAll(game, "взять ключ", "север");
        game.undo();
        assertEquals("a", game.player().currentRoom().id());
        assertTrue(game.player().has("key"));
        game.undo();
        assertFalse(game.player().has("key"));
        assertThrows(NothingToUndoException.class, () -> game.undo());
    }

    @Test
    void undoOnEmptyHistoryThrows() {
        assertThrows(NothingToUndoException.class, () -> game.undo());
    }

    @Test
    void onEnterTriggerFiresOnlyOnce() {
        List<GameEvent> first = run(game, "север");
        assertTrue(first.contains(new GameEvent.Message("Вы вошли в Б.")));
        run(game, "юг");
        List<GameEvent> second = run(game, "север");
        assertFalse(second.contains(new GameEvent.Message("Вы вошли в Б.")));
    }

    @Test
    void winningScriptFinishesGame() {
        runAll(game, TestWorlds.WINNING_SCRIPT);
        assertTrue(game.isFinished());
    }

    @Test
    void notHavingTheTreasureMeansNoWin() {
        runAll(game, "взять ключ", "север", "юг");
        assertFalse(game.isFinished());
    }

    @Test
    void lastEventsOfWinningMoveContainGameWon() {
        String[] script = TestWorlds.WINNING_SCRIPT;
        for (int i = 0; i < script.length - 1; i++) {
            run(game, script[i]);
        }
        List<GameEvent> last = run(game, script[script.length - 1]);
        assertTrue(last.contains(new GameEvent.GameWon("Победа!")));
    }

    @Test
    void afterGameOverNothingWorks() {
        runAll(game, TestWorlds.WINNING_SCRIPT);
        assertThrows(GameOverException.class, () -> run(game, "север"));
        assertThrows(GameOverException.class, () -> game.undo());
    }
}
