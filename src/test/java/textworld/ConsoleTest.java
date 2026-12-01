package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import textworld.command.CommandParser;
import textworld.game.Game;
import textworld.game.GameEvent;
import textworld.io.WorldLoader;
import textworld.ui.ConsoleApp;
import textworld.ui.ConsoleRenderer;

class ConsoleTest {
    @Test
    void mechanicsNeverPrintToConsole() {
        PrintStream oldOut = System.out;
        PrintStream oldErr = System.err;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream spy = new PrintStream(captured, true, StandardCharsets.UTF_8);
        System.setOut(spy);
        System.setErr(spy);
        try {
            Game game = TestWorlds.newGame();
            TestWorlds.runAll(game, TestWorlds.WINNING_SCRIPT);
        } finally {
            System.setOut(oldOut);
            System.setErr(oldErr);
        }
        assertEquals(0, captured.size());
    }

    @Test
    void rendererShowsLockedExitsAndItems() {
        Game game = TestWorlds.newGame();
        String text = new ConsoleRenderer().render(
                TestWorlds.run(game, "осмотреться").get(0));
        assertTrue(text.contains("Комната А"));
        assertTrue(text.contains("Ключ"));
        assertTrue(text.contains("север"));
    }

    @Test
    void rendererHandlesEveryEventKind() {
        ConsoleRenderer r = new ConsoleRenderer();
        List<GameEvent> events = List.of(
                new GameEvent.ItemTaken("Ключ"), new GameEvent.ItemDropped("Ключ"),
                new GameEvent.InventoryListed(List.of()), new GameEvent.Message("m"),
                new GameEvent.Undone("идти север"), new GameEvent.GameWon("win"));
        assertEquals(events.size(), r.renderAll(events).size());
        assertEquals("Инвентарь пуст.", r.render(new GameEvent.InventoryListed(List.of())));
    }

    @Test
    void consoleAppPlaysWholeGameFromScript() throws IOException {
        Game game = new Game(WorldLoader.loadResource("/world.txt"));
        String input = String.join("\n", "север", "восток", "взять ржавый ключ", "запад", "юг",
                "открыть вниз", "вниз", "взять золотой кубок", "вверх", "") ;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new ConsoleApp(game, new ConsoleRenderer(), new CommandParser())
                .run(new BufferedReader(new StringReader(input)), out);
        assertTrue(game.isFinished());
        assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Победа!"));
    }

    @Test
    void consoleAppReportsErrorsAndSupportsUndo() throws IOException {
        Game game = TestWorlds.newGame();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new ConsoleApp(game, new ConsoleRenderer(), new CommandParser())
                .run(new BufferedReader(new StringReader("танцы\nсевер\nотмена\nотмена\nвыход\n")), out);
        String text = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("! Неизвестная команда"));
        assertTrue(text.contains("! Нечего отменять."));
        assertEquals("a", game.player().currentRoom().id());
    }
}
