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
import textworld.game.Game;
import textworld.game.GameEvent;
import textworld.game.World;
import textworld.io.WorldLoader;

/** Консольное приложение: читает команды, вызывает движок, печатает результат. */
public final class ConsoleApp {
    private final Game game;
    private final ConsoleRenderer renderer;
    private final CommandParser parser;

    /**
     * @param game     игра
     * @param renderer слой вывода
     * @param parser   разборщик команд
     */
    public ConsoleApp(Game game, ConsoleRenderer renderer, CommandParser parser) {
        this.game = game;
        this.renderer = renderer;
        this.parser = parser;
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
            String cmd = line.trim().toLowerCase(Locale.ROOT);
            if (cmd.equals("выход") || cmd.equals("quit") || cmd.equals("exit")) {
                out.println("До встречи!");
                break;
            }
            if (cmd.equals("помощь") || cmd.equals("help")) {
                out.println(HELP);
                continue;
            }
            try {
                List<GameEvent> events = cmd.equals("отмена") || cmd.equals("undo")
                        ? game.undo()
                        : game.perform(parser.parse(line));
                print(out, events);
            } catch (GameException e) {
                out.println("! " + e.getMessage());
            }
        }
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
              отмена               помощь        выход""";

    /**
     * Точка входа.
     *
     * @param args необязательный путь к файлу мира; без него берётся встроенный world.txt
     * @throws IOException при ошибке ввода-вывода
     */
    public static void main(String[] args) throws IOException {
        World world = args.length > 0 ? WorldLoader.load(Path.of(args[0])) : WorldLoader.loadResource("/world.txt");
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        new ConsoleApp(new Game(world), new ConsoleRenderer(), new CommandParser()).run(in, out);
    }
}
