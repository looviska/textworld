package textworld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import textworld.command.CommandParser;
import textworld.game.Game;
import textworld.io.GameSaves;
import textworld.io.WorldSources;
import textworld.ui.ConsoleApp;
import textworld.ui.ConsoleRenderer;

class ConsoleSaveLoadTest {
    private static final String SOURCE = "resource:/world.json";

    private static String runApp(ConsoleApp app, String input) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        app.run(new BufferedReader(new StringReader(input)), out);
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static ConsoleApp app(String source) {
        return new ConsoleApp(new Game(WorldSources.load(SOURCE)), new ConsoleRenderer(), new CommandParser(), source);
    }

    @Test
    void saveLoadAndJournalCommandsWork() throws IOException {
        Path save = TestFiles.temp(".json");
        Path journal = TestFiles.temp(".txt");
        String input = String.join("\n", "север", "восток", "взять ржавый ключ",
                "сохранить " + save, "запад", "загрузить " + save, "журнал " + journal, "выход", "");
        String output = runApp(app(SOURCE), input);
        assertTrue(output.contains("Игра сохранена"));
        assertTrue(output.contains("Журнал записан"));
        String afterLoad = output.substring(output.indexOf("Игра загружена"));
        assertTrue(afterLoad.contains("== Сад =="));
        assertEquals(List.of("идти север", "идти восток", "взять ржавый ключ"),
                Files.readAllLines(journal, StandardCharsets.UTF_8));
    }

    @Test
    void savingIsUnavailableWithoutWorldSource() throws IOException {
        ConsoleApp noSource = new ConsoleApp(new Game(WorldSources.load(SOURCE)), new ConsoleRenderer(),
                new CommandParser());
        assertTrue(runApp(noSource, "сохранить x.json\nвыход\n").contains("Сохранение недоступно"));
    }

    @Test
    void fileNameIsRequired() throws IOException {
        assertTrue(runApp(app(SOURCE), "сохранить\nвыход\n").contains("Укажите имя файла"));
    }

    @Test
    void loadingMissingFileShowsError() throws IOException {
        String output = runApp(app(SOURCE), "загрузить /no/such/save.json\nвыход\n");
        assertTrue(output.contains("! Не удалось прочитать файл сохранения"));
    }

    @Test
    void loadingFinishedGameEndsSession() throws IOException {
        Game game = new Game(WorldSources.load(SOURCE));
        CommandParser parser = new CommandParser();
        for (String line : List.of("север", "восток", "взять ржавый ключ", "запад", "юг", "открыть вниз", "вниз",
                "взять золотой кубок", "вверх")) {
            game.perform(parser.parse(line));
        }
        Path save = TestFiles.temp(".json");
        GameSaves.save(game, SOURCE, save);
        String output = runApp(app(SOURCE), "загрузить " + save + "\nсевер\n");
        assertTrue(output.contains("Эта партия уже окончена."));
    }

    @Test
    void savingAndLoadingNeverPrintToConsole() {
        PrintStream oldOut = System.out;
        PrintStream oldErr = System.err;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream spy = new PrintStream(captured, true, StandardCharsets.UTF_8);
        System.setOut(spy);
        System.setErr(spy);
        try {
            Game game = new Game(WorldSources.load(SOURCE));
            game.perform(new CommandParser().parse("север"));
            Path file = TestFiles.temp(".json");
            GameSaves.save(game, SOURCE, file);
            GameSaves.load(file);
        } finally {
            System.setOut(oldOut);
            System.setErr(oldErr);
        }
        assertEquals(0, captured.size());
    }
}
