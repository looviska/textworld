package textworld.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import textworld.command.CommandParser;
import textworld.command.LookCommand;
import textworld.exception.GameException;
import textworld.exception.SaveException;
import textworld.game.Game;
import textworld.game.GameEvent;
import textworld.io.GameSaves;
import textworld.io.Replay;
import textworld.io.SaveGame;
import textworld.io.SaveGameJson;
import textworld.io.WorldSources;

/** Консольное приложение: читает команды, вызывает движок, печатает результат. */
public final class ConsoleApp {
    private Game game;
    private final ConsoleRenderer renderer;
    private final CommandParser parser;
    private String worldSource;

    /**
     * Создаёт приложение без возможности сохранения (источник мира неизвестен).
     *
     * @param game     игра
     * @param renderer слой вывода
     * @param parser   разборщик команд
     */
    public ConsoleApp(Game game, ConsoleRenderer renderer, CommandParser parser) {
        this(game, renderer, parser, null);
    }

    /**
     * Создаёт приложение с возможностью сохранять и загружать партии.
     *
     * @param game        игра
     * @param renderer    слой вывода
     * @param parser      разборщик команд
     * @param worldSource источник мира («resource:/world.json» или путь к файлу), или null
     */
    public ConsoleApp(Game game, ConsoleRenderer renderer, CommandParser parser, String worldSource) {
        this.game = game;
        this.renderer = renderer;
        this.parser = parser;
        this.worldSource = worldSource;
    }

    /**
     * Запускает игровой цикл.
     *
     * @param in  откуда читать команды
     * @param out куда печатать
     * @throws IOException при ошибке чтения
     */
    public void run(BufferedReader in, PrintStream out) throws IOException {
        out.println("Текстовый мир. Команда «помощь» покажет список команд.");
        print(out, game.perform(new LookCommand()));
        while (!game.isFinished()) {
            out.print("> ");
            out.flush();
            String line = in.readLine();
            if (line == null) {
                break;
            }
            String[] words = line.trim().split("\\s+", 2);
            String verb = words[0].toLowerCase(Locale.ROOT);
            String arg = words.length > 1 ? words[1].trim() : "";
            if (verb.equals("выход") || verb.equals("quit") || verb.equals("exit")) {
                out.println("До встречи!");
                break;
            }
            if (verb.equals("помощь") || verb.equals("help")) {
                out.println(HELP);
                continue;
            }
            try {
                switch (verb) {
                    case "сохранить", "save" -> saveGame(arg, out);
                    case "загрузить", "load" -> loadGame(arg, out);
                    case "журнал", "transcript" -> writeJournal(arg, out);
                    case "отмена", "undo" -> print(out, game.undo());
                    default -> print(out, game.perform(parser.parse(line)));
                }
            } catch (GameException e) {
                out.println("! " + e.getMessage());
            }
        }
    }

    private void saveGame(String arg, PrintStream out) {
        if (worldSource == null) {
            throw new SaveException("Сохранение недоступно: неизвестен источник мира.");
        }
        Path file = filePath(arg, "сохранить");
        GameSaves.save(game, worldSource, file);
        out.println("Игра сохранена: " + file);
    }

    private void loadGame(String arg, PrintStream out) {
        Path file = filePath(arg, "загрузить");
        SaveGame save = SaveGameJson.read(file);
        Game loaded = GameSaves.restore(save);
        game = loaded;
        worldSource = save.worldSource();
        out.println("Игра загружена: " + file);
        if (loaded.isFinished()) {
            out.println("Эта партия уже окончена.");
        } else {
            print(out, loaded.perform(new LookCommand()));
        }
    }

    private void writeJournal(String arg, PrintStream out) {
        Path file = filePath(arg, "журнал");
        Replay.writeTranscript(game.journal(), file);
        out.println("Журнал записан: " + file);
    }

    private static Path filePath(String arg, String command) {
        if (arg.isEmpty()) {
            throw new SaveException("Укажите имя файла: " + command + " <файл>");
        }
        return Path.of(arg);
    }

    private void print(PrintStream out, List<GameEvent> events) {
        renderer.renderAll(events).forEach(out::println);
    }

    private static final String HELP = """
            Команды:
              идти <направление> / просто «север», «юг», «восток», «запад», «вверх», «вниз»
              взять <предмет>      бросить <предмет>
              открыть <направление>  (нужен ключ)
              осмотреться          инвентарь
              отмена               помощь        выход
              сохранить <файл>     загрузить <файл>     журнал <файл>""";

    /**
     * Точка входа.
     *
     * @param args необязательный путь к файлу мира (.json или .txt); без него берётся встроенный world.json
     * @throws IOException при ошибке ввода-вывода
     */
    public static void main(String[] args) throws IOException {
        String source = args.length > 0 && !args[0].startsWith(WorldSources.RESOURCE_PREFIX)
                ? Path.of(args[0]).toAbsolutePath().toString()
                : args.length > 0 ? args[0] : WorldSources.RESOURCE_PREFIX + "/world.json";
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        Game game;
        try {
            game = new Game(WorldSources.load(source));
        } catch (GameException e) {
            System.err.println("Не удалось загрузить мир: " + e.getMessage());
            return;
        }
        new ConsoleApp(game, new ConsoleRenderer(), new CommandParser(), source).run(in, out);
    }
}
