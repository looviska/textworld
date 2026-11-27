package textworld;

import java.io.StringReader;
import textworld.command.CommandParser;
import textworld.game.Game;
import textworld.game.GameEvent;
import textworld.game.World;
import textworld.io.WorldLoader;

import java.util.List;

/** Общие заготовки для тестов. */
final class TestWorlds {
    /** Маленький мир: ключ в A, B на севере, запертая C на востоке от B, самоцвет в C. */
    static final String SMALL = """
            start a
            room a | Комната А | Первая комната
            room b | Комната Б | Вторая комната
            room c | Комната В | Запертая комната
            item key  | Ключ     | Ключ от двери  | PORTABLE,KEY      | a
            item rock | Камень   | Тяжёлый камень | -                 | a
            item gem  | Самоцвет | Блестит         | PORTABLE,TREASURE | c
            passage a NORTH b
            locked b EAST c key
            exit c WEST b
            onenter hello | b | Вы вошли в Б.
            win done | a | gem | Победа!
            """;

    private static final CommandParser PARSER = new CommandParser();

    private TestWorlds() {
    }

    static World small() {
        return WorldLoader.load(new StringReader(SMALL));
    }

    static Game newGame() {
        return new Game(small());
    }

    /** Разбирает строку и выполняет её в игре. */
    static List<GameEvent> run(Game game, String line) {
        return game.perform(PARSER.parse(line));
    }

    /** Выполняет несколько команд подряд. */
    static void runAll(Game game, String... lines) {
        for (String line : lines) {
            run(game, line);
        }
    }

    /** Победный сценарий для маленького мира. */
    static final String[] WINNING_SCRIPT = {
            "взять ключ", "север", "открыть восток", "восток", "взять самоцвет", "запад", "юг"
    };
}
