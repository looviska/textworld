package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import textworld.command.CommandParser;
import textworld.exception.SaveException;
import textworld.exception.WorldFormatException;
import textworld.game.Game;
import textworld.game.GameSnapshot;
import textworld.io.GameSaves;
import textworld.io.SaveGame;
import textworld.io.SaveGameJson;
import textworld.io.WorldSources;

class SaveGameTest {
    private static final String SOURCE = "resource:/world.json";
    private final CommandParser parser = new CommandParser();

    private Game newGame() {
        return new Game(WorldSources.load(SOURCE));
    }

    private void play(Game game, String... lines) {
        for (String line : lines) {
            game.perform(parser.parse(line));
        }
    }

    private Game saveAndLoad(Game game) {
        Path file = TestFiles.temp(".json");
        GameSaves.save(game, SOURCE, file);
        return GameSaves.load(file);
    }

    @Test
    void savedAndLoadedGameHasSameSnapshot() {
        Game game = newGame();
        play(game, "север", "восток", "взять ржавый ключ");
        assertEquals(game.snapshot(), saveAndLoad(game).snapshot());
    }

    @Test
    void loadedGameKeepsUndoHistory() {
        Game game = newGame();
        play(game, "север", "восток");
        Game loaded = saveAndLoad(game);
        loaded.undo();
        assertEquals("kitchen", loaded.snapshot().currentRoom());
    }

    @Test
    void finishedGameStaysFinishedAfterLoad() {
        Game game = newGame();
        play(game, "север", "восток", "взять ржавый ключ", "запад", "юг", "открыть вниз", "вниз",
                "взять золотой кубок", "вверх");
        assertTrue(saveAndLoad(game).isFinished());
    }

    @Test
    void loadedGameCanBePlayedToTheEnd() {
        Game game = newGame();
        play(game, "север", "восток", "взять ржавый ключ");
        Game loaded = saveAndLoad(game);
        play(loaded, "запад", "юг", "открыть вниз", "вниз", "взять золотой кубок", "вверх");
        assertTrue(loaded.isFinished());
    }

    @Test
    void savedFileIsReadableJsonWithCyrillic() {
        Game game = newGame();
        play(game, "север");
        String json = SaveGameJson.toJson(SaveGame.of(game, SOURCE));
        assertTrue(json.contains("\"journal\""));
        assertTrue(json.contains("идти север"));
    }

    @Test
    void jsonRoundTripGivesEqualRecord() {
        Game game = newGame();
        play(game, "север", "восток", "взять ржавый ключ");
        SaveGame save = SaveGame.of(game, SOURCE);
        assertEquals(save, SaveGameJson.fromJson(new StringReader(SaveGameJson.toJson(save))));
    }

    @Test
    void tamperedSnapshotIsRejected() {
        Game game = newGame();
        play(game, "север");
        SaveGame good = SaveGame.of(game, SOURCE);
        GameSnapshot s = good.snapshot();
        GameSnapshot forged = new GameSnapshot("library", s.inventory(), s.roomItems(),
                s.unlockedExits(), s.firedTriggers(), s.finished());
        SaveException e = assertThrows(SaveException.class,
                () -> GameSaves.restore(new SaveGame(SaveGame.CURRENT_VERSION, SOURCE, good.journal(), forged)));
        assertTrue(e.getMessage().contains("повреждено"));
    }

    @Test
    void unsupportedVersionIsRejected() {
        Game game = newGame();
        SaveGame save = new SaveGame(99, SOURCE, game.journal(), game.snapshot());
        Path file = TestFiles.temp(".json");
        SaveGameJson.write(save, file);
        SaveException e = assertThrows(SaveException.class, () -> SaveGameJson.read(file));
        assertTrue(e.getMessage().contains("99"));
    }

    @Test
    void brokenJsonIsRejected() {
        Path file = TestFiles.tempWith(".json", "{ \"version\": 1, ");
        assertThrows(SaveException.class, () -> SaveGameJson.read(file));
    }

    @Test
    void missingFieldNamesTheField() {
        SaveException e = assertThrows(SaveException.class,
                () -> SaveGameJson.fromJson(new StringReader("{ \"version\": 1, \"worldSource\": \"x\" }")));
        assertTrue(e.getMessage().contains("journal"));
    }

    @Test
    void wrongFieldTypeIsRejected() {
        assertThrows(SaveException.class,
                () -> SaveGameJson.fromJson(new StringReader("{ \"version\": \"one\" }")));
    }

    @Test
    void missingSaveFileIsRejected() {
        assertThrows(SaveException.class, () -> GameSaves.load(Path.of("/no/such/dir/save.json")));
    }

    @Test
    void unknownWorldSourceIsRejected() {
        Game game = newGame();
        SaveGame save = new SaveGame(SaveGame.CURRENT_VERSION, "/no/such/world.json", List.of(), game.snapshot());
        assertThrows(WorldFormatException.class, () -> GameSaves.restore(save));
    }

    @Test
    void illegalCommandInJournalIsRejected() {
        Game game = newGame();
        SaveGame save = new SaveGame(SaveGame.CURRENT_VERSION, SOURCE, List.of("вниз"), game.snapshot());
        SaveException e = assertThrows(SaveException.class, () -> GameSaves.restore(save));
        assertTrue(e.getMessage().contains("шаг 1"));
    }

    @Test
    void savingToUnwritablePathIsReported() {
        assertThrows(SaveException.class,
                () -> GameSaves.save(newGame(), SOURCE, Path.of("/no/such/dir/save.json")));
    }

    @Test
    void worldFromTempFileWorksAsSource() {
        Path world = TestFiles.tempWith(".json", """
                { "start": "a", "rooms": [ { "id": "a", "name": "A" }, { "id": "b", "name": "B" } ],
                  "exits": [ { "from": "a", "direction": "NORTH", "to": "b", "twoWay": true } ] }
                """);
        Game game = new Game(WorldSources.load(world.toString()));
        game.perform(parser.parse("север"));
        Path save = TestFiles.temp(".json");
        GameSaves.save(game, world.toString(), save);
        assertEquals("b", GameSaves.load(save).snapshot().currentRoom());
    }

    @Test
    void freshGameDiffersFromLoadedOneAfterMoves() {
        Game game = newGame();
        play(game, "север");
        assertFalse(newGame().snapshot().equals(saveAndLoad(game).snapshot()));
    }
}
