package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static textworld.TestWorlds.newGame;
import static textworld.TestWorlds.runAll;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import textworld.exception.SaveException;
import textworld.game.Game;
import textworld.io.Replay;
import textworld.io.WorldSources;

class ReplayTest {
    private static Path resource(String name) throws URISyntaxException {
        return Path.of(ReplayTest.class.getResource(name).toURI());
    }

    @Test
    void walkthroughFileWinsTheBundledWorld() throws URISyntaxException {
        List<String> steps = Replay.readTranscript(resource("/walkthrough.txt"));
        Game game = Replay.run(WorldSources.load("resource:/world.json"), steps);
        assertTrue(game.isFinished());
        assertEquals("hall", game.snapshot().currentRoom());
        assertTrue(game.snapshot().inventory().contains("golden_cup"));
    }

    @Test
    void walkthroughWorksOnTextWorldToo() throws URISyntaxException {
        Game game = Replay.run(WorldSources.load("resource:/world.txt"),
                Replay.readTranscript(resource("/walkthrough.txt")));
        assertTrue(game.isFinished());
    }

    @Test
    void replayGivesSamePositionAsOriginalGame() {
        Game original = newGame();
        runAll(original, "взять ключ", "север", "открыть восток", "восток");
        original.undo();
        Game replayed = Replay.run(TestWorlds.small(), original.journal());
        assertEquals(original.snapshot(), replayed.snapshot());
        assertEquals(original.journal(), replayed.journal());
    }

    @Test
    void undoEntryIsReplayed() {
        Game game = Replay.run(TestWorlds.small(), List.of("север", "отмена"));
        assertEquals("a", game.snapshot().currentRoom());
    }

    @Test
    void replayStopsOnIllegalCommandAndNamesTheStep() {
        SaveException e = assertThrows(SaveException.class,
                () -> Replay.run(TestWorlds.small(), List.of("взять ключ", "запад")));
        assertTrue(e.getMessage().contains("шаг 2"));
    }

    @Test
    void undoOnEmptyJournalFails() {
        assertThrows(SaveException.class, () -> Replay.run(TestWorlds.small(), List.of("отмена")));
    }

    @Test
    void transcriptIgnoresCommentsAndBlankLines() {
        assertEquals(List.of("север", "юг"),
                Replay.parseTranscript(List.of("# комментарий", "", "  север  ", "юг", "   ")));
    }

    @Test
    void transcriptRoundTripThroughFile() {
        Path file = TestFiles.temp(".txt");
        List<String> journal = List.of("взять ключ", "идти север", "отмена");
        Replay.writeTranscript(journal, file);
        assertEquals(journal, Replay.readTranscript(file));
    }

    @Test
    void missingTranscriptFileIsReported() {
        assertThrows(SaveException.class, () -> Replay.readTranscript(Path.of("/no/such/dir/journal.txt")));
    }
}
