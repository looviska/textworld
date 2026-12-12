package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static textworld.TestWorlds.newGame;
import static textworld.TestWorlds.run;
import static textworld.TestWorlds.runAll;

import java.util.List;
import org.junit.jupiter.api.Test;
import textworld.exception.NoExitException;
import textworld.game.Game;
import textworld.game.GameSnapshot;

class SnapshotAndJournalTest {
    @Test
    void initialSnapshotDescribesStartState() {
        GameSnapshot s = newGame().snapshot();
        assertEquals("a", s.currentRoom());
        assertTrue(s.inventory().isEmpty());
        assertEquals(List.of("key", "rock"), s.roomItems().get("a"));
        assertEquals(List.of("gem"), s.roomItems().get("c"));
        assertTrue(s.unlockedExits().isEmpty());
        assertTrue(s.firedTriggers().isEmpty());
        assertFalse(s.finished());
    }

    @Test
    void takingItemChangesSnapshot() {
        Game game = newGame();
        run(game, "взять ключ");
        GameSnapshot s = game.snapshot();
        assertEquals(List.of("key"), s.inventory());
        assertEquals(List.of("rock"), s.roomItems().get("a"));
    }

    @Test
    void unlockedExitAppearsInSnapshot() {
        Game game = newGame();
        runAll(game, "взять ключ", "север", "открыть восток");
        assertEquals(List.of("b:EAST"), game.snapshot().unlockedExits());
    }

    @Test
    void firedTriggerIsRecorded() {
        Game game = newGame();
        run(game, "север");
        assertEquals(List.of("hello"), game.snapshot().firedTriggers());
    }

    @Test
    void winningSetsFinishedFlag() {
        Game game = newGame();
        runAll(game, TestWorlds.WINNING_SCRIPT);
        assertTrue(game.snapshot().finished());
    }

    @Test
    void sameCommandsGiveEqualSnapshots() {
        Game one = newGame();
        Game two = newGame();
        runAll(one, "взять ключ", "север");
        runAll(two, "взять ключ", "север");
        assertEquals(one.snapshot(), two.snapshot());
    }

    @Test
    void differentCommandsGiveDifferentSnapshots() {
        Game one = newGame();
        Game two = newGame();
        run(one, "взять ключ");
        run(two, "север");
        assertNotEquals(one.snapshot(), two.snapshot());
    }

    @Test
    void snapshotIsImmutableCopy() {
        Game game = newGame();
        GameSnapshot before = game.snapshot();
        run(game, "взять ключ");
        assertTrue(before.inventory().isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> before.inventory().add("x"));
    }

    @Test
    void journalRecordsOnlyChangingCommandsAndUndo() {
        Game game = newGame();
        runAll(game, "осмотреться", "взять ключ", "инвентарь", "север");
        game.undo();
        assertEquals(List.of("взять ключ", "идти север", "отмена"), game.journal());
    }

    @Test
    void failedCommandsAreNotJournaled() {
        Game game = newGame();
        assertThrows(NoExitException.class, () -> run(game, "запад"));
        assertTrue(game.journal().isEmpty());
    }

    @Test
    void journalIsReadOnly() {
        Game game = newGame();
        assertThrows(UnsupportedOperationException.class, () -> game.journal().add("x"));
    }
}
